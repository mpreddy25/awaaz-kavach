# Setup, git, accounts and keys

## 1. Build machine prerequisites

- Docker Desktop (running).
- .NET SDK, an LTS version. Use the same major version in the Docker image tags.
- Git, and the GitHub CLI (`gh`) if you want one-command repo creation.
- Chrome or Edge (the Web Speech API works reliably only there).
- Claude desktop, signed in with the account that will build.

## 2. Open the project in Claude desktop

1. Unzip `awaaz-kavach.zip` somewhere permanent, for example `C:\dev\awaaz-kavach`.
2. In Claude desktop, sign in with the building account and start a session whose working folder is that folder (menu names vary by version).
3. First message to give it: *"Read CLAUDE.md, docs/PLAN.md and docs/DECISIONS.md. Take ownership of this project and start with milestone M0."*
4. Keep a second window for the debate (Gemini). Use `docs/DEBATE-BRIEF.md`.

## 3. Create the public GitHub repo (PowerShell, in the project folder)

```powershell
git init -b main
git add .
git commit -m "chore: project scaffold, plan and docs"
gh auth login
gh repo create awaaz-kavach --public --source . --remote origin --push --description "Awaaz Kavach (Scam Guard): voice-first scam shield for India's elders. Scaler x Wispr Flow hackathon."
```

Without `gh`: create an empty public repo named `awaaz-kavach` on github.com (no README, no license, since the folder already has them), then:

```powershell
git remote add origin https://github.com/<your-username>/awaaz-kavach.git
git push -u origin main
```

Check `LICENSE`: the holder name is taken from your hackathon dashboard. Edit it if you prefer another name.

## 4. Keys, accounts and money

| Item | Needed? | Who | Notes |
|---|---|---|---|
| GitHub account | Yes | Owner | Public repo |
| YouTube channel | Yes | Owner | Upload demo as public or unlisted |
| Docker Desktop | Yes | Owner | On build machine and the friend's test machine |
| LLM API key (Gemini or other) | Optional | Owner | Second opinion only. Keep in a git-ignored `.env`. Set a spending cap. |
| Live hosting account | Optional | Owner | See below |
| Wispr Flow | Already set up | Owner | Use it to dictate prompts, drafts and commit messages |

Rules: keys live only in `.env` (git-ignored). Commit only `.env.example` with blank values. If a key ever reaches the public repo, revoke it at once. A public live link must never expose a key in the browser bundle, and any server-side key needs rate limiting.

## 5. Live link options (checked 27 Nov 2026; confirm current terms when you sign up)

The browser microphone needs HTTPS, so the live link must be served over HTTPS.

| Option | What I found | Fit |
|---|---|---|
| Free static host (for example GitHub Pages or Cloudflare Pages) | Not looked up in detail; confirm terms when you sign up. Fits only if the client runs entirely in the browser (architecture A). | Best: no cold start. Blazor WebAssembly on a repo subpath needs a base-href setting and a 404 fallback page. |
| Render free web service | Spins down after 15 minutes without traffic; takes about a minute to wake; 750 free instance hours per month; managed HTTPS included. The page I read did not say whether Docker is supported on free instances. | Workable for Blazor Server; warm it before judging. |
| Google Cloud Run | Has a monthly free tier (for example 2 million requests on request-based services). The page did not say whether a billing account is required, but the free tier is tracked per billing account, so expect to add one. | Possible; watch for charges beyond the free tier. |
| Hugging Face Docker Spaces | Creating a Docker Space needs a paid plan. | Not suitable for a free live link. |

Sources: [Render free tier](https://render.com/docs/free), [Cloud Run pricing](https://cloud.google.com/run/pricing), [Hugging Face Spaces overview](https://huggingface.co/docs/hub/en/spaces-overview).

## 6. How the owner follows progress

- `docs/PROGRESS.md`: milestone table and log, updated by Claude.
- `git log --oneline` and the GitHub commits page.
- `docs/DECISIONS.md`: every decision and why.
