package io.github.ivanjijon.mogabridge

/**
 * Logical pad lines → pressed/released. Keycodes come from [ImeProfile].
 */
object MogaKeyMap {
    const val AXIS_THRESHOLD = 42

    enum class Line {
        A, B, X, Y,
        START, SELECT,
        L1, R1,
        LEFT_UP, LEFT_DOWN, LEFT_LEFT, LEFT_RIGHT,
        RIGHT_UP, RIGHT_DOWN, RIGHT_LEFT, RIGHT_RIGHT,
    }

    fun pressed(state: MogaState): Map<Line, Boolean> = mapOf(
        Line.A to state.a,
        Line.B to state.b,
        Line.X to state.x,
        Line.Y to state.y,
        Line.START to state.start,
        Line.SELECT to state.select,
        Line.L1 to state.lBumper,
        Line.R1 to state.rBumper,
        Line.LEFT_UP to (state.leftUp || state.leftY > AXIS_THRESHOLD),
        Line.LEFT_DOWN to (state.leftDown || state.leftY < -AXIS_THRESHOLD),
        Line.LEFT_LEFT to (state.leftLeft || state.leftX < -AXIS_THRESHOLD),
        Line.LEFT_RIGHT to (state.leftRight || state.leftX > AXIS_THRESHOLD),
        Line.RIGHT_UP to (state.rightUp || state.rightY > AXIS_THRESHOLD),
        Line.RIGHT_DOWN to (state.rightDown || state.rightY < -AXIS_THRESHOLD),
        Line.RIGHT_LEFT to (state.rightLeft || state.rightX < -AXIS_THRESHOLD),
        Line.RIGHT_RIGHT to (state.rightRight || state.rightX > AXIS_THRESHOLD),
    )
}
