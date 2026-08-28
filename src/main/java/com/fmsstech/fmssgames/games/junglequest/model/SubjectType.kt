package com.fmsstech.fmssgames.games.junglequest.model

/**
 * Curriculum subject a [com.fmsstech.fmssgames.games.junglequest.content.JungleContentPack]
 * teaches. The jungle is only a visual theme — the engine and UI never branch
 * on [SubjectType] (`jungle_quest_steps.md` Section 3 / Section 7 "Kritik kural").
 */
enum class SubjectType {
    MATH,
    LANGUAGE,
    /** No dedicated content pack — [com.fmsstech.fmssgames.games.junglequest.content.JungleContentLoader] merges the MATH and LANGUAGE packs for the session's language instead. */
    MIXED,
    SCIENCE,
    LOGIC,
    GENERAL_KNOWLEDGE
}
