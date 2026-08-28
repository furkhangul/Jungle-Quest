package com.fmsstech.fmssgames.games.junglequest.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.fmsstech.fmssgames.games.junglequest.model.JungleSkybox

/** Resolves a skybox's drawable resource id from the `img_jq_sky_<name>` naming convention. */
internal object JungleSkyboxFrames {
    @Composable
    fun resId(skybox: JungleSkybox): Int {
        val context = LocalContext.current
        val name = "img_jq_sky_${skybox.assetKey}"
        return remember(name) { context.resources.getIdentifier(name, "drawable", context.packageName) }
    }
}

/**
 * Full-bleed sky backdrop behind the menu/countdown/result chrome — the one
 * randomized per new game start (`jungle_quest_steps.md` UI pass). The fixed
 * fork-scene photos (`img_jq_scene_fork_*`) get the same [JungleSunGrade]
 * treatment separately in `JungleGameField.kt`; this applies it here too so
 * every background photo in the game — menus included — gets the identical
 * sunny grade rather than just the in-game scene.
 */
@Composable
fun JungleSkyboxBackground(skybox: JungleSkybox, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(JungleSkyboxFrames.resId(skybox)),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            colorFilter = JungleSunGrade.vividColorFilter,
            modifier = Modifier.fillMaxSize()
        )
        JungleSunGlowOverlay(moodTint = skybox.menuSunTint())
    }
}

/**
 * A lighter mood tint than the in-game fork scene's — the sky photos are
 * already the mood-setting art here (unlike the fork scene, which needs the
 * tint to convey a changed skybox on top of one fixed daytime render), so
 * this only needs to add warmth/vividness rather than carry the mood alone.
 */
private fun JungleSkybox.menuSunTint(): Color = when (this) {
    JungleSkybox.DAY -> Color(0xFFFFC94A).copy(alpha = 0.30f)
    JungleSkybox.MORNING -> Color(0xFFFF7A1F).copy(alpha = 0.30f)
    JungleSkybox.ALIEN -> Color(0xFFC53FE8).copy(alpha = 0.30f)
    JungleSkybox.SPACE -> Color(0xFF4A22B8).copy(alpha = 0.30f)
}
