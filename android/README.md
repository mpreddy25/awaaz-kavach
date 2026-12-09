# Awaaz Kavach: Android companion

A small Android app (Android 10 or newer) that works with the Awaaz Kavach web app. When a call comes from a number you have not saved, it shows a warning right away. After that call ends, it asks "Was that call suspicious?" and opens the web app's check in your language.

**Status:** built for the finale, not yet tested on a real phone. Go or no-go on Fri 11 Dec; the web app stays the fallback.

## What it does

1. **Warning while the phone rings.** It warns only for unknown, hidden or unsaved numbers. The warning is a pop-up notification in Telugu, Hindi or English: "Unknown caller: be careful. Never share OTP or PIN. Police never arrest anyone on a video call. If they ask for money or a code, hang up." It has a **Call 1930** button, which opens the dialer with 1930 filled in; you press call yourself.
2. **Question after the call.** When an answered call from an unknown number ends, you get: "Was that call suspicious? Tell Kavach what they said." Tapping it opens https://mpreddy25.github.io/awaaz-kavach/ in Chrome, on the check screen, in your language.
3. **Main screen.** It shows whether protection is on, a language choice (three big buttons), each missing permission with the reason it is needed, a **Check what happened** button, and a **Try the warning** button. That button shows the warning, then the after-call question 5 seconds later, with no real call, so the demo works on one phone.

## What it cannot do

- **It cannot hear the call.** Android keeps call audio private from ordinary apps, so Kavach cannot judge the conversation while it happens. It warns as the call starts and helps you check afterwards. Listening during a call would need a telecom or phone-maker partnership, which is roadmap only.
- It never blocks, rejects, silences or hides a call. Every call rings as normal.
- It makes no network calls and has no INTERNET permission. It stores no phone numbers; it remembers only your language and whether a warned call is still going on.
- If the incoming-call screen fills the whole display (for example, when the phone is locked), some phones show the warning only in the notification shade. This has not been checked on a real phone yet.

## Permissions and why

| Permission | Why | If you say no |
|---|---|---|
| Caller ID & spam app role (call screening) | Android tells Kavach about each incoming call so it can warn you | No warnings. The main screen still opens the web app |
| Notifications (Android 13+) | To show the warning and the after-call question | No pop-ups |
| Contacts | So calls from people you saved get no warning. Only checked, never copied | Every call gets the warning |
| Phone status | To notice when a warned call ends | No after-call question; the warning still works |

## Build the APK (needs only Docker Desktop)

From the repo folder, in PowerShell:

```powershell
powershell -ExecutionPolicy Bypass -File android\build-apk.ps1
```

The script builds the APK inside Docker, so nothing is installed on Windows. The first run downloads about 1.5 GB (JDK, Android SDK, Gradle); later runs are quick. Running it means you accept Google's Android SDK License Agreement for the build image. The APK is written to `android\dist\awaaz-kavach-companion-debug.apk`, which is git-ignored.

The debug signing key lives in a Docker volume (`ak-android-debugkey`) and is never committed. Build outputs and any `*.jks` or `*.keystore` file are git-ignored. This is a debug build for sideloading; it is not for the Play Store.

## Install on a phone (sideload)

1. Copy `awaaz-kavach-companion-debug.apk` to the phone, for example by WhatsApp to yourself, Google Drive, or a USB cable.
2. Open it from the phone's Files app. Android asks you to allow installs from that app ("Install unknown apps"): allow it for this one install.
3. Play Protect may say the app is unknown. Choose **Install anyway**. This is expected for an app that is not from the Play Store.
4. Open **Awaaz Kavach**, pick your language, tap **Turn on protection** and choose Kavach as the Caller ID & spam app. Then allow notifications, contacts and phone status.

## Test it (two phones)

1. On the phone with Kavach, tap **Try the warning**. The warning should pop up now, and the after-call question 5 seconds later. Tap it: the web app opens on the check screen in your language.
2. From a second phone whose number is **not** saved on the first phone, call the first phone. The warning should pop up while it rings.
3. Answer the call, talk for a few seconds, then hang up. "Was that call suspicious?" should appear. Tap **Tell Kavach** and speak what the caller said.
4. Save the second phone's number as a contact and call again. There should be no warning.
5. Call again but do not answer. There should be a warning while it rings, but no after-call question.

Note on each step what you saw, the phone model and the Android version, and put the results in `docs/PROGRESS.md`.

## Code

| File | What it does |
|---|---|
| `KavachScreeningService.kt` | Gets each incoming call from Android, always lets it through, warns if the number is not a saved contact |
| `CallTracker.kt` | Notices that a warned call was answered and has ended, then asks the after-call question (call-state listener plus the phone-state broadcast; fires once) |
| `Notifier.kt` | The two notifications, Call 1930 (opens the dialer), Tell Kavach (opens the web app) |
| `MainActivity.kt` | The main screen, built with framework widgets only; text in sp so the phone's font size applies |
| `Copy.kt` | Every line in Telugu, Hindi and English. Telugu and Hindi are marked REVIEW for a native speaker |

There are no third-party libraries, not even AndroidX: only the Android framework and the Kotlin standard library. Minimum Android 10 (API 29); target API 35.
