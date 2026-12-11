package app.awaazkavach.companion

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigInteger
import java.security.SecureRandom

/**
 * Offline checks for the SPAKE2 / Ed25519 crypto behind the in-app adb pairing. These do not prove
 * bit-for-bit BoringSSL compatibility (that is verified against the phone's adbd during pairing),
 * but they pin the fixed points, the base-point order, and alice/bob agreement.
 */
class Spake2Test {

    private fun hex(s: String) = ByteArray(s.length / 2) {
        ((Character.digit(s[it * 2], 16) shl 4) or Character.digit(s[it * 2 + 1], 16)).toByte()
    }

    private val M = hex("5ada7e4bf6ddd9adb6626d32131c6b5c51a1e347a3478f53cfcf441b88eed12e")
    private val N = hex("10e3df0ae37d8e7a99b5fe74b44672103dbddcbd06af680d71329a11693bc778")

    @Test fun mDecodesToKnownAffinePoint() {
        val (x, y) = Ed25519.affineForTest(M)!!
        assertEquals(BigInteger("31406539342727633121250288103050113562375374900226415211311216773867585644232"), x)
        assertEquals(BigInteger("21177308356423958466833845032658859666296341766942662650232962324899758529114"), y)
    }

    @Test fun nDecodesToKnownAffinePoint() {
        val (x, y) = Ed25519.affineForTest(N)!!
        assertEquals(BigInteger("49918732221787544735331783592030787422991506689877079631459872391322455579424"), x)
        assertEquals(BigInteger("54629554431565467720832445949441049581317094546788069926228343916274969994000"), y)
    }

    @Test fun basePointAndOrder() {
        val one = ByteArray(32).also { it[0] = 1 }
        assertArrayEquals(hex("5866666666666666666666666666666666666666666666666666666666666666"),
            Ed25519.scalarMultBase(one))
        // L * B = identity (compressed identity is y=1, x=0).
        val identity = ByteArray(32).also { it[0] = 1 }
        assertArrayEquals(identity, Ed25519.scalarMultBase(Ed25519.orderL()))
    }

    private fun client() = Spake2(Spake2.Role.ALICE, Spake2.ADB_CLIENT_NAME, Spake2.ADB_SERVER_NAME, fixedRandom())
    private fun server() = Spake2(Spake2.Role.BOB, Spake2.ADB_SERVER_NAME, Spake2.ADB_CLIENT_NAME, fixedRandom())
    private fun fixedRandom() = SecureRandom()

    @Test fun aliceBobAgreeOnKey() {
        val pwd = "123456".toByteArray()
        val a = client(); val b = server()
        val ma = a.generateMessage(pwd)
        val mb = b.generateMessage(pwd)
        assertEquals(32, ma.size); assertEquals(32, mb.size)
        val ka = a.processMessage(mb)
        val kb = b.processMessage(ma)
        assertEquals(64, ka.size)
        assertArrayEquals(ka, kb)
    }

    @Test fun wrongPasswordGivesDifferentKeys() {
        val a = client(); val b = server()
        val ma = a.generateMessage("123456".toByteArray())
        val mb = b.generateMessage("654321".toByteArray())
        val ka = a.processMessage(mb)
        val kb = b.processMessage(ma)
        assertFalse(ka.contentEquals(kb))
    }

    @Test fun agreementHoldsWithHackDisabledBothSides() {
        val a = client().apply { disablePasswordScalarHack = true }
        val b = server().apply { disablePasswordScalarHack = true }
        val ma = a.generateMessage("999000".toByteArray())
        val mb = b.generateMessage("999000".toByteArray())
        assertArrayEquals(a.processMessage(mb), b.processMessage(ma))
    }

    @Test fun manyRandomPairingsAgree() {
        val rnd = SecureRandom()
        repeat(15) {
            val pwd = ByteArray(6).also { rnd.nextBytes(it) }
            val a = client(); val b = server()
            val ma = a.generateMessage(pwd); val mb = b.generateMessage(pwd)
            assertArrayEquals(a.processMessage(mb), b.processMessage(ma))
        }
    }
}
