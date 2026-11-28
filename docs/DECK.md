# Pitch deck text: Awaaz Kavach (Scam Guard)

Source text for the PDF deck. The organiser reads the words, not the images, so every point is written out. Numbers marked *estimate* are ours; every other number has a source at the end. Required sections: problem and solution, addressable market, third-party dependencies with cost and availability risk, go-to-market.

---

## Awaaz Kavach: a voice shield against scams for India's elders

Speak what happened. Hear what to do. In Telugu, Hindi or English.

Theme: Everyday access for all. Built for India Runs on Voice (Scaler × Wispr Flow), Round 2, by Prasanth Reddy M.

Inside: Summary (slide 2), Problem and solution (3 and 4), Who it is for / addressable market (9), What it depends on / third-party dependencies (10), Launch plan / go-to-market (12), Future scope (13).

Live demo: https://mpreddy25.github.io/awaaz-kavach/ · Code: https://github.com/mpreddy25/awaaz-kavach · Starts with one command, `docker compose up`, no keys.

---

## 2. Summary in one page

- **Problem:** India lost ₹22,845 crore to cyber fraud in 2024 [1]; elders are prime targets of OTP, parcel-fee and "digital arrest" scams, and many cannot read warnings or type complaints [2][3][4].
- **Solution:** Awaaz Kavach, a voice-first scam shield. The elder taps one button and says what happened in Telugu, Hindi or English; the app reads it back, gives a spoken red, amber or green verdict with the words that gave the scam away, then helps them act: call 1930, alert family on WhatsApp, and a fraud complaint filled in by voice.
- **Why voice:** the user is frightened, in a hurry and may not read or type; speaking is the one thing they can always do. It turns two typing tasks (searching "is this a scam?" and filling a complaint form) into speech.
- **Addressable market:** about 13.8 crore Indians aged 60+ (2021), 19.4 crore by 2031 [4]; first segment about 80 lakh Telugu-speaking elders (*estimate*); goal of 10,000 families in year one.
- **Third-party dependencies:** browser speech recognition and device voices (free today; fallbacks to typing, buttons and on-screen text, and to Indian speech providers such as Bhashini); static hosting (near zero). No AI model or API key is required, so there is no per-question cost.
- **Go-to-market:** family members set it up on parents' phones, then senior-citizen groups in Hyderabad, then police cyber cells and banks as partners; later a phone number for keypad phones.
- **Privacy-first:** the scam check runs on the phone; no names, numbers or money details are sent to any server of ours, and only the speech-to-text step uses the browser's speech service.
- **Proof:** working prototype, one-command Docker start with no keys, live link, 59/59 test sentences in three languages with 0 scams called safe.

---

## 3. Problem and solution: who has the problem

- Indians lost **₹22,845 crore to cyber fraud in 2024**, about three times the ₹7,465 crore of 2023, across **36.37 lakh complaints** (Ministry of Home Affairs, reply in Parliament) [1].
- "Digital arrest" scams, where a fake police officer on a video call terrifies the victim into paying, drew about **1.23 lakh complaints and ₹1,935 crore in losses in 2024** [2]. Police in Hyderabad report that most digital-arrest victims are senior citizens [3].
- India has about **138 million people aged 60+ (2021), heading to 194 million by 2031** [4]. Census figures cited in the same report put literacy at **28% for elderly women and 59% for elderly men** [4]. Written warnings and typed forms fail many of them.
- In the moment, an elder is scared, rushed and alone. Caller-ID spam labels judge the number, so they miss fresh numbers, WhatsApp calls and video calls. Nobody tells them, in their own language, what is happening and what to do.
- After a loss, reporting it means a long typed form on a website, or explaining everything again to a helpline, while upset.

---

## 4. Problem and solution: how Awaaz Kavach solves it (Speak, Check, Act)

When: right after a suspicious call ends (phones do not let an app listen during a call), or when a worrying SMS, WhatsApp message or link arrives.

1. **Speak.** One huge button. The elder says what happened, in Telugu, Hindi or English, mixed speech included ("bank nundi call vachindi, OTP adugutunnaru").
2. **Check.** The app reads back what it heard and asks "Is that right?" The elder answers by voice ("avunu", "haan", "yes") or with big buttons. Then it judges the *situation*, not the caller: **SCAM**, **BE CAREFUL** or **LIKELY SAFE**, spoken aloud and shown in large text with colour, icon and words, never colour alone. It shows *why* by highlighting the words that triggered the verdict.
3. **Act.** One tap to call the national cyber-fraud helpline **1930**. A **family alert**: one tap opens the elder's own WhatsApp or SMS with a message ready (the verdict, the words that gave the scam away, and the advice) to a family number they said aloud once; the elder presses Send, and the app itself sends nothing. The family member needs no new app to receive it. And **a spoken fraud report**: the elder describes the incident once and the app fills a complaint draft (date and time, how they were contacted, the scammer's number, amount lost, description) in the order the official portal asks for it, ready to read out on 1930 or paste into cybercrime.gov.in [5].

Fit with the brief: today an elder must *type* a question into a search box or *fill* a long online fraud-complaint form. Awaaz Kavach does both by voice, end to end.

Why voice is the right way in: the person is frightened and in a hurry, may not read or type their language, and already knows how to describe what happened. Speaking is the fastest thing they can do; a spoken answer needs no literacy.

---

## 5. What makes it different

- **Judges content, not numbers.** "They want my OTP", "my parcel is held, pay a fee", "you are under digital arrest" are scams whatever number they come from.
- **Reasons about intent.** "I got an OTP for my own login, nobody called" is BE CAREFUL, not SCAM. LIKELY SAFE is only given when the situation is clearly ordinary (family, doctor, a delivered parcel) and no warning sign appears. Any hard scam pattern makes LIKELY SAFE impossible.
- **Confirms before judging.** It never acts on a mishearing without asking.
- **Fills the form by voice.** The brief asks for something people do today by typing or filling forms. A fraud complaint is exactly that.
- **Works without keys, accounts or a server.** The scam check runs inside the browser and keeps working offline once the app has loaded; only speech-to-text needs a connection today. Nothing about the incident is stored or sent anywhere by the app.
- **Fails gracefully, on purpose.** Silence: it says so and listens again, twice. Misheard twice: big choice buttons (Asked for OTP, Parcel fee, Prize, Police threat, Something else). Microphone denied or unsupported browser: spoken and written message, buttons and typing. No Telugu voice on the device: the answer is shown in large text with a notice, and bundled recordings can be added.

---

## 6. Why not just use Truecaller, ChatGPT or Gemini?

They are good tools, and we recommend Truecaller alongside us. For a frightened elder, the differences decide whether help actually arrives:

| | Truecaller (caller ID, spam labels) | ChatGPT / Gemini (general chatbots) | Awaaz Kavach |
|---|---|---|---|
| What it judges | The caller's number, from other users' reports | Whatever the user types or says | What was asked: OTP, fee, arrest threat, prize, app install |
| Fresh number, WhatsApp or video call, SMS link | Flags numbers already reported or seen calling many people; a brand-new number, a WhatsApp or video call, or an SMS story can slip through | Works if the user can describe it well | Works: the number does not matter |
| Getting started | Installed app; warns before you pick up | Sign in, then phrase a good question | One huge button; it asks "what happened?" in Telugu, Hindi or English |
| The answer | A small "Spam" label, in English text | A long paragraph, often "it may be a scam" | Red, amber or green verdict in two spoken sentences, with the words that gave it away |
| Mishearing | Not applicable | Answers whatever it heard | Repeats what it heard and waits for "avunu" or "haan" |
| Consistency | Depends on reports | Can vary between asks | Same input, same verdict; 59/59 tests, 0 scams called safe |
| After the warning | Block or report the number | Nothing | Call 1930, family alert on WhatsApp or SMS, complaint draft filled by voice |
| Privacy and cost | Relies on its online database of numbers and an account on its service | Account, phone and money details go to the chatbot company | Check runs on the phone: no account, key or cost per question (speech-to-text uses the browser's service) |

**Honest limits:** Truecaller warns *before* the call, which we do not do yet (see Future scope), and both are already installed on many phones, while an elder still has to open Awaaz Kavach. That is why launch starts with family members adding it to the parent's home screen.

---

## 7. How it works (architecture)

- **Voice in:** the browser's speech recogniser (Web Speech API) in te-IN, hi-IN or en-IN, with a live transcript; a turn ends after 2.5 s of silence.
- **Understanding:** a text normaliser folds Telugu script, Devanagari and Roman spellings ("OTP adugutunnaru", "paise bhejo") into one form, keeps the link back to the original words for highlighting, and turns spoken numbers ("యాభై వేలు") into digits.
- **Judging:** a keyless rules engine written in C#. Hard patterns mean SCAM; warning signs mean BE CAREFUL; LIKELY SAFE needs ordinary context and no warning sign, so a scam is never called safe by default.
- **Voice out:** the device voice (speech synthesis), or bundled human recordings when present, plus large text with an icon so colour is never the only signal.
- **Acting:** a report extractor fills the complaint fields (date, channel, number, amount); WhatsApp and SMS links carry the family alert; `tel:1930` calls the helpline.
- **Light enough for budget phones:** about 3 MB compressed on the first visit (measured from the published build), then cached; no server round-trip per check.
- **Built with:** .NET 10 and Blazor WebAssembly, so everything runs in the browser; served by nginx in one Docker container (`docker compose up`, port 8080). GitHub Actions runs the accuracy test and a no-keys Docker start on every push, and publishes the live link.

---

## 8. Proof it works today

- Working prototype in the public repo; one command, `docker compose up`, starts it with no `.env` and no keys.
- Rules engine tested on **59 sentences across Telugu, Hindi and English** (native script and Roman spellings; 10 deliberately tricky, 5 more found by an outside AI review, including one that had been wrongly marked safe before we fixed it): **59/59 correct, 0 scams marked safe**. This is a synthetic baseline we wrote ourselves; the next step is recording real elders' speech through the app and adding those transcripts to the test set. The report runs live at https://mpreddy25.github.io/awaaz-kavach/accuracy and as an automated check on every code change.
- Patterns covered: requests for OTP, PIN, CVV or password; parcel or customs fees; arrest threats and "digital arrest"; police on a video call; prize and lottery claims; remote-access apps (AnyDesk, screen share); account-block, KYC and electricity-disconnection threats; urgent money for a "relative in an accident"; QR codes to "receive" money; fake traffic e-challans and court notices; Telegram "hotel review" task jobs; "double your money" offers.
- Honest limits: the test sentences were written by us, not captured from real elders; recogniser accuracy on strong accents is untested; it is an advisor, not a guarantee.

---

## 9. Who it is for: addressable market (our users and how many there could be)

- **TAM, total:** about 138 million Indians aged 60+ (2021), growing to about 194 million by 2031 [4], plus first-time smartphone users of any age. Many are targets of the ₹22,845 crore fraud wave [1].
- **SAM, reachable with this prototype:** elders who have, or live with someone who has, an Android phone with Chrome, and who speak Telugu, Hindi or English. Hindi and Telugu are two of India's most spoken languages [6].
- **SOM, first segment:** Telugu-speaking elders in Andhra Pradesh and Telangana, starting with Hyderabad, where digital-arrest cases are concentrated among seniors [3]. *Estimate:* if roughly 1 in 10 of India's 8.11 crore Telugu speakers [6] is over 60, that is around 80 lakh people; our first-year goal is to reach **10,000 families** through the channels on the go-to-market slide.
- **Who pays (business model, planned; no partners signed yet):** the elder never pays. Revenue would come from those who lose money or trust when elders are defrauded: (1) banks and insurers, as a white-labelled "check before you pay" service for senior customers; (2) telecom operators, as a safety feature for older subscribers; (3) state police cyber cells and CSR programmes, which already fund awareness drives. Running cost per check is close to zero because the check runs on the phone; the paid parts later are the number-reputation service and the phone line (see Future scope).
- **Why banks would pay:** money is easiest to freeze when fraud is reported quickly to 1930; a complaint draft ready within minutes, and an elder who stops before sharing an OTP, both mean fewer losses and disputes for the bank.

---

## 10. What it depends on: third-party dependencies (voice providers, models, APIs), cost and availability risks

| Dependency | Used for | Cost today | If it gets costly or stops |
|---|---|---|---|
| Browser speech recognition (Web Speech API in Chrome/Edge) | Turning the elder's voice into text | Free to us today. In Chrome the audio is processed by Google's servers [7], so it needs a connection and could change terms. | The app already falls back to big choice buttons and typing. Next step: swap in Bhashini, the Government of India's Indian-language speech platform, or a commercial Indian-language API behind the same interface. |
| Browser speech synthesis (device voices) | Speaking the answer | Free. Telugu voices are missing on many desktops. | On-screen large text with a notice (built). The app already plays bundled recordings for fixed prompts when present (`wwwroot/audio`); the human-voice recordings themselves are not done yet. |
| Static hosting (any CDN or GitHub Pages) | Serving the app | Free to a few rupees a month: it is static files, no server or database. | Anyone can run it from the public repo with Docker. |
| Rules engine | The verdict | Our own code, runs on the phone, zero marginal cost. | Not a third party. Patterns are updated by us as new scams appear. |
| Optional AI second opinion (not built) | Hard, ambiguous cases | Per-request API fees. | Deliberately left out: it adds cost, a key, and the risk of a wrong "safe". If added, it may only *raise* caution, never lower a rules-engine SCAM. |
| Telephony for "dial one number" (not built) | Elders without smartphones | Per-minute call charges from a telephony provider. | It is the launch path, not the prototype; the web app works without it. |
| WhatsApp and SMS apps on the phone | Family alert | Free: the elder's own apps, opened with a prefilled message. | If neither is installed, the message stays on screen to read out on a call. |
| Android call screening and a number-reputation server (future) | Warning before answering (see Future scope) | Small server and database cost per user. | The core flow keeps working without it; the warning is an extra layer. |

AI models: none needed today; our own rules engine gives the verdict, so there is no model bill or outage. Privacy: only the last five checks stay in the open tab; nothing is sent to us.

---

## 11. Risks and how we handle them

| Risk | How we handle it |
|---|---|
| A scam is called "safe" (false reassurance) | LIKELY SAFE needs ordinary context and no warning sign; any hard pattern forces SCAM; CI fails the build if any test scam is marked safe; when unsure, BE CAREFUL. |
| The recogniser mishears accents or mixed speech | Read-back and spoken yes/no before judging; slower read-back on low confidence; choice buttons after two misses; typing always available. |
| Scammers change their script | A new pattern is one line in the word lists plus a test; reports from users and 1930 trends feed the test set. |
| No Telugu voice on the device | Large on-screen text with a notice; bundled human recordings; Edge and Android have Telugu voices. |
| Privacy of a frightened user | No account and no server-side storage; history lives only in the open tab; the family alert goes through the elder's own WhatsApp, only when they press Send. |
| Over-trust ("the app said it is fine") | Every LIKELY SAFE still says "never share an OTP or PIN"; the app calls itself an advisor, not a guarantee. |

---

## 12. Launch plan: go-to-market (how we reach our first users and grow)

1. **Family first (month 1–3).** Adult children set it up on a parent's phone in two minutes: a link shared on WhatsApp, added to the home screen, language chosen once. Message: "Before you pay or share anything, ask Kavach." Each family also gets a printed "Ask Kavach" sticker for the back of the phone, with the shield and a QR code, as a reminder at the scary moment. Reach through the founder's own network, resident welfare associations and Telugu WhatsApp groups. Target: 1,000 families.
2. **Senior-citizen groups and pension days (month 3–6).** Fifteen-minute demos at senior citizen associations, pension offices and temples in Hyderabad, with volunteers setting it up on the spot. Target: 10,000 families in the first year (*estimate*).
3. **Partners who already fight this fraud (month 6–12).** Offer it free to state police cyber cells and bank branches as the "what to do" companion to their awareness drives, pointing every SCAM verdict to 1930. Pitch banks on fewer fraud losses and complaints.
4. **Dial one number (year 2).** A toll-free number with the same flow over a phone call, so keypad-phone users are covered, funded by a bank, telecom or CSR partner.

How we will know it works: a four-week pilot with about 100 elders tracking scams flagged, elders who stopped before paying or sharing an OTP, checks completed without help (target 70%), and time from speaking to spoken verdict (target under 15 seconds).

---

## 13. Future scope: from a checker to a shield on the phone

1. **Android app with call screening, like Truecaller, but explained in the elder's language.** Using Android's call-screening permission, the app sees an incoming number *before* the elder answers. If that number is known for scams, it speaks a warning in Telugu or Hindi: "This number was reported for OTP fraud. Do not share anything."
2. **Number memory that learns from every check.** When a check ends in SCAM, the caller's number from the complaint draft is remembered on the phone, so the next call from it is flagged automatically. With consent, the number is shared (hashed, with only the scam type and date) with a community reputation service, so one elder's warning protects thousands.
3. **"Check this call?" right after hang-up.** When a call from an unknown number ends, a gentle prompt offers a one-tap check, so the elder does not have to remember to open the app.
4. **SMS, WhatsApp and link scanning.** With permission, incoming messages and links are checked on the phone by the same rules engine, and risky links are flagged before they are opened.
5. **Guardian mode for families.** A trusted family member gets an alert automatically on every SCAM verdict (with the elder's consent), can add trusted numbers, and sees a simple weekly summary.
6. **Dial one number, no smartphone needed.** A toll-free voice line with the same Speak, Check, Act flow for keypad phones. This one has real running costs (per-minute telephony and server speech recognition), so it waits for a funded bank, telecom or CSR partner.
7. **One-tap official reporting.** Send the complaint draft to 1930 and report the number through the government's Sanchar Saathi "Chakshu" facility [8], with consent.
8. **More languages and better voices.** Tamil, Kannada, Marathi, Bengali and more through an Indian speech provider such as Bhashini, and human-recorded prompts in every language.
9. **Fully offline voice.** On-device speech recognition for Telugu and Hindi, so the whole check works with no data connection in villages or on throttled plans.
10. **Optional AI second opinion, kept safe.** An on-device or cloud model for unusual cases that may only *raise* caution, never lower a SCAM verdict.
11. **Bank "cooling-off" partnership.** With a partner bank, a SCAM verdict can suggest a short hold on large transfers until the family confirms.

Privacy stays the rule: on-device first, consent for anything shared, numbers hashed, no recordings stored.

---

## 14. Roadmap and the ask

- **Next 30 days:** record all prompts in Telugu and Hindi in a human voice; capture real recogniser transcripts from elders and add them to the test set; pilot with 20 elders.
- **Next 90 days:** more languages (Tamil, Kannada, Marathi, Bengali), an Indian speech provider option, a family dashboard with several trusted contacts.
- **Next 6 months:** Android app with call screening and number memory (Future scope 1 to 3), and guardian mode.
- **Year 2:** the dial-one-number line, message scanning and bank partnerships.
- **Ask:** mentors and a partner with an elder community (bank, police cyber cell, or senior citizen federation) for the pilot.

---

## Sources

1. Ministry of Home Affairs reply in Parliament, July 2025, as reported by Scroll: "Indians lost Rs 22,845 crore to cyber fraud in 2024, a 206% rise": https://scroll.in/latest/1084796/indians-lost-rs-22845-crore-to-cyber-fraud-in-2024-a-206-rise-from-previous-year-centre
2. I4C data on digital-arrest complaints and losses, 2022–2024, as reported by The Wire: https://thewire.in/tech/indians-lost-nearly-rs-2000-crore-to-digital-arrest-scams-in-2024-report
3. Telangana Today, "Most digital arrest victims are senior citizens", Hyderabad detective department: https://telanganatoday.com/most-digital-arrest-victims-are-senior-citizens-hyderabad-detective-department
4. NSO, *Elderly in India 2021*: https://ruralindiaonline.org/en/library/resource/elderly-in-india-2021/ and ThePrint coverage: https://theprint.in/india/indias-elderly-population-to-rise-41-over-next-decade-to-touch-194-mn-in-2031-govt-report/710476/
5. National Cyber Crime Reporting Portal: https://cybercrime.gov.in (helpline 1930)
6. Census of India 2011 language data: Telugu 8.11 crore speakers (6.93%), Hindi about 52 to 55 crore depending on how dialects are counted. Deccan Chronicle: https://www.deccanchronicle.com/nation/current-affairs/300618/telugu-language-slips-to-no-4-slot-census.html ; The News Minute: https://www.thenewsminute.com/article/what-india-speaks-south-indian-languages-are-growing-not-fast-hindi-83823
7. Chrome developers blog, "Voice driven web apps: introduction to the Web Speech API": https://developer.chrome.com/blog/voice-driven-web-apps-introduction-to-the-web-speech-api
8. Department of Telecommunications, Sanchar Saathi portal (Chakshu: report suspected fraud communication): https://sancharsaathi.gov.in
