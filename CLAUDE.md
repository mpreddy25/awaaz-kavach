# CLAUDE.md: Awaaz Kavach (Scam Guard)

Working brief for the Claude instance building this project. Read it fully before touching code, then read `docs/PLAN.md` and `docs/DECISIONS.md`.

## Mission and ownership

You own delivery of this hackathon entry: the product, the code quality, the UI/UX, the Docker start, the live link, the demo script and the pitch deck text. The owner (Prasanth) handles accounts, API keys, payments, the YouTube upload, the final form submission, and any decision that spends money. Ask the owner before: spending money, creating accounts, publishing anywhere outside this repo, or submitting the form.

**Goal: win Round 2.** Deadline: **Mon 30 Nov 2026, 11:59 pm IST**, one submission only. Internal targets: code-complete Sun night, submit Mon afternoon.

## Hard rules from the organiser (violating any can fail the build)

1. Public GitHub repo with `docker-compose.yml`. One command must start the app.
2. The app must start and show its **main screen with no secret keys**. A feature that needs a key shows "key not set".
3. Write your own code during the hackathon, **300+ lines or more**. A lightly edited starter template fails. Commit as you go so history shows the work.
4. Demo video on YouTube (public or unlisted), **3 minutes or less**, showing the product working.
5. Pitch deck as PDF (up to 10 MB). The reader reads **words, not pictures**: write key points as text. Cover: problem and solution; who it is for and how many; what it depends on and what happens if it gets costly or stops working; launch plan.
6. Live link is optional (small bonus, never a penalty). Keep GitHub, YouTube and the live link public and working until **2 Dec**.
7. The brief: the main task is done by speaking; take something people do today by typing, tapping or filling forms and make it work by voice. One core flow end to end, not a full product.

## Product

**Awaaz Kavach**: an elder speaks what happened (Telugu, Hindi, English, mixed), the app confirms what it heard, judges the situation, answers by voice and large text, offers a family alert and a spoken fraud report that becomes a complaint draft. Extension of the owner's Round 1 idea "Scam Guard". Theme: Everyday access for all.

### Core flow: Speak, Check, Act

1. Greeting spoken in the chosen language. Language chosen with three large buttons (Telugu default, remembered).
2. Huge mic button (120px or more). Live transcript and pulsing animation. Stop after about 2 s of silence.
3. App repeats what it understood, with big Yes / No buttons. Accept spoken yes/no too (yes, haan, avunu / no, nahi, kaadu).
4. On Yes: judge. Output `{ verdict: SCAM | BE_CAREFUL | LIKELY_SAFE, reason, action }`.
5. Speak and show the verdict (red / amber / green card with icon and text; never colour alone). Max two short sentences.
6. "Should I tell your family?" On Yes show a simulated alert. **Never send anything real.**
7. "Report it": elder speaks details once; the app extracts fields (what happened, caller number, amount lost, date and time, how contacted) into a draft complaint form for review. Draft only; never claim it is filed.
8. "Check another" returns to step 2.

### Failure handling (this is a scoring area, treat as core)

Silence or empty transcript after 6 s: say so and retry up to 2 times, then show choice buttons. "No" at confirm: ask again, after two misses show buttons (Asked for OTP / Parcel fee / Prize / Threat / Other). Low recognition confidence (below 0.6): confirm more slowly and try the other language once. Mixed language: handle Roman-script spellings. Mic denied or unsupported browser: friendly spoken and written message plus choice buttons plus typed input. No voice for the language: show text and use the closest voice, never fail silently. LLM or network failure: rules engine.

## Verdict rules (rules engine, no keys)

Any request for OTP, PIN, CVV or password; "parcel held, pay a fee"; arrest threats or "digital arrest"; prize or lottery claims; urgent money transfer; installing an app or remote-access tool means **SCAM**. When unsure: **BE_CAREFUL**. Never return LIKELY_SAFE if any hard pattern appears. Match English, Telugu script, Hindi script and Roman-script spellings. Reasons and actions come in all three languages. Build a **test set of 30+ utterances** across the three languages with expected verdicts, a runner, and an accuracy report. Target: zero scams marked LIKELY_SAFE. The owner will review Telugu and Hindi sentences for naturalness; flag any you are unsure about.

## UX/UI bar: rich, calm, trustworthy

- Mobile-first, works on desktop. Calm blue and white, generous spacing, one obvious action per screen.
- Body text 24px or larger on the main flow, contrast 4.5:1 or better, visible focus states, ARIA labels, respects `prefers-reduced-motion`.
- Motion that helps: live waveform or pulse while listening, smooth verdict reveal, progress dots for the flow. No clutter.
- A distinctive look (not a default template): a strong shield mark, a considered type scale, real Telugu and Devanagari typography.
- **Bundle fonts and assets in the repo.** Do not depend on a CDN at runtime; graders may be offline or behind a proxy.
- "Try an example" buttons (OTP call, parcel fee, prize message) so the demo works without a microphone.
- Small history of the last 5 checks, kept in memory only.
- Footer note: in production elders would dial one number with no app to install (launch path, not built).

## Architecture: proposed, settle in the debate and log in `docs/DECISIONS.md`

Two options. Recommendation is A, but argue it.

- **A. WASM-first.** Blazor WebAssembly client runs the rules engine and UI in the browser; Docker serves the static build behind nginx; an optional small ASP.NET Core API holds the LLM key and proxies the second opinion. Why: starts reliably, no .NET runtime to boot in the container, and the same static build can go on a free static host with HTTPS and no cold start for the live link.
- **B. Blazor Server, one container.** Simplest code path, but needs a persistent connection and a .NET host. On a free host with sleep it will have cold starts for first visitors.

Either way: JS interop for the Web Speech API, **no SQL Server container** (slow, license prompts, a common reason for "did not start"; use in-memory or SQLite if storage is needed), keys only from environment variables, never in the client bundle, never in git.

Match the .NET SDK and the Docker image tags to the LTS version installed on the build machine.

## Dependencies and fallbacks (feeds the pitch deck)

Browser speech recognition (Chrome/Edge) falls back to typed text and choice buttons. Browser speech synthesis falls back to on-screen text. Optional LLM falls back to the rules engine and the UI says AI mode is off. Hosting for the live link falls back to the repo's Docker start.

## Acceptance test (run before every push to main)

On a machine with only Docker: fresh clone, `docker compose up --build`, open `http://localhost:8080`, main screen appears with **no `.env` present**. Then: all three example buttons give the expected verdicts, the confirm step works, and typed fallback works. Record the result in `docs/PROGRESS.md`.

## Working agreement

- Small, frequent commits with clear messages. Update `docs/PROGRESS.md` at every milestone so the owner can follow along.
- Do not claim anything is built in the README, deck or video unless it works in the Docker build. The README status table is the source of truth.
- Never commit secrets. If a key is ever committed, tell the owner immediately so it can be revoked.
- Every external fact in the deck needs a source. Facts already verified are in `README.md`.
- If behind schedule, cut in this order: LLM second opinion, history list, extra polish. Never cut the failure handling or the Docker start.
- When the owner relays a critique from another model (Gemini or another Claude), summarise it, say what you accept and reject and why, and log the outcome in `docs/DECISIONS.md`.
