package com.fmsstech.fmssgames.games.junglequest.model

import androidx.annotation.StringRes
import com.fmsstech.fmssgames.games.junglequest.R

/**
 * A selectable animal companion, chosen on the character-select screen shown
 * after the tutorial and before the countdown. [assetKey] is the segment used
 * to build this mascot's sprite-frame drawable names (see
 * [com.fmsstech.fmssgames.games.junglequest.ui.components.JungleMascotSprite]).
 */
enum class JungleMascot(val assetKey: String, @StringRes val labelRes: Int) {
    FOX(assetKey = "fox", labelRes = R.string.game_jungle_quest_mascot_fox),
    BUNNY(assetKey = "bunny", labelRes = R.string.game_jungle_quest_mascot_bunny),
    PANDA(assetKey = "panda", labelRes = R.string.game_jungle_quest_mascot_panda),
    CAT(assetKey = "cat", labelRes = R.string.game_jungle_quest_mascot_cat),
    LION(assetKey = "lion", labelRes = R.string.game_jungle_quest_mascot_lion);

    companion object {
        val Default = FOX
    }
}
