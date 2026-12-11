package app.awaazkavach.companion

import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * The AES-128-GCM cipher Android's `adb pair` uses to protect the PEER_INFO packets, ported for
 * Awaaz Kavach's in-app pairing. The 16-byte key is HKDF-SHA256 of the 64-byte SPAKE2 key with
 * info "adb pairing_auth aes-128-gcm key" and no salt. The 12-byte nonce is an 8-byte little-endian
 * sequence number (then four zero bytes); encrypt and decrypt keep independent counters that start
 * at 0 and step by one on each success. No AAD; the 16-byte tag is appended. See
 * docs/research/adb-pairing-protocol.md.
 */
class Aes128Gcm private constructor(private val key: SecretKeySpec) {

    private var encSeq = 0L
    private var decSeq = 0L

    fun encrypt(plain: ByteArray): ByteArray {
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(TAG_BITS, nonce(encSeq)))
        val out = c.doFinal(plain)   // ciphertext || 16-byte tag
        encSeq++
        return out
    }

    fun decrypt(cipherText: ByteArray): ByteArray {
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BITS, nonce(decSeq)))
        val out = c.doFinal(cipherText)
        decSeq++
        return out
    }

    private fun nonce(seq: Long): ByteArray {
        val n = ByteArray(NONCE_LEN)
        var v = seq
        for (i in 0..7) { n[i] = (v and 0xff).toByte(); v = v ushr 8 }
        return n
    }

    companion object {
        private const val TAG_BITS = 128
        private const val NONCE_LEN = 12
        const val GCM_OVERHEAD = 16
        private val INFO = "adb pairing_auth aes-128-gcm key".toByteArray(Charsets.US_ASCII)

        fun encryptedSize(n: Int) = n + GCM_OVERHEAD

        /** Derive the cipher from the 64-byte SPAKE2 shared key. */
        fun fromSpake2Key(spake2Key: ByteArray): Aes128Gcm {
            val keyBytes = hkdfSha256(spake2Key, INFO, 16)
            return Aes128Gcm(SecretKeySpec(keyBytes, "AES"))
        }

        private fun hkdfSha256(ikm: ByteArray, info: ByteArray, outLen: Int): ByteArray {
            val mac = Mac.getInstance("HmacSHA256")
            // extract with a zero salt of hash length (RFC 5869 default when salt is absent).
            mac.init(SecretKeySpec(ByteArray(32), "HmacSHA256"))
            val prk = mac.doFinal(ikm)
            // expand
            val out = ByteArray(outLen)
            mac.init(SecretKeySpec(prk, "HmacSHA256"))
            var t = ByteArray(0)
            var pos = 0
            var counter = 1
            while (pos < outLen) {
                mac.reset(); mac.update(t); mac.update(info); mac.update(counter.toByte())
                t = mac.doFinal()
                val n = minOf(t.size, outLen - pos)
                System.arraycopy(t, 0, out, pos, n)
                pos += n; counter++
            }
            return out
        }
    }
}
