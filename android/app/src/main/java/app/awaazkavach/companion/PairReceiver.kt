package app.awaazkavach.companion

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Runs the in-app adb pairing in the background, with no UI, so the phone's "Pair device with
 * pairing code" dialog keeps foreground and its pairing session stays alive (a foreground activity
 * over it makes Android tear the session down and rotate the port). Triggered for the first live
 * handshake test via `am broadcast`; the real feature drives [PairingClient] the same way behind
 * the wizard. See docs/research/adb-pairing-protocol.md.
 */
class PairReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val code = intent.getStringExtra("code")?.trim()
        if (code.isNullOrEmpty()) return
        val host = intent.getStringExtra("host")
        val port = intent.getStringExtra("port")?.toIntOrNull()
        val pending = goAsync()
        Thread {
            try {
                val ep = when {
                    host != null && port != null -> NsdDiscovery.Endpoint(host, port)
                    port != null -> NsdDiscovery.findPairing(ctx)?.copy(port = port) ?: NsdDiscovery.Endpoint("127.0.0.1", port)
                    else -> NsdDiscovery.findPairing(ctx) ?: throw PairingClient.PairingException("no pairing service found")
                }
                Log.i("KavachPair", "connecting to ${ep.host}:${ep.port}")
                PairingClient(ep.host, ep.port, code, AdbKey.getOrCreate(ctx)).pair(8000)
                Log.i("KavachPair", "pairing OK")
            } catch (e: Exception) {
                Log.w("KavachPair", "pairing FAILED: ${e.message}", e)
            } finally {
                pending.finish()
            }
        }.start()
    }
}
