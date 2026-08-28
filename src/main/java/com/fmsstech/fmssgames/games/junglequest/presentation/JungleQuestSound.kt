package com.fmsstech.fmssgames.games.junglequest.presentation

/**
 * Played via [com.fmsstech.fmssgames.games.junglequest.audio.JungleQuestSoundPlayer]
 * behind [com.fmsstech.fmssgames.games.junglequest.presentation.JungleQuestEffect.PlaySound].
 * [CHECKPOINT_COMPLETE] has no shipped clip (see `ASSET_LICENSES.md`'s
 * `games/jungle-quest` section) — the player silently no-ops for it, same as
 * any sound with no mapped resource.
 */
enum class JungleQuestSound {
    CORRECT,
    INCORRECT,
    CHECKPOINT_COMPLETE,
    TRAIL_COMPLETE
}
