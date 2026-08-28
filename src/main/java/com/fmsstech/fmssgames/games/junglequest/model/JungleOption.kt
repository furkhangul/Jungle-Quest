package com.fmsstech.fmssgames.games.junglequest.model

import com.fmsstech.fmssgames.core.model.LocalizedText

/**
 * A single answer choice belonging to a [JungleChallenge]. [accessibilityLabel]
 * must be content-based ("Second option, 24"), never position-based ("left
 * gate") — see `jungle_quest_steps.md` Section 16.
 */
data class JungleOption(
    val id: String,
    val content: JungleAnswerContent,
    val accessibilityLabel: LocalizedText
)
