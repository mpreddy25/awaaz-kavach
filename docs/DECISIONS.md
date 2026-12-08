# Decisions log

Record each decision with the reason and who made it. Newest at the bottom.

| Date | Decision | Why | Decided by |
|---|---|---|---|
| 2026-11-27 | Extend Round 1 idea (Scam Guard) with a voice fraud-report step | Fits the brief ("forms by voice") and builds on a passed Round 1 | Owner and Claude |
| 2026-11-27 | Theme: Everyday access for all | Elders and accessibility; least crowded | Owner and Claude |
| 2026-11-27 | Repo name `awaaz-kavach` (public) | Meaningful, unique, matches product name | Proposed; owner to confirm |
| 2026-11-27 | Architecture A: Blazor WebAssembly static client served by nginx, one container, no API | Starts in seconds with no .NET runtime in the container; no keys anywhere; the same static build can go on a free static host with HTTPS and no cold start. B needs a live connection per user and suffers cold starts. | Claude (builder). Proposed; owner to mark Final |
| 2026-11-27 | Live link on GitHub Pages (no new account) | No cold start, HTTPS for the microphone. Needs base-href rewrite and 404 fallback. | Claude. Proposed; owner to approve publishing |
| 2026-11-27 | Cut the LLM second opinion; no API container, no keys at all | Critique accepted: adds a key, a cost and a risk of a hallucinated LIKELY_SAFE. Graders run with no keys anyway, so the rules engine is the product they see. One line in the deck as a future option. `.env.example` now lists only `APP_PORT`. | Claude. Proposed; owner to mark Final |
| 2026-11-27 | Cut "try the other language once on low confidence" | Critique accepted: hard to make reliable, invisible in a 3-minute demo. Low confidence (below 0.6) still triggers a slower read-back with a warning. Confidence 0 from Chrome is treated as unknown, not low. | Claude. Proposed |
| 2026-11-27 | Keep the history list (last 5, memory only) | Cheap (20 lines) and already built. First thing to drop if anything breaks. | Claude |
| 2026-11-27 | Rules engine reasons about intent, not keywords alone | A credential mentioned without anyone asking for it ("I got an OTP for my own login, nobody called") is BE_CAREFUL, not SCAM; LIKELY_SAFE needs a positive ordinary context (family, doctor, delivered). Matched phrases are highlighted in the transcript and the accuracy report is in the app at /accuracy. | Claude |
| 2026-11-27 | Spoken fraud report gets equal weight with the verdict | It is the step that matches the brief (a form filled by voice). Fields: category, date/time, channel, suspect number, amount, description, in the order of the national cybercrime portal. "Call 1930" on every SCAM and BE_CAREFUL card. | Claude, from critique |
| 2026-11-27 | Pre-recorded prompts supported, browser voice as fallback | Telugu voices are often missing on desktop Chrome. `wwwroot/audio/manifest.json` maps fixed prompts to recordings (owner's voice is best); missing clips fall back to the browser voice, then to on-screen text with a notice. | Claude, from critique |
| 2026-11-27 | CI on GitHub Actions runs the accuracy test and a no-.env Docker start | Proves the acceptance test on a clean Linux machine on every push, since the build laptop has no Docker yet. | Claude |

| 2026-11-28 | Gemini review round 1: accept 12 of 13 findings, one partly (silence timeout 2.5 s, not 3.5 s) | Details and reasons in `docs/GEMINI-REVIEW.md`. Most important: a QR-code scam framed as from "my son" was marked LIKELY_SAFE; fixed and covered by tests. | Claude, from Gemini review |

| 2026-11-28 | Family alert becomes real but stays free: WhatsApp (`wa.me`) and SMS (`sms:`) links prefilled with the verdict, the flagged words and the advice; family number spoken or typed once and remembered on the device | Owner approved. Replaces the simulated alert in CLAUDE.md. No accounts, keys or paid messaging; the elder presses Send in their own app, so the app never sends anything by itself. | Owner |
| 2026-11-28 | Deck slide "Why not just ask ChatGPT or Gemini?" | Owner's question. Answer: one button in their language, a fixed verdict with the words that gave it away, read-back before judging, the complaint draft, family alert, no account or per-question cost. Honest limit stated: the elder still has to open the app. | Owner and Claude |

| 2026-12-05 (revised 12-07) | Finale headline feature: "Call Guard" (listen to a scam call on speaker, warn the moment the caller asks for an OTP or threatens arrest), built 8 to 11 Dec, fallback "Check a message", go/no-go on Fri 11 Dec with a last check in the hall at 1:00 PM on the day | Reuses the rules engine; moves the product from after the call to during it; the gate stops an unreliable feature from reaching the demo | Claude. Proposed; owner to mark Final |
| 2026-12-05 | No LLM, accounts, keys or paid services at the finale | Same reasons as Round 2; nothing visible to gain in a short live demo | Claude. Proposed; owner to mark Final |
| 2026-12-07 | Feature work goes on main before 13 Dec; the day is for finishing, mentor feedback and the pitch. Replaces the 12-05 proposal to keep main frozen until the day | The 7 Dec finalist mail says Round 3 keeps building the Round 2 prototype into a finished product | Claude. Proposed; owner to mark Final |
| 2026-12-05 | Finale demo uses a headset mic and the owner's phone hotspot, never venue Wi-Fi alone | Chrome speech recognition needs the internet; a crowded hall defeats the laptop mic | Claude. Proposed; owner to mark Final |
| 2026-12-07 | Finale demo gives the business case a fixed 30 seconds (who pays, first 10,000 families, why now); failure handling moves to Q&A | 5 of 8 jurors are investors or founders | Claude. Proposed; owner to mark Final |
| 2026-12-07 | Do not use the finalist Emergent AI credits for the finale | Needs a new account and adds an AI model to a product whose strength is working with no keys | Claude. Proposed; owner to mark Final |

| 2026-12-07 | Finale-plan review done as a labelled self-critique, not by Gemini | Gemini CLI and Node.js are not installed on the build laptop; installing and signing in needs the owner. Brief and outcome in `docs/GEMINI-REVIEW.md` round 4; can be re-run with Gemini unchanged | Claude. Proposed |
| 2026-12-07 | Keep Call Guard as the headline; say the second-device limit in the pitch before a judge asks ("today it runs on a tablet or laptop next to the phone; the production path is the dial-in number") | On Android another app normally cannot hear a cellular call; owning the limit is better than being caught by it | Claude. Proposed; owner to mark Final |
| 2026-12-07 | Call Guard listens in the caller's language (switch on the screen, default the elder's), warns in the elder's language | Scam callers often speak Hindi or English to Telugu elders; one recogniser language per session | Claude. Proposed |
| 2026-12-07 | Call Guard triggers only on a hard (SCAM) pattern; softer signs show an amber "Watch out" line without interrupting | A false full-screen alarm during a real call would teach the elder to ignore it | Claude. Proposed |
| 2026-12-07 | Add an in-app "Play a sample scam call" that streams a scripted call through the same detector | The demo must work with no microphone, no internet and a noisy hall (CLAUDE.md "Try an example" rule) | Claude. Proposed |
| 2026-12-07 | Demo: shorten the report-by-voice segment to about 15 s; owner records a 20 s scam call on a second phone to play from speaker | Three minutes holds five segments only if one shrinks; a recording is steadier than a judge reading a script | Claude. Proposed; owner to approve |

| 2026-12-08 | Gemini round 5: accept 10 of 15 code findings (takeover race, wake lock kept during the warning, stale error, slower restart, "six digits" and crime + video misses, 4 copy fixes); reject 5 with evidence | Details in `docs/GEMINI-REVIEW.md` round 5. 83/83 tests, 0 scams called safe | Claude, from Gemini review |
| 2026-12-08 | Finale platform: PWA now; no native app before 13 Dec. A native app later adds an incoming-call overlay and number checks, not in-call listening (Android blocks call audio for ordinary apps) | Gemini and Claude agree on PWA now; Claude rejects Gemini's claim that native would allow background call listening | Claude. Proposed; owner to mark Final |

| 2026-12-08 | Finale product: an installable web app (PWA) now; a native Android app comes after the finale | One developer, four days; the PWA reuses the whole build and installs to the home screen. A native app later adds an incoming-call popup and number checks, not in-call listening | Claude, from the product plan (https://claude.ai/artifact/FvyoUzMaBSmmsC9Ecx3Au2). Proposed; owner to mark Final |
| 2026-12-08 | Five screens: first-run setup; Home with two big buttons ("Check what happened", "Listen to my call") plus Call 1930; Check; Call Guard; Act (Tell my family, Report it, Call 1930). History is kept but moves off Home; an About and privacy page replaces the accuracy link in the main navigation, and /accuracy stays reachable from About | One obvious action per screen for an elder; the proof stays one tap away for judges | Claude, from the product plan. Proposed; owner to mark Final |
| 2026-12-08 | No new features after Call Guard; only polish, setup, PWA and the About page | Four days left; every new feature is a new way to fail on stage | Claude, from the product plan. Proposed; owner to mark Final |
| 2026-12-08 | The pitch says up front that Call Guard needs a second device today, and that the dial-in phone line is the roadmap answer | Android does not let ordinary apps hear call audio; owning the limit beats being caught by it | Claude, from the product plan. Proposed; owner to mark Final |
| 2026-12-08 | Business: free for families; paid by banks, insurers or telecoms; the price is an estimate and no bank is named as a partner | Nothing is signed; a judge from MoneyControl or a VC will test any number or name | Claude, from the product plan. Proposed; owner to mark Final |

| 2026-12-08 | First-run setup is offered by a card on Home on the first visit, not forced as the first screen | The organiser's check is that the app opens on its main screen; a grader must not land on a form. Setup stays one tap away and can be changed later from About | Claude. Proposed |

## Still open

1. Owner: mark the proposed decisions above Final (or push back).
2. Owner: record the fixed prompts in Telugu and Hindi (list in `wwwroot/audio/manifest.json`).
3. Real-recogniser transcripts: speak 10 to 15 sentences per language into Chrome and add them to the test set.
