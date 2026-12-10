using System.Security.Cryptography;
using System.Text;

namespace AwaazKavach.Spam;

/// <summary>
/// One line of the shared spam list that phones keep for offline checks: a short public hash of
/// the number (the first 16 hex characters of SHA-256), its most reported type, how many people
/// reported it, and the verdict. "none" tells phones to drop the line.
/// </summary>
public sealed record ListEntry(string Hash, string Reason, int Reporters, string Verdict, DateTimeOffset Updated);

public static class PublicList
{
    /// <summary>The same prefix the Android app uses (SpamList.kt), so both compute the same hash.</summary>
    public const string Prefix = "awaaz-kavach/spamlist/v1:";
    public const int MaxPerReply = 20_000;
    /// <summary>Changes written while a sync runs are sent again next time rather than missed.</summary>
    public static readonly TimeSpan Overlap = TimeSpan.FromMinutes(5);

    /// <summary>
    /// Unlike the keyed hashes the reports are stored under, this hash has no secret: a phone must be
    /// able to compute it offline. Anyone can therefore test a number against the list, which only
    /// tells them that number was reported as spam (the purpose of the list). Reporters are never in it.
    /// </summary>
    public static string Hash(string e164) => Convert.ToHexStringLower(SHA256.HashData(Encoding.UTF8.GetBytes(Prefix + e164)))[..16];

    public static ListEntry FromSummary(string e164, LookupResult s, DateTimeOffset now) =>
        new(Hash(e164), s.TopReasons.Count > 0 ? s.TopReasons[0].Reason : "other", s.DistinctReporters, s.Verdict, now);
}
