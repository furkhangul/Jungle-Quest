package com.fmsstech.fmssgames.games.junglequest.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.fmsstech.fmssgames.core.designsystem.theme.AppSurface
import com.fmsstech.fmssgames.core.designsystem.theme.Blue
import com.fmsstech.fmssgames.core.designsystem.theme.BorderDefault
import com.fmsstech.fmssgames.core.designsystem.theme.FMSSRadius
import com.fmsstech.fmssgames.core.designsystem.theme.JungleQuestSoftBlue
import com.fmsstech.fmssgames.core.designsystem.theme.JungleQuestSoftPink
import com.fmsstech.fmssgames.core.designsystem.theme.LocalFMSSSpacing
import com.fmsstech.fmssgames.core.designsystem.theme.TextDefault
import com.fmsstech.fmssgames.core.designsystem.theme.TextSecondary
import com.fmsstech.fmssgames.games.junglequest.R
import com.fmsstech.fmssgames.games.junglequest.model.JungleMascot
import com.fmsstech.fmssgames.games.junglequest.model.JungleMascotAnimationState
import com.fmsstech.fmssgames.games.junglequest.ui.components.JungleMascotSprite

private val MASCOT_CARD_WIDTH = 148.dp
private val MASCOT_SPRITE_SIZE = 96.dp

/**
 * Shown once, after the tutorial and before the countdown: pick which
 * animal companion walks the trail with you this session. Tapping a card
 * selects it and immediately advances (no separate confirm step).
 */
@Composable
fun JungleQuestCharacterSelectScreen(
    selected: JungleMascot,
    reducedMotion: Boolean,
    onSelected: (JungleMascot) -> Unit,
    modifier: Modifier = Modifier,
    // Solo (default) keeps the single, unlabeled title untouched. 1v1 passes
    // "Player One"/"Player Two" here so each explorer's own pick is clear —
    // this screen is shown twice in sequence in that mode (see
    // JungleQuestPhase.CharacterSelect).
    title: String = stringResource(R.string.game_jungle_quest_character_select_title),
    // Set only for Player Two in 1v1: the mascot Player One already took, so
    // the two explorers on the same trail never end up as visual duplicates.
    excludedMascot: JungleMascot? = null
) {
    val spacing = LocalFMSSSpacing.current
    val background = Brush.linearGradient(
        colors = listOf(JungleQuestSoftPink, JungleQuestSoftBlue),
        start = Offset(0f, 0f),
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
    )

    // Biased toward the bottom, not dead-center — this is a mounted-tablet /
    // classroom-whiteboard game (jungle_quest_steps.md UI pass), and a
    // 2nd-grader can only comfortably reach the lower part of a tall screen.
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.space5, Alignment.Bottom),
        modifier = modifier
            .fillMaxSize()
            .background(background)
            .padding(spacing.space5)
            .padding(bottom = spacing.space5)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = TextDefault,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(R.string.game_jungle_quest_character_select_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.space4, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(spacing.space4),
            modifier = Modifier.widthIn(max = 900.dp).fillMaxWidth()
        ) {
            JungleMascot.entries.forEach { mascot ->
                val isTaken = mascot == excludedMascot
                MascotCard(
                    mascot = mascot,
                    isSelected = mascot == selected && !isTaken,
                    isTaken = isTaken,
                    reducedMotion = reducedMotion,
                    onClick = { onSelected(mascot) }
                )
            }
        }
    }
}

@Composable
private fun MascotCard(
    mascot: JungleMascot,
    isSelected: Boolean,
    isTaken: Boolean,
    reducedMotion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = LocalFMSSSpacing.current
    val label = stringResource(mascot.labelRes)
    val borderColor = if (isSelected) Blue else BorderDefault
    val elevationScale by animateFloatAsState(targetValue = if (isSelected) 1.06f else 1f, label = "mascotCardScale")
    val borderWidth by animateDpAsState(targetValue = if (isSelected) 3.dp else 2.dp, label = "mascotCardBorder")
    val takenSuffix = stringResource(R.string.game_jungle_quest_character_select_taken_suffix)
    val cardAlpha = if (isTaken) 0.4f else 1f

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.space2),
        modifier = modifier
            .widthIn(min = MASCOT_CARD_WIDTH)
            .scale(elevationScale)
            .alpha(cardAlpha)
            .background(AppSurface, FMSSRadius.xl)
            .border(borderWidth, borderColor, FMSSRadius.xl)
            .then(
                if (isTaken) {
                    Modifier.semantics { contentDescription = label + takenSuffix }
                } else {
                    Modifier.clickable(role = Role.Button, onClickLabel = label, onClick = onClick)
                }
            )
            .padding(spacing.space4)
    ) {
        JungleMascotSprite(
            mascot = mascot,
            state = JungleMascotAnimationState.IDLE,
            reducedMotion = reducedMotion,
            modifier = Modifier.size(MASCOT_SPRITE_SIZE)
        )
        Text(text = label, style = MaterialTheme.typography.titleMedium, color = TextDefault)
    }
}
