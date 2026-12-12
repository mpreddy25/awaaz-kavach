namespace AwaazKavach.Core;

public enum Verdict { Scam, BeCareful, LikelySafe }

public enum RuleStrength
{
    /// <summary>A hard scam pattern. Any hard rule means SCAM, and LIKELY_SAFE is impossible.</summary>
    Hard,
    /// <summary>A warning sign. Means BE_CAREFUL unless a hard rule also fires.</summary>
    Soft,
    /// <summary>Ordinary context. LIKELY_SAFE only when nothing else fires.</summary>
    Safe,
}

/// <summary>A rule fires when every one of its slots finds at least one term. A slot may list alternative groups ("ASK|LINK").</summary>
public sealed record Rule(string Id, RuleStrength Strength, params string[] Slots);

/// <summary>A matched phrase, as a span of the original (NFC) text.</summary>
public sealed record PhraseMatch(string Group, int Start, int Length, string Text);

public sealed record Judgement(
    Verdict Verdict,
    string PrimaryRule,
    IReadOnlyList<string> FiredRules,
    IReadOnlyList<PhraseMatch> Matches,
    string Transcript)
{
    public Tri Headline => Copy.Headline(Verdict);
    public Tri Reason => Copy.Reason(PrimaryRule);
    public Tri Action => Copy.Action(PrimaryRule);
    public Tri Why => Copy.Why(PrimaryRule);
}

/// <summary>
/// Keyless, offline scam judge. It runs entirely in the browser, so it keeps working
/// with no API key and no network. Design rules (from CLAUDE.md):
/// any hard pattern means SCAM; when unsure, BE_CAREFUL; never LIKELY_SAFE if a hard pattern appears.
/// </summary>
public sealed class RulesEngine
{
    /// <summary>Rules in priority order: the first hard rule that fires gives the spoken reason.</summary>
    public static readonly IReadOnlyList<Rule> Rules =
    [
        new("ARREST_THREAT", RuleStrength.Hard, "ARREST"),
        new("POLICE_VIDEO", RuleStrength.Hard, "POLICE", "VIDEO"),
        new("CRED_REQUEST", RuleStrength.Hard, "CRED", "ASK"),
        new("GOVT_CRED", RuleStrength.Hard, "GOVT", "CRED"),
        new("REMOTE_APP", RuleStrength.Hard, "APP"),
        new("PARCEL_FEE", RuleStrength.Hard, "PARCEL", "FEE_HELD"),
        new("PRIZE", RuleStrength.Hard, "PRIZE"),
        new("QR_SCAN", RuleStrength.Hard, "QR", "MONEY|RECEIVE"),
        new("CHALLAN_LINK", RuleStrength.Hard, "CHALLAN", "LINK|MONEY|DEADLINE|URGENT"),
        new("ACCOUNT_THREAT", RuleStrength.Hard, "BLOCK", "URGENT|ASK|LINK|APP|CRED|POLICE|DEADLINE"),
        new("PARCEL_POLICE", RuleStrength.Hard, "PARCEL", "POLICE|ARREST"),
        new("COP_HANDOFF", RuleStrength.Hard, "COP", "HANDOFF"),
        new("COP_MONEY", RuleStrength.Hard, "COP", "SEND", "AMOUNT"),
        new("LINK_DETAILS", RuleStrength.Hard, "LINK", "DETAILS|RECEIVE"),
        new("FAMILY_EMERGENCY", RuleStrength.Hard, "EMERGENCY", "SEND", "AMOUNT"),
        new("WRONG_TRANSFER", RuleStrength.Hard, "MISTAKE", "SEND"),
        new("ADVANCE_FEE", RuleStrength.Hard, "FEE_FIRST", "LURE"),
        new("URGENT_MONEY", RuleStrength.Hard, "MONEY", "URGENT"),
        new("EASY_MONEY", RuleStrength.Hard, "INVEST"),

        new("CRED_MENTION", RuleStrength.Soft, "CRED"),
        new("GOVT_UPDATE", RuleStrength.Soft, "GOVT", "VERIFY"),
        new("QR_SOFT", RuleStrength.Soft, "QR"),
        new("CHALLAN_SOFT", RuleStrength.Soft, "CHALLAN"),        new("POLICE_SOFT", RuleStrength.Soft, "POLICE"),
        new("BLOCK_SOFT", RuleStrength.Soft, "BLOCK"),
        new("LINK_SOFT", RuleStrength.Soft, "LINK"),
        new("MONEY_SOFT", RuleStrength.Soft, "MONEY"),
        new("UNKNOWN_SOFT", RuleStrength.Soft, "UNKNOWN"),
        new("BANK_SOFT", RuleStrength.Soft, "BANK"),

        new("SAFE_CONTEXT", RuleStrength.Safe, "SAFE"),
    ];

    public const string UnsureRule = "UNSURE";

    private readonly Dictionary<string, string[]> _patterns;

    public RulesEngine()
    {
        _patterns = Lexicon.Groups.ToDictionary(
            g => g.Key,
            g => g.Value.Select(TextNormalizer.NormalizePattern).Where(p => p.Length > 0).Distinct().ToArray());
    }

    public Judgement Judge(string? transcript)
    {
        var norm = TextNormalizer.Normalize(transcript);

        // Find every hit for every group once.
        var hits = new Dictionary<string, List<(int Start, int Length)>>();
        foreach (var (group, patterns) in _patterns)
        {
            var spans = new List<(int, int)>();
            foreach (var p in patterns) spans.AddRange(FindAll(norm.Text, p));
            if (spans.Count > 0) hits[group] = spans;
        }

        var fired = new List<Rule>();
        var usedGroups = new HashSet<string>();
        foreach (var rule in Rules)
        {
            var slotGroups = new List<string>();
            bool all = true;
            foreach (var slot in rule.Slots)
            {
                var found = slot.Split('|').Where(hits.ContainsKey).ToList();
                if (found.Count == 0) { all = false; break; }
                slotGroups.AddRange(found);
            }
            if (!all) continue;
            fired.Add(rule);
            foreach (var g in slotGroups) usedGroups.Add(g);
        }

        var hard = fired.FirstOrDefault(r => r.Strength == RuleStrength.Hard);
        var soft = fired.FirstOrDefault(r => r.Strength == RuleStrength.Soft);
        var safe = fired.FirstOrDefault(r => r.Strength == RuleStrength.Safe);

        Verdict verdict;
        string primary;
        if (hard is not null) { verdict = Verdict.Scam; primary = hard.Id; }
        else if (soft is not null) { verdict = Verdict.BeCareful; primary = soft.Id; }
        else if (safe is not null) { verdict = Verdict.LikelySafe; primary = safe.Id; }
        else { verdict = Verdict.BeCareful; primary = UnsureRule; }

        // Only highlight phrases from groups that took part in a verdict-relevant rule.
        var relevant = verdict switch
        {
            Verdict.Scam => fired.Where(r => r.Strength == RuleStrength.Hard),
            Verdict.BeCareful => fired.Where(r => r.Strength == RuleStrength.Soft),
            _ => fired.Where(r => r.Strength == RuleStrength.Safe),
        };
        var relevantGroups = relevant
            .SelectMany(r => r.Slots.SelectMany(s => s.Split('|')))
            .Where(hits.ContainsKey)
            .ToHashSet();

        var matches = new List<PhraseMatch>();
        foreach (var g in relevantGroups)
        {
            foreach (var (s, l) in hits[g])
            {
                var (os, ol) = norm.ToOriginal(s, l);
                if (ol > 0) matches.Add(new PhraseMatch(g, os, ol, norm.Original.Substring(os, ol)));
            }
        }

        return new Judgement(
            verdict,
            primary,
            fired.Select(r => r.Id).ToList(),
            MergeOverlaps(matches),
            norm.Original);
    }

    /// <summary>
    /// Latin-letter patterns need word boundaries (so "pin" does not match "spinning" or "pincode",
    /// but a plural "s" is allowed). Indic patterns match as substrings so suffixes still match.
    /// </summary>
    internal static IEnumerable<(int Start, int Length)> FindAll(string text, string pattern)
    {
        bool ascii = pattern.All(ch => ch < 128);
        int from = 0;
        while (from <= text.Length - pattern.Length)
        {
            int i = text.IndexOf(pattern, from, StringComparison.Ordinal);
            if (i < 0) yield break;
            int end = i + pattern.Length;
            if (!ascii)
            {
                yield return (i, pattern.Length);
            }
            else
            {
                bool leftOk = i == 0 || !IsAsciiWordChar(text[i - 1]);
                int rightIdx = end;
                if (rightIdx < text.Length && text[rightIdx] == 's') rightIdx++;
                bool rightOk = rightIdx >= text.Length || !IsAsciiWordChar(text[rightIdx]);
                if (leftOk && rightOk) yield return (i, rightIdx - i);
            }
            from = i + 1;
        }
    }

    private static bool IsAsciiWordChar(char c) => c is (>= 'a' and <= 'z') or (>= '0' and <= '9');

    private static List<PhraseMatch> MergeOverlaps(List<PhraseMatch> matches)
    {
        var ordered = matches.OrderBy(m => m.Start).ThenByDescending(m => m.Length).ToList();
        var result = new List<PhraseMatch>();
        foreach (var m in ordered)
        {
            if (result.Count > 0)
            {
                var last = result[^1];
                int lastEnd = last.Start + last.Length;
                if (m.Start < lastEnd)
                {
                    int end = Math.Max(lastEnd, m.Start + m.Length);
                    result[^1] = last with { Length = end - last.Start, Text = last.Text + m.Text[Math.Min(m.Text.Length, lastEnd - m.Start)..] };
                    continue;
                }
            }
            result.Add(m);
        }
        return result;
    }
}
