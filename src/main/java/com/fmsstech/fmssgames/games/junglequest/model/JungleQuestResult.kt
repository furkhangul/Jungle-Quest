package com.fmsstech.fmssgames.games.junglequest.model

data class JunglePlayerResultSummary(
    val playerId: PlayerId,
    val checkpointsCompleted: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val bestStreak: Int,
    val totalScore: Int
) {
    val accuracyPercent: Int
        get() {
            val total = correctCount + wrongCount
            return if (total == 0) 0 else (correctCount * 100) / total
        }
}

/**
 * Final outcome of a session. [winner] is only meaningful for 1v1 and follows
 * the fairness order from `jungle_quest_steps.md` Section 24: more correct
 * answers, then fewer wrong answers, then more completed checkpoints — never
 * decided by speed alone. `null` means solo mode or a true tie.
 */
data class JungleQuestResult(
    val playerOne: JunglePlayerResultSummary,
    val playerTwo: JunglePlayerResultSummary?,
    val winner: PlayerId?
)
