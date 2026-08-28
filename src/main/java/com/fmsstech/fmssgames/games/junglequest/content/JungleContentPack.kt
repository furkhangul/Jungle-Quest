package com.fmsstech.fmssgames.games.junglequest.content

import com.fmsstech.fmssgames.core.model.GradeLevel
import com.fmsstech.fmssgames.games.junglequest.model.JungleChallenge
import com.fmsstech.fmssgames.games.junglequest.model.JungleGameMode
import com.fmsstech.fmssgames.games.junglequest.model.LanguageCode
import com.fmsstech.fmssgames.games.junglequest.model.SubjectType

/**
 * One subject's worth of challenges in one language. Language content is
 * authored per locale, never machine-translated from another pack —
 * `jungle_quest_steps.md` Section 15.
 */
data class JungleContentPack(
    val id: String,
    val version: Int,
    val language: LanguageCode,
    val subject: SubjectType,
    val supportedGrades: Set<GradeLevel>,
    val supportedModes: Set<JungleGameMode>,
    val challenges: List<JungleChallenge>
)
