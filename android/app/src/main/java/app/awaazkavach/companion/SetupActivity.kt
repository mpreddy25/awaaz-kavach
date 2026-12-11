package app.awaazkavach.companion

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.text.InputType
import android.view.Gravity
import android.widget.EditText
import android.widget.LinearLayout

/**
 * In-app Wireless-debugging setup (Option A): Kavach pairs with the phone's own adb over localhost,
 * with no computer, so it can hear the caller during a normal call. One honest limit, stated on the
 * screen: Android turns Wireless debugging off at each reboot, so the elder flips it on again after
 * a restart. For now the pairing code and port are typed in (shown in the phone's pairing dialog);
 * mDNS auto-discovery comes next. See [PairingClient] and docs/research/adb-pairing-protocol.md.
 */
class SetupActivity : Activity() {
    private val lang get() = Prefs.lang(this)
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var status: android.widget.TextView
    private lateinit var codeField: EditText
    private lateinit var portField: EditText
    private var busy = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
        intent.getStringExtra(EXTRA_CODE)?.let { codeField.setText(it) }
        intent.getStringExtra(EXTRA_PORT)?.let { portField.setText(it) }
        if (intent.getBooleanExtra(EXTRA_AUTO, false)) pair()
    }

    private fun render() {
        val l = lang
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(8), dp(20), dp(40)) }

        col.addView(card().apply {
            addView(text(Copy.setupIntro[l], 19f))
        })
        col.addView(card(K.AMBER_BG, K.AMBER_MARK).apply {
            addView(text("\u26A0  " + Copy.setupReboot[l], 17f, K.AMBER))
        }, lp(top = dp(12)))

        col.addView(card().apply {
            addView(text(Copy.setupEnable[l], 18f))
            addView(pill(Copy.setupOpenDev[l], Pill.SECONDARY) { openDeveloperOptions() }, lp(top = dp(14)))
        }, lp(top = dp(12)))

        codeField = field(Copy.setupCodeHint[l], InputType.TYPE_CLASS_NUMBER)
        portField = field(Copy.setupPortHint[l], InputType.TYPE_CLASS_NUMBER)
        col.addView(codeField, lp(top = dp(16)))
        col.addView(portField, lp(top = dp(10)))

        col.addView(pill(Copy.setupPair[l], Pill.PRIMARY) { pair() }, lp(top = dp(16)))

        status = text("", 18f, K.INK_2, center = true)
        col.addView(status, lp(top = dp(16)))

        setContentView(screen(Copy.setupTitle[l], col))
    }

    private fun field(hintText: String, type: Int) = EditText(this).apply {
        hint = hintText
        textSize = 22f
        inputType = type
        setPadding(dp(16), dp(14), dp(16), dp(14))
        background = rounded(K.WHITE, dpf(14f), dp(1), K.LINE)
    }

    private fun openDeveloperOptions() {
        try { startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)) }
        catch (e: Exception) { runCatching { startActivity(Intent(Settings.ACTION_DEVICE_INFO_SETTINGS)) } }
    }

    private fun pair() {
        if (busy) return
        val code = codeField.text.toString().trim()
        if (code.length < 6) { status.text = Copy.setupFail[lang].format(Copy.setupCodeHint[lang]); return }
        val typedPort = portField.text.toString().trim().toIntOrNull()
        val hostExtra = intent.getStringExtra(EXTRA_HOST)
        busy = true
        status.text = Copy.setupPairing[lang]
        Thread {
            val result = runCatching {
                // Find the phone's pairing endpoint (adbd advertises it on the Wi-Fi address, not
                // localhost). A typed port overrides discovery; the host still comes from mDNS.
                val ep = when {
                    typedPort != null && hostExtra != null -> NsdDiscovery.Endpoint(hostExtra, typedPort)
                    typedPort != null -> NsdDiscovery.findPairing(this)?.copy(port = typedPort)
                        ?: NsdDiscovery.Endpoint("127.0.0.1", typedPort)
                    else -> NsdDiscovery.findPairing(this)
                        ?: throw PairingClient.PairingException("could not find the pairing service - is the pairing dialog open?")
                }
                val key = AdbKey.getOrCreate(this)
                PairingClient(ep.host, ep.port, code, key).pair()
            }
            handler.post {
                busy = false
                result.fold(
                    onSuccess = { Log.i(TAG, "pairing OK") },
                    onFailure = { Log.w(TAG, "pairing FAILED: ${it.message}", it) })
                status.text = result.fold(
                    onSuccess = { Copy.setupPaired[lang] },
                    onFailure = { Copy.setupFail[lang].format(it.message ?: "error") })
            }
        }.start()
    }

    companion object {
        const val EXTRA_CODE = "code"
        const val EXTRA_PORT = "port"
        const val EXTRA_HOST = "host"
        const val EXTRA_AUTO = "auto"
        private const val TAG = "KavachPair"
    }
}
