namespace AwaazKavach.Core;

/// <summary>
/// Words for the finale screens: first-run setup, the two-button Home, the offline notice
/// and the About and privacy page. Lines marked REVIEW need the owner's check for
/// naturalness in Telugu and Hindi. Hindi avoids gendered first-person verbs.
/// </summary>
public static class AppCopy
{
    // ---------- Home ----------
    public static readonly Tri CheckWhatHappened = new("ఏమి జరిగిందో చెప్పండి", "क्या हुआ, बताइए", "Check what happened");
    // REVIEW (te, hi)
    public static readonly Tri CheckHint = new(
        "కాల్ లేదా మెసేజ్ గురించి మాట్లాడండి, మోసమో కాదో చెబుతాను.",
        "कॉल या मैसेज के बारे में बोलिए, धोखा है या नहीं, बताएँगे।",
        "Tell me about a call or message, and I will say if it is a scam.");
    public static readonly Tri AboutLink = new("మా గురించి, గోప్యత", "हमारे बारे में, गोपनीयता", "About and privacy");

    // ---------- offline ----------
    // REVIEW (te, hi)
    public static readonly Tri Offline = new(
        "ఇంటర్నెట్ లేదు. స్క్రీన్లు పని చేస్తాయి, కానీ వినడానికి ఇంటర్నెట్ కావాలి. ఉదాహరణలు చూడండి లేదా టైప్ చేయండి.",
        "इंटरनेट नहीं है। स्क्रीन चलेंगी, पर सुनने के लिए इंटरनेट चाहिए। उदाहरण आज़माइए या टाइप कीजिए।",
        "You are offline. The screens work, but listening needs the internet. Try an example or type instead.");

    // ---------- first-run setup ----------
    public static readonly Tri SetupTitle = new("స్వాగతం", "स्वागत है", "Welcome");
    // REVIEW (te, hi)
    public static readonly Tri SetupIntro = new(
        "మూడు చిన్న విషయాలు. ఏదైనా దాటవేయవచ్చు, తర్వాత మార్చుకోవచ్చు.",
        "तीन छोटी बातें। कुछ भी छोड़ सकते हैं, बाद में बदल सकते हैं।",
        "Three small things. You can skip any of them and change them later.");
    public static readonly Tri SetupStepLanguage = new("1. మీ భాష", "1. आपकी भाषा", "1. Your language");
    public static readonly Tri SetupStepFamily = new("2. ఎవరికి చెప్పాలి?", "2. किसको बताएँ?", "2. Who should we tell?");
    // REVIEW (te, hi)
    public static readonly Tri SetupFamilyHint = new(
        "మోసం అనిపిస్తే, ఈ నంబర్‌కి వాట్సాప్ మెసేజ్ సిద్ధం చేస్తాం. పంపు మీరే నొక్కాలి. నంబర్ ఈ ఫోన్‌లోనే ఉంటుంది.",
        "धोखा लगे तो इस नंबर के लिए WhatsApp मैसेज तैयार होगा। भेजें आप ही दबाएँगे। नंबर इसी फ़ोन में रहता है।",
        "If something looks like a scam, a WhatsApp message to this number is made ready. You press Send. The number stays on this phone.");
    public static readonly Tri SetupStepInstall = new("3. హోమ్ స్క్రీన్‌పై పెట్టండి", "3. होम स्क्रीन पर लगाइए", "3. Put it on your home screen");
    // REVIEW (te, hi)
    public static readonly Tri SetupInstallHint = new(
        "అప్పుడు ఇది ఒక యాప్ లాగా ఒక్క నొక్కుతో తెరుచుకుంటుంది.",
        "फिर यह ऐप की तरह एक बार दबाने से खुलेगा।",
        "Then it opens with one tap, like an app.");
    public static readonly Tri Install = new("హోమ్ స్క్రీన్‌కి జోడించండి", "होम स्क्रीन पर जोड़ें", "Add to home screen");
    public static readonly Tri Installed = new("జోడించబడింది", "जोड़ दिया गया", "Added");
    // REVIEW (te, hi)
    public static readonly Tri InstallManual = new(
        "Chrome లో ⋮ మెనూ తెరిచి 'హోమ్ స్క్రీన్‌కి జోడించు' ఎంచుకోండి. iPhone లో షేర్ ⬆ తర్వాత 'Add to Home Screen'.",
        "Chrome में ⋮ मेनू खोलकर 'होम स्क्रीन पर जोड़ें' चुनिए। iPhone पर शेयर ⬆ के बाद 'Add to Home Screen'।",
        "In Chrome, open the ⋮ menu and choose 'Add to Home screen'. On iPhone, tap Share ⬆, then 'Add to Home Screen'.");
    public static readonly Tri SetupDone = new("మొదలుపెడదాం", "शुरू करें", "Let's start");
    public static readonly Tri Skip = new("దాటవేయండి", "छोड़ें", "Skip");
    public static readonly Tri StartSetup = new("ఇప్పుడే సెట్ చేయండి", "अभी सेट करें", "Set up now");
    public static readonly Tri ChangeSetup = new("భాష, కుటుంబ నంబర్ మార్చండి", "भाषा, परिवार का नंबर बदलें", "Change language and family number");
    public static readonly Tri NumberNotValid = new(
        "10 అంకెల మొబైల్ నంబర్ రాయండి.",
        "10 अंकों का मोबाइल नंबर लिखिए।",
        "Enter a 10-digit mobile number.");

    // ---------- About and privacy ----------
    public static readonly Tri AboutTitle = new("అవాజ్ కవచ్ గురించి", "आवाज़ कवच के बारे में", "About Awaaz Kavach");
    // REVIEW (te, hi)
    public static readonly Tri AboutWhat = new(
        "పెద్దవాళ్ళ కోసం మాటతో పనిచేసే మోసం కవచం. ఏమి జరిగిందో చెప్పండి, మోసమో కాదో, ఏమి చేయాలో చెబుతుంది. కాల్ స్పీకర్‌లో ఉంటే, మోసగాడు కోడ్ అడిగిన క్షణమే హెచ్చరిస్తుంది.",
        "बुज़ुर्गों के लिए आवाज़ से चलने वाला धोखा-कवच। बताइए क्या हुआ, यह बताएगा कि धोखा है या नहीं और क्या करना है। कॉल स्पीकर पर हो तो ठग के कोड माँगते ही चेतावनी देगा।",
        "A voice-first scam shield for elders. Say what happened and it tells you if it is a scam and what to do. With a call on speaker, it warns you the moment the caller asks for a code.");
    // ---------- Get the Android app ----------
    // REVIEW (te, hi)
    public static readonly Tri GetAppTitle = new("ఆండ్రాయిడ్ యాప్ తీసుకోండి", "Android ऐप लीजिए", "Get the Android app");
    // REVIEW (te, hi)
    public static readonly Tri GetAppWhat = new(
        "అవాజ్ కవచ్ మీ ఫోన్ యాప్‌గా: తెలియని నంబర్ నుండి కాల్ వస్తే పెద్ద హెచ్చరిక, కాల్ స్పీకర్‌లో ఉంటే మోసగాడి మాటలు విని వెంటనే గట్టిగా హెచ్చరిస్తుంది, కాల్ అయిన తర్వాత ఒక్క నొక్కుతో రిపోర్ట్.",
        "आवाज़ कवच आपके फ़ोन ऐप की तरह: अनजान नंबर से कॉल आए तो बड़ी चेतावनी, कॉल स्पीकर पर हो तो ठग की बात सुनकर तुरंत ज़ोर से चेतावनी, कॉल के बाद एक टैप में रिपोर्ट।",
        "Awaaz Kavach as your phone app: a big warning when an unknown number calls, a loud alarm the moment a caller on speaker asks for a code or money, and a one-tap report after the call.");
    // REVIEW (te, hi)
    public static readonly Tri GetAppButton = new("ఆండ్రాయిడ్ యాప్ డౌన్‌లోడ్ (సుమారు 3 MB)", "Android ऐप डाउनलोड (लगभग 3 MB)", "Download the Android app (about 3 MB)");
    // REVIEW (te, hi)
    public static readonly Tri GetAppStep1 = new(
        "ఆండ్రాయిడ్ 10 లేదా కొత్తది కావాలి. ఇది పరీక్ష వెర్షన్, ప్లే స్టోర్‌లో లేదు. ఇన్‌స్టాల్ చేసేటప్పుడు ఫోన్ \"ఈ మూలం నుండి అనుమతించాలా\" అని అడుగుతుంది: అనుమతించండి.",
        "Android 10 या नया चाहिए। यह टेस्ट वर्ज़न है, Play Store पर नहीं है। इंस्टॉल करते समय फ़ोन पूछेगा \"इस स्रोत से अनुमति दें?\": अनुमति दीजिए।",
        "Needs Android 10 or newer. This is a test build, not on the Play Store, so your phone will ask to allow installs from this browser: allow it.");
    // REVIEW (te, hi)
    public static readonly Tri GetAppStep2 = new(
        "యాప్ తెరిచి \"కవచ్‌ను నా ఫోన్ యాప్‌గా చేయి\" నొక్కండి. కాల్స్ మామూలుగానే మోగుతాయి; కవచ్ ఏ కాల్‌నూ ఆపదు, ఎత్తదు. సెట్టింగ్స్‌లో ఎప్పుడైనా పాత ఫోన్ యాప్‌కు మారవచ్చు.",
        "ऐप खोलकर \"कवच को मेरा फ़ोन ऐप बनाएँ\" दबाइए। कॉल पहले की तरह बजेंगी; कवच कोई कॉल न रोकता है, न उठाता है। सेटिंग्स में कभी भी पुराने फ़ोन ऐप पर लौट सकते हैं।",
        "Open it and tap \"Make Kavach my phone app\". Calls ring as before; Kavach never blocks or answers a call. You can switch back to your old phone app any time in Settings.");
    // REVIEW (te, hi)
    public static readonly Tri GetAppStep3 = new(
        "కాల్ వింటున్నప్పుడు స్పీకర్ ఆన్ చేయండి. కొన్ని ఫోన్లు కాల్ శబ్దాన్ని యాప్‌లకు ఇవ్వవు; అప్పుడు కవచ్ అదే చెబుతుంది, కాల్ తర్వాత ఏమి జరిగిందో చెప్పండి.",
        "सुनवाने के लिए कॉल स्पीकर पर रखिए। कुछ फ़ोन कॉल की आवाज़ ऐप को नहीं देते; तब कवच यही बताएगा, और आप कॉल के बाद बताइए क्या हुआ।",
        "For Listen, put the call on speaker. Some phones keep call sound from apps; Kavach then says so, and you can tell it what happened after the call.");

    public static readonly Tri PrivacyTitle = new("మీ గోప్యత", "आपकी गोपनीयता", "Your privacy");
    // REVIEW (te, hi)
    public static readonly Tri PrivacyServer = new(
        "మీ మాటలు మాకు చేరవు: సమాచారం అందుకునే సర్వర్ మాకు లేదు. తనిఖీలు ఎక్కడా దాచము. మోసం తనిఖీ ఈ ఫోన్‌లోనే జరుగుతుంది.",
        "आपकी बातें हम तक नहीं पहुँचतीं: डेटा लेने वाला हमारा कोई सर्वर नहीं है। जाँचें कहीं सेव नहीं होतीं। धोखे की जाँच इसी फ़ोन पर होती है।",
        "Nothing you say reaches us: we run no server that receives data, and no check is stored anywhere. The scam check runs on this phone.");
    public static readonly Tri PrivacySpeech = new(
        "మాటను రాతగా మార్చడం బ్రౌజర్ చేస్తుంది: Chrome లో అది Google సేవకు, Edge లో Microsoft సేవకు వెళ్తుంది. అందుకే వినడానికి ఇంటర్నెట్ కావాలి.",
        "बोली को शब्दों में बदलने का काम ब्राउज़र करता है: Chrome में यह Google की सेवा को, Edge में Microsoft की सेवा को जाती है। इसलिए सुनने के लिए इंटरनेट चाहिए।",
        "Turning speech into text is done by the browser: in Chrome it goes to Google's speech service, in Edge to Microsoft's. That is why listening needs the internet.");
    public static readonly Tri PrivacyDevice = new(
        "మీ భాష, కుటుంబ నంబర్ ఈ ఫోన్‌లోనే ఉంటాయి. ఇటీవలి తనిఖీలు యాప్ మూసేస్తే పోతాయి.",
        "आपकी भाषा और परिवार का नंबर इसी फ़ोन में रहते हैं। हाल की जाँचें ऐप बंद करने पर मिट जाती हैं।",
        "Your language and family number stay on this phone. Recent checks disappear when you close the app.");
    public static readonly Tri PrivacySend = new(
        "యాప్ ఏదీ తనంతట తాను పంపదు. కుటుంబానికి మెసేజ్ మీరు పంపు నొక్కితేనే వెళ్తుంది.",
        "ऐप अपने आप कुछ नहीं भेजता। परिवार को मैसेज तभी जाता है जब आप भेजें दबाते हैं।",
        "The app never sends anything by itself. A message to family goes only when you press Send.");
    public static readonly Tri AccuracyTitle = new("ఎంత ఖచ్చితం?", "कितना सही?", "How accurate is it?");
    public static readonly Tri AccuracyLine = new(
        "{0}/{1} పరీక్ష వాక్యాలు సరిగ్గా, {2} మోసాలను సురక్షితం అనలేదు. ఈ వాక్యాలు మేమే రాశాం; పెద్దవాళ్ళ నిజమైన మాటలతో పరీక్ష తర్వాతి అడుగు.",
        "{0}/{1} जाँच वाक्य सही, {2} धोखों को सुरक्षित नहीं कहा। ये वाक्य हमने खुद लिखे हैं; बुज़ुर्गों की असली आवाज़ से जाँच अगला कदम है।",
        "{0}/{1} test sentences right, {2} scams called safe. We wrote these sentences ourselves; testing with real elders' speech is the next step.");
    public static readonly Tri AccuracyOpen = new("పూర్తి నివేదిక చూడండి", "पूरी रिपोर्ट देखें", "See the full report");
    public static readonly Tri HelpTitle = new("మోసం జరిగితే", "धोखा हो जाए तो", "If you were cheated");
    public static readonly Tri HelpLine = new(
        "వెంటనే 1930కి కాల్ చేయండి (జాతీయ సైబర్ మోసం హెల్ప్‌లైన్), లేదా cybercrime.gov.in లో ఫిర్యాదు చేయండి.",
        "तुरंत 1930 पर कॉल करें (राष्ट्रीय साइबर धोखाधड़ी हेल्पलाइन), या cybercrime.gov.in पर शिकायत करें।",
        "Call 1930 at once (the national cyber fraud helpline), or complain at cybercrime.gov.in.");
    public static readonly Tri NoChecksYet = new("ఇంకా తనిఖీలు లేవు.", "अभी कोई जाँच नहीं।", "No checks yet.");
    public static readonly Tri Back = new("← వెనక్కి", "← वापस", "← Back");
}
