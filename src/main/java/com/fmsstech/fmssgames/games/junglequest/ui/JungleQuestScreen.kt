package com.fmsstech.fmssgames.games.junglequest.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.fmsstech.fmssgames.core.designsystem.component.FMSSErrorState
import com.fmsstech.fmssgames.core.designsystem.component.FMSSLoadingState
import com.fmsstech.fmssgames.core.designsystem.theme.AppBackground
import com.fmsstech.fmssgames.core.designsystem.theme.FMSSRadius
import com.fmsstech.fmssgames.core.designsystem.theme.LocalFMSSSpacing
import com.fmsstech.fmssgames.core.designsystem.theme.Neutral0
import com.fmsstech.fmssgames.core.designsystem.theme.Neutral900
import com.fmsstech.fmssgames.core.designsystem.theme.TextDefault
import com.fmsstech.fmssgames.games.junglequest.R
import com.fmsstech.fmssgames.games.junglequest.audio.JungleQuestSoundPlayer
import com.fmsstech.fmssgames.games.junglequest.configuration.JunglePlayerMode
import com.fmsstech.fmssgames.games.junglequest.model.JungleChallenge
import com.fmsstech.fmssgames.games.junglequest.model.JungleAnswerTargetState
import com.fmsstech.fmssgames.games.junglequest.model.JungleSkybox
import com.fmsstech.fmssgames.games.junglequest.model.PlayerId
import com.fmsstech.fmssgames.games.junglequest.presentation.JungleCheckpointPhase
import com.fmsstech.fmssgames.games.junglequest.presentation.JunglePlayerRuntimeState
import com.fmsstech.fmssgames.games.junglequest.presentation.JungleQuestAction
import com.fmsstech.fmssgames.games.junglequest.presentation.JungleQuestError
import com.fmsstech.fmssgames.games.junglequest.presentation.JungleQuestGameState
import com.fmsstech.fmssgames.games.junglequest.presentation.JungleQuestPhase
import com.fmsstech.fmssgames.games.junglequest.ui.components.JungleCheckpointBadge
import com.fmsstech.fmssgames.games.junglequest.ui.components.JungleFeedbackOverlay
import com.fmsstech.fmssgames.games.junglequest.ui.components.JungleGameField
import com.fmsstech.fmssgames.games.junglequest.ui.components.JunglePausePanel
import com.fmsstech.fmssgames.games.junglequest.ui.components.JungleProgressHeader
import com.fmsstech.fmssgames.games.junglequest.ui.components.JungleSettingsButton
import com.fmsstech.fmssgames.games.junglequest.ui.components.JungleSharedTimerPill
import com.fmsstech.fmssgames.games.junglequest.ui.components.JungleSkyboxBackground
import kotlinx.coroutines.delay

/**
 * Pure render of [JungleQuestGameState]. Holds no ViewModel — [JungleQuestRoute]
 * owns that. [com.fmsstech.fmssgames.core.game.api.GamePlugin.GameContent] is
 * rendered directly by the host's NavHost with no surrounding Scaffold, so
 * this screen handles its own system bar insets via [Modifier.safeDrawingPadding]
 * (`jungle_quest_steps.md` Section 19).
 */
@Composable
fun JungleQuestScreen(
    uiState: JungleQuestGameState,
    reducedMotion: Boolean,
    onAction: (JungleQuestAction) -> Unit,
    soundPlayer: JungleQuestSoundPlayer,
    modifier: Modifier = Modifier
) {
    val fieldModifier = modifier.safeDrawingPadding()

    when (val phase = uiState.phase) {
        JungleQuestPhase.Initializing -> FMSSLoadingState(modifier = fieldModifier)

        JungleQuestPhase.Tutorial -> JungleQuestTutorialScreen(
            skybox = uiState.skybox,
            onStart = { onAction(JungleQuestAction.TutorialCompleted) },
            modifier = fieldModifier
        )

        is JungleQuestPhase.CharacterSelect -> {
            val isOneVsOne = uiState.configuration?.playerMode == JunglePlayerMode.ONE_VS_ONE
            JungleQuestCharacterSelectScreen(
                selected = if (phase.playerId == PlayerId.PLAYER_TWO) uiState.playerTwoMascot else uiState.selectedMascot,
                reducedMotion = reducedMotion,
                onSelected = { onAction(JungleQuestAction.CharacterSelected(it)) },
                modifier = fieldModifier,
                excludedMascot = if (phase.playerId == PlayerId.PLAYER_TWO) uiState.selectedMascot else null,
                title = if (isOneVsOne) {
                    stringResource(
                        R.string.game_jungle_quest_character_select_title_for_player,
                        stringResource(
                            if (phase.playerId == PlayerId.PLAYER_TWO) {
                                R.string.game_jungle_quest_player_two
                            } else {
                                R.string.game_jungle_quest_player_one
                            }
                        )
                    )
                } else {
                    stringResource(R.string.game_jungle_quest_character_select_title)
                }
            )
        }

        JungleQuestPhase.Countdown -> CountdownContent(
            skybox = uiState.skybox,
            onFinished = { onAction(JungleQuestAction.CountdownCompleted) },
            modifier = fieldModifier
        )

        is JungleQuestPhase.Error -> FMSSErrorState(
            message = stringResource(
                when (phase.reason) {
                    JungleQuestError.ContentUnavailable -> R.string.game_jungle_quest_error_content_unavailable
                    JungleQuestError.InsufficientContent -> R.string.game_jungle_quest_error_insufficient_content
                }
            ),
            modifier = fieldModifier
        )

        JungleQuestPhase.Completed -> uiState.result?.let { result ->
            JungleQuestResultScreen(
                result = result,
                playerMode = uiState.configuration?.playerMode ?: JunglePlayerMode.SOLO,
                subject = uiState.configuration?.subject,
                // Player Two's own companion celebrates when they're the one
                // who won — otherwise (solo, a draw, or Player One winning)
                // Player One's pick, same as before per-player mascots existed.
                mascot = if (result.winner == PlayerId.PLAYER_TWO) uiState.playerTwoMascot else uiState.selectedMascot,
                onPlayAgain = { onAction(JungleQuestAction.RestartRequested) },
                onExit = { onAction(JungleQuestAction.ExitRequested) },
                modifier = fieldModifier,
                reducedMotion = reducedMotion,
                skybox = uiState.skybox
            )
        }

        else -> PlayingContent(uiState = uiState, reducedMotion = reducedMotion, onAction = onAction, soundPlayer = soundPlayer, modifier = fieldModifier)
    }
}

private const val COUNTDOWN_START = 3
private const val COUNTDOWN_TICK_MILLIS = 1_000L

// A landscape shape close to the fork-scene photo's own (~3.47:1), not the
// tall/narrow shape a plain half-width column would otherwise force onto it
// — see the comment at its usage site in PlayingContent for why this matters.
// Pushed down from an earlier, more conservative 1.7 to 1.4 — each half is
// width-bound (not height-bound) at these ratios, so a lower number only
// grows the box's *height*, filling more of the empty space above/below
// without shrinking its width at all. 1.4 was chosen by simulating
// ContentScale.Crop against the actual img_jq_scene_fork_4.webp pixels and
// checking the widest (4-lane) gate cards still land with comfortable
// clearance from the container edge — a lower ratio (verified down to ~1.24)
// starts clipping the outer gate cards off-screen.
private const val SIDE_BY_SIDE_FIELD_ASPECT = 1.4f

@Composable
private fun CountdownContent(skybox: JungleSkybox, onFinished: () -> Unit, modifier: Modifier = Modifier) {
    var remaining by remember { mutableIntStateOf(COUNTDOWN_START) }

    LaunchedEffect(Unit) {
        while (remaining > 0) {
            delay(COUNTDOWN_TICK_MILLIS)
            remaining -= 1
        }
        onFinished()
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        JungleSkyboxBackground(skybox = skybox, modifier = Modifier.matchParentSize())
        Text(
            text = if (remaining > 0) remaining.toString() else stringResource(R.string.game_jungle_quest_countdown_go),
            style = MaterialTheme.typography.displayLarge,
            color = Neutral0,
            modifier = Modifier
                .background(Neutral900.copy(alpha = 0.35f), FMSSRadius.pill)
                .padding(horizontal = 48.dp, vertical = 24.dp)
        )
    }
}

@Composable
private fun PlayingContent(
    uiState: JungleQuestGameState,
    reducedMotion: Boolean,
    onAction: (JungleQuestAction) -> Unit,
    soundPlayer: JungleQuestSoundPlayer,
    modifier: Modifier = Modifier
) {
    val session = uiState.session ?: return
    val configuration = uiState.configuration ?: return
    val spacing = LocalFMSSSpacing.current
    val total = session.checkpoints.size

    Box(modifier = modifier.fillMaxSize()) {
        JungleSkyboxBackground(skybox = uiState.skybox, modifier = Modifier.matchParentSize())
        Box(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1320.dp)
                .align(Alignment.TopCenter)
        ) {
            if (configuration.playerMode == JunglePlayerMode.ONE_VS_ONE && uiState.playerTwo != null) {
                // Side by side, not stacked. The fork-scene photos are very
                // wide (~3.47:1) — simply halving each field's *width* while
                // leaving it full height would flip that into a tall/narrow
                // container, and ContentScale.Crop would then scale to fill
                // height and crop away almost the entire width, cutting the
                // diverging paths out of frame. Fixed with `aspectRatio`
                // instead: each half is pinned to SIDE_BY_SIDE_FIELD_ASPECT
                // (a landscape shape close to the source photo, not the
                // column's own tall/narrow shape) and vertically centered, so
                // Crop only ever trims sky/ground the way solo mode's full
                // width already does — the whole fork, gates included, stays
                // visible — instead of losing the sides.
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(spacing.space3),
                        horizontalArrangement = Arrangement.spacedBy(spacing.space3)
                    ) {
                        SideBySidePlayerColumn(
                            playerId = PlayerId.PLAYER_ONE,
                            player = uiState.playerOne,
                            session = session,
                            configuration = configuration,
                            reducedMotion = reducedMotion,
                            mascot = uiState.selectedMascot,
                            skybox = uiState.skybox,
                            onAction = onAction,
                            soundPlayer = soundPlayer,
                            checkpointTotal = total,
                            // Both explorers race the same clock — a single
                            // JungleSharedTimerPill below shows it once,
                            // centered, instead of duplicating it per column.
                            remainingMillis = null,
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                        SideBySidePlayerColumn(
                            playerId = PlayerId.PLAYER_TWO,
                            player = uiState.playerTwo,
                            session = session,
                            configuration = configuration,
                            reducedMotion = reducedMotion,
                            mascot = uiState.playerTwoMascot,
                            skybox = uiState.skybox,
                            onAction = onAction,
                            soundPlayer = soundPlayer,
                            checkpointTotal = total,
                            remainingMillis = null,
                            stationAlignment = Alignment.TopEnd,
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                    }
                }
            } else {
                PlayerField(
                    playerId = PlayerId.PLAYER_ONE,
                    player = uiState.playerOne,
                    session = session,
                    configuration = configuration,
                    reducedMotion = reducedMotion,
                    mascot = uiState.selectedMascot,
                    skybox = uiState.skybox,
                    onAction = onAction,
                    soundPlayer = soundPlayer,
                    modifier = Modifier.fillMaxSize().padding(spacing.space3)
                )
            }
        }

        if (configuration.playerMode == JunglePlayerMode.ONE_VS_ONE && uiState.playerTwo != null) {
            // Each PlayerField already draws its own JungleCheckpointBadge
            // (checkpoint count) above — a single shared one here would only
            // ever show Player One's progress. Pausing affects both
            // explorers together, so the settings affordance itself still
            // appears once, not per field.
            JungleSettingsButton(
                onClick = { onAction(JungleQuestAction.PauseRequested) },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(spacing.space5)
            )

            // One shared countdown for both explorers, centered above both
            // fields — only when the match was started with a time limit.
            uiState.remainingMillis?.let { remainingMillis ->
                JungleSharedTimerPill(
                    remainingMillis = remainingMillis,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        } else {
            JungleProgressHeader(
                checkpointNumber = (uiState.playerOne.checkpointIndex + 1),
                checkpointTotal = total,
                remainingMillis = uiState.remainingMillis,
                onSettingsClick = { onAction(JungleQuestAction.PauseRequested) },
                modifier = Modifier.fillMaxSize()
            )
        }

        if (uiState.phase == JungleQuestPhase.Paused) {
            JunglePausePanel(
                onResume = { onAction(JungleQuestAction.Resume) },
                onRestart = { onAction(JungleQuestAction.RestartRequested) },
                onExit = { onAction(JungleQuestAction.ExitRequested) }
            )
        }
    }
}

/**
 * One 1v1 explorer's column: a compact "N left" / timer badge sitting just
 * outside the game field's own top edge (not overlaid on top of the scene,
 * and not a header stranded far above it either — it hugs the field directly
 * above it), then the aspect-locked field itself, vertically centered in
 * whatever space is left below the badge.
 */
@Composable
private fun SideBySidePlayerColumn(
    playerId: PlayerId,
    player: JunglePlayerRuntimeState,
    session: com.fmsstech.fmssgames.games.junglequest.model.JungleQuestSession,
    configuration: com.fmsstech.fmssgames.games.junglequest.configuration.JungleQuestConfiguration,
    reducedMotion: Boolean,
    mascot: com.fmsstech.fmssgames.games.junglequest.model.JungleMascot,
    skybox: JungleSkybox,
    onAction: (JungleQuestAction) -> Unit,
    soundPlayer: JungleQuestSoundPlayer,
    checkpointTotal: Int,
    remainingMillis: Long?,
    // Player One's station hugs the screen's far-left edge (its column's own
    // left edge, since it's the first item in the Row); Player Two passes
    // TopEnd so its station hugs the screen's far-right edge instead of
    // landing at its own column's left edge, right next to Player One's.
    stationAlignment: Alignment = Alignment.TopStart,
    modifier: Modifier = Modifier
) {
    val spacing = LocalFMSSSpacing.current
    Column(modifier = modifier) {
        JungleCheckpointBadge(
            checkpointNumber = player.checkpointIndex + 1,
            checkpointTotal = checkpointTotal,
            remainingMillis = remainingMillis,
            stationAlignment = stationAlignment,
            modifier = Modifier.fillMaxWidth().padding(bottom = spacing.space2)
        )
        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            PlayerField(
                playerId = playerId,
                player = player,
                session = session,
                configuration = configuration,
                reducedMotion = reducedMotion,
                mascot = mascot,
                skybox = skybox,
                onAction = onAction,
                soundPlayer = soundPlayer,
                modifier = Modifier.fillMaxWidth().aspectRatio(SIDE_BY_SIDE_FIELD_ASPECT),
                compactExitEffect = true
            )
        }
    }
}

@Composable
private fun PlayerField(
    playerId: PlayerId,
    player: JunglePlayerRuntimeState,
    session: com.fmsstech.fmssgames.games.junglequest.model.JungleQuestSession,
    configuration: com.fmsstech.fmssgames.games.junglequest.configuration.JungleQuestConfiguration,
    reducedMotion: Boolean,
    mascot: com.fmsstech.fmssgames.games.junglequest.model.JungleMascot,
    skybox: JungleSkybox,
    onAction: (JungleQuestAction) -> Unit,
    soundPlayer: JungleQuestSoundPlayer,
    modifier: Modifier = Modifier,
    compactExitEffect: Boolean = false,
    // Null in solo: the shared JungleProgressHeader already covers it once
    // for the whole screen. 1v1 passes the session's checkpoint total here so
    // each field can show its own explorer's "ahead" count and the timer,
    // instead of only Player One's via that single shared header.
    checkpointTotal: Int? = null,
    remainingMillis: Long? = null
) {
    val checkpoint = session.checkpoints.getOrNull(player.checkpointIndex)

    Box(modifier = modifier) {
        if (checkpoint == null) {
            // This explorer already finished every checkpoint and is waiting
            // for the other explorer in 1v1 — never treated as an error.
            Box(modifier = Modifier.fillMaxSize().background(AppBackground), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.game_jungle_quest_checkpoint_complete),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextDefault
                )
            }
            if (checkpointTotal != null) {
                JungleCheckpointBadge(
                    checkpointNumber = player.checkpointIndex + 1,
                    checkpointTotal = checkpointTotal,
                    remainingMillis = remainingMillis,
                    modifier = Modifier.fillMaxSize()
                )
            }
            return
        }

        val challenge = checkpoint.challenge
        // 1v1 never offers a hint, regardless of the hintsEnabled setting —
        // it would only ever help one explorer at the other's expense.
        val hintAvailable = configuration.hintsEnabled &&
            configuration.playerMode != JunglePlayerMode.ONE_VS_ONE &&
            player.checkpointPhase == JungleCheckpointPhase.AWAITING_INPUT &&
            (challenge is JungleChallenge.ChooseOne || challenge is JungleChallenge.FindMismatch)

        val targetStates = checkpoint.answerTargets.associate { target ->
            target.id to targetStateFor(target.id, challenge, player)
        }
        val sequencePositions = if (challenge is JungleChallenge.Sequence) {
            player.sequenceSelection.selectedInOrder.withIndex().associate { (index, id) -> id to index + 1 }
        } else {
            emptyMap()
        }

        JungleGameField(
            checkpoint = checkpoint,
            targetStates = targetStates,
            sequencePositions = sequencePositions,
            isTraversingRoute = player.checkpointPhase == JungleCheckpointPhase.TRAVERSING_ROUTE,
            hintAvailable = hintAvailable,
            hintUsed = player.hintDisabledOptionIds.isNotEmpty(),
            effectsEnabled = configuration.effectsEnabled,
            reducedMotion = reducedMotion,
            mascot = mascot,
            skybox = skybox,
            onTargetTap = { targetId ->
                when (challenge) {
                    is JungleChallenge.ChooseOne, is JungleChallenge.FindMismatch ->
                        onAction(JungleQuestAction.TargetSelected(playerId, targetId))
                    is JungleChallenge.ChooseMany ->
                        onAction(JungleQuestAction.TargetToggled(playerId, targetId))
                    is JungleChallenge.Sequence ->
                        onAction(JungleQuestAction.SequenceTargetSelected(playerId, targetId))
                }
            },
            onHintRequested = { onAction(JungleQuestAction.HintRequested(playerId)) },
            onRouteTraversalCompleted = { onAction(JungleQuestAction.RouteTraversalCompleted(playerId)) },
            modifier = Modifier.fillMaxSize(),
            compactExitEffect = compactExitEffect,
            // effectsEnabled gates the flight *sound* the same way it already
            // gates the jetpack flame/zigzag visuals above — stopping it is
            // always allowed regardless, same as any idempotent cleanup.
            onFlightEffectStart = { if (configuration.effectsEnabled) soundPlayer.startFlightEffect(playerId) },
            onFlightEffectStop = { soundPlayer.stopFlightEffect(playerId) }
        )

        JungleFeedbackOverlay(
            isCorrect = if (player.checkpointPhase == JungleCheckpointPhase.SHOWING_FEEDBACK) player.lastAnswerCorrect else null,
            reducedMotion = reducedMotion,
            onCompleted = { onAction(JungleQuestAction.FeedbackCompleted(playerId)) },
            modifier = Modifier.align(Alignment.Center)
        )

        // On top of JungleGameField's own full-bleed photo (not before it —
        // an opaque backdrop drawn afterward would otherwise cover this).
        if (checkpointTotal != null) {
            JungleCheckpointBadge(
                checkpointNumber = player.checkpointIndex + 1,
                checkpointTotal = checkpointTotal,
                remainingMillis = remainingMillis,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/** Render-only correctness lookup — the ViewModel already decided [JunglePlayerRuntimeState.lastAnswerCorrect]; this only chooses how to color an already-known fact (`jungle_quest_steps.md` Section 34). */
private fun targetStateFor(
    targetId: String,
    challenge: JungleChallenge,
    player: JunglePlayerRuntimeState
): JungleAnswerTargetState {
    if (targetId in player.hintDisabledOptionIds) return JungleAnswerTargetState.DISABLED

    val isSelected = if (challenge is JungleChallenge.Sequence) {
        targetId in player.sequenceSelection.selectedInOrder
    } else {
        targetId in player.selection.selectedTargetIds
    }

    if (player.checkpointPhase == JungleCheckpointPhase.SHOWING_FEEDBACK) {
        val isCorrectTarget = when (challenge) {
            is JungleChallenge.ChooseOne -> targetId == challenge.correctOptionId
            is JungleChallenge.ChooseMany -> targetId in challenge.correctOptionIds
            is JungleChallenge.FindMismatch -> targetId == challenge.mismatchOptionId
            is JungleChallenge.Sequence -> {
                val index = player.sequenceSelection.selectedInOrder.indexOf(targetId)
                index in challenge.expectedOrder.indices && challenge.expectedOrder[index] == targetId
            }
        }
        return when {
            isSelected && isCorrectTarget -> JungleAnswerTargetState.CORRECT
            isSelected && !isCorrectTarget -> JungleAnswerTargetState.INCORRECT
            else -> JungleAnswerTargetState.IDLE
        }
    }

    return if (isSelected) JungleAnswerTargetState.SELECTED else JungleAnswerTargetState.IDLE
}
