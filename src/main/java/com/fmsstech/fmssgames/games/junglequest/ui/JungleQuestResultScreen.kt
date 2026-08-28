package com.fmsstech.fmssgames.games.junglequest.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.fmsstech.fmssgames.core.designsystem.component.FMSSPrimaryButtonFull
import com.fmsstech.fmssgames.core.designsystem.component.FMSSSecondaryButton
import com.fmsstech.fmssgames.core.designsystem.theme.AppSurface
import com.fmsstech.fmssgames.core.designsystem.theme.Attention10
import com.fmsstech.fmssgames.core.designsystem.theme.BlueTint
import com.fmsstech.fmssgames.core.designsystem.theme.FMSSRadius
import com.fmsstech.fmssgames.core.designsystem.theme.LocalFMSSSpacing
import com.fmsstech.fmssgames.core.designsystem.theme.SecondaryWarm10
import com.fmsstech.fmssgames.core.designsystem.theme.Success10
import com.fmsstech.fmssgames.core.designsystem.theme.TextDefault
import com.fmsstech.fmssgames.core.designsystem.theme.TextSecondary
import com.fmsstech.fmssgames.core.designsystem.theme.Warning10
import com.fmsstech.fmssgames.games.junglequest.R
import com.fmsstech.fmssgames.games.junglequest.configuration.JunglePlayerMode
import com.fmsstech.fmssgames.games.junglequest.model.JungleForestProp
import com.fmsstech.fmssgames.games.junglequest.model.JungleMascot
import com.fmsstech.fmssgames.games.junglequest.model.JungleMascotAnimationState
import com.fmsstech.fmssgames.games.junglequest.model.JunglePlayerResultSummary
import com.fmsstech.fmssgames.games.junglequest.model.JungleQuestResult
import com.fmsstech.fmssgames.games.junglequest.model.JungleSkybox
import com.fmsstech.fmssgames.games.junglequest.model.PlayerId
import com.fmsstech.fmssgames.games.junglequest.model.SubjectType
import com.fmsstech.fmssgames.games.junglequest.ui.components.JungleConfettiOverlay
import com.fmsstech.fmssgames.games.junglequest.ui.components.JungleForestPropImage
import com.fmsstech.fmssgames.games.junglequest.ui.components.JungleMascotSprite
import com.fmsstech.fmssgames.games.junglequest.ui.components.JungleSkyboxBackground

private const val PRACTICE_HINT_ACCURACY_THRESHOLD = 70
private const val STATS_PER_ROW = 3

private data class StatSpec(
    val emoji: String,
    val value: String,
    val label: String,
    val accessibilityLabel: String,
    val background: androidx.compose.ui.graphics.Color
)

/**
 * Neutral, encouraging phrasing only — never a negative label like "you are
 * bad at X" (`jungle_quest_steps.md` Section 22).
 */
@Composable
fun JungleQuestResultScreen(
    result: JungleQuestResult,
    playerMode: JunglePlayerMode,
    subject: SubjectType?,
    mascot: JungleMascot,
    skybox: JungleSkybox,
    onPlayAgain: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
    reducedMotion: Boolean = false
) {
    val spacing = LocalFMSSSpacing.current

    // Deliberately not `verticalScroll` — every element on this screen (hero
    // scene, title, summary card(s), both buttons) is sized to fit one
    // viewport without scrolling. Compact heights/spacing throughout and the
    // two buttons sit side by side in a Row instead of stacked, which is what
    // used to force a scroll on shorter tablet viewports.
    Box(modifier = modifier.fillMaxSize()) {
        JungleSkyboxBackground(skybox = skybox, modifier = Modifier.matchParentSize())

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.space2, Alignment.CenterVertically),
            modifier = Modifier
                .fillMaxSize()
                .padding(spacing.space4)
        ) {
        FinishClearingScene(mascot = mascot, reducedMotion = reducedMotion)

        Text(
            text = stringResource(R.string.game_jungle_quest_result_title),
            style = MaterialTheme.typography.titleLarge,
            color = TextDefault,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .background(AppSurface.copy(alpha = 0.9f), FMSSRadius.pill)
                .padding(horizontal = spacing.space4, vertical = spacing.space1)
        )

        if (playerMode == JunglePlayerMode.ONE_VS_ONE && result.playerTwo != null) {
            Text(
                text = when (result.winner) {
                    PlayerId.PLAYER_ONE -> stringResource(R.string.game_jungle_quest_result_winner, stringResource(R.string.game_jungle_quest_player_one))
                    PlayerId.PLAYER_TWO -> stringResource(R.string.game_jungle_quest_result_winner, stringResource(R.string.game_jungle_quest_player_two))
                    null -> stringResource(R.string.game_jungle_quest_result_draw)
                },
                style = MaterialTheme.typography.titleMedium,
                color = TextDefault,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .background(AppSurface.copy(alpha = 0.9f), FMSSRadius.pill)
                    .padding(horizontal = spacing.space4, vertical = spacing.space1)
            )

            // Wide enough that each card's 3-tiles-per-row stat grid
            // (StatTile's widthIn(min = 140.dp) × 3 + spacing + card padding
            // ≈ 484dp per card) never wraps mid-tile — the old 720dp cap
            // split to ~350dp per card, well under that, so tile text was
            // dropping to a second line unevenly between the two cards.
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.space3),
                modifier = Modifier.widthIn(max = 1040.dp).fillMaxWidth()
            ) {
                PlayerSummaryCard(
                    title = stringResource(R.string.game_jungle_quest_player_one),
                    summary = result.playerOne,
                    subject = subject,
                    modifier = Modifier.weight(1f)
                )
                PlayerSummaryCard(
                    title = stringResource(R.string.game_jungle_quest_player_two),
                    summary = result.playerTwo,
                    subject = subject,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            PlayerSummaryCard(
                title = null,
                summary = result.playerOne,
                subject = subject,
                modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth()
            )
        }

        // Side by side, not stacked — halves the vertical space the two
        // primary actions need, which is what used to push this screen past
        // one viewport on shorter tablet heights.
        Row(
            horizontalArrangement = Arrangement.spacedBy(spacing.space3),
            modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth()
        ) {
            FMSSSecondaryButton(
                text = stringResource(R.string.game_jungle_quest_result_back_to_games),
                onClick = onExit,
                modifier = Modifier.weight(1f)
            )
            FMSSPrimaryButtonFull(
                text = stringResource(R.string.game_jungle_quest_result_play_again),
                onClick = onPlayAgain,
                modifier = Modifier.weight(1f)
            )
        }
        }

        JungleConfettiOverlay(reducedMotion = reducedMotion, modifier = Modifier.fillMaxSize())
    }
}

private val FINISH_SCENE_HEIGHT = 110.dp
private val FINISH_MASCOT_SIZE = 76.dp

/** The mascot's celebration pose at a decorated clearing — tent, flag, and a stone marker. */
@Composable
private fun FinishClearingScene(mascot: JungleMascot, reducedMotion: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp)
            .background(AppSurface, FMSSRadius.xl)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
            JungleForestPropImage(
                prop = JungleForestProp.TENT,
                modifier = Modifier.weight(1f).height(FINISH_SCENE_HEIGHT)
            )
            JungleForestPropImage(
                prop = JungleForestProp.FLAG,
                modifier = Modifier.weight(1f).height(FINISH_SCENE_HEIGHT)
            )
        }
        JungleMascotSprite(
            mascot = mascot,
            state = JungleMascotAnimationState.DANCE,
            reducedMotion = reducedMotion,
            modifier = Modifier.align(Alignment.BottomCenter).size(FINISH_MASCOT_SIZE)
        )
    }
}

/**
 * Sectioned instead of a flat list of sentences: a hero score banner up top,
 * then a grid of emoji-led stat tiles — each tile's visual label is a short
 * word, but its [Modifier.semantics] contentDescription carries the full
 * existing sentence resource so screen readers still hear complete phrasing.
 */
@Composable
private fun PlayerSummaryCard(
    title: String?,
    summary: JunglePlayerResultSummary,
    subject: SubjectType?,
    modifier: Modifier = Modifier
) {
    val spacing = LocalFMSSSpacing.current

    Column(
        verticalArrangement = Arrangement.spacedBy(spacing.space2),
        modifier = modifier.background(AppSurface, FMSSRadius.lg).padding(spacing.space3)
    ) {
        if (title != null) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextDefault)
        }

        ScoreBanner(score = summary.totalScore)

        val stats = listOf(
            StatSpec(
                emoji = "🚩",
                value = summary.checkpointsCompleted.toString(),
                label = stringResource(R.string.game_jungle_quest_result_stat_checkpoints_label),
                accessibilityLabel = stringResource(R.string.game_jungle_quest_result_checkpoints, summary.checkpointsCompleted),
                background = BlueTint
            ),
            StatSpec(
                emoji = "✅",
                value = summary.correctCount.toString(),
                label = stringResource(R.string.game_jungle_quest_result_stat_correct_label),
                accessibilityLabel = stringResource(R.string.game_jungle_quest_result_correct, summary.correctCount),
                background = Success10
            ),
            StatSpec(
                emoji = "🔁",
                value = summary.wrongCount.toString(),
                label = stringResource(R.string.game_jungle_quest_result_stat_tries_label),
                accessibilityLabel = stringResource(R.string.game_jungle_quest_result_wrong, summary.wrongCount),
                background = Warning10
            ),
            StatSpec(
                emoji = "🎯",
                value = "${summary.accuracyPercent}%",
                label = stringResource(R.string.game_jungle_quest_result_stat_accuracy_label),
                accessibilityLabel = stringResource(R.string.game_jungle_quest_result_accuracy, summary.accuracyPercent),
                background = SecondaryWarm10
            ),
            StatSpec(
                emoji = "🔥",
                value = summary.bestStreak.toString(),
                label = stringResource(R.string.game_jungle_quest_result_stat_streak_label),
                accessibilityLabel = stringResource(R.string.game_jungle_quest_result_best_streak, summary.bestStreak),
                background = Attention10
            )
        )

        Column(verticalArrangement = Arrangement.spacedBy(spacing.space2)) {
            stats.chunked(STATS_PER_ROW).forEach { rowStats ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.space2),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    rowStats.forEach { stat ->
                        StatTile(
                            emoji = stat.emoji,
                            value = stat.value,
                            label = stat.label,
                            accessibilityLabel = stat.accessibilityLabel,
                            background = stat.background,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(STATS_PER_ROW - rowStats.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        if (subject != null && summary.accuracyPercent < PRACTICE_HINT_ACCURACY_THRESHOLD) {
            Text(
                text = stringResource(R.string.game_jungle_quest_result_practice_hint, subject.resolveLabel()),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun ScoreBanner(score: Int, modifier: Modifier = Modifier) {
    val spacing = LocalFMSSSpacing.current
    val accessibilityText = stringResource(R.string.game_jungle_quest_result_total_score, score)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.space3),
        modifier = modifier
            .fillMaxWidth()
            .background(Attention10, FMSSRadius.lg)
            .padding(horizontal = spacing.space4, vertical = spacing.space3)
            .semantics { contentDescription = accessibilityText }
    ) {
        Text(text = "🏆", style = MaterialTheme.typography.headlineMedium)
        Column {
            Text(text = score.toString(), style = MaterialTheme.typography.headlineSmall, color = TextDefault)
            Text(
                text = stringResource(R.string.game_jungle_quest_result_stat_score_label),
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun StatTile(
    emoji: String,
    value: String,
    label: String,
    accessibilityLabel: String,
    background: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val spacing = LocalFMSSSpacing.current

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.space2),
        modifier = modifier
            .widthIn(min = 140.dp)
            .background(background, FMSSRadius.md)
            .padding(horizontal = spacing.space3, vertical = spacing.space2)
            .semantics(mergeDescendants = true) { contentDescription = accessibilityLabel }
    ) {
        Text(text = emoji, style = MaterialTheme.typography.titleLarge)
        Column {
            Text(text = value, style = MaterialTheme.typography.titleMedium, color = TextDefault)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
    }
}

/**
 * Science/Logic/General Knowledge have no shipped content or setting option
 * in V1 (`games/jungle-quest/README.md` known limitations), so
 * [JungleQuestSettingsMapper] can never actually produce them here — they
 * fall back to the Math label only to keep this `when` exhaustive.
 */
@Composable
private fun SubjectType.resolveLabel(): String = stringResource(
    when (this) {
        SubjectType.MATH -> R.string.game_jungle_quest_setting_subject_math
        SubjectType.LANGUAGE -> R.string.game_jungle_quest_setting_subject_language
        SubjectType.MIXED -> R.string.game_jungle_quest_setting_subject_mixed
        SubjectType.SCIENCE, SubjectType.LOGIC, SubjectType.GENERAL_KNOWLEDGE -> R.string.game_jungle_quest_setting_subject_math
    }
)
