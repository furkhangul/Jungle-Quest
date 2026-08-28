package com.fmsstech.fmssgames.games.junglequest.model

/**
 * An exact fraction — never represented as Float/Double (`jungle_quest_steps.md`
 * Section 4 / Section 12.1 BiDi rule). Rendered via `FractionLabel`, never raw
 * string concatenation.
 */
data class Fraction(
    val numerator: Int,
    val denominator: Int
) {
    init {
        require(denominator > 0) { "Fraction denominator must be > 0, was $denominator" }
    }
}
