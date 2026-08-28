package com.fmsstech.fmssgames.games.junglequest.presentation

import com.fmsstech.fmssgames.games.junglequest.model.PlayerId

/**
 * Session-level phase, shared by both players in 1v1. Per-player progress
 * within [Playing] (awaiting input / showing feedback / traversing the
 * route to the next checkpoint) is tracked separately by
 * [com.fmsstech.fmssgames.games.junglequest.presentation.JungleCheckpointPhase]
 * on each [com.fmsstech.fmssgames.games.junglequest.presentation.JunglePlayerRuntimeState]
 * — the source analysis's more granular per-checkpoint phase list
 * (PreparingCheckpoint/MovingToCheckpoint/PresentingPrompt/AwaitingInput/
 * CheckingAnswer/ShowingFeedback/TraversingSelectedRoute/TransitioningSegment)
 * is collapsed into that two-level split for V1 — see
 * `games/jungle-quest/README.md` known limitations.
 */
sealed interface JungleQuestPhase {
    data object Initializing : JungleQuestPhase
    data object Tutorial : JungleQuestPhase
    /**
     * Solo shows this once for [PlayerId.PLAYER_ONE] only. 1v1 shows it twice
     * in sequence — Player One picks first, then [playerId] flips to
     * [PlayerId.PLAYER_TWO] for their own pick — so each explorer gets their
     * own companion instead of sharing one (`JungleQuestViewModel.handleCharacterSelected`).
     */
    data class CharacterSelect(val playerId: PlayerId = PlayerId.PLAYER_ONE) : JungleQuestPhase
    data object Countdown : JungleQuestPhase
    data object Playing : JungleQuestPhase
    data object Paused : JungleQuestPhase
    data object Completed : JungleQuestPhase
    data class Error(val reason: JungleQuestError) : JungleQuestPhase
}
