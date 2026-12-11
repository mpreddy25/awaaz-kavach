package app.awaazkavach.companion

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/**
 * Finds the phone's own adb Wireless-debugging pairing endpoint over mDNS, so the in-app pairing
 * needs no typed port and no computer. adbd advertises `_adb-tls-pairing._tcp` on the Wi-Fi address
 * (not loopback) while the "Pair device with pairing code" dialog is open; this resolves it to a
 * host and port. Framework NsdManager only (no third-party dependency). See [PairingClient].
 */
object NsdDiscovery {
    const val PAIRING_TYPE = "_adb-tls-pairing._tcp"

    data class Endpoint(val host: String, val port: Int)

    /** Blocks up to [timeoutMs] for the pairing service to appear and resolve. Null on timeout. */
    fun findPairing(ctx: Context, timeoutMs: Long = 8000): Endpoint? {
        val nsd = ctx.getSystemService(Context.NSD_SERVICE) as? NsdManager ?: return null
        val found = AtomicReference<Endpoint?>()
        val latch = CountDownLatch(1)

        val resolveListener = object : NsdManager.ResolveListener {
            override fun onResolveFailed(info: NsdServiceInfo?, errorCode: Int) {}
            override fun onServiceResolved(info: NsdServiceInfo) {
                val host = info.host?.hostAddress ?: return
                if (found.compareAndSet(null, Endpoint(host, info.port))) latch.countDown()
            }
        }
        val discoveryListener = object : NsdManager.DiscoveryListener {
            override fun onStartDiscoveryFailed(serviceType: String?, errorCode: Int) { latch.countDown() }
            override fun onStopDiscoveryFailed(serviceType: String?, errorCode: Int) {}
            override fun onDiscoveryStarted(serviceType: String?) {}
            override fun onDiscoveryStopped(serviceType: String?) {}
            override fun onServiceLost(serviceInfo: NsdServiceInfo?) {}
            override fun onServiceFound(serviceInfo: NsdServiceInfo) {
                @Suppress("DEPRECATION")
                runCatching { nsd.resolveService(serviceInfo, resolveListener) }
            }
        }

        return try {
            nsd.discoverServices(PAIRING_TYPE, NsdManager.PROTOCOL_DNS_SD, discoveryListener)
            latch.await(timeoutMs, TimeUnit.MILLISECONDS)
            found.get()
        } catch (e: Exception) {
            null
        } finally {
            runCatching { nsd.stopServiceDiscovery(discoveryListener) }
        }
    }
}
