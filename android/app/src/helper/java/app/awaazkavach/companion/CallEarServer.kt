package app.awaazkavach.companion

import android.annotation.SuppressLint
import android.content.AttributionSource
import android.content.Context
import android.content.ContextWrapper
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Looper
import java.io.File
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.security.MessageDigest

/**
 * The call ear: gives Kavach the caller's side of a phone call. Android keeps call audio from
 * ordinary apps; the USB debugging ("shell") user may hear it. So on a demo phone this is started
 * once over USB (scripts/start-call-ear.sh) and runs until the phone restarts. Demo edition only.
 *
 * It opens the call audio only while Kavach is connected and listening, hands it to Kavach inside
 * the phone (127.0.0.1), and never writes it to a file. Every connection must send the secret that
 * the start script put in Kavach's private folder, so no other app can use it.
 */
@SuppressLint("PrivateApi", "DiscouragedPrivateApi", "MissingPermission", "NewApi", "BlockedPrivateApi", "SoonBlockedPrivateApi")
object CallEarServer {
    private class ShellContext(base: Context) : ContextWrapper(base) {
        override fun getPackageName() = "com.android.shell"
        override fun getOpPackageName() = "com.android.shell"
        override fun getApplicationContext(): Context = this
        override fun getAttributionSource(): AttributionSource = AttributionSource.Builder(2000).setPackageName("com.android.shell").build()
    }

    /** args[0]: a file holding the secret; it is read and deleted. */
    @JvmStatic
    fun main(args: Array<String>) {
        val secretFile = File(args[0])
        val secret = secretFile.readText().trim().toByteArray()
        secretFile.delete()
        require(secret.size == CallEar.SECRET_CHARS) { "bad secret" }
        @Suppress("DEPRECATION") Looper.prepareMainLooper()
        val c = Class.forName("android.app.ActivityThread")
        val t = c.getDeclaredConstructor().apply { isAccessible = true }.newInstance()
        c.getDeclaredField("sCurrentActivityThread").apply { isAccessible = true }.set(null, t)
        try { c.getDeclaredField("mSystemThread").apply { isAccessible = true }.setBoolean(t, true) } catch (e: Exception) { }
        val ctx = ShellContext(c.getDeclaredMethod("getSystemContext").invoke(t) as Context)

        val server = ServerSocket(CallEar.PORT, 4, InetAddress.getByName("127.0.0.1"))
        println("call ear ready"); System.out.flush()
        while (true) {
            val s = server.accept()
            Thread { try { s.use { serve(ctx, it, secret) } } catch (e: Throwable) { println("client ended: $e"); System.out.flush() } }.start()
        }
    }

    private fun serve(ctx: Context, s: Socket, secret: ByteArray) {
        s.soTimeout = 2000
        s.tcpNoDelay = true
        val got = ByteArray(CallEar.SECRET_CHARS + 1)
        var n = 0
        while (n < got.size) { val r = s.getInputStream().read(got, n, got.size - n); if (r < 0) return; n += r }
        if (!MessageDigest.isEqual(got.copyOf(CallEar.SECRET_CHARS), secret)) return
        val out = s.getOutputStream()
        out.write('K'.code); out.flush()
        if (got.last() != CallEar.LISTEN) return
        val rec = AudioRecord.Builder().setContext(ctx).setAudioSource(MediaRecorder.AudioSource.VOICE_DOWNLINK)
            .setAudioFormat(AudioFormat.Builder().setSampleRate(16000).setChannelMask(AudioFormat.CHANNEL_IN_MONO).setEncoding(AudioFormat.ENCODING_PCM_16BIT).build())
            .setBufferSizeInBytes(16000).build()
        try {
            rec.startRecording()
            val buf = ByteArray(3200)   // 100 ms
            while (true) {
                val r = rec.read(buf, 0, buf.size)
                if (r <= 0) break
                out.write(buf, 0, r)   // fails, and so ends the recording, as soon as Kavach disconnects
            }
        } finally { try { rec.stop() } catch (e: Exception) { }; rec.release() }
    }
}
