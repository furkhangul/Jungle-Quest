package com.fmsstech.fmssgames.games.junglequest.engine

import com.fmsstech.fmssgames.games.junglequest.configuration.JungleQuestConfiguration
import com.fmsstech.fmssgames.games.junglequest.content.JungleContentPack
import com.fmsstech.fmssgames.games.junglequest.model.JungleAnswerTarget
import com.fmsstech.fmssgames.games.junglequest.model.JungleAnswerTargetState
import com.fmsstech.fmssgames.games.junglequest.model.JungleChallenge
import com.fmsstech.fmssgames.games.junglequest.model.JungleCheckpoint
import com.fmsstech.fmssgames.games.junglequest.model.JungleCheckpointState
import com.fmsstech.fmssgames.games.junglequest.model.JungleLaneId
import com.fmsstech.fmssgames.games.junglequest.model.JungleOption
import com.fmsstech.fmssgames.games.junglequest.model.JungleQuestSession
import com.fmsstech.fmssgames.games.junglequest.world.JungleSegmentLibrary
import java.util.UUID
import javax.inject.Inject
import kotlin.random.Random

/**
 * Builds the fixed checkpoint sequence for one play-through
 * (`jungle_quest_steps.md` Section 7). Selection is shuffled once here; the
 * resulting [JungleQuestSession] never reshuffles or substitutes content
 * mid-game.
 */
class JungleSessionBuilder @Inject constructor() {

    fun build(
        pack: JungleContentPack,
        configuration: JungleQuestConfiguration,
        random: Random = Random.Default
    ): JungleQuestSession? {
        val eligible = pack.challenges.filter { challenge ->
            val gradeMatches = configuration.grade == null || configuration.grade in challenge.supportedGrades
            val difficultyMatches = challenge.difficulty == configuration.difficulty
            // ChooseMany/Sequence checkpoints need every authored option to stay solvable
            // (e.g. ordering or multi-select puzzles break if options are dropped), so
            // "Yol Sayısı" only trims/filters the single-answer modes below. `null`
            // optionCount is the "Mixed" choice — every authored option count is
            // eligible, none are trimmed, so path count varies checkpoint to checkpoint.
            val optionCountSatisfiable = when (challenge) {
                is JungleChallenge.ChooseOne, is JungleChallenge.FindMismatch ->
                    configuration.optionCount == null || challenge.options.size >= configuration.optionCount
                is JungleChallenge.ChooseMany, is JungleChallenge.Sequence -> true
            }
            gradeMatches && difficultyMatches && optionCountSatisfiable
        }
        if (eligible.isEmpty()) return null

        val selected = eligible.shuffled(random).take(configuration.checkpointCount)
        if (selected.isEmpty()) return null

        val checkpoints = selected.mapIndexed { index, challenge ->
            val segment = JungleSegmentLibrary.segmentFor(
                checkpointIndex = index,
                isLastCheckpoint = index == selected.lastIndex
            )
            val laneIds = segment.targetAnchors.keys.toList()
            val displayedOptions = optionsForDisplay(challenge, configuration.optionCount, random)
            val answerTargets = displayedOptions.mapIndexed { optionIndex, option ->
                JungleAnswerTarget(
                    id = option.id,
                    content = option.content,
                    laneId = laneIds.getOrElse(optionIndex) { JungleLaneId("lane_$optionIndex") },
                    state = JungleAnswerTargetState.IDLE,
                    accessibilityLabel = option.accessibilityLabel
                )
            }

            JungleCheckpoint(
                id = "${pack.id}_checkpoint_$index",
                segment = segment,
                challenge = challenge,
                answerTargets = answerTargets,
                completionState = if (index == 0) JungleCheckpointState.PREPARING else JungleCheckpointState.LOCKED
            )
        }

        return JungleQuestSession(
            id = UUID.randomUUID().toString(),
            packId = pack.id,
            checkpoints = checkpoints,
            configuration = configuration
        )
    }

    /**
     * Trims a single-answer challenge's authored options down to exactly
     * [optionCount] so the number of cards shown always matches the
     * "Yol Sayısı" setting the player picked, always keeping the option(s)
     * needed to evaluate correctness. Multi-answer/ordered challenges are
     * returned unchanged (see the eligibility filter above).
     */
    private fun optionsForDisplay(
        challenge: JungleChallenge,
        optionCount: Int?,
        random: Random
    ): List<JungleOption> = when {
        optionCount == null -> challenge.options.shuffled(random)
        challenge is JungleChallenge.ChooseOne -> trimKeeping(challenge.options, setOf(challenge.correctOptionId), optionCount, random)
        challenge is JungleChallenge.FindMismatch -> trimKeeping(challenge.options, setOf(challenge.mismatchOptionId), optionCount, random)
        else -> challenge.options.shuffled(random)
    }

    /**
     * Every authored challenge always lists its correct/mismatch option at a
     * fixed position (e.g. `numberOptions(correct - 2, correct, correct + 2)`
     * puts the answer in the middle every time) — the untrimmed early return
     * used to hand that order straight to the UI unshuffled, so the correct
     * gate was always the same lane across every checkpoint. Both branches
     * now always shuffle the final displayed order.
     */
    private fun trimKeeping(
        options: List<JungleOption>,
        mustKeepIds: Set<String>,
        optionCount: Int,
        random: Random
    ): List<JungleOption> {
        if (options.size <= optionCount) return options.shuffled(random)
        val mustKeep = options.filter { it.id in mustKeepIds }
        val filler = options.filterNot { it.id in mustKeepIds }.shuffled(random)
        return (mustKeep + filler).take(optionCount).shuffled(random)
    }
}
