package com.fmsstech.fmssgames.games.junglequest.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.fmsstech.fmssgames.games.junglequest.model.JungleForestProp

/** Resolves a forest prop's drawable resource id from the `img_jq_prop_<name>` naming convention. */
internal object JungleForestPropFrames {
    @Composable
    fun resId(prop: JungleForestProp): Int {
        val context = LocalContext.current
        val name = "img_jq_prop_${prop.assetKey}"
        return remember(name) { context.resources.getIdentifier(name, "drawable", context.packageName) }
    }
}
