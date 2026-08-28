package com.fmsstech.fmssgames.games.junglequest.engine

import com.fmsstech.fmssgames.games.junglequest.model.JungleEvaluation
import com.fmsstech.fmssgames.games.junglequest.model.ScoreResult

/**
 * V1 scoring table (`jungle_quest_steps.md` Section 7). A wrong answer never
 * subtracts points — it awards 0 and resets the streak. Per-mode bonuses from
 * the source analysis (sequence-perfect +15, bridge-complete +20, etc.) are
 * collapsed into the uniform per-attempt score plus [checkpointCompletionBonus]
 * for V1 — see `games/jungle-quest/README.md` known limitations.
 */
object ScoreCalculator {

    private const val FIRST_ATTEMPT_POINTS = 15
    private const val SECOND_ATTEMPT_POINTS = 10
    private const val LATER_ATTEMPT_POINTS = 5
    private const val STREAK_BONUS_AT_3 = 5
    private const val STREAK_BONUS_AT_5 = 10
    const val CHECKPOINT_COMPLETION_BONUS = 20

    fun score(evaluation: JungleEvaluation, attemptNumber: Int, currentStreak: Int, currentBestStreak: Int): ScoreResult {
        if (evaluation !is JungleEvaluation.Correct) {
            return ScoreResult(pointsAwarded = 0, newStreak = 0, newBestStreak = currentBestStreak)
        }

        val base = when {
            attemptNumber <= 1 -> FIRST_ATTEMPT_POINTS
            attemptNumber == 2 -> SECOND_ATTEMPT_POINTS
            else -> LATER_ATTEMPT_POINTS
        }
        val newStreak = currentStreak + 1
        val streakBonus = when (newStreak) {
            5 -> STREAK_BONUS_AT_5
            3 -> STREAK_BONUS_AT_3
            else -> 0
        }

        return ScoreResult(
            pointsAwarded = base + streakBonus,
            newStreak = newStreak,
            newBestStreak = maxOf(currentBestStreak, newStreak)
        )
    }
}
