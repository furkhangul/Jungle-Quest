package com.fmsstech.fmssgames.games.junglequest.content

import com.fmsstech.fmssgames.core.model.GradeLevel
import com.fmsstech.fmssgames.games.junglequest.model.JungleGameMode
import com.fmsstech.fmssgames.games.junglequest.model.LanguageCode
import com.fmsstech.fmssgames.games.junglequest.model.SubjectType
import javax.inject.Inject

class TurkishJungleLanguageContentProvider @Inject constructor() : JungleContentPackProvider {
    override val language = LanguageCode.TR
    override val subject = SubjectType.LANGUAGE

    override fun loadPack() = JungleContentPack(
        id = "jungle_quest_language_tr",
        version = 1,
        language = language,
        subject = subject,
        supportedGrades = setOf(GradeLevel.PRESCHOOL, GradeLevel.GRADE_1, GradeLevel.GRADE_2),
        supportedModes = setOf(
            JungleGameMode.CHOOSE_PATH,
            JungleGameMode.CHOOSE_CATEGORY,
            JungleGameMode.FIND_MISMATCH,
            JungleGameMode.COLLECT_MATCHING_ITEMS
        ),
        challenges = JungleContentLibrary.languageChallenges()
    )
}
