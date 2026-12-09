using AwaazKavach.Core;
using Microsoft.JSInterop;

namespace AwaazKavach.Web.Services;

public sealed record ListenResult(string Text, double Confidence, string Error)
{
    public bool IsEmpty => string.IsNullOrWhiteSpace(Text);
    /// <summary>Confidence is -1 when the browser did not report one; that is "unknown", not "low".</summary>
    public bool IsLowConfidence => Confidence >= 0 && Confidence < 0.6;
}

/// <summary>Mobile: a phone or tablet. InApp: an in-app browser (Android WebView, Facebook...), which usually has no speech recognition.</summary>
public sealed record VoiceSupport(bool Recognition, bool Synthesis, bool Secure, bool ReducedMotion, bool Mobile = false, bool InApp = false);

public enum SpeakOutcome { Clip, Tts, NoVoice, Off }

/// <summary>Wraps the browser Web Speech API (wwwroot/js/voice.js) as awaitable calls.</summary>
public sealed class VoiceService : IAsyncDisposable
{
    private readonly IJSRuntime _js;
    private DotNetObjectReference<VoiceService>? _ref;
    private TaskCompletionSource<ListenResult>? _pending;
    private Action<string>? _onInterim;

    public VoiceService(IJSRuntime js) => _js = js;

    public ValueTask<VoiceSupport> GetSupportAsync() => _js.InvokeAsync<VoiceSupport>("awaaz.supported");

    public async Task<ListenResult> ListenAsync(Lang lang, Action<string> onInterim, int silenceMs = 2000, int noSpeechMs = 6000, int maxMs = 25000)
    {
        _pending?.TrySetResult(new ListenResult("", -1, "aborted"));
        _pending = new TaskCompletionSource<ListenResult>(TaskCreationOptions.RunContinuationsAsynchronously);
        _onInterim = onInterim;
        _ref ??= DotNetObjectReference.Create(this);
        try
        {
            await _js.InvokeVoidAsync("awaaz.listen", _ref, lang.SpeechTag(), new { silenceMs, noSpeechMs, maxMs });
        }
        catch (JSException)
        {
            _pending.TrySetResult(new ListenResult("", -1, "unsupported"));
        }
        return await _pending.Task;
    }

    public async Task StopListeningAsync(bool abort = false)
    {
        try { await _js.InvokeVoidAsync("awaaz.stopListening", abort); } catch (JSException) { }
        if (abort) _pending?.TrySetResult(new ListenResult("", -1, "aborted"));
    }

    [JSInvokable]
    public void OnInterim(string text) => _onInterim?.Invoke(text);

    [JSInvokable]
    public void OnDone(string text, double confidence, string error) =>
        _pending?.TrySetResult(new ListenResult(text ?? "", confidence, error ?? ""));

    public async Task<SpeakOutcome> SpeakAsync(Lang lang, string text, string? clipKey = null, double rate = 0.92)
    {
        try
        {
            var r = await _js.InvokeAsync<string>("awaaz.speak", lang.SpeechTag(), text, clipKey, rate);
            return r switch { "clip" => SpeakOutcome.Clip, "tts" => SpeakOutcome.Tts, "novoice" => SpeakOutcome.NoVoice, _ => SpeakOutcome.Off };
        }
        catch (JSException) { return SpeakOutcome.Off; }
    }

    public async Task CancelSpeechAsync()
    {
        try { await _js.InvokeVoidAsync("awaaz.cancelSpeech"); } catch (JSException) { }
    }

    public async Task<string?> GetPrefAsync(string key)
    {
        try { return await _js.InvokeAsync<string?>("awaaz.getPref", key); } catch (JSException) { return null; }
    }

    public async Task SetPrefAsync(string key, string value)
    {
        try { await _js.InvokeVoidAsync("awaaz.setPref", key, value); } catch (JSException) { }
    }

    public async Task<bool> CopyAsync(string text)
    {
        try { return await _js.InvokeAsync<bool>("awaaz.copyText", text); } catch (JSException) { return false; }
    }

    public async Task PrintAsync()
    {
        try { await _js.InvokeVoidAsync("awaaz.print"); } catch (JSException) { }
    }

    public async Task FocusAsync(string id)
    {
        try { await _js.InvokeVoidAsync("awaaz.focus", id); } catch (JSException) { }
    }

    public async Task SetDocumentLangAsync(Lang lang)
    {
        try { await _js.InvokeVoidAsync("awaaz.setLang", lang.Code()); } catch (JSException) { }
    }

    public async ValueTask DisposeAsync()
    {
        await StopListeningAsync(abort: true);
        _ref?.Dispose();
    }
}

/// <summary>The last five checks, kept in memory only (gone when the tab closes).</summary>
public sealed class CheckHistory
{
    private readonly LinkedList<Judgement> _items = new();
    public IEnumerable<Judgement> Items => _items;
    public void Add(Judgement j)
    {
        _items.AddFirst(j);
        while (_items.Count > 5) _items.RemoveLast();
    }
}
