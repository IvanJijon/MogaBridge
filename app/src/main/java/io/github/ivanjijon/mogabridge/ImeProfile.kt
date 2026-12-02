package io.github.ivanjijon.mogabridge

import android.view.KeyEvent

/**
 * User-selectable IME output profiles.
 *
 * - [LETTERS] — printable keys (Search smoke-test / keyboard binds)
 * - [GAMEPAD] — classic Mode A IME defaults ([KeyEvent.KEYCODE_BUTTON_*], left D-pad, right WASD)
 * - [XBOX] — face labels → BUTTON_* 1:1 (same face codes as Gamepad)
 * - [NINTENDO] — A↔B and X↔Y so Nintendo muscle memory hits Xbox-coded emulators
 */
enum class ImeProfile(
    val title: String,
    val blurb: String,
) {
    NINTENDO(
        title = "Nintendo",
        blurb = "Face A↔B and X↔Y swapped onto BUTTON_*. Left D-pad, right WASD.",
    ),
    XBOX(
        title = "Xbox",
        blurb = "Face A/B/X/Y → BUTTON_A/B/X/Y (1:1). Left D-pad, right WASD.",
    ),
    GAMEPAD(
        title = "Gamepad",
        blurb = "Classic IME: BUTTON_* face, left D-pad, right WASD. Best for many emulators.",
    ),
    LETTERS(
        title = "Letters",
        blurb = "Types in text fields. Left WASD, right IJKL, face ZXCV.",
    );

    fun keyCode(line: MogaKeyMap.Line): Int = when (this) {
        LETTERS -> lettersCode(line)
        GAMEPAD, XBOX -> gamepadCode(line, nintendoFace = false)
        NINTENDO -> gamepadCode(line, nintendoFace = true)
    }

    private fun lettersCode(line: MogaKeyMap.Line): Int = when (line) {
        MogaKeyMap.Line.A -> KeyEvent.KEYCODE_Z
        MogaKeyMap.Line.B -> KeyEvent.KEYCODE_X
        MogaKeyMap.Line.X -> KeyEvent.KEYCODE_C
        MogaKeyMap.Line.Y -> KeyEvent.KEYCODE_V
        MogaKeyMap.Line.START -> KeyEvent.KEYCODE_ENTER
        MogaKeyMap.Line.SELECT -> KeyEvent.KEYCODE_DEL
        MogaKeyMap.Line.L1 -> KeyEvent.KEYCODE_Q
        MogaKeyMap.Line.R1 -> KeyEvent.KEYCODE_E
        MogaKeyMap.Line.LEFT_UP -> KeyEvent.KEYCODE_W
        MogaKeyMap.Line.LEFT_DOWN -> KeyEvent.KEYCODE_S
        MogaKeyMap.Line.LEFT_LEFT -> KeyEvent.KEYCODE_A
        MogaKeyMap.Line.LEFT_RIGHT -> KeyEvent.KEYCODE_D
        MogaKeyMap.Line.RIGHT_UP -> KeyEvent.KEYCODE_I
        MogaKeyMap.Line.RIGHT_DOWN -> KeyEvent.KEYCODE_K
        MogaKeyMap.Line.RIGHT_LEFT -> KeyEvent.KEYCODE_J
        MogaKeyMap.Line.RIGHT_RIGHT -> KeyEvent.KEYCODE_L
    }

    private fun gamepadCode(line: MogaKeyMap.Line, nintendoFace: Boolean): Int = when (line) {
        MogaKeyMap.Line.A ->
            if (nintendoFace) KeyEvent.KEYCODE_BUTTON_B else KeyEvent.KEYCODE_BUTTON_A

        MogaKeyMap.Line.B ->
            if (nintendoFace) KeyEvent.KEYCODE_BUTTON_A else KeyEvent.KEYCODE_BUTTON_B

        MogaKeyMap.Line.X ->
            if (nintendoFace) KeyEvent.KEYCODE_BUTTON_Y else KeyEvent.KEYCODE_BUTTON_X

        MogaKeyMap.Line.Y ->
            if (nintendoFace) KeyEvent.KEYCODE_BUTTON_X else KeyEvent.KEYCODE_BUTTON_Y

        MogaKeyMap.Line.START -> KeyEvent.KEYCODE_BUTTON_START
        MogaKeyMap.Line.SELECT -> KeyEvent.KEYCODE_BUTTON_SELECT
        MogaKeyMap.Line.L1 -> KeyEvent.KEYCODE_BUTTON_L1
        MogaKeyMap.Line.R1 -> KeyEvent.KEYCODE_BUTTON_R1
        MogaKeyMap.Line.LEFT_UP -> KeyEvent.KEYCODE_DPAD_UP
        MogaKeyMap.Line.LEFT_DOWN -> KeyEvent.KEYCODE_DPAD_DOWN
        MogaKeyMap.Line.LEFT_LEFT -> KeyEvent.KEYCODE_DPAD_LEFT
        MogaKeyMap.Line.LEFT_RIGHT -> KeyEvent.KEYCODE_DPAD_RIGHT
        MogaKeyMap.Line.RIGHT_UP -> KeyEvent.KEYCODE_W
        MogaKeyMap.Line.RIGHT_DOWN -> KeyEvent.KEYCODE_S
        MogaKeyMap.Line.RIGHT_LEFT -> KeyEvent.KEYCODE_A
        MogaKeyMap.Line.RIGHT_RIGHT -> KeyEvent.KEYCODE_D
    }
}
