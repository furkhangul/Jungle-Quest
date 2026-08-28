package com.fmsstech.fmssgames.games.junglequest.model

/** Per-player progress within a session. Solo sessions only populate [PlayerId.PLAYER_ONE]. */
data class JunglePlayerState(
    val playerId: PlayerId,
    val checkpointIndex: Int = 0,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val score: Int = 0
)
