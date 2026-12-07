namespace AwaazKavach.Core;

/// <summary>
/// Call Guard's memory of a live call: the caller's recent words, judged as one text.
/// The browser's recogniser rewrites interim text and forgets everything when it restarts,
/// so the window keeps its own list of final segments with the time they were heard,
/// drops anything older than <see cref="Span"/>, and adds the current interim text on top.
/// Nothing is stored beyond the window; nothing leaves the device from here.
/// </summary>
public sealed class CallWindow
{
    private readonly RulesEngine _engine;
    private readonly List<(DateTime At, string Text)> _finals = [];

    public CallWindow(RulesEngine engine, TimeSpan? span = null)
    {
        _engine = engine;
        Span = span ?? TimeSpan.FromSeconds(30);
    }

    /// <summary>How far back the window looks. 30 s covers a caller's whole "ask".</summary>
    public TimeSpan Span { get; }

    /// <summary>The words still being spoken (not final yet).</summary>
    public string Interim { get; private set; } = "";

    /// <summary>Every final segment heard this session, oldest first, for the on-screen transcript.</summary>
    public List<string> Heard { get; } = [];

    public void AddFinal(string text, DateTime now)
    {
        text = Clean(text);
        Interim = "";
        if (text.Length == 0) return;
        _finals.Add((now, text));
        Heard.Add(text);
        Trim(now);
    }

    public void SetInterim(string text) => Interim = Clean(text);

    public void Clear()
    {
        _finals.Clear();
        Heard.Clear();
        Interim = "";
    }

    /// <summary>The text that is judged: final segments inside the window, then the interim words.</summary>
    public string Text(DateTime now)
    {
        Trim(now);
        var parts = _finals.Select(f => f.Text).ToList();
        if (Interim.Length > 0) parts.Add(Interim);
        return string.Join(" ", parts);
    }

    /// <summary>Judge the window now. Empty windows are not judged.</summary>
    public Judgement? Judge(DateTime now)
    {
        var text = Text(now);
        return text.Length == 0 ? null : _engine.Judge(text);
    }

    private void Trim(DateTime now) => _finals.RemoveAll(f => now - f.At > Span);

    private static string Clean(string? text) =>
        string.Join(" ", (text ?? "").Split((char[]?)null, StringSplitOptions.RemoveEmptyEntries));
}
