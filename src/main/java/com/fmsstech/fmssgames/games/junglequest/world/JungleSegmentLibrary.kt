package com.fmsstech.fmssgames.games.junglequest.world

import com.fmsstech.fmssgames.games.junglequest.model.JungleLaneId

/**
 * Fixed set of reusable modular scene segments (`jungle_quest_steps.md`
 * Section 5) — there is no open-world map, so `JungleSessionBuilder` just
 * cycles through these for each checkpoint. Anchors are defined for up to
 * 4 lanes since `optionCount` never exceeds 4.
 */
object JungleSegmentLibrary {

    private val laneAnchorsFor4 = mapOf(
        JungleLaneId("lane_0") to JungleWorldPoint(0.20f, 0.55f),
        JungleLaneId("lane_1") to JungleWorldPoint(0.40f, 0.55f),
        JungleLaneId("lane_2") to JungleWorldPoint(0.60f, 0.55f),
        JungleLaneId("lane_3") to JungleWorldPoint(0.80f, 0.55f)
    )

    val travelSegments: List<JungleSegmentDefinition> = listOf(
        JungleSegmentDefinition(
            id = "segment_forest_path",
            type = JungleSegmentType.FOREST_PATH,
            explorerStart = JungleWorldPoint(0.06f, 0.85f),
            explorerFinish = JungleWorldPoint(0.94f, 0.85f),
            targetAnchors = laneAnchorsFor4
        ),
        JungleSegmentDefinition(
            id = "segment_river_crossing",
            type = JungleSegmentType.RIVER_CROSSING,
            explorerStart = JungleWorldPoint(0.06f, 0.85f),
            explorerFinish = JungleWorldPoint(0.94f, 0.85f),
            targetAnchors = laneAnchorsFor4
        ),
        JungleSegmentDefinition(
            id = "segment_stone_gate",
            type = JungleSegmentType.STONE_GATE,
            explorerStart = JungleWorldPoint(0.06f, 0.85f),
            explorerFinish = JungleWorldPoint(0.94f, 0.85f),
            targetAnchors = laneAnchorsFor4
        ),
        JungleSegmentDefinition(
            id = "segment_canopy_trail",
            type = JungleSegmentType.CANOPY_TRAIL,
            explorerStart = JungleWorldPoint(0.06f, 0.85f),
            explorerFinish = JungleWorldPoint(0.94f, 0.85f),
            targetAnchors = laneAnchorsFor4
        ),
        JungleSegmentDefinition(
            id = "segment_flower_field",
            type = JungleSegmentType.FLOWER_FIELD,
            explorerStart = JungleWorldPoint(0.06f, 0.85f),
            explorerFinish = JungleWorldPoint(0.94f, 0.85f),
            targetAnchors = laneAnchorsFor4
        )
    )

    val finishSegment: JungleSegmentDefinition = JungleSegmentDefinition(
        id = "segment_finish_clearing",
        type = JungleSegmentType.FINISH_CLEARING,
        explorerStart = JungleWorldPoint(0.06f, 0.85f),
        explorerFinish = JungleWorldPoint(0.94f, 0.85f),
        targetAnchors = laneAnchorsFor4
    )

    /** Deterministically cycles through [travelSegments], using [finishSegment] for the last checkpoint. */
    fun segmentFor(checkpointIndex: Int, isLastCheckpoint: Boolean): JungleSegmentDefinition =
        if (isLastCheckpoint) finishSegment else travelSegments[checkpointIndex % travelSegments.size]
}
