package app.awaazkavach.companion

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.PhoneStateListener
import android.telephony.TelephonyCallback
import android.telephony.TelephonyManager

/**
 * Notices when a warned call ends, then asks "Was that call suspicious?".
 * Two signals, whichever comes first (the shared flag makes it fire once):
 *  - a call-state listener registered while the process is alive (Android 12+: TelephonyCallback);
 *  - the PHONE_STATE broadcast (CallEndReceiver), which also reaches a restarted process.
 * Both need READ_PHONE_STATE. Without it there is no after-call prompt; the warning still works,
 * and the main screen's "Check what happened" button is always there.
 * A call that was never answered gets no prompt: there was no conversation to check.
 */
object CallTracker {
    private const val MAX_CALL_MS = 3 * 60 * 60 * 1000L  // ignore a stale flag from a call long ago
    private var callback: Any? = null

    private fun canReadState(ctx: Context) =
        ctx.checkSelfPermission(Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED

    fun onWarned(ctx: Context) {
        val app = ctx.applicationContext
        Prefs.markWarned(app, System.currentTimeMillis())
        if (canReadState(app)) listen(app)
    }

    @Synchronized
    fun onState(ctx: Context, state: Int) {
        val app = ctx.applicationContext
        val at = Prefs.warnedAt(app)
        if (at == 0L) return
        when (state) {
            TelephonyManager.CALL_STATE_OFFHOOK -> Prefs.markAnswered(app)
            TelephonyManager.CALL_STATE_IDLE -> {
                val answered = Prefs.answered(app)
                val fresh = System.currentTimeMillis() - at < MAX_CALL_MS
                Prefs.clearCall(app)
                stopListening(app)
                Notifier.cancelWarning(app)
                if (answered && fresh) Notifier.showAfterCall(app)
            }
        }
    }

    @Suppress("DEPRECATION", "MissingPermission")
    private fun listen(app: Context) {
        if (callback != null) return
        val tm = app.getSystemService(TelephonyManager::class.java) ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val cb = object : TelephonyCallback(), TelephonyCallback.CallStateListener {
                    override fun onCallStateChanged(state: Int) = onState(app, state)
                }
                tm.registerTelephonyCallback(app.mainExecutor, cb)
                callback = cb
            } else {
                val l = object : PhoneStateListener() {
                    override fun onCallStateChanged(state: Int, phoneNumber: String?) = onState(app, state)
                }
                tm.listen(l, PhoneStateListener.LISTEN_CALL_STATE)
                callback = l
            }
        } catch (e: SecurityException) {
            callback = null  // permission taken away: the broadcast path still works if it can
        }
    }

    @Suppress("DEPRECATION")
    private fun stopListening(app: Context) {
        val tm = app.getSystemService(TelephonyManager::class.java) ?: return
        val cb = callback ?: return
        // Check the version before naming TelephonyCallback: the class does not exist on Android 10 and 11.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) tm.unregisterTelephonyCallback(cb as TelephonyCallback)
        else tm.listen(cb as PhoneStateListener, PhoneStateListener.LISTEN_NONE)
        callback = null
    }
}

/** The system's phone-state broadcast. Reads only the state, never the number. */
class CallEndReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action != TelephonyManager.ACTION_PHONE_STATE_CHANGED) return
        val state = when (intent.getStringExtra(TelephonyManager.EXTRA_STATE)) {
            TelephonyManager.EXTRA_STATE_OFFHOOK -> TelephonyManager.CALL_STATE_OFFHOOK
            TelephonyManager.EXTRA_STATE_IDLE -> TelephonyManager.CALL_STATE_IDLE
            else -> return
        }
        CallTracker.onState(ctx, state)
    }
}
