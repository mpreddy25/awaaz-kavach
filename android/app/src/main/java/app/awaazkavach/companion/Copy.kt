package app.awaazkavach.companion

/** One line in Telugu, Hindi and English. The elder's chosen language picks one. */
class Tri(private val te: String, private val hi: String, private val en: String) {
    operator fun get(lang: String): String = when (lang) {
        "hi" -> hi
        "en" -> en
        else -> te
    }
}

/**
 * Every word the companion shows. The English is final; Telugu and Hindi are marked REVIEW
 * for a native speaker (same rule as the web app's copy).
 */
object Copy {
    // REVIEW (te, hi) for every line below.
    val tagline = Tri(
        "తెలియని నంబర్ నుండి కాల్ వస్తే వెంటనే హెచ్చరిస్తాను.",
        "अनजान नंबर से कॉल आए तो मैं तुरंत सावधान करूँगा।",
        "I warn you the moment a call comes from an unknown number.")

    val language = Tri("భాష", "भाषा", "Language")
    val selected = Tri("ఎంచుకున్నారు", "चुनी गई", "selected")

    // Text size control in Settings. REVIEW te/hi for naturalness.
    val textSize = Tri("అక్షర పరిమాణం", "अक्षर का आकार", "Text size")
    val textSmall = Tri("చిన్నది", "छोटा", "Small")
    val textNormal = Tri("మధ్యస్థం", "सामान्य", "Normal")
    val textLarge = Tri("పెద్దది", "बड़ा", "Large")

    val statusOn = Tri("✓ రక్షణ ఆన్‌లో ఉంది", "✓ सुरक्षा चालू है", "✓ Protection is on")
    val statusOff = Tri("రక్షణ ఆఫ్‌లో ఉంది", "सुरक्षा बंद है", "Protection is off")
    val turnOn = Tri("రక్షణ ఆన్ చేయండి", "सुरक्षा चालू करें", "Turn on protection")
    val whyRole = Tri(
        "Android, కవచ్‌ను మీ 'కాలర్ ID & స్పామ్' యాప్‌గా పెట్టాలా అని అడుగుతుంది. కవచ్ హెచ్చరిక మాత్రమే చూపిస్తుంది. కాల్‌ను ఆపదు, రికార్డ్ చేయదు, వినదు.",
        "Android पूछेगा कि क्या कवच को आपका 'कॉलर ID और स्पैम' ऐप बनाना है। कवच सिर्फ़ चेतावनी दिखाता है। यह कॉल रोकता, रिकॉर्ड करता या सुनता नहीं है।",
        "Android will ask to make Kavach your caller ID & spam app. Kavach only shows a warning. It never blocks, records or listens to your calls.")
    val noRole = Tri(
        "ఈ ఫోన్ కాల్ హెచ్చరిక యాప్‌లను అనుమతించదు. కాల్ అయిపోయాక 'ఏమి జరిగిందో చెప్పండి' నొక్కండి.",
        "यह फ़ोन कॉल चेतावनी वाले ऐप की अनुमति नहीं देता। कॉल के बाद 'क्या हुआ, बताइए' दबाइए।",
        "This phone does not let apps warn about calls. After a call, tap Check what happened.")

    val allow = Tri("అనుమతి ఇవ్వండి", "अनुमति दें", "Allow")
    val whyNotifications = Tri(
        "కాల్ సమయంలో హెచ్చరిక కనిపించాలంటే నోటిఫికేషన్ల అనుమతి ఇవ్వండి.",
        "कॉल के दौरान चेतावनी दिखे, इसके लिए सूचनाओं (नोटिफ़िकेशन) की अनुमति दीजिए।",
        "Allow notifications so the warning can appear during the call.")
    val whyContacts = Tri(
        "మీరు సేవ్ చేసిన వాళ్ల కాల్స్‌కి హెచ్చరిక రాకుండా ఉండాలంటే కాంటాక్ట్స్ అనుమతి ఇవ్వండి.",
        "जिनका नंबर सेव है, उनकी कॉल पर चेतावनी न आए, इसके लिए कॉन्टैक्ट्स की अनुमति दीजिए।",
        "Allow contacts so calls from people you saved get no warning.")
    val whyPhone = Tri(
        "తెలియని కాల్ అయిపోయాక 'అనుమానంగా ఉందా?' అని అడగడానికి ఫోన్ స్థితి అనుమతి ఇవ్వండి.",
        "अनजान कॉल खत्म होने पर 'क्या शक है?' पूछने के लिए फ़ोन की स्थिति की अनुमति दीजिए।",
        "Allow phone status so I can ask, after an unknown call ends, if it was suspicious.")

    val warningTitle = Tri("తెలియని నంబర్: జాగ్రత్త", "अनजान नंबर: सावधान", "Unknown caller: be careful")
    val warningBody = Tri(
        "OTP లేదా PIN ఎవరికీ చెప్పకండి. పోలీసులు వీడియో కాల్‌లో ఎవరినీ అరెస్ట్ చేయరు. డబ్బు లేదా కోడ్ అడిగితే కాల్ కట్ చేయండి.",
        "OTP या PIN कभी मत बताइए। पुलिस वीडियो कॉल पर किसी को गिरफ़्तार नहीं करती। पैसे या कोड माँगें तो फ़ोन काट दीजिए।",
        "Never share OTP or PIN. Police never arrest anyone on a video call. If they ask for money or a code, hang up.")
    val call1930 = Tri("1930కి కాల్ చేయండి", "1930 पर कॉल करें", "Call 1930")

    val afterTitle = Tri("ఆ కాల్ అనుమానంగా ఉందా?", "क्या उस कॉल पर शक है?", "Was that call suspicious?")
    val afterBody = Tri(
        "వాళ్లు ఏమన్నారో కవచ్‌కి చెప్పండి. మోసమో కాదో చెబుతాను.",
        "उन्होंने क्या कहा, कवच को बताइए। मैं बताऊँगा कि यह धोखा था या नहीं।",
        "Tell Kavach what they said. I will tell you if it was a scam.")
    val tellKavach = Tri("కవచ్‌కి చెప్పండి", "कवच को बताइए", "Tell Kavach")

    // Same words as the web app's Home tile, so the elder sees one name for one thing.
    val checkWhatHappened = Tri("ఏమి జరిగిందో చెప్పండి", "क्या हुआ, बताइए", "Check what happened")

    val tryWarning = Tri("హెచ్చరికను పరీక్షించండి", "चेतावनी आज़माइए", "Try the warning")
    val tryNote = Tri(
        "నిజమైన కాల్ లేకుండా: హెచ్చరిక ఇప్పుడే, కాల్ తర్వాతి ప్రశ్న 5 సెకన్ల తర్వాత.",
        "बिना असली कॉल के: चेतावनी अभी, और कॉल के बाद वाला सवाल 5 सेकंड बाद।",
        "No real call needed: the warning now, the after-call question 5 seconds later.")

    val channelWarning = Tri("కాల్ హెచ్చరికలు", "कॉल चेतावनी", "Call warnings")
    val channelAfter = Tri("కాల్ తర్వాత తనిఖీ", "कॉल के बाद जाँच", "After-call check")
    val channelCalls = Tri("కాల్స్", "कॉल", "Calls")

    // ---------- Phone app: tabs and dialer (REVIEW te, hi) ----------
    val tabKeypad = Tri("డయల్", "डायल", "Keypad")
    val tabRecent = Tri("ఇటీవలి", "हाल की", "Recent")
    val tabContacts = Tri("కాంటాక్ట్స్", "संपर्क", "Contacts")
    val tabKavach = Tri("కవచ్", "कवच", "Kavach")
    val settings = Tri("సెట్టింగ్స్", "सेटिंग्स", "Settings")
    val call = Tri("కాల్", "कॉल", "Call")
    val unknown = Tri("తెలియని నంబర్", "अनजान नंबर", "Unknown")
    val hidden = Tri("దాచిన నంబర్", "छिपा नंबर", "Hidden number")
    val search = Tri("పేరు లేదా నంబర్ వెతకండి", "नाम या नंबर खोजें", "Search name or number")
    val noRecent = Tri("ఇంకా కాల్స్ లేవు", "अभी कोई कॉल नहीं", "No calls yet")
    val noContacts = Tri("కాంటాక్ట్స్ కనిపించలేదు", "कोई संपर्क नहीं मिला", "No contacts found")
    val needContacts = Tri("కాంటాక్ట్స్ చూపించడానికి అనుమతి ఇవ్వండి", "संपर्क दिखाने के लिए अनुमति दें", "Allow contacts to see them here")
    val needCallLog = Tri("ఇటీవలి కాల్స్ చూపించడానికి కవచ్‌ను ఫోన్ యాప్‌గా పెట్టండి", "हाल की कॉल दिखाने के लिए कवच को फ़ोन ऐप बनाइए", "Make Kavach your phone app to see recent calls")
    val missed = Tri("మిస్డ్", "मिस्ड", "Missed")
    val missedCall = Tri("మిస్డ్ కాల్", "मिस्ड कॉल", "Missed call")
    val incomingType = Tri("వచ్చిన కాల్", "आई कॉल", "Incoming")
    val outgoingType = Tri("చేసిన కాల్", "की गई कॉल", "Outgoing")
    val chooseSim = Tri("ఏ SIM తో కాల్ చేయాలి?", "किस SIM से कॉल करें?", "Call with which SIM?")
    val emergencyNote = Tri("అత్యవసర నంబర్: మామూలుగా కాల్ చేస్తుంది", "आपातकालीन नंबर: सामान्य रूप से कॉल होगी", "Emergency number: placed as normal")

    // ---------- Call ear status (demo edition) ----------
    val earOn = Tri("● కాలర్ మాట వినగలదు: ఆన్", "● कॉलर की आवाज़ सुन सकता है: चालू", "● Hearing the caller: ON")
    val earOff = Tri("○ కాలర్ మాట వినడం: ఆఫ్", "○ कॉलर की आवाज़ सुनना: बंद", "○ Hearing the caller: OFF")
    val earChecking = Tri("కాలర్ మాట వినడం: చూస్తున్నాం…", "कॉलर की आवाज़: जाँच रहे हैं…", "Hearing the caller: checking…")
    val earOffHelp = Tri(
        "ఫోన్‌ను USB తో కంప్యూటర్‌కి కలిపి start-call-ear స్క్రిప్ట్ మళ్ళీ నడపండి. ఫోన్ రీస్టార్ట్ లేదా కవచ్ అప్‌డేట్ తర్వాత ఇది ఆగిపోతుంది.",
        "फ़ोन को USB से कंप्यूटर से जोड़कर start-call-ear स्क्रिप्ट फिर से चलाएँ। फ़ोन रीस्टार्ट या कवच अपडेट के बाद यह बंद हो जाता है।",
        "Connect the phone to the computer by USB and run start-call-ear again. It stops after a phone restart or a Kavach update.")
    val earOnHelp = Tri(
        "తెలియని నంబర్ నుండి కాల్ ఎత్తగానే, స్పీకర్ లేకుండానే కాలర్ మాటలను కవచ్ వింటుంది.",
        "अनजान नंबर की कॉल उठाते ही, स्पीकर के बिना भी कवच कॉलर की बात सुनता है।",
        "When you answer an unsaved number, Kavach hears the caller's words, even without the speaker.")

    // ---------- Default phone app ----------
    val phoneAppOn = Tri("✓ కవచ్ మీ ఫోన్ యాప్", "✓ कवच आपका फ़ोन ऐप है", "✓ Kavach is your phone app")
    val phoneAppOff = Tri("కవచ్ ఇంకా ఫోన్ యాప్ కాదు", "कवच अभी फ़ोन ऐप नहीं है", "Kavach is not your phone app yet")
    val makePhoneApp = Tri("కవచ్‌ను ఫోన్ యాప్‌గా పెట్టండి", "कवच को फ़ोन ऐप बनाएँ", "Make Kavach my phone app")
    val whyPhoneApp = Tri(
        "అప్పుడు ప్రతి కాల్ కవచ్ తెరపై వస్తుంది: తెలియని నంబర్ అయితే అక్కడే పెద్ద హెచ్చరిక. అత్యవసర కాల్స్ మామూలుగానే పనిచేస్తాయి. ఎప్పుడైనా పాత ఫోన్ యాప్‌కి మారవచ్చు.",
        "तब हर कॉल कवच की स्क्रीन पर आएगी: अनजान नंबर हो तो वहीं बड़ी चेतावनी। आपातकालीन कॉल सामान्य रूप से चलेंगी। कभी भी पुराने फ़ोन ऐप पर लौट सकते हैं।",
        "Then every call comes to Kavach's screen, with a big warning right there for unknown numbers. Emergency calls work as normal. You can switch back to your old phone app any time.")
    val useOriginalDialer = Tri("నా ఫోన్ పాత డయలర్ వాడండి", "मेरे फ़ोन का पुराना डायलर इस्तेमाल करें", "Use my phone's original dialer")
    val useOriginalNote = Tri(
        "తెరిచే సెట్టింగ్స్‌లో 'ఫోన్ యాప్' నొక్కి మీ పాత యాప్ ఎంచుకోండి.",
        "खुलने वाली सेटिंग्स में 'फ़ोन ऐप' दबाकर अपना पुराना ऐप चुनिए।",
        "In the settings that open, tap Phone app and choose your old one.")
    val screeningTitle = Tri("తెలియని కాల్ హెచ్చరిక", "अनजान कॉल चेतावनी", "Unknown-call warning")

    // ---------- Incoming and in-call ----------
    val incomingCall = Tri("కాల్ వస్తోంది", "कॉल आ रही है", "Incoming call")
    val answer = Tri("ఎత్తండి", "उठाएँ", "Answer")
    val decline = Tri("వద్దు", "काटें", "Decline")
    val end = Tri("ముగించండి", "काटें", "End")
    val calling = Tri("కాల్ చేస్తోంది…", "कॉल लग रही है…", "Calling…")
    val onHold = Tri("హోల్డ్‌లో ఉంది", "होल्ड पर है", "On hold")
    val ended = Tri("కాల్ ముగిసింది", "कॉल खत्म", "Call ended")
    val mute = Tri("మ్యూట్", "म्यूट", "Mute")
    val speaker = Tri("స్పీకర్", "स्पीकर", "Speaker")
    val keypad = Tri("కీప్యాడ్", "कीपैड", "Keypad")
    val hold = Tri("హోల్డ్", "होल्ड", "Hold")
    val swap = Tri("మార్చండి", "बदलें", "Swap")
    val audioRoute = Tri("ఆడియో", "ऑडियो", "Audio")
    val routeEarpiece = Tri("ఫోన్", "फ़ोन", "Phone")
    val routeBluetooth = Tri("బ్లూటూత్", "ब्लूटूथ", "Bluetooth")
    val routeWired = Tri("హెడ్‌సెట్", "हेडसेट", "Headset")
    val secondCall = Tri("ఇంకో కాల్ వస్తోంది", "दूसरी कॉल आ रही है", "Another call is coming in")
    val answerHold = Tri("ఎత్తండి (ఇది హోల్డ్)", "उठाएँ (यह होल्ड)", "Answer (hold this one)")
    val unknownBannerTitle = Tri("తెలియని నంబర్: జాగ్రత్త", "अनजान नंबर: सावधान", "Unknown number: be careful")
    val unknownBannerBody = Tri(
        "OTP, PIN ఎవరికీ చెప్పకండి. స్పీకర్ ఆన్ చేయండి: కవచ్ వెంటనే వినడం మొదలుపెడుతుంది.",
        "OTP, PIN किसी को मत बताइए। स्पीकर ऑन कीजिए: कवच अपने आप सुनना शुरू कर देगा।",
        "Never share OTP or PIN. Turn on the speaker: Kavach starts listening by itself.")

    // ---------- Listen ----------
    val listen = Tri("వినండి", "सुनिए", "Listen")
    val listenStop = Tri("వినడం ఆపండి", "सुनना बंद", "Stop listening")
    val listenHint = Tri("స్పీకర్ ఆన్ చేయండి. కవచ్ అవతలి వ్యక్తి మాటలు విని మోసమా అని చూస్తుంది.", "स्पीकर ऑन कीजिए। कवच सामने वाले की बात सुनकर धोखा पहचानेगा।", "Turn on the speaker. Kavach listens to the caller and checks for a scam.")
    val listening = Tri("వింటోంది…", "सुन रहा है…", "Listening…")
    val listenSafeSoFar = Tri("ఇప్పటివరకు మోసపు మాటలు వినలేదు", "अब तक धोखे वाली बात नहीं सुनी", "No scam words heard so far")
    val listenCareful = Tri("జాగ్రత్త: అనుమానపు మాటలు", "सावधान: शक वाली बात", "Careful: suspicious words")
    val listenBlocked = Tri(
        "ఈ ఫోన్ కాల్ సమయంలో వినడానికి అనుమతించట్లేదు. కాల్ అయిపోయాక ఏమి జరిగిందో కవచ్‌కి చెప్పండి.",
        "यह फ़ोन कॉल के दौरान सुनने नहीं देता। कॉल के बाद कवच को बताइए क्या हुआ।",
        "This phone does not let apps listen during a call. After the call, tell Kavach what happened.")
    val listenNoRecognizer = Tri("ఈ ఫోన్‌లో మాట గుర్తింపు లేదు", "इस फ़ोन में बोली पहचानने की सुविधा नहीं है", "No speech recognition on this phone")
    val hangUpNow = Tri("ఫోన్ పెట్టేయండి!", "फ़ोन काट दीजिए!", "Hang up now!")
    val scamHeard = Tri("మోసపు మాటలు విన్నాను", "धोखे वाली बात सुनी", "Scam words heard")
    // Bank-app alarm (REVIEW te, hi). %s is the app's name.
    val moneyTitle = Tri("బ్యాంక్ యాప్ హెచ్చరిక", "बैंक ऐप चेतावनी", "Bank app alarm")
    val moneyAlarm = Tri("తెలియని వ్యక్తి కాల్‌లో ఉండగా %s తెరిచారు. డబ్బు పంపకండి.", "अनजान कॉल के दौरान %s खोला गया है। पैसे मत भेजिए।", "%s was opened while a stranger is on the call. Do not send money.")
    val moneyAction = Tri("PIN, OTP ఎవరికీ చెప్పకండి. ముందు ఫోన్ పెట్టేయండి.", "PIN या OTP किसी को मत बताइए। पहले फ़ोन काटिए।", "Never tell anyone your PIN or OTP. End the call first.")
    val moneyWhy = Tri("తెలియని నంబర్‌తో మాట్లాడుతుండగా బ్యాంక్, UPI లేదా స్క్రీన్ షేరింగ్ యాప్ తెరిస్తే కవచ్ హెచ్చరిస్తుంది. ఇంటర్నెట్ అవసరం లేదు. కవచ్ ఏదీ దాచుకోదు, ఎక్కడికీ పంపదు.",
        "अनजान नंबर से बात करते समय बैंक, UPI या स्क्रीन शेयरिंग ऐप खुले तो कवच चेतावनी देगा। इंटरनेट नहीं चाहिए। कवच कुछ भी सेव या भेजता नहीं है।",
        "Kavach warns you if a bank, UPI or screen-sharing app opens while you talk to an unsaved number. No internet needed. Kavach keeps and sends nothing.")
    val endCallNow = Tri("కాల్ ముగించండి", "कॉल काटें", "End the call")
    val keepTalking = Tri("కొనసాగించండి", "जारी रखें", "Continue")

    // ---------- After the call: report ----------
    val wasSuspicious = Tri("ఈ కాల్ అనుమానంగా ఉందా?", "क्या इस कॉल पर शक है?", "Was this call suspicious?")
    val reportTitle = Tri("ఒక్క నొక్కుతో రిపోర్ట్", "एक टैप में रिपोर्ट", "Report in one tap")
    val reportKavach = Tri("కవచ్‌లో రిపోర్ట్ దాచండి (ఈ ఫోన్‌లోనే)", "कवच में रिपोर्ट सेव करें (इसी फ़ोन पर)", "Save a report in Awaaz Kavach (on this phone)")
    val report1930 = Tri("1930 సైబర్ హెల్ప్‌లైన్‌కి చెప్పండి", "1930 साइबर हेल्पलाइन को बताएँ", "Tell the 1930 cyber helpline")
    val reportButton = Tri("రిపోర్ట్ చేయండి", "रिपोर्ट करें", "Report")
    val notSuspicious = Tri("అనుమానం లేదు", "शक नहीं है", "Not suspicious")
    val reportSaved = Tri("✓ రిపోర్ట్ ఈ ఫోన్‌లో దాచాం", "✓ रिपोर्ट इस फ़ोन पर सेव हुई", "✓ Report saved on this phone")
    val call1930Now = Tri("1930కి కాల్ చేయండి", "1930 पर कॉल करें", "Call 1930 now")
    val fileOnline = Tri("cybercrime.gov.in లో ఫిర్యాదు", "cybercrime.gov.in पर शिकायत", "File at cybercrime.gov.in")
    val draftCopied = Tri("ఫిర్యాదు వివరాలు కాపీ అయ్యాయి: సైట్‌లో పేస్ట్ చేయండి", "शिकायत का ब्योरा कॉपी हुआ: साइट पर पेस्ट करें", "Complaint details copied: paste them on the site")
    val tellWhatHappened = Tri("ఏమి జరిగిందో చెప్పండి", "क्या हुआ, बताइए", "Tell Kavach what happened")
    val reports = Tri("నా రిపోర్టులు", "मेरी रिपोर्ट", "My reports")
    val noReports = Tri("ఇంకా రిపోర్టులు లేవు", "अभी कोई रिपोर्ट नहीं", "No reports yet")
    val delete = Tri("తొలగించండి", "हटाएँ", "Delete")
    val share = Tri("పంపండి", "भेजें", "Share")
    val heard = Tri("విన్నది", "सुना गया", "Heard")
    val duration = Tri("సమయం", "अवधि", "Duration")
    val done = Tri("సరే", "ठीक है", "Done")

    // ---------- Settings, privacy ----------
    val transcriptsTitle = Tri("విన్న మాటలు", "सुनी गई बातें", "What Kavach heard")
    val transcriptsNote = Tri(
        "'వినండి' నొక్కినప్పుడు మాత్రమే వింటుంది. రాత ఈ ఫోన్‌లోనే, 24 గంటల్లో తొలగిపోతుంది (రిపోర్ట్‌లో దాచినవి తప్ప).",
        "सिर्फ़ 'सुनिए' दबाने पर सुनता है। लिखा हुआ इसी फ़ोन पर रहता है और 24 घंटे में हट जाता है (रिपोर्ट में सेव को छोड़कर)।",
        "Kavach listens only when you tap Listen. The text stays on this phone and is deleted after 24 hours, unless kept in a report.")
    val deleteAll = Tri("అన్నీ తొలగించండి", "सब हटाएँ", "Delete all")
    val deleted = Tri("✓ తొలగించాం", "✓ हटा दिया", "✓ Deleted")
    val tryIncoming = Tri("తెలియని కాల్ డెమో", "अनजान कॉल डेमो", "Demo: unknown call")
    val tryIncomingNote = Tri("నిజమైన కాల్ లేకుండా హెచ్చరిక తెర చూపిస్తుంది.", "बिना असली कॉल के चेतावनी वाली स्क्रीन दिखाता है।", "Shows the warning screen without a real call.")
    val demoCaller = Tri("డెమో: తెలియని కాలర్", "डेमो: अनजान कॉलर", "Demo: unknown caller")
    val micForKavach = Tri("కవచ్ మీ మాట వినడానికి మైక్ అనుమతి ఇవ్వండి", "कवच आपकी बात सुन सके, इसके लिए माइक की अनुमति दें", "Allow the microphone so Kavach can hear you")
    val offline = Tri("ఇంటర్నెట్ లేదు. ఒకసారి ఇంటర్నెట్‌తో తెరిస్తే, తర్వాత ఆఫ్‌లైన్‌లోనూ పనిచేస్తుంది.", "इंटरनेट नहीं है। एक बार इंटरनेट से खोलने पर बाद में ऑफ़लाइन भी चलेगा।", "No internet. Open this once online; after that it also works offline.")
    val retry = Tri("మళ్ళీ ప్రయత్నించండి", "फिर से कोशिश करें", "Try again")
    // ---------- 0.3: phone-app fix on Xiaomi/HyperOS and other phones (REVIEW te, hi) ----------
    val back = Tri("వెనక్కి", "वापस", "Back")
    val roleDeniedTitle = Tri("ఫోన్ ఒక అనుమతి ఆపింది", "फ़ोन ने एक अनुमति रोकी है", "Your phone blocked one setting")
    val roleDeniedBody = Tri(
        "ప్లే స్టోర్ బయటి నుండి వచ్చిన యాప్‌లకు ఆండ్రాయిడ్ కొన్ని సెట్టింగ్స్ మొదట ఆపుతుంది. ఒక్కసారి ఇలా అనుమతించండి:",
        "Play Store के बाहर से आए ऐप के लिए Android कुछ सेटिंग पहले रोकता है। एक बार ऐसे अनुमति दीजिए:",
        "Android holds back some settings for apps that did not come from the Play Store. Allow it once like this:")
    val roleStep1 = Tri("1. కింద \"యాప్ వివరాలు తెరవండి\" నొక్కండి.", "1. नीचे \"ऐप जानकारी खोलें\" दबाइए।", "1. Tap \"Open app info\" below.")
    val roleStep2 = Tri(
        "2. పైన కుడివైపు ⋮ (మూడు చుక్కలు) నొక్కి \"Allow restricted settings\" ఎంచుకోండి. స్క్రీన్ లాక్‌తో నిర్ధారించండి.",
        "2. ऊपर दाईं ओर ⋮ (तीन बिंदु) दबाकर \"Allow restricted settings\" चुनिए। स्क्रीन लॉक से पुष्टि कीजिए।",
        "2. Tap ⋮ (three dots, top right) and choose \"Allow restricted settings\". Confirm with your screen lock.")
    val roleStep3 = Tri("3. ఇక్కడికి తిరిగి వచ్చి \"మళ్ళీ ప్రయత్నించండి\" నొక్కండి.", "3. यहाँ लौटकर \"फिर से कोशिश करें\" दबाइए।", "3. Come back here and tap \"Try again\".")
    val roleNoDots = Tri(
        "⋮ కనిపించకపోతే: సెట్టింగ్స్ › యాప్స్ › డిఫాల్ట్ యాప్స్ › ఫోన్ యాప్ › అవాజ్ కవచ్.",
        "⋮ न दिखे तो: सेटिंग्स › ऐप्स › डिफ़ॉल्ट ऐप्स › फ़ोन ऐप › आवाज़ कवच।",
        "No ⋮ there? Settings › Apps › Default apps › Phone app › Awaaz Kavach.")
    val openAppInfo = Tri("యాప్ వివరాలు తెరవండి", "ऐप जानकारी खोलें", "Open app info")
    val openDefaultApps = Tri("డిఫాల్ట్ యాప్స్ తెరవండి", "डिफ़ॉल्ट ऐप्स खोलें", "Open default apps")

    // ---------- 0.3: a person's card, blocking, spam signs (REVIEW te, hi) ----------
    val message = Tri("మెసేజ్", "मैसेज", "Message")
    val addContact = Tri("కాంటాక్ట్‌లో చేర్చండి", "संपर्क में जोड़ें", "Add contact")
    val editContact = Tri("మార్చండి", "बदलें", "Edit")
    val newContact = Tri("కొత్త కాంటాక్ట్", "नया संपर्क", "New contact")
    val block = Tri("బ్లాక్", "ब्लॉक", "Block")
    val unblock = Tri("అన్‌బ్లాక్", "अनब्लॉक", "Unblock")
    val copyNumber = Tri("కాపీ", "कॉपी", "Copy")
    val copied = Tri("✓ నంబర్ కాపీ అయింది", "✓ नंबर कॉपी हुआ", "✓ Number copied")
    val reportNumber = Tri("రిపోర్ట్", "रिपोर्ट", "Report")
    val callHistory = Tri("ఈ నంబర్‌తో కాల్స్", "इस नंबर से कॉल", "Calls with this number")
    val noHistory = Tri("ఈ నంబర్‌తో కాల్స్ లేవు", "इस नंबर से कोई कॉल नहीं", "No calls with this number")
    val blockedNumbers = Tri("బ్లాక్ చేసిన నంబర్లు", "ब्लॉक किए नंबर", "Blocked numbers")
    val noBlocked = Tri("ఏ నంబర్ బ్లాక్ చేయలేదు", "कोई नंबर ब्लॉक नहीं", "No blocked numbers")
    val blockedCalls = Tri("ఆపిన కాల్స్", "रोकी गई कॉल", "Calls stopped")
    val blockDone = Tri("✓ బ్లాక్ చేశాం. ఈ నంబర్ నుండి కాల్స్ మోగవు.", "✓ ब्लॉक किया। इस नंबर की कॉल नहीं बजेंगी।", "✓ Blocked. Calls from this number will not ring.")
    val unblockDone = Tri("✓ అన్‌బ్లాక్ చేశాం", "✓ अनब्लॉक किया", "✓ Unblocked")
    val blockConfirm = Tri("ఈ నంబర్‌ను బ్లాక్ చేయాలా? దీని నుండి కాల్స్ మోగవు; మీరు ఎప్పుడైనా అన్‌బ్లాక్ చేయవచ్చు.",
        "इस नंबर को ब्लॉक करें? इसकी कॉल नहीं बजेंगी; आप कभी भी अनब्लॉक कर सकते हैं।",
        "Block this number? Its calls will not ring; you can unblock it any time.")
    val cannotBlock1600 = Tri("1600 నంబర్లు బ్యాంకులు, ప్రభుత్వం సేవా కాల్స్ కోసం. TRAI నియమం ప్రకారం యాప్‌లు వీటిని బ్లాక్ చేయకూడదు.",
        "1600 नंबर बैंकों और सरकार की सेवा कॉल के लिए हैं। TRAI के नियम से ऐप इन्हें ब्लॉक नहीं कर सकते।",
        "1600 numbers are for bank and government service calls. TRAI rules do not let apps block them.")
    val cannotBlock140 = Tri("140 నంబర్లు ప్రచార కాల్స్. వీటిని ఆపడానికి TRAI DND యాప్‌లో లేదా 1909కి SMS చేయండి.",
        "140 नंबर प्रचार कॉल हैं। इन्हें रोकने के लिए TRAI DND ऐप या 1909 पर SMS करें।",
        "140 numbers are promotional calls. To stop them, use TRAI's DND app or SMS 1909.")
    val sig1600 = Tri("1600 నంబర్: బ్యాంక్ లేదా ప్రభుత్వ సేవా కాల్ (TRAI). అయినా OTP, PIN ఎప్పుడూ చెప్పకండి.",
        "1600 नंबर: बैंक या सरकारी सेवा कॉल (TRAI)। फिर भी OTP, PIN कभी न बताइए।",
        "1600 number: a bank or government service line (TRAI). Still, never share an OTP or PIN.")
    val sig140 = Tri("140 నంబర్: ప్రచార (అమ్మకాల) కాల్", "140 नंबर: प्रचार (बिक्री) कॉल", "140 number: a promotional (sales) call")
    val sigBlocked = Tri("మీరు ఈ నంబర్‌ను బ్లాక్ చేశారు", "आपने यह नंबर ब्लॉक किया है", "You blocked this number")
    val sigReported = Tri("మీరు ఈ నంబర్‌ను %s న రిపోర్ట్ చేశారు", "आपने यह नंबर %s को रिपोर्ट किया", "You reported this number on %s")
    val sigInternational = Tri("విదేశీ నంబర్: మోసగాళ్ళు ఇలాంటివి ఎక్కువగా వాడతారు", "विदेशी नंबर: ठग अक्सर ऐसे नंबर इस्तेमाल करते हैं", "International number: scammers often use these")
    val sigCommunity = Tri("%d మంది రిపోర్ట్ చేశారు: %s. చివరి రిపోర్ట్ %s.", "%d लोगों ने रिपोर्ट किया: %s। आख़िरी रिपोर्ट %s।", "Reported by %d people: %s. Last report %s.")
    val sigRepeat = Tri("ఈ వారం %d సార్లు కాల్ చేశారు", "इस हफ़्ते %d बार कॉल किया", "Called you %d times this week")   // REVIEW te, hi
    val sigCommunityOffline = Tri("%d మంది రిపోర్ట్ చేశారు: %s.", "%d लोगों ने रिपोर्ट किया: %s।", "Reported by %d people: %s.")
    val likelySpam = Tri("మోసం అయ్యే అవకాశం ఎక్కువ", "धोखा होने की संभावना ज़्यादा", "Likely spam")
    val catOtp = Tri("OTP/బ్యాంక్", "OTP/बैंक", "OTP/bank")
    val catArrest = Tri("డిజిటల్ అరెస్ట్/పోలీస్", "डिजिटल अरेस्ट/पुलिस", "digital arrest/police")
    val catParcel = Tri("పార్సెల్/కొరియర్", "पार्सल/कूरियर", "parcel/courier")
    val catPrize = Tri("బహుమతి/లాటరీ", "इनाम/लॉटरी", "prize/lottery")
    val catLoan = Tri("లోన్/పెట్టుబడి", "लोन/निवेश", "loan/investment")
    val catOther = Tri("ఇతర", "अन्य", "other")
    val shareConsent = Tri("ఇతర అవాజ్ కవచ్ వాడుకరులను హెచ్చరించండి: నంబర్, కారణం మాత్రమే పంపుతాం; మీ పేరు, మీ నంబర్ ఎప్పుడూ కాదు.",
        "दूसरे आवाज़ कवच उपयोगकर्ताओं को चेताएँ: सिर्फ़ नंबर और कारण जाता है; आपका नाम या नंबर कभी नहीं।",
        "Warn other Awaaz Kavach users: shares the number and the reason, never your name or number.")
    val whatKind = Tri("ఏ రకం మోసం?", "किस तरह का धोखा?", "What kind of scam?")
    val sentToCommunity = Tri("✓ ఇతరులను హెచ్చరించడానికి పంపాం", "✓ दूसरों को चेताने के लिए भेजा", "✓ Sent to warn others")
    val queuedForCommunity = Tri("ఇంటర్నెట్ వచ్చాక ఇతరులకు పంపుతాం", "इंटरनेट आने पर दूसरों को भेजेंगे", "Will be shared when you are online")

    // ---------- 0.4: spam types (fraud or advert), the call helper, WhatsApp calls ----------
    val catInvestment = Tri("పెట్టుబడి/ట్రేడింగ్/టాస్క్ మోసం", "निवेश/ट्रेडिंग/टास्क धोखा", "investment/trading/task scam")
    val catLoanOffer = Tri("లోన్ లేదా క్రెడిట్ కార్డ్ ఆఫర్", "लोन या क्रेडिट कार्ड ऑफ़र", "loan or credit card offer")
    val catRealEstate = Tri("ఫ్లాట్/ప్లాట్ అమ్మకం", "फ़्लैट/प्लॉट बिक्री", "flat or plot sale")
    val catShopping = Tri("షాపింగ్ మాల్/స్టోర్ ఆఫర్", "शॉपिंग मॉल/स्टोर ऑफ़र", "shopping mall or store offer")
    val catTelemarketing = Tri("ఇతర అమ్మకాల కాల్", "दूसरी बिक्री कॉल", "other sales call")
    val catAiVoice = Tri("AI లేదా రికార్డ్ చేసిన గొంతు", "AI या रिकॉर्ड की हुई आवाज़", "AI or recorded voice")
    val kindFraud = Tri("మోసం", "धोखा", "Fraud")
    val kindAd = Tri("ప్రకటన కాల్", "विज्ञापन कॉल", "Ad call")
    val kindRobot = Tri("యంత్రం/AI కాల్", "मशीन/AI कॉल", "Robot/AI call")
    val whatKindCall = Tri("ఏ రకం కాల్?", "किस तरह की कॉल?", "What kind of call?")
    val offlineList = Tri("ఆఫ్‌లైన్ స్పామ్ జాబితా", "ऑफ़लाइन स्पैम सूची", "Offline spam list")
    val offlineListNote = Tri("ఇంటర్నెట్ లేకపోయినా గుర్తించడానికి %d నంబర్లు ఈ ఫోన్‌లో ఉన్నాయి. చివరి అప్‌డేట్ %s.",
        "इंटरनेट न होने पर भी पहचान के लिए %d नंबर इस फ़ोन में हैं। आख़िरी अपडेट %s।",
        "%d numbers kept on this phone, so spam is spotted even offline. Last updated %s.")

    val helperTitle = Tri("కవచ్ కాల్ సహాయకుడు", "कवच कॉल सहायक", "Kavach call helper")
    val helperWhy = Tri(
        "కాల్ మధ్యలో వినడానికి, WhatsApp కాల్స్‌పై హెచ్చరిక చూపడానికి ఇది కావాలి. కవచ్ WhatsApp కాల్ నోటిఫికేషన్ మాత్రమే చదువుతుంది; మెసేజ్‌లు చదవదు, ఏమీ రికార్డ్ చేయదు.",
        "कॉल के बीच सुनने और WhatsApp कॉल पर चेतावनी दिखाने के लिए यह चाहिए। कवच सिर्फ़ WhatsApp की कॉल सूचना पढ़ता है; संदेश नहीं पढ़ता, कुछ रिकॉर्ड नहीं करता।",
        "Needed to listen during a call and to warn on WhatsApp calls. Kavach reads only WhatsApp's call notification; it never reads messages and never records.")
    val helperSteps = Tri(
        "1. 'తెరవండి' నొక్కండి  2. 'డౌన్‌లోడ్ చేసిన యాప్‌లు' › అవాజ్ కవచ్  3. ఆన్ చేయండి. బూడిద రంగులో ఉంటే: యాప్ సమాచారం › ⋮ › 'పరిమిత సెట్టింగ్‌లను అనుమతించండి', తర్వాత మళ్లీ.",
        "1. 'खोलें' दबाइए  2. 'डाउनलोड किए गए ऐप' › आवाज़ कवच  3. चालू कीजिए। अगर धूसर हो: ऐप जानकारी › ⋮ › 'प्रतिबंधित सेटिंग की अनुमति दें', फिर दोबारा।",
        "1. Tap Open  2. Downloaded apps › Awaaz Kavach  3. Turn it on. If it is greyed out: App info › ⋮ › Allow restricted settings, then try again.")
    val helperOpen = Tri("సెట్టింగ్‌లు తెరవండి", "सेटिंग खोलें", "Open settings")

    // ---- in-app wireless-debugging setup (0.8, new). REVIEW (te, hi): the owner checks these. ----
    val setupTitle = Tri("కాల్ వినడం అమర్చు", "कॉल सुनना सेट करें", "Set up call hearing")
    val setupIntro = Tri(
        "సాధారణ ఫోన్ కాల్‌లో అవతలి వ్యక్తి మాటను కవచ్ వినగలిగేలా ఇది చేస్తుంది \u2014 కంప్యూటర్ అవసరం లేదు. మీరు ఒకసారి 'వైర్‌లెస్ డీబగ్గింగ్' ఆన్ చేస్తే, కవచ్ తనంతట తానే మీ ఫోన్‌తో జత అవుతుంది.",
        "सामान्य फ़ोन कॉल में सामने वाले की बात कवच सुन सके, इसके लिए यह है \u2014 कंप्यूटर की ज़रूरत नहीं। आप एक बार 'वायरलेस डीबगिंग' चालू करते हैं, फिर कवच खुद आपके फ़ोन से जुड़ जाता है।",
        "This lets Kavach hear the caller during a normal phone call, with no computer. You turn on Wireless debugging once, then Kavach pairs with your phone by itself.")
    val setupReboot = Tri(
        "ఫోన్ రీస్టార్ట్ అయిన ప్రతిసారీ Android 'వైర్‌లెస్ డీబగ్గింగ్'ను ఆఫ్ చేస్తుంది. అందుకే రీస్టార్ట్ తర్వాత ఈ ఒక్క స్విచ్‌ను మళ్లీ ఆన్ చేయాలి. దీన్ని ఏ యాప్ కూడా తప్పించలేదు.",
        "फ़ोन हर बार रीस्टार्ट होने पर Android 'वायरलेस डीबगिंग' बंद कर देता है। इसलिए रीस्टार्ट के बाद यह एक स्विच फिर चालू करना होता है। कोई भी ऐप इसे टाल नहीं सकता।",
        "Android turns Wireless debugging off each time the phone restarts, so you turn this one switch on again after a restart. No app can avoid this.")
    val setupEnable = Tri(
        "1. సెట్టింగ్‌లు › డెవలపర్ ఆప్షన్లు › వైర్‌లెస్ డీబగ్గింగ్ ఆన్ చేయండి.  2. 'పెయిరింగ్ కోడ్‌తో పరికరాన్ని జత చేయి' నొక్కండి. అది 6 అంకెల కోడ్ మరియు 37xxx లాంటి నంబర్ చూపుతుంది.",
        "1. सेटिंग › डेवलपर विकल्प › वायरलेस डीबगिंग चालू करें।  2. 'पेयरिंग कोड से डिवाइस जोड़ें' दबाएँ। यह 6 अंकों का कोड और 37xxx जैसा नंबर दिखाता है।",
        "1. Open Settings › Developer options › Wireless debugging and turn it on.  2. Tap 'Pair device with pairing code'. It shows a 6-digit code and a number like 37123.")
    val setupCodeHint = Tri("6 అంకెల కోడ్", "6 अंकों का कोड", "6-digit code")
    val setupPortHint = Tri("కోలన్ (:) తర్వాతి నంబర్", "कोलन (:) के बाद का नंबर", "Number after the colon")
    val setupPair = Tri("జత చేయి", "जोड़ें", "Pair")
    val setupPairing = Tri("జత చేస్తోంది\u2026", "जोड़ा जा रहा है\u2026", "Pairing\u2026")
    val setupPaired = Tri("\u2713 జత అయింది. ఇప్పుడు కవచ్ మీ కాల్‌లను వినగలదు.", "\u2713 जुड़ गया। अब कवच आपकी कॉल सुन सकता है।", "\u2713 Paired. Kavach can now hear your calls.")
    val setupFail = Tri("జత కాలేదు: %s", "नहीं जुड़ा: %s", "Could not pair: %s")
    val setupOpenDev = Tri("డెవలపర్ ఆప్షన్లు తెరవండి", "डेवलपर विकल्प खोलें", "Open developer options")
    val helperOn = Tri("✓ కాల్ సహాయకుడు ఆన్‌లో ఉంది", "✓ कॉल सहायक चालू है", "✓ Call helper is on")
    val helperNeeded = Tri(
        "ఈ ఫోన్ కాల్ సమయంలో మైక్‌ను యాప్‌లకు ఇవ్వదు. 'కవచ్ కాల్ సహాయకుడు' ఆన్ చేస్తే కవచ్ వినగలదు.",
        "यह फ़ोन कॉल के समय ऐप को माइक नहीं देता। 'कवच कॉल सहायक' चालू करने पर कवच सुन सकेगा।",
        "This phone keeps the microphone from apps during a call. Turn on the Kavach call helper so Kavach can listen.")
    // REVIEW (te, hi): the helper-stopped and keep-running lines below are new in 0.4.2.
    val helperStopped = Tri(
        "కవచ్ కాల్ సహాయకుడు ఆగిపోయింది (యాప్‌ను ఇటీవలి వాటి నుండి తీసేశారు). సెట్టింగ్‌లలో దాన్ని ఆఫ్ చేసి మళ్లీ ఆన్ చేయండి.",
        "कवच कॉल सहायक रुक गया है (ऐप को हाल के ऐप से हटाया गया)। सेटिंग में इसे बंद करके फिर चालू कीजिए।",
        "The Kavach call helper has stopped (the app was closed from Recent apps). In settings, turn it off and on again.")
    val helperStoppedShort = Tri("⚠ ఆగిపోయింది: ఆఫ్ చేసి మళ్లీ ఆన్ చేయండి", "⚠ रुका हुआ: बंद करके फिर चालू करें", "⚠ Stopped: turn it off and on again")
    val helperKeep = Tri(
        "ఆగిపోకుండా: ఇటీవలి యాప్‌లలో కవచ్ కార్డ్‌ను నొక్కి పట్టి 🔒 లాక్ చేయండి, బ్యాటరీ సేవర్‌ను 'పరిమితులు లేవు'కి మార్చండి.",
        "रुकने से बचाने के लिए: हाल के ऐप में कवच के कार्ड को दबाकर 🔒 लॉक करें, और बैटरी सेवर को 'कोई प्रतिबंध नहीं' पर रखें।",
        "To keep it running: in Recent apps, press and hold Kavach's card and tap 🔒 Lock, and set Battery saver to No restrictions.")
    val matches = Tri("%d పరిచయాలు సరిపోలాయి · పైకి జరపండి", "%d संपर्क मिले · ऊपर-नीचे सरकाएँ", "%d matching contacts · scroll to see all")
    val updateNow = Tri("ఇప్పుడే అప్‌డేట్ చేయండి", "अभी अपडेट करें", "Update now")
    val updating = Tri("అప్‌డేట్ అవుతోంది…", "अपडेट हो रहा है…", "Updating…")
    val dockTitle = Tri("హోమ్ స్క్రీన్‌పై కవచ్ ఫోన్", "होम स्क्रीन पर कवच फ़ोन", "Kavach as the phone on your home screen")
    val dockSteps = Tri(
        "కింద ఉన్న పాత ఫోన్ ఐకాన్‌ను నొక్కి పట్టి 'తీసివేయండి' నొక్కండి. తర్వాత అవాజ్ కవచ్ ఐకాన్‌ను నొక్కి పట్టి ఆ ఖాళీ స్థలంలోకి లాగండి. కవచ్ ఇటీవలి కాల్స్‌తో తెరుచుకుంటుంది; అక్కడి నుండే ఏ కాల్‌నైనా రిపోర్ట్ చేయవచ్చు.",
        "नीचे के पुराने फ़ोन आइकन को दबाकर रखें और 'हटाएँ' दबाएँ। फिर आवाज़ कवच के आइकन को दबाकर उस ख़ाली जगह में खींचें। कवच हाल की कॉल के साथ खुलता है; वहीं से किसी भी कॉल की रिपोर्ट कर सकते हैं।",
        "Press and hold the old Phone icon in the bottom row and tap Remove. Then press and hold the Awaaz Kavach icon and drag it into that space. Kavach opens on Recent calls, so any call can be reported from there.")
    val helperOnButBlocked = Tri(
        "సహాయకుడు ఆన్‌లో ఉన్నా ఈ ఫోన్ కాల్ సమయంలో వినడానికి అనుమతించలేదు. కాల్ తర్వాత ఏం జరిగిందో కవచ్‌కు చెప్పండి.",
        "सहायक चालू होने पर भी यह फ़ोन कॉल के समय सुनने नहीं देता। कॉल के बाद कवच को बताइए क्या हुआ।",
        "Even with the helper on, this phone does not let Kavach listen during the call. After the call, tell Kavach what happened.")

    val waTitle = Tri("WhatsApp కాల్", "WhatsApp कॉल", "WhatsApp call")
    val waUnknown = Tri("మీ కాంటాక్ట్స్‌లో లేని నంబర్. జాగ్రత్త: OTP, PIN చెప్పకండి, డబ్బు పంపకండి.",
        "आपके संपर्कों में नहीं है। सावधान: OTP, PIN मत बताइए, पैसे मत भेजिए।",
        "Not in your contacts. Be careful: never share an OTP or PIN, never send money.")
    val waKnown = Tri("డబ్బు లేదా కోడ్ అడిగితే 'వినండి' నొక్కండి.", "पैसे या कोड माँगें तो 'सुनिए' दबाइए।", "If they ask for money or a code, tap Listen.")
    val waAfter = Tri("ఆ WhatsApp కాల్ అనుమానాస్పదంగా ఉందా?", "क्या वह WhatsApp कॉल संदिग्ध थी?", "Was that WhatsApp call suspicious?")
    val close = Tri("మూసివేయండి", "बंद करें", "Close")
    val dialHint = Tri("నంబర్ లేదా పేరు టైప్ చేయండి", "नंबर या नाम टाइप करें", "Type a number or a name")
}
