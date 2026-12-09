using AwaazKavach.Core;
using AwaazKavach.Web.Services;
using Microsoft.AspNetCore.Components;
using Microsoft.JSInterop;

namespace AwaazKavach.Web.Pages;

public enum GuardState { Idle, Listening, Warning }

/// <summary>
/// Call Guard: the elder puts a call on speaker next to this device. The app listens continuously
/// in the caller's language, judges the last 30 seconds with the same rules engine as the main
/// screen, and on the first hard scam pattern takes over the screen and says "hang up".
/// It never listens while it speaks, and it never records or stores anything.
/// </summary>
public partial class CallGuard : IAsyncDisposable
{
    private const string LangPrefKey = "awaaz.lang";
    private const string FamilyPhoneKey = "awaaz.familyPhone";

    [Inject] private RulesEngine Engine { get; set; } = default!;
    [Inject] private VoiceService Voice { get; set; } = default!;
    [Inject] private CheckHistory History { get; set; } = default!;
    [Inject] private IJSRuntime JS { get; set; } = default!;
    [Inject] private NavigationManager Nav { get; set; } = default!;

    private Lang _lang = Lang.Te;        // the elder's language: everything shown and spoken
    private Lang _callerLang = Lang.Te;  // the language the recogniser listens for
    private GuardState _state = GuardState.Idle;
    private bool _ready;
    private bool _sample;                // a scripted call, no microphone
    private Tri? _notice;
    private bool _needsReload;           // the page is newer than the cached voice.js
    private VoiceSupport _support = new(true, true, true, false);

    private CallWindow _window = default!;
    private Judgement? _latest;          // the window's current judgement while listening
    private Judgement? _warning;         // the judgement that triggered the takeover
    private DateTime _startedAt;
    private int _warnedAfter;
    private string _familyPhone = "";

    private DotNetObjectReference<CallGuard>? _ref;
    private int _flow;                   // each user action starts a new flow; older async work stops quietly

    private string L(Tri t) => t[_lang];

    protected override void OnInitialized() => _window = new CallWindow(Engine);

    protected override async Task OnAfterRenderAsync(bool firstRender)
    {
        if (_state == GuardState.Warning) await FocusTakeover();
        if (!firstRender) return;
        _lang = LangInfo.Parse(await Voice.GetPrefAsync(LangPrefKey));
        _callerLang = _lang;
        _familyPhone = await Voice.GetPrefAsync(FamilyPhoneKey) ?? "";
        await Voice.SetDocumentLangAsync(_lang);
        _support = await Voice.GetSupportAsync();
        if (!_support.Recognition) _notice = _support.InApp ? GuardCopy.OpenInChrome : GuardCopy.NoBrowserSupport;
        _ready = true;
        StateHasChanged();
    }

    private bool _focused;
    private async Task FocusTakeover()
    {
        if (_focused) return;
        _focused = true;
        await Voice.FocusAsync("takeover");
    }

    // ---------- controls ----------

    private async Task SelectLanguage(Lang lang)
    {
        if (_state == GuardState.Idle && _callerLang == _lang) _callerLang = lang; // follow along until changed by hand
        _lang = lang;
        await Voice.SetPrefAsync(LangPrefKey, lang.Code());
        await Voice.SetDocumentLangAsync(lang);
    }

    private async Task ToggleListening()
    {
        if (_state == GuardState.Listening) await StopAll();
        else await StartListening();
    }

    private async Task StartListening()
    {
        int token = await NewFlow();
        Reset();
        _sample = false;
        StateHasChanged();

        // Speak first, then open the microphone, so the app never hears its own prompt.
        await Voice.SpeakAsync(_lang, L(GuardCopy.StartPrompt), "guard_start");
        if (token != _flow) return;

        _ref ??= DotNetObjectReference.Create(this);
        _state = GuardState.Listening;
        _startedAt = DateTime.Now;
        StateHasChanged();
        try { await JS.InvokeVoidAsync("awaaz.guardStart", _ref, _callerLang.SpeechTag()); }
        catch (JSException)
        {
            // The browser can listen (checked on load), so a missing awaaz.guardStart means an old,
            // cached voice.js under a newer page. Say so and offer a reload, never "use Chrome".
            if (_support.Recognition) await ShowReload();
            else await OnGuardStopped("unsupported");
        }
    }

    private async Task ShowReload()
    {
        _state = GuardState.Idle;
        _needsReload = true;
        _notice = GuardCopy.Updated;
        StateHasChanged();
        await Voice.SpeakAsync(_lang, L(_notice));
    }

    private void ReloadPage() => Nav.NavigateTo(Nav.Uri, forceLoad: true);

    private async Task PlaySample()
    {
        int token = await NewFlow();
        Reset();
        _sample = true;
        _state = GuardState.Listening;
        _startedAt = DateTime.Now;
        StateHasChanged();

        foreach (var line in GuardCopy.SampleCall(_callerLang))
        {
            await Task.Delay(700);
            // Words arrive one at a time, as the recogniser would show them.
            var words = line.Split(' ', StringSplitOptions.RemoveEmptyEntries);
            for (int i = 1; i <= words.Length; i++)
            {
                if (token != _flow || _state != GuardState.Listening) return;
                _window.SetInterim(string.Join(' ', words.Take(i)));
                if (await Evaluate(token)) return;
                StateHasChanged();
                await Task.Delay(180);
            }
            if (token != _flow || _state != GuardState.Listening) return;
            _window.AddFinal(line, DateTime.Now);
            if (await Evaluate(token)) return;
            StateHasChanged();
        }

        if (token == _flow && _state == GuardState.Listening)
        {
            _state = GuardState.Idle;
            StateHasChanged();
        }
    }

    private async Task ListenAgain()
    {
        if (_sample) await PlaySample();
        else await StartListening();
    }

    private async Task Done()
    {
        await StopAll();
        Nav.NavigateTo("");
    }

    private async Task StopAll()
    {
        await NewFlow();
        _state = GuardState.Idle;
        StateHasChanged();
    }

    // ---------- from voice.js ----------

    [JSInvokable]
    public Task OnGuardFinal(string text) => InvokeAsync(async () =>
    {
        if (_state != GuardState.Listening || _sample) return;
        _window.AddFinal(text, DateTime.Now);
        await Evaluate(_flow);
        StateHasChanged();
    });

    [JSInvokable]
    public Task OnGuardInterim(string text) => InvokeAsync(async () =>
    {
        if (_state != GuardState.Listening || _sample) return;
        _window.SetInterim(text);
        await Evaluate(_flow); // judge interim words too, so the warning lands while the caller is still talking
        StateHasChanged();
    });

    [JSInvokable]
    public void OnGuardRestart() { /* Chrome ended the session and voice.js reopened it; nothing to show. */ }

    [JSInvokable]
    public Task OnGuardStopped(string reason) => InvokeAsync(() =>
    {
        if (_state != GuardState.Listening || _sample) return;
        _state = GuardState.Idle;
        _notice = reason switch
        {
            "denied" or "nomic" => GuardCopy.MicProblem,
            "unsupported" => _support.InApp ? GuardCopy.OpenInChrome : GuardCopy.NoBrowserSupport,
            "network" or "language" => GuardCopy.NoService,
            _ => GuardCopy.RestartLoop,
        };
        StateHasChanged();
        _ = Voice.SpeakAsync(_lang, L(_notice));
    });

    // ---------- judging ----------

    /// <summary>Judge the window. Returns true when it took over the screen.</summary>
    private async Task<bool> Evaluate(int token)
    {
        if (token != _flow || _state != GuardState.Listening) return false;
        var j = _window.Judge(DateTime.Now);
        if (j is null) return false;
        _latest = j;
        if (j.Verdict != Verdict.Scam) return false;

        // Takeover. Change state first: callbacks that arrive during the awaits below must see it and stop.
        _state = GuardState.Warning;
        _warning = j;
        _warnedAfter = Math.Max(1, (int)Math.Round((DateTime.Now - _startedAt).TotalSeconds));
        _focused = false;
        // Close the microphone before speaking so the warning is not heard as the caller,
        // but keep the screen awake until the elder dismisses the warning.
        await StopMic(keepAwake: true);
        History.Add(j);
        StateHasChanged();
        if (token == _flow) await Voice.SpeakAsync(_lang, L(GuardCopy.Warning(j.PrimaryRule)), "guard_" + j.PrimaryRule);
        return true;
    }

    private bool IsCareful => _latest is { Verdict: Verdict.BeCareful } j && j.PrimaryRule != RulesEngine.UnsureRule;

    private bool IsCodeRule => _warning?.PrimaryRule is "CRED_REQUEST" or "REMOTE_APP" or "QR_SCAN";

    private string StatusClass => _state != GuardState.Listening ? "idle" : IsCareful ? "careful" : "listening";

    private string WhatsAppUrl
    {
        get
        {
            if (_warning is null) return "https://wa.me/";
            var words = _warning.Matches.Select(m => m.Text.Trim()).Where(w => w.Length > 0)
                .Distinct(StringComparer.OrdinalIgnoreCase).Take(4).ToList();
            var flagged = words.Count > 0 ? string.Join(", ", words) : L(_warning.Why);
            var text = string.Format(L(Copy.FamilyMessage), L(_warning.Headline), flagged, L(GuardCopy.HangUp) + ".");
            var digits = new string(_familyPhone.Where(char.IsDigit).ToArray());
            return (digits.Length > 0 ? $"https://wa.me/{digits}" : "https://wa.me/") + "?text=" + Uri.EscapeDataString(text);
        }
    }

    // ---------- plumbing ----------

    private void Reset()
    {
        _window.Clear();
        _latest = null;
        _warning = null;
        _notice = null;
        _needsReload = false;
    }

    private async Task StopMic(bool keepAwake = false)
    {
        try { await JS.InvokeVoidAsync("awaaz.guardStop", keepAwake); } catch (JSException) { }
    }

    private async Task<int> NewFlow()
    {
        int token = ++_flow;
        await StopMic();
        await Voice.CancelSpeechAsync();
        return token;
    }

    public async ValueTask DisposeAsync()
    {
        _flow++;
        await StopMic();
        await Voice.CancelSpeechAsync();
        _ref?.Dispose();
    }
}
