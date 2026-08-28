package com.fmsstech.fmssgames.games.junglequest.presentation

import com.fmsstech.fmssgames.games.junglequest.model.JungleChallengeProgress
import com.fmsstech.fmssgames.games.junglequest.model.JungleSequenceProgress
import com.fmsstech.fmssgames.games.junglequest.model.PlayerId

/**
 * One explorer's independent progress through the shared checkpoint list
 * (`jungle_quest_steps.md` Section 24 — 1v1 explorers advance independently,
 * not in lockstep). Solo sessions only ever populate [PlayerId.PLAYER_ONE].
 */
data class JunglePlayerRuntimeState(
    val playerId: PlayerId,
    val checkpointIndex: Int = 0,
    val checkpointPhase: JungleCheckpointPhase = JungleCheckpointPhase.AWAITING_INPUT,
    val selection: JungleChallengeProgress = JungleChallengeProgress(),
    val sequenceSelection: JungleSequenceProgress = JungleSequenceProgress(),
    val hintDisabledOptionIds: Set<String> = emptySet(),
    val lastAnswerCorrect: Boolean? = null,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val score: Int = 0
) {
    fun isFinished(totalCheckpoints: Int): Boolean = checkpointIndex >= totalCheckpoints
}
