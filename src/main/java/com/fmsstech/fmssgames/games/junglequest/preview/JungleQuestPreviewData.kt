package com.fmsstech.fmssgames.games.junglequest.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.fmsstech.fmssgames.core.model.LocalizedText
import com.fmsstech.fmssgames.games.junglequest.configuration.JungleDifficulty
import com.fmsstech.fmssgames.games.junglequest.configuration.JunglePlayerMode
import com.fmsstech.fmssgames.games.junglequest.configuration.JungleQuestConfiguration
import com.fmsstech.fmssgames.games.junglequest.configuration.JungleSessionLength
import com.fmsstech.fmssgames.games.junglequest.model.JungleAnswerContent
import com.fmsstech.fmssgames.games.junglequest.model.JungleAnswerTarget
import com.fmsstech.fmssgames.games.junglequest.model.JungleAnswerTargetState
import com.fmsstech.fmssgames.games.junglequest.model.JungleChallenge
import com.fmsstech.fmssgames.games.junglequest.model.JungleCheckpoint
import com.fmsstech.fmssgames.games.junglequest.model.JungleCheckpointState
import com.fmsstech.fmssgames.games.junglequest.model.JungleGameMode
import com.fmsstech.fmssgames.games.junglequest.model.JungleLaneId
import com.fmsstech.fmssgames.games.junglequest.model.JungleOption
import com.fmsstech.fmssgames.games.junglequest.model.SubjectType
import com.fmsstech.fmssgames.games.junglequest.ui.components.JungleAnswerCard
import com.fmsstech.fmssgames.games.junglequest.world.JungleSegmentLibrary

/**
 * Preview-only fixtures built with [LocalizedText.Direct] — never referenced
 * from production code or the Hilt graph (`jungle_quest_steps.md` Section 28).
 */
internal object JungleQuestPreviewData {

    private fun numberOption(id: String, laneIndex: Int, value: Long) = JungleOption(
        id = id,
        content = JungleAnswerContent.Number(value),
        accessibilityLabel = LocalizedText.Direct(value.toString())
    )

    val previewChallenge = JungleChallenge.ChooseOne(
        id = "preview_challenge",
        supportedGrades = emptySet(),
        mode = JungleGameMode.CHOOSE_PATH,
        prompt = LocalizedText.Direct("Choose the path with the result of 9 + 6."),
        options = listOf(
            numberOption("opt_13", 0, 13),
            numberOption("opt_15", 1, 15),
            numberOption("opt_17", 2, 17)
        ),
        correctOptionId = "opt_15",
        difficulty = JungleDifficulty.EASY
    )

    val previewCheckpoint = JungleCheckpoint(
        id = "preview_checkpoint",
        segment = JungleSegmentLibrary.travelSegments.first(),
        challenge = previewChallenge,
        answerTargets = previewChallenge.options.mapIndexed { index, option ->
            JungleAnswerTarget(
                id = option.id,
                content = option.content,
                laneId = JungleLaneId("lane_$index"),
                state = JungleAnswerTargetState.IDLE,
                accessibilityLabel = option.accessibilityLabel
            )
        },
        completionState = JungleCheckpointState.ACTIVE
    )

    val previewConfiguration = JungleQuestConfiguration(
        grade = null,
        subject = SubjectType.MATH,
        playerMode = JunglePlayerMode.SOLO,
        difficulty = JungleDifficulty.EASY,
        optionCount = 3,
        checkpointCount = 5,
        sessionLength = JungleSessionLength.Untimed,
        effectsEnabled = true,
        hintsEnabled = true
    )
}

@Preview(name = "Answer card — number, idle")
@Composable
private fun JungleAnswerCardIdlePreview() {
    JungleAnswerCard(
        target = JungleAnswerTarget(
            id = "opt_15",
            content = JungleAnswerContent.Number(15),
            laneId = JungleLaneId("lane_1"),
            state = JungleAnswerTargetState.IDLE,
            accessibilityLabel = LocalizedText.Direct("15")
        ),
        state = JungleAnswerTargetState.IDLE,
        onClick = {}
    )
}

@Preview(name = "Answer card — correct")
@Composable
private fun JungleAnswerCardCorrectPreview() {
    JungleAnswerCard(
        target = JungleAnswerTarget(
            id = "opt_15",
            content = JungleAnswerContent.Number(15),
            laneId = JungleLaneId("lane_1"),
            state = JungleAnswerTargetState.CORRECT,
            accessibilityLabel = LocalizedText.Direct("15")
        ),
        state = JungleAnswerTargetState.CORRECT,
        onClick = {}
    )
}

@Preview(name = "Answer card — incorrect")
@Composable
private fun JungleAnswerCardIncorrectPreview() {
    JungleAnswerCard(
        target = JungleAnswerTarget(
            id = "opt_13",
            content = JungleAnswerContent.Number(13),
            laneId = JungleLaneId("lane_0"),
            state = JungleAnswerTargetState.INCORRECT,
            accessibilityLabel = LocalizedText.Direct("13")
        ),
        state = JungleAnswerTargetState.INCORRECT,
        onClick = {}
    )
}
