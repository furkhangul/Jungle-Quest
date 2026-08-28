package com.fmsstech.fmssgames.games.junglequest.model

/**
 * A two-operand arithmetic expression shown via `ArithmeticExpressionView` (never
 * raw string concatenation — required for correct Arabic BiDi rendering, see
 * `jungle_quest_steps.md` Section 12.1). The result is computed by
 * `com.fmsstech.fmssgames.games.junglequest.engine.evaluate`, never by the UI.
 */
data class ArithmeticExpression(
    val first: Long,
    val operator: ArithmeticOperator,
    val second: Long
)
