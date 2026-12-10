package app.awaazkavach.companion

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout

/**
 * A WhatsApp call in progress, as the call helper sees it: Kavach's card on top of WhatsApp's
 * call screen (who is calling, any warning signs, Listen), and the "Was that call suspicious?"
 * question once the call ends. WhatsApp keeps its own call screen and buttons; Kavach only adds
 * this card, which the elder can close.
 */
object WhatsAppWatch {
    private const val POLL_MS = 1500L
    private const val RING_TIMEOUT_MS = 60_000L

    private val main = Handler(Looper.getMainLooper())
    private var ctx: Context? = null
    private var caller: WhatsAppCalls.Caller? = null
    private var card: View? = null
    private var since = 0L
    private var talked = false        // Android went into call mode: the call was answered
    private var closed = false        // the elder closed the card for this call
    @Volatile var listened = false
    @Volatile var heard = ""

    val current get() = caller

    fun onCall(c: Context, who: WhatsAppCalls.Caller) {
        if (caller?.display == who.display && caller?.number == who.number) { if (!closed && !ListenActivity.open) show(); return }
        stop()
        ctx = c; caller = who; since = System.currentTimeMillis()
        talked = false; closed = false; listened = false; heard = ""
        show()
        main.postDelayed(poll, POLL_MS)
    }

    /** Called when Listen opens (the card steps aside) and closes (it comes back if the call is on). */
    fun listenOpened() { listened = true; hide() }
    fun listenClosed() { if (caller != null && !closed) show() }

    private val poll = object : Runnable {
        override fun run() {
            val c = ctx ?: return
            val mode = c.getSystemService(AudioManager::class.java)?.mode ?: AudioManager.MODE_NORMAL
            val inCall = mode == AudioManager.MODE_IN_COMMUNICATION || mode == AudioManager.MODE_IN_CALL
            if (inCall) talked = true
            val over = (talked && !inCall) || (!talked && System.currentTimeMillis() - since > RING_TIMEOUT_MS)
            if (over) ended() else main.postDelayed(this, POLL_MS)
        }
    }

    private fun ended() {
        val c = ctx; val who = caller
        val ask = talked && who != null && (who.unknown || listened)
        val text = heard
        ListenActivity.closeAll()
        stop()
        if (ask && c != null && who != null) askAfter(c, who, text)
    }

    fun stop() {
        main.removeCallbacks(poll)
        hide()
        caller = null
    }

    // ---------- the card on top of WhatsApp ----------

    private fun show() {
        val c = ctx ?: return
        val who = caller ?: return
        if (card != null) return
        val v = cardView(c, who)
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply { gravity = Gravity.TOP; y = c.dp(40) }
        try { c.getSystemService(WindowManager::class.java).addView(v, lp); card = v; v.popIn() }
        catch (e: Exception) { card = null }
    }

    private fun hide() {
        val v = card ?: return
        card = null
        CallManager.safe("overlay") { (v.context.getSystemService(WindowManager::class.java)).removeView(v) }
    }

    private fun cardView(c: Context, who: WhatsAppCalls.Caller): View {
        val lang = Prefs.lang(c)
        val signs = Shield.signals(c, who.number)
        val danger = who.unknown || signs.any { it.level == Shield.Level.DANGER }
        val box = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(if (danger) 0xF27A1209.toInt() else 0xF20E2550.toInt(), c.dpf(22f), c.dp(2), if (danger) 0xCCFF6B5E.toInt() else 0x55FFFFFF)
            setPadding(c.dp(16), c.dp(12), c.dp(10), c.dp(14))
            elevation = c.dpf(8f)
        }
        val head = LinearLayout(c).apply { gravity = Gravity.CENTER_VERTICAL }
        head.addView(c.icon(R.drawable.ic_shield, 0xFFB9D0FF.toInt(), 20))
        head.addView(c.text("  Awaaz Kavach · " + Copy.waTitle[lang], 15f, 0xFFDBE7FF.toInt(), bold = true), lp(0, -2, weight = 1f))
        head.addView(c.text("✕", 22f, K.WHITE, bold = true).apply {
            gravity = Gravity.CENTER; contentDescription = Copy.close[lang]; isClickable = true; isFocusable = true
            setOnClickListener { closed = true; hide() }
        }, LinearLayout.LayoutParams(c.dp(48), c.dp(48)))
        box.addView(head)
        box.addView(c.text(who.display, 24f, K.WHITE, bold = true).apply { maxLines = 1 })
        signs.firstOrNull()?.let { box.addView(c.signalBadge(it, lang, dark = true), lp(top = c.dp(6))) }
        box.addView(c.text((if (who.unknown) "⚠ " + Copy.waUnknown[lang] else Copy.waKnown[lang]), 18f, 0xFFFFE4E1.toInt()), lp(top = c.dp(6)))
        box.addView(c.pill("🎙  " + Copy.listen[lang], Pill.PRIMARY) {
            if (!KavachHelperService.isOn(c)) KavachHelperService.openSettings(c)
            c.startActivity(Intent(c, ListenActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                .putExtra(ListenActivity.EXTRA_WHO, who.display))
        }, lp(top = c.dp(10)).apply { marginEnd = c.dp(6) })
        return FrameLayout(c).apply { setPadding(c.dp(10), 0, c.dp(10), 0); addView(box) }
    }

    // ---------- after the call ----------

    private fun askAfter(c: Context, who: WhatsAppCalls.Caller, text: String) = CallManager.safe("waAfter") {
        val lang = Prefs.lang(c)
        val open = PendingIntent.getActivity(c, 41, Intent(c, AfterCallActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            .putExtra(AfterCallActivity.EXTRA_NUMBER, who.number.orEmpty())
            .putExtra(AfterCallActivity.EXTRA_NAME, if (who.number == null || !who.unknown) who.display else null)
            .putExtra(AfterCallActivity.EXTRA_HEARD, text),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val nm = c.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("after_call", Copy.channelAfter[lang], NotificationManager.IMPORTANCE_HIGH))
        nm.notify(Notifier.ID_AFTER, Notification.Builder(c, "after_call")
            .setSmallIcon(R.drawable.ic_notify).setColor(K.BLUE)
            .setContentTitle(Copy.waAfter[lang]).setContentText(who.display + " · " + Copy.reportTitle[lang])
            .setContentIntent(open).setAutoCancel(true).setTimeoutAfter(6 * 60 * 60 * 1000L).build())
    }
}
