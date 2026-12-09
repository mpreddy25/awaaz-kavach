using AwaazKavach.Core;
using AwaazKavach.Web.Services;
using Microsoft.AspNetCore.Components;
using Microsoft.AspNetCore.Components.Web;

namespace AwaazKavach.Web.Pages;

public enum Step { Ready, Listening, Confirm, Verdict, Family, ReportListening, ReportDraft }

/// <summary>
/// The one core flow: Speak, Check, Act. Every voice step has a visible, tappable equivalent,
/// and every failure (silence, "no", mic denied, no voice, unsupported browser) has a way forward.
/// </summary>
public partial class Home : IAsyncDisposable
{
    private const string LangPrefKey = "awaaz.lang";

    [Inject] private RulesEngine Engine { get; set; } = default!;

    // Links from the Android companion: ?lang=te&from=call opens Home in that language,
    // straight on the check (no first-run card), after a call from an unknown number.
    [SupplyParameterFromQuery(Name = "lang")] public string? QueryLang { get; set; }
    [SupplyParameterFromQuery(Name = "from")] public string? QueryFrom { get; set; }
    [Inject] private VoiceService Voice { get; set; } = default!;
    [Inject] private CheckHistory History { get; set; } = default!;

    private Lang _lang = Lang.Te;
    private Step _step = Step.Ready;
    private VoiceSupport _support = new(true, true, true, false);
    private bool _ready;

    private string _live = "";          // live transcript while listening
    private string _heard = "";         // what the app will judge
    private bool _lowConfidence;
    private bool _speaking;
    private bool _isListening;          // the report mic is actually open
    private bool _listeningForAnswer;   // short listen for spoken yes / no
    private bool _greeted;

    private int _silenceMisses;
    private int _noMisses;
    private int _reportMisses;

    private bool _showChoices;
    private bool _showTyped;
    private string _typed = "";
    private Tri? _notice;               // friendly message after a failure
    private bool _noVoice;              // no speech-synthesis voice for this language

    private Judgement? _judgement;
    private bool _familyAsked;
    private ComplaintDraft? _draft;
    private bool _copied;

    private bool _showWelcome;          // first visit: offer the setup screen (never forced)
    public const string SetupDoneKey = "awaaz.setupDone";

    // Each user action starts a new "flow"; async chains from an older flow stop quietly.
    private int _flow;

    private string L(Tri t) => t[_lang];

    protected override async Task OnAfterRenderAsync(bool firstRender)
    {
        if (!firstRender) return;
        _support = await Voice.GetSupportAsync();
        _lang = LangInfo.Parse(await Voice.GetPrefAsync(LangPrefKey));
        if (!string.IsNullOrWhiteSpace(QueryLang))
        {
            _lang = LangInfo.Parse(QueryLang);
            await Voice.SetPrefAsync(LangPrefKey, _lang.Code());
        }
        await Voice.SetDocumentLangAsync(_lang);
        _showWelcome = QueryFrom != "call" && string.IsNullOrEmpty(await Voice.GetPrefAsync(SetupDoneKey));
        if (!_support.Recognition)
        {
            _notice = _support.InApp ? GuardCopy.OpenInChrome : Copy.Unsupported;
            _showChoices = true;
            _showTyped = true;
        }
        _ready = true;
        StateHasChanged();
    }

    private async Task DismissWelcome()
    {
        _showWelcome = false;
        await Voice.SetPrefAsync(SetupDoneKey, "skipped");
    }

    // ---------- language ----------

    private async Task SelectLanguage(Lang lang)
    {
        int token = await NewFlow();
        _lang = lang;
        _noVoice = false;
        if (_step is Step.Listening) _step = Step.Ready; // listening was cancelled by NewFlow
        if (_step is Step.ReportListening) _isListening = false;
        await Voice.SetPrefAsync(LangPrefKey, lang.Code());
        await Voice.SetDocumentLangAsync(lang);
        if (_step is Step.Ready)
        {
            _greeted = true;
            await Say(L(Copy.Greeting), token, clip: "greeting");
        }
    }

    // ---------- speak ----------

    private async Task OnMicPressed()
    {
        if (_step is Step.ReportListening && !_isListening)
        {
            int t = await NewFlow();
            _reportMisses = 0;
            await ListenReport(t);
            return;
        }

        if (_step is Step.Listening or Step.ReportListening)
        {
            // Second tap: stop now and use what was heard so far.
            await Voice.StopListeningAsync();
            return;
        }

        if (_step is Step.Ready or Step.Verdict or Step.Family or Step.ReportDraft)
        {
            int token = await NewFlow();
            ResetForNewCheck();
            if (!_greeted)
            {
                _greeted = true;
                if (!await Say(L(Copy.Greeting), token, clip: "greeting")) return;
            }
            await Listen(token);
        }
    }

    private async Task Listen(int token)
    {
        if (!_support.Recognition)
        {
            await Fallback(Copy.Unsupported, token, typed: true);
            return;
        }

        _step = Step.Listening;
        _live = "";
        StateHasChanged();

        // 2.5 s of silence ends the turn: elders pause mid-sentence, so a little longer than the usual 2 s.
        var result = await Voice.ListenAsync(_lang, OnInterim, silenceMs: 2500);
        if (token != _flow) return;

        switch (result.Error)
        {
            case "denied":
            case "nomic":
                await Fallback(Copy.MicDenied, token, typed: true);
                return;
            case "unsupported":
                _support = _support with { Recognition = false };
                await Fallback(Copy.Unsupported, token, typed: true);
                return;
            case "network":
            case "language":
                await Fallback(Copy.NetworkError, token, typed: true);
                return;
        }

        if (result.IsEmpty)
        {
            _silenceMisses++;
            if (_silenceMisses <= 2)
            {
                _notice = Copy.Silence;
                _step = Step.Ready;
                StateHasChanged();
                if (await Say(L(Copy.Silence), token, clip: "silence")) await Listen(token);
            }
            else
            {
                await Fallback(Copy.ChooseWhatHappened, token, typed: false);
            }
            return;
        }

        _silenceMisses = 0;
        _notice = null;
        await Confirm(result.Text, result.IsLowConfidence, token);
    }

    private void OnInterim(string text)
    {
        _live = text;
        _ = InvokeAsync(StateHasChanged);
    }

    // ---------- check: confirm what was heard ----------

    private async Task Confirm(string text, bool lowConfidence, int token)
    {
        _heard = text.Trim();
        _lowConfidence = lowConfidence;
        _step = Step.Confirm;
        StateHasChanged();

        var prompt = string.Format(L(Copy.ConfirmSpoken), _heard);
        if (lowConfidence) prompt = L(Copy.LowConfidence) + " " + prompt;
        if (!await Say(prompt, token, rate: lowConfidence ? 0.78 : 0.92)) return;

        var answer = await ListenForYesNo(token);
        if (token != _flow) return;
        if (answer == Answer.Unknown && _support.Recognition)
        {
            // Elders often answer while the prompt is still playing, so the answer is lost. Nudge once and listen again.
            if (!await Say(L(Copy.YesNoNudge), token, clip: "yesno_nudge")) return;
            answer = await ListenForYesNo(token);
            if (token != _flow) return;
        }
        if (answer == Answer.Yes) await OnConfirmYes();
        else if (answer == Answer.No) await OnConfirmNo();
        // Still unknown: the big Yes / No buttons stay on screen.
    }

    private async Task<Answer> ListenForYesNo(int token)
    {
        if (!_support.Recognition) return Answer.Unknown;
        _listeningForAnswer = true;
        StateHasChanged();
        var r = await Voice.ListenAsync(_lang, _ => { }, silenceMs: 1200, noSpeechMs: 5000, maxMs: 7000);
        if (token != _flow) return Answer.Unknown;
        _listeningForAnswer = false;
        StateHasChanged();
        return YesNo.Parse(r.Text);
    }

    private async Task OnConfirmYes()
    {
        int token = await NewFlow();
        await Judge(_heard, token);
    }

    private async Task OnConfirmNo()
    {
        int token = await NewFlow();
        _noMisses++;
        if (_noMisses >= 2)
        {
            await Fallback(Copy.ChooseWhatHappened, token, typed: false);
            return;
        }
        _notice = Copy.SayAgain;
        _step = Step.Ready;
        StateHasChanged();
        if (await Say(L(Copy.SayAgain), token, clip: "sayagain")) await Listen(token);
    }

    // ---------- check: judge ----------

    private async Task Judge(string text, int token)
    {
        _heard = text.Trim();
        _judgement = Engine.Judge(_heard);
        History.Add(_judgement);
        _familyAsked = _judgement.Verdict != Verdict.LikelySafe;
        _notice = null;
        _showChoices = false;
        _showTyped = false;
        _step = Step.Verdict;
        StateHasChanged();

        var spoken = L(_judgement.Reason) + " " + L(_judgement.Action);
        if (!await Say(spoken, token, clip: "v_" + _judgement.PrimaryRule)) return;

        if (_familyAsked)
        {
            if (!await Say(L(Copy.FamilyQuestion), token, clip: "family")) return;
            var answer = await ListenForYesNo(token);
            if (token != _flow) return;
            if (answer == Answer.Yes) await ShowFamily();
        }
    }

    // ---------- act: family alert ----------
    // The app never sends anything itself. It opens the elder's own WhatsApp or SMS app with the
    // message ready (wa.me / sms: links), and the elder presses Send. No account, key or paid service.

    private const string FamilyNameKey = "awaaz.familyName";
    private const string FamilyPhoneKey = "awaaz.familyPhone";
    private string _familyName = "";
    private string _familyPhone = "";     // "+91 98765 43210" style, or empty
    private bool _editingFamily;
    private string _typedFamilyPhone = "";
    private string _typedFamilyName = "";
    private bool _familyLoaded;

    private async Task LoadFamilyAsync()
    {
        if (_familyLoaded) return;
        _familyName = await Voice.GetPrefAsync(FamilyNameKey) ?? "";
        _familyPhone = await Voice.GetPrefAsync(FamilyPhoneKey) ?? "";
        _familyLoaded = true;
    }

    private async Task ShowFamily()
    {
        int token = await NewFlow();
        await LoadFamilyAsync();
        _editingFamily = false;
        _step = Step.Family;
        StateHasChanged();

        if (_familyPhone.Length > 0)
        {
            await Say(L(Copy.FamilyDone) + " " + L(Copy.FamilyReady), token, clip: "family_ready");
            return;
        }

        // No saved number yet: ask for it by voice; the WhatsApp button works without one too.
        if (!await Say(L(Copy.FamilyAskNumber), token, clip: "family_ask")) return;
        await ListenForFamilyNumber(token);
    }

    private async Task ListenForFamilyNumber(int token)
    {
        if (!_support.Recognition) { _editingFamily = true; StateHasChanged(); return; }
        _isListening = true;
        StateHasChanged();
        var r = await Voice.ListenAsync(_lang, t => { _typedFamilyPhone = t; _ = InvokeAsync(StateHasChanged); },
            silenceMs: 2500, noSpeechMs: 7000, maxMs: 20000);
        _isListening = false;
        if (token != _flow) return;
        var phone = ReportExtractor.FindPhoneInSpeech(r.Text);
        if (phone is null)
        {
            _editingFamily = true;
            _typedFamilyPhone = "";
            StateHasChanged();
            return;
        }
        await SaveFamilyAsync(phone, _familyName);
        await Say(L(Copy.FamilySaved), token, clip: "family_saved");
    }

    private async Task SpeakFamilyNumber()
    {
        int token = await NewFlow();
        await ListenForFamilyNumber(token);
    }

    private async Task SaveTypedFamily()
    {
        var phone = ReportExtractor.FindPhoneInSpeech(_typedFamilyPhone);
        if (phone is null) return;
        await SaveFamilyAsync(phone, _typedFamilyName.Trim());
    }

    private async Task SaveFamilyAsync(string phone, string name)
    {
        _familyPhone = phone;
        if (!string.IsNullOrWhiteSpace(name)) _familyName = name;
        _editingFamily = false;
        await Voice.SetPrefAsync(FamilyPhoneKey, _familyPhone);
        await Voice.SetPrefAsync(FamilyNameKey, _familyName);
        StateHasChanged();
    }

    private void EditFamily()
    {
        _typedFamilyName = _familyName;
        _typedFamilyPhone = _familyPhone;
        _editingFamily = true;
    }

    /// <summary>The alert in the elder's language: verdict, the words that gave it away, and the advice.</summary>
    private string FamilyMessageText
    {
        get
        {
            if (_judgement is null) return "";
            var words = _judgement.Matches.Select(m => m.Text.Trim()).Where(w => w.Length > 0)
                .Distinct(StringComparer.OrdinalIgnoreCase).Take(4).ToList();
            var flagged = words.Count > 0 ? string.Join(", ", words) : L(_judgement.Why);
            return string.Format(L(Copy.FamilyMessage), L(_judgement.Headline), flagged, L(_judgement.Action));
        }
    }

    private string FamilyDigits => new string(_familyPhone.Where(char.IsDigit).ToArray());

    private string WhatsAppUrl =>
        (FamilyDigits.Length > 0 ? $"https://wa.me/{FamilyDigits}" : "https://wa.me/") + "?text=" + Uri.EscapeDataString(FamilyMessageText);

    private string SmsUrl =>
        $"sms:{(FamilyDigits.Length > 0 ? "+" + FamilyDigits : "")}?&body={Uri.EscapeDataString(FamilyMessageText)}";

    // ---------- act: spoken fraud report -> complaint draft ----------

    private async Task StartReport()
    {
        int token = await NewFlow();
        _draft = null;
        _reportMisses = 0;
        _typed = "";
        _step = Step.ReportListening;
        _live = "";
        StateHasChanged();
        if (!await Say(L(Copy.ReportPrompt), token, clip: "report_prompt")) return;
        await ListenReport(token);
    }

    private async Task ListenReport(int token)
    {
        if (!_support.Recognition) { _showTyped = true; StateHasChanged(); return; }

        _step = Step.ReportListening;
        _live = "";
        StateHasChanged();
        _isListening = true;
        StateHasChanged();
        var r = await Voice.ListenAsync(_lang, OnInterim, silenceMs: 4000, noSpeechMs: 8000, maxMs: 60000);
        _isListening = false;
        if (token != _flow) return;

        if (r.IsEmpty)
        {
            _reportMisses++;
            _showTyped = true;
            if (r.Error is "denied" or "nomic" or "network" or "unsupported" || _reportMisses > 1)
            {
                _notice = r.Error is "denied" or "nomic" ? Copy.MicDenied : Copy.Silence;
                StateHasChanged();
                await Say(L(_notice), token);
                return;
            }
            if (await Say(L(Copy.Silence), token, clip: "silence")) await ListenReport(token);
            return;
        }

        await BuildDraft(r.Text, token);
    }

    private async Task BuildDraft(string spoken, int token)
    {
        _draft = ReportExtractor.Extract(spoken, _judgement?.PrimaryRule, DateTime.Now);
        _showTyped = false;
        _notice = null;
        _step = Step.ReportDraft;
        StateHasChanged();
        await Say(L(Copy.ReportReady), token, clip: "report_ready");
    }

    private async Task CopyDraft()
    {
        if (_draft is null) return;
        _copied = await Voice.CopyAsync(_draft.ToPlainText());
        StateHasChanged();
    }

    private Task PrintDraft() => Voice.PrintAsync();

    // ---------- fallbacks: choices, typing, examples ----------

    private async Task Fallback(Tri message, int token, bool typed)
    {
        _notice = message;
        _showChoices = true;
        _showTyped |= typed;
        _step = Step.Ready;
        StateHasChanged();
        await Say(L(message), token, clip: ClipFor(message));
    }

    private static string? ClipFor(Tri message) =>
        ReferenceEquals(message, Copy.MicDenied) ? "micdenied" :
        ReferenceEquals(message, Copy.ChooseWhatHappened) ? "choose" :
        ReferenceEquals(message, Copy.Unsupported) ? "unsupported" : null;

    private async Task PickChoice(string kind)
    {
        int token = await NewFlow();
        Tri? sample = kind switch
        {
            "otp" => Copy.SampleOtp,
            "parcel" => Copy.SampleParcel,
            "prize" => Copy.SamplePrize,
            "threat" => Copy.SampleThreat,
            _ => null,
        };
        if (sample is null)
        {
            _showTyped = true;
            StateHasChanged();
            await Voice.FocusAsync("typed-input");
            return;
        }
        await Judge(L(sample), token); // a tapped choice needs no read-back
    }

    private async Task TryExample(Tri sample)
    {
        int token = await NewFlow();
        ResetForNewCheck();
        _greeted = true;
        await Confirm(L(sample), lowConfidence: false, token);
    }

    private async Task SubmitTyped()
    {
        var text = _typed.Trim();
        if (text.Length == 0) return;
        int token = await NewFlow();
        _typed = "";
        if (_step is Step.ReportListening) await BuildDraft(text, token);
        else await Judge(text, token); // typed text needs no read-back
    }

    private async Task OnTypedKey(KeyboardEventArgs e)
    {
        if (e.Key == "Enter" && !e.ShiftKey) await SubmitTyped();
    }

    private async Task ShowTypedBox()
    {
        _showTyped = true;
        StateHasChanged();
        await Voice.FocusAsync("typed-input");
    }

    private async Task CheckAnother()
    {
        int token = await NewFlow();
        ResetForNewCheck();
        _greeted = true;
        await Listen(token);
    }

    private async Task GoHome()
    {
        await NewFlow();
        ResetForNewCheck();
        _step = Step.Ready;
    }

    private void ResetForNewCheck()
    {
        _silenceMisses = 0;
        _noMisses = 0;
        _notice = null;
        _showChoices = !_support.Recognition;
        _showTyped = !_support.Recognition;
        _heard = "";
        _live = "";
        _draft = null;
        _copied = false;
        _listeningForAnswer = false;
    }

    // ---------- plumbing ----------

    private async Task<int> NewFlow()
    {
        int token = ++_flow;
        _listeningForAnswer = false;
        _speaking = false;
        await Voice.StopListeningAsync(abort: true);
        await Voice.CancelSpeechAsync();
        return token;
    }

    /// <summary>Speak, unless the flow moved on. Returns false if the caller should stop.</summary>
    private async Task<bool> Say(string text, int token, double rate = 0.92, string? clip = null)
    {
        if (token != _flow) return false;
        _speaking = true;
        StateHasChanged();
        var outcome = await Voice.SpeakAsync(_lang, text, clip, rate);
        if (token != _flow) return false;
        _speaking = false;
        if (outcome == SpeakOutcome.NoVoice) _noVoice = true;
        StateHasChanged();
        return true;
    }

    private int StepIndex => _step switch
    {
        Step.Ready or Step.Listening => 0,
        Step.Confirm or Step.Verdict => 1,
        _ => 2,
    };

    private string VerdictClass => _judgement?.Verdict switch
    {
        Verdict.Scam => "scam",
        Verdict.BeCareful => "careful",
        _ => "safe",
    };

    private static string VerdictClassFor(Verdict v) => v switch
    {
        Verdict.Scam => "scam",
        Verdict.BeCareful => "careful",
        _ => "safe",
    };

    public async ValueTask DisposeAsync()
    {
        _flow++;
        await Voice.StopListeningAsync(abort: true);
        await Voice.CancelSpeechAsync();
    }
}
