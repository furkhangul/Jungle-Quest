package com.fmsstech.fmssgames.games.junglequest.model

enum class JungleInputLockReason {
    NONE,
    CHECKING,
    FEEDBACK,
    ROUTE_ANIMATION,
    PAUSED,
    COMPLETED
}

/** Prevents double taps and stray input from producing a second evaluation — see `jungle_quest_steps.md` Section 25. */
data class JungleInputLock(
    val isLocked: Boolean,
    val reason: JungleInputLockReason
) {
    companion object {
        val Unlocked = JungleInputLock(isLocked = false, reason = JungleInputLockReason.NONE)
    }
}
