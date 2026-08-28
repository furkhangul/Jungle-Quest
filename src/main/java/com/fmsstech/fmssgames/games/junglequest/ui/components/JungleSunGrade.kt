package com.fmsstech.fmssgames.games.junglequest.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.drawscope.DrawScope

/**
 * A flat, semi-transparent color drawn with the default (SrcOver) blend mode
 * doesn't add sunlight — it dulls whatever's underneath, which is why the old
 * `.background(tint)` overlay approach on the background photos kept reading
 * as pale no matter how much its alpha went up (`JungleGameField.kt`'s
 * `sceneTint()` history). This grade instead: (1) boosts the photo's own
 * saturation so the low-poly art itself isn't washed out, (2) lays a
 * mood-colored tint with [androidx.compose.ui.graphics.BlendMode.Overlay],
 * which recolors midtones while preserving highlight/shadow contrast instead
 * of flattening it, and (3) adds a soft warm glow with
 * [androidx.compose.ui.graphics.BlendMode.Screen] — screen only ever
 * brightens, so it reads as an actual light source instead of a color wash.
 * Applied identically to every background photo in the game (fork scene +
 * every skybox) so they all get the same "sunny" treatment.
 */
object JungleSunGrade {
    /** Saturation boost applied to every background photo via `Image`'s own `colorFilter`. */
    val vividColorFilter: ColorFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(1.45f) })
}

/**
 * Draws [JungleSunGrade]'s mood tint + sun glow on top of whatever this
 * modifier is attached below (a background `Image`, typically) — meant to sit
 * in the same `Box` immediately after that image, exactly like the old
 * `.background(tint)` sibling it replaces.
 */
@Composable
fun JungleSunGlowOverlay(moodTint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        drawMoodOverlay(moodTint)
        drawSunGlow()
    }
}

private fun DrawScope.drawMoodOverlay(tint: Color) {
    drawRect(color = tint, blendMode = BlendMode.Overlay)
}

// Anchored right at the top corner, like real sunlight raking in from
// off-frame — Screen blend so it can only brighten, never darken/dull the art
// beneath it. Kept tight (small radius, eased falloff) so it reads as a
// corner accent rather than blowing out a third of the scene to near-white.
private fun DrawScope.drawSunGlow() {
    val radius = size.maxDimension * 0.35f
    val center = Offset(size.width * 0.92f, 0f)
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF6C4).copy(alpha = 0.5f), Color.Transparent),
            center = center,
            radius = radius
        ),
        blendMode = BlendMode.Screen
    )
}
