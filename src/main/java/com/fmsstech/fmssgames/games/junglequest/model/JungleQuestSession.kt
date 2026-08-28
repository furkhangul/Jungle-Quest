package com.fmsstech.fmssgames.games.junglequest.model

import com.fmsstech.fmssgames.games.junglequest.configuration.JungleQuestConfiguration

/**
 * The deterministic, pre-built checkpoint sequence for one play-through.
 * Built once by `JungleSessionBuilder`; content never reshuffles mid-game.
 */
data class JungleQuestSession(
    val id: String,
    val packId: String,
    val checkpoints: List<JungleCheckpoint>,
    val configuration: JungleQuestConfiguration
)
