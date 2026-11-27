# Submission checklist

One submission only, by **Mon 30 Nov 2026, 11:59 pm IST**. Use "Save draft" on the form while preparing. Submit Monday afternoon, not at night.

## Form fields

- This build is: **An extension of my Round 1 idea**
- Project name: **Awaaz Kavach (Scam Guard)**
- Theme: **Everyday access for all**
- State: where the owner is based
- 1. Code on GitHub: public repo URL
- 2. YouTube demo: public or unlisted URL
- 3. Pitch deck: PDF up to 10 MB
- 4. Live link: optional
- Tick all four boxes only after every item below is true.

## Gate before submitting

- [ ] Repo is public. A clean clone works: `docker compose up --build`, open `http://localhost:8080`, main screen appears **with no `.env` file and no keys**.
- [ ] A friend (not the owner's machine) ran that test and it worked.
- [ ] 300+ lines of own code; git history shows work during the hackathon.
- [ ] README status table matches what actually works. Nothing is claimed that is not built.
- [ ] No secrets in the repo or its history (search for key patterns, check `.env` is ignored).
- [ ] Demo video is 3 minutes or less, public or unlisted, and plays when logged out.
- [ ] Pitch deck is a PDF, key points are text (not images), under 10 MB, covers all four required sections.
- [ ] Live link (if any) opens in a fresh browser, microphone permission works over HTTPS, and it was warmed up.
- [ ] Tag `round2-submission` on the final commit. After submitting, **freeze main**.
- [ ] Keep repo, video and live link public and working until **2 Dec**.

## Demo video script (3 minutes, hard limit)

| Time | Content |
|---|---|
| 0:00 to 0:20 | The problem: an elder, a scary call, an OTP request. One real statistic with source. |
| 0:20 to 1:50 | Live voice demo: speak in Telugu, app confirms what it heard, verdict card and spoken answer, family alert, spoken fraud report becoming a draft. |
| 1:50 to 2:20 | One failure case on purpose: silence or "No, that is wrong", showing the retry and the choice buttons. Then the no-keys start: `docker compose up`, main screen. |
| 2:20 to 2:50 | What it depends on and what happens if it fails; who it is for and how many; launch path. |
| 2:50 to 3:00 | One-line close. |

Rehearse once. Record in a quiet room. Show the product working, not slides.

## Pitch deck text outline (they read words)

Write each section as plain text, not text inside images.

1. **Problem and solution.** Who has the problem, how often it hurts, what the product does in three steps, why speaking is the way in.
2. **Who it is for.** Elders and first-time smartphone users. About 138 million people aged 60+ in 2021 and about 194 million projected by 2031 (NSO, Elderly in India 2021). Only 28% of elderly women and 59% of elderly men literate (Census figures cited in that report). State which segment is first (Telugu-speaking elders) and how big a realistic first wave is, clearly labelled as an estimate.
3. **What it depends on.** Browser speech recognition and synthesis; optional LLM API; hosting. For each: what it costs, what happens if it gets costly or stops (typed fallback, on-screen text, rules engine, Docker start). Say plainly what is not built yet (telephony).
4. **Launch plan.** First users, first channel, how it grows: family-first (adult children install and set up a parent), banks and senior citizen groups, cyber-awareness programmes. Cost control: rules engine free, LLM only as second opinion with a cap.

Add a short "Honest limits" line: advisor not a guarantee, needs testing with real elders.
