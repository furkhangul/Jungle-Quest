package com.fmsstech.fmssgames.games.junglequest.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.fmsstech.fmssgames.core.designsystem.component.FMSSPrimaryButtonFull
import com.fmsstech.fmssgames.core.designsystem.theme.AppSurface
import com.fmsstech.fmssgames.core.designsystem.theme.FMSSRadius
import com.fmsstech.fmssgames.core.designsystem.theme.LocalFMSSSpacing
import com.fmsstech.fmssgames.core.designsystem.theme.TextDefault
import com.fmsstech.fmssgames.games.junglequest.R
import com.fmsstech.fmssgames.games.junglequest.model.JungleSkybox
import com.fmsstech.fmssgames.games.junglequest.ui.components.JungleSkyboxBackground

/** The 4-step how-to-explore walkthrough shown before every session. */
@Composable
fun JungleQuestTutorialScreen(
    skybox: JungleSkybox,
    onStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = LocalFMSSSpacing.current
    val steps = listOf(
        R.string.game_jungle_quest_tutorial_step_1,
        R.string.game_jungle_quest_tutorial_step_2,
        R.string.game_jungle_quest_tutorial_step_3,
        R.string.game_jungle_quest_tutorial_step_4
    )

    Box(modifier = modifier.fillMaxSize()) {
        JungleSkyboxBackground(skybox = skybox, modifier = Modifier.matchParentSize())

        // The continue button lives outside the scrolling content, pinned to
        // the bottom of the screen — not wherever the text happens to end.
        // Interactive whiteboards mount tablets tall; a 2nd-grader can only
        // reach the lower portion, so every primary tap target in this game
        // targets that reachable band instead of wherever layout flow would
        // otherwise place it.
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.space4),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(spacing.space5)
                .padding(bottom = 96.dp)
        ) {
            Text(
                text = stringResource(R.string.game_jungle_quest_tutorial_title),
                style = MaterialTheme.typography.headlineMedium,
                color = TextDefault,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppSurface.copy(alpha = 0.9f), FMSSRadius.lg)
                    .padding(spacing.space3)
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(spacing.space2),
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .background(AppSurface.copy(alpha = 0.9f), FMSSRadius.lg)
                    .padding(spacing.space4)
            ) {
                steps.forEachIndexed { index, stepRes ->
                    Text(
                        text = "${index + 1}. ${stringResource(stepRes)}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextDefault
                    )
                }
            }
        }

        FMSSPrimaryButtonFull(
            text = stringResource(R.string.game_jungle_quest_tutorial_continue),
            onClick = onStart,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 400.dp)
                .padding(spacing.space5)
        )
    }
}
