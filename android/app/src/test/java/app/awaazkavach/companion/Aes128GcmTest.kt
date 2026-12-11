package app.awaazkavach.companion

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import java.security.SecureRandom

/** Round-trip and sequencing checks for the pairing cipher (HKDF-SHA256 + AES-128-GCM). */
class Aes128GcmTest {

    private fun pair(): Pair<Aes128Gcm, Aes128Gcm> {
        val key = ByteArray(64).also { SecureRandom().nextBytes(it) }
        // Two instances from the same key stand in for the two peers.
        return Aes128Gcm.fromSpake2Key(key) to Aes128Gcm.fromSpake2Key(key)
    }

    @Test fun roundTripSingleMessage() {
        val (a, b) = pair()
        val msg = "we are calling from mro office".toByteArray()
        val ct = a.encrypt(msg)
        assertEquals(Aes128Gcm.encryptedSize(msg.size), ct.size)
        assertArrayEquals(msg, b.decrypt(ct))
    }

    @Test fun sequencedMessagesDecryptInOrder() {
        val (a, b) = pair()
        val m1 = ByteArray(100).also { SecureRandom().nextBytes(it) }
        val m2 = ByteArray(8192).also { SecureRandom().nextBytes(it) }  // PeerInfo-sized
        val c1 = a.encrypt(m1)
        val c2 = a.encrypt(m2)
        // Same plaintext twice gives different ciphertext because the nonce counter advances.
        val c1again = a.encrypt(m1)
        assertNotEquals(c1.toList(), c1again.toList())
        assertArrayEquals(m1, b.decrypt(c1))
        assertArrayEquals(m2, b.decrypt(c2))
    }

    @Test fun keyIsDeterministicFromSpake2Key() {
        val key = ByteArray(64).also { SecureRandom().nextBytes(it) }
        val a = Aes128Gcm.fromSpake2Key(key)
        val b = Aes128Gcm.fromSpake2Key(key)
        val ct = a.encrypt("ping".toByteArray())
        assertArrayEquals("ping".toByteArray(), b.decrypt(ct))
    }
}
