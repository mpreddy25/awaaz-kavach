package app.awaazkavach.companion

import java.math.BigInteger

/**
 * Edwards25519 group and field arithmetic, for the in-app adb pairing (SPAKE2). A faithful Kotlin
 * port of the well-known TweetNaCl reference (D. J. Bernstein et al., public domain): the `gf`
 * 16-limb field element, point add/scalar-mult in extended coordinates, point encode/decode, and
 * reduction mod the group order L. Written for Awaaz Kavach; see [Spake2] for how it is used and
 * docs/research/adb-pairing-protocol.md for the protocol. Not general-purpose crypto.
 */
internal object Ed25519 {

    /** A field element: 16 limbs of 16 bits each (little-endian), held in Longs during arithmetic. */
    private fun gf() = LongArray(16)
    private fun gf(init: IntArray) = LongArray(16) { if (it < init.size) init[it].toLong() else 0L }

    private val GF0 = gf()
    private val GF1 = gf(intArrayOf(1))
    private val D = gf(intArrayOf(0x78a3, 0x1359, 0x4dca, 0x75eb, 0xd8ab, 0x4141, 0x0a4d, 0x0070, 0xe898, 0x7779, 0x4079, 0x8cc7, 0xfe73, 0x2b6f, 0x6cee, 0x5203))
    private val D2 = gf(intArrayOf(0xf159, 0x26b2, 0x9b94, 0xebd6, 0xb156, 0x8283, 0x149a, 0x00e0, 0xd130, 0xeef3, 0x80f2, 0x198e, 0xfce7, 0x56df, 0xd9dc, 0x2406))
    private val X = gf(intArrayOf(0xd51a, 0x8f25, 0x2d60, 0xc956, 0xa7b2, 0x9525, 0xc760, 0x692c, 0xdc5c, 0xfdd6, 0xe231, 0xc0a4, 0x53fe, 0xcd6e, 0x36d3, 0x2169))
    private val Y = gf(intArrayOf(0x6658, 0x6666, 0x6666, 0x6666, 0x6666, 0x6666, 0x6666, 0x6666, 0x6666, 0x6666, 0x6666, 0x6666, 0x6666, 0x6666, 0x6666, 0x6666))
    private val SQRTM1 = gf(intArrayOf(0xa0b0, 0x4a0e, 0x1b27, 0xc4ee, 0xe478, 0xad2f, 0x1806, 0x2f43, 0xd7a7, 0x3dfb, 0x0099, 0x2b4d, 0xdf0b, 0x4fc1, 0x2480, 0x2b83))

    /** The group order L = 2^252 + 27742317777372353535851937790883648493 (little-endian, 32 bytes). */
    private val L = intArrayOf(
        0xed, 0xd3, 0xf5, 0x5c, 0x1a, 0x63, 0x12, 0x58, 0xd6, 0x9c, 0xf7, 0xa2, 0xde, 0xf9, 0xde, 0x14,
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0x10)

    // ---- field ops (operate on 16-limb gf) ----

    private fun set(r: LongArray, a: LongArray) = System.arraycopy(a, 0, r, 0, 16)

    private fun car(o: LongArray) {
        for (i in 0..15) {
            o[i] += 1L shl 16
            val c = o[i] shr 16
            if (i < 15) o[i + 1] += c - 1 else o[0] += 38 * (c - 1)
            o[i] -= c shl 16
        }
    }

    private fun sel(p: LongArray, q: LongArray, b: Int) {
        val c = (-b.toLong()) // b in {0,1} -> mask 0 or all-ones
        for (i in 0..15) {
            val t = c and (p[i] xor q[i])
            p[i] = p[i] xor t
            q[i] = q[i] xor t
        }
    }

    private fun add(o: LongArray, a: LongArray, b: LongArray) { for (i in 0..15) o[i] = a[i] + b[i] }
    private fun sub(o: LongArray, a: LongArray, b: LongArray) { for (i in 0..15) o[i] = a[i] - b[i] }

    private fun mul(o: LongArray, a: LongArray, b: LongArray) {
        val t = LongArray(31)
        for (i in 0..15) for (j in 0..15) t[i + j] += a[i] * b[j]
        for (i in 0..14) t[i] += 38 * t[i + 16]
        for (i in 0..15) o[i] = t[i]
        car(o); car(o)
    }

    private fun sq(o: LongArray, a: LongArray) = mul(o, a, a)

    private fun inv(o: LongArray, i: LongArray) {
        val c = gf(); set(c, i)
        for (a in 253 downTo 0) { sq(c, c); if (a != 2 && a != 4) mul(c, c, i) }
        set(o, c)
    }

    private fun pow2523(o: LongArray, i: LongArray) {
        val c = gf(); set(c, i)
        for (a in 250 downTo 0) { sq(c, c); if (a != 1) mul(c, c, i) }
        set(o, c)
    }

    private fun pack25519(o: ByteArray, n: LongArray) {
        val t = gf(); set(t, n)
        car(t); car(t); car(t)
        val m = gf()
        for (j in 0..1) {
            m[0] = t[0] - 0xffed
            for (i in 1..14) {
                m[i] = t[i] - 0xffff - ((m[i - 1] shr 16) and 1)
                m[i - 1] = m[i - 1] and 0xffff
            }
            m[15] = t[15] - 0x7fff - ((m[14] shr 16) and 1)
            val b = ((m[15] shr 16) and 1).toInt()
            m[14] = m[14] and 0xffff
            sel(t, m, 1 - b)
        }
        for (i in 0..15) { o[2 * i] = (t[i] and 0xff).toByte(); o[2 * i + 1] = ((t[i] shr 8) and 0xff).toByte() }
    }

    private fun unpack25519(o: LongArray, n: ByteArray) {
        for (i in 0..15) o[i] = (n[2 * i].toLong() and 0xff) + ((n[2 * i + 1].toLong() and 0xff) shl 8)
        o[15] = o[15] and 0x7fff
    }

    private fun neq25519(a: LongArray, b: LongArray): Boolean {
        val c = ByteArray(32); val d = ByteArray(32); pack25519(c, a); pack25519(d, b)
        return !c.contentEquals(d)
    }

    private fun par25519(a: LongArray): Int { val d = ByteArray(32); pack25519(d, a); return d[0].toInt() and 1 }

    // ---- points: Array of 4 gf [X, Y, Z, T] (extended coordinates) ----

    private fun point() = Array(4) { gf() }

    private fun pointAdd(p: Array<LongArray>, q: Array<LongArray>) {
        val a = gf(); val b = gf(); val c = gf(); val d = gf(); val t = gf(); val e = gf(); val f = gf(); val g = gf(); val h = gf()
        sub(a, p[1], p[0]); sub(t, q[1], q[0]); mul(a, a, t)
        add(b, p[0], p[1]); add(t, q[0], q[1]); mul(b, b, t)
        mul(c, p[3], q[3]); mul(c, c, D2)
        mul(d, p[2], q[2]); add(d, d, d)
        sub(e, b, a); sub(f, d, c); add(g, d, c); add(h, b, a)
        mul(p[0], e, f); mul(p[1], h, g); mul(p[2], g, f); mul(p[3], e, h)
    }

    private fun cswap(p: Array<LongArray>, q: Array<LongArray>, b: Int) { for (i in 0..3) sel(p[i], q[i], b) }

    private fun pack(p: Array<LongArray>): ByteArray {
        val r = ByteArray(32); val tx = gf(); val ty = gf(); val zi = gf()
        inv(zi, p[2]); mul(tx, p[0], zi); mul(ty, p[1], zi)
        pack25519(r, ty)
        r[31] = (r[31].toInt() xor (par25519(tx) shl 7)).toByte()
        return r
    }

    /** s is a 32-byte little-endian scalar; returns s·q. q is left unchanged. */
    private fun scalarmult(q: Array<LongArray>, s: ByteArray): Array<LongArray> {
        val p = point(); val qq = point()
        for (i in 0..3) set(qq[i], q[i])
        set(p[0], GF0); set(p[1], GF1); set(p[2], GF1); set(p[3], GF0)
        for (i in 255 downTo 0) {
            val b = (s[i ushr 3].toInt() ushr (i and 7)) and 1
            cswap(p, qq, b); pointAdd(qq, p); pointAdd(p, p); cswap(p, qq, b)
        }
        return p
    }

    private fun base(): Array<LongArray> {
        val q = point(); set(q[0], X); set(q[1], Y); set(q[2], GF1); mul(q[3], X, Y); return q
    }

    private fun scalarbase(s: ByteArray) = scalarmult(base(), s)

    /** Decode a 32-byte encoding into the point it represents, or null if not on the curve. */
    private fun decode(p: ByteArray): Array<LongArray>? {
        // unpackneg recovers -P; negate to get P.
        val r = point()
        val t = gf(); val chk = gf(); val num = gf(); val den = gf(); val den2 = gf(); val den4 = gf(); val den6 = gf()
        set(r[2], GF1)
        unpack25519(r[1], p)
        sq(num, r[1]); mul(den, num, D); sub(num, num, r[2]); add(den, r[2], den)
        sq(den2, den); sq(den4, den2); mul(den6, den4, den2); mul(t, den6, num); mul(t, t, den)
        pow2523(t, t); mul(t, t, num); mul(t, t, den); mul(t, t, den); mul(r[0], t, den)
        sq(chk, r[0]); mul(chk, chk, den)
        if (neq25519(chk, num)) mul(r[0], r[0], SQRTM1)
        sq(chk, r[0]); mul(chk, chk, den)
        if (neq25519(chk, num)) return null
        if (par25519(r[0]) == ((p[31].toInt() and 0xff) shr 7)) sub(r[0], GF0, r[0])
        mul(r[3], r[0], r[1])
        // r is now -P (TweetNaCl's "neg"); negate X and T to get P.
        negate(r)
        return r
    }

    private fun negate(p: Array<LongArray>) { val z = gf(); sub(z, GF0, p[0]); set(p[0], z); val z2 = gf(); sub(z2, GF0, p[3]); set(p[3], z2) }

    /** Reduce a 64-byte little-endian integer mod L, returning 32 bytes. */
    private fun reduce(bytes64: ByteArray): ByteArray {
        val x = LongArray(64) { bytes64[it].toLong() and 0xff }
        val r = ByteArray(32)
        modL(r, x)
        return r
    }

    private fun modL(r: ByteArray, x: LongArray) {
        var carry: Long
        for (i in 63 downTo 32) {
            carry = 0
            var j = i - 32
            while (j < i - 12) {
                x[j] += carry - 16 * x[i] * L[j - (i - 32)]
                carry = (x[j] + 128) shr 8
                x[j] -= carry shl 8
                j++
            }
            x[j] += carry
            x[i] = 0
        }
        carry = 0
        for (j in 0..31) { x[j] += carry - (x[31] shr 4) * L[j]; carry = x[j] shr 8; x[j] = x[j] and 0xff }
        for (j in 0..31) x[j] -= carry * L[j]
        for (i in 0..31) { x[i + 1] += x[i] shr 8; r[i] = (x[i] and 0xff).toByte() }
    }

    // ---- API used by Spake2 ----

    /** Multiply the compressed point [enc] by scalar [s] (32-byte LE), returning the compressed result. */
    fun scalarMultPoint(enc: ByteArray, s: ByteArray): ByteArray {
        val q = decode(enc) ?: throw IllegalArgumentException("point not on curve")
        return pack(scalarmult(q, s))
    }

    /** Compressed s·B (base point). */
    fun scalarMultBase(s: ByteArray): ByteArray = pack(scalarbase(s))

    /** Compressed a + b. Throws if either is off-curve. */
    fun addPoints(aEnc: ByteArray, bEnc: ByteArray): ByteArray {
        val a = decode(aEnc) ?: throw IllegalArgumentException("a off-curve")
        val b = decode(bEnc) ?: throw IllegalArgumentException("b off-curve")
        pointAdd(a, b)
        return pack(a)
    }

    /** Compressed negation of the point. */
    fun negatePoint(enc: ByteArray): ByteArray {
        val p = decode(enc) ?: throw IllegalArgumentException("off-curve")
        negate(p)
        return pack(p)
    }

    /** True if [enc] decodes to a valid curve point. */
    fun isOnCurve(enc: ByteArray): Boolean = decode(enc) != null

    fun reduceScalar(bytes64: ByteArray): ByteArray = reduce(bytes64)

    /** Add two 32-byte little-endian integers (no modular reduction), result 32 bytes (mod 2^256). */
    fun add256(a: ByteArray, b: ByteArray): ByteArray {
        val out = ByteArray(32); var carry = 0
        for (i in 0..31) { val s = (a[i].toInt() and 0xff) + (b[i].toInt() and 0xff) + carry; out[i] = s.toByte(); carry = s ushr 8 }
        return out
    }

    /** The group order L as 32 little-endian bytes. */
    fun orderL(): ByteArray = ByteArray(32) { L[it].toByte() }

    /** For tests: affine (x, y) of a compressed point, as non-negative BigIntegers mod p. */
    fun affineForTest(enc: ByteArray): Pair<BigInteger, BigInteger>? {
        val p = decode(enc) ?: return null
        val zi = gf(); inv(zi, p[2])
        val tx = gf(); val ty = gf(); mul(tx, p[0], zi); mul(ty, p[1], zi)
        return gfToBig(tx) to gfToBig(ty)
    }

    private fun gfToBig(a: LongArray): BigInteger {
        val b = ByteArray(32); pack25519(b, a)
        var r = BigInteger.ZERO
        for (i in 31 downTo 0) r = r.shiftLeft(8).or(BigInteger.valueOf(b[i].toLong() and 0xff))
        return r
    }
}
