package app.awaazkavach.companion

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.InCallService

/**
 * Bound by Android while Kavach is the default phone app and any call exists. It hands calls to
 * CallManager and brings up Kavach's call screen. The phone's ringtone and vibration stay with
 * Android (we do not declare IN_CALL_SERVICE_RINGING). A crash in Kavach's screen does not end a
 * call: calls belong to the telephony service.
 */
class KavachInCallService : InCallService() {

    private val moneyWatch: () -> Unit = { MoneyAppWatch.onCalls(this) }
    // Once a ringing call is answered (or gone), drop the call notification: Kavach shows its own screen.
    private val notifSync: () -> Unit = { if (CallManager.calls.none { it.call.st == Call.STATE_RINGING }) cancelCallNotification(this) }

    override fun onCreate() { super.onCreate(); CallManager.service = this; CallManager.addListener(moneyWatch); CallManager.addListener(notifSync) }
    override fun onDestroy() { CallManager.removeListener(moneyWatch); CallManager.removeListener(notifSync); MoneyAppWatch.stop(); CallManager.service = null; cancelCallNotification(this); super.onDestroy() }

    override fun onCallAdded(call: Call) {
        CallManager.onAdded(this, call)
        CallManager.calls.lastOrNull()?.let { CaptionSwitch.onCallStarts(this, it.unknown) }
        showCallScreen(this, ringing = call.st == Call.STATE_RINGING)
    }

    override fun onCallRemoved(call: Call) {
        val info = CallManager.onRemoved(call)
        if (CallManager.calls.isEmpty()) CaptionSwitch.onAllCallsEnded(this)
        if (CallManager.calls.isEmpty()) cancelCallNotification(this) else showCallScreen(this, ringing = false, bringToFront = false)
        if (info != null) {
            AfterCall.onCallEnded(this, info)
            // The only call notification we leave behind: a missed incoming call the elder did not decline.
            if (info.incoming && info.answeredAt == 0L && !info.userDeclined && !info.emergency && !Shield.isBlocked(this, info.number))
                Notifier.showMissed(this, info.name, info.number)
        }
    }

    override fun onCallAudioStateChanged(audioState: CallAudioState?) = CallManager.onAudio(audioState)

    companion object {
        private const val CHANNEL = "calls"
        private const val ID = 20

        /**
         * A full-screen notification opens the call screen even on a locked phone (allowed for the
         * default phone app); when the phone is in use it shows as a heads-up with Answer/Decline.
         */
        fun showCallScreen(ctx: Context, ringing: Boolean, bringToFront: Boolean = true) = CallManager.safe("notify") {
            val nm = ctx.getSystemService(NotificationManager::class.java)
            val lang = Prefs.lang(ctx)
            nm.createNotificationChannel(NotificationChannel(CHANNEL, Copy.channelCalls[lang],
                NotificationManager.IMPORTANCE_HIGH).apply { setSound(null, null) })
            val open = PendingIntent.getActivity(ctx, 30, Intent(ctx, CallActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
            val info = CallManager.primary()
            val who = info?.name ?: prettyNumber(info?.number).ifEmpty { Copy.hidden[lang] }
            val b = Notification.Builder(ctx, CHANNEL)
                .setSmallIcon(R.drawable.ic_call)
                .setColor(if (info?.unknown == true) K.RED else K.BLUE)
                .setContentTitle(if (ringing) Copy.incomingCall[lang] else who)
                .setContentText(if (ringing) (if (info?.unknown == true) "⚠ ${Copy.unknownBannerTitle[lang]} · $who" else who) else Copy.tabKavach[lang])
                .setCategory(Notification.CATEGORY_CALL)
                .setOngoing(true)
                .setContentIntent(open)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
            if (ringing) {
                b.setFullScreenIntent(open, true)
                b.addAction(Notification.Action.Builder(null, Copy.decline[lang], action(ctx, CallActionReceiver.DECLINE)).build())
                b.addAction(Notification.Action.Builder(null, Copy.answer[lang], PendingIntent.getActivity(ctx, 31,
                    Intent(ctx, CallActivity::class.java).setAction(CallActivity.ACTION_ANSWER).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)).build())
            } else {
                b.addAction(Notification.Action.Builder(null, Copy.end[lang], action(ctx, CallActionReceiver.END)).build())
            }
            if (ringing) nm.notify(ID, b.build()) else nm.cancel(ID)
            if (bringToFront) try {
                ctx.startActivity(Intent(ctx, CallActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP))
            } catch (e: Exception) { /* background start refused: the full-screen notification does it */ }
        }

        fun cancelCallNotification(ctx: Context) = CallManager.safe("cancel") {
            ctx.getSystemService(NotificationManager::class.java).cancel(ID)
        }

        private fun action(ctx: Context, what: String) = PendingIntent.getBroadcast(ctx, what.hashCode(),
            Intent(ctx, CallActionReceiver::class.java).setAction(what), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }
}

/** Answer / Decline / End from the notification. */
class CallActionReceiver : android.content.BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val i = CallManager.primary() ?: return
        when (intent.action) {
            DECLINE -> CallManager.decline(i)
            END -> CallManager.end(i)
        }
    }

    companion object {
        const val DECLINE = "app.awaazkavach.DECLINE"
        const val END = "app.awaazkavach.END"
    }
}
