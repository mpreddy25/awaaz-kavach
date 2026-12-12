namespace AwaazKavach.Web.Services;

/// <summary>One published version of the Android app. Add new versions at the top of <see cref="All"/>.</summary>
public sealed record AppRelease(string Version, string Date, string[] Features, string[] Fixes, string? Note = null, bool Helper = false)
{
    public string File => $"downloads/releases/awaaz-kavach-{Version}.apk";
    public string HelperFile => $"downloads/releases/awaaz-kavach-{Version}-helper.apk";
}

/// <summary>Every Android version, newest first, for the Releases page. Files live in wwwroot/downloads/releases.</summary>
public static class AppReleases
{
    public static readonly AppRelease[] All =
    [
        new("0.7.2", "12 Dec 2026",
            ["Choose Telugu, Hindi or English the first time Kavach opens, and change the text size (Small, Normal, Large) in Settings.",
             "Repeat calls from the same number are grouped in one row in Recent.",
             "Demo edition: the top bar and Settings show whether Kavach can hear the caller (ON or OFF), and how to turn it back on."],
            ["Catches many more scam phrasings in Telugu, Hindi and English: SIM or KYC block, fake courier with police, a family member \"in an accident\", money \"sent by mistake\", bonus or job fees, share-market groups, and callers who ask for \"the code you got\" or the number on the back of your card. 199 test sentences, 0 scams called safe.",
             "A call about a hospital bill no longer raises a false alarm.",
             "Every screen stays upright, and Recent opens faster.",
             "Calls from saved contacts no longer start listening by themselves.",
             "New Kavach Phone icon."],
            "Both editions updated. The website download cannot hear the caller; that needs the demo edition, set up once over USB.", Helper: true),
        new("0.7.1", "11 Dec 2026",
            [],
            ["A caller posing as a government office (MRO, revenue, Aadhaar, municipal) and asking for your OTP is now caught as a scam, in Telugu, Hindi and English.",
             "The call screen no longer rotates.",
             "The report screen no longer comes back after a later call from a saved contact.",
             "Only a missed call leaves a notification now, not every incoming or outgoing call."],
            "The scam-detection update also reaches the website. Both editions updated. Tested on a Redmi Turbo 5.", Helper: true),
        new("0.7.0", "11 Dec 2026",
            ["Demo edition: Kavach hears the caller's own voice on one phone, without the speaker, and checks it for a scam while they talk. The team starts this from a computer."],
            [], "Tested on real calls in Telugu and English, with and without the speaker, and without internet. Hindi is not tested yet. Nothing changes in the standard edition.", Helper: true),
        new("0.6.1", "11 Dec 2026", [],
            ["\"Continue\" on the bank-app alarm goes back to the app you were opening, not to the call screen."],
            "Tested on a Redmi Turbo 5.", Helper: true),
        new("0.6.0", "11 Dec 2026",
            ["Bank-app alarm: a spoken warning and a red \"Hang up now\" screen if a bank, UPI or screen-sharing app is opened during a call with an unsaved number. Works in any language and offline. Needs \"Usage access\", turned on once in Settings."],
            [], "Known issue: \"Continue\" opens the call screen. Fixed in 0.6.1."),
        new("0.5.0", "11 Dec 2026",
            ["\"Called you N times this week\" sign for unsaved numbers that keep calling, with the Block button."],
            ["Answer, Decline and End stay on screen without scrolling.", "The OTP warning shows only while the phone rings.", "No timer while Kavach is listening."]),
        new("0.4.10", "10 Dec 2026", ["Demo edition: Live Caption can switch on only for unknown callers (needs a permission given over USB)."], []),
        new("0.4.9", "10 Dec 2026", [], ["Demo edition: a caption line that keeps growing is no longer repeated."]),
        new("0.4.8", "10 Dec 2026", ["Demo edition: checks the caller's words from the phone's Live Caption (English)."], []),
        new("0.4.6", "10 Dec 2026", [], ["Listen no longer says the phone blocks it just because nobody is speaking."]),
        new("0.4.5", "10 Dec 2026", ["Listen starts by itself when the speaker is on during a call."], []),
        new("0.4.4", "10 Dec 2026", [], ["Listen prefers speech recognition on the phone, which handles call audio better."]),
        new("0.4.3", "10 Dec 2026",
            ["Volume boost for quiet voices in Listen.", "Kavach Phone icon.", "\"Update now\" for the spam list."],
            ["Smaller contact matches on the dial pad."]),
        new("0.4.2", "10 Dec 2026", [], ["The dial pad stays in place.", "The WhatsApp card shows only for unknown callers.", "Shows when the call helper has stopped."]),
        new("0.4.1", "10 Dec 2026", ["Two editions: standard (this download) and demo (with the call helper)."],
            ["Google Play Protect blocked 0.4.0; the standard edition no longer asks for accessibility access."]),
        new("0.4.0", "10 Dec 2026",
            ["Call helper and a card for WhatsApp calls.", "Contact search on the dial pad.", "Spam types and a spam list that works offline."],
            ["The after-call report opened more than once."],
            "Not for new installs: Google Play Protect blocks it."),
        new("0.3.1", "10 Dec 2026", [], ["Fixed the crash when the app opens."]),
        new("0.3.0", "10 Dec 2026",
            ["Number card, contacts, block list and spam signs.", "Community spam reports.", "Help for phones that restrict new apps."],
            [], "Do not use: it crashes when opened. Fixed in 0.3.1."),
        new("0.2.0", "9 Dec 2026",
            ["Kavach as the phone app: keypad, recent calls, contacts and its own call screens.", "Warning for unknown callers, Listen, and a one-tap report after the call."], []),
    ];
}
