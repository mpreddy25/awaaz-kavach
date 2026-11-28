# Pitch deck text: Awaaz Kavach (Scam Guard)

Source text for the PDF deck. The organiser reads the words, not the images, so every point is written out. Numbers marked *estimate* are ours; every other number has a source at the end. Required sections: problem and solution, addressable market, third-party dependencies with cost and availability risk, go-to-market.

---

## Awaaz Kavach: a voice shield against scams for India's elders

Speak what happened. Hear what to do. In Telugu, Hindi or English.

Theme: Everyday access for all. Built for India Runs on Voice (Scaler × Wispr Flow), Round 2.

---

## 2. The problem

- Indians lost **₹22,845 crore to cyber fraud in 2024**, about three times the ₹7,465 crore of 2023, across **36.37 lakh complaints** (Ministry of Home Affairs, reply in Parliament) [1].
- "Digital arrest" scams, where a fake police officer on a video call terrifies the victim into paying, drew about **1.23 lakh complaints and ₹1,935 crore in losses in 2024** [2]. Police in Hyderabad report that most digital-arrest victims are senior citizens [3].
- India has about **138 million people aged 60+ (2021), heading to 194 million by 2031** [4]. Census figures cited in the same report put literacy at **28% for elderly women and 59% for elderly men** [4]. Written warnings and typed forms fail many of them.
- In the moment, an elder is scared, rushed and alone. Caller-ID spam labels judge the number, so they miss fresh numbers, WhatsApp calls and video calls. Nobody tells them, in their own language, what is happening and what to do.
- After a loss, reporting it means a long typed form on a website, or explaining everything again to a helpline, while upset.

---

## 3. The solution: Speak, Check, Act

When: right after a suspicious call ends (phones do not let an app listen during a call), or when a worrying SMS, WhatsApp message or link arrives.

1. **Speak.** One huge button. The elder says what happened, in Telugu, Hindi or English, mixed speech included ("bank nundi call vachindi, OTP adugutunnaru").
2. **Check.** The app reads back what it heard and asks "Is that right?" The elder answers by voice ("avunu", "haan", "yes") or with big buttons. Then it judges the *situation*, not the caller: **SCAM**, **BE CAREFUL** or **LIKELY SAFE**, spoken aloud and shown in large text with colour, icon and words, never colour alone. It shows *why* by highlighting the words that triggered the verdict.
3. **Act.** One tap to call the national cyber-fraud helpline **1930**. A **family alert**: one tap opens the elder's own WhatsApp or SMS with a message ready (the verdict, the words that gave the scam away, and the advice) to a family number they said aloud once; the elder presses Send, and the app itself sends nothing. And **a spoken fraud report**: the elder describes the incident once and the app fills a complaint draft (date and time, how they were contacted, the scammer's number, amount lost, description) in the order the official portal asks for it, ready to read out on 1930 or paste into cybercrime.gov.in [5].

Why voice is the right way in: the person is frightened and in a hurry, may not read or type their language, and already knows how to describe what happened. Speaking is the fastest thing they can do; a spoken answer needs no literacy.

---

## 4. What makes it different

- **Judges content, not numbers.** "They want my OTP", "my parcel is held, pay a fee", "you are under digital arrest" are scams whatever number they come from.
- **Reasons about intent.** "I got an OTP for my own login, nobody called" is BE CAREFUL, not SCAM. LIKELY SAFE is only given when the situation is clearly ordinary (family, doctor, a delivered parcel) and no warning sign appears. Any hard scam pattern makes LIKELY SAFE impossible.
- **Confirms before judging.** It never acts on a mishearing without asking.
- **Fills the form by voice.** The brief asks for something people do today by typing or filling forms. A fraud complaint is exactly that.
- **Works without keys, accounts or a server.** The scam check runs inside the browser. Nothing about the incident is stored or sent anywhere by the app.
- **Fails gracefully, on purpose.** Silence: it says so and listens again, twice. Misheard twice: big choice buttons (Asked for OTP, Parcel fee, Prize, Police threat, Something else). Microphone denied or unsupported browser: spoken and written message, buttons and typing. No Telugu voice on the device: the answer is shown in large text with a notice, and bundled recordings can be added.

---

## 5. Why not just ask ChatGPT or Gemini?

General voice assistants can answer "is this a scam?", and for a confident, tech-comfortable user that may be enough. For a frightened 70-year-old, the details decide whether it helps:

| | General chatbot (ChatGPT, Gemini) | Awaaz Kavach |
|---|---|---|
| Getting started | Open the app, sign in, know what to ask and how to phrase it | One huge button in Telugu, Hindi or English; it greets them and asks "what happened?" |
| The answer | A long, careful paragraph that often ends "it may be a scam, be cautious" | A fixed verdict: red SCAM, amber BE CAREFUL or green LIKELY SAFE, in two short spoken sentences, plus the exact words that gave it away, highlighted |
| Mishearing | Answers whatever it heard | Repeats what it heard and waits for "avunu" or "haan" before judging |
| Consistency | The same question can get different answers on different days | Same input, same verdict; tested on 59 sentences with 0 scams called safe |
| After the verdict | Nothing | "Call 1930" button, a complaint draft for 1930 and cybercrime.gov.in filled by voice, and a WhatsApp or SMS alert to family |
| Privacy and cost | The account, the phone number and money details go to a chatbot company; every question costs the provider | The check runs on the phone: no account, no key, no cost per question. Only the speech-to-text step uses the browser's speech service |
| Without internet or keys | Does not work | The verdict and the complaint draft still work (typed or tapped); only speech recognition needs the browser's online service |

**Honest limit:** the elder still has to open Awaaz Kavach, just as they would a chatbot. That is why the launch plan starts with family members installing it on the home screen, and why year two is a phone number any keypad phone can call.

---

## 6. Proof it works today

- Working prototype in the public repo; one command, `docker compose up`, starts it with no `.env` and no keys.
- Rules engine tested on **59 sentences across Telugu, Hindi and English** (native script and Roman spellings; 10 deliberately tricky, 5 more found by an outside AI review, including one that had been wrongly marked safe before we fixed it): **59/59 correct, 0 scams marked safe**. This is a synthetic baseline we wrote ourselves; testing on real elders' speech is the next phase. The report runs live inside the app at `/accuracy` and on every push in CI.
- Patterns covered: requests for OTP, PIN, CVV or password; parcel or customs fees; arrest threats and "digital arrest"; police on a video call; prize and lottery claims; remote-access apps (AnyDesk, screen share); account-block, KYC and electricity-disconnection threats; urgent money for a "relative in an accident"; QR codes to "receive" money; fake traffic e-challans and court notices; Telegram "hotel review" task jobs; "double your money" offers.
- Honest limits: the test sentences were written by us, not captured from real elders; recogniser accuracy on strong accents is untested; it is an advisor, not a guarantee.

---

## 7. Who it is for, and how many (addressable market)

- **Total:** about 138 million Indians aged 60+ (2021), growing to about 194 million by 2031 [4], plus first-time smartphone users of any age. Many are targets of the ₹22,845 crore fraud wave [1].
- **Reachable with this prototype:** elders who have, or live with someone who has, an Android phone with Chrome, and who speak Telugu, Hindi or English. Hindi and Telugu are two of India's most spoken languages [6].
- **First segment:** Telugu-speaking elders in Andhra Pradesh and Telangana, starting with Hyderabad, where digital-arrest cases are concentrated among seniors [3]. *Estimate:* if roughly 1 in 10 of India's 8.11 crore Telugu speakers [6] is over 60, that is around 80 lakh people; our first-year goal is to reach **10,000 families** through the channels in section 8.
- **Who pays (later):** banks, insurers and telecom operators already spend on fraud awareness and fraud losses; state police cyber cells run awareness drives. The elder never pays.

---

## 8. What it depends on, what it costs, and what happens if it breaks

| Dependency | Used for | Cost today | If it gets costly or stops |
|---|---|---|---|
| Browser speech recognition (Web Speech API in Chrome/Edge) | Turning the elder's voice into text | Free to us. In Chrome the audio is processed by Google's servers [7]. | The app already falls back to big choice buttons and typing. Next step: swap in an Indian speech service such as Bhashini (Government of India) or a commercial Indian-language API behind the same interface. |
| Browser speech synthesis (device voices) | Speaking the answer | Free. Telugu voices are missing on many desktops. | On-screen large text with a notice (built). The app already plays bundled recordings for fixed prompts when present (`wwwroot/audio`); the human-voice recordings themselves are not done yet. |
| Static hosting (any CDN or GitHub Pages) | Serving the app | Free to a few rupees a month: it is static files, no server or database. | Anyone can run it from the public repo with Docker. |
| Rules engine | The verdict | Our own code, runs on the phone, zero marginal cost. | Not a third party. Patterns are updated by us as new scams appear. |
| Optional AI second opinion (not built) | Hard, ambiguous cases | Per-request API fees. | Deliberately left out: it adds cost, a key, and the risk of a wrong "safe". If added, it may only *raise* caution, never lower a rules-engine SCAM. |
| Telephony for "dial one number" (not built) | Elders without smartphones | Per-minute call charges from a telephony provider. | It is the launch path, not the prototype; the web app works without it. |

Privacy: the app keeps no record beyond the last five checks in the open tab's memory. Nothing is sent to us.

---

## 9. Go-to-market

1. **Family first (month 1–3).** Adult children set it up on a parent's phone in two minutes: a link shared on WhatsApp, added to the home screen, language chosen once. Message: "Before you pay or share anything, ask Kavach." Reach through the founder's own network, resident welfare associations and Telugu WhatsApp groups. Target: 1,000 families.
2. **Senior-citizen groups and pension days (month 3–6).** Fifteen-minute demos at senior citizen associations, pension offices and temples in Hyderabad, with volunteers setting it up on the spot. Target: 10,000 families in the first year (*estimate*).
3. **Partners who already fight this fraud (month 6–12).** Offer it free to state police cyber cells and bank branches as the "what to do" companion to their awareness drives, pointing every SCAM verdict to 1930. Pitch banks on fewer fraud losses and complaints.
4. **Dial one number (year 2).** A toll-free number with the same flow over a phone call, so keypad-phone users are covered, funded by a bank, telecom or CSR partner.

How we will know it works: a four-week pilot with about 100 elders tracking scams flagged, elders who stopped before paying or sharing an OTP, checks completed without help (target 70%), and time from speaking to spoken verdict (target under 15 seconds).

---

## 10. Roadmap and the ask

- **Next 30 days:** record all prompts in Telugu and Hindi in a human voice; capture real recogniser transcripts from elders and add them to the test set; pilot with 20 elders.
- **Next 90 days:** more languages (Tamil, Kannada, Marathi, Bengali), an Indian speech provider option, a family dashboard with several trusted contacts.
- **Year 2:** the phone-number version.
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
