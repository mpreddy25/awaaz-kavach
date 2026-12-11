package app.awaazkavach.companion

import android.Manifest
import android.app.Activity
import android.app.Application
import android.content.Intent
import android.provider.CallLog
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * Opens every screen of the app, in each language, with and without permissions, the way the
 * elder would, so a crash on start or on a tab shows up here before it shows up on a phone.
 * Runs on the JVM (Robolectric); never shipped in the APK.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ScreensSmokeTest {
    private val app: Application get() = RuntimeEnvironment.getApplication()
    private val allPerms = arrayOf(
        Manifest.permission.READ_CONTACTS, Manifest.permission.READ_PHONE_STATE, Manifest.permission.CALL_PHONE,
        Manifest.permission.READ_CALL_LOG, Manifest.permission.RECORD_AUDIO, Manifest.permission.POST_NOTIFICATIONS,
    )

    init { Shield.allowNetwork = false }

    private fun <T : Activity> open(cls: Class<T>, intent: Intent = Intent(app, cls)) =
        Robolectric.buildActivity(cls, intent).setup().resume().pause().stop().destroy()

    private fun everyScreen() {
        for (tab in listOf(MainActivity.TAB_KEYPAD, MainActivity.TAB_RECENT, MainActivity.TAB_CONTACTS))
            open(MainActivity::class.java, Intent(app, MainActivity::class.java).putExtra(MainActivity.EXTRA_TAB, tab))
        open(MainActivity::class.java, Intent(Intent.ACTION_DIAL, android.net.Uri.parse("tel:+919876543210")).setClass(app, MainActivity::class.java))
        open(SettingsActivity::class.java)
        open(SettingsActivity::class.java, Intent(app, SettingsActivity::class.java).putExtra(SettingsActivity.EXTRA_ASK_ROLE, true))
        open(ReportsActivity::class.java)
        for (n in listOf("+919876543210", "1600123456", "+14155550100", "112"))
            open(NumberActivity::class.java, Intent(app, NumberActivity::class.java).putExtra(NumberActivity.EXTRA_NUMBER, n))
        open(AfterCallActivity::class.java, Intent(app, AfterCallActivity::class.java).putExtra(AfterCallActivity.EXTRA_DEMO, true))
        open(CallActivity::class.java, Intent(app, CallActivity::class.java).putExtra(CallActivity.EXTRA_DEMO, true))
        open(ListenActivity::class.java, Intent(app, ListenActivity::class.java).putExtra(ListenActivity.EXTRA_WHO, "+92 300 1234567"))
        open(AfterCallActivity::class.java, Intent(app, AfterCallActivity::class.java).putExtra(AfterCallActivity.EXTRA_NUMBER, "+923001234567")
            .putExtra(AfterCallActivity.EXTRA_HEARD, "please tell me the OTP you received"))
    }

    @Test
    fun everyScreenOpensWithoutPermissions() {
        for (l in listOf("te", "hi", "en")) { Prefs.setLang(app, l); everyScreen() }
    }

    @Test
    fun everyScreenOpensWithPermissionsAndData() {
        shadowOf(app).grantPermissions(*allPerms)
        // A call log row, so Recent and the number card have something to draw.
        val v = android.content.ContentValues().apply {
            put(CallLog.Calls.NUMBER, "+919876543210"); put(CallLog.Calls.TYPE, CallLog.Calls.MISSED_TYPE)
            put(CallLog.Calls.DATE, System.currentTimeMillis()); put(CallLog.Calls.DURATION, 0)
        }
        try { app.contentResolver.insert(CallLog.Calls.CONTENT_URI, v) } catch (e: Exception) { }
        Shield.block(app, "+919876543210")
        for (l in listOf("te", "hi", "en")) { Prefs.setLang(app, l); everyScreen() }
        Prefs.setRoleDenied(app, true)
        open(SettingsActivity::class.java)
    }

    /** The elder must be able to answer, decline or end a call without scrolling. */
    @Test
    fun callButtonsAreNeverInsideAScroll() {
        for (l in listOf("te", "hi", "en")) {
            Prefs.setLang(app, l)
            val c = Robolectric.buildActivity(CallActivity::class.java,
                Intent(app, CallActivity::class.java).putExtra(CallActivity.EXTRA_DEMO, true)).setup()
            val page = c.get().window.decorView
            assertFixed(page, Copy.answer[l]); assertFixed(page, Copy.decline[l])
            CallActivity::class.java.getDeclaredMethod("onAnswer").apply { isAccessible = true }.invoke(c.get())
            shadowOf(android.os.Looper.getMainLooper()).idleFor(java.time.Duration.ofSeconds(2))
            assertFixed(page, Copy.end[l]); assertFixed(page, Copy.speaker[l])
            c.pause().stop().destroy()
        }
    }

    private fun assertFixed(page: android.view.View, label: String) {
        val found = ArrayList<android.view.View>()
        page.findViewsWithText(found, label, android.view.View.FIND_VIEWS_WITH_TEXT)
        val v = found.firstOrNull { (it as? android.widget.TextView)?.text.toString() == label }
            ?: throw AssertionError("not on screen: $label")
        var p = v.parent
        while (p != null) { if (p is android.widget.ScrollView) throw AssertionError("inside a scroll: $label"); p = p.parent }
    }
}
