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
| F1 Finale: Call Guard | Built (local, not pushed) | Sample call verified in browser; Gemini-reviewed (round 5); 83/83 tests, 0 scams safe; live speaker-phone pickup to be tested Fri 11 Dec |
| F2 Finale: setup, simpler Home, PWA, About | Built (local, not pushed) | Examples, confirm and typed fallback pass; offline app shell verified in headless Chrome; phone install and Pages sub-path not yet checked |

## Log

- 2026-12-09: Fixed "This browser cannot listen to a call" on Chrome for Android (owner report). Most likely cause: `js/voice.js` keeps the same name in every build and the service worker served it cache-first, so the first load after a deploy ran the new page with the old script; `awaaz.guardStart` was missing, the call threw, and the page mapped that error to "use Chrome or Edge". A link opened inside another app (WhatsApp, Facebook: an Android WebView with no speech recognition) gives the same message, so that case is now named too. Fixes: the worker fetches `js/` and `css/` network-first with no HTTP cache (offline still uses the cached copy); nginx sends `no-cache` for them; if the start call fails while the browser can listen, the page says Kavach was updated and shows a Reload button; in-app browsers get "open in Chrome". Android restarts: only a session that ends within 1 s with no words counts toward the 5-in-15-s cap, so phrase-by-phrase endings never stop the guard. On a phone, Call Guard shows a calm line pointing to a second phone or tablet, or to "Check what happened" after the call (te/hi REVIEW). New `tests/js/voice.test.mjs` (node --test, no packages, also in CI): 8 tests; 5 of them fail on the old voice.js. Results: 83/83, 0 scams called safe; Docker with no .env; `/guard` at phone width shows the hint; a removed `guardStart` shows the Reload message. Not verified on a real Android phone.

- 2026-12-08 (later): Finale screens built, local commits only. First-run setup at `/setup` (language, family number with validation, add-to-home-screen button or manual hint; offered on first visit by a card on Home, skippable, changeable from About). Home now shows two big buttons ("Check what happened", "Listen to my call") and Call 1930; history moved to the new About and privacy page, which also carries the live accuracy numbers, the 1930 helpline and a link to `/accuracy`. PWA: web manifest, PNG icons drawn from the shield mark, service worker that caches the app shell (paths resolved from the worker's scope so the Pages sub-path works; index.html skips the integrity check because Pages rewrites its base href), offline notice on Home and Call Guard. Results: 83/83, 0 scams called safe; Docker with no .env; OTP, parcel and prize examples give SCAM after Yes; typed "OTP for my own login, nobody called" gives BE CAREFUL; headless Chrome shows the worker active with 52 files cached and `/guard` opening offline with the notice. The in-app test browser refuses service workers, so the offline check used the laptop's Chrome in headless mode. Not verified: installing on a real phone, and the worker under the GitHub Pages sub-path (needs a push).

- 2026-12-08: Gemini (real, CLI 0.72.1) reviewed Call Guard and answered the jury/product questions (`docs/GEMINI-REVIEW.md` round 5). Fixed: takeover race, wake lock now held through the warning, stale stop reason, slower restart, two missed scam phrasings ("six digits", crime + video call), four Telugu/Hindi lines. Test set 77 -> 83, 83/83, 0 scams called safe. Docker rebuilt with no .env; English sample call still reaches the takeover. Still not pushed.

- 2026-12-07 (finale build, day 0): Call Guard built on main, local commits only (not pushed). Gemini CLI is not installed on this laptop, so the finale-plan review was a labelled self-critique (`docs/GEMINI-REVIEW.md`, round 4); it kept Call Guard as the headline and added a "caller speaks" language switch, caller-side request phrasing, a sample call with no microphone and a screen wake lock. Built: "Listen to my call" entry on the main screen, `/guard` screen, continuous recognition with auto-restart (stops after 5 restarts in 15 s), no listening while the app speaks, rolling 30 s window (`CallWindow`) judged on interim and final words, full-screen red takeover with highlighted words, spoken "Hang up" warning, Call 1930 and WhatsApp family alert. Test set 59 -> 77 sentences (18 caller-voice), 77/77, 0 scams called safe; Call Guard self-checks pass, including that each sample call fires on the OTP request when streamed word by word. Verified in the browser: entry card (desktop and phone width), English and Telugu sample calls reach the red takeover, "Done" returns home, mic-blocked path shows the friendly message, main flow OTP example -> Yes -> SCAM still works. **Not verified: live microphone pickup of a phone on speaker** (the test browser blocks the mic); that is the Fri 11 Dec two-phone test. Laptop check: Docker Desktop installed (started it), no .NET SDK, Node.js or Gemini CLI; builds and tests ran inside the .NET SDK container.

- 2026-11-28: Gemini review round 1 done and acted on (see `docs/GEMINI-REVIEW.md`): fixed a QR scam that was marked safe, added challan, power-cut and task-scam rules, spoken number words in reports, a yes/no nudge, gentler silence timeouts and two browser-bug guards. 59/59 tests, 0 scams marked safe. Deck PDF draft built from `docs/DECK.md` (`docs/deck/build_deck.py`). The owner reported the live microphone working at localhost:8080 on 27 Nov.

- 2026-11-27 evening: GO received. Installed .NET 10 SDK. Built Core (rules engine, normaliser, extractor, yes/no, copy), Web UI and accuracy runner. Verified in browser: Telugu OTP example -> confirm -> SCAM card with highlighted words -> family question -> typed report -> draft with date, WhatsApp, number, amount. Docker and CI files written. Waiting on: Docker Desktop (owner), Node.js + Gemini sign-in for reviews, native-speaker review of Telugu/Hindi copy.

- 2026-11-27: Project scaffold created (README, CLAUDE.md, docs). No application code yet.

## Acceptance test results

Record each run: date, machine, result, anything that failed.

- 2026-12-09, build laptop (Docker, no .env): `docker compose up --build -d` OK, `/healthz` ok, main screen and `/guard` load; `js/voice.js` served with `no-cache`; 83/83, 0 scams called safe; 8/8 voice-layer tests. Not covered: live microphone, real Android phone. **PASS.**
- 2026-12-08, build laptop (Docker, no .env): `docker compose up --build -d` OK, `/healthz` ok; main screen loads; OTP, parcel and prize examples -> Yes -> SCAM; typed fallback -> BE CAREFUL; `/setup`, `/about`, `/guard` load; 83/83, 0 scams called safe. Not covered: live microphone. **PASS.**
- 2026-12-07, build laptop (Windows 11, Docker 29.9.3, no .env, no local .NET SDK): `docker compose up --build -d` OK, `/healthz` ok, main screen and `/guard` deep link load. Telugu OTP example -> Yes -> SCAM. Call Guard sample call (English, Telugu) -> red takeover. Accuracy runner in the .NET SDK container: 77/77, 0 scams called safe, all self-checks pass. Not covered: live microphone. **PASS.**
- 2026-11-28, build laptop (Windows 11, Docker 29.9.3, no .env): `docker compose up --build -d` OK, container healthy, http://localhost:8080 shows the main screen. Examples: OTP call SCAM, parcel fee SCAM, prize SCAM, digital arrest SCAM. Confirm step (Yes) works. Typed fallback ("OTP for my own login, nobody called") gives BE CAREFUL. /accuracy deep link loads: 54/54, 0 scams called safe. Not covered: live microphone (blocked in the test browser). **PASS.**
- 2026-11-27, GitHub Actions (ubuntu-latest): accuracy runner, `docker compose build`, no-.env start and main-screen check. **PASS.**

