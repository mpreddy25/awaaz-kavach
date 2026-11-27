# Awaaz Kavach (Scam Guard)

**A voice-first scam shield for India's elders. Speak what happened, hear what to do.**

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

This table is the source of truth. Items are marked Done only when they work in the Docker build.

| Area | Status |
|---|---|
| Docker one-command start, no keys needed | Planned |
| Voice in (Telugu, Hindi, English) with confirm-before-judging | Planned |
| Rules engine (works with no keys) plus test set | Planned |
| Spoken and on-screen verdict cards | Planned |
| Voice fraud-report draft | Planned |
| Family alert (simulated, nothing is sent) | Planned |
| Optional LLM second opinion (needs a key) | Planned |
| Live demo link | Planned |

## Quick start

Available once the first build lands. You only need Docker.

```bash
git clone https://github.com/mpreddy25/awaaz-kavach.git
cd awaaz-kavach
docker compose up --build
# open http://localhost:8080 in Chrome or Edge
```

The app starts and shows its main screen **without any secret keys**. Features that need a key show "key not set" and fall back to the built-in rules engine. To enable them, copy `.env.example` to `.env` and fill in the values.

## What it depends on, and what happens if it fails

| Dependency | Used for | If it fails or gets costly |
|---|---|---|
| Browser speech recognition (Chrome/Edge) | Voice in | Typed text box and large choice buttons |
| Browser speech synthesis | Voice out | Same text shown on screen in large type |
| Optional LLM API | Second opinion on ambiguous cases | Rules engine decides; the app says AI mode is off |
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

See `docs/` for the plan, decisions, submission checklist and setup notes. `CLAUDE.md` is the working brief for the AI pair-programmer.

## Sources

- NSO, *Elderly in India 2021*: https://ruralindiaonline.org/en/library/resource/elderly-in-india-2021/
- ThePrint coverage of the report: https://theprint.in/india/indias-elderly-population-to-rise-41-over-next-decade-to-touch-194-mn-in-2031-govt-report/710476/

## License

MIT. See `LICENSE`.
