using System.Globalization;
using System.Text.RegularExpressions;

namespace AwaazKavach.Core;

/// <summary>
/// The complaint draft the elder reviews. Field order follows the national cybercrime
/// reporting flow (category, when, how, suspect details, money, description).
/// This is a draft only: nothing is filed or sent.
/// </summary>
public sealed class ComplaintDraft
{
    public string Category { get; set; } = "";
    public string WhenText { get; set; } = "";
    public string HowContacted { get; set; } = "";
    public string SuspectNumber { get; set; } = "";
    public string AmountLost { get; set; } = "";
    public string Description { get; set; } = "";

    public int FilledCount =>
        new[] { WhenText, HowContacted, SuspectNumber, AmountLost }.Count(f => !string.IsNullOrWhiteSpace(f));

    public string ToPlainText() =>
        $"""
        COMPLAINT DRAFT (not filed)
        Category: {Category}
        Date and time: {Or(WhenText)}
        How contacted: {Or(HowContacted)}
        Suspect phone number: {Or(SuspectNumber)}
        Amount lost: {Or(AmountLost)}
        What happened: {Description}

        To file: call 1930 (National Cyber Crime Helpline) or visit https://cybercrime.gov.in
        """;

    private static string Or(string s) => string.IsNullOrWhiteSpace(s) ? "(not mentioned)" : s;
}

/// <summary>Pulls complaint fields out of one spoken description, with simple rules and no AI.</summary>
public static partial class ReportExtractor
{
    public static ComplaintDraft Extract(string? spoken, string? primaryRule, DateTime today)
    {
        var norm = TextNormalizer.Normalize(spoken);
        string t = NumberWords.ToDigits(norm.Text); // lower-case, digits folded to ASCII, number words as digits

        var phone = FindPhone(t);
        return new ComplaintDraft
        {
            Category = Copy.ComplaintCategory(primaryRule ?? RulesEngine.UnsureRule),
            SuspectNumber = phone ?? "",
            AmountLost = FindAmount(t, phone) ?? "",
            WhenText = FindWhen(t, today) ?? "",
            HowContacted = FindHow(t) ?? "",
            Description = norm.Original.Trim(),
        };
    }

    // ---------- phone ----------

    [GeneratedRegex(@"(?<!\d)(?:\+?\s?91[\s-]?)?([6-9](?:[\s-]?\d){9})(?!\d)")]
    private static partial Regex MobileRegex();

    [GeneratedRegex(@"(?<!\d)(\d(?:[\s-]?\d){9,11})(?!\d)")]
    private static partial Regex AnyNumberRegex();

    /// <summary>Finds a phone number in free speech or typing ("nine eight seven…", "98765 43210").</summary>
    public static string? FindPhoneInSpeech(string? spoken) =>
        FindPhone(NumberWords.ToDigits(TextNormalizer.Normalize(spoken).Text));

    internal static string? FindPhone(string t)
    {
        var m = MobileRegex().Match(t);
        if (m.Success)
        {
            var digits = Regex.Replace(m.Groups[1].Value, @"\D", "");
            return $"+91 {digits[..5]} {digits[5..]}";
        }
        var any = AnyNumberRegex().Match(t);
        return any.Success ? Regex.Replace(any.Groups[1].Value, @"\D", "") : null;
    }

    // ---------- amount ----------

    [GeneratedRegex(@"(?:₹|\brs\.?|\binr)\s?(\d[\d,]*(?:\.\d+)?)(?:\s?(lakhs?|lacs?|thousand|hazaa?r|crores?|k)\b)?")]
    private static partial Regex CurrencyFirstRegex();

    [GeneratedRegex(@"(\d[\d,]*(?:\.\d+)?)\s?(lakhs?|lacs?|lakshalu|laksha|thousand|hazaa?r|vela|velu|crores?|k\b|लाख|हजार|करोड|లక్షలు|లక్ష|వేలు|వేల|కోట్లు)?\s?(rupees?|rupaye|rupay|rupaayalu|rupayalu|rs\b|रुपये|रुपए|रुपया|రూపాయలు|రూపాయిలు|రూపాయి)")]
    private static partial Regex AmountThenCurrencyRegex();

    [GeneratedRegex(@"(\d[\d,]*(?:\.\d+)?)\s?(lakhs?|lacs?|lakshalu|laksha|thousand|hazaa?r|vela|velu|crores?|लाख|हजार|करोड|లక్షలు|లక్ష|వేలు|వేల|కోట్లు)")]
    private static partial Regex AmountMultiplierRegex();

    internal static string? FindAmount(string t, string? phone)
    {
        // Remove the phone number first so its digits are never read as money.
        var phoneDigits = phone is null ? null : Regex.Replace(phone, @"\D", "");
        string scan = t;
        if (!string.IsNullOrEmpty(phoneDigits))
        {
            var tail = phoneDigits.Length > 10 ? phoneDigits[^10..] : phoneDigits;
            scan = Regex.Replace(scan, string.Join(@"[\s-]?", tail.Select(c => c.ToString())), " ");
        }

        var candidates = new List<decimal>();
        foreach (Match m in CurrencyFirstRegex().Matches(scan)) Add(candidates, m.Groups[1].Value, m.Groups[2].Value);
        foreach (Match m in AmountThenCurrencyRegex().Matches(scan)) Add(candidates, m.Groups[1].Value, m.Groups[2].Value);
        foreach (Match m in AmountMultiplierRegex().Matches(scan)) Add(candidates, m.Groups[1].Value, m.Groups[2].Value);

        if (candidates.Count == 0) return null;
        return FormatRupees(candidates.Max());
    }

    private static void Add(List<decimal> list, string number, string multiplier)
    {
        if (!decimal.TryParse(number.Replace(",", ""), NumberStyles.Number, CultureInfo.InvariantCulture, out var n)) return;
        n *= multiplier.Trim() switch
        {
            "lakh" or "lakhs" or "lac" or "lacs" or "laksha" or "lakshalu" or "लाख" or "లక్ష" or "లక్షలు" => 100_000m,
            "crore" or "crores" or "करोड" or "కోట్లు" => 10_000_000m,
            "thousand" or "hazar" or "hazaar" or "vela" or "velu" or "k" or "हजार" or "వేలు" or "వేల" => 1_000m,
            _ => 1m,
        };
        if (n > 0) list.Add(n);
    }

    /// <summary>Indian digit grouping: ₹1,25,000.</summary>
    public static string FormatRupees(decimal amount)
    {
        var whole = decimal.Truncate(amount).ToString(CultureInfo.InvariantCulture);
        if (whole.Length > 3)
        {
            var last3 = whole[^3..];
            var rest = whole[..^3];
            var groups = new List<string>();
            while (rest.Length > 2) { groups.Insert(0, rest[^2..]); rest = rest[..^2]; }
            if (rest.Length > 0) groups.Insert(0, rest);
            whole = string.Join(",", groups) + "," + last3;
        }
        return "₹" + whole;
    }

    // ---------- when ----------

    private static readonly (string[] Words, int DaysAgo)[] RelativeDays =
    [
        (["day before yesterday", "parson", "parso", "monna", "మొన్న", "परसों"], 2),
        (["yesterday", "ninna", "నిన్న", "kal", "कल"], 1),
        (["today", "this morning", "this evening", "aaj", "ivala", "ee roju", "eeroju", "ఈరోజు", "ఈ రోజు", "ఇవాళ", "నేడు", "आज"], 0),
    ];

    private static readonly (string[] Words, string Label)[] DayParts =
    [
        (["morning", "subah", "udayam", "ఉదయం", "పొద్దున", "सुबह"], "morning"),
        (["afternoon", "dopahar", "madhyahnam", "మధ్యాహ్నం", "दोपहर"], "afternoon"),
        (["evening", "shaam", "sayantram", "saayantram", "sayantram", "సాయంత్రం", "शाम"], "evening"),
        (["night", "raat", "ratri", "రాత్రి", "रात"], "night"),
    ];

    [GeneratedRegex(@"(?<!\d)(\d{1,2})(?:[:.](\d{2}))?\s?(am|pm|a m|p m|baje|bajey|gantalaki|gantalaku|gantaki|बजे|గంటలకు|గంటకు|o clock)")]
    private static partial Regex TimeRegex();

    [GeneratedRegex(@"(?<!\d)(\d{1,2})[/-](\d{1,2})(?:[/-](\d{2,4}))?(?!\d)")]
    private static partial Regex DateRegex();

    internal static string? FindWhen(string t, DateTime today)
    {
        var parts = new List<string>();

        var dm = DateRegex().Match(t);
        if (dm.Success && int.TryParse(dm.Groups[1].Value, out var d) && int.TryParse(dm.Groups[2].Value, out var mo) && d is >= 1 and <= 31 && mo is >= 1 and <= 12)
        {
            int y = today.Year;
            if (dm.Groups[3].Success && int.TryParse(dm.Groups[3].Value, out var yy)) y = yy < 100 ? 2000 + yy : yy;
            try { parts.Add(new DateTime(y, mo, d).ToString("d MMM yyyy", CultureInfo.InvariantCulture)); } catch (ArgumentOutOfRangeException) { }
        }
        else
        {
            foreach (var (words, ago) in RelativeDays)
            {
                if (words.Any(w => ContainsWord(t, TextNormalizer.NormalizePattern(w))))
                {
                    var label = ago switch { 0 => "Today", 1 => "Yesterday", _ => "Day before yesterday" };
                    parts.Add($"{label} ({today.AddDays(-ago).ToString("d MMM yyyy", CultureInfo.InvariantCulture)})");
                    break;
                }
            }
        }

        foreach (var (words, label) in DayParts)
        {
            if (words.Any(w => ContainsWord(t, TextNormalizer.NormalizePattern(w)))) { parts.Add(label); break; }
        }

        var tm = TimeRegex().Match(t);
        if (tm.Success)
        {
            var suffix = tm.Groups[3].Value.Replace(" ", "") switch { "am" => " am", "pm" => " pm", _ => "" };
            var mins = tm.Groups[2].Success ? ":" + tm.Groups[2].Value : "";
            parts.Add($"about {tm.Groups[1].Value}{mins}{suffix}".TrimEnd());
        }

        return parts.Count == 0 ? null : string.Join(", ", parts);
    }

    // ---------- how ----------

    private static readonly (string[] Words, string Label)[] Channels =
    [
        (["video call", "video calling", "skype", "వీడియో కాల్", "వీడియో", "वीडियो कॉल", "वीडियो"], "Video call"),
        (["whatsapp", "whats app", "watsapp", "వాట్సాప్", "వాట్సప్", "व्हाट्सएप", "वॉट्सऐप", "व्हाट्सऐप"], "WhatsApp"),
        (["sms", "text message", "message", "msg", "మెసేజ్", "సందేశం", "मैसेज", "संदेश"], "SMS / message"),
        (["email", "e mail", "mail", "ఈమెయిల్", "ईमेल"], "Email"),
        (["link", "website", "లింక్", "लिंक"], "Link / website"),
        (["call", "called", "phone", "ఫోన్", "కాల్", "फोन", "कॉल"], "Phone call"),
    ];

    internal static string? FindHow(string t)
    {
        foreach (var (words, label) in Channels)
        {
            if (words.Any(w => ContainsWord(t, TextNormalizer.NormalizePattern(w)))) return label;
        }
        return null;
    }

    private static bool ContainsWord(string text, string pattern) =>
        pattern.Length > 0 && RulesEngine.FindAll(text, pattern).Any();
}
