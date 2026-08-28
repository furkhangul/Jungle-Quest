package com.fmsstech.fmssgames.games.junglequest.model

/**
 * Stable placement identifier for an answer gate/target (e.g. `"lane_0"`).
 *
 * This is a **presentation-only** concept — see `jungle_quest_steps.md` Section 12.1.
 * Answer correctness must never be derived from a [JungleLaneId] (no
 * `correctLane == LEFT` style logic); it is always resolved through
 * [com.fmsstech.fmssgames.games.junglequest.model.JungleChallenge]'s own
 * `correctOptionId` / `correctOptionIds` / `expectedOrder` / `mismatchOptionId`.
 * A lane's screen position may mirror under Arabic RTL; its [value] never changes.
 */
@JvmInline
value class JungleLaneId(val value: String)
