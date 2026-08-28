package com.fmsstech.fmssgames.games.junglequest.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.painterResource
import com.fmsstech.fmssgames.games.junglequest.R
import com.fmsstech.fmssgames.games.junglequest.model.JungleMascot
import com.fmsstech.fmssgames.games.junglequest.model.JungleMascotAnimationState
import kotlinx.coroutines.delay

private const val FRAME_DURATION_MILLIS = 90L

private val JetpackFlame = Color(0xFFFF9642)
private val JetpackFlameCore = Color(0xFFFFE199)

// img_jq_jetpack.webp is a real render of the Kenney jetpack pack's own FBX
// model (not a hand-drawn approximation) — its own width÷height, and where
// each nozzle sits along the bottom edge as a fraction of the image, both
// measured directly off that render so the flame lines up with the actual
// nozzles instead of a guessed position.
private const val JETPACK_IMAGE_ASPECT = 1396f / 1213f
private const val JETPACK_WIDTH_FRACTION = 0.55f // × the mascot's own width
private const val JETPACK_TOP_OFFSET_FRACTION = 0.06f // × the jetpack's own height, shifted up so the tanks clear the head
private const val JETPACK_LEFT_NOZZLE_X = 0.14f
private const val JETPACK_RIGHT_NOZZLE_X = 0.85f
private const val JETPACK_NOZZLE_Y = 0.96f

/**
 * Renders one frame of [mascot]'s [state] animation clip, advancing frames
 * on a fixed timer. Looping clips ([JungleMascotAnimationState.loop]) cycle
 * forever; one-shot clips (celebrate/stumble) hold on their last frame once
 * finished — the caller drives the state transition back to idle/walk.
 * Reduced-motion mode holds on the clip's first frame (no animation, but
 * still shows the mascot in the right pose).
 *
 * Every mascot always wears a jetpack — a real render of the Kenney jetpack
 * pack's FBX model (`img_jq_jetpack.webp`; see `games/jungle-quest/README.md`
 * known limitations for how it was produced, since the pack only ships a 3D
 * model, not a 2D sprite) — but [jetpackFiring] only lights the flame during
 * the actual post-answer flight, not while just walking around.
 */
@Composable
fun JungleMascotSprite(
    mascot: JungleMascot,
    state: JungleMascotAnimationState,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
    jetpackFiring: Boolean = false
) {
    var frameIndex by remember(mascot, state) { mutableIntStateOf(0) }

    LaunchedEffect(mascot, state, reducedMotion) {
        if (reducedMotion) return@LaunchedEffect
        while (true) {
            delay(FRAME_DURATION_MILLIS)
            val next = frameIndex + 1
            frameIndex = when {
                next < state.frameCount -> next
                state.loop -> 0
                else -> state.frameCount - 1 // hold on the last frame of a one-shot clip
            }
            if (!state.loop && frameIndex == state.frameCount - 1 && next >= state.frameCount) break
        }
    }

    BoxWithConstraints(modifier = modifier) {
        val jetpackWidth = maxWidth * JETPACK_WIDTH_FRACTION
        val jetpackHeight = jetpackWidth / JETPACK_IMAGE_ASPECT

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = -jetpackHeight * JETPACK_TOP_OFFSET_FRACTION)
                .size(width = jetpackWidth, height = jetpackHeight)
        ) {
            Image(
                painter = painterResource(R.drawable.img_jq_jetpack),
                contentDescription = null,
                modifier = Modifier.matchParentSize()
            )
            if (jetpackFiring && !reducedMotion) {
                JetpackFlames(modifier = Modifier.matchParentSize())
            }
        }

        Image(
            painter = painterResource(JungleMascotFrames.resId(mascot, state, frameIndex)),
            contentDescription = null,
            modifier = Modifier.matchParentSize()
        )
    }
}

/** Flame plumes positioned at the two nozzles measured off the actual jetpack render. */
@Composable
private fun JetpackFlames(modifier: Modifier = Modifier) {
    val flicker by rememberInfiniteTransition(label = "jetpackFlame").animateFloat(
        initialValue = 0.7f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(90, easing = LinearEasing), RepeatMode.Reverse),
        label = "jetpackFlameFlicker"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val nozzleWidth = w * 0.14f

        listOf(JETPACK_LEFT_NOZZLE_X, JETPACK_RIGHT_NOZZLE_X).forEach { xFrac ->
            val cx = w * xFrac
            val flameTop = h * JETPACK_NOZZLE_Y
            val outerHeight = h * 0.22f * flicker
            val innerHeight = outerHeight * 0.55f

            drawPath(path = flameBlob(cx, flameTop, nozzleWidth * 0.75f, outerHeight), color = JetpackFlame)
            drawPath(path = flameBlob(cx, flameTop, nozzleWidth * 0.42f, innerHeight), color = JetpackFlameCore)
        }
    }
}

/**
 * A wide, rounded flame blob — wider than the nozzle so it reads as a proper
 * plume instead of a thin straight-edged spike ("rope").
 */
private fun flameBlob(centerX: Float, top: Float, halfWidth: Float, height: Float): Path = Path().apply {
    moveTo(centerX - halfWidth, top)
    quadraticTo(centerX - halfWidth * 1.25f, top + height * 0.4f, centerX - halfWidth * 0.35f, top + height * 0.75f)
    quadraticTo(centerX - halfWidth * 0.12f, top + height * 1.05f, centerX, top + height)
    quadraticTo(centerX + halfWidth * 0.12f, top + height * 1.05f, centerX + halfWidth * 0.35f, top + height * 0.75f)
    quadraticTo(centerX + halfWidth * 1.25f, top + height * 0.4f, centerX + halfWidth, top)
    close()
}
