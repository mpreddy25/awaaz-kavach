# Awaaz Kavach (Scam Guard)

**A voice-first scam shield for India's elders. Speak what happened, hear what to do.**

**Live demo:** https://mpreddy25.github.io/awaaz-kavach/ (Chrome or Edge, allow the microphone)

Built for the *India Runs on Voice* hackathon (Scaler × Wispr Flow), Round 2. Theme: **Everyday access for all**.

> *Awaaz* = voice. *Kavach* = shield.

## The problem

Older and first-time smartphone users in India are targeted by phone and message scams: a fake bank officer asking for an OTP, a "parcel held, pay a fee" message, a threat of "digital arrest". They are scared, rushed and alone, and most warnings are written text.

- India had nearly **138 million people aged 60+ in 2021**, projected to reach about **194 million by 2031** (NSO, *Elderly in India 2021*).
- The same report cites Census data showing only **28% of elderly women and 59% of elderly men are literate**, so on-screen warnings and typing fail many of them.
- Caller-ID spam labels judge the *number*. They miss fresh numbers, WhatsApp calls and video calls.

## The solution: Speak, Check, Act

1. **Speak.** The elder taps one big button and says what happened, in Telugu, Hindi or English (mixed speech is fine).
2. **Check.** The app repeats what it understood and asks for confirmation. Then it judges the *situation*, not the number, and answers by voice and in large text: **SCAM**, **BE CAREFUL** or **LIKELY SAFE**. When unsure it says BE CAREFUL, never LIKELY SAFE.
3. **Act.** The elder can alert a trusted family member and **speak a fraud report** that the app turns into a ready-to-review complaint draft, instead of typing a form.

## Build status

This table is the source of truth. "Done" means it works in a local build; the Docker column is checked by CI and the acceptance test.

| Area | Status |
|---|---|
| Docker one-command start, no keys needed | Done: verified locally and by CI on every push |
| Voice in (Telugu, Hindi, English) with confirm-before-judging and spoken yes/no | Built |
| Rules engine (no keys, runs in the browser) plus 83-sentence test set (18 in a caller's voice for Call Guard, 6 from the Gemini review) | Built: 83/83, 0 scams marked safe (`/accuracy` in the app) |
| Spoken and on-screen verdict cards with highlighted reasons | Built |
| Failure handling: silence retries, "No" retries, choice buttons, mic denied, unsupported browser, missing voice, typed input | Built |
| Voice fraud-report draft (date, channel, number, amount, description) | Built |
| Family alert: the family number is spoken once, then WhatsApp or SMS opens with the verdict and red-flag words ready; the elder presses Send (the app sends nothing itself) | Built |
| Call Guard (finale): "Listen to my call" listens to a call on speaker in the caller's language, judges the last 30 s, and on a hard scam pattern turns the screen red and says "Hang up"; auto-restart with a loop cap, never listens while speaking, sample call with no microphone | Built. Sample call verified in the browser; Android Chrome restart handling and the "cannot listen" fix (9 Dec) covered by tests/js, not yet on a real phone; live speaker-phone pickup not yet tested (Fri 11 Dec two-phone test) |
| Finale screens: first-run setup (language, family number, add-to-home-screen hint; offered on first visit, never forced), Home with two big buttons ("Check what happened", "Listen to my call") plus Call 1930, About and privacy page (history and the accuracy report live there) | Built, local (not pushed). Checked in the browser at desktop and phone width |
| Installable app (PWA): manifest, icons, service worker that caches the app shell so screens open offline; offline notice says listening needs the internet | Built, local (not pushed). Verified in headless Chrome: worker active, 52 files cached, Call Guard screen opens offline with the notice. Not yet checked under the GitHub Pages sub-path or installed on a phone |
| Android companion (`android/`, finale): pop-up warning on calls from unsaved numbers (never blocks), "Was that call suspicious?" after an answered call ends, opens the web app's check in the chosen language; test button for a one-phone demo. It cannot hear the call (Android keeps call audio private) | Built: debug APK (2.4 MB) from `android/build-apk.ps1` in Docker, Android lint 0 errors. Not yet run on a phone or emulator. Go or no-go Fri 11 Dec; the web app stays the fallback |
| Pre-recorded prompts in the owner's voice | Supported; recordings not added yet |
| Optional LLM second opinion | Cut (see `docs/DECISIONS.md`) |
| Live demo link | Done: https://mpreddy25.github.io/awaaz-kavach/ (same build, published by CI) |

## Quick start

Available once the first build lands. You only need Docker.

```bash
git clone https://github.com/mpreddy25/awaaz-kavach.git
cd awaaz-kavach
docker compose up --build
# open http://localhost:8080 in Chrome or Edge
```

The app starts and shows its main screen **without any `.env` file or secret keys**. It needs none: speech uses the browser's built-in speech service and the scam check runs inside the browser. `.env.example` lists the only setting, `APP_PORT` (default 8080).

Voice input needs Chrome or Edge and microphone permission. `http://localhost` counts as a secure context, so the microphone works without HTTPS. Without a microphone, use the "Try an example" buttons, the choice buttons, or type.

### Run without Docker (developers)

```bash
dotnet run --project src/AwaazKavach.Web          # http://localhost:5092
dotnet run --project tests/AwaazKavach.Eval       # accuracy report; exit 1 if any scam is marked safe
```

## What it depends on, and what happens if it fails

| Dependency | Used for | If it fails or gets costly |
|---|---|---|
| Browser speech recognition (Chrome/Edge) | Voice in | Typed text box and large choice buttons |
| Browser speech synthesis | Voice out | Same text shown on screen in large type |
| Pre-recorded prompt audio (bundled) | Telugu/Hindi voice on devices without one | Browser voice, then on-screen text with a notice |
| Telephony provider (future, not built) | "Dial one number" for phones without the app | Not needed for the prototype |

## Honest limits

- It is an **advisor, not a guarantee**. It can be wrong, and it needs testing with real elders before launch.
- Browser speech recognition quality varies by accent and device. The app confirms what it heard before judging.
- Fraud reports are **drafts only**. Nothing is filed or sent. India has official fraud-reporting channels; the app helps the elder prepare what to say.
- The "dial one number" idea is the launch path, not part of this prototype.

## Roadmap

1. Real phone-number access through a telephony provider, so keypad phones work.
2. More languages, and more dialect testing with real speakers.
3. Family dashboard and trusted-contact setup.
4. Partnerships for reach: banks, senior citizen groups, cyber-awareness programmes.

## Project layout

| Path | What it is |
|---|---|
| `src/AwaazKavach.Core` | Rules engine, text normaliser (Telugu, Devanagari, Roman script), report extractor, yes/no parser, all copy in three languages, test set |
| `src/AwaazKavach.Web` | Blazor WebAssembly UI; `wwwroot/js/voice.js` wraps the Web Speech API (including Call Guard's continuous listening); `Pages/CallGuard.razor` is the Call Guard screen |
| `tests/AwaazKavach.Eval` | Accuracy runner and extractor self-checks |
| `Dockerfile`, `docker-compose.yml`, `deploy/nginx.conf` | One container: static files on nginx, port 8080 |
| `docs/` | Plan, decisions, progress, submission checklist |

## Sources

- NSO, *Elderly in India 2021*: https://ruralindiaonline.org/en/library/resource/elderly-in-india-2021/
- ThePrint coverage of the report: https://theprint.in/india/indias-elderly-population-to-rise-41-over-next-decade-to-touch-194-mn-in-2031-govt-report/710476/

## License

MIT. See `LICENSE`.
