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
