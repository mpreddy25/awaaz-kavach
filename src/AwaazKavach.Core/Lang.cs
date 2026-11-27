namespace AwaazKavach.Core;

/// <summary>The three languages the elder can choose. Telugu is the default.</summary>
public enum Lang { Te, Hi, En }

public static class LangInfo
{
    public static readonly Lang[] All = [Lang.Te, Lang.Hi, Lang.En];

    /// <summary>BCP 47 tag used for speech recognition and speech synthesis.</summary>
    public static string SpeechTag(this Lang lang) => lang switch
    {
        Lang.Te => "te-IN",
        Lang.Hi => "hi-IN",
        _ => "en-IN",
    };

    /// <summary>The language's own name, shown on the language buttons.</summary>
    public static string NativeName(this Lang lang) => lang switch
    {
        Lang.Te => "తెలుగు",
        Lang.Hi => "हिन्दी",
        _ => "English",
    };

    public static string Code(this Lang lang) => lang switch
    {
        Lang.Te => "te",
        Lang.Hi => "hi",
        _ => "en",
    };

    public static Lang Parse(string? code) => code?.Trim().ToLowerInvariant() switch
    {
        "hi" or "hi-in" => Lang.Hi,
        "en" or "en-in" => Lang.En,
        _ => Lang.Te,
    };
}

/// <summary>A piece of text available in all three languages.</summary>
public sealed record Tri(string Te, string Hi, string En)
{
    public string this[Lang lang] => lang switch
    {
        Lang.Te => Te,
        Lang.Hi => Hi,
        _ => En,
    };
}
