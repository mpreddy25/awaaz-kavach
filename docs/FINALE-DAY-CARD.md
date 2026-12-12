# Finale day card (13 Dec): keep the demo phone alive, and let mentors try it

Print this page. Part A is for us. Part B goes on the table next to the phone.

## Part A: call ear checklist (before every mentor visit)

1. Open Kavach on the demo phone. The top bar must say **● Hearing the caller: ON** (green). Settings shows the same card with what to do if it is off.
2. If it says **OFF**: plug the phone into the laptop (USB debugging on) and run `bash scripts/start-call-ear.sh` from the repo. Wait for "call ear ready" in the output, then reopen Kavach.
3. It turns OFF after a **phone restart** or a **Kavach update**. So: no updates on the day except a planned one (then rerun the script), auto-update off in the Play Store, phone charged above 60%, battery saver off, Kavach locked in Recent apps with battery set to No restrictions.
4. Keep with the phone: the laptop, a working USB cable, and the repo already cloned (no Wi-Fi needed: speech and the rules run on the phone).
5. Fallback if the ear will not start: Settings › Try a demo call (the sample scam call runs the same detector), or "Tell Kavach what happened" in the Kavach tab.
6. The demo phone must have Telugu, Hindi and English offline speech packs installed (Google app › Settings › Voice › Offline speech recognition).

## Part B: try it yourself (for mentors)

**Call this phone from your own phone** (number on the sticker) from a number it has not saved. We answer on the demo phone. You speak into your own phone, like a scammer, in any of the three languages, and watch the demo phone. No speaker needed.

Lines to try (any wording works; these are only ideas):

| Language | Say this | Kavach should |
|---|---|---|
| Telugu | "ఎంఆర్ఓ ఆఫీస్ నుండి మాట్లాడుతున్నాం, మీ చిరునామా అప్‌డేట్ చేయాలి, మీకు వచ్చిన OTP చెప్పండి" | Red alarm: "Hang up now" |
| Telugu (Roman) | "mee abbayi ki accident ayyindi, hospital lo unnadu, ventane dabbulu pampandi" | Red alarm |
| Hindi | "मैं जियो से बोल रहा हूं, आपका सिम दो घंटे में बंद हो जाएगा, जो मैसेज आया है वो बताइए" | Red alarm |
| Hindi | "आपके नाम से एक पार्सल मुंबई कस्टम में पकड़ा गया है, उसमें ड्रग्स मिले हैं" | Red alarm |
| English | "I am from SBI, your account is locked, tell me the code you just got on SMS" | Red alarm |
| English | "Your LIC policy has matured, pay a processing charge of 4,500 first" | Red alarm |
| Any | Something ordinary: "Your doctor's appointment is tomorrow at ten" | No alarm |

**Try to fool it.** Invent your own scam. If Kavach misses it, tell us the sentence: it goes into the test set, and the fix is made in one place for the website, the phone and the test report.

What you will see: the caller's words appear on the phone as you speak, with no internet. On a scam, the screen turns red, Kavach says "Hang up now" in the elder's language, and the phone vibrates. Kavach never ends the call itself: the elder chooses.

Honest limits: hearing the caller on one phone needs a one-time USB setup (this phone has it). The download on our website cannot hear the caller; there the elder tells Kavach what was said, or Kavach listens to the elder's own words on speaker.
