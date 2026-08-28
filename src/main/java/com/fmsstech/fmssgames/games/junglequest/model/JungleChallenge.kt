package com.fmsstech.fmssgames.games.junglequest.model

import com.fmsstech.fmssgames.core.model.GradeLevel
import com.fmsstech.fmssgames.core.model.LocalizedText
import com.fmsstech.fmssgames.games.junglequest.configuration.JungleDifficulty

/**
 * A single learning task at a checkpoint. Correctness is always ID-based —
 * never derived from screen position, lane, or locale (`jungle_quest_steps.md`
 * Section 12.1, the single most critical rule in this module).
 */
sealed interface JungleChallenge {
    val id: String
    val supportedGrades: Set<GradeLevel>
    val mode: JungleGameMode
    val prompt: LocalizedText
    val options: List<JungleOption>
    val difficulty: JungleDifficulty

    data class ChooseOne(
        override val id: String,
        override val supportedGrades: Set<GradeLevel>,
        override val mode: JungleGameMode,
        override val prompt: LocalizedText,
        override val options: List<JungleOption>,
        override val difficulty: JungleDifficulty,
        val correctOptionId: String
    ) : JungleChallenge

    data class ChooseMany(
        override val id: String,
        override val supportedGrades: Set<GradeLevel>,
        override val mode: JungleGameMode,
        override val prompt: LocalizedText,
        override val options: List<JungleOption>,
        override val difficulty: JungleDifficulty,
        val correctOptionIds: Set<String>
    ) : JungleChallenge

    data class Sequence(
        override val id: String,
        override val supportedGrades: Set<GradeLevel>,
        override val mode: JungleGameMode,
        override val prompt: LocalizedText,
        override val options: List<JungleOption>,
        override val difficulty: JungleDifficulty,
        val expectedOrder: List<String>
    ) : JungleChallenge

    data class FindMismatch(
        override val id: String,
        override val supportedGrades: Set<GradeLevel>,
        override val mode: JungleGameMode,
        override val prompt: LocalizedText,
        override val options: List<JungleOption>,
        override val difficulty: JungleDifficulty,
        val mismatchOptionId: String
    ) : JungleChallenge
}
