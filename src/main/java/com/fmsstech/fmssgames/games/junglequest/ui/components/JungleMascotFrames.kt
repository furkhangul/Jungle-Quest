package com.fmsstech.fmssgames.games.junglequest.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.fmsstech.fmssgames.games.junglequest.model.JungleMascot
import com.fmsstech.fmssgames.games.junglequest.model.JungleMascotAnimationState

/**
 * Resolves a mascot sprite frame's drawable resource id from the
 * `img_jq_mascot_<mascot>_<state>_NN` naming convention.
 */
internal object JungleMascotFrames {
    @Composable
    fun resId(mascot: JungleMascot, state: JungleMascotAnimationState, frameIndex: Int): Int {
        val context = LocalContext.current
        val name = "img_jq_mascot_${mascot.assetKey}_${state.assetKey}_${frameIndex.toString().padStart(2, '0')}"
        return remember(name) { context.resources.getIdentifier(name, "drawable", context.packageName) }
    }
}
