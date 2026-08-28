package com.fmsstech.fmssgames.games.junglequest.configuration

import com.fmsstech.fmssgames.core.game.api.GameLaunchConfiguration
import com.fmsstech.fmssgames.core.model.GradeLevel
import com.fmsstech.fmssgames.games.junglequest.model.SubjectType
import javax.inject.Inject

private const val DEFAULT_OPTION_COUNT = 3
private const val DEFAULT_CHECKPOINT_COUNT = 5

/**
 * Resolves the app's raw [GameLaunchConfiguration] (a flat string/boolean map)
 * into the strongly-typed [JungleQuestConfiguration] the engine understands.
 * Any unrecognized value falls back to a sensible default rather than
 * throwing — see `jungle_quest_steps.md` Section 8.
 */
class JungleQuestSettingsMapper @Inject constructor() {

    fun toConfiguration(
        configuration: GameLaunchConfiguration,
        grade: GradeLevel? = null
    ): JungleQuestConfiguration {
        val subject = SubjectType.entries
            .find { it.name == configuration.choiceValue(JungleQuestSettingKeys.SUBJECT) }
            ?: SubjectType.MATH
        val playerMode = JunglePlayerMode.entries
            .find { it.name == configuration.choiceValue(JungleQuestSettingKeys.PLAYER_MODE) }
            ?: JunglePlayerMode.SOLO
        val difficulty = JungleDifficulty.entries
            .find { it.name == configuration.choiceValue(JungleQuestSettingKeys.DIFFICULTY) }
            ?: JungleDifficulty.EASY
        // "MIXED" (or anything non-numeric) means every authored option count is
        // eligible — see JungleQuestConfiguration.optionCount.
        val optionCount = configuration.choiceValue(JungleQuestSettingKeys.OPTION_COUNT).toIntOrNull()?.coerceIn(2, 4)
        val checkpointCount = configuration.choiceValue(JungleQuestSettingKeys.CHECKPOINT_COUNT).toIntOrNull()
            ?: DEFAULT_CHECKPOINT_COUNT
        val timeLimitSeconds = configuration.choiceValue(JungleQuestSettingKeys.TIME_LIMIT_SECONDS).toIntOrNull() ?: 0

        return JungleQuestConfiguration(
            grade = grade,
            subject = subject,
            playerMode = playerMode,
            difficulty = difficulty,
            optionCount = optionCount,
            checkpointCount = checkpointCount,
            sessionLength = if (timeLimitSeconds <= 0) {
                JungleSessionLength.Untimed
            } else {
                JungleSessionLength.TimedSeconds(timeLimitSeconds)
            },
            effectsEnabled = configuration.toggleValue(JungleQuestSettingKeys.EFFECTS_ENABLED),
            hintsEnabled = configuration.toggleValue(JungleQuestSettingKeys.HINTS_ENABLED)
        )
    }
}
