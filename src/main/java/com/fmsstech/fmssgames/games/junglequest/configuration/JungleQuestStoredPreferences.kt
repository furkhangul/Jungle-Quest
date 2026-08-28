package com.fmsstech.fmssgames.games.junglequest.configuration

import com.fmsstech.fmssgames.games.junglequest.model.JungleMascot
import com.fmsstech.fmssgames.games.junglequest.model.SubjectType

data class JungleQuestStoredPreferences(
    val subject: SubjectType?,
    val playerMode: JunglePlayerMode?,
    val difficulty: JungleDifficulty?,
    val optionCount: Int?,
    val checkpointCount: Int?,
    val timeLimitSeconds: Int?,
    val effectsEnabled: Boolean?,
    val hintsEnabled: Boolean?,
    val mascot: JungleMascot?
)
