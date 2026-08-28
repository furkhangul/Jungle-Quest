package com.fmsstech.fmssgames.games.junglequest.engine

import com.fmsstech.fmssgames.games.junglequest.configuration.JungleQuestConfiguration
import com.fmsstech.fmssgames.games.junglequest.content.JungleContentPack
import com.fmsstech.fmssgames.games.junglequest.model.JungleChallenge
import com.fmsstech.fmssgames.games.junglequest.model.JungleChallengeProgress
import com.fmsstech.fmssgames.games.junglequest.model.JungleEvaluation
import com.fmsstech.fmssgames.games.junglequest.model.JungleQuestSession
import com.fmsstech.fmssgames.games.junglequest.model.JungleSequenceProgress
import com.fmsstech.fmssgames.games.junglequest.model.ScoreResult

/**
 * Owns game and content rules only — no Compose, no Android `Context`, no
 * pixel/screen coordinates, no jungle artwork, no RTL awareness, no locale
 * string production (`jungle_quest_steps.md` Section 7 / Section 12). The UI
 * layer sends actions and renders state; it never decides correctness or
 * score itself. This is the same generic evaluator regardless of
 * [com.fmsstech.fmssgames.games.junglequest.model.SubjectType] — no
 * `if (subject == MATH)` branching anywhere in this package.
 */
interface JungleQuestEngine {

    fun createSession(pack: JungleContentPack, configuration: JungleQuestConfiguration): JungleQuestSession?

    /** For [JungleChallenge.ChooseOne] / [JungleChallenge.ChooseMany] / [JungleChallenge.FindMismatch]. */
    fun evaluateSelection(challenge: JungleChallenge, progress: JungleChallengeProgress): JungleEvaluation

    fun evaluateSequence(challenge: JungleChallenge.Sequence, progress: JungleSequenceProgress): JungleEvaluation

    fun calculateScore(
        evaluation: JungleEvaluation,
        attemptNumber: Int,
        currentStreak: Int,
        currentBestStreak: Int
    ): ScoreResult

    fun checkpointCompletionBonus(): Int
}
