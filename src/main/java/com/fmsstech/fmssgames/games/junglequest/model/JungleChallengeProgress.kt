package com.fmsstech.fmssgames.games.junglequest.model

/** In-progress selection state for [JungleChallenge.ChooseOne]/[JungleChallenge.ChooseMany]/[JungleChallenge.FindMismatch]. */
data class JungleChallengeProgress(
    val selectedTargetIds: Set<String> = emptySet(),
    val attempts: Int = 0
)
