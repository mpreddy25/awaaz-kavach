# Demo video script (2:50, hard limit 3:00)

Record in Chrome or Edge (not the Claude browser pane), quiet room, phone-sized window or a real Android phone with screen recording. Speak every input live; use the example buttons only for the no-microphone segment. Rehearse once with a stopwatch.

Before recording: `docker compose up --build`, open `http://localhost:8080`, allow the microphone, choose Telugu, check that a Telugu or Hindi voice exists (Edge has online Telugu voices; if not, the on-screen text banner shows, which is fine to show honestly).

| Time | On screen | Voice-over / what is spoken |
|---|---|---|
| 0:00–0:15 | Title card text: "Indians lost ₹22,845 crore to cyber fraud in 2024 (MHA, in Parliament)." Then the app's main screen. | "Every week, an elder somewhere gets a call: 'I am from your bank, tell me the OTP.' They are scared, alone, and most warnings are written text. Awaaz Kavach lets them simply say what happened." |
| 0:15–0:55 | **Telugu, live.** Tap the big mic. Elder (or owner) says: *"bank nundi call vachindi, OTP cheppamani adugutunnaru."* Live transcript fills in. App reads back: "నేను విన్నది… సరేనా?" Elder says **"అవును"** (spoken yes, no tap). | Let the app speak. No voice-over while it talks. |
| 0:55–1:15 | Red SCAM card. Matched words (OTP, చెప్పమని) highlighted. "Why: asked for a secret code" chip. App speaks the reason and action. Then asks "Should I tell your family?" Elder says "అవును". App asks for the family number; elder says it once. Tap the green "Send on WhatsApp" button: WhatsApp opens with the alert (verdict, the flagged words, the advice) ready; press Send to a family member who agreed to be in the video. | "It judges what is being asked, not the caller's number, so fresh numbers and WhatsApp calls are covered. It shows why, and the family hears about it in one tap, through the elder's own WhatsApp, with no account and nothing sent behind their back." |
| 1:15–1:50 | **The form, by voice.** Tap "Report it". Elder speaks once: *"నిన్న సాయంత్రం 5 గంటలకు 98765 43210 నుండి వాట్సాప్ కాల్ వచ్చింది, OTP చెప్పాను, 25 వేల రూపాయలు పోయాయి."* (say the number digit by digit) Draft fills: Yesterday + date, evening, 5 pm; WhatsApp; +91 98765 43210; ₹25,000; category. Show "Draft only, not filed. Call 1930" and the Call 1930 button. | "This is the part people type today: a cyber-fraud complaint form. Here it is filled from one sentence, in Telugu, ready to read out on the 1930 helpline or paste into cybercrime.gov.in." |
| 1:50–2:15 | **Failure handling.** Switch to Hindi. Tap mic, stay silent: app says it could not hear and listens again. Say something, then answer "नहीं" twice at the read-back: big choice buttons appear (OTP / Parcel fee / Prize / Police threat / Something else). Tap "Police threat" → SCAM card in Hindi. | "When it can't hear, it says so and tries again. When it mishears, the elder says no, and after two misses it offers big buttons. No microphone? Typing and examples work too." |
| 2:15–2:35 | Show the "nobody called, I got an OTP for my own login" example → amber BE CAREFUL, not SCAM. Then open `/accuracy`: 59/59, 0 scams called safe. Then a terminal: `docker compose up` with no .env, main screen appears. | "It reasons about intent: an OTP you received for your own login is a 'be careful', not a scam. It is tested on 59 sentences in three languages with zero scams marked safe, it runs entirely in the browser, and it starts with one command and no keys." |
| 2:35–2:50 | Footer line on screen: "In production, elders would dial one number, no app." | "Next: a phone number any elder can dial, in their own language. Awaaz Kavach: speak, check, act." |

## Shot checklist

- [ ] Telugu spoken input, spoken yes (not a tap)
- [ ] Highlighted reason visible for at least 2 seconds
- [ ] WhatsApp opens with the family alert ready (use a real family number that consented)
- [ ] Complaint draft filling from one spoken sentence
- [ ] One silence retry and one "No" retry on camera
- [ ] `/accuracy` page and the no-.env Docker start
- [ ] Total length under 3:00 (aim for 2:50)
