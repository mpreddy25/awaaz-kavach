package app.awaazkavach.companion

import android.app.Activity
import android.content.Intent
import android.media.AudioFormat
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import android.widget.TextView
import java.io.File

/**
 * Debug test (helper debug build only): plays files/listen_dump.pcm (16 kHz mono PCM saved by
 * Listen) into the speech recogniser in real time and logs what it hears, so recognition can be
 * checked over USB without a phone call:
 *   adb shell am start -n app.awaazkavach.companion/.ReplayTestActivity --ez offline true --es lang en-IN
 */
class ReplayTestActivity : Activity() {
    private var rec: SpeechRecognizer? = null
    private lateinit var out: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        out = TextView(this).apply { textSize = 18f; setPadding(40, 120, 40, 40) }
        setContentView(out)
        // --ez play true: play files/caption_test.wav out loud instead (a Live Caption test with no call).
        if (intent.getBooleanExtra("play", false)) {
            val f = File(filesDir, "caption_test.wav")
            say("playing ${f.length()} bytes")
            android.media.MediaPlayer().apply { setDataSource(f.path); prepare(); start(); setOnCompletionListener { say("played"); release() } }
            return
        }
        val pcm = File(filesDir, "listen_dump.pcm")
        if (!pcm.exists()) { say("no listen_dump.pcm"); return }
        val offline = intent.getBooleanExtra("offline", true)
        val lang = intent.getStringExtra("lang") ?: "en-IN"
        val p = ParcelFileDescriptor.createPipe()
        val r = SpeechRecognizer.createSpeechRecognizer(this)
        rec = r
        r.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(b: Bundle?) { say("ready") }
            override fun onBeginningOfSpeech() { say("speech begins") }
            override fun onRmsChanged(v: Float) {}
            override fun onBufferReceived(b: ByteArray?) {}
            override fun onEndOfSpeech() { say("speech ends") }
            override fun onEvent(t: Int, b: Bundle?) {}
            override fun onPartialResults(b: Bundle?) { say("partial: " + b?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)) }
            override fun onResults(b: Bundle?) { say("RESULT: " + b?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)) }
            override fun onError(e: Int) { say("error $e") }
        })
        r.startListening(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang)
            .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            .putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, offline)
            .putExtra("android.speech.extra.SEGMENTED_SESSION", false)
            .putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE, p[0])
            .putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_ENCODING, AudioFormat.ENCODING_PCM_16BIT)
            .putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_CHANNEL_COUNT, 1)
            .putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_SAMPLING_RATE, 16000))
        say("replaying ${pcm.length() / 32000} s, offline=$offline, $lang")
        Thread {
            ParcelFileDescriptor.AutoCloseOutputStream(p[1]).use { o ->
                val bytes = pcm.readBytes()
                var i = 0
                while (i < bytes.size) {           // 100 ms at a time, in real time
                    val n = minOf(3200, bytes.size - i)
                    try { o.write(bytes, i, n) } catch (e: Exception) { break }
                    i += n; Thread.sleep(100)
                }
            }
        }.start()
    }

    private fun say(s: String) = runOnUiThread { Log.i("KavachReplay", s); out.append(s + "\n") }

    override fun onDestroy() { rec?.destroy(); super.onDestroy() }
}
