package com.fmsstech.fmssgames.games.junglequest.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.fmsstech.fmssgames.games.junglequest.model.JungleForestProp

/** Renders a single static forest-scenery cutout. */
@Composable
fun JungleForestPropImage(prop: JungleForestProp, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(JungleForestPropFrames.resId(prop)),
        contentDescription = null,
        modifier = modifier
    )
}
