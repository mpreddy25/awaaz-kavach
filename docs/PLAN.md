# Plan: Round 2 build (27 to 30 Nov 2026)

Deadline: **Mon 30 Nov, 11:59 pm IST**, single submission. Plan to submit Monday afternoon. Times are targets; the order matters more than the clock.

## Milestones and acceptance criteria

| # | When | Milestone | Done when |
|---|---|---|---|
| M0 | Fri night / Sat early | Repo public, Docker boots | `docker compose up --build` on a clean machine shows a placeholder main screen with no keys; repo is public; README present |
| M1 | Sat morning | Voice loop and UI shell | Language buttons, big mic, live transcript, spoken greeting, typed fallback, bundled fonts |
| M2 | Sat afternoon | Rules engine and test set | 30+ utterances, runner prints accuracy, zero scams marked LIKELY_SAFE, reasons in 3 languages |
| M3 | Sat night | Confirm step and failure handling | Heard / Yes / No flow, retries, choice buttons, mic-denied path, example buttons |
| M4 | Sun morning | Act step | Family alert (simulated), voice fraud-report draft with extracted fields, history list |
| M5 | Sun afternoon | Polish and proof | Accessibility pass, animation polish, fresh-clone test by a friend, live link deployed, README status table updated |
| M6 | Sun night | Media | Demo recorded and uploaded, pitch deck PDF text-complete, rehearsed against `docs/SUBMISSION-CHECKLIST.md` |
| M7 | Mon morning | Buffer and submit | Final acceptance test, tag `round2-submission`, submit form, freeze main |

## Scope cuts if behind (in order)

1. Optional LLM second opinion.
2. History list.
3. Extra animation polish.

Never cut: Docker start without keys, the confirm step, failure handling, the test set.

## Risks to watch

- Telugu or Hindi voice missing on the grader's device: text fallback must be obvious.
- Speech recognition only in Chrome/Edge: the typed fallback and example buttons must be visible on first screen.
- Docker build slow or failing on a clean machine: test early (M0) and again at M5.
- Free host cold start: warm the live link before submitting.
