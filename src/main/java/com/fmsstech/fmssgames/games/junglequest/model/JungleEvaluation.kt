package com.fmsstech.fmssgames.games.junglequest.model

/** Result of evaluating current progress against a [JungleChallenge]. Decided by the engine only — never by UI code. */
sealed interface JungleEvaluation {
    data class Correct(val awardedTargetIds: Set<String>) : JungleEvaluation
    data object Incorrect : JungleEvaluation
    /** More selections are required before the challenge can be judged (e.g. an unfinished [JungleChallenge.ChooseMany] or [JungleChallenge.Sequence]). */
    data object Incomplete : JungleEvaluation
}
