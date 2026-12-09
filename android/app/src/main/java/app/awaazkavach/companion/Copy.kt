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

    val cannotListen = Tri(
        "కవచ్ కాల్ వినలేదు: Android కాల్ ఆడియోను ప్రైవేట్‌గా ఉంచుతుంది. కాల్ మొదట్లో హెచ్చరిస్తుంది, తర్వాత తనిఖీకి సహాయం చేస్తుంది.",
        "कवच कॉल नहीं सुन सकता: Android कॉल की आवाज़ निजी रखता है। यह कॉल की शुरुआत में चेतावनी देता है और बाद में जाँच में मदद करता है।",
        "Kavach cannot hear the call: Android keeps call audio private. It warns as the call starts and helps you check afterwards.")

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
    val incomingType = Tri("వచ్చిన కాల్", "आई कॉल", "Incoming")
    val outgoingType = Tri("చేసిన కాల్", "की गई कॉल", "Outgoing")
    val chooseSim = Tri("ఏ SIM తో కాల్ చేయాలి?", "किस SIM से कॉल करें?", "Call with which SIM?")
    val emergencyNote = Tri("అత్యవసర నంబర్: మామూలుగా కాల్ చేస్తుంది", "आपातकालीन नंबर: सामान्य रूप से कॉल होगी", "Emergency number: placed as normal")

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
        "OTP, PIN ఎవరికీ చెప్పకండి. డబ్బు లేదా కోడ్ అడిగితే స్పీకర్ ఆన్ చేసి 'వినండి' నొక్కండి.",
        "OTP, PIN किसी को मत बताइए। पैसे या कोड माँगें तो स्पीकर ऑन करके 'सुनिए' दबाइए।",
        "Never share OTP or PIN. If they ask for money or a code, turn on the speaker and tap Listen.")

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
}
