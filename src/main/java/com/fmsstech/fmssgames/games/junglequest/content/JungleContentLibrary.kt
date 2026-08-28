package com.fmsstech.fmssgames.games.junglequest.content

import com.fmsstech.fmssgames.core.model.GradeLevel
import com.fmsstech.fmssgames.core.model.LocalizedText
import com.fmsstech.fmssgames.games.junglequest.R
import com.fmsstech.fmssgames.games.junglequest.configuration.JungleDifficulty
import com.fmsstech.fmssgames.games.junglequest.model.ArithmeticExpression
import com.fmsstech.fmssgames.games.junglequest.model.ArithmeticOperator
import com.fmsstech.fmssgames.games.junglequest.model.ImageAsset
import com.fmsstech.fmssgames.games.junglequest.model.JungleAnswerContent
import com.fmsstech.fmssgames.games.junglequest.model.JungleChallenge
import com.fmsstech.fmssgames.games.junglequest.model.JungleGameMode
import com.fmsstech.fmssgames.games.junglequest.model.JungleOption

/**
 * The four `*JungleMathContentProvider`s and four `*JungleLanguageContentProvider`s
 * all delegate here. Every option/prompt string used below is a
 * [LocalizedText.Resource] whose id is defined once and translated
 * independently in `values` / `values-tr` / `values-sw` / `values-ar`
 * (`jungle_quest_steps.md` Section 15) — the Kotlin challenge *structure* is
 * language-neutral by design (same as sharing a layout across locales), but
 * the actual authored words differ per locale (e.g. the "starts with letter"
 * challenge deliberately uses a different letter/word set per language
 * instead of literally translating one language's answer into another).
 *
 * Kiswahili and Arabic wording here is a good-faith placeholder for V1 and
 * has **not** been reviewed by a native-speaker education specialist — see
 * `games/jungle-quest/README.md` known limitations
 * (`jungle_quest_steps.md` Section 15 requires this review before release).
 */
internal object JungleContentLibrary {

    /** PRESCHOOL content is the easy tier, GRADE_1 medium, GRADE_2+ hard — matches the grade progression already used to author each challenge. */
    private fun GradeLevel.toDifficulty(): JungleDifficulty = when (this) {
        GradeLevel.PRESCHOOL -> JungleDifficulty.EASY
        GradeLevel.GRADE_1 -> JungleDifficulty.MEDIUM
        else -> JungleDifficulty.HARD
    }

    // ─── Math (numeric, language-neutral once authored) ───────────────────

    fun mathChallenges(): List<JungleChallenge> = listOf(
        preschoolShape(),
        preschoolBiggest(),
        grade1Addition(),
        grade1Subtraction(),
        grade2OddOneOut(),
        grade2Ascending(),
        grade2MultiplesOfThree(),
        grade2MatchResult()
    ) +
        additionChallenges() +
        subtractionChallenges() +
        multiplicationChallenges() +
        divisionChallenges() +
        biggestNumberChallenges() +
        smallestNumberChallenges() +
        oddOneOutChallenges() +
        ascendingChallenges() +
        descendingChallenges() +
        multiplesChallenges() +
        matchResultChallenges()

    private fun preschoolShape() = JungleChallenge.ChooseOne(
        id = "math_preschool_shape",
        supportedGrades = setOf(GradeLevel.PRESCHOOL),
        difficulty = JungleDifficulty.EASY,
        mode = JungleGameMode.CHOOSE_IMAGE,
        prompt = LocalizedText.Resource(R.string.game_jungle_quest_content_math_preschool_shape_prompt),
        options = listOf(
            JungleOption(
                id = "triangle",
                content = JungleAnswerContent.Image("triangle", ImageAsset.Vector(R.drawable.ic_jungle_quest_shape_triangle)),
                accessibilityLabel = LocalizedText.Resource(R.string.game_jungle_quest_a11y_shape_triangle)
            ),
            JungleOption(
                id = "circle",
                content = JungleAnswerContent.Image("circle", ImageAsset.Vector(R.drawable.ic_jungle_quest_shape_circle)),
                accessibilityLabel = LocalizedText.Resource(R.string.game_jungle_quest_a11y_shape_circle)
            ),
            JungleOption(
                id = "square",
                content = JungleAnswerContent.Image("square", ImageAsset.Vector(R.drawable.ic_jungle_quest_shape_square)),
                accessibilityLabel = LocalizedText.Resource(R.string.game_jungle_quest_a11y_shape_square)
            )
        ),
        correctOptionId = "triangle"
    )

    private fun preschoolBiggest() = JungleChallenge.ChooseOne(
        id = "math_preschool_biggest",
        supportedGrades = setOf(GradeLevel.PRESCHOOL),
        difficulty = JungleDifficulty.EASY,
        mode = JungleGameMode.CHOOSE_PATH,
        prompt = LocalizedText.Resource(R.string.game_jungle_quest_content_math_preschool_biggest_prompt),
        options = numberOptions(3, 7, 5),
        correctOptionId = "opt_7"
    )

    private fun grade1Addition() = JungleChallenge.ChooseOne(
        id = "math_grade1_addition",
        supportedGrades = setOf(GradeLevel.GRADE_1),
        difficulty = JungleDifficulty.MEDIUM,
        mode = JungleGameMode.CHOOSE_PATH,
        prompt = LocalizedText.Resource(R.string.game_jungle_quest_content_math_grade1_addition_prompt),
        options = numberOptions(13, 15, 17),
        correctOptionId = "opt_15"
    )

    private fun grade1Subtraction() = JungleChallenge.ChooseOne(
        id = "math_grade1_subtraction",
        supportedGrades = setOf(GradeLevel.GRADE_1),
        difficulty = JungleDifficulty.MEDIUM,
        mode = JungleGameMode.CHOOSE_PATH,
        prompt = LocalizedText.Resource(R.string.game_jungle_quest_content_math_grade1_subtraction_prompt),
        options = numberOptions(6, 7, 8),
        correctOptionId = "opt_7"
    )

    private fun grade2OddOneOut() = JungleChallenge.FindMismatch(
        id = "math_grade2_odd_one_out",
        supportedGrades = setOf(GradeLevel.GRADE_2),
        difficulty = JungleDifficulty.HARD,
        mode = JungleGameMode.FIND_MISMATCH,
        prompt = LocalizedText.Resource(R.string.game_jungle_quest_content_math_grade2_odd_one_out_prompt),
        options = numberOptions(4, 8, 7, 2),
        mismatchOptionId = "opt_7"
    )

    private fun grade2Ascending() = JungleChallenge.Sequence(
        id = "math_grade2_ascending",
        supportedGrades = setOf(GradeLevel.GRADE_2),
        difficulty = JungleDifficulty.HARD,
        mode = JungleGameMode.FOLLOW_SEQUENCE,
        prompt = LocalizedText.Resource(R.string.game_jungle_quest_content_math_grade2_ascending_prompt),
        options = numberOptions(6, 2, 9, 4),
        expectedOrder = listOf("opt_2", "opt_4", "opt_6", "opt_9")
    )

    private fun grade2MultiplesOfThree() = JungleChallenge.ChooseMany(
        id = "math_grade2_multiples_of_3",
        supportedGrades = setOf(GradeLevel.GRADE_2),
        difficulty = JungleDifficulty.HARD,
        mode = JungleGameMode.COLLECT_MATCHING_ITEMS,
        prompt = LocalizedText.Resource(R.string.game_jungle_quest_content_math_grade2_multiples_of_3_prompt),
        options = numberOptions(3, 5, 6, 8),
        correctOptionIds = setOf("opt_3", "opt_6")
    )

    private fun grade2MatchResult() = JungleChallenge.ChooseOne(
        id = "math_grade2_match_result",
        supportedGrades = setOf(GradeLevel.GRADE_2),
        difficulty = JungleDifficulty.HARD,
        mode = JungleGameMode.MATCH_RESULT,
        prompt = LocalizedText.Resource(R.string.game_jungle_quest_content_math_grade2_match_result_prompt),
        options = listOf(
            expressionOption("expr_9_9", 9, ArithmeticOperator.ADDITION, 9),
            expressionOption("expr_5_3", 5, ArithmeticOperator.MULTIPLICATION, 3),
            expressionOption("expr_20_4", 20, ArithmeticOperator.SUBTRACTION, 4)
        ),
        correctOptionId = "expr_9_9"
    )

    private fun numberOptions(vararg values: Long): List<JungleOption> = values.map { value ->
        JungleOption(
            id = "opt_$value",
            content = JungleAnswerContent.Number(value),
            accessibilityLabel = LocalizedText.Formatted(R.string.game_jungle_quest_a11y_option_number, listOf(value))
        )
    }

    private fun expressionOption(id: String, first: Long, operator: ArithmeticOperator, second: Long): JungleOption {
        val expression = ArithmeticExpression(first, operator, second)
        return JungleOption(
            id = id,
            content = JungleAnswerContent.Expression(expression),
            accessibilityLabel = LocalizedText.Formatted(R.string.game_jungle_quest_a11y_option_number, listOf(evaluate(expression)))
        )
    }

    private fun evaluate(expression: ArithmeticExpression): Long = when (expression.operator) {
        ArithmeticOperator.ADDITION -> expression.first + expression.second
        ArithmeticOperator.SUBTRACTION -> expression.first - expression.second
        ArithmeticOperator.MULTIPLICATION -> expression.first * expression.second
        ArithmeticOperator.DIVISION -> expression.first / expression.second
    }

    // ─── Math: generated challenge sets (parametrized templates, 60+ instances) ───

    private data class NumPair(val a: Long, val b: Long, val grade: GradeLevel)

    private fun additionChallenges(): List<JungleChallenge> = listOf(
        NumPair(1, 2, GradeLevel.PRESCHOOL),
        NumPair(2, 3, GradeLevel.PRESCHOOL),
        NumPair(3, 4, GradeLevel.PRESCHOOL),
        NumPair(8, 5, GradeLevel.GRADE_1),
        NumPair(7, 7, GradeLevel.GRADE_1),
        NumPair(11, 6, GradeLevel.GRADE_1),
        NumPair(9, 8, GradeLevel.GRADE_1),
        NumPair(15, 8, GradeLevel.GRADE_2),
        NumPair(23, 19, GradeLevel.GRADE_2),
        NumPair(34, 27, GradeLevel.GRADE_2),
        NumPair(2, 4, GradeLevel.PRESCHOOL),
        NumPair(5, 3, GradeLevel.PRESCHOOL),
        NumPair(4, 4, GradeLevel.PRESCHOOL),
        NumPair(6, 6, GradeLevel.GRADE_1),
        NumPair(9, 4, GradeLevel.GRADE_1),
        NumPair(12, 7, GradeLevel.GRADE_1),
        NumPair(14, 9, GradeLevel.GRADE_1),
        NumPair(28, 15, GradeLevel.GRADE_2),
        NumPair(41, 26, GradeLevel.GRADE_2),
        NumPair(53, 38, GradeLevel.GRADE_2)
    ).mapIndexed { index, (a, b, grade) ->
        val correct = a + b
        JungleChallenge.ChooseOne(
            id = "math_addition_${index + 1}",
            supportedGrades = setOf(grade),
            difficulty = grade.toDifficulty(),
            mode = JungleGameMode.CHOOSE_PATH,
            prompt = LocalizedText.Formatted(R.string.game_jungle_quest_content_math_addition_prompt, listOf(a, b)),
            options = numberOptions(correct - 2, correct, correct + 2),
            correctOptionId = "opt_$correct"
        )
    }

    private fun subtractionChallenges(): List<JungleChallenge> = listOf(
        NumPair(5, 2, GradeLevel.PRESCHOOL),
        NumPair(6, 2, GradeLevel.PRESCHOOL),
        NumPair(9, 4, GradeLevel.PRESCHOOL),
        NumPair(14, 6, GradeLevel.GRADE_1),
        NumPair(18, 9, GradeLevel.GRADE_1),
        NumPair(16, 7, GradeLevel.GRADE_1),
        NumPair(13, 5, GradeLevel.GRADE_1),
        NumPair(20, 12, GradeLevel.GRADE_2),
        NumPair(35, 18, GradeLevel.GRADE_2),
        NumPair(64, 29, GradeLevel.GRADE_2),
        NumPair(4, 1, GradeLevel.PRESCHOOL),
        NumPair(7, 3, GradeLevel.PRESCHOOL),
        NumPair(10, 4, GradeLevel.GRADE_1),
        NumPair(15, 7, GradeLevel.GRADE_1),
        NumPair(19, 9, GradeLevel.GRADE_1),
        NumPair(40, 17, GradeLevel.GRADE_2),
        NumPair(58, 29, GradeLevel.GRADE_2),
        NumPair(72, 35, GradeLevel.GRADE_2)
    ).mapIndexed { index, (a, b, grade) ->
        val correct = a - b
        JungleChallenge.ChooseOne(
            id = "math_subtraction_${index + 1}",
            supportedGrades = setOf(grade),
            difficulty = grade.toDifficulty(),
            mode = JungleGameMode.CHOOSE_PATH,
            prompt = LocalizedText.Formatted(R.string.game_jungle_quest_content_math_subtraction_prompt, listOf(a, b)),
            options = numberOptions(correct - 2, correct, correct + 2),
            correctOptionId = "opt_$correct"
        )
    }

    private fun multiplicationChallenges(): List<JungleChallenge> = listOf(
        NumPair(2, 2, GradeLevel.GRADE_1),
        NumPair(2, 3, GradeLevel.GRADE_1),
        NumPair(2, 4, GradeLevel.GRADE_1),
        NumPair(3, 3, GradeLevel.GRADE_2),
        NumPair(3, 4, GradeLevel.GRADE_2),
        NumPair(4, 4, GradeLevel.GRADE_2),
        NumPair(5, 3, GradeLevel.GRADE_2),
        NumPair(5, 4, GradeLevel.GRADE_2),
        NumPair(1, 5, GradeLevel.GRADE_1),
        NumPair(2, 5, GradeLevel.GRADE_1),
        NumPair(3, 2, GradeLevel.GRADE_1),
        NumPair(6, 3, GradeLevel.GRADE_2),
        NumPair(6, 4, GradeLevel.GRADE_2),
        NumPair(7, 3, GradeLevel.GRADE_2),
        NumPair(7, 4, GradeLevel.GRADE_2),
        NumPair(8, 3, GradeLevel.GRADE_2)
    ).mapIndexed { index, (a, b, grade) ->
        val correct = a * b
        JungleChallenge.ChooseOne(
            id = "math_multiplication_${index + 1}",
            supportedGrades = setOf(grade),
            difficulty = grade.toDifficulty(),
            mode = JungleGameMode.CHOOSE_PATH,
            prompt = LocalizedText.Formatted(R.string.game_jungle_quest_content_math_multiplication_prompt, listOf(a, b)),
            options = numberOptions(correct - 2, correct, correct + 2),
            correctOptionId = "opt_$correct"
        )
    }

    private fun divisionChallenges(): List<JungleChallenge> = listOf(
        NumPair(6, 2, GradeLevel.GRADE_1),
        NumPair(10, 2, GradeLevel.GRADE_1),
        NumPair(9, 3, GradeLevel.GRADE_2),
        NumPair(12, 4, GradeLevel.GRADE_2),
        NumPair(15, 3, GradeLevel.GRADE_2),
        NumPair(20, 5, GradeLevel.GRADE_2),
        NumPair(8, 2, GradeLevel.GRADE_1),
        NumPair(12, 3, GradeLevel.GRADE_1),
        NumPair(14, 2, GradeLevel.GRADE_2),
        NumPair(18, 3, GradeLevel.GRADE_2),
        NumPair(24, 4, GradeLevel.GRADE_2),
        NumPair(30, 5, GradeLevel.GRADE_2)
    ).mapIndexed { index, (a, b, grade) ->
        val correct = a / b
        JungleChallenge.ChooseOne(
            id = "math_division_${index + 1}",
            supportedGrades = setOf(grade),
            difficulty = grade.toDifficulty(),
            mode = JungleGameMode.CHOOSE_PATH,
            prompt = LocalizedText.Formatted(R.string.game_jungle_quest_content_math_division_prompt, listOf(a, b)),
            options = numberOptions(correct - 2, correct, correct + 2),
            correctOptionId = "opt_$correct"
        )
    }

    private data class NumTriple(val x: Long, val y: Long, val z: Long, val grade: GradeLevel)

    private fun biggestNumberChallenges(): List<JungleChallenge> = listOf(
        NumTriple(2, 7, 4, GradeLevel.PRESCHOOL),
        NumTriple(5, 9, 3, GradeLevel.PRESCHOOL),
        NumTriple(12, 18, 15, GradeLevel.GRADE_1),
        NumTriple(41, 29, 37, GradeLevel.GRADE_2),
        NumTriple(1, 4, 2, GradeLevel.PRESCHOOL),
        NumTriple(19, 22, 15, GradeLevel.GRADE_1),
        NumTriple(33, 47, 28, GradeLevel.GRADE_2),
        NumTriple(61, 58, 66, GradeLevel.GRADE_2)
    ).mapIndexed { index, (x, y, z, grade) ->
        JungleChallenge.ChooseOne(
            id = "math_biggest_${index + 1}",
            supportedGrades = setOf(grade),
            difficulty = grade.toDifficulty(),
            mode = JungleGameMode.CHOOSE_PATH,
            prompt = LocalizedText.Resource(R.string.game_jungle_quest_content_math_preschool_biggest_prompt),
            options = numberOptions(x, y, z),
            correctOptionId = "opt_${maxOf(x, y, z)}"
        )
    }

    private fun smallestNumberChallenges(): List<JungleChallenge> = listOf(
        NumTriple(8, 3, 6, GradeLevel.PRESCHOOL),
        NumTriple(9, 4, 7, GradeLevel.PRESCHOOL),
        NumTriple(16, 11, 14, GradeLevel.GRADE_1),
        NumTriple(52, 38, 45, GradeLevel.GRADE_2),
        NumTriple(9, 2, 5, GradeLevel.PRESCHOOL),
        NumTriple(21, 14, 17, GradeLevel.GRADE_1),
        NumTriple(44, 39, 50, GradeLevel.GRADE_2),
        NumTriple(77, 68, 73, GradeLevel.GRADE_2)
    ).mapIndexed { index, (x, y, z, grade) ->
        JungleChallenge.ChooseOne(
            id = "math_smallest_${index + 1}",
            supportedGrades = setOf(grade),
            difficulty = grade.toDifficulty(),
            mode = JungleGameMode.CHOOSE_PATH,
            prompt = LocalizedText.Resource(R.string.game_jungle_quest_content_math_smallest_prompt),
            options = numberOptions(x, y, z),
            correctOptionId = "opt_${minOf(x, y, z)}"
        )
    }

    private data class NumQuad(val values: List<Long>, val oddOneOut: Long, val grade: GradeLevel)

    private fun oddOneOutChallenges(): List<JungleChallenge> = listOf(
        NumQuad(listOf(6, 10, 9, 14), 9, GradeLevel.GRADE_2),
        NumQuad(listOf(3, 5, 4, 7), 4, GradeLevel.GRADE_1),
        NumQuad(listOf(12, 16, 13, 18), 13, GradeLevel.GRADE_2),
        NumQuad(listOf(21, 25, 22, 27), 22, GradeLevel.GRADE_2),
        NumQuad(listOf(2, 4, 7, 6), 7, GradeLevel.GRADE_1),
        NumQuad(listOf(11, 13, 16, 15), 16, GradeLevel.GRADE_2),
        NumQuad(listOf(20, 24, 28, 25), 25, GradeLevel.GRADE_2),
        NumQuad(listOf(31, 35, 39, 34), 34, GradeLevel.GRADE_2)
    ).mapIndexed { index, (values, mismatch, grade) ->
        JungleChallenge.FindMismatch(
            id = "math_odd_one_out_${index + 1}",
            supportedGrades = setOf(grade),
            difficulty = grade.toDifficulty(),
            mode = JungleGameMode.FIND_MISMATCH,
            prompt = LocalizedText.Resource(R.string.game_jungle_quest_content_math_grade2_odd_one_out_prompt),
            options = numberOptions(*values.toLongArray()),
            mismatchOptionId = "opt_$mismatch"
        )
    }

    private fun ascendingChallenges(): List<JungleChallenge> = listOf(
        NumQuad(listOf(8, 3, 10, 5), 0, GradeLevel.GRADE_1),
        NumQuad(listOf(15, 7, 20, 12), 0, GradeLevel.GRADE_2),
        NumQuad(listOf(45, 30, 50, 38), 0, GradeLevel.GRADE_2),
        NumQuad(listOf(6, 1, 9, 4), 0, GradeLevel.GRADE_1),
        NumQuad(listOf(3, 12, 7, 9), 0, GradeLevel.GRADE_1),
        NumQuad(listOf(22, 40, 15, 33), 0, GradeLevel.GRADE_2)
    ).mapIndexed { index, (values, _, grade) ->
        JungleChallenge.Sequence(
            id = "math_ascending_${index + 1}",
            supportedGrades = setOf(grade),
            difficulty = grade.toDifficulty(),
            mode = JungleGameMode.FOLLOW_SEQUENCE,
            prompt = LocalizedText.Resource(R.string.game_jungle_quest_content_math_grade2_ascending_prompt),
            options = numberOptions(*values.toLongArray()),
            expectedOrder = values.sorted().map { "opt_$it" }
        )
    }

    private fun descendingChallenges(): List<JungleChallenge> = listOf(
        NumQuad(listOf(5, 9, 2, 7), 0, GradeLevel.GRADE_1),
        NumQuad(listOf(18, 25, 11, 30), 0, GradeLevel.GRADE_2),
        NumQuad(listOf(60, 42, 55, 38), 0, GradeLevel.GRADE_2),
        NumQuad(listOf(10, 3, 8, 6), 0, GradeLevel.GRADE_1),
        NumQuad(listOf(4, 11, 2, 8), 0, GradeLevel.GRADE_1),
        NumQuad(listOf(29, 47, 18, 36), 0, GradeLevel.GRADE_2)
    ).mapIndexed { index, (values, _, grade) ->
        JungleChallenge.Sequence(
            id = "math_descending_${index + 1}",
            supportedGrades = setOf(grade),
            difficulty = grade.toDifficulty(),
            mode = JungleGameMode.FOLLOW_SEQUENCE,
            prompt = LocalizedText.Resource(R.string.game_jungle_quest_content_math_descending_prompt),
            options = numberOptions(*values.toLongArray()),
            expectedOrder = values.sortedDescending().map { "opt_$it" }
        )
    }

    private data class MultiplesSet(val factor: Long, val values: List<Long>, val grade: GradeLevel)

    private fun multiplesChallenges(): List<JungleChallenge> = listOf(
        MultiplesSet(2, listOf(4, 7, 6, 9), GradeLevel.GRADE_1),
        MultiplesSet(5, listOf(10, 12, 15, 18), GradeLevel.GRADE_2),
        MultiplesSet(10, listOf(20, 23, 30, 35), GradeLevel.GRADE_2),
        MultiplesSet(4, listOf(8, 10, 12, 14), GradeLevel.GRADE_2),
        MultiplesSet(3, listOf(6, 9, 10, 14), GradeLevel.GRADE_2),
        MultiplesSet(5, listOf(15, 20, 22, 28), GradeLevel.GRADE_2)
    ).mapIndexed { index, (factor, values, grade) ->
        JungleChallenge.ChooseMany(
            id = "math_multiples_${index + 1}",
            supportedGrades = setOf(grade),
            difficulty = grade.toDifficulty(),
            mode = JungleGameMode.COLLECT_MATCHING_ITEMS,
            prompt = LocalizedText.Formatted(R.string.game_jungle_quest_content_math_multiples_prompt, listOf(factor)),
            options = numberOptions(*values.toLongArray()),
            correctOptionIds = values.filter { it % factor == 0L }.map { "opt_$it" }.toSet()
        )
    }

    private data class MatchResultSet(
        val target: Long,
        val correctExpr: Triple<Long, ArithmeticOperator, Long>,
        val distractor1: Triple<Long, ArithmeticOperator, Long>,
        val distractor2: Triple<Long, ArithmeticOperator, Long>,
        val grade: GradeLevel
    )

    private fun matchResultChallenges(): List<JungleChallenge> = listOf(
        MatchResultSet(10, Triple(4L, ArithmeticOperator.ADDITION, 6L), Triple(3L, ArithmeticOperator.MULTIPLICATION, 2L), Triple(15L, ArithmeticOperator.SUBTRACTION, 3L), GradeLevel.GRADE_1),
        MatchResultSet(12, Triple(6L, ArithmeticOperator.ADDITION, 6L), Triple(4L, ArithmeticOperator.MULTIPLICATION, 2L), Triple(20L, ArithmeticOperator.SUBTRACTION, 5L), GradeLevel.GRADE_1),
        MatchResultSet(16, Triple(8L, ArithmeticOperator.ADDITION, 8L), Triple(4L, ArithmeticOperator.MULTIPLICATION, 3L), Triple(25L, ArithmeticOperator.SUBTRACTION, 6L), GradeLevel.GRADE_2),
        MatchResultSet(24, Triple(4L, ArithmeticOperator.MULTIPLICATION, 6L), Triple(30L, ArithmeticOperator.SUBTRACTION, 10L), Triple(9L, ArithmeticOperator.ADDITION, 9L), GradeLevel.GRADE_2),
        MatchResultSet(30, Triple(5L, ArithmeticOperator.MULTIPLICATION, 6L), Triple(40L, ArithmeticOperator.SUBTRACTION, 15L), Triple(14L, ArithmeticOperator.ADDITION, 14L), GradeLevel.GRADE_2),
        MatchResultSet(21, Triple(3L, ArithmeticOperator.MULTIPLICATION, 7L), Triple(30L, ArithmeticOperator.SUBTRACTION, 12L), Triple(5L, ArithmeticOperator.ADDITION, 9L), GradeLevel.GRADE_2)
    ).mapIndexed { index, set ->
        val correctId = "mr${index + 1}_correct"
        JungleChallenge.ChooseOne(
            id = "math_match_result_${index + 1}",
            supportedGrades = setOf(set.grade),
            difficulty = set.grade.toDifficulty(),
            mode = JungleGameMode.MATCH_RESULT,
            prompt = LocalizedText.Formatted(R.string.game_jungle_quest_content_math_match_result_prompt, listOf(set.target)),
            options = listOf(
                expressionOption(correctId, set.correctExpr.first, set.correctExpr.second, set.correctExpr.third),
                expressionOption("mr${index + 1}_d1", set.distractor1.first, set.distractor1.second, set.distractor1.third),
                expressionOption("mr${index + 1}_d2", set.distractor2.first, set.distractor2.second, set.distractor2.third)
            ),
            correctOptionId = correctId
        )
    }

    // ─── Language (word choices — see class doc for the per-locale authoring rule) ───

    fun languageChallenges(): List<JungleChallenge> = listOf(
        startsWithLetter(),
        livingThing(),
        mismatchCategory()
    ) +
        pickCategoryChallenges(WordCategory.FRUIT, R.string.game_jungle_quest_content_language_pick_fruit_prompt, "pick_fruit") +
        pickCategoryChallenges(WordCategory.ANIMAL, R.string.game_jungle_quest_content_language_pick_animal_prompt, "pick_animal") +
        pickCategoryChallenges(WordCategory.OBJECT, R.string.game_jungle_quest_content_language_pick_object_prompt, "pick_object") +
        mismatchWordChallenges(WordCategory.FRUIT, "fruit") +
        mismatchWordChallenges(WordCategory.ANIMAL, "animal") +
        mismatchWordChallenges(WordCategory.OBJECT, "object") +
        collectCategoryChallenges(WordCategory.FRUIT, "fruit", R.string.game_jungle_quest_content_language_collect_fruit_prompt) +
        collectCategoryChallenges(WordCategory.ANIMAL, "animal", R.string.game_jungle_quest_content_language_collect_animal_prompt) +
        collectCategoryChallenges(WordCategory.OBJECT, "object", R.string.game_jungle_quest_content_language_collect_object_prompt)

    private fun startsWithLetter() = JungleChallenge.ChooseOne(
        id = "language_starts_with_letter",
        supportedGrades = setOf(GradeLevel.PRESCHOOL, GradeLevel.GRADE_1),
        difficulty = JungleDifficulty.MEDIUM,
        mode = JungleGameMode.CHOOSE_PATH,
        prompt = LocalizedText.Resource(R.string.game_jungle_quest_content_language_starts_with_prompt),
        options = listOf(
            textOption("opt_1", R.string.game_jungle_quest_content_language_starts_with_opt_1),
            textOption("opt_2", R.string.game_jungle_quest_content_language_starts_with_opt_2),
            textOption("opt_3", R.string.game_jungle_quest_content_language_starts_with_opt_3)
        ),
        correctOptionId = "opt_1"
    )

    private fun livingThing() = JungleChallenge.ChooseOne(
        id = "language_living_thing",
        supportedGrades = setOf(GradeLevel.GRADE_1),
        difficulty = JungleDifficulty.MEDIUM,
        mode = JungleGameMode.CHOOSE_CATEGORY,
        prompt = LocalizedText.Resource(R.string.game_jungle_quest_content_language_living_prompt),
        options = listOf(
            textOption("opt_1", R.string.game_jungle_quest_content_language_living_opt_1),
            textOption("opt_2", R.string.game_jungle_quest_content_language_living_opt_2),
            textOption("opt_3", R.string.game_jungle_quest_content_language_living_opt_3)
        ),
        correctOptionId = "opt_1"
    )

    private fun mismatchCategory() = JungleChallenge.FindMismatch(
        id = "language_mismatch_category",
        supportedGrades = setOf(GradeLevel.GRADE_2),
        difficulty = JungleDifficulty.HARD,
        mode = JungleGameMode.FIND_MISMATCH,
        prompt = LocalizedText.Resource(R.string.game_jungle_quest_content_language_mismatch_prompt),
        options = listOf(
            textOption("opt_1", R.string.game_jungle_quest_content_language_mismatch_opt_1),
            textOption("opt_2", R.string.game_jungle_quest_content_language_mismatch_opt_2),
            textOption("opt_3", R.string.game_jungle_quest_content_language_mismatch_opt_3),
            textOption("opt_4", R.string.game_jungle_quest_content_language_mismatch_opt_4)
        ),
        mismatchOptionId = "opt_3"
    )

    private fun textOption(id: String, @androidx.annotation.StringRes resId: Int): JungleOption {
        val text = LocalizedText.Resource(resId)
        return JungleOption(id = id, content = JungleAnswerContent.Text(text), accessibilityLabel = text)
    }

    // ─── Language: fruit / animal / object word bank (emoji-led, 30 words → 50+ generated challenges) ───

    private enum class WordCategory { FRUIT, ANIMAL, OBJECT }

    private data class Word(val id: String, val category: WordCategory, @androidx.annotation.StringRes val resId: Int)

    private val wordBank: List<Word> = listOf(
        Word("apple", WordCategory.FRUIT, R.string.game_jungle_quest_content_word_apple),
        Word("banana", WordCategory.FRUIT, R.string.game_jungle_quest_content_word_banana),
        Word("orange", WordCategory.FRUIT, R.string.game_jungle_quest_content_word_orange),
        Word("grape", WordCategory.FRUIT, R.string.game_jungle_quest_content_word_grape),
        Word("strawberry", WordCategory.FRUIT, R.string.game_jungle_quest_content_word_strawberry),
        Word("watermelon", WordCategory.FRUIT, R.string.game_jungle_quest_content_word_watermelon),
        Word("pineapple", WordCategory.FRUIT, R.string.game_jungle_quest_content_word_pineapple),
        Word("cherry", WordCategory.FRUIT, R.string.game_jungle_quest_content_word_cherry),
        Word("lemon", WordCategory.FRUIT, R.string.game_jungle_quest_content_word_lemon),
        Word("mango", WordCategory.FRUIT, R.string.game_jungle_quest_content_word_mango),
        Word("cat", WordCategory.ANIMAL, R.string.game_jungle_quest_content_word_cat),
        Word("dog", WordCategory.ANIMAL, R.string.game_jungle_quest_content_word_dog),
        Word("bird", WordCategory.ANIMAL, R.string.game_jungle_quest_content_word_bird),
        Word("fish", WordCategory.ANIMAL, R.string.game_jungle_quest_content_word_fish),
        Word("horse", WordCategory.ANIMAL, R.string.game_jungle_quest_content_word_horse),
        Word("cow", WordCategory.ANIMAL, R.string.game_jungle_quest_content_word_cow),
        Word("sheep", WordCategory.ANIMAL, R.string.game_jungle_quest_content_word_sheep),
        Word("chicken", WordCategory.ANIMAL, R.string.game_jungle_quest_content_word_chicken),
        Word("turtle", WordCategory.ANIMAL, R.string.game_jungle_quest_content_word_turtle),
        Word("elephant", WordCategory.ANIMAL, R.string.game_jungle_quest_content_word_elephant),
        Word("chair", WordCategory.OBJECT, R.string.game_jungle_quest_content_word_chair),
        Word("door", WordCategory.OBJECT, R.string.game_jungle_quest_content_word_door),
        Word("ball", WordCategory.OBJECT, R.string.game_jungle_quest_content_word_ball),
        Word("car", WordCategory.OBJECT, R.string.game_jungle_quest_content_word_car),
        Word("book", WordCategory.OBJECT, R.string.game_jungle_quest_content_word_book),
        Word("pencil", WordCategory.OBJECT, R.string.game_jungle_quest_content_word_pencil),
        Word("clock", WordCategory.OBJECT, R.string.game_jungle_quest_content_word_clock),
        Word("key", WordCategory.OBJECT, R.string.game_jungle_quest_content_word_key),
        Word("umbrella", WordCategory.OBJECT, R.string.game_jungle_quest_content_word_umbrella),
        Word("bicycle", WordCategory.OBJECT, R.string.game_jungle_quest_content_word_bicycle)
    )

    private fun wordsOf(category: WordCategory) = wordBank.filter { it.category == category }
    private fun wordsExcept(category: WordCategory) = wordBank.filterNot { it.category == category }

    private fun wordOption(word: Word): JungleOption {
        val text = LocalizedText.Resource(word.resId)
        return JungleOption(id = word.id, content = JungleAnswerContent.Text(text), accessibilityLabel = text)
    }

    private val challengeGrades = listOf(GradeLevel.PRESCHOOL, GradeLevel.GRADE_1, GradeLevel.GRADE_2)

    /**
     * Two [JungleChallenge.ChooseOne] per word in [category] (different
     * distractor pairing each time): "Choose the fruit/animal/object." The
     * second pass reuses the same 10-word bank with an offset distractor
     * selection so every generated challenge still has a unique id/option
     * set without needing new localized word strings.
     */
    private fun pickCategoryChallenges(category: WordCategory, promptResId: Int, idPrefix: String): List<JungleChallenge> {
        val correctWords = wordsOf(category)
        val distractorPool = wordsExcept(category)
        val firstPass = correctWords.mapIndexed { index, word ->
            val d1 = distractorPool[index % distractorPool.size]
            val d2 = distractorPool[(index + 9) % distractorPool.size]
            JungleChallenge.ChooseOne(
                id = "language_${idPrefix}_${index + 1}",
                supportedGrades = setOf(challengeGrades[index % challengeGrades.size]),
                difficulty = challengeGrades[index % challengeGrades.size].toDifficulty(),
                mode = JungleGameMode.CHOOSE_CATEGORY,
                prompt = LocalizedText.Resource(promptResId),
                options = listOf(wordOption(word), wordOption(d1), wordOption(d2)),
                correctOptionId = word.id
            )
        }
        val secondPass = correctWords.mapIndexed { index, word ->
            val d1 = distractorPool[(index + 3) % distractorPool.size]
            val d2 = distractorPool[(index + 13) % distractorPool.size]
            JungleChallenge.ChooseOne(
                id = "language_${idPrefix}_${correctWords.size + index + 1}",
                supportedGrades = setOf(challengeGrades[(index + 1) % challengeGrades.size]),
                difficulty = challengeGrades[(index + 1) % challengeGrades.size].toDifficulty(),
                mode = JungleGameMode.CHOOSE_CATEGORY,
                prompt = LocalizedText.Resource(promptResId),
                options = listOf(wordOption(word), wordOption(d1), wordOption(d2)),
                correctOptionId = word.id
            )
        }
        return firstPass + secondPass
    }

    /** Groups of 3 same-category words + 1 outsider: "Choose the word that does not belong." */
    private fun mismatchWordChallenges(category: WordCategory, idPrefix: String): List<JungleChallenge> {
        val words = wordsOf(category)
        val distractorPool = wordsExcept(category)
        return (0 until 8).map { setIndex ->
            val base = setIndex * 3
            val same = listOf(
                words[base % words.size],
                words[(base + 1) % words.size],
                words[(base + 2) % words.size]
            )
            val distractor = distractorPool[setIndex % distractorPool.size]
            JungleChallenge.FindMismatch(
                id = "language_mismatch_${idPrefix}_${setIndex + 1}",
                supportedGrades = setOf(challengeGrades[setIndex % challengeGrades.size]),
                difficulty = challengeGrades[setIndex % challengeGrades.size].toDifficulty(),
                mode = JungleGameMode.FIND_MISMATCH,
                prompt = LocalizedText.Resource(R.string.game_jungle_quest_content_language_mismatch_prompt),
                options = (same + distractor).map(::wordOption),
                mismatchOptionId = distractor.id
            )
        }
    }

    /** "Collect every fruit/animal/object" from a mixed set of 4. */
    private fun collectCategoryChallenges(category: WordCategory, idPrefix: String, promptResId: Int): List<JungleChallenge> {
        val words = wordsOf(category)
        val distractorPool = wordsExcept(category)
        return (0 until 8).map { setIndex ->
            val base = setIndex * 2
            val correctPair = listOf(words[base % words.size], words[(base + 1) % words.size])
            val distractorPair = listOf(
                distractorPool[setIndex % distractorPool.size],
                distractorPool[(setIndex + 10) % distractorPool.size]
            )
            JungleChallenge.ChooseMany(
                id = "language_collect_${idPrefix}_${setIndex + 1}",
                supportedGrades = setOf(challengeGrades[(setIndex + 1) % challengeGrades.size]),
                difficulty = challengeGrades[(setIndex + 1) % challengeGrades.size].toDifficulty(),
                mode = JungleGameMode.COLLECT_MATCHING_ITEMS,
                prompt = LocalizedText.Resource(promptResId),
                options = (correctPair + distractorPair).map(::wordOption),
                correctOptionIds = correctPair.map { it.id }.toSet()
            )
        }
    }
}
