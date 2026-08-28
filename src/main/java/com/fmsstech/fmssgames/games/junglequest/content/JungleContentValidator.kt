package com.fmsstech.fmssgames.games.junglequest.content

import com.fmsstech.fmssgames.games.junglequest.model.JungleChallenge

/**
 * Structural safety net for authored content packs (`jungle_quest_steps.md`
 * Section 6). Does not verify string resource completeness across locales —
 * that is enforced by code review and the hardcoded-string lint pass
 * (`jungle_quest_steps.md` Section 30), not at runtime. `Fraction`'s own
 * `init` block already guarantees `denominator > 0` at construction time, so
 * that specific PDF-listed check needs no separate validator rule here.
 *
 * A single bad challenge fails the whole pack (same precedent as
 * `BodyBuilderContentValidator`) rather than being silently dropped — every
 * pack shipped in this module is authored directly in Kotlin by this team,
 * so a validation failure here means a real authoring bug that should be
 * fixed, not tolerated per-item.
 */
object JungleContentValidator {

    private const val MIN_OPTION_COUNT = 2
    private const val MAX_OPTION_COUNT = 4

    fun validate(pack: JungleContentPack): JungleContentValidationResult {
        val reasons = mutableListOf<String>()

        if (pack.challenges.isEmpty()) {
            reasons += "Pack has no challenges"
        }

        pack.challenges.map { it.id }.duplicates().forEach {
            reasons += "Duplicate challenge id: $it"
        }

        pack.challenges.forEach { challenge ->
            validateChallenge(pack, challenge, reasons)
        }

        return if (reasons.isEmpty()) {
            JungleContentValidationResult.Valid(pack)
        } else {
            JungleContentValidationResult.Invalid(pack.id, reasons)
        }
    }

    private fun validateChallenge(
        pack: JungleContentPack,
        challenge: JungleChallenge,
        reasons: MutableList<String>
    ) {
        val label = "Challenge '${challenge.id}'"

        if (challenge.mode !in pack.supportedModes) {
            reasons += "$label uses mode ${challenge.mode} which is not in pack.supportedModes"
        }
        if (challenge.supportedGrades.none { it in pack.supportedGrades }) {
            reasons += "$label has no grade overlap with the pack's supportedGrades"
        }
        if (challenge.options.size !in MIN_OPTION_COUNT..MAX_OPTION_COUNT) {
            reasons += "$label has ${challenge.options.size} options, expected $MIN_OPTION_COUNT..$MAX_OPTION_COUNT"
        }

        val optionIds = challenge.options.map { it.id }
        optionIds.duplicates().forEach { reasons += "$label has duplicate option id: $it" }
        challenge.options.map { it.content }.duplicates().forEach {
            reasons += "$label has two options with identical content: $it"
        }

        when (challenge) {
            is JungleChallenge.ChooseOne -> {
                if (challenge.correctOptionId !in optionIds) {
                    reasons += "$label (ChooseOne) correctOptionId '${challenge.correctOptionId}' is not among its options"
                }
            }

            is JungleChallenge.ChooseMany -> {
                if (challenge.correctOptionIds.isEmpty()) {
                    reasons += "$label (ChooseMany) has an empty correctOptionIds set"
                }
                val unknown = challenge.correctOptionIds - optionIds.toSet()
                if (unknown.isNotEmpty()) {
                    reasons += "$label (ChooseMany) correctOptionIds reference unknown option id(s): $unknown"
                }
            }

            is JungleChallenge.Sequence -> {
                if (challenge.expectedOrder.isEmpty()) {
                    reasons += "$label (Sequence) has an empty expectedOrder"
                }
                if (challenge.expectedOrder.toSet() != optionIds.toSet()) {
                    reasons += "$label (Sequence) expectedOrder must contain exactly the challenge's option ids"
                }
                challenge.expectedOrder.duplicates().forEach {
                    reasons += "$label (Sequence) expectedOrder has duplicate id: $it"
                }
            }

            is JungleChallenge.FindMismatch -> {
                if (challenge.mismatchOptionId !in optionIds) {
                    reasons += "$label (FindMismatch) mismatchOptionId '${challenge.mismatchOptionId}' is not among its options"
                }
            }
        }
    }

    private fun <T> List<T>.duplicates(): Set<T> =
        groupingBy { it }.eachCount().filterValues { it > 1 }.keys
}
