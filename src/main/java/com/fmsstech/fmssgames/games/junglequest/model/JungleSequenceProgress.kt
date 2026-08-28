package com.fmsstech.fmssgames.games.junglequest.model

/** In-progress ordered selection state for [JungleChallenge.Sequence]. */
data class JungleSequenceProgress(
    val selectedInOrder: List<String> = emptyList(),
    val attempts: Int = 0
)
