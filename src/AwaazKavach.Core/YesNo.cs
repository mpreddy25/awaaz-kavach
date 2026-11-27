namespace AwaazKavach.Core;

public enum Answer { Unknown, Yes, No }

/// <summary>Understands a spoken yes or no in Telugu, Hindi or English, in native or Roman script.</summary>
public static class YesNo
{
    private static readonly string[] NoWords =
    [
        "no", "nope", "not", "wrong", "incorrect", "nahi", "nahin", "nai", "na", "galat", "kaadu", "kadu", "ledu", "vaddu", "kaadandi",
        "కాదు", "లేదు", "వద్దు", "కాదండి", "తప్పు",
        "नहीं", "नही", "ना", "गलत",
    ];

    private static readonly string[] YesWords =
    [
        "yes", "yeah", "yep", "yup", "correct", "right", "ok", "okay", "haan", "haa", "han", "ha", "ji", "theek", "sahi",
        "avunu", "avnu", "aunu", "sare", "sari", "avunandi", "tell", "please",
        "అవును", "అవునండి", "సరే", "సరి", "హా", "హాఁ", "చెప్పండి",
        "हाँ", "हां", "हा", "जी", "सही", "ठीक", "बताइए", "बताओ",
    ];

    private static readonly string[] NoPatterns = NoWords.Select(TextNormalizer.NormalizePattern).ToArray();
    private static readonly string[] YesPatterns = YesWords.Select(TextNormalizer.NormalizePattern).ToArray();

    public static Answer Parse(string? text)
    {
        var norm = TextNormalizer.Normalize(text).Text;
        if (norm.Length == 0) return Answer.Unknown;

        // "No" wins over "yes" so that "nahi, sahi nahi hai" is a no.
        if (NoPatterns.Any(p => MatchesWord(norm, p))) return Answer.No;
        if (YesPatterns.Any(p => MatchesWord(norm, p))) return Answer.Yes;
        return Answer.Unknown;
    }

    /// <summary>Whole-word match for Latin, start-of-word match for Indic script (handles "అవునండి").</summary>
    private static bool MatchesWord(string text, string pattern)
    {
        bool ascii = pattern.All(c => c < 128);
        foreach (var word in text.Split(' '))
        {
            if (ascii ? word == pattern : word.StartsWith(pattern, StringComparison.Ordinal)) return true;
        }
        return false;
    }
}
