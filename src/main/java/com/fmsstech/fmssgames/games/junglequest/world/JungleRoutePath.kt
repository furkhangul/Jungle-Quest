package com.fmsstech.fmssgames.games.junglequest.world

import com.fmsstech.fmssgames.games.junglequest.model.JungleLaneId

/**
 * A predefined path the explorer animates along after a correct answer —
 * no real pathfinding algorithm (`jungle_quest_steps.md` Section 5). The UI
 * drives an animation `0f..1f` across [points]; this class never changes
 * under Arabic RTL.
 */
data class JungleRoutePath(
    val id: String,
    val points: List<JungleWorldPoint>,
    val targetLaneId: JungleLaneId
)
