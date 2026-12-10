package app.awaazkavach.companion

import android.accessibilityservice.AccessibilityService
import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.util.Log
import android.view.accessibility.AccessibilityEvent

/**
 * "Kavach call helper", an accessibility service the elder turns on once. It does two things:
 *  1. Android lets an accessibility service's app use the microphone while a call is on, so with
 *     the helper on, Listen can hear the caller on speaker (phones otherwise give apps silence).
 *  2. It notices WhatsApp's own call notification (WhatsApp calls never reach a phone app) and
 *     shows Kavach's warning and Listen button on top of WhatsApp's call screen.
 * It receives only notification events from WhatsApp (see res/xml/kavach_helper.xml): never
 * messages, never other apps, and it records nothing.
 */
class KavachHelperService : AccessibilityService() {

    override fun onServiceConnected() { super.onServiceConnected(); running = true }

    override fun onUnbind(intent: Intent?): Boolean {
        running = false
        WhatsAppWatch.stop()
        return super.onUnbind(intent)
    }

    private var lastNotificationCall = 0L

    override fun onAccessibilityEvent(e: AccessibilityEvent?) = CallManager.safe("helper") {
        if (e == null) return@safe
        if (e.packageName?.toString() == LiveCaptions.PACKAGE) {
            // Only while Kavach's call screen is open; read just the caption box, nothing else.
            // Debug test switch: files/caption_test makes the helper read captions and try the cover
            // outside a call too (for a media-captions test over USB).
            val test = BuildConfig.DEBUG && java.io.File(filesDir, "caption_test").exists()
            if (LiveCaptions.listener != null || test) {
                LiveCaptions.read(windows.mapNotNull { it.root } + listOfNotNull(e.source))
                // Debug test switch: files/no_cover leaves Live Caption's box visible.
                CaptionCover.update(this, enabled = !(BuildConfig.DEBUG && java.io.File(filesDir, "no_cover").exists()))
            }
            return@safe
        }
        if (e.packageName?.toString() !in WhatsAppCalls.packages) return@safe
        when (e.eventType) {
            AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED -> onNotification(e)
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> onScreen(e)
        }
    }

    private fun onNotification(e: AccessibilityEvent) {
        val n = e.parcelableData as? Notification
        Log.i(TAG, "WhatsApp notification: category=${n?.category}")   // never the text
        if (n == null || n.category != Notification.CATEGORY_CALL) return
        lastNotificationCall = System.currentTimeMillis()
        val caller = WhatsAppCalls.caller(n.extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()) ?: return
        // A number WhatsApp shows may still be saved on this phone under a name.
        val saved = caller.number?.let { PhoneData.nameFor(this, it) }
        Log.i(TAG, "WhatsApp call: unknown=${caller.unknown} saved=${saved != null}")
        // Only unknown callers get Kavach's card: a saved contact's WhatsApp call is left alone.
        if (!caller.unknown || saved != null) return
        WhatsAppWatch.onCall(this, caller)
    }

    /**
     * Backup: on some phones the call notification sends no accessibility event. WhatsApp's own call
     * screen still opens, so show the card then. The caller is not known here, so the card does
     * not say "not in your contacts".
     */
    private fun onScreen(e: AccessibilityEvent) {
        val cls = e.className?.toString().orEmpty()
        Log.i(TAG, "WhatsApp screen: $cls")
        if (!WhatsAppCalls.isCallScreen(cls)) return
        if (System.currentTimeMillis() - lastNotificationCall < 10_000) return
        WhatsAppWatch.onCall(this, WhatsAppCalls.Caller(Copy.waTitle[Prefs.lang(this)], null, unknown = false))
    }

    override fun onInterrupt() { }

    companion object {
        const val TAG = "KavachHelper"
        @Volatile var running = false
            private set

        /**
         * The helper ships only in the "helper" build. The website build leaves it out, because
         * Play Protect blocks installing a downloaded app that declares an accessibility service.
         */
        val available: Boolean get() = BuildConfig.HELPER

        /**
         * True only while the helper is really running. Turned on in settings is not enough: when
         * the app is swiped away from Recents, HyperOS kills it, and Android then keeps the helper
         * stopped ("crashed") until it is turned off and on again. Android only shares the mic
         * during a call with a helper that is running.
         */
        fun isOn(ctx: Context): Boolean = available && running

        /** Turned on in Android's accessibility settings (it may still be stopped). */
        fun isEnabled(ctx: Context): Boolean {
            if (!available) return false
            val me = ComponentName(ctx, KavachHelperService::class.java).flattenToString()
            val list = Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
            return list.split(':').any { it.equals(me, ignoreCase = true) }
        }

        /** Turned on in settings, but Android stopped it (the app was closed from Recents). */
        fun isStopped(ctx: Context) = isEnabled(ctx) && !isOn(ctx)

        /** Offer "Open settings" only when this build has a helper to turn on. */
        fun canOffer(ctx: Context) = available && !isOn(ctx)

        /** What to say when the phone gave Kavach silence during a call. */
        fun blockedLine(ctx: Context, lang: String): String = when {
            !available -> Copy.listenBlocked[lang]
            isOn(ctx) -> Copy.helperOnButBlocked[lang]
            isEnabled(ctx) -> Copy.helperStopped[lang]
            else -> Copy.helperNeeded[lang]
        }

        /** Android's accessibility settings, where the elder finds "Awaaz Kavach" under downloaded apps. */
        fun openSettings(ctx: Context) = CallManager.safe("a11y") {
            ctx.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
}
