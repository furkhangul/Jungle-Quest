package com.fmsstech.fmssgames.games.junglequest.engine

import com.fmsstech.fmssgames.games.junglequest.configuration.JungleQuestConfiguration
import com.fmsstech.fmssgames.games.junglequest.content.JungleContentPack
import com.fmsstech.fmssgames.games.junglequest.model.JungleChallenge
import com.fmsstech.fmssgames.games.junglequest.model.JungleChallengeProgress
import com.fmsstech.fmssgames.games.junglequest.model.JungleEvaluation
import com.fmsstech.fmssgames.games.junglequest.model.JungleQuestSession
import com.fmsstech.fmssgames.games.junglequest.model.JungleSequenceProgress
import com.fmsstech.fmssgames.games.junglequest.model.ScoreResult
import javax.inject.Inject

class DefaultJungleQuestEngine @Inject constructor(
    private val sessionBuilder: JungleSessionBuilder
) : JungleQuestEngine {

    override fun createSession(pack: JungleContentPack, configuration: JungleQuestConfiguration): JungleQuestSession? =
        sessionBuilder.build(pack, configuration)

    override fun evaluateSelection(challenge: JungleChallenge, progress: JungleChallengeProgress): JungleEvaluation =
        JungleChallengeEvaluator.evaluateSelection(challenge, progress)

    override fun evaluateSequence(challenge: JungleChallenge.Sequence, progress: JungleSequenceProgress): JungleEvaluation =
        JungleChallengeEvaluator.evaluateSequence(challenge, progress)

    override fun calculateScore(
        evaluation: JungleEvaluation,
        attemptNumber: Int,
        currentStreak: Int,
        currentBestStreak: Int
    ): ScoreResult = ScoreCalculator.score(evaluation, attemptNumber, currentStreak, currentBestStreak)

    override fun checkpointCompletionBonus(): Int = ScoreCalculator.CHECKPOINT_COMPLETION_BONUS
}
