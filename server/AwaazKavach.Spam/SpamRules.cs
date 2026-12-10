using System.Security.Cryptography;
using System.Text;
using System.Text.RegularExpressions;

namespace AwaazKavach.Spam;

/// <summary>
/// The report types (the same list as the apps). Each has a kind, so apps can say what sort of
/// call it was: "fraud" (someone trying to cheat), "ad" (a sales or advert call: a nuisance, not
/// a crime), "robot" (an AI or recorded voice) or "other".
/// </summary>
public static class Reasons
{
    public static readonly string[] All =
    [
        "otp_bank", "digital_arrest", "parcel", "prize", "investment",          // fraud
        "loan_offer", "real_estate", "shopping", "telemarketing",              // advert calls
        "ai_voice",                                                            // robot or AI voice
        "other",
        "loan_investment",                                                     // older apps (0.3); counted as fraud
    ];
    public static bool IsValid(string? r) => r is not null && All.Contains(r);

    public static string Kind(string reason) => reason switch
    {
        "loan_offer" or "real_estate" or "shopping" or "telemarketing" => "ad",
        "ai_voice" => "robot",
        "other" => "other",
        _ => "fraud",
    };
}

/// <summary>Phone-number rules for India, used before anything is stored.</summary>
public static partial class Numbers
{
    /// <summary>
    /// Normalises to E.164. Indian numbers: +91 and 10 digits (mobile 6-9, landline, 1600/140 series).
    /// Other countries: + and 8 to 15 digits. Returns null for anything that is not a phone number.
    /// </summary>
    public static string? Normalize(string? raw)
    {
        if (string.IsNullOrWhiteSpace(raw)) return null;
        var t = raw.Trim();
        var plus = t.StartsWith('+');
        var d = new string(t.Where(char.IsAsciiDigit).ToArray());
        if (t.Any(c => !(char.IsAsciiDigit(c) || c is '+' or ' ' or '-' or '(' or ')'))) return null;
        if (plus)
        {
            if (d.StartsWith("91")) return Indian(d[2..]);
            return d.Length is >= 8 and <= 15 && d[0] != '0' ? "+" + d : null;
        }
        if (d.StartsWith("0091")) return Indian(d[4..]);
        if (d.StartsWith("00")) return d.Length - 2 is >= 8 and <= 15 ? "+" + d[2..] : null;
        if (d.Length == 12 && d.StartsWith("91")) return Indian(d[2..]);
        if (d.Length == 11 && d.StartsWith('0')) return Indian(d[1..]);
        return Indian(d);
    }

    private static string? Indian(string ten) =>
        ten.Length == 10 && ten[0] != '0' && !AllSame().IsMatch(ten) ? "+91" + ten : null;

    [GeneratedRegex("^(\\d)\\1{9}$")]
    private static partial Regex AllSame();

    /// <summary>
    /// TRAI (clarification of 10 July 2026): calls from the 1600 series (banks, financial and
    /// government service calls) may not be tagged, blocked or filtered by apps; calls from the 140
    /// series (promotional) may not be tagged or filtered. The server takes no reports on them.
    /// </summary>
    public static bool IsProtectedSeries(string e164) => e164.StartsWith("+911600") || e164.StartsWith("+91140");
}

/// <summary>Salted SHA-256: the server never stores a phone number or a device id in clear.</summary>
public sealed class Hasher
{
    private readonly byte[] _salt;
    public Hasher(string salt)
    {
        if (string.IsNullOrWhiteSpace(salt) || salt.Length < 16) throw new ArgumentException("The salt must be at least 16 characters (app setting SPAM_SALT).");
        _salt = Encoding.UTF8.GetBytes(salt);
    }
    public string Hash(string kind, string value)
    {
        using var h = new HMACSHA256(_salt);
        return Convert.ToHexStringLower(h.ComputeHash(Encoding.UTF8.GetBytes(kind + ":" + value)));
    }
}

/// <summary>A report as stored: hashes, reason, language, short note, time. No names, no reporter number.</summary>
public sealed record StoredReport(string NumberHash, string DeviceHash, string Reason, string Language, string Note, DateTimeOffset At);

public sealed record ReasonCount(string Reason, int Count);

public sealed record LookupResult(int Reports, int DistinctReporters, IReadOnlyList<ReasonCount> TopReasons,
    DateTimeOffset? FirstReported, DateTimeOffset? LastReported, string Verdict, bool ProtectedSeries = false)
{
    /// <summary>fraud, ad, robot or other: the kind of the most reported type ("none" with no reports).</summary>
    public string Kind => TopReasons.Count == 0 ? "none" : Reasons.Kind(TopReasons[0].Reason);
}

public static partial class Policy
{
    public const int CautionReporters = 1;
    public const int LikelySpamReporters = 3;
    public const int MaxReportsPerDevicePerHour = 5;
    public const int MaxReportsPerDevicePerDay = 20;
    public const int NoteMax = 140;

    public static string Verdict(int distinctReporters) =>
        distinctReporters >= LikelySpamReporters ? "likely_spam" : distinctReporters >= CautionReporters ? "caution" : "none";

    /// <summary>Keeps a note short and removes anything that looks like an OTP, PIN, card or account number.</summary>
    public static string CleanNote(string? note)
    {
        if (string.IsNullOrWhiteSpace(note)) return "";
        var t = DigitRun().Replace(note, "…");
        t = Email().Replace(t, "…");
        t = new string(t.Where(c => !char.IsControl(c)).ToArray()).Trim();
        return t.Length > NoteMax ? t[..NoteMax] : t;
    }

    [GeneratedRegex("\\d[\\d\\s-]{2,}\\d")]
    private static partial Regex DigitRun();

    [GeneratedRegex("\\S+@\\S+")]
    private static partial Regex Email();

    /// <summary>Totals for one number, from all its reports.</summary>
    public static LookupResult Summarize(IReadOnlyCollection<StoredReport> reports)
    {
        if (reports.Count == 0) return new(0, 0, [], null, null, "none");
        var reporters = reports.Select(r => r.DeviceHash).Distinct().Count();
        // Each device counts once per reason, so one person cannot outvote the rest.
        var reasons = reports.GroupBy(r => r.Reason)
            .Select(g => new ReasonCount(g.Key, g.Select(r => r.DeviceHash).Distinct().Count()))
            .OrderByDescending(r => r.Count).ThenBy(r => r.Reason).Take(3).ToList();
        return new(reports.Count, reporters, reasons, reports.Min(r => r.At), reports.Max(r => r.At), Verdict(reporters));
    }

    public static string Day(DateTimeOffset at) => at.UtcDateTime.ToString("yyyyMMdd");
    public static string Hour(DateTimeOffset at) => at.UtcDateTime.ToString("yyyyMMddHH");
}

/// <summary>Where reports live. Azure Table Storage in production, memory in tests.</summary>
public interface ISpamStore
{
    /// <summary>Adds the report; false when this device already reported this number today.</summary>
    Task<bool> TryAddAsync(StoredReport report, CancellationToken ct = default);
    Task<IReadOnlyCollection<StoredReport>> ForNumberAsync(string numberHash, CancellationToken ct = default);
    /// <summary>Counts one more report by a device in this hour and day; returns (hour, day) totals after it.</summary>
    Task<(int Hour, int Day)> CountDeviceAsync(string deviceHash, DateTimeOffset at, CancellationToken ct = default);
    /// <summary>Adds or replaces a number's line in the shared spam list (the copy phones keep offline).</summary>
    Task UpsertListAsync(ListEntry entry, CancellationToken ct = default);
    /// <summary>List lines changed at or after <paramref name="since"/>, at most <paramref name="max"/>.</summary>
    Task<IReadOnlyList<ListEntry>> ListSinceAsync(DateTimeOffset since, int max, CancellationToken ct = default);
}

public sealed record ReportRequest(string? Number, string? Reason, string? Note, string? Language, string? DeviceId);

public enum ReportOutcome { Accepted, Duplicate, Invalid, ProtectedSeries, RateLimited }

/// <summary>The two operations, independent of HTTP and storage.</summary>
public sealed class SpamService(ISpamStore store, Hasher hasher, TimeProvider? clock = null)
{
    private readonly TimeProvider _clock = clock ?? TimeProvider.System;

    public async Task<(ReportOutcome Outcome, string Message)> ReportAsync(ReportRequest r, CancellationToken ct = default)
    {
        var e164 = Numbers.Normalize(r.Number);
        if (e164 is null) return (ReportOutcome.Invalid, "Not a phone number.");
        if (Numbers.IsProtectedSeries(e164)) return (ReportOutcome.ProtectedSeries, "1600 and 140 series numbers cannot be reported (TRAI).");
        if (!Reasons.IsValid(r.Reason)) return (ReportOutcome.Invalid, "Unknown reason.");
        if (string.IsNullOrWhiteSpace(r.DeviceId) || r.DeviceId.Length is < 16 or > 64) return (ReportOutcome.Invalid, "Missing device id.");
        var lang = r.Language is "te" or "hi" or "en" ? r.Language : "en";
        var now = _clock.GetUtcNow();
        var device = hasher.Hash("device", r.DeviceId.Trim());
        var (hour, day) = await store.CountDeviceAsync(device, now, ct);
        if (hour > Policy.MaxReportsPerDevicePerHour || day > Policy.MaxReportsPerDevicePerDay) return (ReportOutcome.RateLimited, "Too many reports; try later.");
        var numberHash = hasher.Hash("number", e164);
        var added = await store.TryAddAsync(new StoredReport(numberHash, device, r.Reason!, lang, Policy.CleanNote(r.Note), now), ct);
        if (!added) return (ReportOutcome.Duplicate, "Already reported today.");
        // Keep the shared list (the phones' offline copy) in step with this number's totals.
        var summary = Policy.Summarize(await store.ForNumberAsync(numberHash, ct));
        await store.UpsertListAsync(PublicList.FromSummary(e164, summary, now), ct);
        return (ReportOutcome.Accepted, "Thank you.");
    }

    public async Task<LookupResult?> LookupAsync(string? number, CancellationToken ct = default)
    {
        var e164 = Numbers.Normalize(number);
        if (e164 is null) return null;
        if (Numbers.IsProtectedSeries(e164)) return new(0, 0, [], null, null, "none", ProtectedSeries: true);
        return Policy.Summarize(await store.ForNumberAsync(hasher.Hash("number", e164), ct));
    }

    /// <summary>
    /// The shared spam list lines changed since a phone's last sync (all of it for a new phone), and the
    /// mark the phone sends next time. A bad or missing mark means "send everything".
    /// </summary>
    public async Task<(IReadOnlyList<ListEntry> Entries, string Mark)> ListAsync(string? since, CancellationToken ct = default)
    {
        var from = DateTimeOffset.TryParse(since, System.Globalization.CultureInfo.InvariantCulture, System.Globalization.DateTimeStyles.AssumeUniversal, out var s) ? s : DateTimeOffset.MinValue;
        var entries = await store.ListSinceAsync(from, PublicList.MaxPerReply, ct);
        var mark = entries.Count >= PublicList.MaxPerReply ? entries[^1].Updated : _clock.GetUtcNow() - PublicList.Overlap;
        return (entries, mark.ToString("O"));
    }
}

/// <summary>For tests and local runs.</summary>
public sealed class MemoryStore : ISpamStore
{
    private readonly List<StoredReport> _reports = [];
    private readonly Dictionary<string, int> _counts = [];
    private readonly Dictionary<string, ListEntry> _list = [];

    public Task UpsertListAsync(ListEntry e, CancellationToken ct = default) { lock (_list) _list[e.Hash] = e; return Task.CompletedTask; }

    public Task<IReadOnlyList<ListEntry>> ListSinceAsync(DateTimeOffset since, int max, CancellationToken ct = default)
    {
        lock (_list) return Task.FromResult<IReadOnlyList<ListEntry>>(_list.Values.Where(e => e.Updated >= since).OrderBy(e => e.Updated).Take(max).ToList());
    }

    public Task<bool> TryAddAsync(StoredReport r, CancellationToken ct = default)
    {
        lock (_reports)
        {
            if (_reports.Any(x => x.NumberHash == r.NumberHash && x.DeviceHash == r.DeviceHash && Policy.Day(x.At) == Policy.Day(r.At))) return Task.FromResult(false);
            _reports.Add(r);
            return Task.FromResult(true);
        }
    }

    public Task<IReadOnlyCollection<StoredReport>> ForNumberAsync(string numberHash, CancellationToken ct = default)
    {
        lock (_reports) return Task.FromResult<IReadOnlyCollection<StoredReport>>(_reports.Where(r => r.NumberHash == numberHash).ToList());
    }

    public Task<(int Hour, int Day)> CountDeviceAsync(string deviceHash, DateTimeOffset at, CancellationToken ct = default)
    {
        lock (_counts)
        {
            var h = $"{deviceHash}|h{Policy.Hour(at)}"; var d = $"{deviceHash}|d{Policy.Day(at)}";
            _counts[h] = _counts.GetValueOrDefault(h) + 1; _counts[d] = _counts.GetValueOrDefault(d) + 1;
            return Task.FromResult((_counts[h], _counts[d]));
        }
    }
}
