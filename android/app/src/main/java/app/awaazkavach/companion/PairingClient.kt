package app.awaazkavach.companion

import android.net.ssl.SSLSockets
import android.os.Build
import java.io.DataInputStream
import java.net.InetSocketAddress
import java.net.Socket
import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocket
import javax.net.ssl.X509TrustManager

/**
 * Performs Android's "adb pair" over TLS so Kavach authorises its own key on the phone, with no
 * computer. Client role (SPAKE2 alice). Steps: TLS 1.3 to the phone's pairing port, export 64 bytes
 * of keying material, run SPAKE2 with password = pairing-code ‖ exporter, then exchange the
 * AES-128-GCM-encrypted PeerInfo (our android_pubkey). See docs/research/adb-pairing-protocol.md.
 *
 * The key material never leaves the Android keystore; we only ever send our public key. Needs API
 * 31+ for [SSLSockets.exportKeyingMaterial]; the helper edition runs on far newer Android.
 */
class PairingClient(
    private val host: String,
    private val port: Int,
    private val pairingCode: String,
    private val adbKey: AdbKey,
    /** RFC 5705 exporter label. adb's C uses sizeof("adb-label") = 10 bytes (with the NUL); the
     *  public API takes a String, so this is the fallback knob if the live handshake rejects it. */
    private val exporterLabel: String = "adb-label",
) {
    class PairingException(message: String, cause: Throwable? = null) : Exception(message, cause)

    fun pair(timeoutMs: Int = 10_000) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) throw PairingException("needs Android 12 or newer")
        val plain = Socket()
        try {
            plain.connect(InetSocketAddress(host, port), timeoutMs)
            plain.soTimeout = timeoutMs
            val ssl = handshake(plain)

            if (!SSLSockets.isSupportedSocket(ssl)) throw PairingException("TLS socket cannot export keying material")
            val exporter = SSLSockets.exportKeyingMaterial(ssl, exporterLabel, null, 64)
                ?: throw PairingException("could not export TLS keying material")
            val password = pairingCode.toByteArray(Charsets.UTF_8) + exporter

            val input = DataInputStream(ssl.inputStream.buffered())
            val output = ssl.outputStream

            // SPAKE2: each side writes its message, then reads the peer's.
            val spake = Spake2.adbClient()
            val myMsg = spake.generateMessage(password)
            PairingPacket.write(output, PairingPacket.TYPE_SPAKE2_MSG, myMsg)
            val (h1, peerMsg) = PairingPacket.read(input)
            if (h1.type != PairingPacket.TYPE_SPAKE2_MSG) throw PairingException("expected SPAKE2 message, got type ${h1.type}")
            val key = try { spake.processMessage(peerMsg) } catch (e: Exception) { throw PairingException("wrong pairing code", e) }

            // PeerInfo: send our public key, encrypted; read and decrypt the peer's.
            val cipher = Aes128Gcm.fromSpake2Key(key)
            val peerInfo = PairingPacket.peerInfo(PairingPacket.PEER_TYPE_RSA_PUB_KEY, adbKey.publicKeyLine)
            PairingPacket.write(output, PairingPacket.TYPE_PEER_INFO, cipher.encrypt(peerInfo))
            val (h2, encPeer) = PairingPacket.read(input)
            if (h2.type != PairingPacket.TYPE_PEER_INFO) throw PairingException("expected peer info, got type ${h2.type}")
            val decoded = try { cipher.decrypt(encPeer) } catch (e: Exception) { throw PairingException("could not decrypt peer info (code mismatch)", e) }
            if (decoded.size != PairingPacket.PEER_INFO_SIZE) throw PairingException("peer info wrong size: ${decoded.size}")
            // Success: the phone has now authorised our key.
        } catch (e: PairingException) {
            throw e
        } catch (e: Exception) {
            throw PairingException("pairing failed: ${e.message}", e)
        } finally {
            runCatching { plain.close() }
        }
    }

    private fun handshake(plain: Socket): SSLSocket {
        val ctx = SSLContext.getInstance("TLS")
        ctx.init(adbKey.keyManagers(), arrayOf(TRUST_ALL), SecureRandom())
        val ssl = ctx.socketFactory.createSocket(plain, host, port, true) as SSLSocket
        ssl.enabledProtocols = arrayOf("TLSv1.3")
        ssl.useClientMode = true
        ssl.startHandshake()
        return ssl
    }

    private companion object {
        // adb disables peer-certificate verification on both ends; we accept any server cert.
        val TRUST_ALL = object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
            override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
            override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
        }
    }
}
