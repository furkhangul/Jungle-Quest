package com.fmsstech.fmssgames.games.junglequest.presentation

import com.fmsstech.fmssgames.games.junglequest.configuration.JungleQuestConfiguration
import com.fmsstech.fmssgames.games.junglequest.model.JungleMascot
import com.fmsstech.fmssgames.games.junglequest.model.LanguageCode
import com.fmsstech.fmssgames.games.junglequest.model.PlayerId

/**
 * Everything the UI can ask the ViewModel to do. The UI never decides
 * correctness itself — it only reports which target id a player tapped;
 * [JungleQuestViewModel] asks the engine to judge it.
 */
sealed interface JungleQuestAction {

    data class Initialize(
        val configuration: JungleQuestConfiguration,
        val language: LanguageCode
    ) : JungleQuestAction

    data object TutorialCompleted : JungleQuestAction
    data class CharacterSelected(val mascot: JungleMascot) : JungleQuestAction
    data object CountdownCompleted : JungleQuestAction

    /** For [com.fmsstech.fmssgames.games.junglequest.model.JungleChallenge.ChooseOne] / [com.fmsstech.fmssgames.games.junglequest.model.JungleChallenge.FindMismatch] — evaluates immediately. */
    data class TargetSelected(val playerId: PlayerId, val targetId: String) : JungleQuestAction

    /** For [com.fmsstech.fmssgames.games.junglequest.model.JungleChallenge.ChooseMany] — evaluates after every toggle. */
    data class TargetToggled(val playerId: PlayerId, val targetId: String) : JungleQuestAction

    /** For [com.fmsstech.fmssgames.games.junglequest.model.JungleChallenge.Sequence] — evaluates after every tap. */
    data class SequenceTargetSelected(val playerId: PlayerId, val targetId: String) : JungleQuestAction

    data class HintRequested(val playerId: PlayerId) : JungleQuestAction
    data class FeedbackCompleted(val playerId: PlayerId) : JungleQuestAction
    data class RouteTraversalCompleted(val playerId: PlayerId) : JungleQuestAction

    data object TimeExpired : JungleQuestAction
    data object PauseRequested : JungleQuestAction
    data object Resume : JungleQuestAction
    data object RestartRequested : JungleQuestAction
    data object ExitRequested : JungleQuestAction
    data object ConfirmExit : JungleQuestAction
    data object CancelExit : JungleQuestAction
}
