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
}
