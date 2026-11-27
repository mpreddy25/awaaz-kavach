namespace AwaazKavach.Core;

/// <summary>
/// Speech recognisers often write spoken amounts as words ("యాభై వేలు", "पचास हजार", "fifty thousand")
/// instead of digits. This turns common number words into digits so the report extractor can read them.
/// Works on normalised text (see <see cref="TextNormalizer"/>), one whole word at a time.
/// </summary>
public static class NumberWords
{
    private static readonly Dictionary<string, string> Map = Build();

    private static Dictionary<string, string> Build()
    {
        var d = new Dictionary<string, string>(StringComparer.Ordinal);
        void Add(int n, params string[] words)
        {
            foreach (var w in words) d[TextNormalizer.NormalizePattern(w)] = n.ToString();
        }

        // English
        Add(1, "one"); Add(2, "two"); Add(3, "three"); Add(4, "four"); Add(5, "five"); Add(6, "six"); Add(7, "seven");
        Add(8, "eight"); Add(9, "nine"); Add(10, "ten"); Add(15, "fifteen"); Add(20, "twenty"); Add(25, "twenty-five");
        Add(30, "thirty"); Add(40, "forty"); Add(50, "fifty"); Add(60, "sixty"); Add(70, "seventy"); Add(80, "eighty");
        Add(90, "ninety"); Add(100, "hundred"); Add(0, "zero");

        // Hindi (Devanagari and Roman)
        Add(1, "एक", "ek"); Add(2, "दो", "do"); Add(3, "तीन", "teen"); Add(4, "चार", "char"); Add(5, "पांच", "पाँच", "paanch", "panch");
        Add(6, "छह", "छः", "chhah"); Add(7, "सात", "saat"); Add(8, "आठ", "aath"); Add(9, "नौ", "nau"); Add(10, "दस", "das");
        Add(15, "पंद्रह", "pandrah"); Add(20, "बीस", "bees"); Add(25, "पच्चीस", "pachchis", "pachees"); Add(30, "तीस", "tees");
        Add(40, "चालीस", "chalis"); Add(50, "पचास", "pachas"); Add(60, "साठ", "saath"); Add(70, "सत्तर", "sattar");
        Add(80, "अस्सी", "assi"); Add(90, "नब्बे", "nabbe"); Add(100, "सौ", "sau"); Add(1000, "हजार", "hazaar");

        // Telugu (script and Roman)
        Add(1, "ఒకటి", "ఒక", "okati"); Add(2, "రెండు", "rendu"); Add(3, "మూడు", "moodu", "mudu"); Add(4, "నాలుగు", "naalugu");
        Add(5, "ఐదు", "అయిదు", "aidu"); Add(6, "ఆరు", "aaru"); Add(7, "ఏడు", "edu"); Add(8, "ఎనిమిది", "enimidi");
        Add(9, "తొమ్మిది", "tommidi"); Add(10, "పది", "padi"); Add(15, "పదిహేను", "padihenu"); Add(20, "ఇరవై", "iravai");
        Add(25, "పాతిక", "ఇరవై ఐదు", "paatika"); Add(30, "ముప్పై", "muppai"); Add(40, "నలభై", "nalabhai"); Add(50, "యాభై", "yaabhai", "yabhai");
        Add(60, "అరవై", "aravai"); Add(70, "డెబ్బై", "debbai"); Add(80, "ఎనభై", "enabhai"); Add(90, "తొంభై", "tombhai");
        Add(100, "వంద", "vanda"); Add(1000, "వెయ్యి", "veyyi");

        // "hazaar"/"హజార్" alone already work as multipliers in ReportExtractor, so they are not mapped here
        d.Remove(TextNormalizer.NormalizePattern("हजार"));
        d.Remove("hazaar");
        // Roman "do" and "das" are too common as ordinary words in Hinglish ("kya karu", "paise do"): keep them out
        d.Remove("do");
        d.Remove("das");
        return d;
    }

    /// <summary>Replaces whole-word number words with digits. Keeps word count the same.</summary>
    public static string ToDigits(string normalizedText)
    {
        if (string.IsNullOrEmpty(normalizedText)) return normalizedText;
        var words = normalizedText.Split(' ');
        for (int i = 0; i < words.Length; i++)
        {
            if (Map.TryGetValue(words[i], out var digits)) words[i] = digits;
        }
        return string.Join(' ', words);
    }
}
