package app.awaazkavach.companion

import android.content.Context
import java.io.File
import java.net.InetSocketAddress
import java.net.Socket

/**
 * Kavach's side of the call ear (see CallEarServer, demo edition only): the caller's voice, without
 * the speaker or the microphone. Off unless the start script has been run on this phone.
 * Network calls inside the phone only; use from a background thread.
 */
object CallEar {
    const val PORT = 47811
    const val SECRET_CHARS = 64
    const val LISTEN: Byte = 'L'.code.toByte()
    const val PING: Byte = 'P'.code.toByte()

    private fun secret(ctx: Context): ByteArray? = try {
        File(ctx.filesDir, "call_ear_secret").readText().trim().toByteArray().takeIf { it.size == SECRET_CHARS }
    } catch (e: Exception) { null }

    private fun connect(ctx: Context, mode: Byte): Socket? {
        if (!BuildConfig.HELPER) return null
        val secret = secret(ctx) ?: return null
        val s = Socket()
        return try {
            s.connect(InetSocketAddress("127.0.0.1", PORT), 500)
            s.soTimeout = 2000
            s.getOutputStream().apply { write(secret + mode); flush() }
            if (s.getInputStream().read() == 'K'.code) s else { s.close(); null }
        } catch (e: Exception) { CallManager.safe("ear") { s.close() }; null }
    }

    /** Is the call ear running on this phone now? */
    fun ready(ctx: Context): Boolean = connect(ctx, PING)?.let { it.close(); true } ?: false

    /** The caller's voice as 16 kHz 16-bit mono, until the socket is closed. Null when not available. */
    fun open(ctx: Context): Socket? = connect(ctx, LISTEN)
}
