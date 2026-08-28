package com.fmsstech.fmssgames.games.junglequest.world

/**
 * A point in the normalized `0f..1f` jungle field coordinate space — never a
 * pixel value. Used for visual placement only; never part of answer
 * correctness (`jungle_quest_steps.md` Section 12.1).
 */
data class JungleWorldPoint(val x: Float, val y: Float) {
    init {
        require(x in 0f..1f) { "x must be in 0f..1f, was $x" }
        require(y in 0f..1f) { "y must be in 0f..1f, was $y" }
    }
}
