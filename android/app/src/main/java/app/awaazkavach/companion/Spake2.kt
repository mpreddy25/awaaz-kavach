package app.awaazkavach.companion

import java.security.MessageDigest
import java.security.SecureRandom

/**
 * SPAKE2 over Edwards25519, wire-compatible with BoringSSL's spake25519 (which Android's `adb pair`
 * uses). Written for Awaaz Kavach's in-app Wireless-debugging pairing so Kavach can authorise its
 * own key on the phone with no computer. Built on [Ed25519]. The algorithm and the fixed M/N points
 * follow BoringSSL and the Apache-2.0 reference dinbtechit/spake2-boringssl; see
 * docs/research/adb-pairing-protocol.md. Not general-purpose crypto.
 *
 * Usage (client = ALICE): build with the adb names, call [generateMessage] with
 * password = pairing-code bytes ‖ 64-byte TLS exporter, send the 32-byte result, then
 * [processMessage] on the peer's 32-byte message to get the 64-byte shared key.
 */
class Spake2(
    private val role: Role,
    private val myName: ByteArray,
    private val theirName: ByteArray,
    private val random: SecureRandom = SecureRandom(),
) {
    enum class Role { ALICE, BOB }

    /** When true, skip BoringSSL's password-scalar hack (for cross-checking only). */
    var disablePasswordScalarHack = false

    private var password: ByteArray? = null
    private var passwordScalar: ByteArray? = null
    private var priv: ByteArray? = null
    private var myMsg: ByteArray? = null
    private var done = false

    /** The 32-byte SPAKE2 message to send. Call once. */
    fun generateMessage(pwd: ByteArray): ByteArray {
        check(myMsg == null) { "generateMessage called twice" }
        password = pwd.copyOf()
        val ps = passwordScalar(pwd)
        passwordScalar = ps
        // Ephemeral private scalar = 8 * (64 random bytes reduced mod L).
        val seed = ByteArray(64).also { random.nextBytes(it) }
        val p = timesEight(Ed25519.reduceScalar(seed))
        priv = p
        val pub = Ed25519.scalarMultBase(p)
        val maskBase = if (role == Role.ALICE) M else N
        val mask = Ed25519.scalarMultPoint(maskBase, ps)
        val msg = Ed25519.addPoints(pub, mask)
        myMsg = msg
        return msg
    }

    /** The 64-byte shared key from the peer's 32-byte message. Call once, after [generateMessage]. */
    fun processMessage(theirMsg: ByteArray): ByteArray {
        require(theirMsg.size == 32) { "message must be 32 bytes" }
        val my = myMsg ?: error("call generateMessage first")
        check(!done) { "processMessage called twice" }
        require(Ed25519.isOnCurve(theirMsg)) { "peer message is not a curve point" }
        val ps = passwordScalar!!
        val unmaskBase = if (role == Role.ALICE) N else M
        val unmask = Ed25519.negatePoint(Ed25519.scalarMultPoint(unmaskBase, ps))
        val q = Ed25519.addPoints(theirMsg, unmask)
        val dh = Ed25519.scalarMultPoint(q, priv!!)

        val md = MessageDigest.getInstance("SHA-512")
        // Transcript is Alice-first for both roles: aliceName, bobName, aliceMsg, bobMsg, dh, H(pwd).
        if (role == Role.ALICE) {
            lp(md, myName); lp(md, theirName); lp(md, my); lp(md, theirMsg)
        } else {
            lp(md, theirName); lp(md, myName); lp(md, theirMsg); lp(md, my)
        }
        lp(md, dh)
        lp(md, sha512(password!!))
        done = true
        return md.digest()
    }

    private fun passwordScalar(pwd: ByteArray): ByteArray {
        var ps = Ed25519.reduceScalar(sha512(pwd))
        if (!disablePasswordScalarHack) {
            var order = Ed25519.orderL()
            for (i in 0..2) {
                val bit = (ps[0].toInt() ushr i) and 1
                if (bit == 1) ps = Ed25519.add256(ps, order)
                order = timesTwo(order)
            }
        }
        return ps
    }

    companion object {
        /** adb pairing names, including the trailing NUL (16 bytes each), as BoringSSL passes them. */
        val ADB_CLIENT_NAME = "adb pair client".toByteArray(Charsets.US_ASCII) + 0
        val ADB_SERVER_NAME = "adb pair server".toByteArray(Charsets.US_ASCII) + 0

        // Fixed SPAKE2 points M and N (compressed Edwards25519), from BoringSSL spake25519.
        private val M = hex("5ada7e4bf6ddd9adb6626d32131c6b5c51a1e347a3478f53cfcf441b88eed12e")
        private val N = hex("10e3df0ae37d8e7a99b5fe74b44672103dbddcbd06af680d71329a11693bc778")

        /** A client (ALICE) context for Android adb pairing. */
        fun adbClient(random: SecureRandom = SecureRandom()) =
            Spake2(Role.ALICE, ADB_CLIENT_NAME, ADB_SERVER_NAME, random)

        private fun sha512(b: ByteArray): ByteArray = MessageDigest.getInstance("SHA-512").digest(b)

        private fun lp(md: MessageDigest, data: ByteArray) {
            val len = ByteArray(8)
            var v = data.size.toLong()
            for (i in 0..7) { len[i] = (v and 0xff).toByte(); v = v ushr 8 }
            md.update(len); md.update(data)
        }

        /** Multiply a 32-byte little-endian scalar by 8 (result mod 2^256). */
        private fun timesEight(s: ByteArray): ByteArray = timesTwo(timesTwo(timesTwo(s)))

        private fun timesTwo(s: ByteArray): ByteArray {
            val out = ByteArray(32); var carry = 0
            for (i in 0..31) { val v = ((s[i].toInt() and 0xff) shl 1) or carry; out[i] = v.toByte(); carry = v ushr 8 }
            return out
        }

        private fun hex(s: String): ByteArray = ByteArray(s.length / 2) { ((Character.digit(s[it * 2], 16) shl 4) or Character.digit(s[it * 2 + 1], 16)).toByte() }
    }
}
