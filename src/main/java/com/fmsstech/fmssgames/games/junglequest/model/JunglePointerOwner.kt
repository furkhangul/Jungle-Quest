package com.fmsstech.fmssgames.games.junglequest.model

/** Axis-aligned bounds in the same normalized `0f..1f` space as [com.fmsstech.fmssgames.games.junglequest.world.JungleWorldPoint]. */
data class NormalizedRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    fun contains(x: Float, y: Float): Boolean =
        x in left..right && y in top..bottom
}

/**
 * A 1v1 pointer keeps the [playerId] it started with even if it later moves
 * outside [startBounds] — a player can never resolve the other player's
 * target. See `jungle_quest_steps.md` Section 24.
 */
data class JunglePointerOwner(
    val pointerId: Long,
    val playerId: PlayerId,
    val startBounds: NormalizedRect
)
