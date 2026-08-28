package com.fmsstech.fmssgames.games.junglequest.engine

import com.fmsstech.fmssgames.games.junglequest.model.JungleChallenge
import com.fmsstech.fmssgames.games.junglequest.model.JungleChallengeProgress
import com.fmsstech.fmssgames.games.junglequest.model.JungleEvaluation
import com.fmsstech.fmssgames.games.junglequest.model.JungleSequenceProgress

/**
 * Central matching engine (`jungle_quest_steps.md` Section 7). Correctness is
 * always ID-based — never derived from [com.fmsstech.fmssgames.games.junglequest.model.JungleLaneId]
 * or any screen position.
 */
object JungleChallengeEvaluator {

    fun evaluateSelection(challenge: JungleChallenge, progress: JungleChallengeProgress): JungleEvaluation {
        val selected = progress.selectedTargetIds
        if (selected.isEmpty()) return JungleEvaluation.Incomplete

        return when (challenge) {
            is JungleChallenge.ChooseOne -> {
                val choice = selected.first()
                if (choice == challenge.correctOptionId) {
                    JungleEvaluation.Correct(setOf(choice))
                } else {
                    JungleEvaluation.Incorrect
                }
            }

            is JungleChallenge.ChooseMany -> {
                val wrongSelected = selected - challenge.correctOptionIds
                when {
                    wrongSelected.isNotEmpty() -> JungleEvaluation.Incorrect
                    selected == challenge.correctOptionIds -> JungleEvaluation.Correct(challenge.correctOptionIds)
                    else -> JungleEvaluation.Incomplete
                }
            }

            is JungleChallenge.FindMismatch -> {
                val choice = selected.first()
                if (choice == challenge.mismatchOptionId) {
                    JungleEvaluation.Correct(setOf(choice))
                } else {
                    JungleEvaluation.Incorrect
                }
            }

            is JungleChallenge.Sequence -> error(
                "JungleChallenge.Sequence must be evaluated with evaluateSequence(), not evaluateSelection()"
            )
        }
    }

    fun evaluateSequence(challenge: JungleChallenge.Sequence, progress: JungleSequenceProgress): JungleEvaluation {
        val selected = progress.selectedInOrder
        if (selected.isEmpty()) return JungleEvaluation.Incomplete

        selected.forEachIndexed { index, id ->
            if (id != challenge.expectedOrder.getOrNull(index)) return JungleEvaluation.Incorrect
        }

        return if (selected.size == challenge.expectedOrder.size) {
            JungleEvaluation.Correct(challenge.expectedOrder.toSet())
        } else {
            JungleEvaluation.Incomplete
        }
    }
}
