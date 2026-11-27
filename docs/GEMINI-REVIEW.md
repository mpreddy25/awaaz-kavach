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

## Round 1 outcome

Pending: Gemini CLI not yet installed on the build machine (needs Node.js and the owner's Google sign-in).
