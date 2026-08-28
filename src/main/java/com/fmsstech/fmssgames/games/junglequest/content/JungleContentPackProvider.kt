package com.fmsstech.fmssgames.games.junglequest.content

import com.fmsstech.fmssgames.games.junglequest.model.LanguageCode
import com.fmsstech.fmssgames.games.junglequest.model.SubjectType

/**
 * One implementation per (language, subject) pair. Implementations share the
 * engine and UI but never share content — see `jungle_quest_steps.md` Section 15.
 */
interface JungleContentPackProvider {

    val language: LanguageCode
    val subject: SubjectType

    fun loadPack(): JungleContentPack
}
