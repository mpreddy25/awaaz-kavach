# Awaaz Kavach for Android

Awaaz Kavach as the elder's **phone app** (Android 10 or newer). It has its own keypad, recent calls and contacts. It shows its own incoming and in-call screens, with a warning on the screen itself when an unknown number calls. **Listen** judges a call on speaker and raises a loud alarm on a scam pattern. After the call, a one-tap **Report** appears, and the Awaaz Kavach web app runs inside the app.

**Status:** version 0.3.0-finale. It builds in Docker, Android lint reports 0 errors, and the rules tests match the web app (83/83). 0.1 passed the owner's two-phone test on 9 Dec. On 9 Dec the owner tested 0.2 on a Redmi Turbo 5 (HyperOS): the call screens and the call-screening warning worked, but HyperOS refused the phone-app role, and the owner listed layout fixes. 0.3 fixes those and adds Truecaller-style features. **0.3 has not been run on a phone yet.** The web app stays the fallback.

## What it does

| Screen | What the elder sees |
|---|---|
| **Keypad** | Big round keys (84 dp) and a green Call button. Typing 112, 100, 108 or 1930 shows "Emergency number: placed as normal". As a number is typed, the name from Contacts appears under it |
| **Recent** | Recent calls with name, or the most serious sign for the number ("⚠ You blocked this number", "ℹ 140 number: a promotional call", "⚠ Unknown"). Missed calls are shown in red. The green button calls; **tapping the row opens the number's card** |
| **Number card** | Name or number, every sign Kavach knows (blocked, reported by you, community reports, 1600/140 series, international), and big tiles for **Call, Message, Add contact or Edit, Block or Unblock, Report, Copy**, plus all calls with that number |
| **Contacts** | Search, **New contact**, and one card per person. Tap a card to open all their numbers, each with Message and Call, plus **Edit** (the phone's own contact editor) and the call history |
| **Kavach** | The full web app (Check what happened, Report it by voice, Call Guard, About) inside the app. Voice goes through Android's own recogniser and voice. After one visit online, it opens offline |
| **Incoming call** | Full screen, also over the lock screen. Large name or number with Answer and Decline buttons. For a number not in Contacts, a red banner says: "Unknown number: be careful. Never share OTP or PIN. If they ask for money or a code, turn on the speaker and tap Listen." |
| **In a call** | Mute, Speaker, Keypad (tones), Hold (or Swap with two calls), audio route (earpiece, speaker, Bluetooth, wired) when a headset is there, **Listen**, and End. A second incoming call shows a card with Decline and "Answer (hold this one)" |
| **Listen** | Turns the speaker on and shows the animated orb and the live words. Judging uses the same rules as the web app over the last 30 seconds. On a hard scam pattern (OTP, digital arrest, parcel fee and so on) the screen turns red with "Hang up now", the reason and the words it heard. The phone says it aloud and vibrates. The elder decides: **End call** or **Keep talking** |
| **After the call** | Shown after an answered call from an unknown number, or after Listen was used. It asks "Was this call suspicious?" There are two checkboxes: **Save in Awaaz Kavach** (on by default, kept on this phone only) and **1930** (ticked when a scam was heard). One **Report** button. With 1930 ticked, the complaint draft is copied, and the next screen offers **Call 1930 now** and **File at cybercrime.gov.in**. Two more buttons: **Not suspicious** and **Tell Kavach what happened** (opens the voice check) |
| **Reports** | Saved reports with date, length, the reason and what was heard. Buttons: Share (for example to family on WhatsApp, only when tapped), 1930, Delete |
| **Settings** | Language. Kavach as the phone app, and **Use my phone's original dialer** (opens Android's default-apps screen). Unknown-call warning, when Kavach is not the phone app. Each missing permission with its reason. The language callers speak, for Listen. **Demo: unknown call** (the call screen with no real call). **Blocked numbers** with Unblock, and the count of calls stopped. **Delete all** call text. If Android refuses the phone-app role, a step-by-step card (see below) |

## Safety rules (enforced in code)

- Kavach never blocks, rejects, silences or auto-answers a call, with **one exception the elder controls: numbers they blocked themselves** (from a number's card, or Decline + Block on the call screen). Those are rejected by the call-screening service and still appear in the call log. Kavach keeps a list of stopped calls, and Unblock is in Settings and on the card. Community reports never block a call. Every other button only passes the elder's own tap to Android (`CallManager`).
- **1600 and 140 numbers** are never blocked, labelled as spam or reported (TRAI clarification of 10 July 2026). Kavach shows them only as information: "1600 number: a bank or government service line (TRAI). Still, never share an OTP or PIN." For 140 it says to use TRAI's DND to stop promotional calls.
- Android itself plays the ringtone. Kavach does not declare `IN_CALL_SERVICE_RINGING`, so a crash in our screen cannot silence a call.
- If our screen crashes, the call goes on. Android owns the call, and every action is wrapped in `CallManager.safe`. The call notification (Answer, Decline, End) is a second way to control the call.
- Emergency numbers (112, 100, 101, 102, 108, 1930, 1091, 181, 1098, and anything Android marks as emergency) are placed straight away. Kavach never asks which SIM for them, and never shows the after-call report for them.
- Dual SIM: if the phone has no default SIM for calls, Kavach asks which SIM to use, the way the phone's own dialer does.
- Kavach never records call audio. Listen keeps only the **words** it recognised, as text in the app's private storage. They are deleted after 24 hours unless the elder saves a report. Settings has **Delete all** for the call text.
- Nothing is sent anywhere by Kavach. Reports stay on the phone. Share and 1930 happen only when tapped. The only network use is the in-app web page (the same public Awaaz Kavach site). Android's speech recogniser may use Google's servers, as in Chrome.

## If Android says "denied access to be default Phone app" (Xiaomi/HyperOS, Android 13+)

Android holds back some settings ("restricted settings") for apps installed from a file instead of a store: https://support.google.com/android/answer/12623953. On the Redmi Turbo 5 this blocks **Make Kavach my phone app**. Kavach notices the refusal and shows these steps in Settings:

1. Tap **Open app info** (Kavach's App info page opens).
2. Tap **⋮** (three dots, top right) › **Allow restricted settings**, and confirm with the screen lock. The ⋮ menu appears only after Android has refused once, which has already happened.
3. Come back and tap **Try again**. Android now asks "Set Awaaz Kavach as your default phone app?": choose it.

If there is no ⋮ menu, go to Settings › Apps › Default apps › Phone app › Awaaz Kavach (the **Open default apps** button). Developer route: `adb install` from a laptop does not set the restriction at all.

Until the role is granted, Kavach still warns on unknown calls through the Caller ID & spam role (the 0.1 pop-up). This worked on the owner's Redmi.

## What it cannot promise

- **Listen depends on the phone.** Some phones give apps silence while a call is on. Listen checks itself: if it hears only silence for 3 seconds, it switches to the recogniser's own microphone. If that fails too, it says "This phone does not let apps listen during a call. After the call, tell Kavach what happened." The spike APK (`kavach-listen-test-spike.apk`, not for the demo) measures which path works on a given phone.
- Telugu and Hindi Listen need the phone's speech languages. Download them before the demo: Settings › Google › Voice typing (or the Speech Services app) › Offline speech recognition › Telugu and Hindi.
- This is a debug-signed test build, not from the Play Store. Play Protect may warn. Choose **Install anyway**.

## Permissions and why

| Permission | Why | If you say no |
|---|---|---|
| Default phone app role | Kavach shows its own call screens and warning | Kavach falls back to the 0.1 behaviour: a warning pop-up (needs the Caller ID & spam role) |
| Phone calls (`CALL_PHONE`) | Place calls from the keypad, Recent and Contacts | Call opens the number in the phone's dialer instead |
| Call log | The Recent tab | The Recent tab shows "Allow" |
| Contacts | Names on calls, and no warning for people you saved. Only read, never copied | Every call counts as unknown |
| Phone status | Which SIMs can call, and call end in pop-up mode | No SIM choice; no after-call question in pop-up mode |
| Microphone | Listen, and the voice check in the Kavach tab, only while turned on | Listen and voice input are off; typing still works |
| Notifications, full-screen alerts | The incoming-call screen over other apps and on the lock screen | The call screen may appear only as a notification |
| Internet | The Kavach tab (the web app) | The Kavach tab shows the offline message |

The default phone app role grants the phone, call log and contacts permissions on most phones.

## Build the APK (needs only Docker Desktop)

From the repo folder, in PowerShell:

```powershell
powershell -ExecutionPolicy Bypass -File android\build-apk.ps1
```

The build runs inside Docker, so nothing is installed on Windows. The first run downloads about 1.5 GB (JDK, Android SDK, Gradle); later runs are quick. Running it means you accept Google's Android SDK License Agreement for the build image (the owner accepted this on 9 Dec).

The script writes two files:
- `android\dist\awaaz-kavach-companion-debug.apk` (git-ignored).
- `src\AwaazKavach.Web\wwwroot\downloads\awaaz-kavach.apk`, the website's **Get the Android app** download. This one is committed, and it goes live only when `main` is pushed.

The debug signing key lives in a Docker volume (`ak-android-debugkey`) and is never committed. Each rebuild uses the same key, so a new APK installs over the old one.

**Community reports (optional).** Put the server address in `android/spam-api.txt` (one line, for example `https://awaazkavach-spam-xxxxxx.azurewebsites.net/`; not a secret), then rebuild. With no file the feature is off and nothing is sent. See `server/README.md`.

Lint and the rules tests (the Kotlin rules must give the same verdict as the C# engine on all 83 test sentences):

```powershell
docker run --rm -v "${PWD}\android:/work" -v ak-gradle:/root/.gradle -v ak-android-debugkey:/root/.android awaaz-android-build gradle --no-daemon -q lintDebug testDebugUnitTest
```

When the C# rules or the test set change, re-export them for the phone with `dotnet run --project tests/AwaazKavach.Eval -c Release -- --export-android android/app/src`.

## Install on a phone

1. On the phone, open the website's About page and tap **Get the Android app**, or copy the APK over (WhatsApp to yourself, Drive or USB).
2. Open it. Android asks to allow installs from that app: allow it for this install. If Play Protect warns, choose **Install anyway**.
3. Open **Awaaz Kavach** and tap **Make Kavach my phone app**. Android asks you to confirm. Then allow notifications and the microphone when asked.
4. To go back, open Settings › **Use my phone's original dialer** and pick the old phone app. Uninstalling Kavach also gives the role back.

## Test matrix (run on the demo phone before Fri 11 Dec)

Note the phone model and Android version, and put the results in `docs/PROGRESS.md`. Phone A has Kavach as the phone app. Phone B is a second phone whose number is **not** saved on A.

| # | Test | Expected |
|---|---|---|
| 1 | Settings › Demo: unknown call | Incoming screen with red banner → Answer → in-call → Listen → say "share the OTP" near the phone → red alarm, spoken warning, vibration → End call → Report screen |
| 2 | B calls A, A unlocked | Kavach incoming screen with banner; phone rings |
| 3 | B calls A, A locked, screen off | Screen turns on with Kavach's incoming screen over the lock screen |
| 4 | Answer; Mute, Speaker, Keypad (press 1), Hold, Unhold | Each works; B hears the tone; hold silences both sides |
| 5 | B says "Your parcel is held, pay a fee" on speaker, A taps Listen | Words appear; alarm fires; or Kavach says the phone does not let apps hear calls |
| 6 | Hang up after 5 | Report screen: Save ticked, 1930 ticked; Report → Call 1930 now and File online offered; draft on the clipboard |
| 7 | Reports (top bar) | The report is listed; Share opens the share sheet; Delete removes it |
| 8 | Save B as a contact, B calls again | Name shown, no banner, no report after the call |
| 9 | B calls, A declines | Call ends for B; no report screen |
| 10 | A dials B from the Keypad, Recent and Contacts | Call is placed; dual SIM asks which SIM if no default |
| 11 | Type 112 on the Keypad (**do not press Call**) | "Emergency number" note. Optional: dial 1930 for real only if you mean to |
| 12 | During a call with B, a third phone calls A | Waiting card; "Answer (hold this one)" holds B; Swap switches |
| 13 | Bluetooth headset connected during a call | Audio route button appears; switching works |
| 14 | Another app's call link (a `tel:` link in Chrome) | Opens Kavach's keypad with the number filled in |
| 15 | Kavach tab | Web app loads in your language; the mic check works through Android's recogniser |
| 16 | Kavach tab, airplane mode, after one online visit | Pages still open; the offline notice shows |
| 17 | Settings › Use my phone's original dialer, pick the old app; call A | The phone's own call screen comes back |
| 18 | Settings › Delete all | The count goes to 0 |
| 19 | Redmi: Make Kavach my phone app (refused) | The amber "Your phone blocked one setting" card. App info › ⋮ › Allow restricted settings › Try again → role granted |
| 20 | Every screen | Nothing under the clock or battery icons; the bottom tabs are not hidden by the navigation bar |
| 21 | Bottom tabs in Telugu, Hindi, English, and with the phone's largest font | Icons centred; each label on one line, not cut off |
| 22 | Recent › tap a row | The number card opens: signs, Call, Message (messaging app opens with the number), Add contact (contact editor with the number), Copy |
| 23 | Contacts › tap a person | The card opens with all their numbers; Edit opens the phone's contact editor; New contact works |
| 24 | Number card › Block, then call from that number | No ring; the call shows in the call log; Settings › Blocked numbers lists it, and "Calls stopped" goes up; Unblock works |
| 25 | Number card for a 1600xxxxxx or 140xxxxxxx number | Blue information line; Block explains that TRAI rules do not allow it |
| 26 | Unknown call ringing | Decline + Block works; the Answer button pulses gently (and stays still when animations are turned off) |
| 27 | After a report with "Warn other users" (only when the server is set up) | Toast "Sent to warn others", or "Will be shared when you are online" when offline |

## Code

| File | What it does |
|---|---|
| `KavachInCallService.kt` | Android's link to Kavach for each call; shows the call screen and the call notification (Answer, Decline, End) |
| `CallManager.kt` | The calls in progress, and the elder's taps passed to Android (answer, decline, end, hold, swap, mute, route, tones), each wrapped so a fault never touches the call |
| `CallActivity.kt` | Incoming, in-call, call-waiting and alarm screens, Listen, and the demo caller |
| `ListenEngine.kt` | Captures the speaker-phone audio and feeds it to Android's recogniser (Android 13+), checks for silence, falls back to the recogniser's own microphone |
| `OrbView.kt` | The Listen animation: our own shield-blue orb with rings and sound bars, still when the phone asks for reduced motion |
| `ScamRules.kt` | The web app's rules engine in Kotlin, loaded from `assets/rules.json` (exported from C#) |
| `AfterCallActivity.kt`, `Reports.kt`, `ReportsActivity.kt` | One-tap report, the reports and call text kept on the phone, 24-hour clean-up |
| `MainActivity.kt` | Keypad, Recent, Contacts, Kavach tabs; "dial this number" from other apps |
| `KavachWeb.kt` | The web app in a WebView and the `KavachNative` bridge (speech recognition, text to speech) used by `voice.js` |
| `SettingsActivity.kt` | Language, phone-app role and the way back, permissions, caller language, demo, privacy |
| `PhoneData.kt` | Contacts, call log, emergency numbers, placing a call with the right SIM |
| `KavachScreeningService.kt`, `CallTracker.kt`, `Notifier.kt` | The 0.1 pop-up warning and after-call question, used when Kavach is not the phone app |
| `Shield.kt` | Block list and stopped-call log, signs on a number (1600/140, international, blocked, reported), community lookup and offline report queue |
| `NumberActivity.kt` | A number's card |
| `Ui.kt`, `Copy.kt` | Colours, buttons and cards; every line in Telugu, Hindi and English (te/hi marked REVIEW) |

There are no third-party libraries, not even AndroidX: only the Android framework and the Kotlin standard library. Minimum Android 10 (API 29); target API 35. Icons are Material Design icons (Apache 2.0).
