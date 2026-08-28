package com.fmsstech.fmssgames.games.junglequest.content

import com.fmsstech.fmssgames.core.model.GradeLevel
import com.fmsstech.fmssgames.games.junglequest.model.JungleGameMode
import com.fmsstech.fmssgames.games.junglequest.model.LanguageCode
import com.fmsstech.fmssgames.games.junglequest.model.SubjectType
import javax.inject.Inject

class TurkishJungleMathContentProvider @Inject constructor() : JungleContentPackProvider {
    override val language = LanguageCode.TR
    override val subject = SubjectType.MATH

    override fun loadPack() = JungleContentPack(
        id = "jungle_quest_math_tr",
        version = 1,
        language = language,
        subject = subject,
        supportedGrades = setOf(GradeLevel.PRESCHOOL, GradeLevel.GRADE_1, GradeLevel.GRADE_2),
        supportedModes = setOf(
            JungleGameMode.CHOOSE_IMAGE,
            JungleGameMode.CHOOSE_PATH,
            JungleGameMode.FIND_MISMATCH,
            JungleGameMode.FOLLOW_SEQUENCE,
            JungleGameMode.COLLECT_MATCHING_ITEMS,
            JungleGameMode.MATCH_RESULT
        ),
        challenges = JungleContentLibrary.mathChallenges()
    )
}
