# Progress log

Updated by Claude at every milestone. The owner reads this to follow along. Newest entry at the top.

## Status

| Milestone | Status | Notes |
|---|---|---|
| M0 Repo public, Docker boots | Done | Local Docker 29.9 and CI both pass with no .env |
| M1 Voice loop and UI shell | Done (local) | Language buttons, big mic, live transcript, greeting, typed fallback. Fonts come from the device for now |
| M2 Rules engine and test set | Done | 54 sentences (10 adversarial), 54/54, 0 scams marked safe; also in-app at /accuracy |
| M3 Confirm step and failure handling | Done (local) | Spoken yes/no, retries, choice buttons, mic-denied path verified in browser |
| M4 Act step | Done (local) | Simulated family alert, spoken report to draft (verified: Telugu report filled all 5 fields), history |
| M5 Polish and proof, live link | Not started | |
| M6 Media: demo and deck | Not started | |
| M7 Buffer and submit | Not started | |

## Log

- 2026-11-28: Gemini review round 1 done and acted on (see `docs/GEMINI-REVIEW.md`): fixed a QR scam that was marked safe, added challan, power-cut and task-scam rules, spoken number words in reports, a yes/no nudge, gentler silence timeouts and two browser-bug guards. 59/59 tests, 0 scams marked safe. Deck PDF draft built from `docs/DECK.md` (`docs/deck/build_deck.py`). The owner reported the live microphone working at localhost:8080 on 27 Nov.

- 2026-11-27 evening: GO received. Installed .NET 10 SDK. Built Core (rules engine, normaliser, extractor, yes/no, copy), Web UI and accuracy runner. Verified in browser: Telugu OTP example -> confirm -> SCAM card with highlighted words -> family question -> typed report -> draft with date, WhatsApp, number, amount. Docker and CI files written. Waiting on: Docker Desktop (owner), Node.js + Gemini sign-in for reviews, native-speaker review of Telugu/Hindi copy.

- 2026-11-27: Project scaffold created (README, CLAUDE.md, docs). No application code yet.

## Acceptance test results

Record each run: date, machine, result, anything that failed.

- 2026-11-28, build laptop (Windows 11, Docker 29.9.3, no .env): `docker compose up --build -d` OK, container healthy, http://localhost:8080 shows the main screen. Examples: OTP call SCAM, parcel fee SCAM, prize SCAM, digital arrest SCAM. Confirm step (Yes) works. Typed fallback ("OTP for my own login, nobody called") gives BE CAREFUL. /accuracy deep link loads: 54/54, 0 scams called safe. Not covered: live microphone (blocked in the test browser). **PASS.**
- 2026-11-27, GitHub Actions (ubuntu-latest): accuracy runner, `docker compose build`, no-.env start and main-screen check. **PASS.**

