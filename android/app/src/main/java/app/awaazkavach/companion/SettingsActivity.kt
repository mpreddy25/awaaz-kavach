package app.awaazkavach.companion

import android.Manifest
import android.app.Activity
import android.app.role.RoleManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView

/**
 * Settings, in plain words: language, Kavach as the phone app (and the way back to the phone's own
 * dialer), the unknown-call warning, each permission with its reason, the caller's language for
 * Listen, a demo of an unknown call, and what Kavach keeps on the phone.
 */
class SettingsActivity : Activity() {
    private val lang get() = Prefs.lang(this)
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = K.BLUE_DARK
        if (intent.getBooleanExtra(EXTRA_ASK_ROLE, false) && !PhoneData.isDefaultDialer(this)) requestRole(RoleManager.ROLE_DIALER)
    }

    override fun onResume() { super.onResume(); render() }

    private val rm get() = getSystemService(RoleManager::class.java)
    private fun held(role: String) = rm?.isRoleHeld(role) == true
    private fun available(role: String) = rm?.isRoleAvailable(role) == true

    @Suppress("DEPRECATION")
    private fun requestRole(role: String) {
        val r = rm ?: return
        if (r.isRoleAvailable(role) && !r.isRoleHeld(role)) startActivityForResult(r.createRequestRoleIntent(role), 1)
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

    private fun render() {
        val l = lang
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(24), dp(20), dp(40)); setBackgroundColor(K.BG) }
        col.addView(heading(Copy.settings[l], 30f))

        // Language
        col.addView(section(Copy.language[l]))
        col.addView(langRow(l) { code -> Prefs.setLang(this, code); Notifier.ensureChannels(this); render() })

        // Phone app
        val dialer = held(RoleManager.ROLE_DIALER)
        col.addView(card(if (dialer) K.GREEN_BG else K.WHITE, if (dialer) 0xFFA7DDB9.toInt() else K.LINE).apply {
            addView(text(if (dialer) Copy.phoneAppOn[l] else Copy.phoneAppOff[l], 22f, if (dialer) K.GREEN else K.INK, bold = true)
                .apply { accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE })
            addView(text(Copy.whyPhoneApp[l], 17f, K.INK), lp(top = dp(6)))
            if (!dialer && available(RoleManager.ROLE_DIALER)) addView(pill(Copy.makePhoneApp[l], Pill.PRIMARY) { requestRole(RoleManager.ROLE_DIALER) }, lp(top = dp(12)))
            if (dialer) {
                addView(pill(Copy.useOriginalDialer[l]) { openDefaultApps() }, lp(top = dp(12)))
                addView(text(Copy.useOriginalNote[l], 15f, K.INK_2), lp(top = dp(6)))
            }
        }, lp(top = dp(20)))

        // Unknown-call warning when Kavach is not the phone app (call-screening role)
        if (!dialer) {
            val screening = held(RoleManager.ROLE_CALL_SCREENING)
            col.addView(card().apply {
                addView(text(Copy.screeningTitle[l], 18f, K.INK_2, bold = true))
                addView(text(if (screening) Copy.statusOn[l] else Copy.statusOff[l], 21f, if (screening) K.GREEN else K.RED, bold = true))
                if (!available(RoleManager.ROLE_CALL_SCREENING)) addView(text(Copy.noRole[l], 17f, K.INK), lp(top = dp(6)))
                else if (!screening) {
                    addView(text(Copy.whyRole[l], 17f, K.INK), lp(top = dp(6)))
                    addView(pill(Copy.turnOn[l], Pill.PRIMARY) { requestRole(RoleManager.ROLE_CALL_SCREENING) }, lp(top = dp(10)))
                }
            }, lp(top = dp(12)))
        }

        // Permissions still missing, each with its reason
        val missing = mutableListOf<Pair<String, String>>()
        if (Build.VERSION.SDK_INT >= 33 && !PhoneData.granted(this, Manifest.permission.POST_NOTIFICATIONS)) missing += Manifest.permission.POST_NOTIFICATIONS to Copy.whyNotifications[l]
        if (!PhoneData.granted(this, Manifest.permission.READ_CONTACTS)) missing += Manifest.permission.READ_CONTACTS to Copy.whyContacts[l]
        if (!PhoneData.granted(this, Manifest.permission.READ_PHONE_STATE)) missing += Manifest.permission.READ_PHONE_STATE to Copy.whyPhone[l]
        if (!PhoneData.granted(this, Manifest.permission.RECORD_AUDIO)) missing += Manifest.permission.RECORD_AUDIO to Copy.micForKavach[l]
        for ((perm, why) in missing) col.addView(card().apply {
            addView(text(why, 18f, K.INK))
            addView(pill(Copy.allow[l], Pill.PRIMARY) { requestPermissions(arrayOf(perm), 2) }, lp(top = dp(10)))
        }, lp(top = dp(12)))

        // Listen: the caller's language
        col.addView(section(Copy.listen[l] + " · " + "📞"))
        col.addView(text(Copy.listenHint[l], 17f, K.INK_2))
        col.addView(langRow(Prefs.callerLang(this)) { code -> Prefs.setCallerLang(this, code); render() }, lp(top = dp(8)))

        // Demo
        col.addView(section(Copy.tryIncoming[l]))
        col.addView(text(Copy.tryIncomingNote[l], 17f, K.INK_2))
        col.addView(pill("📞  " + Copy.tryIncoming[l], Pill.PRIMARY) {
            startActivity(Intent(this, CallActivity::class.java).putExtra(CallActivity.EXTRA_DEMO, true))
        }, lp(top = dp(10)))
        col.addView(pill("🔔  " + Copy.tryWarning[l]) {
            Notifier.showWarning(this)
            handler.postDelayed({ Notifier.cancelWarning(this); Notifier.showAfterCall(this) }, 5000)
        }, lp(top = dp(10)))

        // Privacy
        col.addView(section(Copy.transcriptsTitle[l]))
        col.addView(text(Copy.transcriptsNote[l], 17f, K.INK))
        col.addView(pill("🗑  " + Copy.deleteAll[l] + " (" + Store.transcriptCount(this) + ")") {
            Store.deleteAllTranscripts(this); android.widget.Toast.makeText(this, Copy.deleted[l], android.widget.Toast.LENGTH_SHORT).show(); render()
        }, lp(top = dp(10)))
        col.addView(text("ℹ " + Copy.cannotListen[l], 15f, K.INK_2), lp(top = dp(20)))
        col.addView(text("Awaaz Kavach ${packageManager.getPackageInfo(packageName, 0).versionName}", 13f, K.INK_2), lp(top = dp(12)))

        setContentView(ScrollView(this).apply { addView(col); setBackgroundColor(K.BG) })
    }

    private fun section(s: String) = heading(s, 22f).apply { setPadding(0, dp(26), 0, dp(6)) }

    private fun langRow(current: String, pick: (String) -> Unit) = LinearLayout(this).apply {
        for ((code, name) in listOf("te" to "తెలుగు", "hi" to "हिन्दी", "en" to "English")) {
            val on = code == current
            addView(pill(name, if (on) Pill.PRIMARY else Pill.SECONDARY) { pick(code) }.apply {
                contentDescription = if (on) "$name, ${Copy.selected[lang]}" else name
            }, lp(0, -2, weight = 1f).apply { marginEnd = dp(6) })
        }
    }

    /** Opens Android's default-apps screen, where the elder picks the phone's original dialer again. */
    private fun openDefaultApps() = CallManager.safe("defaults") {
        try { startActivity(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)) }
        catch (e: Exception) { startActivity(Intent(Settings.ACTION_SETTINGS)) }
    }

    companion object { const val EXTRA_ASK_ROLE = "askRole" }
}
