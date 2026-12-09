# Gemini review log

The owner asked for Gemini to be consulted on decisions and to review the build. Each round: the brief sent, Gemini's answer (summarised), and what was accepted or rejected and why. Outcomes also go into `docs/DECISIONS.md`.

## Round 1 brief (build review)

Sent with the repository as context (Gemini CLI run from the repo root).

> You are a hard-nosed hackathon judge and senior engineer. Review this repository: a voice-first scam checker for Indian elders (Telugu, Hindi, English), built in Blazor WebAssembly with the browser Web Speech API, a keyless rules engine in `src/AwaazKavach.Core`, and a one-container Docker start. Read `CLAUDE.md`, `docs/DECISIONS.md`, `docs/DECK.md`, `docs/DEMO-SCRIPT.md`, `src/AwaazKavach.Core/*.cs` and `src/AwaazKavach.Web/Pages/Home.razor.cs`.
>
> Answer briefly and concretely:
> 1. The three biggest risks to winning, each with a fix that fits in a few hours.
> 2. Scam utterances (Telugu, Hindi, English, Roman script) that the rules engine would get wrong. Give exact sentences and the verdict you expect.
> 3. Bugs or fragile spots in the voice flow (`voice.js`, `Home.razor.cs`): race conditions, stuck states, missing fallbacks.
> 4. Anything in the deck text that a judge would doubt, or a claim not backed by the build.
> 5. Any Telugu or Hindi line in `Copy.cs` that sounds unnatural, with a better version.
> Do not rewrite the project. Do not suggest adding an LLM to the core verdict.

## Round 1 outcome (28 Nov 2026)

Gemini scored the build 7.2/10: strong concept and risk reduction, but a live-demo minefield (silent Telugu voice on desktop Chrome) and rules tuned to our own test set.

| Gemini finding | Decision | What changed |
|---|---|---|
| "My son asked me to scan this QR code to receive his allowance" was marked **LIKELY_SAFE** | **Accept (critical).** A real dangerous miss: family context let a QR request through. | QR is now a warning sign on its own; QR plus any "receive / refund / allowance / cashback" word is SCAM. Test g-04, g-05 added. |
| Fake traffic e-challan with a payment link was only BE_CAREFUL | Accept | New CHALLAN group and CHALLAN_LINK rule (challan or court notice plus link, money or deadline). Test g-01. |
| Telugu "రాత్రికి లైట్లు తీసేస్తారు" (power cut tonight) missed | Accept | Colloquial cut-off verbs and "రాత్రికి", "शाम तक" deadlines added. Test g-02. |
| Telegram "hotel review, earn 3000 daily" task scam missed | Accept | Task and review scam words in Telugu, Hindi and English. Test g-03. |
| Amounts spoken as words ("యాభై వేలు", "पचास हजार") leave Amount empty | Accept | New `NumberWords` converts common number words to digits before extraction; three self-checks added. |
| Elders answer "avunu" while the read-back is still playing, so the answer is lost | Accept | If no yes/no is heard, the app says once "Say yes or no, or tap a button" and listens again. |
| 2 s silence cut-off is too aggressive for elders | Partly accept | 2.5 s for the main turn (brief says "about 2 s"), 4 s for the fraud report. |
| `InvalidStateError` on fast re-taps | Accept | `rec.start()` retried once after 250 ms. |
| Android TTS goes silent after cancel() then speak() | Accept | 60 ms pause before speaking. |
| Telugu voice missing on desktop Chrome; manifest empty | Accept the risk; fix is human | Demo to be recorded in Edge (has Telugu neural voices) or on Android. Owner to record the fixed prompts; list in `src/AwaazKavach.Web/wwwroot/audio/manifest.json`. Not generating clips with a third-party TTS service without the owner's say. |
| Deck: "being recorded" claim not backed by the build | Accept | Reworded to what exists: playback support, recordings not done. |
| Deck: phones block the mic during a call | Accept | Deck now says it is for right after the call, or for a message or link. |
| Deck: 100% on our own sentences looks overfitted | Accept | Deck calls it a synthetic baseline and names real-speech testing as next. |
| Copy: several Telugu/Hindi lines read as translations | Mostly accept | Safe headline, safe reason, OTP reason, low-confidence line and "no voice" line rewritten. We kept a read-back (not "listen again") because that is what the flow does. Native-speaker review still needed. |

Result after fixes: 59/59 test sentences, 0 scams marked safe; extractor self-checks pass.

## Round 2: deck review (28 Nov 2026)

Brief: judge the deck text against the organiser's four required topics, list the biggest gaps, flag unbacked claims, and check the comparison and future-scope slides. Gemini rated all four required topics "covered well".

| Gemini finding | Decision | What changed |
|---|---|---|
| Elders may not remember to open the app after a scary call | Accept | GTM: a printed "Ask Kavach" sticker with QR for the back of the phone. Future scope already has the hang-up prompt. |
| Accuracy is on developer-written text | Accept the point, reject the suggested fix | Gemini suggested writing "verified against 15 voice samples from local seniors". That has not happened, so we did not claim it; the deck now names recording real elders' speech as the next step. |
| Needs a connection for speech recognition | Accept | Differences slide: the check works offline once loaded, only speech-to-text needs data. Future scope: fully offline on-device speech. |
| Will Blazor be slow on budget phones? | Accept, with a measured number | Architecture slide: about 3 MB compressed first load (measured from the published build), then cached. Gemini's "5 MB" figure was not used. |
| Bank value is not quantified | Partly accept | Market slide explains why banks benefit (faster 1930 reporting, fewer OTP leaks) without inventing a number. |
| Revenue from banks is unproven | Accept | Labelled "planned; no partners signed yet". |
| "No cost per question" ignores the browser speech service | Accept | Dependencies row says the service is free today but needs a connection and could change terms. |
| Truecaller also flags new numbers from calling patterns | Accept | Comparison row rewritten to be fair. |
| Dial-one-number has real cost and engineering effort | Accept | Future scope now says it has per-minute and speech costs and waits for a funded partner. |

## Round 3: Gemini as the AI shortlisting reviewer (28 Nov 2026)

Brief: score the deck text as the Round 3 shortlisting reviewer would, against the organiser's required topics. Result: Problem and solution 10, Addressable market 9, Dependencies and risks 10, Go-to-market 8, Voice-first fit 10, Originality 9, Credibility 10, **Overall 9.5, shortlist: yes**. No sentence flagged as hurting credibility.

| Suggestion | Decision |
|---|---|
| Link the live accuracy report | Accept |
| Describe Bhashini as the Government of India's platform | Accept the description; rejected the added claim of "no commercial API risk" |
| Add a privacy-first point to the summary | Accept, qualified: speech-to-text still uses the browser's speech service |
| Family needs no new app to get the alert | Accept |
| "10,000 families verified via install analytics" | Reject: no analytics are built, so it would be an untrue claim |

## Round 4: finale plan (7 Dec 2026), self-critique in place of Gemini

**Gemini was not run for this round.** The build laptop has no Node.js and no Gemini CLI, so the round could not be held without a new install and sign-in. As the brief allows, Claude wrote a strict self-critique against the same brief instead. It is labelled as such and should not be quoted as an outside review. If the owner installs Node.js and the Gemini CLI, this brief can be re-run unchanged.

### Brief (as it would have been sent)

> You are a hard-nosed judge for the Scaler x Wispr Flow "India Runs on Voice" finale; the jury is 5 investors/founders plus MoneyControl, Microsoft and Scaler. Read CLAUDE.md, docs/FINALE-PLAN.md, docs/DECK.md and src/AwaazKavach.Web/wwwroot/js/voice.js. 1) Is Call Guard the right headline feature for a top-15 finish, or is there a better one buildable in 3 days by one developer with no keys or paid services? 2) Technical risks of Call Guard with Chrome Web Speech on a laptop listening to a phone on speaker (continuous recognition, auto-restart, echo of the app's own voice, Telugu/Hindi), with fixes. 3) What "finished product" items would an investor jury notice most? 4) What in the 3-minute demo and business pitch would this jury find weak? 5) Top 5 risks to the day, ranked.

### Answer, summarised

1. **Headline feature.** Call Guard stays. It is the only candidate that changes the product's moment from *after* the call to *during* it, it reuses the tested rules engine, and it needs no key. The alternatives considered were weaker: "Check a message" (paste an SMS) is useful but looks like every other scam checker; a WhatsApp share-target needs a native app; a dial-in number needs paid telephony. **The weak spot is the device story:** on Android, another app normally cannot hear a cellular call, so Call Guard needs a second device (a family tablet or laptop) next to the phone on speaker. A judge will ask "who has two devices?". The honest answer: the live demo proves real-time detection in three languages; the production path is the dial-in or call-merge number already in future scope. Say this before they ask.
2. **Technical risks and fixes.**
   - Chrome ends continuous recognition after silence, about a minute of audio or a network blip. Fix: restart on `onend` while active, with a cap (more than 5 restarts in 15 s means stop and say so) so it can never loop.
   - The app hears itself. Fix: never listen while speaking; stop recognition before the warning is spoken, and pause and resume around any other speech.
   - Chrome rewrites interim text and resets its result list on every restart. Fix: keep our own rolling window of final segments with timestamps (last 30 s) plus the current interim, and judge that.
   - Judge on interim text, not only final, so the warning lands while the caller is still talking.
   - **Scammers often speak a different language from the elder** (a Hindi caller to a Telugu elder). One recogniser language per session will miss them. Fix: a "caller speaks" switch on the Call Guard screen, separate from the elder's language; the warning is still spoken in the elder's language.
   - The rules were written for an elder *describing* a call ("he asked for my OTP"); a caller says "OTP bata dijiye" or "read me the code". Fix: add caller-side request phrasing to the lexicon and test it with caller-voice sentences.
   - Phone audio on speaker is narrowband and Telugu recognition is weakest. Not fixable in code; measure it on Friday with two phones.
   - The laptop screen may sleep during a long call. Fix: Screen Wake Lock while listening.
3. **Finished-product items an investor jury notices:** the demo working first time; an install-to-home-screen app icon; Telugu and Hindi voice that sounds human (owner's recordings); a privacy line they can read ("nothing recorded or stored"); a real elder on video; a number for time-to-warning.
4. **Weak points in the demo and pitch.**
   - A judge reading a scam script from a second phone depends on hall noise, Wi-Fi and the judge's delivery. Have a recorded 20-second scam call ready to play from the phone, and an in-app "sample call" that streams a scripted call through the same detector with no microphone.
   - "Banks and insurers sponsor it" is unproven and generic. Name one concrete first buyer type (for example a bank's senior-citizen savings segment, or a housing society for retirees), the price shape, and say no partner is signed.
   - Elders use a scam checker rarely, so engagement looks low to an investor. Frame it as insurance: value is per scam stopped, not daily use.
   - Five segments in 3 minutes is crowded; the report-by-voice segment can shrink to 15 s.
5. **Top 5 risks to the day, ranked:** (1) no internet, so Chrome speech fails: own hotspot, sample call and typed input as fallbacks; (2) Call Guard cannot hear the speaker phone in a noisy hall: headset or phone held near the laptop mic, recorded clip, sample call; (3) "how does this work on the elder's own phone?" with no prepared answer; (4) no Telugu voice on the laptop: recorded prompts or Edge; (5) an on-day edit breaks the build: tag `finale-start`, freeze at 4 pm, keep a pre-built Docker image.

### Decisions

| Point | Decision | Why |
|---|---|---|
| Keep Call Guard as the headline | **Accept** | No stronger option fits 3 days, one developer and no keys. Build continues. |
| Second-device story must be said up front | **Accept** | It is true and a judge will find it; better to own it. Pitch line drafted for the owner. |
| Auto-restart with a loop cap | **Accept** | Built: restart on `onend`, stop after 5 restarts in 15 s with a visible message. |
| Never listen while speaking | **Accept** | Built: recognition stops before the warning; pause and resume around any other speech. |
| Own rolling 30 s window; judge interim text too | **Accept** | Built in `CallWindow` (Core), with self-checks in the accuracy runner. |
| "Caller speaks" language switch | **Accept** | Built. Default is the elder's language. |
| Caller-side request phrasing in the lexicon | **Accept** | Built, with 14 caller-voice scam sentences and 4 ordinary calls in the test set. |
| Screen Wake Lock while listening | **Accept** | Built; silently skipped where the browser lacks it. |
| In-app "sample call" with no microphone | **Accept** | Built: the same detector, fed a scripted call line by line. |
| Recorded scam-call clip for the demo | **Accept; owner task** | Needs a human voice; owner to record 20 s on a second phone. |
| Name a concrete first buyer in the pitch | **Accept; owner to decide** | Content for the owner; no partner may be claimed. |
| Time-to-warning number on screen | **Partly accept** | The screen shows how long it had been listening when it warned. True word-to-warning latency needs a stopwatch on Friday. |
| Shrink the report segment of the demo | **Accept; pitch change** | Proposed in DECISIONS; owner to approve. |

## Round 5: Gemini review of Call Guard, and the finale product questions (8 Dec 2026)

Real Gemini this time: Gemini CLI 0.72.1, run by Claude from the repo root in read-only plan mode (`--approval-mode plan`, folder trust skipped for the run only). The brief asked it to read the 4 unpushed Call Guard commits; the diff file sat in a git-ignored folder that Gemini refused to read, so it reviewed the changed source files directly (`voice.js`, `CallGuard.razor(.cs)`, `CallWindow.cs`, `GuardCopy.cs`, `Lexicon.cs`, `RulesEngine.cs`, `README.md`).

### Brief 1 (code)

> You are a hard-nosed senior engineer and hackathon judge. Review the Call Guard feature [...]. 1. Bugs, stuck states and race conditions in the Call Guard listening loop: auto-restart (onend), the restart-loop cap, the app hearing itself while speaking, the screen wake lock, mic denied, the takeover while JS callbacks are still arriving, the sample-call loop. 2. Scam-call utterances in Telugu, Hindi, English and Roman script that Call Guard would miss or false-alarm on, with exact sentences. 3. Telugu or Hindi lines in GuardCopy.cs that sound unnatural, with better versions. 4. Anything claimed in README.md that the build does not do. Do not suggest adding an LLM to the verdict.

### Code findings and decisions

| Gemini finding | Decision | What changed |
|---|---|---|
| Takeover race: `Evaluate` awaits `StopMic()` before setting the Warning state, so a second callback can pass the check and trigger a second takeover | **Accept** | State is set before any await; later callbacks see Warning and stop. |
| Wake lock is released the moment the takeover starts, so the screen may dim while the elder reads "Hang up" | **Accept** | `guardStop(keepAwake)`: the takeover keeps the screen on until Done, Listen again or leaving the page. |
| `lastError` can carry over from an older recognition session and give the wrong stop reason | **Accept** | Cleared at the start of each session. |
| 300 ms restart delay is often too short for Chrome to release the microphone | **Accept** | 600 ms restart, 700 ms retry. Real effect only measurable on Friday. |
| Miss: "Sir, please tell me the six digits you received on your mobile" (no "OTP" said) | **Accept** | CRED learns "digits", "six digit", "the code", "కోడ్", "అంకెలు", "कोड", "अंकों". Test g5-01, g5-06. Bare "अंक" deliberately not added: it would match "अंकल" (uncle); test g5-05 guards that. |
| Miss: "మీ ఆధార్ నంబర్ నేరంతో ముడిపడి ఉంది. వీడియో కాల్ లో ఉండండి." | **Accept** | POLICE learns "crime", "నేరం", "अपराध", so crime + video call is POLICE_VIDEO. Test g5-02. |
| False alarm: "बेटा, मैं अस्पताल जा रही हूँ, एक्सीडेंट हुआ है, तुरंत पैसे भेजो" reaches SCAM | **Reject** | Deliberate. An urgent money request tied to an accident is the classic relative-in-trouble script; the advice (hang up, call the relative back on their known number) is right even when the call is real. Test g5-04 pins it as SCAM. |
| False alarm: "I will send the money now." reaches SCAM | **Reject (checked, wrong)** | URGENT has "right now", not bare "now"; the runner gives BE_CAREFUL. Test g5-03 pins it. |
| Telugu "మోసం మాటలు" sounds childish | **Accept** | "మోసపూరిత మాటలు". Native-speaker check still wanted. |
| Telugu "మళ్ళీ మళ్ళీ ఆగిపోతోంది" is clumsy | **Accept** | "మాటిమాటికీ ఆగిపోతోంది". |
| Hindi "स्पीकर पर डालिए" | **Accept, own wording** | "फ़ोन का स्पीकर ऑन कीजिए" (Gemini's suggestion had stray Telugu letters in it). |
| Telugu "అక్షరాలుగా" (into letters) | **Accept** | "రాతగా" (into writing). |
| README: "speaker-phone pickup not yet tested (Fri 11 Dec)" is a future claim | **Reject** | It says the opposite: not tested yet, test planned. |
| README: recordings missing | **Reject** | README already says "recordings not added yet". |
| README: Docker cannot prove mic behaviour | **Reject as a README fault** | True, and the README row already says live pickup is untested. |

Result: 83/83 test sentences (6 added from this review), 0 scams called safe, all Call Guard self-checks pass; Docker build with no .env starts; sample call still reaches the takeover in the browser.

### Brief 2 (product, jury)

> Finale jury: [the eight jurors]. Read CLAUDE.md, docs/FINALE-PLAN.md, docs/DECK.md and README.md. (a) Web app/PWA now versus a native Android app now, for a 13 Dec demo by one developer in 4 days; (b) the 4 to 6 screens the finished product should have, and what to cut; (c) the 5 hardest questions this jury will ask, with the best honest answer; (d) how it is clearly different from Truecaller, Google's scam detection in Phone by Google, and bank/UPI fraud alerts, fairly; (e) a credible 12-month roadmap and first paying customer, no invented partnerships or numbers.

### Gemini's answer, summarised, with Claude's view

- **(a) Platform:** PWA now; native Android in about 6 months. *Agree on PWA now.* **Disagree** with Gemini's reason for native later ("true background call screening, listening without speaker mode"): Android does not let ordinary third-party apps hear call audio (call-recording access was closed to them in Android 10 and the accessibility workaround is barred by Play policy). A native app could add an incoming-call overlay and number checks, not in-call listening. In-call protection without a second device needs the dial-in or call-merge number (telephony, a partner, per-minute cost).
- **(b) Screens:** Home with language and mic; confirm; verdict card; Call Guard; an action hub (1930, family, report); an accuracy "proof" page. Cut history, settings and "about". *Mostly agree;* keep history (built, costs nothing) and add a first-run setup (language and family number) from the finale plan.
- **(c) Hardest questions:** Pratik Poddar: what stops Google or Truecaller adding this? Chandra Ranganathan: cost of a false alarm that makes an elder ignore a real bank or police call. Suhas Motwani: why open an app instead of calling their child? Amar Srivastava: noise and the silence timeout in a loud home. Gajendra Jangid: who pays, since elders will not? Gemini's answers: Indic mixed-language scam patterns as the moat; SCAM only on hard patterns plus family alert; elders do not want to bother children; retries and choice buttons; banks or insurers license it for senior customers. *Agree on the questions.* The moat answer is weak as written; the honest one is that Google could build it, and the defensible parts are distribution through families and banks, Indic scam-script data from real elders, and the no-smartphone dial-in path.
- **(d) Differences:** Truecaller judges the number, Awaaz Kavach judges what is being asked; Phone by Google screening is strongest on Pixels and in English; bank and UPI alerts come after a payment starts, Awaaz Kavach acts during the conversation. *Agree in substance;* soften "Truecaller misses WhatsApp scams" to "a number's reputation cannot judge a new number's request", and check Google's current India coverage before saying it in the pitch.
- **(e) Roadmap:** 0 to 3 months a 100-family pilot in Hyderabad and human-voice prompts; 3 to 6 months native Android; 6 to 12 months Bhashini for more languages. First customer: a mid-sized private bank's senior-citizen savings segment, B2B licence at Rs 50 to 100 per active senior per year. *Plausible as a target,* but the price and Gemini's "20% fewer fraud claims" are assumptions, must be labelled so, and no bank may be named as a partner.

## Round 6: the owner's seven asks for the Android app (9 Dec 2026)

Real Gemini (CLI 0.72.1, plan mode, read-only), asked to answer as a senior Android engineer and finale judge. The brief listed the owner's seven asks after the two-phone test passed: (1) UI polish on every screen, including incoming and in-call; (2) our own full-screen caller warning, "put it on speaker", and a Listen button that transcribes the caller and alerts loudly on a scam; (3) an animated "AI is listening" visual (our own orb design, not Marvel's JARVIS) and transcripts saved on the device; (4) our own default Phone app; (5) after-call one-tap Report with two checkboxes, Awaaz Kavach (default on) and 1930; (6) the web features inside the app; (7) the APK downloadable from the website. Plus: is replacing the dialer wise 3 days before a live demo, and what is the most reliable way for a sideloaded app to hear a speakerphone call on Android 13 to 15.

### Gemini's answer, summarised

- **Build:** UI polish, one-tap Report with 1930, web features in a WebView, APK on the website. **Cut down:** full-screen warning plus the Listen button; the orb ("demo candy that proves the AI is working") with only the live snippet. **Defer:** the default dialer.
- **Dialer:** "pure insanity" 3 days out: emergency calls, Bluetooth SCO routing, the proximity sensor, dual-SIM choice and OEM in-call quirks all become ours. Stay a call-screening app and draw over the system dialer.
- **Hearing the call:** sideloaded apps cannot record the call downlink on 13 to 15; "the speakerphone trick" (AudioRecord from a foreground service picking up the loudspeaker) is "your only hope". Use the on-device recogniser; Telugu and Hindi models are often not downloaded, so pre-warm the demo phone.
- **Warning screen:** full-screen-intent notification over a draw-over-apps overlay; a pulsing red card, "SCAM LIKELY", one huge "Tap to Listen" button.
- **Transcripts:** local only, auto-delete after 24 hours unless kept as evidence for a report; pressing Listen is the consent; app-private storage, never a public folder.
- **Web inside the app:** WebView, but the Web Speech API is unreliable there; recognise speech natively and pass the text in through a JavaScript bridge.
- **Demo:** wow = mixed-language detection turning the orb red, the 1930 hand-over with the transcript as evidence, airplane-mode proof that nothing leaves the device. Embarrassments = "downloading language model" on stage, mic fights with the dialer giving silence, Android 13+ "restricted settings" blocking the accessibility switch.

### Accept / reject

| Gemini point | Decision | Why / what we do |
|---|---|---|
| Defer the default dialer | **Overruled by the owner** | The owner chose "Build our own dialer now" on 9 Dec knowing the risk. We take Gemini's list as the safety checklist: emergency numbers placed normally and never touched, dual-SIM account choice, audio routes, call waiting and hold/swap, the call survives any crash of our screen, and a one-tap way back to the phone's own dialer. |
| "AudioRecord from a foreground service will pick up the speaker" | **Reject as a claim, test it** | Android's own audio-sharing rules give ordinary apps silence while a call is active; the accessibility-service and in-call-app cases differ. The spike APK (branch `spike/incall-listen`) measures four paths on the owner's phone tonight; the Listen button uses only what that proves. |
| Full-screen-intent notification instead of an overlay | **Partly reject** | Android 14+ limits full-screen intents to calling and alarm apps. Once Kavach is the default dialer the incoming screen is ours, so the warning is part of it; no overlay or intent trick needed. Before the role is granted, the existing heads-up notification stays. |
| Orb shows only the live snippet; transcripts local, 24 h auto-delete unless kept as evidence; Listen = consent | **Accept** | Transcripts go to app-private storage, deleted after 24 hours unless attached to a saved report; a Delete all button on the history screen. |
| Native recognition plus a JavaScript bridge for the WebView | **Accept** | The in-app web screens get text from Android's recogniser; the browser path stays for the website. |
| Pre-warm Telugu and Hindi on-device models; know the restricted-settings path | **Accept** | Both go into `android/README.md` and the demo checklist. |
| Airplane-mode demo | **Reject for the call demo** | A call needs the network; the claim we can show is "the app has no internet permission". |

## Round 7 (10 Dec 2026): after the owner's Redmi Turbo 5 test of Android 0.2

Gemini CLI (`gemini-3-flash`; the Pro model's free-tier quota was used up). Brief: `.review/brief7.txt`. Inputs were the owner's findings: the phone-app role refused by HyperOS restricted settings, the header under the status bar, misaligned tabs, Recent and Contacts too thin, the wish to compete with Truecaller, the owner's Azure spam-server choice, and the question of preloading Truecaller, Airtel or Jio data. We also gave Gemini the TRAI 1600/140 rule we had verified.

**Gemini's view, in short:**
- A sideloaded APK cannot skip restricted settings. Only `adb install` avoids it. Guide the elder to App info › ⋮ › Allow restricted settings, and fall back to the call-screening role.
- Priorities: the insets fix; Telugu tabs with one line and auto-size; the 1600/140 badge; a Recent detail card; contact and SMS through the system intents (do not build editors); a cached cloud lookup; local block plus 1930 after the call.
- Do not auto-block on cloud flags. Do not scrape or sync contact books.
- Animations: a listening pulse, a red "curtain" on a scam with strong haptics, and a spring on important taps, all off with reduced motion.
- Server: plain SHA-256 of a phone number is reversible (the number space is small), so use a keyed HMAC with a server secret. Rate-limit installs, and watch for vengeance reports.
- Preloading Truecaller, Airtel or Jio data: not realistic and not legal (terms of service, IT Act). Use TRAI series and known spoof prefixes instead.

| Point | Decision | Why |
|---|---|---|
| Guided fix for restricted settings, plus fallback | **Accept** (built) | Settings shows the 3 steps with Open app info, Try again and Open default apps. The 0.1 warning (call-screening role) keeps working when the phone-app role is refused. `adb install` is noted in android/README.md as the developer route |
| Insets, Telugu tabs, Recent card, delegated contact and SMS intents | **Accept** (built) | Exactly the owner's findings. We use the phone's own editor and messaging app |
| 1600 shown as "Verified Bank/Govt" in green | **Reject the wording** | Caller ID can be spoofed and TRAI bars tagging. We show a neutral blue "1600 number: bank or government service line (TRAI). Still, never share an OTP or PIN." |
| No auto-blocking from cloud reports | **Accept** | Only the elder's own block list blocks a call |
| Keyed hash (HMAC) with a server secret | **Accept** (already the design) | The server never sees or stores a number in clear beyond the request itself |
| Rate limit 3 an hour | **Partly accept** | Tightened from 10 to 5 an hour and from 30 to 20 a day |
| Thresholds: grey for 1–2 reporters, amber from 3, red from 6 | **Reject for now** | The owner's brief sets caution from 1 and likely spam from 3. We show counts and reasons in words, and one device counts once. Revisit with real traffic |
| Seed the server with "top 50 scam numbers" from public complaints | **Reject** | No verified source. Labelling a real person's number as a scammer without evidence is a harm and a legal risk |
| Demo: inject a fake incoming call with `addNewIncomingCall` | **Reject** | That needs a self-managed ConnectionService. Kavach's "Demo: unknown call" already plays the screen without a call. scrcpy screen mirroring for the judges is a good idea (owner's choice) |
