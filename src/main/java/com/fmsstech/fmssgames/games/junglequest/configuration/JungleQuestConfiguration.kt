package com.fmsstech.fmssgames.games.junglequest.configuration

import com.fmsstech.fmssgames.core.model.GradeLevel
import com.fmsstech.fmssgames.games.junglequest.model.SubjectType

/**
 * Resolved teacher settings for a single play session. Built from
 * [com.fmsstech.fmssgames.core.game.api.GameLaunchConfiguration] by
 * [JungleQuestSettingsMapper] — never constructed directly by UI code.
 *
 * [grade] is always `null` for now: [com.fmsstech.fmssgames.core.game.api.GamePlugin.GameContent]
 * does not currently receive the teacher's selected grade, only settings —
 * passing the student's grade down would require a `core:game-api` contract
 * change (Common Module Change Protocol). `null` means "no further narrowing",
 * matching the project-wide "All Grades" convention (identical precedent in
 * `BodyBuilderSettingsMapper` / `CategoryFlowSettingsMapper`).
 */
data class JungleQuestConfiguration(
    val grade: GradeLevel?,
    val subject: SubjectType,
    val playerMode: JunglePlayerMode,
    val difficulty: JungleDifficulty,
    /** `null` means "Mixed" — every authored option count is eligible, none are trimmed. */
    val optionCount: Int?,
    val checkpointCount: Int,
    val sessionLength: JungleSessionLength,
    val effectsEnabled: Boolean,
    val hintsEnabled: Boolean
)
