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
