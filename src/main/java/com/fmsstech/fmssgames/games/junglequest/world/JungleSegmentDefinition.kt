package com.fmsstech.fmssgames.games.junglequest.world

import com.fmsstech.fmssgames.games.junglequest.model.JungleLaneId

/**
 * A reusable modular scene segment. There is no open-world map (`jungle_quest_steps.md`
 * Section 5) — a checkpoint simply picks one segment and places its answer
 * gates at [targetAnchors].
 */
data class JungleSegmentDefinition(
    val id: String,
    val type: JungleSegmentType,
    val explorerStart: JungleWorldPoint,
    val explorerFinish: JungleWorldPoint,
    val targetAnchors: Map<JungleLaneId, JungleWorldPoint>
)
