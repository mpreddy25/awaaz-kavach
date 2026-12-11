package app.awaazkavach.companion

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.math.BigInteger
import java.security.KeyStore
import java.security.interfaces.RSAPublicKey
import javax.net.ssl.KeyManager
import javax.net.ssl.KeyManagerFactory
import java.util.Base64

/**
 * Kavach's own adb identity for in-app Wireless-debugging pairing. One RSA-2048 key, kept in the
 * Android keystore (the private key never leaves the phone), used for two things: the TLS client
 * identity during pairing/connect, and the "android_pubkey" line that pairing authorises on the
 * phone (so later connects need no re-pairing). See docs/research/adb-pairing-protocol.md.
 */
class AdbKey private constructor(private val entry: KeyStore.PrivateKeyEntry) {

    val publicKeyLine: ByteArray by lazy {
        val pub = entry.certificate.publicKey as RSAPublicKey
        encodeAndroidPubkey(pub.modulus, pub.publicExponent, "awaazkavach@kavach").toByteArray(Charsets.US_ASCII)
    }

    /** TLS key managers backed by the keystore entry, for the pairing/connect SSLContext. */
    fun keyManagers(): Array<KeyManager> {
        val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm())
        kmf.init(ks, null)
        return kmf.keyManagers
    }

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val ALIAS = "kavach_adb_key_v2"

        /** Load Kavach's adb key, generating it (RSA-2048, self-signed cert) on first use. */
        fun getOrCreate(@Suppress("UNUSED_PARAMETER") ctx: Context): AdbKey {
            val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            if (!ks.containsAlias(ALIAS)) {
                val gen = java.security.KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_RSA, ANDROID_KEYSTORE)
                gen.initialize(
                    KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY)
                        .setKeySize(2048)
                        // TLS 1.3 signs CertificateVerify with RSA-PSS, so the key must allow PSS
                        // (and the PSS digests), not only PKCS#1, or the handshake fails.
                        .setDigests(KeyProperties.DIGEST_SHA256, KeyProperties.DIGEST_SHA384, KeyProperties.DIGEST_SHA512, KeyProperties.DIGEST_SHA1, KeyProperties.DIGEST_NONE)
                        .setSignaturePaddings(KeyProperties.SIGNATURE_PADDING_RSA_PSS, KeyProperties.SIGNATURE_PADDING_RSA_PKCS1)
                        .build())
                gen.generateKeyPair()
            }
            return AdbKey(ks.getEntry(ALIAS, null) as KeyStore.PrivateKeyEntry)
        }

        /**
         * The adb "android_pubkey" line: base64 of the little-endian RSA public-key struct
         * (modulus_size_words, n0inv, modulus, rr, exponent), a space, then a name.
         */
        fun encodeAndroidPubkey(modulus: BigInteger, exponent: BigInteger, name: String): String {
            val words = 2048 / 32            // 64 for RSA-2048
            val r32 = BigInteger.ONE.shiftLeft(32)
            val n0inv = r32 - modulus.mod(r32).modInverse(r32)   // -N^-1 mod 2^32
            val rr = BigInteger.ONE.shiftLeft(2048 * 2).mod(modulus) // R^2 mod N, R = 2^2048

            val buf = java.io.ByteArrayOutputStream(524)
            fun u32le(v: Long) { for (i in 0..3) buf.write(((v ushr (8 * i)) and 0xff).toInt()) }
            fun le256(v: BigInteger) {
                val b = v.toByteArray()            // big-endian, possibly with sign byte / short
                val out = ByteArray(256)
                // copy magnitude into little-endian 256 bytes
                var bi = b.size - 1; var oi = 0
                while (bi >= 0 && oi < 256) { out[oi++] = b[bi--] }
                buf.write(out)
            }
            u32le(words.toLong())
            u32le(n0inv.toLong())
            le256(modulus)
            le256(rr)
            u32le(exponent.toLong())

            val b64 = Base64.getEncoder().encodeToString(buf.toByteArray())
            return "$b64 $name"
        }
    }
}
