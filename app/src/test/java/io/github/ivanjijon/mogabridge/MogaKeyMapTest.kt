package io.github.ivanjijon.mogabridge

import android.view.KeyEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MogaKeyMapTest {

    @Test
    fun faceButtonsMapDirectly() {
        val pressed = MogaKeyMap.pressed(MogaState(a = true, start = true))
        assertTrue(pressed.getValue(MogaKeyMap.Line.A))
        assertTrue(pressed.getValue(MogaKeyMap.Line.START))
        assertFalse(pressed.getValue(MogaKeyMap.Line.B))
    }

    @Test
    fun leftAnalogPastThresholdCountsAsWasdLines() {
        val pressed = MogaKeyMap.pressed(MogaState(leftX = 80, leftY = -80))
        assertTrue(pressed.getValue(MogaKeyMap.Line.LEFT_RIGHT))
        assertTrue(pressed.getValue(MogaKeyMap.Line.LEFT_DOWN))
        assertFalse(pressed.getValue(MogaKeyMap.Line.LEFT_LEFT))
        assertFalse(pressed.getValue(MogaKeyMap.Line.LEFT_UP))
    }

    @Test
    fun analogBelowThresholdIgnored() {
        val pressed = MogaKeyMap.pressed(MogaState(leftX = 10, rightY = 10))
        assertFalse(pressed.getValue(MogaKeyMap.Line.LEFT_RIGHT))
        assertFalse(pressed.getValue(MogaKeyMap.Line.RIGHT_UP))
    }

    @Test
    fun lettersProfileUsesWasdOnLeftStick() {
        assertEquals(KeyEvent.KEYCODE_W, ImeProfile.LETTERS.keyCode(MogaKeyMap.Line.LEFT_UP))
        assertEquals(KeyEvent.KEYCODE_Z, ImeProfile.LETTERS.keyCode(MogaKeyMap.Line.A))
    }

    @Test
    fun gamepadAndXboxAreOneToOneFace() {
        assertEquals(
            KeyEvent.KEYCODE_BUTTON_A,
            ImeProfile.GAMEPAD.keyCode(MogaKeyMap.Line.A)
        )
        assertEquals(
            KeyEvent.KEYCODE_BUTTON_A,
            ImeProfile.XBOX.keyCode(MogaKeyMap.Line.A)
        )
        assertEquals(
            KeyEvent.KEYCODE_DPAD_UP,
            ImeProfile.GAMEPAD.keyCode(MogaKeyMap.Line.LEFT_UP)
        )
        assertEquals(
            KeyEvent.KEYCODE_W,
            ImeProfile.GAMEPAD.keyCode(MogaKeyMap.Line.RIGHT_UP)
        )
    }

    @Test
    fun nintendoSwapsFaceButtons() {
        assertEquals(
            KeyEvent.KEYCODE_BUTTON_B,
            ImeProfile.NINTENDO.keyCode(MogaKeyMap.Line.A)
        )
        assertEquals(
            KeyEvent.KEYCODE_BUTTON_A,
            ImeProfile.NINTENDO.keyCode(MogaKeyMap.Line.B)
        )
        assertEquals(
            KeyEvent.KEYCODE_BUTTON_Y,
            ImeProfile.NINTENDO.keyCode(MogaKeyMap.Line.X)
        )
        assertEquals(
            KeyEvent.KEYCODE_BUTTON_X,
            ImeProfile.NINTENDO.keyCode(MogaKeyMap.Line.Y)
        )
    }
}
