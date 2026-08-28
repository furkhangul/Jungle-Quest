package com.fmsstech.fmssgames.games.junglequest.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fmsstech.fmssgames.core.designsystem.component.FMSSPrimaryButtonFull
import com.fmsstech.fmssgames.core.designsystem.component.FMSSSecondaryButton
import com.fmsstech.fmssgames.core.designsystem.theme.AppSurface
import com.fmsstech.fmssgames.core.designsystem.theme.FMSSRadius
import com.fmsstech.fmssgames.core.designsystem.theme.LocalFMSSSpacing
import com.fmsstech.fmssgames.core.designsystem.theme.Neutral900
import com.fmsstech.fmssgames.games.junglequest.R

/** Full-screen scrim shown while [com.fmsstech.fmssgames.games.junglequest.presentation.JungleQuestPhase.Paused] is active — pauses both explorers in 1v1. */
@Composable
fun JunglePausePanel(
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = LocalFMSSSpacing.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Neutral900.copy(alpha = 0.6f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.space3),
            modifier = Modifier
                .widthIn(max = 360.dp)
                .background(AppSurface, FMSSRadius.xl)
                .padding(spacing.space5)
        ) {
            FMSSPrimaryButtonFull(text = stringResource(R.string.game_jungle_quest_pause_resume), onClick = onResume)
            FMSSSecondaryButton(
                text = stringResource(R.string.game_jungle_quest_pause_restart),
                onClick = onRestart,
                modifier = Modifier.widthIn(min = 200.dp)
            )
            FMSSSecondaryButton(
                text = stringResource(R.string.game_jungle_quest_pause_exit),
                onClick = onExit,
                modifier = Modifier.widthIn(min = 200.dp)
            )
        }
    }
}
