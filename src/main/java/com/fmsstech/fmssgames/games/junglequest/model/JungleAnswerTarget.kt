package com.fmsstech.fmssgames.games.junglequest.model

import com.fmsstech.fmssgames.core.model.LocalizedText

/** The tappable gate/card presenting one [JungleOption] at a checkpoint. */
data class JungleAnswerTarget(
    val id: String,
    val content: JungleAnswerContent,
    val laneId: JungleLaneId,
    val state: JungleAnswerTargetState,
    val accessibilityLabel: LocalizedText
)
