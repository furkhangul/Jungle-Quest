package com.fmsstech.fmssgames.games.junglequest.model

/**
 * A mascot's animation clip on the game field. [assetKey] matches the
 * `img_jq_mascot_<mascot>_<assetKey>_NN` drawable naming convention (see
 * [com.fmsstech.fmssgames.games.junglequest.ui.components.JungleMascotFrames]).
 */
enum class JungleMascotAnimationState(val assetKey: String, val frameCount: Int, val loop: Boolean) {
    IDLE(assetKey = "idle", frameCount = 8, loop = true),
    WALK(assetKey = "walk", frameCount = 8, loop = true),
    CELEBRATE(assetKey = "yes", frameCount = 8, loop = false),
    STUMBLE(assetKey = "no", frameCount = 6, loop = false),
    DANCE(assetKey = "dance", frameCount = 10, loop = true)
}
