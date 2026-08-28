package com.fmsstech.fmssgames.games.junglequest.model

/**
 * One of 5 sky backdrops (Kenney skyboxes pack, cropped to a horizon band).
 * [assetKey] matches the `img_jq_sky_<assetKey>` drawable naming convention
 * (see [com.fmsstech.fmssgames.games.junglequest.ui.components.JungleSkyboxFrames]).
 * One is picked at random per new game start and stays fixed for that whole
 * play-through (`JungleQuestViewModel.handleInitialize`), not re-rolled per screen.
 */
enum class JungleSkybox(val assetKey: String) {
    DAY("day"),
    MORNING("morning"),
    ALIEN("alien"),
    SPACE("space")
}
