using System.Globalization;
using System.Text;

namespace AwaazKavach.Core;

/// <summary>
/// Text after normalisation, plus a map from every normalised character back to its
/// position in the original text, so matched phrases can be highlighted in what the elder said.
/// </summary>
public sealed class NormalizedText
{
    public NormalizedText(string original, string text, int[] map)
    {
        Original = original;
        Text = text;
        Map = map;
    }

    /// <summary>The input after Unicode NFC composition (this is what the UI shows).</summary>
    public string Original { get; }

    /// <summary>Lower-case, punctuation folded to single spaces, joiners and nuktas removed.</summary>
    public string Text { get; }

    /// <summary>Map[i] is the index in <see cref="Original"/> of Text[i].</summary>
    public int[] Map { get; }

    /// <summary>Convert a span in <see cref="Text"/> into a span in <see cref="Original"/>.</summary>
    public (int Start, int Length) ToOriginal(int start, int length)
    {
        if (length <= 0 || Map.Length == 0) return (0, 0);
        int s = Map[Math.Clamp(start, 0, Map.Length - 1)];
        int e = Map[Math.Clamp(start + length - 1, 0, Map.Length - 1)];
        return (s, e - s + 1);
    }
}

/// <summary>
/// Normalises speech-recogniser output and typed text so that one pattern list can match
/// English, Telugu script, Devanagari and Roman-script spellings.
/// </summary>
public static class TextNormalizer
{
    public static NormalizedText Normalize(string? input)
    {
        string original = (input ?? string.Empty).Normalize(NormalizationForm.FormC);
        var sb = new StringBuilder(original.Length);
        var map = new List<int>(original.Length);
        bool lastWasSpace = true; // trims leading space

        for (int i = 0; i < original.Length; i++)
        {
            char c = FoldChar(original[i]);
            if (c == '\0') continue; // dropped character (joiner, nukta)

            // Keep "25,000", "1.5", "5:30" and "26/11" intact so amounts, times and dates can be read.
            bool numberPunct = c is ',' or '.' or ':' or '/' or '-'
                && i > 0 && i + 1 < original.Length
                && IsDigitLike(original[i - 1]) && IsDigitLike(original[i + 1]);

            if (!numberPunct && IsSeparator(c))
            {
                if (!lastWasSpace)
                {
                    sb.Append(' ');
                    map.Add(i);
                    lastWasSpace = true;
                }
                continue;
            }

            sb.Append(c);
            map.Add(i);
            lastWasSpace = false;
        }

        // trim trailing space
        if (sb.Length > 0 && sb[^1] == ' ')
        {
            sb.Length--;
            map.RemoveAt(map.Count - 1);
        }

        return new NormalizedText(original, sb.ToString(), map.ToArray());
    }

    /// <summary>Normalise a pattern the same way as input text.</summary>
    public static string NormalizePattern(string pattern) => Normalize(pattern).Text;

    private static bool IsDigitLike(char c) =>
        c is (>= '0' and <= '9') or (>= '०' and <= '९') or (>= '౦' and <= '౯');

    private static bool IsSeparator(char c)
    {
        if (char.IsWhiteSpace(c)) return true;
        var cat = CharUnicodeInfo.GetUnicodeCategory(c);
        return cat is UnicodeCategory.OtherPunctuation
            or UnicodeCategory.DashPunctuation
            or UnicodeCategory.OpenPunctuation
            or UnicodeCategory.ClosePunctuation
            or UnicodeCategory.InitialQuotePunctuation
            or UnicodeCategory.FinalQuotePunctuation
            or UnicodeCategory.ConnectorPunctuation
            || c is '।' or '॥';
    }

    /// <summary>Returns the folded character, or '\0' to drop it. Never expands one char into two.</summary>
    private static char FoldChar(char c)
    {
        switch (c)
        {
            case '​': // zero-width space
            case '‌': // zero-width non-joiner (common in Telugu: పాస్‌వర్డ్)
            case '‍': // zero-width joiner
            case '﻿':
            case '़': // Devanagari nukta: फ़ -> फ
                return '\0';
            case 'ँ': // Devanagari chandrabindu -> anusvara (माँगा == मांगा)
                return 'ं';
            case 'क़': return 'क'; // क़ -> क
            case 'ख़': return 'ख'; // ख़ -> ख
            case 'ग़': return 'ग'; // ग़ -> ग
            case 'ज़': return 'ज'; // ज़ -> ज
            case 'ड़': return 'ड'; // ड़ -> ड
            case 'ढ़': return 'ढ'; // ढ़ -> ढ
            case 'फ़': return 'फ'; // फ़ -> फ
            case 'य़': return 'य'; // य़ -> य
            case '₹': return '₹'; // keep the rupee sign
        }

        // Devanagari and Telugu digits -> ASCII digits
        if (c >= '०' && c <= '९') return (char)('0' + (c - '०'));
        if (c >= '౦' && c <= '౯') return (char)('0' + (c - '౦'));

        return char.ToLowerInvariant(c);
    }
}
