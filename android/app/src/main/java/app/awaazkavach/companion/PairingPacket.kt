package app.awaazkavach.companion

import java.io.DataInputStream
import java.io.OutputStream

/**
 * The adb pairing wire format: a 6-byte header (version, type, big-endian payload length) in front
 * of each message, and the 8192-byte PeerInfo struct. Used by [PairingClient] for the in-app
 * Wireless-debugging pairing. See docs/research/adb-pairing-protocol.md.
 */
object PairingPacket {
    const val VERSION = 1
    const val TYPE_SPAKE2_MSG = 0
    const val TYPE_PEER_INFO = 1

    const val HEADER_SIZE = 6
    const val MAX_PAYLOAD = 16384
    const val PEER_INFO_SIZE = 8192

    const val PEER_TYPE_RSA_PUB_KEY = 0

    /** Encode a 6-byte header: version (1), type, payload length (big-endian uint32). */
    fun header(type: Int, payloadLen: Int): ByteArray {
        require(payloadLen in 1..MAX_PAYLOAD) { "payload out of range: $payloadLen" }
        return byteArrayOf(
            VERSION.toByte(), type.toByte(),
            (payloadLen ushr 24).toByte(), (payloadLen ushr 16).toByte(),
            (payloadLen ushr 8).toByte(), payloadLen.toByte())
    }

    data class Header(val version: Int, val type: Int, val payloadLen: Int)

    fun parseHeader(b: ByteArray): Header {
        require(b.size == HEADER_SIZE) { "header must be 6 bytes" }
        val len = ((b[2].toInt() and 0xff) shl 24) or ((b[3].toInt() and 0xff) shl 16) or
            ((b[4].toInt() and 0xff) shl 8) or (b[5].toInt() and 0xff)
        require(len in 1..MAX_PAYLOAD) { "bad payload length: $len" }
        return Header(b[0].toInt() and 0xff, b[1].toInt() and 0xff, len)
    }

    /** The 8192-byte PeerInfo: type byte + data, zero-padded. */
    fun peerInfo(type: Int, data: ByteArray): ByteArray {
        require(data.size <= PEER_INFO_SIZE - 1) { "peer data too large" }
        val out = ByteArray(PEER_INFO_SIZE)
        out[0] = type.toByte()
        System.arraycopy(data, 0, out, 1, data.size)
        return out
    }

    /** Write a full framed packet (header + payload) and flush. */
    fun write(out: OutputStream, type: Int, payload: ByteArray) {
        out.write(header(type, payload.size))
        out.write(payload)
        out.flush()
    }

    /** Read one framed packet; returns the (header, payload). */
    fun read(input: DataInputStream): Pair<Header, ByteArray> {
        val hb = ByteArray(HEADER_SIZE); input.readFully(hb)
        val h = parseHeader(hb)
        val payload = ByteArray(h.payloadLen); input.readFully(payload)
        return h to payload
    }
}
