package com.fmsstech.fmssgames.games.junglequest.model

import com.fmsstech.fmssgames.games.junglequest.world.JungleSegmentDefinition

/** One stop along the trail: a scene segment paired with a learning challenge and its answer gates. */
data class JungleCheckpoint(
    val id: String,
    val segment: JungleSegmentDefinition,
    val challenge: JungleChallenge,
    val answerTargets: List<JungleAnswerTarget>,
    val completionState: JungleCheckpointState
)
