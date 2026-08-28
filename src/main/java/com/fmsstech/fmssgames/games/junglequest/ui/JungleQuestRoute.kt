package com.fmsstech.fmssgames.games.junglequest.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fmsstech.fmssgames.games.junglequest.R
import com.fmsstech.fmssgames.games.junglequest.audio.rememberJungleQuestSoundPlayer
import com.fmsstech.fmssgames.games.junglequest.configuration.JungleQuestConfiguration
import com.fmsstech.fmssgames.games.junglequest.model.LanguageCode
import com.fmsstech.fmssgames.games.junglequest.presentation.JungleQuestAction
import com.fmsstech.fmssgames.games.junglequest.presentation.JungleQuestEffect
import com.fmsstech.fmssgames.games.junglequest.presentation.JungleQuestPhase
import com.fmsstech.fmssgames.games.junglequest.presentation.JungleQuestViewModel

/**
 * Owns [JungleQuestViewModel] and its one-shot [JungleQuestEffect]s.
 * [JungleQuestScreen] stays a pure render of
 * [com.fmsstech.fmssgames.games.junglequest.presentation.JungleQuestGameState].
 *
 * [JungleQuestEffect.PlaySound] plays through [rememberJungleQuestSoundPlayer]
 * (see `ASSET_LICENSES.md`'s `games/jungle-quest` section for the shipped
 * clips). The background music bed is driven separately, off [uiState.phase]
 * rather than a one-shot effect, since it needs to start/stop rather than
 * just fire once. Every sound (effects, clicks, music, the exit-flight
 * whoosh) is gated by the `EFFECTS_ENABLED` setting — [JungleQuestMetadata]'s
 * "Efektler"/"Effects" toggle is the single on/off switch for all of it, not
 * just the visual flourishes it already controlled (jetpack flame,
 * zigzag/spin). [JungleQuestEffect.Announce] is unhandled here because
 * [com.fmsstech.fmssgames.games.junglequest.ui.components.JungleFeedbackOverlay]
 * already exposes the same text through an assertive live region.
 */
@Composable
fun JungleQuestRoute(
    configuration: JungleQuestConfiguration,
    language: LanguageCode,
    reducedMotion: Boolean,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: JungleQuestViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showExitConfirmation by remember { mutableStateOf(false) }
    val soundPlayer = rememberJungleQuestSoundPlayer()

    LaunchedEffect(configuration, language) {
        viewModel.onAction(JungleQuestAction.Initialize(configuration, language))
    }

    // The single on/off switch for every sound this screen plays — read
    // fresh wherever needed below rather than hoisted into a `val`, since
    // `uiState` itself is a Compose State delegate that can change out from
    // under a stale local copy. Defaults on before the session's own
    // configuration has loaded (nothing plays that early anyway).
    fun effectsEnabled() = uiState.configuration?.effectsEnabled ?: true

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is JungleQuestEffect.PlaySound -> if (effectsEnabled()) soundPlayer.play(effect.sound)
                is JungleQuestEffect.Announce -> Unit
                JungleQuestEffect.RequestExitConfirmation -> showExitConfirmation = true
                JungleQuestEffect.ExitGame -> onExit()
            }
        }
    }

    // Quiet looping bed for the whole time a session is actually underway —
    // still running through Paused (pausing isn't "the game ending"), off
    // for every other phase (menus, countdown, the finished/result screen).
    LaunchedEffect(uiState.phase, uiState.configuration) {
        val playing = uiState.phase == JungleQuestPhase.Playing || uiState.phase == JungleQuestPhase.Paused
        if (playing && effectsEnabled()) soundPlayer.startMusic() else soundPlayer.stopMusic()
    }

    val onAction: (JungleQuestAction) -> Unit = { action ->
        // The click tone is for generic UI taps outside of choosing a path —
        // answer selection already gets its own correct/wrong chime, and
        // these three are never a direct tap in the first place (they fire
        // from a timer/animation callback, not a button).
        val isAnswerOrAutomatic = action is JungleQuestAction.TargetSelected ||
            action is JungleQuestAction.TargetToggled ||
            action is JungleQuestAction.SequenceTargetSelected ||
            action is JungleQuestAction.FeedbackCompleted ||
            action is JungleQuestAction.RouteTraversalCompleted ||
            action is JungleQuestAction.TimeExpired ||
            action is JungleQuestAction.CountdownCompleted ||
            action is JungleQuestAction.Initialize
        if (!isAnswerOrAutomatic && effectsEnabled()) soundPlayer.playClick()
        viewModel.onAction(action)
    }

    JungleQuestScreen(
        uiState = uiState,
        reducedMotion = reducedMotion,
        onAction = onAction,
        soundPlayer = soundPlayer,
        modifier = modifier
    )

    if (showExitConfirmation) {
        AlertDialog(
            onDismissRequest = {
                showExitConfirmation = false
                onAction(JungleQuestAction.CancelExit)
            },
            title = { Text(stringResource(R.string.game_jungle_quest_exit_title)) },
            text = { Text(stringResource(R.string.game_jungle_quest_exit_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showExitConfirmation = false
                    onAction(JungleQuestAction.ConfirmExit)
                }) {
                    Text(stringResource(R.string.game_jungle_quest_exit_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showExitConfirmation = false
                    onAction(JungleQuestAction.CancelExit)
                }) {
                    Text(stringResource(R.string.game_jungle_quest_exit_cancel))
                }
            }
        )
    }
}
