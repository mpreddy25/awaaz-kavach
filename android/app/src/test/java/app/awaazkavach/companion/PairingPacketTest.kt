package app.awaazkavach.companion

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/** Offline checks for the adb pairing wire framing. */
class PairingPacketTest {

    @Test fun headerRoundTripBigEndian() {
        val h = PairingPacket.header(PairingPacket.TYPE_PEER_INFO, 8208)
        assertEquals(6, h.size)
        assertEquals(1, h[0].toInt())                 // version
        assertEquals(1, h[1].toInt())                 // type = PEER_INFO
        // 8208 = 0x2010 big-endian in the 4 length bytes
        assertArrayEquals(byteArrayOf(0, 0, 0x20, 0x10), h.copyOfRange(2, 6))
        val p = PairingPacket.parseHeader(h)
        assertEquals(1, p.version); assertEquals(1, p.type); assertEquals(8208, p.payloadLen)
    }

    @Test fun spake2HeaderIsType0Len32() {
        val p = PairingPacket.parseHeader(PairingPacket.header(PairingPacket.TYPE_SPAKE2_MSG, 32))
        assertEquals(0, p.type); assertEquals(32, p.payloadLen)
    }

    @Test fun rejectsBadPayloadLengths() {
        assertThrows(IllegalArgumentException::class.java) { PairingPacket.header(0, 0) }
        assertThrows(IllegalArgumentException::class.java) { PairingPacket.header(0, 16385) }
    }

    @Test fun peerInfoIsFixed8192WithTypeAndData() {
        val data = "QAAAblah awaazkavach@kavach".toByteArray()
        val pi = PairingPacket.peerInfo(PairingPacket.PEER_TYPE_RSA_PUB_KEY, data)
        assertEquals(8192, pi.size)
        assertEquals(0, pi[0].toInt())                // ADB_RSA_PUB_KEY
        assertArrayEquals(data, pi.copyOfRange(1, 1 + data.size))
        assertEquals(0, pi[1 + data.size].toInt())    // zero-padded after data
    }
}
