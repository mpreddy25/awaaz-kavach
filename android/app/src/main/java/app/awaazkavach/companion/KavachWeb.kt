package app.awaazkavach.companion

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.webkit.JavascriptInterface
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

/**
 * The Awaaz Kavach web app (Check what happened, Report it by voice, Call Guard, About) inside the
 * Android app, so nothing opens in a browser. The page's voice layer (voice.js) sees
 * window.KavachNative and uses Android's own speech recogniser and text-to-speech through this
 * bridge, because the Web Speech API is missing or unreliable in a WebView. Pages are cached by
 * the web app's service worker, so after one visit online they also open offline.
 */
class KavachWeb(private val act: Activity) {
    private val main = Handler(Looper.getMainLooper())
    val view: WebView = WebView(act)
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    // One recogniser session at a time, as in a browser.
    private var recognizer: SpeechRecognizer? = null
    private var recId = ""
    private var recLang = "te-IN"
    private var continuous = false
    private var stopping = false
    private val finals = mutableListOf<String>()

    var onOfflineError: (() -> Unit)? = null

    @SuppressLint("SetJavaScriptEnabled")
    fun setUp() {
        tts = TextToSpeech(act) { ttsReady = it == TextToSpeech.SUCCESS }
        view.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false
            textZoom = (100 * Prefs.textScale(act)).toInt()
        }
        view.addJavascriptInterface(Bridge(), "KavachNative")
        view.webChromeClient = object : WebChromeClient() {
            // Only the microphone, only for our own site.
            override fun onPermissionRequest(request: PermissionRequest) {
                if (request.origin.toString().startsWith(ORIGIN) && request.resources.contains(PermissionRequest.RESOURCE_AUDIO_CAPTURE))
                    request.grant(arrayOf(PermissionRequest.RESOURCE_AUDIO_CAPTURE)) else request.deny()
            }
        }
        view.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(v: WebView, req: WebResourceRequest): Boolean {
                val url = req.url
                if (url.toString().startsWith(Prefs.WEB_APP)) return false
                // tel: goes to Kavach's own keypad; wa.me, cybercrime.gov.in etc. open their apps.
                CallManager.safe("link") {
                    if (url.scheme == "tel") act.startActivity(Intent(act, MainActivity::class.java)
                        .putExtra(MainActivity.EXTRA_DIAL, url.schemeSpecificPart).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP))
                    else act.startActivity(Intent(Intent.ACTION_VIEW, url))
                }
                return true
            }
            override fun onReceivedError(v: WebView, req: WebResourceRequest, err: WebResourceError) {
                if (req.isForMainFrame) onOfflineError?.invoke()
            }
        }
    }

    fun load() = view.loadUrl(Prefs.appUrl(act))

    fun destroy() {
        stopRecognizer(abort = true)
        tts?.shutdown()
        view.destroy()
    }

    private fun js(id: String, type: String, json: JSONObject?) {
        val payload = if (json == null) "null" else JSONObject.quote(json.toString())
        main.post { CallManager.safe("js") { view.evaluateJavascript("window.KavachBridge&&KavachBridge.event(${JSONObject.quote(id)},${JSONObject.quote(type)},$payload)", null) } }
    }

    // ---------- speech recognition ----------

    private fun startRecognizer(id: String, lang: String, cont: Boolean) {
        stopRecognizer(abort = true)
        recId = id; recLang = lang; continuous = cont; stopping = false
        finals.clear()
        if (!SpeechRecognizer.isRecognitionAvailable(act)) { js(id, "error", JSONObject().put("error", "service-not-allowed")); js(id, "end", null); return }
        js(id, "start", null)
        listenOnce()
    }

    private fun listenOnce() {
        recognizer?.destroy()
        val id = recId
        val r = SpeechRecognizer.createSpeechRecognizer(act)
        recognizer = r
        r.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { }
            override fun onBeginningOfSpeech() { }
            override fun onRmsChanged(rmsdB: Float) { }
            override fun onBufferReceived(buffer: ByteArray?) { }
            override fun onEndOfSpeech() { }
            override fun onEvent(eventType: Int, params: Bundle?) { }
            override fun onPartialResults(b: Bundle?) {
                val p = b?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull() ?: return
                send(id, p, final = false, conf = 0f)
            }
            override fun onResults(b: Bundle?) {
                val t = b?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                val conf = b?.getFloatArray(SpeechRecognizer.CONFIDENCE_SCORES)?.firstOrNull() ?: 0f
                if (t.isNotBlank()) { finals += t; send(id, null, final = true, conf = conf) }
                if (continuous && !stopping && id == recId) main.postDelayed({ if (id == recId && !stopping) listenOnce() }, 120)
                else end(id)
            }
            override fun onError(error: Int) {
                if (id != recId) return
                val name = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "no-speech"
                    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT, SpeechRecognizer.ERROR_SERVER -> "network"
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "not-allowed"
                    SpeechRecognizer.ERROR_AUDIO -> "audio-capture"
                    SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED, SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE -> "language-not-supported"
                    else -> "aborted"
                }
                // In continuous mode (Call Guard) silence is normal: keep going, as Chrome would.
                if (continuous && !stopping && name == "no-speech") { main.postDelayed({ if (id == recId && !stopping) listenOnce() }, 120); return }
                js(id, "error", JSONObject().put("error", name))
                end(id)
            }
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, recLang)
            .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            .putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        CallManager.safe("rec") { r.startListening(intent) }
    }

    /** Sends the whole session so far, as the browser's cumulative results list. */
    private fun send(id: String, partial: String?, final: Boolean, conf: Float) {
        val results = JSONArray()
        finals.forEachIndexed { i, t ->
            results.put(JSONObject().put("transcript", t).put("isFinal", true).put("confidence", if (i == finals.size - 1 && final) conf.toDouble() else 0.0))
        }
        if (partial != null) results.put(JSONObject().put("transcript", partial).put("isFinal", false))
        js(id, "result", JSONObject().put("results", results))
    }

    private fun end(id: String) {
        if (id != recId) return
        recId = ""
        recognizer?.destroy(); recognizer = null
        js(id, "end", null)
    }

    private fun stopRecognizer(abort: Boolean) {
        val id = recId
        if (id.isEmpty()) return
        stopping = true
        if (abort) { recognizer?.cancel(); end(id) } else recognizer?.stopListening()
    }

    // ---------- the page calls these ----------

    inner class Bridge {
        @JavascriptInterface fun startListening(id: String, lang: String, cont: Boolean) = main.post { startRecognizer(id, lang, cont) }.let { }
        @JavascriptInterface fun stopListening(id: String) = main.post { if (id == recId) stopRecognizer(abort = false) }.let { }
        @JavascriptInterface fun abortListening(id: String) = main.post { if (id == recId) stopRecognizer(abort = true) }.let { }

        @JavascriptInterface fun canSpeak(lang: String): Boolean {
            val t = tts ?: return false
            if (!ttsReady) return false
            return try { t.isLanguageAvailable(locale(lang)) >= TextToSpeech.LANG_AVAILABLE } catch (e: Exception) { false }
        }

        @JavascriptInterface fun speak(id: String, lang: String, text: String, rate: Double) {
            main.post {
                val t = tts ?: run { js(id, "spoken", null); return@post }
                t.language = locale(lang)
                t.setSpeechRate(rate.toFloat().coerceIn(0.5f, 1.5f))
                t.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(u: String?) { }
                    override fun onDone(u: String?) { if (u != null) js(u, "spoken", null) }
                    @Deprecated("old API") override fun onError(u: String?) { if (u != null) js(u, "spoken", null) }
                })
                t.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
            }
        }

        @JavascriptInterface fun stopSpeaking() = main.post { tts?.stop() }.let { }
    }

    private fun locale(tag: String) = Locale.forLanguageTag(tag)

    companion object {
        private val ORIGIN = Uri.parse(Prefs.WEB_APP).let { "${it.scheme}://${it.host}" }
    }
}
