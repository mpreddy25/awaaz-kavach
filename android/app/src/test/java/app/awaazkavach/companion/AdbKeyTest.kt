package app.awaazkavach.companion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigInteger
import java.security.KeyPairGenerator
import java.security.interfaces.RSAPublicKey
import java.util.Base64

/** Checks the adb "android_pubkey" encoding (offline; the keystore parts need a device). */
class AdbKeyTest {

    private fun le32(b: ByteArray, off: Int): Long {
        var v = 0L; for (i in 0..3) v = v or ((b[off + i].toLong() and 0xff) shl (8 * i)); return v
    }
    private fun le(b: ByteArray, off: Int, len: Int): BigInteger {
        val be = ByteArray(len) { b[off + len - 1 - it] }
        return BigInteger(1, be)
    }

    @Test fun androidPubkeyStructIsWellFormed() {
        val kp = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }.generateKeyPair()
        val pub = kp.public as RSAPublicKey
        val n = pub.modulus
        val e = pub.publicExponent

        val line = AdbKey.encodeAndroidPubkey(n, e, "awaazkavach@kavach")
        assertTrue("name suffix", line.endsWith(" awaazkavach@kavach"))
        assertTrue("adb keys start QAAA", line.startsWith("QAAA"))

        val struct = Base64.getDecoder().decode(line.substringBefore(' '))
        assertEquals(524, struct.size)
        assertEquals(64L, le32(struct, 0))                 // modulus_size_words
        assertEquals(e.toLong(), le32(struct, 520))        // exponent
        assertEquals(n, le(struct, 8, 256))                // modulus round-trips

        // n0inv: N * n0inv ≡ -1 (mod 2^32)
        val n0inv = le32(struct, 4)
        val r32 = BigInteger.ONE.shiftLeft(32)
        assertEquals(r32 - BigInteger.ONE, (n.mod(r32) * BigInteger.valueOf(n0inv)).mod(r32))

        // rr = R^2 mod N, R = 2^2048
        val rr = le(struct, 264, 256)
        assertEquals(BigInteger.ONE.shiftLeft(4096).mod(n), rr)
    }
}
