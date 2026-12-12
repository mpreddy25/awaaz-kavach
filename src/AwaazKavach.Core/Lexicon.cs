namespace AwaazKavach.Core;

/// <summary>
/// Word groups the rules engine looks for. Each group mixes English, Telugu script,
/// Devanagari, and the Roman-script spellings people use in mixed speech
/// ("OTP adugutunnaru", "paise bhejo"). Speech recognisers in te-IN and hi-IN mode often
/// write English loan words in the native script, so both forms are listed.
/// Latin-letter terms match on word boundaries; Indic-script terms match as substrings
/// because Telugu and Hindi attach suffixes (ఓటీపీని, ओटीपी को).
/// </summary>
public static class Lexicon
{
    public static readonly IReadOnlyDictionary<string, string[]> Groups = new Dictionary<string, string[]>
    {
        // Secret codes and credentials
        ["CRED"] =
        [
            "otp", "o t p", "one time password", "pin", "pin number", "atm pin", "upi pin", "mpin", "m pin",
            "cvv", "c v v", "password", "passcode", "verification code", "otp code", "card number", "card details",
            // Callers avoid the word OTP ("tell me the six digits"); found in the Gemini review of Call Guard
            "digits", "six digit", "6 digit", "four digit", "4 digit", "the code", "code number", "chhe ankon", "aaru ankelu",
            "అంకెలు", "కోడ్", "अंकों", "अंक वाला", "कोड", // not bare "अंक": it would match "अंकल" (uncle)
            "ఓటీపీ", "ఓటిపి", "ఓ టి పి", "ఓటీపి", "పిన్", "పాస్వర్డ్", "సీవీవీ", "కార్డు నంబర్", "కార్డ్ నంబర్",
            "ओटीपी", "ओ टी पी", "पिन", "पासवर्ड", "सीवीवी", "कार्ड नंबर",
            // Off-script finale test (12 Dec): callers name the code by where it came from, or ask for the card's back
            "back of your card", "back of the card", "number on the back", "16 digits", "sixteen digits", "ankelu", "solah ank",
            "came on your phone", "come on your phone", "got on sms", "code you just got", "message that came", "message aaya", "jo message aaya", "jo number aaya", "uska code",
            "vachina message", "vachina code", "vachina number",
            "కార్డ్ వెనుక", "కార్డు వెనుక", "వచ్చిన మెసేజ్", "వచ్చిన కోడ్", "వచ్చిన నంబర్", "ఫోన్‌కి వచ్చిన", "ఫోన్ కి వచ్చిన",
            "कार्ड के पीछे", "सोलह अंक", "जो मैसेज आया", "जो नंबर आया", "मैसेज आया है", "फोन पर जो", "फ़ोन पर जो",
            "number we just sent", "code we sent", "code we just sent", "jo code bheja", "code bheja hai", "pampina code", "పంపిన కోడ్", "भेजा गया कोड", "जो कोड भेजा",
        ],

        // Someone asking the elder to hand something over
        ["ASK"] =
        [
            "ask", "asked", "asking", "share", "shared", "tell", "told me to", "give", "send", "read out", "read it",
            "enter", "type it", "wants", "want my", "needs my", "demand", "demanded",
            "batao", "bataiye", "bataye", "bata do", "batane", "maanga", "manga", "maang", "maange", "poocha", "pucha", "puchha",
            "de do", "dedo", "bhejo", "bhejiye", "chahiye",
            "cheppandi", "cheppamani", "cheppamannaru", "cheppu", "adigaru", "adigadu", "adigindi", "adugutunnaru", "adugutunnadu",
            "pampandi", "ivvandi", "ivvamannaru", "kavali",
            "చెప్పండి", "చెప్పమన్నారు", "చెప్పమని", "చెప్పు", "అడిగారు", "అడిగాడు", "అడిగింది", "అడుగుతున్నారు", "అడుగుతున్నాడు",
            "పంపండి", "ఇవ్వండి", "ఇవ్వమన్నారు", "కావాలి",
            "बताओ", "बताइए", "बताइये", "बता दो", "बताने", "बताना", "मांगा", "मांग", "मांगे", "मांगी", "पूछा", "पूछ रहे", "दे दो", "भेजो", "भेजिए", "चाहिए", "शेयर",
            // How a caller asks, heard live by Call Guard ("OTP bata dijiye", "read me the code")
            "read me", "can you tell", "tell me", "let me know", "confirm the", "say the", "just say",
            "bata dijiye", "bata dijiyega", "batado", "boliye", "bol dijiye", "bolo", "padhiye", "padh ke", "padh kar", "share kijiye", "share karo",
            "cheppeyandi", "cheppagalara", "cheppali", "chadavandi", "chaduvandi", "share cheyandi",
            "చెప్పేయండి", "చెప్పగలరా", "చెప్పాలి", "చదవండి", "చదివి", "షేర్ చేయండి",
            "बता दीजिए", "बता दीजिये", "बताएं", "बताएँ", "बोलिए", "बोलिये", "बोल दीजिए", "पढ़िए", "पढ़कर", "पढ़ के", "शेयर कीजिए",
            "need the", "need your", "sunaiye", "sunao", "सुनाइए", "सुनाओ", "बोल दीजिए",
        ],

        ["PARCEL"] =
        [
            "parcel", "courier", "package", "customs", "fedex", "dhl", "shipment",
            "పార్సిల్", "పార్సెల్", "కొరియర్", "ప్యాకేజీ", "కస్టమ్స్",
            "पार्सल", "कूरियर", "कुरियर", "पैकेज", "कस्टम",
        ],

        ["FEE_HELD"] =
        [
            "fee", "fees", "charge", "charges", "pay", "payment", "held", "stuck", "seized", "drugs", "duty", "release", "blocked",
            "paise", "bharo", "bharna", "ruka", "roka", "kattali", "kattamani", "kattandi", "aagindi", "aagipoyindi",
            "ఫీజు", "ఫీ", "ఛార్జ్", "కట్టాలి", "కట్టమని", "కట్టండి", "చెల్లించాలి", "ఆగిపోయింది", "ఆగింది", "ఆపేశారు", "డ్రగ్స్",
            "फीस", "शुल्क", "चार्ज", "भरना", "भरनी", "भरो", "पैसे", "रुका", "रोका", "ड्रग्स", "ड्यूटी",
        ],

        ["ARREST"] =
        [
            "digital arrest", "arrest", "arrested", "warrant", "jail", "giraftar", "giraftaar", "money laundering", "narcotics",
            "అరెస్ట్", "అరెస్టు", "వారెంట్", "జైలు", "జైల్",
            "गिरफ्तार", "गिरफ्तारी", "अरेस्ट", "वारंट", "जेल", "मनी लॉन्ड्रिंग",
            "misused", "being misused", "illegal activities", "दुरुपयोग", "गलत इस्तेमाल", "దుర్వినియోగం",
        ],

        ["POLICE"] =
        [
            "police", "officer", "cbi", "crime branch", "cyber cell", "court", "case", "fir", "trai", "customs officer",
            "crime", "criminal", "నేరం", "నేరంతో", "నేరస్థ", "अपराध", "अपराधी",
            "పోలీస్", "పోలీసు", "పోలీసులు", "ఆఫీసర్", "కేసు", "కోర్టు", "సీబీఐ",
            "पुलिस", "अफसर", "ऑफिसर", "अधिकारी", "केस", "कोर्ट", "सीबीआई",
        ],

        ["VIDEO"] =
        [
            "video call", "video calling", "skype", "video lo", "video pe",
            "వీడియో కాల్", "వీడియో", "वीडियो कॉल", "वीडियो",
            "camera on", "keep the camera", "कैमरा ऑन", "కెమెరా ఆన్", "కెమెరా ఆన్ చేయండి",
        ],

        ["PRIZE"] =
        [
            "lottery", "prize", "jackpot", "lucky draw", "winner", "you won", "you have won", "i won", "kbc", "kaun banega",
            "inaam", "inam", "jeeta", "jeete", "jeet gaye", "bahumati", "gelicharu", "gelchukunnaru", "gelichanu",
            "లాటరీ", "బహుమతి", "ప్రైజ్", "గెలిచారు", "గెలుచుకున్నారు", "గెలిచాను", "లక్కీ డ్రా",
            "लॉटरी", "लाटरी", "इनाम", "ईनाम", "पुरस्कार", "जीता", "जीते", "जीती", "जीत गए", "लकी ड्रॉ", "केबीसी",
            "free iphone", "won an iphone", "आईफोन मिला", "ఐఫోన్ గిఫ్ట్",
        ],

        ["MONEY"] =
        [
            "send money", "transfer", "pay", "upi", "bill", "bharo", "kattandi", "google pay", "gpay", "phonepe", "paytm", "deposit", "money", "rupees",
            "paise bhejo", "paise bhejiye", "paisa", "paise", "dabbulu", "dabbu", "dabbulu pampandi",
            "డబ్బులు", "డబ్బు", "ట్రాన్స్ఫర్", "పైసలు", "రూపాయలు", "గూగుల్ పే", "ఫోన్ పే", "ఫోన్పే", "పేటీఎం", "యూపీఐ",
            "गूगल पे", "फोन पे", "फोनपे", "पेटीएम", "यूपीआई",
            "पैसे", "पैसा", "ट्रांसफर", "जमा", "रुपये", "रुपए", "बिल", "भरो", "బిల్లు", "కట్టండి",
        ],

        ["URGENT"] =
        [
            "urgent", "urgently", "immediately", "right now", "now itself", "within", "minutes", "hurry", "quickly",
            "jaldi", "turant", "abhi", "ventane", "tondaraga", "ippude",
            // accident / hospital moved to EMERGENCY (12 Dec): "hospital bill" alone was a false alarm
            "emergency",
            "వెంటనే", "త్వరగా", "ఇప్పుడే", "తొందరగా",
            "अर्जेंट", "तुरंत", "जल्दी", "अभी",
        ],

        ["BLOCK"] =
        [
            "account block", "account will be blocked", "will be blocked", "blocked", "block ho", "band ho jayega", "band ho jaega",
            "kyc", "suspend", "suspended", "deactivate", "block avutundi", "sim band", "sim block",
            "disconnect", "disconnected", "power cut", "current cut", "electricity will be cut", "bijli kat", "current cut avutundi",
            "కరెంట్ కట్", "కట్ చేస్తాం", "బిజిలీ", "कट जाएगी", "कट जाएगा", "काट देंगे", "बिजली कट",
            "తీసేస్తారు", "తీసేస్తాం", "ఆపేస్తారు", "ఆపేస్తాం", "లైట్లు తీస", "कनेक्शन काट", "बिजली काट", "connection cut",
            "బ్లాక్", "కేవైసీ", "కెవైసి", "బంద్",
            "ब्लॉक", "बंद हो जाएगा", "बंद हो जायेगा", "केवाईसी",
            "will be cut", "connection will be cut", "cut tonight", "will stop working", "band hone wala", "बंद होने वाला", "काट दिया जाएगा", "काट दी जाएगी",
        ],

        ["APP"] =
        [
            "anydesk", "any desk", "teamviewer", "team viewer", "quick support", "quicksupport", "rustdesk", "screen share",
            "screen sharing", "apk", "install", "download the app", "download app", "app download", "download this app",
            "ఎనీడెస్క్", "ఎనీ డెస్క్", "యాప్ డౌన్లోడ్", "ఇన్స్టాల్", "ఏపీకే",
            "एनीडेस्क", "ऐप डाउनलोड", "इंस्टॉल", "इंस्टाल", "स्क्रीन शेयर",
            "app i send", "app that i send", "app i am sending", "open the app i", "जो ऐप भेज", "ऐप भेज रहा", "నేను పంపే యాప్", "pampe app",
        ],

        ["INVEST"] =
        [
            "double your money", "money double", "paisa double", "double ho", "guaranteed return", "guaranteed profit",
            "high returns", "part time job", "work from home", "like videos", "youtube like", "crypto", "trading tip",
            "రెట్టింపు", "డబుల్", "పార్ట్ టైమ్ జాబ్",
            "डबल", "दोगुना", "निवेश", "पार्ट टाइम जॉब",
            // task and review scams (Telegram "hotel review", "like and earn")
            "telegram", "hotel review", "write reviews", "rate hotels", "daily earning", "earn daily", "earn from home", "prepaid task",
            "రివ్యూ", "టెలిగ్రామ్", "టాస్క్", "రోజూ సంపాదించ", "ఇంట్లో నుండి సంపాదించ",
            "टेलीग्राम", "रिव्यू", "टास्क", "कमाओ", "कमाइए", "रोज़ कमा", "रोज कमा", "रोजाना",
            "stock market tips", "share market tips", "trading group", "investment group", "percent profit", "profit every week", "weekly profit",
            "प्रतिशत मुनाफा", "मुनाफा पक्का", "मुनाफ़ा पक्का", "शेयर मार्केट ग्रुप", "శాతం లాభం", "లాభం గ్యారంటీ", "గ్రూప్ లో చేరండి",
        ],

        ["QR"] =
        [
            "qr code", "qr", "scan", "scanner", "క్యూఆర్", "స్కాన్", "क्यूआर", "स्कैन",
        ],

        // Words for receiving money: a QR code or PIN is never needed to receive
        ["RECEIVE"] =
        [
            "receive", "receiving", "get money", "get the money", "credited", "allowance", "refund", "cashback", "milenge", "milega", "paane",
            "పొందడానికి", "వస్తాయి", "వస్తుంది", "జమ అవుతుంది", "రీఫండ్",
            "मिलेंगे", "मिलेगा", "पाने", "रिफंड", "कैशबैक",
        ],

        // Traffic e-challan and court-notice messages
        ["CHALLAN"] =
        [
            "challan", "e challan", "echallan", "traffic fine", "court notice", "court action", "legal notice",
            "చలాన్", "చలానా", "ట్రాఫిక్ ఫైన్", "కోర్టు నోటీసు",
            "चालान", "ई चालान", "कोर्ट नोटिस", "कानूनी नोटिस",
        ],

        // Deadlines used to frighten people into acting before they can check
        ["DEADLINE"] =
        [
            "hours", "today itself", "tonight", "within", "minutes", "ghante", "aaj raat", "ee roju", "gantallo",
            "గంటల్లో", "ఈ రోజే", "ఈరోజు", "ఈ రాత్రి", "రాత్రికి", "సాయంత్రానికి", "ఇవాళే", "घंटे", "आज रात", "आज ही", "रात तक", "शाम तक",
        ],

        ["LINK"] =
        [
            "link", "click", "లింక్", "క్లిక్", "लिंक", "क्लिक",
        ],

        ["UNKNOWN"] =
        [
            "unknown number", "strange number", "stranger", "don't know who", "dont know who", "teliyani", "anjaan", "anjan",
            "తెలియని", "అపరిచిత", "अनजान", "अंजान",
        ],

        ["BANK"] =
        [
            "bank", "sbi", "hdfc", "icici", "bank manager", "బ్యాంక్", "బ్యాంకు", "बैंक",
        ],

        // A caller claiming to be a government office (a common cover for OTP and "update KYC" scams)
        ["GOVT"] =
        [
            "mro office", "mro", "m r o", "revenue office", "revenue department", "revenue inspector",
            "tahsildar", "tehsildar", "mandal office", "mandal revenue", "collector office", "collectorate",
            "municipal office", "municipality", "municipal corporation", "corporation office", "panchayat",
            "gram panchayat", "sachivalayam", "village secretariat", "aadhaar office", "aadhaar centre", "uidai",
            "ration office", "ration card office", "electricity board", "electricity department", "income tax department",
            "gst office", "government office", "govt office", "sarkari daftar", "sarkari karyalay", "meeseva",
            "ఎంఆర్ఓ", "రెవెన్యూ ఆఫీస్", "రెవెన్యూ కార్యాలయం", "తహసీల్దార్", "మండల కార్యాలయం", "కలెక్టర్ ఆఫీస్",
            "మునిసిపల్", "మునిసిపాలిటీ", "పంచాయతీ", "సచివాలయం", "ఆధార్ కేంద్రం", "ఆధార్ ఆఫీస్", "రేషన్ కార్యాలయం",
            "ప్రభుత్వ కార్యాలయం", "ప్రభుత్వ ఆఫీస్", "మీసేవ", "విద్యుత్ శాఖ",
            "एमआरओ", "राजस्व कार्यालय", "राजस्व विभाग", "तहसीलदार", "तहसील", "कलेक्टर कार्यालय", "कलेक्ट्रेट",
            "नगर निगम", "नगरपालिका", "पंचायत", "सचिवालय", "आधार केंद्र", "आधार कार्यालय", "यूआईडीएआई",
            "राशन कार्यालय", "बिजली विभाग", "बिजली बोर्ड", "आयकर विभाग", "सरकारी कार्यालय", "सरकारी दफ्तर", "सरकारी दफ़्तर",
        ],

        // "Update / verify your details, KYC, Aadhaar" over a call: how an office-impersonation scam opens
        ["VERIFY"] =
        [
            "update", "updation", "verify", "verification", "re verify", "re-verify", "reverify", "re verification",
            "kyc", "re kyc", "re-kyc", "ekyc", "e kyc", "update kyc", "update your details", "update details",
            "update your address", "address update", "update aadhaar", "link aadhaar", "aadhaar link", "aadhaar seeding",
            "अपडेट", "अपडेट करें", "अपडेट करना", "वेरिफाई", "सत्यापन", "सत्यापित", "केवाईसी", "फिर से केवाईसी",
            "पता अपडेट", "जानकारी अपडेट", "आधार लिंक", "आधार अपडेट",
            "అప్‌డేట్", "అప్డేట్", "అప్‌డేట్ చేయండి", "వెరిఫై", "ధృవీకరణ", "ధృవీకరించండి", "కేవైసీ", "కేవైసి",
            "చిరునామా అప్‌డేట్", "వివరాలు అప్‌డేట్", "ఆధార్ లింక్", "ఆధార్ అప్‌డేట్",
        ],

        // Off-script finale test (12 Dec): a family emergency used to pull money
        ["EMERGENCY"] =
        [
            "accident", "hospital", "operation", "police station", "thana", "in jail", "ప్రమాదం", "ఆసుపత్రి", "హాస్పిటల్", "యాక్సిడెంట్", "ఆపరేషన్", "పోలీస్ స్టేషన్",
            "एक्सीडेंट", "अस्पताल", "हॉस्पिटल", "ऑपरेशन", "थाने", "थाना",
        ],

        ["SEND"] =
        [
            "send", "send it back", "send back", "transfer", "pampandi", "pampu", "bhejo", "bhejiye", "bhej do", "bhej dijiye", "wapas bhej", "vaapas",
            "పంపండి", "పంపు", "తిరిగి పంపండి", "भेजिए", "भेजो", "भेज दीजिए", "भेज दो", "वापस भेज",
        ],

        // Amounts named in speech ("fifty thousand", "rendu lakshalu", "पचास हजार")
        ["AMOUNT"] =
        [
            "thousand", "lakh", "lakhs", "rupees", "money", "hazaar", "hazar", "vela", "velu", "lakshalu", "paise", "dabbulu",
            "వేలు", "వేల", "లక్ష", "లక్షలు", "రూపాయలు", "డబ్బులు", "हजार", "हज़ार", "लाख", "रुपये", "रुपए", "पैसे",
        ],

        // "Sent to you by mistake, please send it back"
        ["MISTAKE"] =
        [
            "by mistake", "wrongly sent", "sent wrongly", "galti se", "galati se", "porapatuna", "పొరపాటున", "गलती से", "ग़लती से",
        ],

        // Pay first to receive: bonus, refund or job "fees"
        ["FEE_FIRST"] =
        [
            "processing charge", "processing fee", "registration fee", "registration charge", "pay first", "first pay", "advance fee", "token amount", "release fee",
            "प्रोसेसिंग चार्ज", "प्रोसेसिंग फीस", "रजिस्ट्रेशन फीस", "रजिस्ट्रेशन चार्ज", "पहले भरना", "एडवांस",
            "ప్రాసెసింగ్ ఛార్జ్", "ప్రాసెసింగ్ ఫీజు", "రిజిస్ట్రేషన్ ఫీజు", "రిజిస్ట్రేషన్ ఛార్జ్", "ముందు కట్టాలి", "అడ్వాన్స్",
            "delivery charge", "डिलीवरी चार्ज", "డెలివరీ ఛార్జ్",
        ],

        ["LURE"] =
        [
            "bonus", "refund", "job", "naukri", "matured", "maturity", "policy", "subsidy", "loan", "cashback", "work from home", "selected",
            "బోనస్", "రీఫండ్", "ఉద్యోగం", "జాబ్", "పాలసీ", "సబ్సిడీ", "లోన్",
            "बोनस", "रिफंड", "नौकरी", "जॉब", "पॉलिसी", "सब्सिडी", "लोन",
            "gift", "iphone", "free", "गिफ्ट", "आईफोन", "ఐఫోన్", "గిఫ్ట్",
        ],

        // "Click the link and enter your details"
        ["DETAILS"] =
        [
            "enter your details", "enter details", "fill your details", "fill the details", "fill the form", "details bhariye", "details bharo",
            "వివరాలు ఎంటర్", "వివరాలు నింపండి", "డీటెయిల్స్ ఎంటర్", "विवरण भरें", "डिटेल्स भरिए", "डिटेल्स डालिए", "जानकारी भरें",
        ],

        // Police, CBI or customs named by the caller (narrower than POLICE, which also has "case" and "officer")
        ["COP"] =
        [
            "police", "cbi", "crime branch", "cyber crime", "cyber cell", "inspector", "narcotics", "customs officer", "enforcement directorate",
            "పోలీస్", "పోలీసు", "పోలీసులు", "సీబీఐ", "ఇన్స్పెక్టర్", "पुलिस", "सीबीआई", "इंस्पेक्टर", "थाने",
        ],

        // "I am transferring your call to the CBI officer"
        ["HANDOFF"] =
        [
            "transferring the call", "transfer the call", "transferring your call", "connecting you", "connect you to", "call transfer",
            "ट्रांसफर कर", "कनेक्ट कर", "ట్రాన్స్ఫర్ చేస్తున్నా", "కనెక్ట్ చేస్తున్నా",
        ],

        // Context that points to an ordinary, expected situation
        ["SAFE"] =
        [
            "my son", "my daughter", "my grandson", "my granddaughter", "my wife", "my husband", "doctor", "appointment",
            "delivered", "i called the bank", "i went to the bank", "branch", "pension office",
            "beta", "beti", "pota", "koduku", "kuthuru", "manavadu", "ammayi",
            "నా కొడుకు", "నా కూతురు", "మనవడు", "మనవరాలు", "డాక్టర్", "బ్రాంచ్", "అపాయింట్మెంట్", "డెలివరీ అయింది",
            "मेरा बेटा", "मेरी बेटी", "पोता", "पोती", "डॉक्टर", "ब्रांच", "अपॉइंटमेंट", "डिलीवर हो गया",
            "pharmacy", "tablets", "medicines", "clinic", "hostel", "reached", "cylinder", "temple", "neighbour",
            "pahunch gaya", "pahunch gayi", "mandir", "gudi", "క్లినిక్", "సిలిండర్", "గుడికి", "పక్కింటి", "కొడుకుని",
            "क्लिनिक", "सिलेंडर", "मंदिर", "पड़ोस", "पहुंच गया", "पहुंच गई", "पहुँच गया", "पहुँच गई",
        ],
    };
}
