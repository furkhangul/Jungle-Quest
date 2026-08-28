package com.fmsstech.fmssgames.games.junglequest.model

/** Outcome of scoring a single answer. Streak resets to 0 on a wrong answer. */
data class ScoreResult(
    val pointsAwarded: Int,
    val newStreak: Int,
    val newBestStreak: Int
)
