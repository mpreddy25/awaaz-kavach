package app.awaazkavach.companion

import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import android.util.Log

/**
 * Turns Google Live Caption on only for calls that need it (helper edition), and back off after.
 *
 * The owner did not want captions on screen all the time. Live Caption's on/off switch is the
 * secure setting "odi_captions_enabled" (the same one its volume-panel button flips). An app may
 * change it only with WRITE_SECURE_SETTINGS, which Android never grants on its own: it is given
 * over USB with `adb shell pm grant app.awaazkavach.companion android.permission.WRITE_SECURE_SETTINGS`,
 * the same way the helper edition is installed. Without it, nothing happens.
 */
object CaptionSwitch {
    private const val KEY = "odi_captions_enabled"
    private const val TAG = "KavachCaptions"
    @Volatile private var turnedOn = false

    fun canSwitch(ctx: Context) = BuildConfig.HELPER &&
        ctx.checkSelfPermission("android.permission.WRITE_SECURE_SETTINGS") == PackageManager.PERMISSION_GRANTED

    /** A call from a number not in contacts: switch captions on, if they are off. */
    fun onCallStarts(ctx: Context, unknown: Boolean) = CallManager.safe("captions-on") {
        if (!unknown || !canSwitch(ctx)) return@safe
        val on = Settings.Secure.getInt(ctx.contentResolver, KEY, 0) == 1
        if (!on) { Settings.Secure.putInt(ctx.contentResolver, KEY, 1); turnedOn = true }
        Log.i(TAG, "unknown caller: captions were ${if (on) "already on" else "off, turned on"}")
    }

    /** All calls ended: switch captions back off, only if Kavach turned them on. */
    fun onAllCallsEnded(ctx: Context) = CallManager.safe("captions-off") {
        if (!turnedOn) return@safe
        turnedOn = false
        Settings.Secure.putInt(ctx.contentResolver, KEY, 0)
        Log.i(TAG, "calls ended: captions turned off again")
    }
}
