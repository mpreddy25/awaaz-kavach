package app.awaazkavach.companion

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.GradientDrawable
import android.media.AudioAttributes
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.telecom.Call
import android.telecom.CallAudioState
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

/**
 * Kavach's call screen: incoming (Answer / Decline, the warning for unknown numbers), in a call
 * (mute, speaker, keypad, hold or swap, audio route, Listen, end), a second call waiting, and the
 * full-screen alarm when Listen hears a scam. "Demo" mode plays an unknown caller with no real call.
 * Every button only passes the elder's tap to Android; Kavach never ends or answers a call itself.
 */
class CallActivity : KavachActivity(), ListenEngine.Events {

    // What is on screen: a real call from CallManager, or the demo caller.
    private data class Shown(val number: String, val name: String?, val unknown: Boolean, val state: Int, val incoming: Boolean, val since: Long)

    private val lang get() = Prefs.lang(this)
    private val main = Handler(Looper.getMainLooper())
    private var demo = false
    private var demoState = Call.STATE_RINGING
    private var demoSince = 0L
    private var demoMuted = false
    private var demoSpeaker = false

    private lateinit var root: FrameLayout
    private var timerView: TextView? = null
    private var keypadOpen = false
    private var dtmfShown = ""

    // Listen
    private var engine: ListenEngine? = null
    // Listen starts by itself the first time the speaker is on during a connected call, because
    // the owner's test showed people put the call on speaker and expect Kavach to be listening.
    // Once started (or stopped by the person), it is never restarted by itself in this call.
    private var autoListenDone = false
    // Demo edition: the call ear is running, so Kavach hears the caller with no speaker and no tap.
    @Volatile private var earReady = false
    private var orb: OrbView? = null
    private var listenState: TextView? = null
    private var listenText: TextView? = null
    private val finals = ArrayDeque<Pair<Long, String>>()
    private var partial = ""
    private var alarmShown = false
    private var alarm: ScamRules.Judgement? = null
    private var moneyApp: String? = null   // the bank, UPI or screen-sharing app opened during this call
    private var blocked = false
    private var tts: TextToSpeech? = null
    private var callStart = 0L
    private var ended = false

    private val onCalls: () -> Unit = { refresh() }
    private val tick = object : Runnable {
        override fun run() { updateTimer(); main.postDelayed(this, 1000) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        // The caller's words, from the phone's Live Caption (helper edition), judged like Listen phrases.
        LiveCaptions.reset()
        LiveCaptions.listener = { line, grows -> onCaption(line, grows) }
        edgeToEdge(lightBars = false)
        demo = intent.getBooleanExtra(EXTRA_DEMO, false)
        root = FrameLayout(this).apply {
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(K.NAVY_2, K.NAVY))
        }
        setContentView(root)
        checkEar()
        tts = TextToSpeech(this) { }
        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.getBooleanExtra(EXTRA_DEMO, false)) { demo = true; demoState = Call.STATE_RINGING; alarmShown = false }
        handleIntent(intent)
    }

    private fun checkEar() {
        if (demo) return
        Thread { if (CallEar.ready(applicationContext)) main.post { earReady = true; if (!isFinishing) refresh() } }.start()
    }

    private fun handleIntent(i: Intent?) {
        // A new call arrived while this screen was closing after the last one: show it.
        if (ended && !isFinishing && (demo || CallManager.primary() != null)) { ended = false; autoListenDone = false }
        if (i?.action == ACTION_ANSWER) CallManager.primary()?.let { CallManager.answer(it) }
        refresh()
    }

    override fun onStart() {
        super.onStart()
        CallManager.addListener(onCalls)
        main.post(tick)
        refresh()
    }

    override fun onStop() {
        CallManager.removeListener(onCalls)
        main.removeCallbacks(tick)
        super.onStop()
    }

    override fun onDestroy() {
        LiveCaptions.listener = null
        if (demo) MoneyAppWatch.stop()
        engine?.stop()
        tts?.shutdown()
        super.onDestroy()
    }

    // ---------- state ----------

    private fun shown(): Shown? {
        if (demo) return Shown("+91 80000 12345", null, true, demoState, true, demoSince)
        val i = CallManager.primary() ?: return null
        return Shown(i.number, i.name, i.unknown, i.call.st, i.incoming, i.answeredAt)
    }

    private fun refresh() = CallManager.safe("refresh") {
        val s = shown()
        if (s == null || s.state == Call.STATE_DISCONNECTED) { finishCall(); return@safe }
        if (callStart == 0L) callStart = if (demo) System.currentTimeMillis() else CallManager.primary()?.addedAt ?: System.currentTimeMillis()
        if (!demo && !autoListenDone && s.state == Call.STATE_ACTIVE && engine?.running != true
            && s.unknown && (CallManager.route() == CallAudioState.ROUTE_SPEAKER || earReady)
            && checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            autoListenDone = true
            toggleListen(); return@safe   // toggleListen refreshes the screen
        }
        // A bank or screen-sharing app was opened during this call (MoneyAppWatch speaks the warning).
        MoneyAppWatch.alert?.let { if (it != moneyApp || !alarmShown) { moneyApp = it; alarmShown = true; alarmRevealed = false; engine?.stop() } }
        render(s)
    }

    /** All calls gone: stop listening and go to the report screen, or back to the phone app. */
    private fun finishCall() {
        // Several "call changed" events arrive as a call ends; only the first may open the report,
        // or the elder gets two or three report screens stacked (0.3.1 bug).
        if (ended) return
        ended = true
        engine?.stop(); engine = null
        if (demo) MoneyAppWatch.stop()
        val heard = finals.joinToString("\n") { it.second }
        if (demo) {
            AfterCall.pending = null
            startActivity(Intent(this, AfterCallActivity::class.java).putExtra(AfterCallActivity.EXTRA_DEMO, true)
                .putExtra(AfterCallActivity.EXTRA_HEARD, heard).putExtra(AfterCallActivity.EXTRA_RULE, alarm?.rule ?: ""))
        } else if (AfterCall.pending?.addedAt == callStart) {
            startActivity(Intent(this, AfterCallActivity::class.java).putExtra(AfterCallActivity.EXTRA_HEARD, heard)
                .putExtra(AfterCallActivity.EXTRA_RULE, alarm?.rule ?: "").putExtra(AfterCallActivity.EXTRA_CALL_START, callStart))
        }
        finish()
    }

    // ---------- screen ----------

    private fun render(s: Shown) {
        root.removeAllViews()
        timerView = null
        // The buttons sit in a bar fixed to the bottom, so ending a call never needs a scroll.
        // Only the part above them can scroll, on small screens or with the keypad open.
        val page = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val scroll = ScrollView(this).apply { isFillViewport = true }
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(20), dp(14), dp(20), dp(8))
        }
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(20), dp(4), dp(20), dp(14))
        }
        scroll.addView(col)
        page.addView(scroll, lp(h = 0, weight = 1f))
        page.addView(bar, lp())
        page.padForBars(top = true, bottom = true)
        root.addView(page)

        // Brand row
        val brand = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        brand.addView(icon(R.drawable.ic_shield, 0xFF9DB8E8.toInt(), 22))
        brand.addView(text("  Awaaz Kavach", 16f, 0xFFB9D0FF.toInt(), bold = true))
        col.addView(brand)

        val ringing = s.state == Call.STATE_RINGING
        val listening = engine?.running == true
        val who = s.name ?: prettyNumber(s.number).ifEmpty { Copy.hidden[lang] }

        // The picture is only for choosing whether to answer; in the call that space goes to Listen.
        if (ringing) col.addView(avatar(s.name, 104, if (s.unknown) 0x33E5372A else 0x332E6BFF, K.WHITE), lp(dp(104), dp(104), top = dp(16)))
        col.addView(text(who, if (ringing) 34f else 28f, K.WHITE, bold = true, center = true).apply { isAccessibilityHeading = true }, lp(top = dp(10)))
        if (s.name != null && s.number.isNotBlank()) col.addView(text(prettyNumber(s.number), 20f, 0xFFB9D0FF.toInt(), center = true))
        if (s.unknown) col.addView(text(Copy.unknown[lang], 18f, 0xFFFFB4AB.toInt(), bold = true, center = true))
        // What Kavach knows about this number: blocked, reported, community reports, 1600/140 series.
        if (lookedUp != s.number) { lookedUp = s.number; community = null
            if (!demo) Shield.lookup(s.number) { c -> if (c != null && lookedUp == s.number) { community = c; refresh() } } }
        val signs = (if (demo) listOf(Shield.Signal(Shield.Kind.COMMUNITY, Shield.Level.DANGER) { Copy.sigCommunity[it].format(12, Copy.catOtp[it] + " (9), " + Copy.catArrest[it] + " (3)", "2 h") })
            else Shield.signals(this, s.number)).toMutableList()
        community?.let { c -> Shield.communitySignal(c)?.let { signs.add(0, it) } }
        for (sig in signs.take(2)) col.addView(signalBadge(sig, lang, dark = true), lp(top = dp(8)))

        val status = text(statusText(s), 20f, 0xFFDBE7FF.toInt(), center = true).apply { accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE }
        timerView = status
        // No running clock while Listen is on: the elder needs only the caller and the result.
        if (!listening) col.addView(status, lp(top = dp(8)))

        // The "never share an OTP" warning helps decide whether to answer; after that it is in the way.
        if (s.unknown && ringing) col.addView(warningBanner().also { if (ringing && !bannerShown) { bannerShown = true; it.reveal(150) } }, lp(top = dp(18)))

        if (ringing && (demo || CallManager.calls.size <= 1)) {
            renderIncoming(bar, s)
        } else {
            CallManager.waiting()?.let { col.addView(waitingCard(it), lp(top = dp(16))) }
            renderActive(col, bar, s)
        }
        if (alarmShown) root.addView(alarmView().also { it.padForBars(top = true, bottom = true); if (!alarmRevealed) { alarmRevealed = true; it.popIn() } }, FrameLayout.LayoutParams(-1, -1))
    }

    private var bannerShown = false
    private var lookedUp: String? = null
    private var community: Shield.Community? = null
    private var alarmRevealed = false

    private fun statusText(s: Shown): String = when (s.state) {
        Call.STATE_RINGING -> Copy.incomingCall[lang]
        Call.STATE_DIALING, Call.STATE_CONNECTING, Call.STATE_SELECT_PHONE_ACCOUNT -> Copy.calling[lang]
        Call.STATE_HOLDING -> Copy.onHold[lang]
        Call.STATE_ACTIVE -> if (s.since > 0) formatDuration((System.currentTimeMillis() - s.since) / 1000) else ""
        Call.STATE_DISCONNECTING, Call.STATE_DISCONNECTED -> Copy.ended[lang]
        else -> ""
    }

    private fun updateTimer() { val s = shown() ?: return; timerView?.text = statusText(s) }

    private fun warningBanner() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(0x40E5372A, dpf(20f), dp(2), 0xCCFF6B5E.toInt())
        setPadding(dp(16), dp(14), dp(16), dp(16))
        addView(text("⚠  " + Copy.unknownBannerTitle[lang], 22f, K.WHITE, bold = true))
        addView(text(Copy.unknownBannerBody[lang], 19f, 0xFFFFE4E1.toInt()), lp(top = dp(6)))
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
    }

    private fun renderIncoming(col: LinearLayout, s: Shown) {
        val row = LinearLayout(this).apply { gravity = Gravity.CENTER; weightSum = 2f }
        row.addView(roundAction(R.drawable.ic_call_end, Copy.decline[lang], K.RED_BRIGHT, size = 88) { onDecline() }, lp(0, -2, weight = 1f))
        val answer = roundAction(R.drawable.ic_call, Copy.answer[lang], K.GREEN_CALL, size = 88) { onAnswer() }
        answer.getChildAt(0).breathe()
        row.addView(answer, lp(0, -2, weight = 1f))
        col.addView(row, lp(top = dp(10)))
        // Truecaller-style: decline and block in one tap (never for 1600, 140 or emergency numbers).
        if (s.unknown && (demo || Shield.canBlock(this, s.number).first))
            col.addView(pill("⛔  " + Copy.decline[lang] + " + " + Copy.block[lang], Pill.GHOST_DARK) {
                if (!demo) Shield.block(this, s.number)
                android.widget.Toast.makeText(this, Copy.blockDone[lang], android.widget.Toast.LENGTH_SHORT).show()
                onDecline()
            }, lp(top = dp(18)))
    }

    private fun renderActive(col: LinearLayout, bar: LinearLayout, s: Shown) {
        // Listen panel
        col.addView(listenPanel(), lp(top = dp(12)))

        if (keypadOpen) {
            col.addView(text(dtmfShown, 30f, K.WHITE, bold = true, center = true), lp(top = dp(10)))
            col.addView(dtmfPad(), lp(w = -2, top = dp(8)))
        }

        val grid = GridLayout(this).apply { columnCount = 3; useDefaultMargins = false }
        val muted = if (demo) demoMuted else CallManager.muted()
        val speakerOn = if (demo) demoSpeaker else CallManager.route() == CallAudioState.ROUTE_SPEAKER
        fun cell(v: View) = grid.addView(v, GridLayout.LayoutParams().apply {
            width = 0; columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f); setMargins(0, dp(5), 0, dp(5))
        })
        cell(roundAction(R.drawable.ic_mic_off, Copy.mute[lang], if (muted) K.WHITE else 0x33FFFFFF, fg = if (muted) K.NAVY else K.WHITE) {
            if (demo) demoMuted = !demoMuted else CallManager.setMuted(!muted); refreshSoon()
        }.apply { getChildAt(0).contentDescription = Copy.mute[lang] + if (muted) " ✓" else "" })
        cell(roundAction(R.drawable.ic_speaker, Copy.speaker[lang], if (speakerOn) K.WHITE else 0x33FFFFFF, fg = if (speakerOn) K.NAVY else K.WHITE) {
            if (demo) demoSpeaker = !demoSpeaker else CallManager.toggleSpeaker(); refreshSoon()
        }.apply { getChildAt(0).contentDescription = Copy.speaker[lang] + if (speakerOn) " ✓" else "" })
        cell(roundAction(R.drawable.ic_dialpad, Copy.keypad[lang], if (keypadOpen) K.WHITE else 0x33FFFFFF, fg = if (keypadOpen) K.NAVY else K.WHITE) {
            keypadOpen = !keypadOpen; refresh()
        })
        val held = CallManager.calls.any { it.call.st == Call.STATE_HOLDING }
        val two = !demo && CallManager.calls.count { it.call.st != Call.STATE_RINGING } > 1
        if (two) cell(roundAction(R.drawable.ic_pause, Copy.swap[lang], 0x33FFFFFF) { CallManager.swap() })
        else cell(roundAction(R.drawable.ic_pause, Copy.hold[lang], if (s.state == Call.STATE_HOLDING) K.WHITE else 0x33FFFFFF,
            fg = if (s.state == Call.STATE_HOLDING) K.NAVY else K.WHITE) { if (!demo) CallManager.primary()?.let { CallManager.toggleHold(it) } })
        if (!demo && (CallManager.supported(CallAudioState.ROUTE_BLUETOOTH) || CallManager.supported(CallAudioState.ROUTE_WIRED_HEADSET)))
            cell(roundAction(R.drawable.ic_speaker, routeLabel(), 0x33FFFFFF) { chooseRoute() })
        cell(roundAction(R.drawable.ic_mic, if (engine?.running == true) Copy.listenStop[lang] else Copy.listen[lang],
            if (engine?.running == true) K.AMBER_MARK else K.BLUE, fg = if (engine?.running == true) K.NAVY else K.WHITE) { toggleListen() })
        bar.addView(grid, lp())
        bar.addView(roundAction(R.drawable.ic_call_end, Copy.end[lang], K.RED_BRIGHT, size = 84) { onEnd() }, lp(w = -2, top = dp(6)))
        if (held && !two) col.addView(text(Copy.onHold[lang], 16f, 0xFFB9D0FF.toInt(), center = true))
    }

    private fun routeLabel(): String = when (CallManager.route()) {
        CallAudioState.ROUTE_BLUETOOTH -> Copy.routeBluetooth[lang]
        CallAudioState.ROUTE_WIRED_HEADSET -> Copy.routeWired[lang]
        CallAudioState.ROUTE_SPEAKER -> Copy.speaker[lang]
        else -> Copy.routeEarpiece[lang]
    }

    private fun chooseRoute() {
        val options = mutableListOf<Pair<Int, String>>()
        if (CallManager.supported(CallAudioState.ROUTE_EARPIECE)) options += CallAudioState.ROUTE_EARPIECE to Copy.routeEarpiece[lang]
        if (CallManager.supported(CallAudioState.ROUTE_SPEAKER)) options += CallAudioState.ROUTE_SPEAKER to Copy.speaker[lang]
        if (CallManager.supported(CallAudioState.ROUTE_BLUETOOTH)) options += CallAudioState.ROUTE_BLUETOOTH to Copy.routeBluetooth[lang]
        if (CallManager.supported(CallAudioState.ROUTE_WIRED_HEADSET)) options += CallAudioState.ROUTE_WIRED_HEADSET to Copy.routeWired[lang]
        android.app.AlertDialog.Builder(this).setTitle(Copy.audioRoute[lang])
            .setItems(options.map { it.second }.toTypedArray()) { _, i -> CallManager.setRoute(options[i].first) }.show()
    }

    private fun waitingCard(w: CallManager.Info) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(0x26FFFFFF, dpf(20f), dp(1), 0x55FFFFFF)
        setPadding(dp(16), dp(14), dp(16), dp(14))
        addView(text(Copy.secondCall[lang], 18f, 0xFFDBE7FF.toInt(), bold = true))
        addView(text((w.name ?: prettyNumber(w.number)) + if (w.unknown) "  ·  ⚠ " + Copy.unknown[lang] else "", 22f, K.WHITE, bold = true))
        val row = LinearLayout(context).apply { weightSum = 2f }
        row.addView(pill(Copy.decline[lang], Pill.DANGER) { CallManager.decline(w) }, lp(0, -2, weight = 1f).apply { marginEnd = dp(6) })
        row.addView(pill(Copy.answerHold[lang], Pill.GO) { CallManager.answer(w) }, lp(0, -2, weight = 1f).apply { marginStart = dp(6) })
        addView(row, lp(top = dp(10)))
    }

    private fun dtmfPad(): View {
        val g = GridLayout(this).apply { columnCount = 3 }
        for (k in listOf('1', '2', '3', '4', '5', '6', '7', '8', '9', '*', '0', '#')) {
            g.addView(text(k.toString(), 30f, K.WHITE, bold = true, center = true).apply {
                gravity = Gravity.CENTER; background = oval(0x26FFFFFF); isClickable = true; isFocusable = true
                contentDescription = k.toString()
                setOnClickListener { dtmfShown += k; if (!demo) CallManager.primary()?.let { CallManager.dtmf(it, k) }; refresh() }
            }, GridLayout.LayoutParams().apply { width = dp(68); height = dp(68); setMargins(dp(8), dp(6), dp(8), dp(6)) })
        }
        return g
    }

    // ---------- Listen ----------

    private fun listenPanel(): View {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL
            background = rounded(0x1AFFFFFF, dpf(24f), dp(1), 0x33FFFFFF)
            setPadding(dp(16), dp(14), dp(16), dp(16))
        }
        val running = engine?.running == true
        if (!running && finals.isEmpty() && !blocked) {
            panel.addView(text(Copy.listenHint[lang], 18f, 0xFFDBE7FF.toInt(), center = true))
            panel.addView(pill("🎙  " + Copy.listen[lang], Pill.PRIMARY) { toggleListen() }, lp(top = dp(12)))
            orb = null; listenState = null; listenText = null
            return panel
        }
        val o = orb ?: OrbView(this).also { orb = it }
        (o.parent as? ViewGroup)?.removeView(o)
        o.mood = moodNow()
        panel.addView(o, lp(dp(130), dp(130)))
        val st = text(stateLine(), 20f, K.WHITE, bold = true, center = true).apply { accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_ASSERTIVE }
        listenState = st
        panel.addView(st, lp(top = dp(6)))
        val tx = text(liveText(), 17f, 0xFFDBE7FF.toInt(), center = true).apply { maxLines = 3 }
        listenText = tx
        panel.addView(tx, lp(top = dp(4)))
        // The phone gave Kavach silence: the call helper (accessibility) is what lets Android share the mic.
        if (blocked && finals.isEmpty() && KavachHelperService.canOffer(this))
            panel.addView(pill("🛡  " + Copy.helperOpen[lang], Pill.PRIMARY) { KavachHelperService.openSettings(this) }, lp(top = dp(10)))
        return panel
    }

    private fun moodNow(): OrbView.Mood = when {
        alarm != null -> OrbView.Mood.SCAM
        engine?.running != true -> OrbView.Mood.IDLE
        latest()?.verdict == ScamRules.Verdict.BE_CAREFUL && latest()?.rule != ScamRules.UNSURE -> OrbView.Mood.CAREFUL
        else -> OrbView.Mood.LISTENING
    }

    private fun stateLine(): String = when {
        alarm != null -> "⚠ " + Copy.scamHeard[lang]
        blocked && finals.isEmpty() -> KavachHelperService.blockedLine(this, lang)
        engine?.running != true -> Copy.listen[lang]
        moodNow() == OrbView.Mood.CAREFUL -> Copy.listenCareful[lang]
        finals.isEmpty() && partial.isBlank() -> Copy.listening[lang]
        else -> Copy.listenSafeSoFar[lang]
    }

    private fun liveText(): String = (finals.takeLast(2).joinToString(" ") { it.second } + " " + partial).trim().takeLast(160)

    private fun windowText(): String {
        val cutoff = System.currentTimeMillis() - 30_000
        while (finals.size > 0 && finals.first().first < cutoff && finals.size > 4) finals.removeFirst()
        return (finals.filter { it.first >= cutoff }.joinToString(" ") { it.second } + " " + partial).trim()
    }

    private fun latest(): ScamRules.Judgement? = windowText().takeIf { it.isNotBlank() }?.let { Kavach.rules(this).judge(it) }

    private fun toggleListen() {
        autoListenDone = true
        if (engine?.running == true) { engine?.stop(); refresh(); return }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 5); return
        }
        // Speaker on, so the phone's microphone can hear the caller.
        if (!demo && !earReady && CallManager.route() != CallAudioState.ROUTE_SPEAKER) CallManager.setRoute(CallAudioState.ROUTE_SPEAKER)
        blocked = false
        AfterCall.listenedAt = if (demo) 0L else CallManager.primary()?.addedAt ?: 0L
        engine = ListenEngine(this, this, phoneCall = !demo && earReady).also { it.start(speechTag()) }
        refresh()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 5 && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) toggleListen()
    }

    private fun speechTag() = when (Prefs.callerLang(this)) { "hi" -> "hi-IN"; "en" -> "en-IN"; else -> "te-IN" }

    override fun onLevel(level01: Float) { orb?.level = level01 }

    override fun onPartial(text: String) { partial = text; blocked = false; judgeNow(); updateListenViews() }

    override fun onFinal(text: String) {
        partial = ""
        blocked = false
        finals.addLast(System.currentTimeMillis() to text)
        Store.appendTranscript(this, callStart, speechTag(), text)
        judgeNow()
        updateListenViews()
    }

    /** A Live Caption line: a line that grows in place replaces the previous one, so "Heard" shows it once. */
    private fun onCaption(line: String, grows: Boolean) {
        if (grows && finals.isNotEmpty()) finals.removeLast()
        finals.addLast(System.currentTimeMillis() to line)
        if (line.trimEnd().lastOrNull() in setOf('.', '?', '!')) Store.appendTranscript(this, callStart, speechTag(), line)
        blocked = false
        judgeNow()
        updateListenViews()
    }

    override fun onBlocked() { blocked = true; refresh() }
    override fun onUnavailable() { blocked = true; listenState?.text = Copy.listenNoRecognizer[lang]; refresh() }

    private fun updateListenViews() {
        orb?.mood = moodNow()
        listenState?.text = stateLine()
        listenText?.text = liveText()
    }

    /** On the first hard scam pattern: full-screen alarm, loud spoken warning, strong vibration. */
    private fun judgeNow() {
        if (alarmShown) return
        val j = latest() ?: return
        if (j.verdict != ScamRules.Verdict.SCAM) return
        alarm = j
        alarmShown = true
        engine?.stop()   // never let Kavach hear its own warning
        refresh()
        val rules = Kavach.rules(this)
        speak(Copy.hangUpNow[lang] + " " + rules.reason(j.rule, lang))
        CallManager.safe("vibrate") {
            getSystemService(Vibrator::class.java)?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 400, 200, 400, 200, 700), -1))
        }
    }

    private fun speak(s: String) = CallManager.safe("tts") {
        val t = tts ?: return@safe
        t.language = when (lang) { "hi" -> Locale("hi", "IN"); "en" -> Locale("en", "IN"); else -> Locale("te", "IN") }
        t.setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build())
        t.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String?) { }
            override fun onDone(id: String?) { }
            @Deprecated("old API") override fun onError(id: String?) { }
        })
        t.speak(s, TextToSpeech.QUEUE_FLUSH, null, "alarm")
    }

    private fun alarmView(): View {
        val j = alarm
        val rules = Kavach.rules(this)
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(0xFFD92D20.toInt(), 0xFF7A1209.toInt()))
            setPadding(dp(24), dp(48), dp(24), dp(32))
            isClickable = true
            contentDescription = Copy.hangUpNow[lang]
        }
        col.addView(text("⚠", 64f, K.WHITE, center = true))
        col.addView(heading(Copy.hangUpNow[lang], 40f, K.WHITE).apply { gravity = Gravity.CENTER })
        val opened = moneyApp
        if (opened != null) {
            col.addView(text(Copy.moneyAlarm[lang].format(MoneyAppWatch.nameOf(opened)), 26f, K.WHITE, bold = true, center = true), lp(top = dp(14)))
            col.addView(text(Copy.moneyAction[lang], 20f, 0xFFFFE4E1.toInt(), center = true), lp(top = dp(10)))
        } else if (j != null) {
            col.addView(text(rules.reason(j.rule, lang), 22f, K.WHITE, center = true), lp(top = dp(14)))
            if (j.words.isNotEmpty()) col.addView(text("“" + j.words.take(4).joinToString(", ") + "”", 20f, 0xFFFFE4E1.toInt(), bold = true, center = true), lp(top = dp(10)))
            col.addView(text(rules.action(j.rule, lang), 19f, 0xFFFFE4E1.toInt(), center = true), lp(top = dp(10)))
        }
        col.addView(View(this), lp(h = 0, weight = 1f))
        col.addView(roundAction(R.drawable.ic_call_end, Copy.endCallNow[lang], K.WHITE, size = 96, fg = K.RED) { onEnd() }, lp(w = -2, top = dp(18)))
        col.addView(pill(Copy.keepTalking[lang], Pill.GHOST_DARK) {
            val backToApp = moneyApp != null
            alarmShown = false; moneyApp = null; MoneyAppWatch.dismiss(); tts?.stop(); refresh()
            // The bank-app alarm came up over the app being opened: go back to that app, not to the call screen.
            if (backToApp) moveTaskToBack(true)
        }, lp(top = dp(18)))
        return col
    }

    // ---------- actions ----------

    private fun onAnswer() {
        if (demo) { demoState = Call.STATE_ACTIVE; demoSince = System.currentTimeMillis(); MoneyAppWatch.start(this); refresh(); return }
        CallManager.primary()?.let { CallManager.answer(it) }
    }

    private fun onDecline() {
        if (demo) { demo = false; finish(); return }
        CallManager.primary()?.let { CallManager.decline(it) }
    }

    private fun onEnd() {
        tts?.stop()
        MoneyAppWatch.dismiss()
        if (demo) { demoState = Call.STATE_DISCONNECTED; refresh(); return }
        CallManager.primary()?.let { CallManager.end(it) }
    }

    private fun refreshSoon() = main.postDelayed({ refresh() }, 250)

    companion object {
        const val ACTION_ANSWER = "app.awaazkavach.ANSWER"
        const val EXTRA_DEMO = "demo"
    }
}
