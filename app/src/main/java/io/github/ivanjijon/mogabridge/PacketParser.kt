package io.github.ivanjijon.mogabridge

/**
 * Parses raw 12-byte MOGA Pocket packets into a structured [MogaState].
 *
 * Pocket frame layout (Pocket has **two analog sticks**, not a Pro D-pad):
 *
 *   Byte  0 : 0x7A      — header
 *   Byte  1 : 0x0C      — length 12
 *   Byte  2 : code      — 0x61 = 97 (init), 0x64 = 100 (state)
 *   Byte  3 : player    — usually 1
 *   Byte  4 : buttons   — Y=0x01 B=0x02 A=0x04 X=0x08 Start=0x10 Select=0x20 L=0x40 R=0x80
 *   Byte  5 : stick hats — left U/D/L/R = 0x01/02/04/08; right U/D/L/R = 0x10/20/40/80
 *   Byte  6–7 : left stick X/Y   (signed, 0 = centre)
 *   Byte  8–9 : right stick X/Y  (signed, 0 = centre)
 *   Byte 10 : reserved
 *   Byte 11 : XOR checksum of bytes 0–10
 */

/** Snapshot of the full controller state decoded from one packet. */
data class MogaState(
    val a: Boolean = false,
    val b: Boolean = false,
    val x: Boolean = false,
    val y: Boolean = false,
    val start: Boolean = false,
    val select: Boolean = false,
    val lBumper: Boolean = false,
    val rBumper: Boolean = false,
    /** Left stick digital hat (byte 5 low nibble) — what the UI used to call “D-pad”. */
    val leftUp: Boolean = false,
    val leftDown: Boolean = false,
    val leftLeft: Boolean = false,
    val leftRight: Boolean = false,
    /** Right stick digital hat (byte 5 high nibble). */
    val rightUp: Boolean = false,
    val rightDown: Boolean = false,
    val rightLeft: Boolean = false,
    val rightRight: Boolean = false,
    val leftX: Int = 0,   // –128 … 127
    val leftY: Int = 0,
    val rightX: Int = 0,
    val rightY: Int = 0,
)

object PacketParser {

    const val PACKET_SIZE = 12
    private const val HEADER = 0x7A
    private const val LENGTH = 0x0C

    const val CODE_INIT_ACK = 0x61
    const val CODE_STATE = 0x64

    private const val BIT_Y = 0x01
    private const val BIT_B = 0x02
    private const val BIT_A = 0x04
    private const val BIT_X = 0x08
    private const val BIT_START = 0x10
    private const val BIT_SELECT = 0x20
    private const val BIT_LBUMPER = 0x40
    private const val BIT_RBUMPER = 0x80

    private const val BIT_LEFT_UP = 0x01
    private const val BIT_LEFT_DOWN = 0x02
    private const val BIT_LEFT_LEFT = 0x04
    private const val BIT_LEFT_RIGHT = 0x08
    private const val BIT_RIGHT_UP = 0x10
    private const val BIT_RIGHT_DOWN = 0x20
    private const val BIT_RIGHT_LEFT = 0x40
    private const val BIT_RIGHT_RIGHT = 0x80

    fun parse(data: ByteArray, offset: Int = 0): MogaState? {
        if (data.size < offset + PACKET_SIZE) return null
        if (data[offset].toInt() and 0xFF != HEADER) return null
        if (data[offset + 1].toInt() and 0xFF != LENGTH) return null

        var xor = 0
        for (i in 0 until PACKET_SIZE - 1) xor = xor xor (data[offset + i].toInt() and 0xFF)
        if (xor != (data[offset + PACKET_SIZE - 1].toInt() and 0xFF)) return null

        val buttons = data[offset + 4].toInt() and 0xFF
        val hats = data[offset + 5].toInt() and 0xFF

        return MogaState(
            a = buttons and BIT_A != 0,
            b = buttons and BIT_B != 0,
            x = buttons and BIT_X != 0,
            y = buttons and BIT_Y != 0,
            start = buttons and BIT_START != 0,
            select = buttons and BIT_SELECT != 0,
            lBumper = buttons and BIT_LBUMPER != 0,
            rBumper = buttons and BIT_RBUMPER != 0,
            leftUp = hats and BIT_LEFT_UP != 0,
            leftDown = hats and BIT_LEFT_DOWN != 0,
            leftLeft = hats and BIT_LEFT_LEFT != 0,
            leftRight = hats and BIT_LEFT_RIGHT != 0,
            rightUp = hats and BIT_RIGHT_UP != 0,
            rightDown = hats and BIT_RIGHT_DOWN != 0,
            rightLeft = hats and BIT_RIGHT_LEFT != 0,
            rightRight = hats and BIT_RIGHT_RIGHT != 0,
            leftX = data[offset + 6].toInt(),
            leftY = data[offset + 7].toInt(),
            rightX = data[offset + 8].toInt(),
            rightY = data[offset + 9].toInt(),
        )
    }
}
