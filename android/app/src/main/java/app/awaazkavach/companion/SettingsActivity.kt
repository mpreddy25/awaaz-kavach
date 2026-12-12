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
class SettingsActivity : KavachActivity() {
    private val lang get() = Prefs.lang(this)
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (intent.getBooleanExtra(EXTRA_ASK_ROLE, false) && !PhoneData.isDefaultDialer(this)) requestRole(RoleManager.ROLE_DIALER)
    }

    override fun onResume() { super.onResume(); render() }

    private val rm get() = getSystemService(RoleManager::class.java)
    private fun held(role: String) = rm?.isRoleHeld(role) == true
    private fun available(role: String) = rm?.isRoleAvailable(role) == true

    @Suppress("DEPRECATION")
    private fun requestRole(role: String) {
        val r = rm ?: return
        if (r.isRoleAvailable(role) && !r.isRoleHeld(role))
            startActivityForResult(r.createRequestRoleIntent(role), if (role == RoleManager.ROLE_DIALER) 1 else 3)
    }

    @Deprecated("Activity result API without AndroidX")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        // Refused without the elder seeing a question: on Xiaomi/HyperOS and other Android 13+
        // phones this is "restricted settings" for apps installed outside the Play Store.
        if (requestCode == 1) Prefs.setRoleDenied(this, !held(RoleManager.ROLE_DIALER))
        render()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        render()
    }

    private fun render() {
        val l = lang
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(4), dp(20), dp(40)) }

        // Language
        col.addView(section(Copy.language[l]))
        col.addView(langRow(l) { code -> Prefs.setLang(this, code); Notifier.ensureChannels(this); render() })

        // Text size
        col.addView(section(Copy.textSize[l]))
        col.addView(scaleRow(l))

        // Demo edition: is the call ear running? Checked in the background (a local socket).
        if (BuildConfig.HELPER) {
            val title = text(Copy.earChecking[l], 22f, K.INK, bold = true).apply { accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE }
            val help = text("", 17f, K.INK)
            val box = card(K.WHITE, K.LINE).apply { addView(title); addView(help, lp(top = dp(6))) }
            col.addView(box, lp(top = dp(16)))
            val app = applicationContext
            Thread {
                val on = try { CallEar.ready(app) } catch (e: Throwable) { false }
                handler.post {
                    title.text = if (on) Copy.earOn[l] else Copy.earOff[l]
                    title.setTextColor(if (on) K.GREEN else K.RED)
                    help.text = if (on) Copy.earOnHelp[l] else Copy.earOffHelp[l]
                }
            }.start()
        }

        // Phone app
        val dialer = held(RoleManager.ROLE_DIALER)
        col.addView(card(if (dialer) K.GREEN_BG else K.WHITE, if (dialer) 0xFFA7DDB9.toInt() else K.LINE).apply {
            addView(text(if (dialer) Copy.phoneAppOn[l] else Copy.phoneAppOff[l], 22f, if (dialer) K.GREEN else K.INK, bold = true)
                .apply { accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE })
            addView(text(Copy.whyPhoneApp[l], 17f, K.INK), lp(top = dp(6)))
            if (!dialer && available(RoleManager.ROLE_DIALER)) {
                if (Prefs.roleDenied(this@SettingsActivity)) addView(restrictedHelp(l), lp(top = dp(12)))
                else addView(pill(Copy.makePhoneApp[l], Pill.PRIMARY) { requestRole(RoleManager.ROLE_DIALER) }, lp(top = dp(12)))
            }
            if (dialer) {
                addView(pill(Copy.useOriginalDialer[l]) { openDefaultApps() }, lp(top = dp(12)))
                addView(text(Copy.useOriginalNote[l], 15f, K.INK_2), lp(top = dp(6)))
            }
        }, lp(top = dp(20)))

        // Kavach call helper (accessibility): Listen during calls, and the WhatsApp call warning
        val helper = KavachHelperService.isOn(this)
        val helperStopped = KavachHelperService.isStopped(this)
        if (KavachHelperService.available) col.addView(card(if (helper) K.GREEN_BG else K.WHITE, if (helper) 0xFFA7DDB9.toInt() else K.LINE).apply {
            addView(text(Copy.helperTitle[l], 18f, K.INK_2, bold = true))
            addView(text(when { helper -> Copy.helperOn[l]; helperStopped -> Copy.helperStoppedShort[l]; else -> Copy.statusOff[l] }, 21f, if (helper) K.GREEN else K.RED, bold = true))
            addView(text(if (helperStopped) Copy.helperStopped[l] else Copy.helperWhy[l], 17f, K.INK), lp(top = dp(6)))
            if (!helper) {
                if (!helperStopped) addView(text(Copy.helperSteps[l], 16f, K.INK, bold = true), lp(top = dp(8)))
                addView(pill(Copy.helperOpen[l], Pill.PRIMARY) { KavachHelperService.openSettings(this@SettingsActivity) }, lp(top = dp(10)))
                addView(pill(Copy.openAppInfo[l]) {
                    CallManager.safe("appinfo") { startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.fromParts("package", packageName, null))) }
                }, lp(top = dp(8)))
            }
            addView(text(Copy.helperKeep[l], 16f, K.INK_2), lp(top = dp(10)))
        }, lp(top = dp(12)))

        // The bank-app alarm: Android's "Usage access", turned on once by the family
        val money = MoneyAppWatch.isOn(this)
        if (dialer) col.addView(card(if (money) K.GREEN_BG else K.WHITE, if (money) 0xFFA7DDB9.toInt() else K.LINE).apply {
            addView(text(Copy.moneyTitle[l], 18f, K.INK_2, bold = true))
            addView(text(if (money) Copy.statusOn[l] else Copy.statusOff[l], 21f, if (money) K.GREEN else K.RED, bold = true))
            addView(text(Copy.moneyWhy[l], 17f, K.INK), lp(top = dp(6)))
            if (!money) addView(pill(Copy.turnOn[l], Pill.PRIMARY) { MoneyAppWatch.openSettings(this@SettingsActivity) }, lp(top = dp(10)))
        }, lp(top = dp(12)))

        // The dock's Phone icon belongs to the launcher; only the person can swap it for Kavach.
        if (dialer) col.addView(card().apply {
            addView(text(Copy.dockTitle[l], 18f, K.INK_2, bold = true))
            addView(text(Copy.dockSteps[l], 17f, K.INK), lp(top = dp(6)))
        }, lp(top = dp(12)))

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

        // Blocked numbers (only ones the elder chose), with Unblock, and how many calls were stopped
        col.addView(section("⛔ " + Copy.blockedNumbers[l]))
        val blockedList = Shield.blocked(this)
        if (blockedList.isEmpty()) col.addView(text(Copy.noBlocked[l], 17f, K.INK_2))
        for ((n, _) in blockedList) col.addView(LinearLayout(this).apply {
            gravity = android.view.Gravity.CENTER_VERTICAL
            background = rounded(K.WHITE, dpf(16f), dp(1), K.LINE); setPadding(dp(14), dp(8), dp(8), dp(8))
            val name = PhoneData.nameFor(this@SettingsActivity, n)
            addView(text(listOfNotNull(name, prettyNumber(n)).joinToString("  ·  "), 18f, K.INK, bold = true), lp(0, -2, weight = 1f))
            addView(pill(Copy.unblock[l]) { Shield.unblock(this@SettingsActivity, n); toast(Copy.unblockDone[l]); render() })
        }, lp(top = dp(8)))
        val stopped = Shield.blockedLog(this).size
        if (stopped > 0) col.addView(text(Copy.blockedCalls[l] + ": " + stopped, 16f, K.INK_2), lp(top = dp(8)))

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
        if (Shield.serverOn()) col.addView(text("🛡 " + Copy.offlineList[l] + ": " + Copy.offlineListNote[l].format(SpamList.size(this),
            if (SpamList.lastSync(this) > 0) android.text.format.DateUtils.getRelativeTimeSpanString(SpamList.lastSync(this)).toString() else "—"),
            15f, K.INK_2), lp(top = dp(20)))
        if (Shield.serverOn()) col.addView(pill(Copy.updateNow[l]) {
            Shield.syncList(this, force = true)
            toast(Copy.updating[l])
            col.postDelayed({ if (!isFinishing) render() }, 4000)   // the download runs in the background
        }, lp(top = dp(8)))
        col.addView(text("Awaaz Kavach ${packageManager.getPackageInfo(packageName, 0).versionName}", 13f, K.INK_2), lp(top = dp(12)))

        setContentView(screen(Copy.settings[l], col))
    }

    private fun toast(s: String) = android.widget.Toast.makeText(this, s, android.widget.Toast.LENGTH_SHORT).show()

    /** Step-by-step help when Android refused the phone-app role ("restricted settings"). */
    private fun restrictedHelp(l: String) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(K.AMBER_BG, dpf(18f), dp(1), K.AMBER_MARK); setPadding(dp(14), dp(12), dp(14), dp(14))
        addView(text("⚠ " + Copy.roleDeniedTitle[l], 20f, K.AMBER, bold = true))
        addView(text(Copy.roleDeniedBody[l], 17f, K.INK), lp(top = dp(6)))
        for (step in listOf(Copy.roleStep1, Copy.roleStep2, Copy.roleStep3)) addView(text(step[l], 17f, K.INK, bold = true), lp(top = dp(6)))
        addView(pill(Copy.openAppInfo[l], Pill.PRIMARY) {
            CallManager.safe("appinfo") { startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.fromParts("package", packageName, null))) }
        }, lp(top = dp(12)))
        addView(pill(Copy.retry[l]) { Prefs.setRoleDenied(this@SettingsActivity, false); requestRole(RoleManager.ROLE_DIALER) }, lp(top = dp(8)))
        addView(text(Copy.roleNoDots[l], 15f, K.INK_2), lp(top = dp(10)))
        addView(pill(Copy.openDefaultApps[l]) { openDefaultApps() }, lp(top = dp(6)))
    }

    private fun scaleRow(l: String) = LinearLayout(this).apply {
        val cur = Prefs.textScale(this@SettingsActivity)
        for ((v, name) in listOf(0.85f to Copy.textSmall[l], 1.0f to Copy.textNormal[l], 1.15f to Copy.textLarge[l])) {
            val on = kotlin.math.abs(cur - v) < 0.01f
            addView(pill(name, if (on) Pill.PRIMARY else Pill.SECONDARY) { Prefs.setTextScale(this@SettingsActivity, v); recreate() }
                .apply { contentDescription = if (on) "$name, ${Copy.selected[lang]}" else name }, lp(0, -2, weight = 1f).apply { marginEnd = dp(6) })
        }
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
