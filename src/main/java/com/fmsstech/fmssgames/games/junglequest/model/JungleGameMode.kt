package com.fmsstech.fmssgames.games.junglequest.model

/**
 * The presentation flavor of a [JungleChallenge] — which visual layout and
 * copy the UI uses. Several modes share the same underlying [JungleChallenge]
 * shape (e.g. [CHOOSE_PATH], [CHOOSE_IMAGE], [CHOOSE_CATEGORY], [FIND_MISSING_ITEM]
 * and [MATCH_RESULT] are all presentation variants of [JungleChallenge.ChooseOne]
 * distinguished by the [JungleAnswerContent] their options carry). Correctness
 * is always resolved by the underlying challenge shape, never by [JungleGameMode]
 * itself — see `jungle_quest_steps.md` Section 2 for the V1 mode list.
 */
enum class JungleGameMode {
    CHOOSE_PATH,
    CHOOSE_IMAGE,
    CHOOSE_CATEGORY,
    FOLLOW_SEQUENCE,
    FIND_MISSING_ITEM,
    MATCH_RESULT,
    FIND_MISMATCH,
    COLLECT_MATCHING_ITEMS,
    BUILD_BRIDGE
}
