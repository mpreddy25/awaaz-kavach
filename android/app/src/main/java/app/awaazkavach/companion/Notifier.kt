package app.awaazkavach.companion

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri

/** The two notifications: the warning as an unknown call rings, and the question after it ends. */
object Notifier {
    private const val CH_WARNING = "warning"
    private const val CH_AFTER = "after_call"
    private const val CH_MISSED = "missed"
    const val ID_WARNING = 1
    const val ID_AFTER = 2
    const val ID_MISSED = 3
    private const val RED = 0xFFB42318.toInt()
    private const val BLUE = 0xFF0B3D91.toInt()

    private fun nm(ctx: Context) = ctx.getSystemService(NotificationManager::class.java)

    /** High importance so both pop up as heads-up notifications. Names follow the elder's language. */
    fun ensureChannels(ctx: Context) {
        val lang = Prefs.lang(ctx)
        nm(ctx).createNotificationChannel(
            NotificationChannel(CH_WARNING, Copy.channelWarning[lang], NotificationManager.IMPORTANCE_HIGH).apply {
                enableLights(true); lightColor = Color.RED; enableVibration(true)
            })
        nm(ctx).createNotificationChannel(
            NotificationChannel(CH_AFTER, Copy.channelAfter[lang], NotificationManager.IMPORTANCE_HIGH))
        nm(ctx).createNotificationChannel(
            NotificationChannel(CH_MISSED, Copy.missedCall[lang], NotificationManager.IMPORTANCE_DEFAULT))
    }

    /** A plain missed-call notification: the only call notification Kavach leaves in the shade. */
    fun showMissed(ctx: Context, name: String?, number: String) {
        if (!nm(ctx).areNotificationsEnabled()) return
        ensureChannels(ctx)
        val lang = Prefs.lang(ctx)
        val who = name ?: prettyNumber(number).ifEmpty { Copy.hidden[lang] }
        val n = Notification.Builder(ctx, CH_MISSED)
            .setSmallIcon(R.drawable.ic_notify)
            .setColor(BLUE)
            .setContentTitle(Copy.missedCall[lang])
            .setContentText(who)
            .setCategory(Notification.CATEGORY_MISSED_CALL)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setContentIntent(openApp(ctx))
            .setAutoCancel(true)
            .build()
        nm(ctx).notify(ID_MISSED, n)
    }

    fun showWarning(ctx: Context) {
        if (!nm(ctx).areNotificationsEnabled()) return
        ensureChannels(ctx)
        val lang = Prefs.lang(ctx)
        val body = Copy.warningBody[lang]
        val n = Notification.Builder(ctx, CH_WARNING)
            .setSmallIcon(R.drawable.ic_notify)
            .setColor(RED)
            .setContentTitle("⚠ " + Copy.warningTitle[lang])
            .setContentText(body)
            .setStyle(Notification.BigTextStyle().bigText(body))
            .setCategory(Notification.CATEGORY_STATUS)
            .setVisibility(Notification.VISIBILITY_PUBLIC)  // readable on the lock screen: it holds no private data
            .setContentIntent(openApp(ctx))
            .addAction(Notification.Action.Builder(null, Copy.call1930[lang], dial1930(ctx)).build())
            .setAutoCancel(true)
            .setTimeoutAfter(30 * 60 * 1000L)
            .build()
        nm(ctx).notify(ID_WARNING, n)
    }

    fun showAfterCall(ctx: Context) {
        if (!nm(ctx).areNotificationsEnabled()) return
        ensureChannels(ctx)
        val lang = Prefs.lang(ctx)
        val body = Copy.afterBody[lang]
        val check = openWebCheck(ctx)
        val n = Notification.Builder(ctx, CH_AFTER)
            .setSmallIcon(R.drawable.ic_notify)
            .setColor(BLUE)
            .setContentTitle(Copy.afterTitle[lang])
            .setContentText(body)
            .setStyle(Notification.BigTextStyle().bigText(body))
            .setCategory(Notification.CATEGORY_REMINDER)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setContentIntent(check)
            .addAction(Notification.Action.Builder(null, Copy.tellKavach[lang], check).build())
            .addAction(Notification.Action.Builder(null, Copy.call1930[lang], dial1930(ctx)).build())
            .setAutoCancel(true)
            .setTimeoutAfter(6 * 60 * 60 * 1000L)
            .build()
        nm(ctx).notify(ID_AFTER, n)
    }

    fun cancelWarning(ctx: Context) = nm(ctx).cancel(ID_WARNING)
    fun cancelAfter(ctx: Context) = nm(ctx).cancel(ID_AFTER)

    private const val FLAGS = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT

    private fun openApp(ctx: Context) = PendingIntent.getActivity(
        ctx, 10, Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), FLAGS)

    /** Opens the dialer with 1930 filled in. The elder presses call; the app never dials by itself. */
    private fun dial1930(ctx: Context) = PendingIntent.getActivity(
        ctx, 11, Intent(Intent.ACTION_DIAL, Uri.parse("tel:1930")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), FLAGS)

    /** The check, inside Kavach (the web app in the Kavach tab), in the elder's language. */
    private fun openWebCheck(ctx: Context) = PendingIntent.getActivity(
        ctx, 12, Intent(ctx, MainActivity::class.java).putExtra(MainActivity.EXTRA_TAB, MainActivity.TAB_KAVACH)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP), FLAGS)
}
