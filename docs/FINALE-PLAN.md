# Finale plan (13 Dec 2026), working copy for review

Full plan (owner's doc): https://claude.ai/artifact/PiwKpEMi7uHM96i8gq4Gyx. This file is the copy Gemini and the build session read.

## Facts from the organisers (finalist mail, 7 Dec)

- Finale 13 Dec, Scaler's new campus, Electronic City, Bengaluru. Check-in from 7:30 AM, hackathon ends 8:00 PM. RSVP due 8 Dec (owner fills it).
- "Round 3 picks up right where Round 2 left off": finalists keep building the Round 2 prototype into "a finished product that shows what voice can do for India".
- Rs 30 lakh prize pool for the top 15 teams. 30+ mentors on the day.
- Jury: Pratik Poddar (Nexus Ventures), Chandra Ranganathan (MoneyControl), Dhruv Jain (PeakXV), Gajendra Jangid (Cars24), Kaushik Srinivasan (Together Fund), Suhas Motwani (The Product Folks), Kiran Bangalore (Microsoft), Amar Srivastava (Scaler). Five of eight are investors or founders.
- Travel and stay not provided. Still unknown: demo slot length, projector, Wi-Fi, check-in slot.

## Strategy

Do not rebuild. The product works (live link, Docker start, 59/59 tests, 0 scams called safe). Win on: (1) a live demo that survives a noisy hall, (2) one memorable new feature built this week, (3) evidence from real elders.

## Headline feature: Call Guard

A "Listen to the call" button. The elder puts the scam call on speaker; the app listens continuously, runs the existing rules engine on the live transcript, and on the first hard pattern (OTP/PIN request, digital arrest, parcel fee, remote-access app) takes over the screen in red and speaks "Hang up. Do not tell the code." in the chosen language. One language per session. Stop button. Auto-restart when Chrome ends the recognition session. Go/no-go on Fri 11 Dec (two phones, one on speaker, TV on). Fallback: "Check a message" (paste SMS/WhatsApp text, verdict read aloud).

Finished-product items: install to home screen (PWA manifest), owner-recorded Telugu/Hindi prompts, first-run family number setup, short privacy page.

Not doing: LLM mode, accounts, keys, telephony, native app, Emergent AI credits.

## Calendar

- Tue 8 Dec: RSVP (owner). Tue 8 to Wed 9: elder test with family, recorded with consent (owner). By Wed 9: owner records 15 prompts.
- Tue 8 to Thu 10: build Call Guard on main, plus 10 scam-call lines in the test set.
- By Thu 10: owner speaks 10 to 15 sentences per language into Chrome; raw transcripts go into the test set.
- Fri 11: Call Guard go/no-go; finished-product items. Sat 12: dress rehearsal x3 on phone hotspot with TV noise, pre-build Docker image, travel, tag finale-start.
- Sun 13: 7:30 set up and test in the hall; 8:30 to 10:30 mentors; 10:30 to 1:00 act on feedback; 1:00 last call on headline; 1:30 to 4:00 pitch and failure states; 4:00 freeze; 4 to 5 Docker and acceptance test; 5 to 6 rehearse; 6 to 8 buffer.

## Demo (3 minutes)

0:00 problem (Rs 22,845 crore lost in 2024). 0:20 Telugu live check, spoken yes, red SCAM card with highlighted words. 0:55 Call Guard: a judge reads a scam line from a second phone on speaker; screen turns red, app says hang up. 1:35 Report it by voice, draft fills, Call 1930. 2:00 proof: elder clip and accuracy page. 2:20 business: who pays (free for families; banks and insurers sponsor), first 10,000 families via children and senior groups, why now. 2:50 close: "Awaaz Kavach. Speak. Check. Act." Failure handling shown only if asked.

## Risks

Hall noise (headset mic); venue Wi-Fi (own hotspot; Chrome speech needs internet); no Telugu voice on laptop (recorded prompts); Call Guard cannot hear speaker audio (Friday gate, fallback); late arrival (stay near Electronic City); one person, one day (main build done before the day).
