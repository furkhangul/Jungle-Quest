package com.fmsstech.fmssgames.games.junglequest.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.fmsstech.fmssgames.core.designsystem.theme.FMSSRadius
import com.fmsstech.fmssgames.core.designsystem.theme.LocalFMSSSpacing
import com.fmsstech.fmssgames.core.designsystem.theme.Neutral0
import com.fmsstech.fmssgames.games.junglequest.R

// A saturated emerald pill — matches JungleHudIconButton's chip color so the
// whole HUD reads as one cheerful, colorful, legible set of controls rather
// than pale cutouts over the scene.
private val JungleHudPillColor = Color(0xFF14B892)

// White reads cleanly on the vivid emerald chip.
private val JungleHudContentColor = Neutral0

/**
 * Floating HUD over the game field, not a docked bar — the field owns the
 * full screen height instead of sharing it with an opaque top bar. A single
 * settings affordance (bottom-start) replaces the old separate back+pause
 * buttons; [JunglePausePanel] doubles as the settings sheet (resume, restart,
 * exit all live there), so there is no standalone "back" action.
 *
 * The top-center checkpoint pill is gone: upcoming-question progress now
 * lives in the small animated "station" widget (top-start) and the time
 * limit, when active, gets its own clearly visible container (top-end) —
 * matching where a player's eyes actually go for each piece of information
 * instead of stacking both in one center pill.
 */
@Composable
fun JungleProgressHeader(
    checkpointNumber: Int,
    checkpointTotal: Int,
    remainingMillis: Long?,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = LocalFMSSSpacing.current

    Box(modifier = modifier) {
        JungleCheckpointBadge(
            checkpointNumber = checkpointNumber,
            checkpointTotal = checkpointTotal,
            remainingMillis = remainingMillis,
            modifier = Modifier.fillMaxSize()
        )

        JungleSettingsButton(
            onClick = onSettingsClick,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(spacing.space5)
        )
    }
}

/**
 * Just the "ahead" station widget (top-start) + time-limit pill (top-end) —
 * no settings affordance. Solo uses [JungleProgressHeader] (which wraps this
 * plus [JungleSettingsButton]) once for the whole screen; 1v1 places one of
 * these directly on each explorer's own field instead, so each side shows
 * its own checkpoint progress rather than sharing Player One's.
 *
 * [remainingMillis] is only ever rendered here in solo — both explorers in
 * 1v1 race the same shared clock, so 1v1 passes `null` here and a single
 * [JungleSharedTimerPill] is drawn once, centered over the whole screen,
 * instead of duplicating the same countdown on both fields.
 *
 * [stationAlignment] defaults to the outer edge (top-start) for solo and
 * Player One. 1v1's Player Two passes [Alignment.TopEnd] instead, so the two
 * explorers' station widgets sit at the screen's far corners (one hugging
 * the left edge, one hugging the right) rather than both landing at their
 * own column's left edge, where Player Two's would end up stranded in the
 * middle, right next to Player One's.
 */
@Composable
fun JungleCheckpointBadge(
    checkpointNumber: Int,
    checkpointTotal: Int,
    remainingMillis: Long?,
    modifier: Modifier = Modifier,
    stationAlignment: Alignment = Alignment.TopStart
) {
    val spacing = LocalFMSSSpacing.current
    val current = checkpointNumber.coerceAtMost(checkpointTotal)
    val upcoming = (checkpointTotal - current + 1).coerceAtLeast(0)

    Box(modifier = modifier) {
        JungleStationWidget(
            upcomingCount = upcoming,
            modifier = Modifier
                .align(stationAlignment)
                .padding(spacing.space5)
        )

        if (remainingMillis != null) {
            JungleTimerPillContent(
                remainingMillis = remainingMillis,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(spacing.space5)
            )
        }
    }
}

/**
 * The single shared countdown for 1v1 — both explorers race the same clock,
 * so this is drawn once, centered above both fields, instead of each
 * [JungleCheckpointBadge] showing its own duplicate copy.
 */
@Composable
fun JungleSharedTimerPill(remainingMillis: Long, modifier: Modifier = Modifier) {
    val spacing = LocalFMSSSpacing.current
    JungleTimerPillContent(remainingMillis = remainingMillis, modifier = modifier.padding(spacing.space5))
}

@Composable
private fun JungleTimerPillContent(remainingMillis: Long, modifier: Modifier = Modifier) {
    val spacing = LocalFMSSSpacing.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.space1),
        modifier = modifier
            .background(JungleHudPillColor, FMSSRadius.pill)
            .padding(horizontal = spacing.space4, vertical = spacing.space2)
    ) {
        Icon(
            imageVector = Icons.Default.Schedule,
            contentDescription = null,
            tint = JungleHudContentColor,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = formatRemainingTime(remainingMillis),
            style = MaterialTheme.typography.labelLarge,
            color = JungleHudContentColor
        )
    }
}

/** The pause/settings affordance alone — see [JungleCheckpointBadge] siblings. */
@Composable
fun JungleSettingsButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    JungleHudIconButton(
        icon = Icons.Default.Settings,
        onClick = onClick,
        contentDescription = stringResource(R.string.game_jungle_quest_settings),
        modifier = modifier
    )
}

/**
 * Small "next stop" signpost that gently sways in place — a compact, moving
 * stand-in for the old text-only checkpoint pill. [upcomingCount] is the
 * number of questions still ahead, not a fixed session total, so it counts
 * down as the player clears checkpoints.
 */
@Composable
private fun JungleStationWidget(upcomingCount: Int, modifier: Modifier = Modifier) {
    val spacing = LocalFMSSSpacing.current
    val sway by rememberInfiniteTransition(label = "stationSway").animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "stationSwayValue"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.space1),
        modifier = modifier
            .background(JungleHudPillColor, FMSSRadius.pill)
            .padding(horizontal = spacing.space3, vertical = spacing.space2)
    ) {
        Icon(
            imageVector = Icons.Default.Place,
            contentDescription = null,
            tint = JungleHudContentColor,
            modifier = Modifier
                .size(18.dp)
                .rotate(sway)
        )
        Text(
            text = stringResource(R.string.game_jungle_quest_upcoming_questions, upcomingCount),
            style = MaterialTheme.typography.labelLarge,
            color = JungleHudContentColor
        )
    }
}

private fun formatRemainingTime(millis: Long): String {
    val totalSeconds = (millis / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}
