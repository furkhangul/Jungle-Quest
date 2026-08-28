package com.fmsstech.fmssgames.games.junglequest.content

/** Never crashes the game — an [Invalid] pack is excluded, not thrown (`jungle_quest_steps.md` Section 6). */
sealed interface JungleContentValidationResult {
    data class Valid(val pack: JungleContentPack) : JungleContentValidationResult
    data class Invalid(val packId: String, val reasons: List<String>) : JungleContentValidationResult
}
