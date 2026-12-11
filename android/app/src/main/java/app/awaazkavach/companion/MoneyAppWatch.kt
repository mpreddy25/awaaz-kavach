package app.awaazkavach.companion

import android.app.AppOpsManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.telecom.Call
import android.util.Log
import java.util.Locale

/**
 * Warns when a bank, UPI or screen-sharing app is opened during a call with an unsaved number. It
 * needs no words, so it works in every language and with no internet.
 * Android's "Usage access" tells Kavach which app came to the front. Kavach asks only while such a
 * call is connected, looks only for the apps in MoneyApps, and keeps and sends nothing.
 */
object MoneyAppWatch {
    private const val TAG = "KavachMoney"
    private const val CHANNEL = "money_alarm"
    private const val ID = 25
    private const val EVERY_MS = 1000L

    private val main = Handler(Looper.getMainLooper())
    private var app: Context? = null
    private var since = 0L
    private val warned = mutableSetOf<String>()
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var toSay: String? = null

    /** The app being warned about now (package name), shown by CallActivity; null when none. */
    var alert: String? = null
        private set

    fun nameOf(pkg: String) = MoneyApps.names[pkg] ?: pkg

    @Suppress("DEPRECATION")
    fun isOn(ctx: Context): Boolean = try {
        ctx.getSystemService(AppOpsManager::class.java)
            .checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), ctx.packageName) == AppOpsManager.MODE_ALLOWED
    } catch (e: Exception) { false }

    fun openSettings(ctx: Context) = CallManager.safe("usage") {
        try { ctx.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS, android.net.Uri.fromParts("package", ctx.packageName, null))) }
        catch (e: Exception) { ctx.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }
    }

    /** Called on every call change: watch only while a call with an unsaved number is connected. */
    fun onCalls(ctx: Context) {
        val risky = CallManager.calls.any {
            it.unknown && !it.emergency && !PhoneNumbers.is1600(it.number) &&
                (it.call.st == Call.STATE_ACTIVE || it.call.st == Call.STATE_HOLDING)
        }
        if (risky) start(ctx) else stop()
    }

    fun start(ctx: Context) {
        if (app != null) return
        if (!isOn(ctx)) { Log.i(TAG, "usage access is off"); return }
        val c = ctx.applicationContext
        app = c
        since = System.currentTimeMillis()
        warned.clear(); alert = null; ttsReady = false; toSay = null
        tts = TextToSpeech(c) { status -> ttsReady = status == TextToSpeech.SUCCESS; toSay?.let { speak(it) } }
        Log.i(TAG, "watching")
        main.post(look)
    }

    fun stop() {
        if (app == null) return
        main.removeCallbacks(look)
        cancelNotification()
        app = null; alert = null; toSay = null
        tts?.shutdown(); tts = null; ttsReady = false
        Log.i(TAG, "stopped")
    }

    /** The person tapped Continue or End: be quiet, and do not warn about this app again in this call. */
    fun dismiss() { alert = null; toSay = null; tts?.stop(); cancelNotification() }

    private val look = object : Runnable {
        override fun run() {
            val c = app ?: return
            CallManager.safe("look") {
                MoneyApps.firstRisky(opened(c), since, warned)?.let { raise(c, it) }
            }
            main.postDelayed(this, EVERY_MS)
        }
    }

    /** Apps that came to the front in the last 10 seconds (package, time). */
    private fun opened(c: Context): List<Pair<String, Long>> {
        val now = System.currentTimeMillis()
        val events = c.getSystemService(UsageStatsManager::class.java).queryEvents(maxOf(since, now - 10_000), now) ?: return emptyList()
        val out = mutableListOf<Pair<String, Long>>()
        val e = UsageEvents.Event()
        while (events.getNextEvent(e)) if (e.eventType == UsageEvents.Event.ACTIVITY_RESUMED) out += (e.packageName ?: continue) to e.timeStamp
        return out
    }

    private fun raise(c: Context, pkg: String) {
        warned += pkg
        alert = pkg
        Log.i(TAG, "alarm for $pkg")
        val lang = Prefs.lang(c)
        val line = Copy.moneyAlarm[lang].format(nameOf(pkg))
        speak(Copy.hangUpNow[lang] + " " + line)
        CallManager.safe("vibrate") {
            c.getSystemService(Vibrator::class.java)?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 400, 200, 400, 200, 700), -1))
        }
        val screen = Intent(c, CallActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        // The notification stays as a way back if the phone refuses to bring the red screen forward.
        CallManager.safe("notify") {
            val nm = c.getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(NotificationChannel(CHANNEL, Copy.moneyTitle[lang], NotificationManager.IMPORTANCE_HIGH).apply { setSound(null, null) })
            val open = PendingIntent.getActivity(c, 45, screen, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
            nm.notify(ID, Notification.Builder(c, CHANNEL).setSmallIcon(R.drawable.ic_notify).setColor(K.RED)
                .setContentTitle("⚠ " + Copy.hangUpNow[lang]).setContentText(line).setStyle(Notification.BigTextStyle().bigText(line))
                .setCategory(Notification.CATEGORY_ALARM).setVisibility(Notification.VISIBILITY_PUBLIC)
                .setContentIntent(open).setFullScreenIntent(open, true).setAutoCancel(true).build())
        }
        CallManager.safe("front") { c.startActivity(screen) }
    }

    private fun cancelNotification() = CallManager.safe("cancel") {
        app?.getSystemService(NotificationManager::class.java)?.cancel(ID)
    }

    private fun speak(s: String) = CallManager.safe("tts") {
        val t = tts
        if (t == null || !ttsReady) { toSay = s; return@safe }
        toSay = null
        val lang = app?.let { Prefs.lang(it) } ?: "te"
        t.language = when (lang) { "hi" -> Locale("hi", "IN"); "en" -> Locale("en", "IN"); else -> Locale("te", "IN") }
        t.setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build())
        t.speak(s, TextToSpeech.QUEUE_FLUSH, null, "money")
    }
}
