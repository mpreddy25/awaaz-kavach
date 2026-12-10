package app.awaazkavach.companion

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import java.lang.ref.WeakReference
import java.util.Locale

/**
 * Listen for a WhatsApp call: a card at the top of the screen, over WhatsApp's call screen, that
 * hears the caller on speaker and judges each phrase with the rules engine. On a scam pattern it
 * turns red, says "Hang up now" and vibrates. Taps outside the card go to WhatsApp as usual.
 * (Kavach's own phone calls have Listen built into the call screen instead.)
 */
class ListenActivity : Activity(), ListenEngine.Events {
    private val lang get() = Prefs.lang(this)
    private var engine: ListenEngine? = null
    private var tts: TextToSpeech? = null
    private var orb: OrbView? = null
    private var state: android.widget.TextView? = null
    private var live: android.widget.TextView? = null
    private val finals = mutableListOf<Pair<Long, String>>()
    private var partial = ""
    private var alarm: ScamRules.Judgement? = null
    private var blocked = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setGravity(Gravity.TOP)
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT)
        // Touches outside the card reach WhatsApp's own buttons (mute, speaker, end).
        window.addFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
        window.attributes = window.attributes.apply { y = dp(36) }
        open = true; instance = WeakReference(this)
        WhatsAppWatch.listenOpened()
        tts = TextToSpeech(this) { }
        render()
        start()
    }

    override fun onDestroy() {
        engine?.stop(); tts?.shutdown()
        WhatsAppWatch.heard = finals.joinToString("\n") { it.second }
        open = false
        WhatsAppWatch.listenClosed()
        super.onDestroy()
    }

    private fun start() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 1); return
        }
        engine = ListenEngine(this, this).also { it.start(when (Prefs.callerLang(this)) { "hi" -> "hi-IN"; "en" -> "en-IN"; else -> "te-IN" }) }
        render()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) start() else finish()
    }

    private fun render() {
        val j = alarm
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL
            background = rounded(if (j != null) 0xFFB42318.toInt() else 0xF20E2550.toInt(), dpf(24f), dp(2), if (j != null) 0xFFFFB4AB.toInt() else 0x55FFFFFF)
            setPadding(dp(18), dp(14), dp(18), dp(16))
        }
        col.addView(text("🛡  Awaaz Kavach · " + (intent.getStringExtra(EXTRA_WHO) ?: Copy.waTitle[lang]), 15f, 0xFFDBE7FF.toInt(), bold = true).apply { maxLines = 1 })
        if (j != null) {
            val rules = Kavach.rules(this)
            col.addView(heading("⚠ " + Copy.hangUpNow[lang], 30f, K.WHITE).apply { gravity = Gravity.CENTER }, lp(top = dp(6)))
            col.addView(text(rules.reason(j.rule, lang), 19f, K.WHITE, center = true), lp(top = dp(6)))
            col.addView(text(rules.action(j.rule, lang), 17f, 0xFFFFE4E1.toInt(), center = true), lp(top = dp(6)))
            col.addView(pill(Copy.done[lang], Pill.GHOST_DARK) { finish() }, lp(top = dp(12)))
        } else {
            val o = orb ?: OrbView(this).also { orb = it }
            (o.parent as? android.view.ViewGroup)?.removeView(o)
            o.mood = if (engine?.running == true) OrbView.Mood.LISTENING else OrbView.Mood.IDLE
            col.addView(o, lp(dp(120), dp(120)))
            state = text(stateLine(), 19f, K.WHITE, bold = true, center = true).apply { accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_ASSERTIVE }
            col.addView(state, lp(top = dp(4)))
            live = text(liveText(), 16f, 0xFFDBE7FF.toInt(), center = true).apply { maxLines = 2 }
            col.addView(live, lp(top = dp(2)))
            if (blocked && finals.isEmpty() && !KavachHelperService.isOn(this))
                col.addView(pill(Copy.helperOpen[lang], Pill.PRIMARY) { KavachHelperService.openSettings(this) }, lp(top = dp(10)))
            col.addView(pill(Copy.listenStop[lang], Pill.GHOST_DARK) { finish() }, lp(top = dp(10)))
        }
        setContentView(LinearLayout(this).apply { setPadding(dp(10), 0, dp(10), 0); addView(col, lp()) })
    }

    private fun stateLine(): String = when {
        blocked && finals.isEmpty() -> if (KavachHelperService.isOn(this)) Copy.helperOnButBlocked[lang] else Copy.helperNeeded[lang]
        finals.isEmpty() && partial.isBlank() -> Copy.listening[lang] + " · " + Copy.listenHint[lang]
        else -> Copy.listenSafeSoFar[lang]
    }

    private fun liveText() = (finals.takeLast(2).joinToString(" ") { it.second } + " " + partial).trim().takeLast(140)

    private fun judge() {
        if (alarm != null) return
        val cutoff = System.currentTimeMillis() - 30_000
        val window = (finals.filter { it.first >= cutoff }.joinToString(" ") { it.second } + " " + partial).trim()
        if (window.isBlank()) return
        val j = Kavach.rules(this).judge(window)
        if (j.verdict != ScamRules.Verdict.SCAM) return
        alarm = j
        engine?.stop()   // never let Kavach hear its own warning
        render()
        CallManager.safe("tts") {
            tts?.language = when (lang) { "hi" -> Locale("hi", "IN"); "en" -> Locale("en", "IN"); else -> Locale("te", "IN") }
            tts?.setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build())
            tts?.speak(Copy.hangUpNow[lang] + " " + Kavach.rules(this).reason(j.rule, lang), TextToSpeech.QUEUE_FLUSH, null, "alarm")
        }
        CallManager.safe("vibrate") { getSystemService(Vibrator::class.java)?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 400, 200, 400, 200, 700), -1)) }
    }

    private fun update() { orb?.mood = OrbView.Mood.LISTENING; state?.text = stateLine(); live?.text = liveText() }

    override fun onLevel(level01: Float) { orb?.level = level01 }
    override fun onPartial(text: String) { partial = text; blocked = false; judge(); update() }
    override fun onFinal(text: String) { partial = ""; blocked = false; finals += System.currentTimeMillis() to text; judge(); update() }
    override fun onBlocked() { blocked = true; render() }
    override fun onUnavailable() { blocked = true; state?.text = Copy.listenNoRecognizer[lang] }

    companion object {
        const val EXTRA_WHO = "who"
        @Volatile var open = false
            private set
        private var instance: WeakReference<ListenActivity>? = null
        fun closeAll() { instance?.get()?.finish(); instance = null }
    }
}
