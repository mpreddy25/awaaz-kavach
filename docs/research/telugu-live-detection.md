# Catching a Telugu scam caller live: evidence brief

Prepared on 10 Dec 2026 for the Claude and Gemini debate on 11 Dec. The owner's goal: Kavach detects the scam **during the call**, with **no effort from the elder**, who may not be literate.

## What we tested on the owner's Redmi (HyperOS 3, Android 15)

| Route | Result | Evidence |
|---|---|---|
| Kavach's own mic during a speaker call | Caller's voice removed by the phone's echo cancelling; no words from any recogniser (on-device or online, English or Telugu) | 4:52 pm dump and replay; a clean voice through the same path was recognised word for word |
| Turning off the recording's echo cancelling and noise suppression | No change | 0.4.7, 6:51 pm call |
| The elder's own voice during the call | Works: "They are asking for my OTP" raised the alarm in about 3 s | 0.4.6, 6:38 pm call |
| Google Live Caption, English | Works: the caller's "KYC is pending, tell me the OTP" raised the alarm live | 0.4.8, 7:09 pm call and screenshots |
| Live Caption, Hindi | Offered on the phone; not yet call-tested | Owner checked the language list |
| Live Caption, Telugu | Not offered | Owner checked the language list |
| English Live Caption on Telugu with English words | Fails: "Mee KYC pending undi, OTP cheppandi" became "Means. Okayc. Pending on the / Put a picture" | 10:39 pm call and screenshots |
| Hiding the caption box | Works: Kavach's panel covers it and the helper still reads it | 8:13 pm media test, 10:32 pm call |
| Xiaomi AI subtitles | Language list in the app on this phone has Hindi and Tamil, **no Telugu** | `face_trans_lang_list` resource in AiAsstVision 5.12.6.60 |

## Research

- **Android rules.** Call audio (VOICE_CALL, VOICE_DOWNLINK) needs CAPTURE_AUDIO_OUTPUT, which only system apps get. Any recogniser therefore has the same problem: Google's, AI4Bharat's, Bhashini's or Wispr's.
- **Google's own Scam Detection** (Phone by Google, Gemini Nano, on-device): it hears the caller because it is part of the system. In India it covers English and Hindi, on Pixel 9 and newer, and is being extended to some Samsung phones. No Telugu was reported. Sources: [Google support](https://support.google.com/phoneapp/answer/15654065?hl=en), [TechCrunch, Nov 2025](https://techcrunch.com/2025/11/20/google-steps-up-ai-scam-protection-in-india-but-gaps-remain), [Deccan Herald](https://www.deccanherald.com/technology/google-brings-advanced-anti-fraud-features-for-android-phones-in-india-4239298).
- **Airtel** runs network-level AI spam detection from call patterns, not speech. It also has an OTP-fraud alert that warns when a bank OTP arrives during a suspicious call; it uses timing and behaviour, not the words spoken. Sources: [Airtel press release](https://www.airtel.in/press-release/09-2024/airtel-cracks-down-on-spam-launches-indias-first-ai-powered-network-solution-for-spam-detection), [TelecomTalk](https://telecomtalk.info/bharti-airtel-curb-otp-banking-fraud-calls/1004293/), [GSMA case study](https://www.gsma.com/solutions-and-impact/technologies/security/scams/gsma_study/airtel-spam-detection-solution/).
- **Truecaller** records calls through its own dialer or a floating button. Transcripts come **after** the call, on Premium. Its AI Call Scanner takes a short sample after the user taps a button. Sources: [TechCrunch](https://techcrunch.com/2024/02/25/truecaller-brings-call-recording-and-transcription-to-india), [Business Standard](https://business-standard.com/amp/technology/apps/truecaller-introduces-ai-call-scanner-feature-on-android-app-how-it-works-124052901441_1.html).
- **Telugu speech models.**
  - AI4Bharat IndicConformer for Telugu is open, MIT-licensed, has an ONNX/int8 build of about 140 MB, and can run on the phone. Sources: [GitHub](https://github.com/AI4Bharat/IndicConformerASR), [ONNX build](https://huggingface.co/OpenVoiceOS/ai4bharat-indicconformer-te-onnx).
  - Google Chirp 3 lists te-IN. Source: [Google Cloud](https://cloud.google.com/speech-to-text/v2/docs/chirp_3-model?hl=en).
  - All of these still need the caller's audio.
- **Wispr Flow** (the hackathon sponsor):
  - It has a developer API (WebSocket and REST, with an API key) and lists Telugu among its 100+ languages. Its docs say non-English languages are less reliable than English.
  - The Android app is a dictation tool that hears the user's mic, not the call. The owner's phone already runs it as an accessibility service.
  - So it cannot hear the caller either. It could transcribe the **elder's own** Telugu speech (during or after the call) and the web app's voice input.
  - Using it needs a Wispr API key, which means an account: the owner's call.
  - Sources: [Wispr developers](https://wisprflow.ai/developers), [API docs](https://api-docs.wisprflow.ai/), [languages](https://docs.wisprflow.ai/articles/5949239711-speak-in-100-languages).

## Routes for a Telugu caller, ranked

1. **The network or phone maker runs the detection** (where Google's and Airtel's work runs). This is the real long-term answer. It means a partnership, and it is the launch story, not something we can build ourselves.
2. **A server joins the call.** The elder merges in a Kavach number, and a server transcribes with Chirp 3 or IndicConformer. It works on every phone and in every language. It costs a telephony account and needs consent ("this call is being checked") and DPDP care. The merge step is effort for the elder unless call forwarding for unknown numbers is set up once by family.
3. **The elder's own words, in Telugu, during the call.** Tested in English and works. Telugu would go through Google's online recogniser or a bundled IndicConformer. Little effort ("OTP adugutunnaru"), but not zero.
4. **After the call:** "Tell Kavach what happened". Works today, any language, but it's late.

## Proposed answer for the finale (Proposed, owner to decide)

- English and Hindi callers are caught live, with zero effort (Live Caption, hidden behind Kavach's panel, switched on only for unknown numbers).
- Telugu callers rely on routes 3 and 4.
- The deck names route 1 as the launch path and route 2 as the bridge.
- **Questions for Gemini:** Is there any stock-Android route to caller audio we missed? Is route 2's consent and DPDP handling workable? Would judges value an honest "English and Hindi live, Telugu by voice" over a staged demo?
