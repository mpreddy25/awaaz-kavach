namespace AwaazKavach.Core;

/// <summary>
/// Words for Call Guard (listen to a call on speaker and warn during it).
/// NOTE FOR REVIEW: the Telugu and Hindi lines were written by the builder. Lines marked
/// "REVIEW" are the ones the owner should check first for naturalness before the finale.
/// Hindi avoids first-person verbs (which are gendered) by using the polite plural.
/// </summary>
public static class GuardCopy
{
    public static readonly Tri Entry = new("నా కాల్ వినండి", "मेरी कॉल सुनिए", "Listen to my call");

    // REVIEW (te, hi)
    public static readonly Tri EntryHint = new(
        "కాల్‌ని స్పీకర్‌లో పెట్టండి. మోసపూరిత మాటలు వినిపిస్తే వెంటనే హెచ్చరిస్తాను.",
        "कॉल को स्पीकर पर रखिए। धोखे की बात सुनते ही हम आपको सावधान करेंगे।",
        "Put the call on speaker. I warn you the moment I hear a scam.");

    public static readonly Tri Title = new("కాల్ కాపలా", "कॉल पहरा", "Call Guard");

    // REVIEW (te, hi): spoken before listening starts, so the app never hears itself.
    public static readonly Tri StartPrompt = new(
        "కాల్‌ని స్పీకర్‌లో పెట్టి, ఫోన్‌ని దగ్గరగా ఉంచండి. నేను వింటున్నాను.",
        "फ़ोन का स्पीकर ऑन कीजिए और फ़ोन पास रखिए। हम सुन रहे हैं।",
        "Put the call on speaker and keep the phone close. I am listening.");

    public static readonly Tri Start = new("వినడం మొదలుపెట్టండి", "सुनना शुरू करें", "Start listening");
    public static readonly Tri Stop = new("ఆపండి", "रोकें", "Stop");
    public static readonly Tri Listening = new("కాల్ వింటున్నాను…", "कॉल सुन रहे हैं…", "Listening to the call…");
    public static readonly Tri Paused = new("వినడం ఆపాను.", "सुनना रुका हुआ है।", "Not listening.");
    public static readonly Tri NothingYet = new(
        "ఇంకా ప్రమాదకరమైన మాటలు వినిపించలేదు.",
        "अभी तक खतरे वाली कोई बात नहीं सुनी।",
        "No danger words yet.");
    public static readonly Tri WatchOut = new("జాగ్రత్త", "सावधान", "Watch out");

    public static readonly Tri CallerSpeaks = new("కాల్ చేసిన వ్యక్తి భాష", "कॉल करने वाले की भाषा", "Caller speaks");
    public static readonly Tri CallerSaid = new("కాల్ చేసిన వ్యక్తి అన్నది", "कॉल करने वाले ने कहा", "The caller said");

    // The takeover. REVIEW (te, hi)
    public static readonly Tri HangUp = new("వెంటనే ఫోన్ పెట్టేయండి", "अभी फ़ोन काट दीजिए", "Hang up now");
    public static readonly Tri DoNotTellCode = new(
        "కోడ్ ఎవరికీ చెప్పకండి.",
        "कोड किसी को मत बताइए।",
        "Do not tell the code.");
    public static readonly Tri ListenAgain = new("మళ్ళీ వినండి", "फिर से सुनिए", "Listen again");
    public static readonly Tri Done = new("అయిపోయింది", "हो गया", "Done");
    public static readonly Tri WarnedAfter = new(
        "{0} సెకన్లు విన్న తర్వాత హెచ్చరించాను",
        "{0} सेकंड सुनने के बाद चेतावनी दी",
        "Warned after {0} s of listening");

    public static readonly Tri Sample = new("నమూనా మోసం కాల్ చూడండి", "नमूना धोखा कॉल चलाइए", "Play a sample scam call");
    public static readonly Tri SampleNote = new(
        "మైక్ లేకుండా: రాసిన కాల్ మాటలు అదే తనిఖీ గుండా వెళ్తాయి.",
        "बिना माइक के: लिखी हुई कॉल की बातें उसी जाँच से गुज़रती हैं।",
        "No microphone needed: a scripted call runs through the same check.");

    // REVIEW (te, hi)
    public static readonly Tri RestartLoop = new(
        "వినడం మాటిమాటికీ ఆగిపోతోంది. 'వినడం మొదలుపెట్టండి' నొక్కండి.",
        "सुनना बार-बार रुक रहा है। 'सुनना शुरू करें' दबाइए।",
        "Listening keeps stopping. Tap Start listening to try again.");

    // REVIEW (te, hi)
    public static readonly Tri MicProblem = new(
        "మైక్రోఫోన్ వాడలేకపోతున్నాను. నమూనా కాల్ చూడండి, లేదా ముఖ్య పేజీలో టైప్ చేసి చూడండి.",
        "माइक्रोफ़ोन नहीं चल रहा। नमूना कॉल चलाइए, या मुख्य पेज पर टाइप करके जाँचिए।",
        "I cannot use the microphone. Try the sample call, or check by typing on the main screen.");
    public static readonly Tri NoService = new(
        "వినే సేవ అందడం లేదు. ఇంటర్నెట్ చూసి మళ్ళీ మొదలుపెట్టండి.",
        "सुनने की सेवा नहीं मिल रही। इंटरनेट देखकर फिर से शुरू कीजिए।",
        "The listening service is not reachable. Check the internet and tap Start listening again.");
    public static readonly Tri NoBrowserSupport = new(
        "ఈ బ్రౌజర్ కాల్ వినలేదు. Chrome లేదా Edge వాడండి.",
        "यह ब्राउज़र कॉल नहीं सुन सकता। Chrome या Edge इस्तेमाल कीजिए।",
        "This browser cannot listen to a call. Use Chrome or Edge.");

    // REVIEW (te, hi): shown when the page runs inside another app's browser (WhatsApp, Facebook...).
    public static readonly Tri OpenInChrome = new(
        "ఈ పేజీ వేరే యాప్ లోపల తెరిచింది, ఇక్కడ వినలేను. ⋮ నొక్కి 'Chrome లో తెరవండి' ఎంచుకోండి.",
        "यह पेज किसी दूसरे ऐप के अंदर खुला है, यहाँ मैं सुन नहीं सकता। ⋮ दबाकर 'Chrome में खोलें' चुनिए।",
        "This page opened inside another app, so it cannot listen here. Tap ⋮ and choose Open in Chrome.");

    // REVIEW (te, hi): the page is newer than the cached voice script; a reload fixes it.
    public static readonly Tri Updated = new(
        "కవచ్ ఇప్పుడే కొత్తగా అయింది. 'మళ్ళీ తెరవండి' నొక్కండి.",
        "कवच अभी अपडेट हुआ है। 'फिर से खोलें' दबाइए।",
        "Kavach was just updated. Tap Reload.");
    public static readonly Tri Reload = new("మళ్ళీ తెరవండి", "फिर से खोलें", "Reload");

    // REVIEW (te, hi): on a phone the call is on this same phone, so point to the second-device use
    // and to the after-call check. The quoted name matches Home's "Check what happened" tile.
    public static readonly Tri PhoneHint = new(
        "కాల్ స్పీకర్‌లో ఉన్నప్పుడు దీన్ని దగ్గర్లోని వేరే ఫోన్ లేదా టాబ్లెట్‌లో వాడండి. ఈ ఫోన్‌లో అయితే, కాల్ అయిపోయాక 'ఏమి జరిగిందో చెప్పండి' నొక్కండి.",
        "कॉल स्पीकर पर हो तो इसे पास रखे दूसरे फ़ोन या टैबलेट पर चलाइए। इसी फ़ोन पर हों तो कॉल के बाद 'क्या हुआ, बताइए' दबाइए।",
        "Use this on another phone or tablet near the call on speaker. On this phone, after the call, tap Check what happened.");

    public static readonly Tri Privacy = new(
        "ఏదీ రికార్డ్ చేయము, దాచము. మాటను రాతగా మార్చడానికి బ్రౌజర్ స్పీచ్ సేవ వాడుతుంది; తనిఖీ ఈ పరికరంలోనే.",
        "कुछ भी रिकॉर्ड या सेव नहीं होता। बोली को शब्दों में बदलने के लिए ब्राउज़र की स्पीच सेवा लगती है; जाँच इसी डिवाइस पर होती है।",
        "Nothing is recorded or saved. The browser's speech service turns speech into text; the check runs on this device.");

    public static readonly Tri SecondDevice = new(
        "ఈ పరికరాన్ని ఫోన్ పక్కన ఉంచండి (ఉదా: ఇంట్లో టాబ్లెట్ లేదా ల్యాప్‌టాప్).",
        "यह डिवाइस फ़ोन के पास रखिए (जैसे घर का टैबलेट या लैपटॉप)।",
        "Keep this device next to the phone (for example a tablet or laptop at home).");

    /// <summary>What is spoken on the takeover: hang up, the reason, and "do not tell the code" when a code is at stake.</summary>
    public static Tri Warning(string rule)
    {
        var reason = Copy.Reason(rule);
        bool code = rule is "CRED_REQUEST" or "GOVT_CRED" or "REMOTE_APP" or "QR_SCAN";
        string Line(Lang l) => HangUp[l] + (l == Lang.Hi ? "। " : ". ") + reason[l] + (code ? " " + DoNotTellCode[l] : "");
        return new(Line(Lang.Te), Line(Lang.Hi), Line(Lang.En));
    }

    /// <summary>A scripted scam call in the caller's language, for demos with no microphone.</summary>
    public static IReadOnlyList<string> SampleCall(Lang callerLang) => callerLang switch
    {
        Lang.Te =>
        [
            "నమస్కారం సార్, నేను SBI హెడ్ ఆఫీస్ నుండి మాట్లాడుతున్నాను.",
            "మీ అకౌంట్‌లో చిన్న సమస్య ఉంది.",
            "మీ మొబైల్‌కి ఇప్పుడు ఒక కోడ్ వచ్చి ఉంటుంది.",
            "ఆ ఓటీపీ త్వరగా చెప్పండి, లేకపోతే అకౌంట్ బ్లాక్ అవుతుంది.",
        ],
        Lang.Hi =>
        [
            "नमस्ते जी, मैं एसबीआई हेड ऑफिस से बोल रहा हूँ।",
            "आपके खाते में कुछ दिक्कत है।",
            "आपके मोबाइल पर एक कोड आया होगा।",
            "वो ओटीपी जल्दी बता दीजिए, नहीं तो खाता बंद हो जाएगा।",
        ],
        _ =>
        [
            "Hello sir, I am calling from the SBI head office.",
            "There is a small problem with your account.",
            "You will have received a six digit code on your mobile just now.",
            "Please tell me that OTP quickly or your account will be blocked.",
        ],
    };
}
