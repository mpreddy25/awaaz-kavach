# Debate brief: paste this unchanged into each reviewer

Use the same text for Claude desktop and Gemini so both critique identical material. The owner relays the answers; the builder Claude logs the outcome in `docs/DECISIONS.md`.

---

## Context

I am a solo developer (senior .NET: C#, Web API, Blazor, SQL Server) entering the **India Runs on Voice** hackathon (Scaler x Wispr Flow), Round 2. I have until **30 Nov 2026, 11:59 pm IST** and one submission. About 3 days.

**Brief:** build a working voice-first prototype for India. The main task is done by speaking. Pick something people do today by typing, tapping or filling forms and make it work by voice. One core flow end to end, not a full product. Themes: civic services, healthcare, education, livelihoods and small business, everyday access for all.

**Submission rules:**
- Public GitHub repo with `docker-compose.yml`; the app must start and show its main screen with **no secret keys** ("key not set" is allowed); about 300+ lines of my own code written during the hackathon.
- YouTube demo, 3 minutes or less.
- Pitch deck PDF (they read the words, not the images): problem and solution; who and how many; what it depends on and what happens if it gets costly or stops working; launch plan.
- Optional live link (small bonus). Judging criteria for Round 2 have not been shown to me.

## My idea: Awaaz Kavach (Scam Guard)

Theme: everyday access for all. Users: elders and first-time smartphone users, many with low literacy, speaking Telugu, Hindi or English, often mixed.

Flow: **Speak** (one big button, spoken in their language) then **Check** (app repeats what it heard and asks yes/no, then judges the situation: SCAM / BE_CAREFUL / LIKELY_SAFE, spoken and shown in large type; unsure means BE_CAREFUL) then **Act** (simulated family alert; a spoken fraud report turned into a structured complaint draft).

Technical shape: Blazor, browser Web Speech API for speech in and out, a rules engine that works with no keys (English, Telugu and Hindi script plus Roman-script spellings), an optional LLM second opinion behind a key, a 30+ utterance test set, Docker one-command start, free live hosting.

Known weaknesses I already see: Truecaller and network spam alerts exist (my angle is content-based, voice-first, for elders); browser speech works reliably only in Chrome/Edge; a keyword rules engine can look thin; "dial one number" needs a paid telephony provider, so it is launch plan only.

## What I want from you

Be a hard critic. Do not be polite. Answer in this format:

1. **Verdict:** keep, change or replace the idea, in two sentences.
2. **Top 5 risks to winning**, ranked, each with a concrete fix.
3. **What a judge would find unconvincing** in a 3-minute demo and a text-only deck.
4. **What to cut and what to add**, assuming 3 days and one developer.
5. **Answers to my open questions:**
   1. Is the voice fraud-report step convincing, or does it dilute the focus?
   2. Is a rules engine plus test set enough, or must the demo show a visible LLM mode?
   3. Should I drop the "dial one number" story, or keep it as launch plan only?
   4. What is the single most memorable moment for the demo?
   5. Architecture A (Blazor WebAssembly static client, optional small API, free static host for the live link) or B (Blazor Server in one container)?
6. **A prediction:** what would you score this out of 10 for originality, feasibility, demo strength, and impact, and why?

If you think a different idea would win, name it, and say why it beats this one given the rules above.

---

## How to run the debate (owner)

1. Paste the brief into Claude desktop and Gemini separately.
2. Paste each reply to the builder Claude with the line: "Review this critique. Say what you accept and reject, and update the plan."
3. Optionally send the builder's response back to the reviewer for one rebuttal round. Stop after two rounds.
4. Time-box to a few hours. Building starts Saturday morning.
