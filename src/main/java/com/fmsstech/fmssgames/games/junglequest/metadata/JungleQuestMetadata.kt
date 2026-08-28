package com.fmsstech.fmssgames.games.junglequest.metadata

import com.fmsstech.fmssgames.core.game.api.GameIcon
import com.fmsstech.fmssgames.core.game.api.GameMetadata
import com.fmsstech.fmssgames.core.game.api.GameSettingDefinition
import com.fmsstech.fmssgames.core.game.api.GameSettingDefinition.SingleChoice.ChoiceOption
import com.fmsstech.fmssgames.core.model.GradeLevel
import com.fmsstech.fmssgames.core.model.LocalizedText
import com.fmsstech.fmssgames.games.junglequest.R
import com.fmsstech.fmssgames.games.junglequest.configuration.JungleQuestSettingKeys

/**
 * Static [GameMetadata] for Orman Keşif Macerası / Jungle Quest — never
 * depends on runtime state (`jungle_quest_steps.md` Section 27).
 *
 * [GameMetadata.supportedGrades] only lists grades that actually have
 * shipped content ([com.fmsstech.fmssgames.games.junglequest.content.JungleContentLibrary]
 * covers PRESCHOOL–GRADE_2) — `jungle_quest_steps.md` Section 2 is explicit
 * that a game must never claim grade support it cannot back with real
 * content, even though the architecture is built to extend to GRADE_5.
 *
 * Only Math and Language ship content in V1 — see the `SUBJECT` setting's
 * option list below and `games/jungle-quest/README.md` known limitations.
 */
object JungleQuestMetadata {

    private val settings: List<GameSettingDefinition> = listOf(
        GameSettingDefinition.SingleChoice(
            key = JungleQuestSettingKeys.SUBJECT,
            label = LocalizedText.Resource(R.string.game_jungle_quest_setting_subject_label),
            options = listOf(
                ChoiceOption("MATH", LocalizedText.Resource(R.string.game_jungle_quest_setting_subject_math)),
                ChoiceOption("LANGUAGE", LocalizedText.Resource(R.string.game_jungle_quest_setting_subject_language)),
                ChoiceOption("MIXED", LocalizedText.Resource(R.string.game_jungle_quest_setting_subject_mixed))
            ),
            defaultOptionKey = "MATH"
        ),
        GameSettingDefinition.SingleChoice(
            key = JungleQuestSettingKeys.PLAYER_MODE,
            label = LocalizedText.Resource(R.string.game_jungle_quest_setting_player_mode_label),
            options = listOf(
                ChoiceOption("SOLO", LocalizedText.Resource(R.string.game_jungle_quest_setting_player_mode_solo)),
                ChoiceOption("ONE_VS_ONE", LocalizedText.Resource(R.string.game_jungle_quest_setting_player_mode_one_vs_one))
            ),
            defaultOptionKey = "SOLO"
        ),
        GameSettingDefinition.SingleChoice(
            key = JungleQuestSettingKeys.DIFFICULTY,
            label = LocalizedText.Resource(R.string.game_jungle_quest_setting_difficulty_label),
            options = listOf(
                ChoiceOption("EASY", LocalizedText.Resource(R.string.game_jungle_quest_setting_difficulty_easy)),
                ChoiceOption("MEDIUM", LocalizedText.Resource(R.string.game_jungle_quest_setting_difficulty_medium)),
                ChoiceOption("HARD", LocalizedText.Resource(R.string.game_jungle_quest_setting_difficulty_hard))
            ),
            defaultOptionKey = "EASY"
        ),
        GameSettingDefinition.SingleChoice(
            key = JungleQuestSettingKeys.OPTION_COUNT,
            label = LocalizedText.Resource(R.string.game_jungle_quest_setting_option_count_label),
            options = listOf(2, 3, 4).map { count ->
                ChoiceOption(count.toString(), LocalizedText.Plural(R.plurals.game_jungle_quest_setting_option_count_option, count, listOf(count)))
            } + ChoiceOption("MIXED", LocalizedText.Resource(R.string.game_jungle_quest_setting_option_count_mixed)),
            defaultOptionKey = "3"
        ),
        GameSettingDefinition.SingleChoice(
            key = JungleQuestSettingKeys.CHECKPOINT_COUNT,
            label = LocalizedText.Resource(R.string.game_jungle_quest_setting_checkpoint_count_label),
            options = listOf(5, 10, 15).map { count ->
                ChoiceOption(count.toString(), LocalizedText.Plural(R.plurals.game_jungle_quest_setting_checkpoint_count_option, count, listOf(count)))
            },
            defaultOptionKey = "5"
        ),
        GameSettingDefinition.SingleChoice(
            key = JungleQuestSettingKeys.TIME_LIMIT_SECONDS,
            label = LocalizedText.Resource(R.string.game_jungle_quest_setting_time_limit_label),
            options = listOf(
                ChoiceOption("0", LocalizedText.Resource(R.string.game_jungle_quest_setting_time_limit_untimed))
            ) + listOf(60, 90, 120, 180).map { seconds ->
                ChoiceOption(seconds.toString(), LocalizedText.Plural(R.plurals.game_jungle_quest_setting_time_limit_option, seconds, listOf(seconds)))
            },
            defaultOptionKey = "0"
        ),
        GameSettingDefinition.Toggle(
            key = JungleQuestSettingKeys.EFFECTS_ENABLED,
            label = LocalizedText.Resource(R.string.game_jungle_quest_setting_effects_label),
            defaultValue = true
        ),
        GameSettingDefinition.Toggle(
            key = JungleQuestSettingKeys.HINTS_ENABLED,
            label = LocalizedText.Resource(R.string.game_jungle_quest_setting_hints_label),
            defaultValue = true
        )
    )

    val value = GameMetadata(
        id = "jungle_quest",
        title = LocalizedText.Resource(R.string.game_jungle_quest_title),
        shortDescription = LocalizedText.Resource(R.string.game_jungle_quest_description),
        icon = GameIcon.Vector(R.drawable.ic_game_jungle_quest),
        category = LocalizedText.Resource(R.string.game_jungle_quest_category),
        supportedGrades = setOf(
            GradeLevel.PRESCHOOL,
            GradeLevel.GRADE_1,
            GradeLevel.GRADE_2
        ),
        estimatedDuration = LocalizedText.Resource(R.string.game_jungle_quest_duration),
        howToPlaySteps = listOf(
            LocalizedText.Resource(R.string.game_jungle_quest_how_1),
            LocalizedText.Resource(R.string.game_jungle_quest_how_2),
            LocalizedText.Resource(R.string.game_jungle_quest_how_3),
            LocalizedText.Resource(R.string.game_jungle_quest_how_4),
            LocalizedText.Resource(R.string.game_jungle_quest_how_5)
        ),
        settings = settings,
        sortOrder = 50,
        enabled = true
    )
}
