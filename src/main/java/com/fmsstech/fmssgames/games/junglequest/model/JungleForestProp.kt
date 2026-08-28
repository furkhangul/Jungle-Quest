package com.fmsstech.fmssgames.games.junglequest.model

/**
 * A static scenery cutout rendered from the mini-forest 3D pack. [assetKey]
 * matches the `img_jq_prop_<assetKey>` drawable naming convention (see
 * [com.fmsstech.fmssgames.games.junglequest.ui.components.JungleForestPropFrames]).
 */
enum class JungleForestProp(val assetKey: String) {
    TREE("tree"),
    TREE_HIGH("tree_high"),
    PLANT("plant"),
    PATCH_GRASS("patch_grass"),
    PATCH_DIRT("patch_dirt"),
    STONES("stones"),
    ROCKS_LOW("rocks_low"),
    FLAG("flag"),
    TENT("tent"),
    BRIDGE("bridge")
}
