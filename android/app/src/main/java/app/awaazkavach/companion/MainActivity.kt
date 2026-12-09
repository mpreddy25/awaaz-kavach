package app.awaazkavach.companion

import android.Manifest
import android.app.Activity
import android.app.role.RoleManager
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/**
 * The one screen: protection status, language, the permissions with a reason for each,
 * a button to the web app's check, and a test that fires both notifications with no real call.
 * Built in code with framework widgets only. Text is in sp, so the phone's font size applies;
 * every control is a real Button with its own label for TalkBack.
 */
class MainActivity : Activity() {

    private val lang get() = Prefs.lang(this)
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Notifier.ensureChannels(this)
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    // ---------- state ----------

    private val roleManager get() = getSystemService(RoleManager::class.java)
    private val roleAvailable get() = roleManager?.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) == true
    private val roleHeld get() = roleManager?.isRoleHeld(RoleManager.ROLE_CALL_SCREENING) == true
    private fun granted(p: String) = checkSelfPermission(p) == PackageManager.PERMISSION_GRANTED
    private val notificationsOk
        get() = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || granted(Manifest.permission.POST_NOTIFICATIONS)

    // ---------- actions ----------

    @Suppress("DEPRECATION")
    private fun requestRole() {
        val rm = roleManager ?: return
        startActivityForResult(rm.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING), REQ_ROLE)
    }

    private fun ask(permission: String) = requestPermissions(arrayOf(permission), REQ_PERMISSION)

    private fun openWebCheck() {
        try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(Prefs.checkUrl(this)))) } catch (e: Exception) { }
    }

    private fun tryWarning() {
        Notifier.showWarning(this)
        handler.postDelayed({
            Notifier.cancelWarning(this)
            Notifier.showAfterCall(this)
        }, 5000)
    }

    @Deprecated("Activity result API without AndroidX")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        render()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        render()
    }

    // ---------- screen ----------

    private fun render() {
        val l = lang
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(32))
        }

        col.addView(text("Awaaz Kavach", 30f, bold = true, color = BLUE_DARK).apply { isAccessibilityHeading = true })
        col.addView(text(Copy.tagline[l], 22f, color = INK), gap(4))

        // Language: three big buttons, as in the web app.
        col.addView(text(Copy.language[l], 20f, bold = true, color = INK), gap(20))
        val langs = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        for ((code, name) in listOf("te" to "తెలుగు", "hi" to "हिन्दी", "en" to "English")) {
            val on = code == l
            langs.addView(button(name, primary = on) {
                Prefs.setLang(this, code)
                Notifier.ensureChannels(this)
                render()
            }.apply {
                contentDescription = if (on) "$name, ${Copy.selected[l]}" else name
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = dp(8) })
        }
        col.addView(langs, gap(8))

        // Protection status and the role request.
        val status = text(if (roleHeld) Copy.statusOn[l] else Copy.statusOff[l], 26f, bold = true,
            color = if (roleHeld) GREEN else RED).apply { accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE }
        col.addView(status, gap(24))
        if (!roleAvailable) {
            col.addView(text(Copy.noRole[l], 20f, color = INK), gap(8))
        } else if (!roleHeld) {
            col.addView(text(Copy.whyRole[l], 20f, color = INK), gap(8))
            col.addView(button(Copy.turnOn[l], primary = true) { requestRole() }, gap(12))
        }

        // Each permission only while it is missing, with its reason.
        if (!notificationsOk && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            col.addView(text(Copy.whyNotifications[l], 20f, color = INK), gap(20))
            col.addView(button(Copy.allow[l]) { ask(Manifest.permission.POST_NOTIFICATIONS) }, gap(8))
        }
        if (!granted(Manifest.permission.READ_CONTACTS)) {
            col.addView(text(Copy.whyContacts[l], 20f, color = INK), gap(20))
            col.addView(button(Copy.allow[l]) { ask(Manifest.permission.READ_CONTACTS) }, gap(8))
        }
        if (!granted(Manifest.permission.READ_PHONE_STATE)) {
            col.addView(text(Copy.whyPhone[l], 20f, color = INK), gap(20))
            col.addView(button(Copy.allow[l]) { ask(Manifest.permission.READ_PHONE_STATE) }, gap(8))
        }

        col.addView(button("🛡 " + Copy.checkWhatHappened[l], primary = true) { openWebCheck() }, gap(28))
        col.addView(button("🔔 " + Copy.tryWarning[l]) { tryWarning() }, gap(12))
        col.addView(text(Copy.tryNote[l], 18f, color = INK_2), gap(6))
        col.addView(text("ℹ " + Copy.cannotListen[l], 18f, color = INK_2), gap(24))

        setContentView(ScrollView(this).apply { addView(col) })
    }

    // ---------- small view helpers ----------

    private fun dp(v: Int) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), resources.displayMetrics).toInt()

    private fun gap(top: Int) = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(top) }

    private fun text(s: String, sp: Float, bold: Boolean = false, color: Int = INK) = TextView(this).apply {
        text = s
        setTextSize(TypedValue.COMPLEX_UNIT_SP, sp)
        setTextColor(color)
        setLineSpacing(0f, 1.25f)
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }

    private fun button(label: String, primary: Boolean = false, onClick: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
        typeface = Typeface.DEFAULT_BOLD
        minHeight = dp(64)
        gravity = Gravity.CENTER
        setPadding(dp(16), dp(12), dp(16), dp(12))
        setTextColor(if (primary) WHITE else BLUE_DARK)
        background = GradientDrawable().apply {
            cornerRadius = dp(18).toFloat()
            setColor(if (primary) BLUE else WHITE)
            setStroke(dp(2), BLUE)
        }
        setOnClickListener { onClick() }
    }

    companion object {
        private const val REQ_ROLE = 1
        private const val REQ_PERMISSION = 2
        // Same palette as the web app; every text colour is 4.5:1 or better on its background.
        private const val BLUE = 0xFF1D4FD8.toInt()
        private const val BLUE_DARK = 0xFF0B3D91.toInt()
        private const val INK = 0xFF0F1B2D.toInt()
        private const val INK_2 = 0xFF3B4A60.toInt()
        private const val GREEN = 0xFF126B3A.toInt()
        private const val RED = 0xFFB42318.toInt()
        private const val WHITE = 0xFFFFFFFF.toInt()
    }
}
