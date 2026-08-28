package com.fmsstech.fmssgames.games.junglequest.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fmsstech.fmssgames.core.model.LocalizedText
import com.fmsstech.fmssgames.games.junglequest.R
import com.fmsstech.fmssgames.games.junglequest.configuration.JunglePlayerMode
import com.fmsstech.fmssgames.games.junglequest.configuration.JungleQuestConfiguration
import com.fmsstech.fmssgames.games.junglequest.configuration.JungleQuestPreferencesDataStore
import com.fmsstech.fmssgames.games.junglequest.configuration.JungleSessionLength
import com.fmsstech.fmssgames.games.junglequest.content.JungleContentLoader
import com.fmsstech.fmssgames.games.junglequest.engine.JungleQuestEngine
import com.fmsstech.fmssgames.games.junglequest.model.JungleChallenge
import com.fmsstech.fmssgames.games.junglequest.model.JungleChallengeProgress
import com.fmsstech.fmssgames.games.junglequest.model.JungleCheckpoint
import com.fmsstech.fmssgames.games.junglequest.model.JungleEvaluation
import com.fmsstech.fmssgames.games.junglequest.model.JungleMascot
import com.fmsstech.fmssgames.games.junglequest.model.JunglePlayerResultSummary
import com.fmsstech.fmssgames.games.junglequest.model.JungleQuestResult
import com.fmsstech.fmssgames.games.junglequest.model.JungleQuestSession
import com.fmsstech.fmssgames.games.junglequest.model.JungleSequenceProgress
import com.fmsstech.fmssgames.games.junglequest.model.JungleSkybox
import com.fmsstech.fmssgames.games.junglequest.model.LanguageCode
import com.fmsstech.fmssgames.games.junglequest.model.PlayerId
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

private const val TICK_MILLIS = 1_000L

/**
 * Owns all game state transitions. Never touches Activity, Context or
 * NavController — navigation is exposed to the host screen only via
 * [JungleQuestEffect.ExitGame] (`jungle_quest_steps.md` Section 9).
 *
 * Correctness and score are always delegated to [engine]; this class only
 * sequences phases and folds evaluation results into state. Only domain
 * state lives here — explorer/parallax animation progress is UI-local
 * (`jungle_quest_steps.md` Section 12.2).
 */
@HiltViewModel
class JungleQuestViewModel @Inject constructor(
    private val engine: JungleQuestEngine,
    private val contentLoader: JungleContentLoader,
    private val preferencesDataStore: JungleQuestPreferencesDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(JungleQuestGameState())
    val uiState: StateFlow<JungleQuestGameState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<JungleQuestEffect>()
    val effects: SharedFlow<JungleQuestEffect> = _effects.asSharedFlow()

    private var lastInitializeAction: JungleQuestAction.Initialize? = null
    private var timerJob: Job? = null
    private var attemptsOnCurrentCheckpoint = mutableMapOf(PlayerId.PLAYER_ONE to 0, PlayerId.PLAYER_TWO to 0)

    fun onAction(action: JungleQuestAction) {
        when (action) {
            is JungleQuestAction.Initialize -> handleInitialize(action)
            JungleQuestAction.TutorialCompleted -> _uiState.update { it.copy(phase = JungleQuestPhase.CharacterSelect(PlayerId.PLAYER_ONE)) }
            is JungleQuestAction.CharacterSelected -> handleCharacterSelected(action.mascot)
            JungleQuestAction.CountdownCompleted -> beginPlay()
            is JungleQuestAction.TargetSelected -> handleSingleSelect(action.playerId, action.targetId)
            is JungleQuestAction.TargetToggled -> handleToggleSelect(action.playerId, action.targetId)
            is JungleQuestAction.SequenceTargetSelected -> handleSequenceSelect(action.playerId, action.targetId)
            is JungleQuestAction.HintRequested -> handleHint(action.playerId)
            is JungleQuestAction.FeedbackCompleted -> handleFeedbackCompleted(action.playerId)
            is JungleQuestAction.RouteTraversalCompleted -> handleRouteTraversalCompleted(action.playerId)
            JungleQuestAction.TimeExpired -> completeSession()
            JungleQuestAction.PauseRequested -> _uiState.update { it.copy(phase = JungleQuestPhase.Paused) }
            JungleQuestAction.Resume -> _uiState.update { it.copy(phase = JungleQuestPhase.Playing) }
            JungleQuestAction.RestartRequested -> restart()
            JungleQuestAction.ExitRequested -> emitEffect(JungleQuestEffect.RequestExitConfirmation)
            JungleQuestAction.ConfirmExit -> emitEffect(JungleQuestEffect.ExitGame)
            JungleQuestAction.CancelExit -> Unit
        }
    }

    private fun handleInitialize(action: JungleQuestAction.Initialize) {
        lastInitializeAction = action

        val pack = contentLoader.loadPack(action.language, action.configuration.subject)
        if (pack == null) {
            _uiState.update { JungleQuestGameState(phase = JungleQuestPhase.Error(JungleQuestError.ContentUnavailable)) }
            return
        }

        val session = engine.createSession(pack, action.configuration)
        if (session == null || session.checkpoints.isEmpty()) {
            _uiState.update { JungleQuestGameState(phase = JungleQuestPhase.Error(JungleQuestError.InsufficientContent)) }
            return
        }

        attemptsOnCurrentCheckpoint = mutableMapOf(PlayerId.PLAYER_ONE to 0, PlayerId.PLAYER_TWO to 0)

        // Fire-and-forget: remember this session's settings for continuity
        // (jungle_quest_steps.md Section 26). Never blocks game start on the write.
        viewModelScope.launch { preferencesDataStore.save(action.configuration) }

        _uiState.value = JungleQuestGameState(
            phase = JungleQuestPhase.Tutorial,
            configuration = action.configuration,
            session = session,
            playerOne = JunglePlayerRuntimeState(PlayerId.PLAYER_ONE),
            playerTwo = if (action.configuration.playerMode == JunglePlayerMode.ONE_VS_ONE) {
                JunglePlayerRuntimeState(PlayerId.PLAYER_TWO)
            } else {
                null
            },
            remainingMillis = timedSessionMillisOrNull(action.configuration.sessionLength),
            skybox = JungleSkybox.entries.random()
        )

        // Pre-select the player's last-used mascot as the default highlight on the
        // character-select screen; never blocks game start on the read.
        viewModelScope.launch {
            val lastMascot = preferencesDataStore.preferencesFlow.first().mascot ?: return@launch
            _uiState.update { it.copy(selectedMascot = lastMascot) }
        }
    }

    private fun handleCharacterSelected(mascot: JungleMascot) {
        val state = _uiState.value
        val isOneVsOne = state.configuration?.playerMode == JunglePlayerMode.ONE_VS_ONE
        val selectingPlayerId = (state.phase as? JungleQuestPhase.CharacterSelect)?.playerId ?: PlayerId.PLAYER_ONE

        if (isOneVsOne && selectingPlayerId == PlayerId.PLAYER_ONE) {
            // Player One picked — hand the same screen to Player Two next,
            // instead of both explorers sharing one companion. Player Two's
            // own highlighted default must not start on Player One's mascot
            // (which is now excluded/undtappable on their screen).
            val playerTwoDefault = JungleMascot.entries.first { it != mascot }
            _uiState.update {
                it.copy(
                    phase = JungleQuestPhase.CharacterSelect(PlayerId.PLAYER_TWO),
                    selectedMascot = mascot,
                    playerTwoMascot = playerTwoDefault
                )
            }
            viewModelScope.launch { preferencesDataStore.saveMascot(mascot) }
        } else if (isOneVsOne && selectingPlayerId == PlayerId.PLAYER_TWO) {
            // Player Two's own pick — not persisted as the "last used" mascot,
            // since that pre-fill (handleInitialize) is Player One's alone.
            _uiState.update { it.copy(phase = JungleQuestPhase.Countdown, playerTwoMascot = mascot) }
        } else {
            _uiState.update { it.copy(phase = JungleQuestPhase.Countdown, selectedMascot = mascot) }
            viewModelScope.launch { preferencesDataStore.saveMascot(mascot) }
        }
    }

    private fun beginPlay() {
        _uiState.update { it.copy(phase = JungleQuestPhase.Playing) }
        startTimerIfNeeded()
    }

    // ---- Single-select (ChooseOne / FindMismatch) ----

    private fun handleSingleSelect(playerId: PlayerId, targetId: String) {
        val checkpoint = currentCheckpointFor(playerId) ?: return
        if (!isAwaitingInput(playerId)) return
        if (targetId in playerState(playerId).hintDisabledOptionIds) return

        val progress = JungleChallengeProgress(selectedTargetIds = setOf(targetId))
        val evaluation = engine.evaluateSelection(checkpoint.challenge, progress)
        applySelectionResult(playerId, evaluation, selection = progress)
    }

    // ---- Multi-select (ChooseMany) ----

    private fun handleToggleSelect(playerId: PlayerId, targetId: String) {
        val checkpoint = currentCheckpointFor(playerId) ?: return
        if (!isAwaitingInput(playerId)) return
        if (targetId in playerState(playerId).hintDisabledOptionIds) return

        val current = playerState(playerId).selection.selectedTargetIds
        val updated = if (targetId in current) current - targetId else current + targetId
        val progress = JungleChallengeProgress(selectedTargetIds = updated)
        val evaluation = engine.evaluateSelection(checkpoint.challenge, progress)

        if (evaluation is JungleEvaluation.Incomplete) {
            updatePlayer(playerId) { it.copy(selection = progress) }
            return
        }
        applySelectionResult(playerId, evaluation, selection = progress)
    }

    // ---- Sequence ----

    private fun handleSequenceSelect(playerId: PlayerId, targetId: String) {
        val checkpoint = currentCheckpointFor(playerId) ?: return
        val challenge = checkpoint.challenge as? JungleChallenge.Sequence ?: return
        if (!isAwaitingInput(playerId)) return
        if (targetId in playerState(playerId).hintDisabledOptionIds) return

        val current = playerState(playerId).sequenceSelection.selectedInOrder
        if (targetId in current) return // a target can only be tapped into the sequence once (edge case #10)

        val progress = JungleSequenceProgress(selectedInOrder = current + targetId)
        val evaluation = engine.evaluateSequence(challenge, progress)

        if (evaluation is JungleEvaluation.Incomplete) {
            updatePlayer(playerId) { it.copy(sequenceSelection = progress) }
            return
        }
        applySequenceResult(playerId, evaluation, progress)
    }

    // ---- Hint (ChooseOne / FindMismatch only — disables one wrong option) ----

    private fun handleHint(playerId: PlayerId) {
        val state = _uiState.value
        if (state.configuration?.hintsEnabled != true) return
        val checkpoint = currentCheckpointFor(playerId) ?: return
        if (!isAwaitingInput(playerId)) return

        val correctIds = when (val challenge = checkpoint.challenge) {
            is JungleChallenge.ChooseOne -> setOf(challenge.correctOptionId)
            is JungleChallenge.FindMismatch -> setOf(challenge.mismatchOptionId)
            else -> return // hints are not offered for ChooseMany / Sequence in V1
        }

        val player = playerState(playerId)
        val eliminable = checkpoint.answerTargets.map { it.id }
            .filterNot { it in correctIds || it in player.hintDisabledOptionIds }
        // Always leave the correct option plus at least one wrong option tappable.
        if (eliminable.size <= 1) return

        val toDisable = eliminable[Random.Default.nextInt(eliminable.size)]
        updatePlayer(playerId) { it.copy(hintDisabledOptionIds = it.hintDisabledOptionIds + toDisable) }
    }

    // ---- Shared evaluation handling ----

    private fun applySelectionResult(playerId: PlayerId, evaluation: JungleEvaluation, selection: JungleChallengeProgress) {
        val attempts = attemptsOnCurrentCheckpoint.getValue(playerId) + 1
        attemptsOnCurrentCheckpoint[playerId] = attempts
        val isCorrect = evaluation is JungleEvaluation.Correct

        val scoreResult = engine.calculateScore(
            evaluation = evaluation,
            attemptNumber = attempts,
            currentStreak = playerState(playerId).streak,
            currentBestStreak = playerState(playerId).bestStreak
        )

        updatePlayer(playerId) {
            it.copy(
                checkpointPhase = JungleCheckpointPhase.SHOWING_FEEDBACK,
                selection = selection,
                lastAnswerCorrect = isCorrect,
                correctCount = if (isCorrect) it.correctCount + 1 else it.correctCount,
                wrongCount = if (isCorrect) it.wrongCount else it.wrongCount + 1,
                streak = scoreResult.newStreak,
                bestStreak = scoreResult.newBestStreak,
                score = it.score + scoreResult.pointsAwarded
            )
        }
        emitFeedbackEffects(isCorrect)
    }

    private fun applySequenceResult(playerId: PlayerId, evaluation: JungleEvaluation, selection: JungleSequenceProgress) {
        val attempts = attemptsOnCurrentCheckpoint.getValue(playerId) + 1
        attemptsOnCurrentCheckpoint[playerId] = attempts
        val isCorrect = evaluation is JungleEvaluation.Correct

        val scoreResult = engine.calculateScore(
            evaluation = evaluation,
            attemptNumber = attempts,
            currentStreak = playerState(playerId).streak,
            currentBestStreak = playerState(playerId).bestStreak
        )

        updatePlayer(playerId) {
            it.copy(
                checkpointPhase = JungleCheckpointPhase.SHOWING_FEEDBACK,
                sequenceSelection = selection,
                lastAnswerCorrect = isCorrect,
                correctCount = if (isCorrect) it.correctCount + 1 else it.correctCount,
                wrongCount = if (isCorrect) it.wrongCount else it.wrongCount + 1,
                streak = scoreResult.newStreak,
                bestStreak = scoreResult.newBestStreak,
                score = it.score + scoreResult.pointsAwarded
            )
        }
        emitFeedbackEffects(isCorrect)
    }

    private fun emitFeedbackEffects(isCorrect: Boolean) {
        emitEffect(JungleQuestEffect.PlaySound(if (isCorrect) JungleQuestSound.CORRECT else JungleQuestSound.INCORRECT))
        emitEffect(
            JungleQuestEffect.Announce(
                LocalizedText.Resource(if (isCorrect) R.string.game_jungle_quest_correct else R.string.game_jungle_quest_try_again)
            )
        )
    }

    private fun handleFeedbackCompleted(playerId: PlayerId) {
        val player = playerState(playerId)
        if (player.checkpointPhase != JungleCheckpointPhase.SHOWING_FEEDBACK) return

        if (player.lastAnswerCorrect == true) {
            updatePlayer(playerId) { it.copy(checkpointPhase = JungleCheckpointPhase.TRAVERSING_ROUTE) }
        } else {
            // Wrong answer never harms the explorer — it just stays at the checkpoint to try again
            // (jungle_quest_steps.md Section 13).
            updatePlayer(playerId) {
                it.copy(
                    checkpointPhase = JungleCheckpointPhase.AWAITING_INPUT,
                    selection = JungleChallengeProgress(),
                    sequenceSelection = JungleSequenceProgress(),
                    lastAnswerCorrect = null
                )
            }
        }
    }

    private fun handleRouteTraversalCompleted(playerId: PlayerId) {
        val player = playerState(playerId)
        if (player.checkpointPhase != JungleCheckpointPhase.TRAVERSING_ROUTE) return

        emitEffect(JungleQuestEffect.PlaySound(JungleQuestSound.CHECKPOINT_COMPLETE))
        attemptsOnCurrentCheckpoint[playerId] = 0

        val nextIndex = player.checkpointIndex + 1
        updatePlayer(playerId) {
            it.copy(
                checkpointIndex = nextIndex,
                checkpointPhase = JungleCheckpointPhase.AWAITING_INPUT,
                selection = JungleChallengeProgress(),
                sequenceSelection = JungleSequenceProgress(),
                hintDisabledOptionIds = emptySet(),
                lastAnswerCorrect = null,
                score = it.score + engine.checkpointCompletionBonus()
            )
        }

        val state = _uiState.value
        val total = state.session?.checkpoints?.size ?: 0
        val allFinished = state.playerOne.isFinished(total) &&
            (state.playerTwo?.isFinished(total) ?: true)
        if (nextIndex >= total && allFinished) {
            emitEffect(JungleQuestEffect.PlaySound(JungleQuestSound.TRAIL_COMPLETE))
            completeSession()
        }
    }

    private fun completeSession() {
        timerJob?.cancel()
        val state = _uiState.value
        val playerMode = state.configuration?.playerMode ?: JunglePlayerMode.SOLO

        val oneSummary = summaryFor(state.playerOne)
        val twoSummary = state.playerTwo?.let { summaryFor(it) }

        val winner = if (playerMode == JunglePlayerMode.ONE_VS_ONE && twoSummary != null) {
            determineWinner(oneSummary, twoSummary)
        } else {
            null
        }

        _uiState.update {
            it.copy(
                phase = JungleQuestPhase.Completed,
                result = JungleQuestResult(playerOne = oneSummary, playerTwo = twoSummary, winner = winner)
            )
        }
    }

    private fun summaryFor(player: JunglePlayerRuntimeState) = JunglePlayerResultSummary(
        playerId = player.playerId,
        checkpointsCompleted = player.checkpointIndex,
        correctCount = player.correctCount,
        wrongCount = player.wrongCount,
        bestStreak = player.bestStreak,
        totalScore = player.score
    )

    /** Fairness order from `jungle_quest_steps.md` Section 24 — never decided by speed alone. */
    private fun determineWinner(one: JunglePlayerResultSummary, two: JunglePlayerResultSummary): PlayerId? = when {
        one.correctCount != two.correctCount -> if (one.correctCount > two.correctCount) PlayerId.PLAYER_ONE else PlayerId.PLAYER_TWO
        one.wrongCount != two.wrongCount -> if (one.wrongCount < two.wrongCount) PlayerId.PLAYER_ONE else PlayerId.PLAYER_TWO
        one.checkpointsCompleted != two.checkpointsCompleted -> {
            if (one.checkpointsCompleted > two.checkpointsCompleted) PlayerId.PLAYER_ONE else PlayerId.PLAYER_TWO
        }
        else -> null
    }

    private fun restart() {
        val action = lastInitializeAction ?: return
        timerJob?.cancel()
        handleInitialize(action)
    }

    // ---- Helpers ----

    private fun playerState(playerId: PlayerId): JunglePlayerRuntimeState {
        val state = _uiState.value
        return if (playerId == PlayerId.PLAYER_ONE) state.playerOne else requireNotNull(state.playerTwo)
    }

    private fun isAwaitingInput(playerId: PlayerId): Boolean =
        _uiState.value.phase == JungleQuestPhase.Playing &&
            playerState(playerId).checkpointPhase == JungleCheckpointPhase.AWAITING_INPUT

    private fun currentCheckpointFor(playerId: PlayerId): JungleCheckpoint? {
        val session = _uiState.value.session ?: return null
        val index = playerState(playerId).checkpointIndex
        return session.checkpoints.getOrNull(index)
    }

    private fun updatePlayer(playerId: PlayerId, transform: (JunglePlayerRuntimeState) -> JunglePlayerRuntimeState) {
        _uiState.update { state ->
            if (playerId == PlayerId.PLAYER_ONE) {
                state.copy(playerOne = transform(state.playerOne))
            } else {
                state.playerTwo?.let { state.copy(playerTwo = transform(it)) } ?: state
            }
        }
    }

    private fun timedSessionMillisOrNull(sessionLength: JungleSessionLength): Long? =
        (sessionLength as? JungleSessionLength.TimedSeconds)?.let { it.seconds * 1_000L }

    private fun startTimerIfNeeded() {
        if (_uiState.value.remainingMillis == null) return

        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(TICK_MILLIS)
                val phase = _uiState.value.phase
                if (phase == JungleQuestPhase.Paused || phase == JungleQuestPhase.Completed) continue

                val remaining = (_uiState.value.remainingMillis ?: 0L) - TICK_MILLIS
                if (remaining <= 0L) {
                    _uiState.update { it.copy(remainingMillis = 0L) }
                    onAction(JungleQuestAction.TimeExpired)
                    break
                }
                _uiState.update { it.copy(remainingMillis = remaining) }
            }
        }
    }

    private fun emitEffect(effect: JungleQuestEffect) {
        viewModelScope.launch { _effects.emit(effect) }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
