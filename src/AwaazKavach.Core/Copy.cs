namespace AwaazKavach.Core;

/// <summary>
/// Every word the elder hears or reads, in Telugu, Hindi and English.
/// Spoken replies are at most two short sentences: the reason, then the action.
/// NOTE FOR REVIEW: Telugu and Hindi lines were written by the builder and need a native
/// speaker's check for naturalness before the demo (tracked in docs/PROGRESS.md).
/// </summary>
public static class Copy
{
    public static Tri Headline(Verdict v) => v switch
    {
        Verdict.Scam => new("ఇది మోసం", "यह धोखा है", "This is a scam"),
        Verdict.BeCareful => new("జాగ్రత్తగా ఉండండి", "सावधान रहें", "Be careful"),
        _ => new("ప్రమాదం కనిపించడం లేదు", "खतरे की बात नहीं लगती", "Looks safe"),
    };

    public static string VerdictCode(Verdict v) => v switch
    {
        Verdict.Scam => "SCAM",
        Verdict.BeCareful => "BE_CAREFUL",
        _ => "LIKELY_SAFE",
    };

    public static Tri Reason(string rule) => rule switch
    {
        "ARREST_THREAT" or "POLICE_VIDEO" or "PARCEL_POLICE" or "COP_HANDOFF" => new(
            "పోలీసులు ఫోన్ లేదా వీడియో కాల్‌లో ఎవరినీ అరెస్ట్ చేయరు.",
            "पुलिस कभी फ़ोन या वीडियो कॉल पर गिरफ़्तार नहीं करती।",
            "Police never arrest anyone on a phone or video call."),
        "CRED_REQUEST" => new(
            "బ్యాంకు వాళ్ళు గానీ, అధికారులు గానీ OTP లేదా PIN ఎప్పుడూ అడగరు.",
            "कोई भी बैंक या सरकारी अधिकारी कभी आपका OTP या PIN नहीं माँगता।",
            "No real bank or officer ever asks for your OTP or PIN."),
        "GOVT_CRED" => new(
            "రెవెన్యూ, ఎంఆర్ఓ, ఆధార్, మునిసిపల్ లాంటి ప్రభుత్వ కార్యాలయాలు ఫోన్‌లో OTP గానీ PIN గానీ ఎప్పుడూ అడగవు.",
            "राजस्व, एमआरओ, आधार या नगरपालिका जैसे सरकारी दफ़्तर फ़ोन पर कभी OTP या PIN नहीं माँगते।",
            "No government office (revenue, MRO, Aadhaar, municipal) ever asks for your OTP or PIN over the phone."),
        "GOVT_UPDATE" => new(
            "ప్రభుత్వ కార్యాలయాలు ఫోన్‌లో 'వివరాలు అప్‌డేట్ చేయండి, కేవైసీ చేయండి' అని అడగవు. నేరుగా ఆఫీసుకు వెళ్లి నిర్ధారించుకోండి.",
            "सरकारी दफ़्तर फ़ोन पर 'जानकारी अपडेट करो, केवाईसी करो' नहीं कहते। खुद दफ़्तर जाकर पक्का करें।",
            "Government offices do not call to 'update your details' or 'do KYC'. Check by visiting the office in person."),
        "REMOTE_APP" => new(
            "ఇలాంటి యాప్‌లతో అపరిచితులు మీ ఫోన్‌ను నడిపించి, మీ ఖాతా ఖాళీ చేయగలరు.",
            "ऐसे ऐप से अजनबी आपका फ़ोन चलाकर खाता खाली कर सकते हैं।",
            "Apps like this let a stranger control your phone and empty your account."),
        "PARCEL_FEE" => new(
            "కొరియర్ లేదా కస్టమ్స్ వాళ్ళు ఫోన్‌లో గానీ మెసేజ్‌లో గానీ ఫీజు అడగరు.",
            "कूरियर या कस्टम वाले कभी कॉल या मैसेज पर फ़ीस नहीं माँगते।",
            "Courier and customs never ask for a fee over a call or message."),
        "PRIZE" => new(
            "మీరు పాల్గొనని లాటరీని మీరు గెలవలేరు.",
            "जिस लॉटरी में आपने भाग नहीं लिया, उसे आप नहीं जीत सकते।",
            "You cannot win a lottery you never entered."),
        "ACCOUNT_THREAT" => new(
            "బ్యాంకులు, ఆఫీసులు ఫోన్‌లో బెదిరించి ఖాతా గానీ కరెంట్ గానీ ఆపవు.",
            "बैंक या दफ़्तर फ़ोन पर धमकाकर खाता या बिजली बंद नहीं करते।",
            "Real banks and offices never threaten to block your account or cut your power over a call."),
        "QR_SCAN" => new(
            "డబ్బులు తీసుకోవడానికి QR స్కాన్ గానీ PIN గానీ అవసరం లేదు.",
            "पैसे पाने के लिए कभी QR स्कैन या PIN की ज़रूरत नहीं होती।",
            "You never scan a code or enter a PIN to receive money."),
        "CHALLAN_LINK" => new(
            "ట్రాఫిక్ చలాన్ లేదా కోర్టు నోటీసు లింక్‌తో మెసేజ్‌లో రావు.",
            "ट्रैफ़िक चालान या कोर्ट नोटिस मैसेज के लिंक से नहीं आते।",
            "Real traffic challans and court notices do not come as a message with a payment link."),
        "QR_SOFT" => new(
            "QR స్కాన్ చేస్తే మీ ఖాతా నుండి డబ్బులు పోవచ్చు.",
            "QR स्कैन करने से आपके खाते से पैसे जा सकते हैं।",
            "Scanning a QR code can take money out of your account."),
        "CHALLAN_SOFT" => new(
            "చలాన్ నిజమో కాదో అధికారిక వెబ్‌సైట్‌లోనే చూడాలి.",
            "चालान असली है या नहीं, यह सिर्फ़ सरकारी वेबसाइट पर देखें।",
            "Check a challan only on the official government website."),
        "URGENT_MONEY" or "FAMILY_EMERGENCY" => new(
            "ఆలోచించే సమయం ఇవ్వకుండా మోసగాళ్ళు తొందర పెడతారు.",
            "ठग जल्दबाज़ी कराते हैं ताकि आप सोच न सकें।",
            "Scammers rush you so you cannot think."),
        "EASY_MONEY" => new(
            "మీ డబ్బు రెట్టింపు చేస్తామని ఎవరూ హామీ ఇవ్వలేరు.",
            "कोई भी आपका पैसा दोगुना करने का वादा नहीं कर सकता।",
            "Nobody can promise to double your money."),
        // REVIEW (te/hi): added 12 Dec after the off-script test
        "WRONG_TRANSFER" => new(
            "పొరపాటున వచ్చిన డబ్బును బ్యాంకే వెనక్కి తీసుకుంటుంది, మీరు తిరిగి పంపాల్సిన అవసరం లేదు.",
            "गलती से आए पैसे बैंक खुद वापस लेता है, आपको वापस भेजने की ज़रूरत नहीं।",
            "Money sent by mistake is reversed by the bank, never by you sending it back."),
        "ADVANCE_FEE" => new(
            "నిజమైన బోనస్, రీఫండ్, గిఫ్ట్ లేదా ఉద్యోగం కోసం ముందు ఫీజు కట్టమని ఎవరూ అడగరు.",
            "असली बोनस, रिफंड, गिफ्ट या नौकरी के लिए पहले फ़ीस नहीं माँगी जाती।",
            "Real bonuses, refunds, gifts and jobs never ask you to pay a fee first."),
        "CRED_MENTION" => new(
            "OTP లేదా PIN మీ కోసం మాత్రమే.",
            "OTP या PIN सिर्फ़ आपके लिए है।",
            "An OTP or PIN is only for you."),
        "POLICE_SOFT" or "COP_MONEY" => new(
            "నిజమైన పోలీసులు రాతపూర్వక నోటీసు పంపుతారు, ఫోన్‌లో డబ్బులు అడగరు.",
            "असली पुलिस लिखित नोटिस भेजती है, फ़ोन पर पैसे नहीं माँगती।",
            "Real police send a written notice, they do not demand money on the phone."),
        "LINK_SOFT" or "LINK_DETAILS" => new(
            "మెసేజ్‌లలో వచ్చే లింకులు మీ వివరాలను దొంగిలించవచ్చు.",
            "मैसेज में आए लिंक आपकी जानकारी चुरा सकते हैं।",
            "Links in messages can steal your details."),
        "BLOCK_SOFT" => new(
            "ఖాతా బ్లాక్ అవుతుందని భయపెట్టడం మోసగాళ్ళ పాత ఉపాయం.",
            "खाता बंद होने का डर दिखाना ठगों की पुरानी चाल है।",
            "Scaring you that your account will be blocked is an old trick."),
        "SAFE_CONTEXT" => new(
            "ఇందులో అనుమానించాల్సిన విషయాలేమీ కనిపించలేదు.",
            "मुझे कोई खतरे का संकेत नहीं मिला।",
            "I found no warning signs."),
        _ => new(
            "ఇది సురక్షితమో కాదో నాకు ఖచ్చితంగా తెలియదు.",
            "मुझे पक्का नहीं पता कि यह सुरक्षित है।",
            "I am not sure this is safe."),
    };

    public static Tri Action(string rule) => rule switch
    {
        "ARREST_THREAT" or "POLICE_VIDEO" or "PARCEL_POLICE" or "COP_HANDOFF" or "COP_MONEY" => new(
            "వెంటనే ఫోన్ పెట్టేసి 1930కి కాల్ చేయండి.",
            "अभी फ़ोन काटें और 1930 पर कॉल करें।",
            "Hang up now and call 1930."),
        "CRED_REQUEST" => new(
            "ఎవరికీ చెప్పకండి. ఫోన్ పెట్టేయండి.",
            "किसी को न बताएँ। फ़ोन काट दें।",
            "Do not share it. Hang up."),
        "GOVT_CRED" => new(
            "OTP గానీ PIN గానీ ఎవరికీ చెప్పకండి. ఫోన్ పెట్టేయండి.",
            "OTP या PIN किसी को न बताएँ। फ़ोन काट दें।",
            "Do not share your OTP or PIN. Hang up."),
        "GOVT_UPDATE" => new(
            "ఫోన్‌లో ఏ వివరాలూ ఇవ్వకండి. అవసరమైతే నేరుగా ఆఫీసుకు వెళ్లండి.",
            "फ़ोन पर कोई जानकारी न दें। ज़रूरत हो तो खुद दफ़्तर जाएँ।",
            "Do not give any details over the phone. Visit the office in person if needed."),
        "REMOTE_APP" => new(
            "ఏ యాప్ ఇన్‌స్టాల్ చేయకండి. ఫోన్ పెట్టేయండి.",
            "कोई ऐप इंस्टॉल न करें। फ़ोन काट दें।",
            "Do not install anything. Hang up."),
        "PARCEL_FEE" => new(
            "డబ్బులు కట్టకండి. ఆ మెసేజ్ డిలీట్ చేయండి.",
            "पैसे न भेजें। मैसेज डिलीट करें।",
            "Do not pay. Delete the message."),
        "PRIZE" => new(
            "బహుమతి కోసం ఏ ఫీజూ కట్టకండి.",
            "इनाम के लिए कोई फ़ीस न भरें।",
            "Do not pay any fee to claim it."),
        "ACCOUNT_THREAT" => new(
            "ఫోన్ పెట్టేసి, మీరే ఆఫీసుకి లేదా బ్యాంక్‌కి వెళ్ళండి.",
            "फ़ोन काटें और खुद दफ़्तर या बैंक जाएँ।",
            "Hang up and visit the office or bank yourself."),
        "QR_SCAN" => new(
            "స్కాన్ చేయకండి. ఆ మెసేజ్ పట్టించుకోకండి.",
            "स्कैन न करें। उस संदेश को अनदेखा करें।",
            "Do not scan it. Ignore the request."),
        "CHALLAN_LINK" or "CHALLAN_SOFT" => new(
            "ఆ లింక్ నొక్కకండి, డబ్బులు కట్టకండి.",
            "लिंक न दबाएँ, पैसे न भरें।",
            "Do not tap the link or pay from it."),
        "QR_SOFT" => new(
            "స్కాన్ చేయకండి. ముందు మీ వాళ్ళని అడగండి.",
            "स्कैन न करें। पहले परिवार से पूछें।",
            "Do not scan it. Ask your family first."),
        "URGENT_MONEY" or "FAMILY_EMERGENCY" => new(
            "డబ్బులు పంపకండి. మీ వాళ్ళకి వారి సొంత నంబర్‌కే కాల్ చేయండి.",
            "पैसे न भेजें। अपने परिवार को उनके अपने नंबर पर कॉल करें।",
            "Do not send money. Call your family on their own number."),
        "EASY_MONEY" or "ADVANCE_FEE" => new(
            "ఏమీ కట్టకండి, పెట్టుబడి పెట్టకండి.",
            "कुछ भी न भरें, न निवेश करें।",
            "Do not pay or invest anything."),
        "WRONG_TRANSFER" => new(
            "ఏమీ పంపకండి. మీ బ్యాంక్‌లో బ్యాలెన్స్ చూసుకోండి.",
            "कुछ न भेजें। अपने बैंक में बैलेंस देखें।",
            "Do not send anything. Check your balance with your bank."),
        "CRED_MENTION" => new(
            "ఫోన్‌లో అయినా సరే, ఎవరికీ చెప్పకండి.",
            "फ़ोन पर भी, किसी को न बताएँ।",
            "Never read it out to anyone, even on a call."),
        "POLICE_SOFT" => new(
            "డబ్బులు కట్టకండి. నిర్ధారణ కోసం 1930కి కాల్ చేయండి.",
            "पैसे न दें। जाँच के लिए 1930 पर कॉल करें।",
            "Do not pay. Call 1930 to check."),
        "LINK_SOFT" or "LINK_DETAILS" => new(
            "ఆ లింక్ నొక్కకండి. ముందు మీ వాళ్ళని అడగండి.",
            "लिंक न दबाएँ। पहले परिवार से पूछें।",
            "Do not tap it. Ask your family first."),
        "SAFE_CONTEXT" => new(
            "అయినా, OTP లేదా PIN ఎవరికీ చెప్పకండి.",
            "फिर भी, OTP या PIN कभी किसी को न बताएँ।",
            "Still, never share an OTP or PIN."),
        _ => new(
            "మీ వాళ్ళతో మాట్లాడే వరకు డబ్బులు గానీ వివరాలు గానీ ఇవ్వకండి.",
            "परिवार से बात करने तक न पैसे दें, न कोई जानकारी।",
            "Do not pay or share anything until you check with family."),
    };

    /// <summary>Short label for the "why" chip on the verdict card.</summary>
    public static Tri Why(string rule) => rule switch
    {
        "ARREST_THREAT" => new("అరెస్ట్ బెదిరింపు", "गिरफ़्तारी की धमकी", "Arrest threat"),
        "POLICE_VIDEO" => new("వీడియో కాల్‌లో 'పోలీస్'", "वीडियो कॉल पर 'पुलिस'", "'Police' on a video call"),
        "CRED_REQUEST" => new("రహస్య కోడ్ అడిగారు", "गुप्त कोड माँगा", "Asked for a secret code"),
        "REMOTE_APP" => new("యాప్ ఇన్‌స్టాల్ చేయమన్నారు", "ऐप इंस्टॉल करने को कहा", "Asked to install an app"),
        "GOVT_CRED" => new("ప్రభుత్వ ఆఫీస్ పేరుతో OTP", "सरकारी दफ़्तर के नाम पर OTP", "'Govt office' asking for OTP"),
        "GOVT_UPDATE" => new("ప్రభుత్వ ఆఫీస్ పేరుతో 'అప్‌డేట్'", "सरकारी दफ़्तर के नाम पर 'अपडेट'", "'Govt office' asking to 'update'"),
        "PARCEL_FEE" => new("పార్సిల్ ఫీజు", "पार्सल फ़ीस", "Parcel fee"),
        "PRIZE" => new("బహుమతి / లాటరీ", "इनाम / लॉटरी", "Prize or lottery"),
        "ACCOUNT_THREAT" => new("బ్లాక్ / కట్ బెదిరింపు", "बंद करने की धमकी", "Threat to block or cut off"),
        "QR_SCAN" => new("QR స్కాన్ చేయమన్నారు", "QR स्कैन करने को कहा", "Asked to scan a QR code"),
        "CHALLAN_LINK" => new("చలాన్ లింక్", "चालान का लिंक", "Challan payment link"),
        "CHALLAN_SOFT" => new("చలాన్ / నోటీసు", "चालान / नोटिस", "Challan or notice"),
        "QR_SOFT" => new("QR కోడ్", "QR कोड", "QR code"),
        "URGENT_MONEY" => new("తొందరగా డబ్బులు", "जल्दी पैसे", "Urgent money"),
        "PARCEL_POLICE" => new("పార్సిల్ + పోలీస్ కథ", "पार्सल + पुलिस की कहानी", "Parcel and police story"),
        "COP_HANDOFF" => new("'పోలీస్/సీబీఐ'కి కాల్ ట్రాన్స్‌ఫర్", "'पुलिस/सीबीआई' को कॉल ट्रांसफ़र", "Call 'transferred' to police or CBI"),
        "COP_MONEY" => new("పోలీస్ పేరుతో డబ్బులు", "पुलिस के नाम पर पैसे", "Money in the name of police"),
        "FAMILY_EMERGENCY" => new("కుటుంబ అత్యవసరం పేరుతో డబ్బులు", "परिवार की इमरजेंसी के नाम पर पैसे", "Family emergency money"),
        "WRONG_TRANSFER" => new("'పొరపాటున పంపాను'", "'गलती से भेजे'", "'Sent by mistake'"),
        "ADVANCE_FEE" => new("ముందు ఫీజు కట్టమన్నారు", "पहले फ़ीस माँगी", "Pay first to get money"),
        "LINK_DETAILS" => new("లింక్‌లో వివరాలు", "लिंक पर जानकारी", "Link asking for details"),
        "EASY_MONEY" => new("సులభంగా డబ్బు ఆశ", "आसान पैसे का लालच", "Easy money promise"),
        "CRED_MENTION" => new("OTP / PIN ప్రస్తావన", "OTP / PIN का ज़िक्र", "OTP or PIN mentioned"),
        "POLICE_SOFT" => new("పోలీస్ / కేసు ప్రస్తావన", "पुलिस / केस का ज़िक्र", "Police or case mentioned"),
        "LINK_SOFT" => new("లింక్", "लिंक", "A link"),
        "BLOCK_SOFT" => new("ఖాతా బ్లాక్", "खाता बंद", "Account block"),
        "MONEY_SOFT" => new("డబ్బు విషయం", "पैसों की बात", "Money involved"),
        "UNKNOWN_SOFT" => new("తెలియని వ్యక్తి", "अनजान व्यक्ति", "Unknown caller"),
        "BANK_SOFT" => new("బ్యాంక్ పేరుతో", "बैंक के नाम पर", "Bank mentioned"),
        "SAFE_CONTEXT" => new("సాధారణ విషయం", "सामान्य बात", "Ordinary situation"),
        _ => new("స్పష్టంగా లేదు", "साफ़ नहीं है", "Not clear"),
    };

    /// <summary>Complaint category for the report draft (English, like the official portal).</summary>
    public static string ComplaintCategory(string rule) => rule switch
    {
        "ARREST_THREAT" or "POLICE_VIDEO" or "POLICE_SOFT" or "PARCEL_POLICE" or "COP_HANDOFF" or "COP_MONEY" => "Impersonation of police or officials (\"digital arrest\")",
        "CRED_REQUEST" or "CRED_MENTION" or "BANK_SOFT" => "Online financial fraud: OTP / bank impersonation",
        "REMOTE_APP" => "Online financial fraud: remote-access app",
        "GOVT_CRED" or "GOVT_UPDATE" => "Impersonation of a government office (revenue / MRO / Aadhaar)",
        "PARCEL_FEE" => "Courier or customs fee fraud",
        "PRIZE" => "Lottery or prize fraud",
        "ACCOUNT_THREAT" or "BLOCK_SOFT" => "KYC, account-block or utility disconnection fraud",
        "QR_SCAN" or "QR_SOFT" => "UPI / QR code fraud",
        "CHALLAN_LINK" or "CHALLAN_SOFT" => "Fake e-challan or legal notice",
        "LINK_DETAILS" => "Phishing link",
        "URGENT_MONEY" or "MONEY_SOFT" or "FAMILY_EMERGENCY" or "WRONG_TRANSFER" => "Impersonation: urgent money request",
        "EASY_MONEY" or "ADVANCE_FEE" => "Investment, job or advance-fee fraud",
        _ => "Suspicious call or message",
    };

    // ---------- UI strings ----------

    public static readonly Tri AppTagline = new(
        "మాట్లాడండి. వినండి. సురక్షితంగా ఉండండి.",
        "बोलिए। सुनिए। सुरक्षित रहिए।",
        "Speak. Listen. Stay safe.");

    public static readonly Tri Greeting = new(
        "నమస్తే. ఏమి జరిగిందో చెప్పండి, అది మోసమో కాదో చూస్తాను.",
        "नमस्ते। बताइए क्या हुआ, हम देखेंगे कि यह धोखा है या नहीं।",
        "Namaste. Tell me what happened, and I will check if it is a scam.");

    public static readonly Tri TapToSpeak = new("బటన్ నొక్కి మాట్లాడండి", "बटन दबाकर बोलिए", "Tap and speak");
    public static readonly Tri Listening = new("వింటున్నాను…", "सुन रहे हैं…", "Listening…");
    public static readonly Tri TapToStop = new("ఆపడానికి నొక్కండి", "रोकने के लिए दबाएँ", "Tap to stop");
    public static readonly Tri Thinking = new("చూస్తున్నాను…", "जाँच रहे हैं…", "Checking…");
    public static readonly Tri ChooseLanguage = new("భాష", "भाषा", "Language");

    public static readonly Tri ConfirmTitle = new("మీరు ఇదే చెప్పారా?", "क्या आपने यही कहा?", "Did you say this?");
    public static readonly Tri ConfirmSpoken = new("నేను విన్నది: {0}. సరేనా?", "मैंने सुना: {0}। क्या यह सही है?", "I heard: {0}. Is that right?");
    public static readonly Tri LowConfidence = new(
        "మీరు చెప్పింది నాకు సరిగ్గా వినిపించలేదేమో. నేను విన్నది నెమ్మదిగా చెబుతాను.",
        "शायद मैंने ठीक से नहीं सुना। जो सुना, धीरे से दोहराते हैं।",
        "I may not have heard you right. Let me repeat it slowly.");
    public static readonly Tri Yes = new("అవును", "हाँ", "Yes");
    public static readonly Tri No = new("కాదు", "नहीं", "No");
    public static readonly Tri YesNoNudge = new(
        "\"అవును\" లేదా \"కాదు\" అని చెప్పండి, లేదా బటన్ నొక్కండి.",
        "\"हाँ\" या \"नहीं\" बोलिए, या बटन दबाइए।",
        "Say yes or no, or tap a button.");
    public static readonly Tri SayYesNo = new("\"అవును\" లేదా \"కాదు\" అనండి", "\"हाँ\" या \"नहीं\" बोलिए", "Say \"yes\" or \"no\"");

    public static readonly Tri Silence = new(
        "నాకు వినిపించలేదు. ఫోన్ దగ్గరగా పెట్టుకుని మళ్ళీ చెప్పండి.",
        "मुझे सुनाई नहीं दिया। फ़ोन पास रखकर फिर से बोलिए।",
        "I could not hear you. Please speak closer to the phone.");
    public static readonly Tri SayAgain = new(
        "క్షమించండి. దయచేసి మళ్ళీ చెప్పండి.",
        "माफ़ कीजिए। कृपया फिर से बोलिए।",
        "Sorry. Please say it again.");
    public static readonly Tri ChooseWhatHappened = new(
        "ఏమి జరిగిందో కింద ఎంచుకోండి.",
        "नीचे से चुनिए कि क्या हुआ।",
        "Choose what happened below.");
    public static readonly Tri MicDenied = new(
        "మైక్రోఫోన్ వాడలేకపోతున్నాను. కింద ఎంచుకోండి లేదా టైప్ చేయండి.",
        "माइक्रोफ़ोन नहीं चल रहा। नीचे से चुनिए या टाइप कीजिए।",
        "I cannot use the microphone. Choose below or type instead.");
    public static readonly Tri Unsupported = new(
        "ఈ బ్రౌజర్ వినలేదు. Chrome లేదా Edge వాడండి, లేదా కింద ఎంచుకోండి.",
        "यह ब्राउज़र सुन नहीं सकता। Chrome या Edge इस्तेमाल करें, या नीचे से चुनिए।",
        "This browser cannot listen. Use Chrome or Edge, or choose below.");
    public static readonly Tri NetworkError = new(
        "వినే సేవ అందుబాటులో లేదు. కింద ఎంచుకోండి లేదా టైప్ చేయండి.",
        "सुनने की सेवा अभी उपलब्ध नहीं है। नीचे से चुनिए या टाइप कीजिए।",
        "The listening service is not reachable. Choose below or type instead.");
    public static readonly Tri NoVoice = new(
        "ఈ ఫోన్‌లో తెలుగు వాయిస్ లేదు, అందుకే రాసి చూపిస్తున్నాను.",
        "इस डिवाइस में हिन्दी आवाज़ नहीं है, इसलिए लिखकर दिखा रहे हैं।",
        "No voice for this language on this device, so the answer is shown as text.");

    public static readonly Tri TypeInstead = new("టైప్ చేయండి", "टाइप करें", "Type instead");
    public static readonly Tri TypePlaceholder = new("ఏమి జరిగిందో రాయండి…", "लिखिए क्या हुआ…", "Write what happened…");
    public static readonly Tri Check = new("చూడండి", "जाँचें", "Check");
    public static readonly Tri TryExample = new("ఉదాహరణ ప్రయత్నించండి", "उदाहरण आज़माएँ", "Try an example");

    public static readonly Tri ChoiceOtp = new("OTP అడిగారు", "OTP माँगा", "Asked for OTP");
    public static readonly Tri ChoiceParcel = new("పార్సిల్ ఫీజు", "पार्सल फ़ीस", "Parcel fee");
    public static readonly Tri ChoicePrize = new("బహుమతి / లాటరీ", "इनाम / लॉटरी", "Prize or lottery");
    public static readonly Tri ChoiceThreat = new("పోలీస్ బెదిరింపు", "पुलिस की धमकी", "Police threat");
    public static readonly Tri ChoiceOther = new("ఇంకేదైనా", "कुछ और", "Something else");

    public static readonly Tri SampleOtp = new(
        "బ్యాంక్ నుండి కాల్ వచ్చింది, OTP చెప్పమని అడుగుతున్నారు",
        "बैंक से फ़ोन आया, वो मेरा OTP माँग रहे हैं",
        "Someone called from the bank and wants my OTP");
    public static readonly Tri SampleParcel = new(
        "మీ పార్సిల్ ఆగిపోయింది, 50 రూపాయలు ఫీజు కట్టాలి అని మెసేజ్ వచ్చింది",
        "मैसेज आया कि मेरा पार्सल रुका है, 50 रुपये फ़ीस भरनी होगी",
        "A message says my parcel is held and I must pay a 50 rupee fee");
    public static readonly Tri SamplePrize = new(
        "మీరు 25 లక్షల లాటరీ గెలిచారు అని ఫోన్ వచ్చింది",
        "फ़ोन आया कि मैंने 25 लाख की लॉटरी जीती है",
        "They called to say I won a 25 lakh lottery");
    public static readonly Tri SampleThreat = new(
        "వీడియో కాల్‌లో పోలీస్ ఆఫీసర్ నన్ను డిజిటల్ అరెస్ట్ చేస్తామని బెదిరించారు",
        "वीडियो कॉल पर पुलिस वाले ने कहा कि मुझे डिजिटल अरेस्ट करेंगे",
        "A police officer on a video call said I am under digital arrest");
    public static readonly Tri SampleOwnOtp = new(
        "నా లాగిన్ కోసం నాకే OTP వచ్చింది, ఎవరూ ఫోన్ చేయలేదు",
        "मेरे अपने लॉगिन के लिए OTP आया, किसी ने फ़ोन नहीं किया",
        "I got an OTP for my own login, nobody called me");

    public static readonly Tri FamilyQuestion = new("మీ వాళ్ళకి చెప్పమంటారా?", "क्या आपके परिवार को बताएँ?", "Should I tell your family?");
    public static readonly Tri TellFamily = new("మా వాళ్ళకి చెప్పండి", "परिवार को बताएँ", "Tell my family");
    public static readonly Tri FamilySimulated = new(
        "ఏదీ ఆటోమేటిక్‌గా పంపబడదు. వాట్సాప్ లేదా SMS సందేశంతో తెరుచుకుంటుంది, పంపు మీరే నొక్కాలి.",
        "अपने आप कुछ नहीं भेजा जाता। WhatsApp या SMS संदेश के साथ खुलेगा, भेजें आप ही दबाएँगे।",
        "Nothing is sent automatically. WhatsApp or SMS opens with the message ready, and you press Send.");
    public static readonly Tri FamilyDone = new(
        "ఈ సందేశాన్ని మీ వాళ్ళకి పంపండి.",
        "यह संदेश अपने परिवार को भेजिए।",
        "Send this message to your family.");
    public static readonly Tri FamilyAskNumber = new(
        "మీ అబ్బాయి లేదా అమ్మాయి ఫోన్ నంబర్ చెప్పండి. లేదా ఆకుపచ్చ బటన్ నొక్కి వాట్సాప్‌లో ఎంచుకోండి.",
        "अपने बेटे या बेटी का फ़ोन नंबर बोलिए। या हरा बटन दबाकर WhatsApp में चुनिए।",
        "Say your son's or daughter's phone number. Or tap the green button and choose them in WhatsApp.");
    public static readonly Tri FamilySaved = new(
        "నంబర్ దాచాను. పంపడానికి ఆకుపచ్చ బటన్ నొక్కండి.",
        "नंबर सेव हो गया। भेजने के लिए हरा बटन दबाइए।",
        "Number saved. Tap the green button to send.");
    public static readonly Tri FamilyReady = new(
        "పంపడానికి ఆకుపచ్చ బటన్ నొక్కండి.",
        "भेजने के लिए हरा बटन दबाइए।",
        "Tap the green button to send.");
    public static readonly Tri FamilyMessage = new(
        "అవాజ్ కవచ్ హెచ్చరిక: నాకు ఇప్పుడే అనుమానాస్పద కాల్ లేదా మెసేజ్ వచ్చింది. ఫలితం: {0}. అనుమానపు మాటలు: {1}. సలహా: {2} దయచేసి నాకు ఫోన్ చేయండి.",
        "आवाज़ कवच चेतावनी: मुझे अभी एक संदिग्ध कॉल या मैसेज आया। नतीजा: {0}। खतरे वाले शब्द: {1}। सलाह: {2} कृपया मुझे फ़ोन करें।",
        "Awaaz Kavach alert: I just got a suspicious call or message. Result: {0}. Warning words: {1}. Advice: {2} Please call me.");
    public static readonly Tri SendWhatsApp = new("వాట్సాప్‌లో పంపండి", "WhatsApp पर भेजें", "Send on WhatsApp");
    public static readonly Tri SendSms = new("SMS పంపండి", "SMS भेजें", "Send SMS");
    public static readonly Tri FamilyTo = new("ఎవరికి", "किसको", "To");
    public static readonly Tri FamilyAnyone = new("వాట్సాప్‌లో ఎంచుకోండి", "WhatsApp में चुनें", "Choose in WhatsApp");
    public static readonly Tri FamilySetNumber = new("కుటుంబ నంబర్", "परिवार का नंबर", "Family number");
    public static readonly Tri FamilyNameLabel = new("పేరు (ఉదా: రవి)", "नाम (जैसे: रवि)", "Name (e.g. Ravi)");
    public static readonly Tri Save = new("దాచు", "सेव करें", "Save");
    public static readonly Tri ChangeNumber = new("నంబర్ మార్చండి", "नंबर बदलें", "Change number");
    public static readonly Tri SpeakNumber = new("నంబర్ చెప్పండి", "नंबर बोलें", "Say the number");

    public static readonly Tri ReportIt = new("ఫిర్యాదు చెప్పండి", "शिकायत बोलें", "Report it");
    public static readonly Tri CheckAnother = new("ఇంకొకటి చూడండి", "एक और जाँचें", "Check another");
    public static readonly Tri Call1930 = new("1930కి కాల్ చేయండి", "1930 पर कॉल करें", "Call 1930");
    public static readonly Tri ReportPrompt = new(
        "ఏమి జరిగిందో ఒకసారి చెప్పండి: ఎలా సంప్రదించారు, వారి నంబర్, ఎంత డబ్బు పోయింది, ఎప్పుడు.",
        "एक बार बताइए क्या हुआ: कैसे संपर्क किया, उनका नंबर, कितने पैसे गए, और कब।",
        "Tell me once what happened: how they contacted you, their number, how much money, and when.");
    public static readonly Tri ReportTitle = new("ఫిర్యాదు ముసాయిదా", "शिकायत का मसौदा", "Complaint draft");
    public static readonly Tri ReportDraftOnly = new(
        "ఇది ముసాయిదా మాత్రమే. ఇంకా ఫైల్ చేయలేదు. ఫైల్ చేయడానికి 1930కి కాల్ చేయండి లేదా cybercrime.gov.in చూడండి.",
        "यह सिर्फ़ मसौदा है, अभी दर्ज नहीं हुआ। दर्ज करने के लिए 1930 पर कॉल करें या cybercrime.gov.in पर जाएँ।",
        "Draft only. It has not been filed. To file it, call 1930 or visit cybercrime.gov.in.");
    public static readonly Tri ReportReady = new(
        "మీ ఫిర్యాదు ముసాయిదా సిద్ధం. ఒకసారి చూసి సరిచేయండి.",
        "आपकी शिकायत का मसौदा तैयार है। एक बार देखकर ठीक कर लें।",
        "Your complaint draft is ready. Please check it once.");
    public static readonly Tri Copy_ = new("కాపీ", "कॉपी", "Copy");
    public static readonly Tri Copied = new("కాపీ అయింది", "कॉपी हो गया", "Copied");
    public static readonly Tri Print = new("ప్రింట్", "प्रिंट", "Print");
    public static readonly Tri NotMentioned = new("చెప్పలేదు, ఇక్కడ రాయండి", "नहीं बताया, यहाँ लिखें", "Not mentioned, add it here");

    public static readonly Tri FieldCategory = new("ఫిర్యాదు రకం", "शिकायत का प्रकार", "Complaint category");
    public static readonly Tri FieldWhen = new("తేదీ, సమయం", "तारीख और समय", "Date and time");
    public static readonly Tri FieldHow = new("ఎలా సంప్రదించారు", "कैसे संपर्क किया", "How they contacted you");
    public static readonly Tri FieldNumber = new("వారి ఫోన్ నంబర్", "उनका फ़ोन नंबर", "Suspect phone number");
    public static readonly Tri FieldAmount = new("పోయిన డబ్బు", "गई हुई रकम", "Amount lost");
    public static readonly Tri FieldWhat = new("ఏమి జరిగింది (మీ మాటల్లో)", "क्या हुआ (आपके शब्दों में)", "What happened (your words)");

    public static readonly Tri HeardLabel = new("మీరు చెప్పింది", "आपने कहा", "You said");
    public static readonly Tri WhyLabel = new("ఎందుకు", "क्यों", "Why");
    public static readonly Tri History = new("ఇటీవలి తనిఖీలు", "हाल की जाँचें", "Recent checks");
    public static readonly Tri StepSpeak = new("మాట్లాడండి", "बोलिए", "Speak");
    public static readonly Tri StepCheck = new("తనిఖీ", "जाँच", "Check");
    public static readonly Tri StepAct = new("చర్య", "कदम", "Act");

    public static readonly Tri FooterPhone = new(
        "భవిష్యత్తులో: యాప్ అవసరం లేకుండా, ఒక నంబర్‌కి కాల్ చేసి మాట్లాడవచ్చు (ఇంకా నిర్మించలేదు).",
        "आगे चलकर: बिना ऐप के, एक नंबर पर कॉल करके बोल सकेंगे (अभी बना नहीं है)।",
        "In production, elders would dial one phone number, with no app to install (not built yet).");
    public static readonly Tri FooterPrivacy = new(
        "తీర్పు మీ బ్రౌజర్‌లోనే జరుగుతుంది. కీలు అవసరం లేదు.",
        "जाँच आपके ब्राउज़र में ही होती है। कोई key ज़रूरी नहीं।",
        "The check runs in your browser. No keys needed.");
}
