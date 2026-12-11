package app.awaazkavach.companion

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import kotlin.math.log10
import kotlin.math.sqrt

/**
 * Listen: hears the call on speaker and turns the caller's words into text, a phrase at a time.
 * On Android 13+ Kavach opens the microphone itself and feeds that audio to the speech recogniser
 * (EXTRA_AUDIO_SOURCE), so it can also tell whether Android is giving it real sound or the silence
 * some phones give apps during a call. Older phones use the recogniser's own microphone.
 * Only runs while the elder has it on; nothing is recorded as audio.
 */
class ListenEngine(private val ctx: Context, private val events: Events, private val phoneCall: Boolean = false) {

    private companion object { const val TAG = "KavachListen" }

    interface Events {
        fun onLevel(level01: Float)
        fun onPartial(text: String)
        fun onFinal(text: String)
        /** Android gives this app silence during the call (seen on some phones). */
        fun onBlocked()
        fun onUnavailable()
    }

    private val main = Handler(Looper.getMainLooper())
    private var lang = "te-IN"
    @Volatile private var on = false
    private var recognizer: SpeechRecognizer? = null
    private var ownMic = Build.VERSION.SDK_INT < 33   // true: let the recogniser use its own microphone
    private var pipeOut: ParcelFileDescriptor.AutoCloseOutputStream? = null
    private var pipeIn: ParcelFileDescriptor? = null
    private var capture: Thread? = null
    private var sessionErrors = 0
    private val fxHolders = java.util.ArrayList<android.media.audiofx.AudioEffect>()
    // On the phone: Google's online recogniser returned empty results for call audio on the owner's
    // Redmi while its on-device one (SODA) heard words, and the online answer wins. So ask for
    // on-device first, and go online only if this language has no on-device pack.
    private var preferOffline = true

    val running get() = on

    fun start(lang: String) {
        if (on) return
        if (!SpeechRecognizer.isRecognitionAvailable(ctx)) { events.onUnavailable(); return }
        this.lang = lang
        on = true
        sessionErrors = 0
        if (!ownMic) startCapture()
        listenOnce()
    }

    fun stop() {
        on = false
        recognizer?.let { r -> CallManager.safe("rec") { r.cancel(); r.destroy() } }
        recognizer = null
        closePipe()
        fxHolders.forEach { CallManager.safe("fx") { it.release() } }; fxHolders.clear()
        capture?.interrupt(); capture = null
    }

    // ---------- our own microphone (Android 13+) ----------

    @SuppressLint("MissingPermission")
    private fun startCapture() {
        capture = Thread {
            val rate = 16000
            // Demo edition: the caller's own voice, when the call ear is running on this phone.
            val ear = if (phoneCall) CallEar.open(ctx) else null
            if (ear != null) { fromCallEar(ear); return@Thread }
            val min = AudioRecord.getMinBufferSize(rate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
            val rec = try {
                AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, rate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, maxOf(min, rate))
            } catch (e: Exception) { null }
            if (rec == null || rec.state != AudioRecord.STATE_INITIALIZED) {
                rec?.release()
                main.post { switchToOwnMic() }; return@Thread
            }
            // Experiment (0.4.7): turn off this recording's own echo cancelling, noise suppression and
            // gain control, in case they are what strips the caller's voice from the speakerphone sound.
            effectsSetup(rec.audioSessionId)
            rec.startRecording()
            // Debug builds only: when the owner creates files/dump_listen (adb shell run-as), the
            // audio sent to the recogniser is kept in files/listen_dump.pcm (60 s at most) so it
            // can be checked by ear. Never in a release build, and off unless that file exists.
            val dump = if (ctx.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0
                && java.io.File(ctx.filesDir, "dump_listen").exists())
                try { java.io.FileOutputStream(java.io.File(ctx.filesDir, "listen_dump.pcm")) } catch (e: Exception) { null } else null
            var dumped = 0L
            val buf = ShortArray(rate / 10)
            val bytes = ByteArray(buf.size * 2)
            var total = 0L; var nonZero = 0L; var judged = false
            val gain = Gain()
            var logPeak = 0; var logSum = 0.0; var logN = 0
            try {
                while (on && !Thread.currentThread().isInterrupted) {
                    val n = rec.read(buf, 0, buf.size)
                    if (n <= 0) break
                    var sum = 0.0
                    var peak = 0
                    for (i in 0 until n) {
                        val s = buf[i].toInt()
                        if (s != 0) nonZero++
                        if (kotlin.math.abs(s) > peak) peak = kotlin.math.abs(s)
                        sum += (s * s).toDouble()
                    }
                    // A caller on speaker reaches the mic quietly during a call: raise it before recognition.
                    val g = gain.next(peak)
                    for (i in 0 until n) {
                        val s = (buf[i] * g).toInt().coerceIn(-32767, 32767)
                        bytes[2 * i] = (s and 0xff).toByte(); bytes[2 * i + 1] = (s shr 8 and 0xff).toByte()
                    }
                    total += n
                    logPeak = maxOf(logPeak, peak); logSum += sum; logN += n
                    if (logN >= rate * 2) {   // every 2 s: sound level only, never the words
                        Log.i(TAG, "mic level rms=%.1f dBFS peak=%d gain=%.1f".format(20 * log10(sqrt(logSum / logN).coerceAtLeast(1.0) / 32768.0), logPeak, g))
                        logPeak = 0; logSum = 0.0; logN = 0
                    }
                    val db = if (sum <= 0) -90.0 else 20 * log10(sqrt(sum / n) / 32768.0) + 20 * log10(g.toDouble())
                    val level = ((db + 60) / 50).toFloat().coerceIn(0f, 1f)
                    main.post { events.onLevel(level) }
                    try { pipeOut?.write(bytes, 0, n * 2) } catch (e: Exception) { }
                    if (dump != null && dumped < rate * 60L * 2) { try { dump.write(bytes, 0, n * 2); dumped += n * 2 } catch (e: Exception) { } }
                    // Is Android muting this app? Ask Android directly (it says so per recording) after
                    // 1.5 s. Do not guess from silence: during a call this phone sends exact zeros
                    // whenever nobody speaks, and the 0.4.5 test was wrongly judged "blocked" that way.
                    if (!judged && total > rate * 3 / 2) {
                        val silenced = silencedByAndroid(rec.audioSessionId)
                        if (silenced != null || total > rate * 12) {
                            judged = true
                            Log.i(TAG, "silenced by Android: $silenced")
                            if (silenced ?: (nonZero * 100 < total)) main.post { events.onBlocked(); switchToOwnMic() }  // still try the recogniser's own mic
                        }
                    }
                }
            } finally {
                CallManager.safe("dump") { dump?.close() }
                CallManager.safe("rec") { rec.stop() }
                rec.release()
            }
        }.apply { name = "kavach-listen"; start() }
    }

    /** Feeds the caller's voice to the recogniser; if the call ear stops, goes back to the microphone. */
    private fun fromCallEar(ear: java.net.Socket) {
        Log.i(TAG, "listening to the caller (call ear)")
        val me = Thread.currentThread()
        val bytes = ByteArray(3200)
        val gain = Gain()
        var logPeak = 0; var logSum = 0.0; var logN = 0
        ear.use { s ->
            try {
                val input = java.io.DataInputStream(s.getInputStream())
                while (on && !me.isInterrupted) {
                    input.readFully(bytes)
                    var peak = 0; var sum = 0.0
                    val n = bytes.size / 2
                    for (i in 0 until n) {
                        val v = (bytes[2 * i].toInt() and 0xff) or (bytes[2 * i + 1].toInt() shl 8)
                        peak = maxOf(peak, kotlin.math.abs(v)); sum += v.toDouble() * v
                    }
                    val g = gain.next(peak)
                    for (i in 0 until n) {
                        val v = (((bytes[2 * i].toInt() and 0xff) or (bytes[2 * i + 1].toInt() shl 8)) * g).toInt().coerceIn(-32767, 32767)
                        bytes[2 * i] = (v and 0xff).toByte(); bytes[2 * i + 1] = (v shr 8 and 0xff).toByte()
                    }
                    logPeak = maxOf(logPeak, peak); logSum += sum; logN += n
                    if (logN >= 32000) {   // every 2 s: sound level only, never the words
                        Log.i(TAG, "caller level rms=%.1f dBFS peak=%d".format(20 * log10(sqrt(logSum / logN).coerceAtLeast(1.0) / 32768.0), logPeak))
                        logPeak = 0; logSum = 0.0; logN = 0
                    }
                    val level = ((20 * log10(sqrt(sum / n).coerceAtLeast(1.0) / 32768.0) + 60) / 50).toFloat().coerceIn(0f, 1f)
                    main.post { events.onLevel(level) }
                    try { pipeOut?.write(bytes) } catch (e: Exception) { }
                }
            } catch (e: Exception) { Log.i(TAG, "call ear stopped: $e") }
        }
        main.post { if (on && capture === me) switchToOwnMic() }
    }

    private inline fun fx(block: () -> String): String = try { block() } catch (e: Exception) { "error" }

    // Input effects for the speakerphone mic path. Default OFF (0.4.7 found the effects can strip the
    // caller's voice). On a debug build the owner can flip each on by creating files/fx_ns, files/fx_agc
    // or files/fx_aec (adb run-as) to A/B test without a rebuild. Acoustic echo cancellation must stay
    // off on speaker, or it cancels the caller (the caller's voice from the loudspeaker IS the "echo").
    // The created effects are retained in fxHolders and released in stop(); otherwise GC tears them down.
    private fun effectsSetup(session: Int) {
        val dbg = ctx.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0
        fun want(name: String) = dbg && java.io.File(ctx.filesDir, "fx_$name").exists()
        fun flag(on: Boolean) = if (on) "on" else "off"
        val aec = fx {
            if (android.media.audiofx.AcousticEchoCanceler.isAvailable())
                android.media.audiofx.AcousticEchoCanceler.create(session)?.let {
                    it.enabled = want("aec"); fxHolders.add(it); flag(it.enabled) } ?: "none"
            else "n/a" }
        val ns = fx {
            if (android.media.audiofx.NoiseSuppressor.isAvailable())
                android.media.audiofx.NoiseSuppressor.create(session)?.let {
                    it.enabled = want("ns"); fxHolders.add(it); flag(it.enabled) } ?: "none"
            else "n/a" }
        val agc = fx {
            if (android.media.audiofx.AutomaticGainControl.isAvailable())
                android.media.audiofx.AutomaticGainControl.create(session)?.let {
                    it.enabled = want("agc"); fxHolders.add(it); flag(it.enabled) } ?: "none"
            else "n/a" }
        Log.i(TAG, "input effects: echo=$aec noise=$ns gain=$agc")
    }

    /** Android's own word on whether it is muting this recording (null if it does not say). */
    private fun silencedByAndroid(session: Int): Boolean? = try {
        ctx.getSystemService(android.media.AudioManager::class.java)?.activeRecordingConfigurations
            ?.firstOrNull { it.clientAudioSessionId == session }?.isClientSilenced
    } catch (e: Exception) { null }

    private fun switchToOwnMic() {
        if (ownMic || !on) return
        ownMic = true
        capture?.interrupt(); capture = null
        closePipe()
        listenOnce()
    }

    private fun closePipe() {
        CallManager.safe("pipe") { pipeOut?.close() }
        CallManager.safe("pipe") { pipeIn?.close() }
        pipeOut = null; pipeIn = null
    }

    // ---------- the speech recogniser, restarted after each phrase ----------

    private fun listenOnce() {
        if (!on) return
        recognizer?.let { r -> CallManager.safe("rec") { r.destroy() } }
        val r = SpeechRecognizer.createSpeechRecognizer(ctx)
        recognizer = r
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang)
            .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            .putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            .putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, preferOffline)
        if (!ownMic && Build.VERSION.SDK_INT >= 33) {
            closePipe()
            val p = ParcelFileDescriptor.createPipe()
            pipeIn = p[0]; pipeOut = ParcelFileDescriptor.AutoCloseOutputStream(p[1])
            intent.putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE, p[0])
                .putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_ENCODING, AudioFormat.ENCODING_PCM_16BIT)
                .putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_CHANNEL_COUNT, 1)
                .putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_SAMPLING_RATE, 16000)
        }
        r.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { }
            override fun onBeginningOfSpeech() { }
            override fun onRmsChanged(rmsdB: Float) { if (ownMic) events.onLevel(((rmsdB + 2) / 12).coerceIn(0f, 1f)) }
            override fun onBufferReceived(buffer: ByteArray?) { }
            override fun onEndOfSpeech() { }
            override fun onEvent(eventType: Int, params: Bundle?) { }
            override fun onPartialResults(b: Bundle?) {
                Log.i(TAG, "recogniser partial: " + (b?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.length ?: 0) + " characters")
                b?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.takeIf { it.isNotBlank() }?.let { events.onPartial(it) }
            }
            override fun onResults(b: Bundle?) {
                sessionErrors = 0
                Log.i(TAG, "recogniser result: " + (b?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.length ?: 0) + " characters")
                b?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.takeIf { it.isNotBlank() }?.let { events.onFinal(it) }
                again(150)
            }
            override fun onError(error: Int) {
                Log.i(TAG, "recogniser error $error (offline=$preferOffline)")
                // No on-device pack for this language (or the phone cannot do it): go online.
                if (preferOffline && (error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE || error == SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED
                        || error == SpeechRecognizer.ERROR_CANNOT_CHECK_SUPPORT)) {
                    preferOffline = false; again(150); return
                }
                when (error) {
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS, SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED -> { stop(); events.onUnavailable() }
                    SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> again(150)
                    else -> {
                        // The recogniser may not accept our audio: fall back to its own microphone once.
                        if (++sessionErrors >= 3 && !ownMic) switchToOwnMic() else again(600)
                    }
                }
            }
        })
        CallManager.safe("rec") { r.startListening(intent) }
    }

    /**
     * Automatic gain: aims the loudest recent sample at about a third of full scale, between 1x and
     * 24x, rising slowly and falling fast so speech is not clipped.
     */
    internal class Gain {
        var value = 1f
            private set
        fun next(peak: Int): Float {
            if (peak > 300) {   // ignore near silence, so hiss is not blown up
                val want = (11000f / peak).coerceIn(1f, 24f)
                value = if (want < value) want else value + (want - value) * 0.05f
            }
            return value
        }
    }

    private fun again(ms: Long) { if (on) main.postDelayed({ listenOnce() }, ms) }
}
