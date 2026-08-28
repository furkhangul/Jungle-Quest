package com.fmsstech.fmssgames.games.junglequest.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.util.lerp
import com.fmsstech.fmssgames.core.designsystem.theme.FMSSRadius
import com.fmsstech.fmssgames.core.designsystem.theme.LocalFMSSSpacing
import com.fmsstech.fmssgames.core.ui.resolve
import com.fmsstech.fmssgames.games.junglequest.R
import com.fmsstech.fmssgames.games.junglequest.model.JungleAnswerTargetState
import com.fmsstech.fmssgames.games.junglequest.model.JungleCheckpoint
import com.fmsstech.fmssgames.games.junglequest.model.JungleForestProp
import com.fmsstech.fmssgames.games.junglequest.model.JungleMascot
import com.fmsstech.fmssgames.games.junglequest.model.JungleMascotAnimationState
import com.fmsstech.fmssgames.games.junglequest.model.JungleSkybox
import com.fmsstech.fmssgames.games.junglequest.world.JungleSegmentType
import kotlinx.coroutines.delay

/**
 * One explorer's play area: task prompt, and a forest scene where every
 * answer is a physical path forking away from the explorer — tapping one
 * walks the explorer toward it; a correct path is walked through, a wrong
 * one is walked partway then blocked (explorer returns to the fork).
 *
 * The whole field is pinned to LTR (`jungle_quest_steps.md` Section 12.1) —
 * the jungle field is a physical coordinate space, not a reading-direction
 * concern, so gate order and explorer movement never mirror under Arabic.
 * Outer chrome (header, prompt text alignment) still follows the ambient
 * layout direction because [com.fmsstech.fmssgames.core.ui.resolve] resolves
 * RTL-aware strings; only geometry here is pinned.
 */
@Composable
fun JungleGameField(
    checkpoint: JungleCheckpoint,
    targetStates: Map<String, JungleAnswerTargetState>,
    sequencePositions: Map<String, Int>,
    isTraversingRoute: Boolean,
    hintAvailable: Boolean,
    // True once at least one wrong option has already been eliminated for
    // this checkpoint — fades the hint button so it reads as "already used"
    // instead of staying as visually inviting as a fresh, untouched hint.
    hintUsed: Boolean,
    effectsEnabled: Boolean,
    reducedMotion: Boolean,
    mascot: JungleMascot,
    skybox: JungleSkybox,
    onTargetTap: (String) -> Unit,
    onHintRequested: () -> Unit,
    onRouteTraversalCompleted: () -> Unit,
    modifier: Modifier = Modifier,
    // Solo (default) keeps the exit "camera rush" finale untouched. Only 1v1's
    // short, stacked halves set this, pulling that finale lower/smaller so it
    // stays inside the half instead of ballooning past its top edge.
    compactExitEffect: Boolean = false,
    // Bound to the exit-flight finale's own lifetime — starts right as it
    // begins, stops either when it finishes naturally or the player taps to
    // skip it (see the shared LaunchedEffect in JungleForkScene). No-ops by
    // default so every existing call site/preview stays unaffected.
    onFlightEffectStart: () -> Unit = {},
    onFlightEffectStop: () -> Unit = {}
) {
    val spacing = LocalFMSSSpacing.current

    // No solid full-field backdrop here anymore — the fork scene photo IS the
    // game's visual surface and owns the whole area; only the prompt gets its
    // own compact, barely-transparent pill so the question reads clearly
    // without covering the scene.
    Box(modifier = modifier.fillMaxSize()) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            JungleForkScene(
                checkpoint = checkpoint,
                targetStates = targetStates,
                sequencePositions = sequencePositions,
                isTraversingRoute = isTraversingRoute,
                effectsEnabled = effectsEnabled,
                reducedMotion = reducedMotion,
                mascot = mascot,
                skybox = skybox,
                onTargetTap = onTargetTap,
                onRouteTraversalCompleted = onRouteTraversalCompleted,
                modifier = Modifier.fillMaxSize(),
                compactExitEffect = compactExitEffect,
                onFlightEffectStart = onFlightEffectStart,
                onFlightEffectStop = onFlightEffectStop
            )
        }

        JungleQuestionBox(
            text = checkpoint.challenge.prompt.resolve(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(spacing.space3)
        )

        if (hintAvailable) {
            JungleHudIconButton(
                icon = Icons.Default.Lightbulb,
                onClick = onHintRequested,
                contentDescription = stringResource(R.string.game_jungle_quest_hint_button),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    // The settings button sits at space5 (32dp) from the shared
                    // screen edge, but this field is already inset by space3
                    // (16dp) via PlayerField's own outer padding in solo mode —
                    // padding by space5 here again would stack on top of that
                    // and land 48dp deep, sitting visibly higher than the
                    // settings pill. space3 here restores the same 32dp total
                    // so both HUD buttons sit on the same baseline.
                    .padding(spacing.space3)
                    .alpha(if (hintUsed) HINT_USED_BUTTON_ALPHA else 1f)
            )
        }
    }
}

// Slow enough that the walk-cycle frames actually read as footsteps covering
// ground, instead of the explorer looking like it glides/snaps to the gate.
// Bumped up from 950/1450 alongside the lane x-fraction recalibration above —
// the corrected (geometrically accurate) lane positions sit farther from
// center than the old eyeballed ones, so the same duration now covers more
// lateral distance; without slowing down to match, the walk-cycle frames
// can't keep up with the ground covered and the sprite reads as teleporting/
// sliding rather than walking.
private const val NORMAL_TRAVERSAL_MILLIS = 1300L
private const val REDUCED_MOTION_MILLIS = 150L
private const val WALK_BOB_MILLIS = 180
private val WALK_BOB_HEIGHT = 5.dp

private val SCENE_MIN_HEIGHT = 360.dp
private val MASCOT_NEAR_SIZE = 92.dp
private val MASCOT_FAR_SIZE = 46.dp
private const val GATE_SCALE = 0.72f
private val GATE_LAYOUT_SIZE = 120.dp

private const val OBSTACLE_DROP_MILLIS = 450
private val OBSTACLE_SIZE = 96.dp
private val OBSTACLE_DROP_DISTANCE = 90.dp
// Two rocks placed edge-to-edge (dipdibe) around the path's center, not
// spread across it — dp offsets (not width fractions) so they touch exactly
// regardless of the container's size.
private val OBSTACLE_CLUSTER_OFFSETS = listOf(-OBSTACLE_SIZE / 2, OBSTACLE_SIZE / 2)
private const val HINT_BLOCKED_CARD_ALPHA = 0.35f
private const val HINT_USED_BUTTON_ALPHA = 0.5f

// The post-answer exit: its own dedicated (slow, deliberate) clock, not the
// normal walk speed. (1) 0..EXIT_LAUNCH_FRACTION: a quick hop up beside the
// card. (2) the rest: ONE continuous approach toward the camera — spinning,
// zigzagging, and growing gradually the whole way (not held in place before
// a sudden late rush) — with the spin/zigzag itself only winding down in the
// last stretch (ZIGZAG_FADE_START_FRACTION..1) as it steadies and centers,
// landing exactly when EXIT_TOTAL_MILLIS elapses and the next checkpoint
// takes over.
private const val EXIT_TOTAL_MILLIS = 4200
private const val EXIT_LAUNCH_FRACTION = 0.12f
private const val SPIN_DAMP_START_FRACTION = 0.2f // spin/zigzag hold steady this far into the approach, then wind down
private const val EXIT_LAUNCH_HOP = 0.08f // how far above the gate the liftoff hop clears
private const val ZIGZAG_PERIOD_MILLIS = 850
private const val ZIGZAG_AMPLITUDE = 0.3f
private const val SPIN_PERIOD_MILLIS = 900
private const val CAMERA_RUSH_SIZE_FACTOR = 1.5f // × the larger of the scene's own width/height
private const val CAMERA_CENTER_X = 0.5f
private const val CAMERA_RUSH_Y = 1.15f // past START_DEPTH — rushing toward/into the viewer, not up and away

// 1v1's stacked halves are much shorter than solo's full-height scene, but
// the exit finale still grows to a fraction of maxWidth (which stays full
// screen width either way) — on a short container that huge a sprite,
// centered near/past CAMERA_RUSH_Y, balloons past the container's own top
// edge instead of reading as "flying at the camera". compactExitEffect pulls
// the rush lower (contained within the shorter frame) and caps the growth to
// the container's own short dimension — solo never sets this, so it is
// completely unaffected.
private const val COMPACT_CAMERA_RUSH_Y = 0.85f
private const val COMPACT_CAMERA_RUSH_SIZE_FACTOR = 0.95f

/**
 * Mood tint for the fork-scene photo, drawn by [JungleSunGlowOverlay] with
 * `BlendMode.Overlay` (see `JungleSunGrade.kt`) rather than a flat alpha
 * wash — that blend mode can afford a much stronger alpha than the old
 * plain-background tint ever could without just flattening/dulling the photo.
 */
private fun JungleSkybox.sceneTint(): Color = when (this) {
    JungleSkybox.DAY -> Color(0xFFFFC94A).copy(alpha = 0.55f)
    JungleSkybox.MORNING -> Color(0xFFFF7A1F).copy(alpha = 0.55f)
    JungleSkybox.ALIEN -> Color(0xFFC53FE8).copy(alpha = 0.55f)
    JungleSkybox.SPACE -> Color(0xFF4A22B8).copy(alpha = 0.55f)
}

// Fractions of the scene's height, 0 = far/top, 1 = near/bottom (where the explorer
// starts, closest to the "camera") — matched by eye against the actual rendered
// fork-clearing photo for each path count, since the real camera perspective means
// gate x-positions are NOT evenly spread and the visible (unobstructed-by-trees)
// gate depth differs from a naive geometric guess.
private const val START_DEPTH = 0.93f
private const val ENTRY_OFFSCREEN_DEPTH = 1.35f

private class ForkLayout(val gateDepth: Float, val laneXFractions: List<Float>)

// The shipped `img_jq_scene_fork_*.webp` source images are all 1700×490 —
// used to correct FORK_LAYOUTS' x-fractions for whatever cropping
// ContentScale.Crop applies at the actual on-screen container size (see
// `laneXFraction` in JungleForkScene).
private const val FORK_IMAGE_ASPECT = 1700f / 490f

// x-fractions measured directly from the shipped `img_jq_scene_fork_*` pixels
// (sampling the dirt-colored path band near gateDepth and extrapolating the
// occluded outer lanes' convergence from clean rows further down). gateDepth
// was pulled down from the original 0.50 to 0.63 — closer to the explorer, so
// the tappable gate cards land lower on screen for reach on a tall,
// board-mounted tablet — and laneXFractions were recomputed for that new row
// by the same straight-line-convergence model `laneXFractionAtDepth` already
// uses (center at START_DEPTH, full spread at the old 0.50 row), then
// verified by overlaying the computed points on the actual source photos:
// still squarely on the dirt track, not drifted into the trees.
private val FORK_LAYOUTS = mapOf(
    2 to ForkLayout(gateDepth = 0.63f, laneXFractions = listOf(0.404f, 0.591f)),
    3 to ForkLayout(gateDepth = 0.63f, laneXFractions = listOf(0.369f, 0.500f, 0.640f)),
    4 to ForkLayout(gateDepth = 0.63f, laneXFractions = listOf(0.344f, 0.453f, 0.546f, 0.654f))
)
private val DEFAULT_FORK_LAYOUT = requireNotNull(FORK_LAYOUTS[3])

private fun forkLayoutFor(laneCount: Int): ForkLayout = FORK_LAYOUTS[laneCount] ?: DEFAULT_FORK_LAYOUT

/** Background art was rendered separately per path count — see `img_jq_scene_fork_<N>`. */
@Composable
private fun forkSceneBackgroundRes(laneCount: Int): Int {
    val context = LocalContext.current
    val name = "img_jq_scene_fork_${laneCount.coerceIn(2, 4)}"
    return remember(name) { context.resources.getIdentifier(name, "drawable", context.packageName) }
}

/**
 * The fork itself: N dirt paths diverge from the explorer's feet toward N
 * gates (one per answer). [checkpoint.answerTargets] order decides left-to-right
 * gate order; positions are evenly spread rather than reusing the legacy
 * [com.fmsstech.fmssgames.games.junglequest.world.JungleSegmentDefinition]
 * lane fractions, which were authored for the old flat-strip layout and skew
 * left for option counts under 4.
 */
@Composable
private fun JungleForkScene(
    checkpoint: JungleCheckpoint,
    targetStates: Map<String, JungleAnswerTargetState>,
    sequencePositions: Map<String, Int>,
    isTraversingRoute: Boolean,
    effectsEnabled: Boolean,
    reducedMotion: Boolean,
    mascot: JungleMascot,
    skybox: JungleSkybox,
    onTargetTap: (String) -> Unit,
    onRouteTraversalCompleted: () -> Unit,
    modifier: Modifier = Modifier,
    compactExitEffect: Boolean = false,
    onFlightEffectStart: () -> Unit = {},
    onFlightEffectStop: () -> Unit = {}
) {
    val durationMillis = if (reducedMotion) REDUCED_MOTION_MILLIS else NORMAL_TRAVERSAL_MILLIS
    val animSpec = if (reducedMotion) snap() else tween<Float>(durationMillis.toInt())

    val targets = checkpoint.answerTargets
    val laneCount = targets.size.coerceAtLeast(1)
    val forkLayout = forkLayoutFor(laneCount)
    val backgroundRes = forkSceneBackgroundRes(laneCount)
    val blockedDepth = (START_DEPTH + forkLayout.gateDepth) / 2f

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = SCENE_MIN_HEIGHT)
            .clip(FMSSRadius.lg)
    ) {
        // ContentScale.Crop scales the (much wider) source photo up until it
        // fills the container on its limiting dimension, then crops the
        // overflow evenly off both sides. FORK_LAYOUTS' x-fractions are
        // measured against the FULL source image, so on any container whose
        // aspect ratio differs from the photo's own, a raw fraction no longer
        // points at the same on-screen spot once cropped — this maps it
        // forward so gates/obstacles/the walked line land exactly on the
        // rendered dirt path regardless of container shape (solo or a 1v1
        // side-by-side half — both use identical full-bleed sizing here).
        val containerAspect = maxWidth / maxHeight
        val visibleXSpan = (containerAspect / FORK_IMAGE_ASPECT).coerceAtMost(1f)
        fun laneXFraction(index: Int): Float {
            val raw = forkLayout.laneXFractions.getOrElse(index) { (index + 1f) / (laneCount + 1f) }
            return 0.5f + (raw - 0.5f) / visibleXSpan
        }

        // All paths converge to dead-center (0.5) at the explorer's own start
        // depth (START_DEPTH) and only reach a lane's full x-fraction once
        // they arrive at the gate (forkLayout.gateDepth) — that's how the fork
        // photo's perspective is drawn. Anything placed partway along a path
        // (e.g. a hint-blocking obstacle) must interpolate its x the same way,
        // not jump straight to the gate's final x — using the full lane
        // fraction at a shallower depth put obstacles out in the trees beside
        // the path instead of on the dirt track.
        fun laneXFractionAtDepth(index: Int, depth: Float): Float {
            val t = ((START_DEPTH - depth) / (START_DEPTH - forkLayout.gateDepth)).coerceIn(0f, 1f)
            return lerp(0.5f, laneXFraction(index), t)
        }

        // Only a fully-evaluated answer (CORRECT/INCORRECT) drives movement — a bare
        // SELECTED (mid-progress ChooseMany/Sequence taps) leaves the explorer put,
        // since "walk one path" only makes sense once the pick is final.
        val activeIndex = targets.indexOfFirst { target ->
            val state = targetStates[target.id]
            state == JungleAnswerTargetState.CORRECT || state == JungleAnswerTargetState.INCORRECT
        }.let { if (it < 0) null else it }
        val activeState = activeIndex?.let { targetStates[targets[it].id] }

        val targetXFraction = activeIndex?.let(::laneXFraction) ?: 0.5f

        // Decided once per movement target (not by comparing live position every
        // frame) — a per-frame comparison flickers rapidly as the explorer's
        // position converges on the target near the end of the walk, which read
        // as fast/glitchy sideways jitter rather than a clean turn. Holds its
        // last value while retreating back to center after a wrong answer, so
        // the explorer keeps facing the gate it was turned away from.
        var facingLeft by remember(checkpoint.id) { mutableStateOf(false) }
        LaunchedEffect(activeIndex) {
            if (activeIndex != null) facingLeft = targetXFraction < 0.5f
        }

        // The explorer exits off-screen (small, near the top) at the end of a correct
        // walk, then the next checkpoint starts fresh back at the bottom. Rather than
        // popping straight into place there, it snaps just off the BOTTOM of the frame
        // instead (invisible) and then walks up into START_DEPTH once isFreshCheckpoint
        // flips — reading as the explorer arriving on foot rather than teleporting in.
        var isFreshCheckpoint by remember(checkpoint.id) { mutableStateOf(true) }
        var isEnteringScene by remember(checkpoint.id) { mutableStateOf(false) }
        LaunchedEffect(checkpoint.id) {
            isFreshCheckpoint = false
            isEnteringScene = true
            delay(durationMillis)
            isEnteringScene = false
        }
        // Only isFreshCheckpoint's one-time off-screen placement ever snaps — every
        // other move (approach, wrong-answer bounce, entry walk-in) shares the same
        // walking-paced tween as an ordinary gate-to-gate walk.
        val approachAnimSpec = if (isFreshCheckpoint) snap() else animSpec

        val approachTargetY = when {
            isFreshCheckpoint -> ENTRY_OFFSCREEN_DEPTH
            activeState == JungleAnswerTargetState.CORRECT -> forkLayout.gateDepth
            activeState == JungleAnswerTargetState.INCORRECT -> blockedDepth
            else -> START_DEPTH
        }

        // A wrong answer only walks partway (to blockedDepth, short of the
        // gate's own row) — its x must be the path's interpolated position at
        // THAT depth, not the gate's full x-fraction, or the straight-line
        // animation between the two independently-animated floats cuts across
        // open ground instead of following the dirt track (exactly the bug
        // `laneXFractionAtDepth`'s own doc comment above warns obstacle
        // placement about, just not applied here to the explorer itself).
        val approachTargetX = if (activeState == JungleAnswerTargetState.INCORRECT) {
            activeIndex?.let { laneXFractionAtDepth(it, blockedDepth) } ?: targetXFraction
        } else {
            targetXFraction
        }

        val approachFx by animateFloatAsState(targetValue = approachTargetX, animationSpec = approachAnimSpec, label = "forkX")
        val approachFy by animateFloatAsState(targetValue = approachTargetY, animationSpec = approachAnimSpec, label = "forkY")

        // The post-answer exit runs on its own slower, dedicated clock (not the
        // normal walk speed) — it needs room for a calm straight liftoff before
        // easing into the wide, gradual turbulence, rather than feeling rushed.
        // A tap anywhere on the scene while it's flying skips straight to the
        // next checkpoint instead of waiting out the rest of the show; without
        // a tap it plays out exactly as before.
        var exitProgress by remember(checkpoint.id) { mutableFloatStateOf(0f) }
        var skipExit by remember(checkpoint.id) { mutableStateOf(false) }
        LaunchedEffect(isTraversingRoute, skipExit) {
            if (!isTraversingRoute) {
                exitProgress = 0f
                skipExit = false
                onFlightEffectStop()
                return@LaunchedEffect
            }
            if (reducedMotion || skipExit) {
                // Either there's no flight to accompany (reducedMotion skips
                // straight to the end) or the player just tapped to skip one
                // already playing — either way, the whoosh stops here.
                exitProgress = 1f
                onFlightEffectStop()
                onRouteTraversalCompleted()
                return@LaunchedEffect
            }
            onFlightEffectStart()
            val progress = Animatable(0f)
            progress.animateTo(1f, animationSpec = tween(EXIT_TOTAL_MILLIS, easing = LinearEasing)) {
                exitProgress = value
            }
            onFlightEffectStop()
            onRouteTraversalCompleted()
        }
        // Two exit beats: (1) a quick hop up beside the card it walked to,
        // then (2) one continuous approach toward the camera — spinning and
        // zigzagging the whole way, gradually closing the distance and
        // growing rather than holding still-in-place before a sudden rush.
        // Spin/zigzag stay lively for the early-mid "flying show" but wind
        // down well before the finale — a big sprite still spinning fast
        // right up against the camera reads as chaotic, not dramatic — so it
        // steadies and centers while there's still room left to do it in.
        val postLaunchProgress = ((exitProgress - EXIT_LAUNCH_FRACTION) / (1f - EXIT_LAUNCH_FRACTION)).coerceIn(0f, 1f)
        val closenessDamping = 1f - ((postLaunchProgress - SPIN_DAMP_START_FRACTION) / (1f - SPIN_DAMP_START_FRACTION)).coerceIn(0f, 1f)

        val zigzagTransition = rememberInfiniteTransition(label = "exitZigzag")
        val zigzagRaw by zigzagTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2 * Math.PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(ZIGZAG_PERIOD_MILLIS, easing = LinearEasing)),
            label = "exitZigzagValue"
        )
        val zigzagValue = if (reducedMotion || !effectsEnabled) 0f else kotlin.math.sin(zigzagRaw)

        val spinTransition = rememberInfiniteTransition(label = "exitSpin")
        val spinRaw by spinTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(SPIN_PERIOD_MILLIS, easing = LinearEasing)),
            label = "exitSpinValue"
        )

        val cameraRushY = if (compactExitEffect) COMPACT_CAMERA_RUSH_Y else CAMERA_RUSH_Y
        val fy = when {
            !isTraversingRoute -> approachFy
            exitProgress < EXIT_LAUNCH_FRACTION -> lerp(forkLayout.gateDepth, forkLayout.gateDepth - EXIT_LAUNCH_HOP, exitProgress / EXIT_LAUNCH_FRACTION)
            else -> lerp(forkLayout.gateDepth - EXIT_LAUNCH_HOP, cameraRushY, postLaunchProgress)
        }
        // Drifts toward dead-center the whole time (not held at the gate's
        // lane), with the zigzag riding on top of that drift and only easing
        // out right at the end so it settles centered for the finale.
        val fx = when {
            !isTraversingRoute -> approachFx
            exitProgress < EXIT_LAUNCH_FRACTION -> targetXFraction
            else -> lerp(targetXFraction, CAMERA_CENTER_X, postLaunchProgress) + ZIGZAG_AMPLITUDE * zigzagValue * closenessDamping
        }
        // Spins during the early-mid approach, then winds back down to level
        // well before it fills the screen.
        val exitRotationZ = when {
            !isTraversingRoute || reducedMotion || !effectsEnabled -> 0f
            exitProgress < EXIT_LAUNCH_FRACTION -> 0f
            else -> spinRaw * closenessDamping
        }

        val mascotState = when {
            isTraversingRoute || activeState == JungleAnswerTargetState.CORRECT || isEnteringScene -> JungleMascotAnimationState.WALK
            activeState == JungleAnswerTargetState.INCORRECT -> JungleMascotAnimationState.STUMBLE
            else -> JungleMascotAnimationState.IDLE
        }

        Image(
            painter = painterResource(backgroundRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            colorFilter = JungleSunGrade.vividColorFilter,
            modifier = Modifier.fillMaxSize()
        )

        // Mood-tints the whole rendered scene (including its own baked-in sky
        // band) to match the session's skybox, plus a warm sun-glow highlight —
        // see `JungleSunGrade.kt` for why this reads as actual sunlight instead
        // of a pale wash.
        JungleSunGlowOverlay(moodTint = skybox.sceneTint())

        if (checkpoint.segment.type == JungleSegmentType.FINISH_CLEARING) {
            JungleForestPropImage(
                prop = JungleForestProp.TENT,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 2.dp).size(48.dp)
            )
        }

        targets.forEachIndexed { index, target ->
            val xFraction = laneXFraction(index)
            val isHintBlocked = targetStates[target.id] == JungleAnswerTargetState.DISABLED

            if (isHintBlocked) {
                var obstacleDropped by remember(target.id, checkpoint.id) { mutableStateOf(false) }
                LaunchedEffect(target.id, checkpoint.id) { obstacleDropped = true }
                val obstacleProgress by animateFloatAsState(
                    targetValue = if (obstacleDropped) 1f else 0f,
                    animationSpec = if (reducedMotion) snap() else tween(OBSTACLE_DROP_MILLIS),
                    label = "hintObstacleDrop"
                )
                val obstacleRestY = maxHeight * blockedDepth - OBSTACLE_SIZE / 2
                val obstacleStartY = obstacleRestY - OBSTACLE_DROP_DISTANCE
                // The block sits partway down the path (blockedDepth), not at
                // the gate itself — must use the path's x at that depth, which
                // sits closer to center than the gate's own x-fraction.
                val obstacleXFraction = laneXFractionAtDepth(index, blockedDepth)

                // Two rocks side by side, touching — not one small cutout —
                // so the block actually reads as "this way is closed" rather
                // than a pebble sitting next to a wide-open path.
                OBSTACLE_CLUSTER_OFFSETS.forEach { clusterOffset ->
                    JungleForestPropImage(
                        prop = JungleForestProp.ROCKS_LOW,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(
                                x = maxWidth * obstacleXFraction - OBSTACLE_SIZE / 2 + clusterOffset,
                                y = obstacleStartY + (obstacleRestY - obstacleStartY) * obstacleProgress
                            )
                            .size(OBSTACLE_SIZE)
                            .graphicsLayer { alpha = obstacleProgress }
                    )
                }
            }

            // A fixed-size anchor box, not the card's own (content-dependent)
            // measured size, centers the gate on the lane fraction — anchoring
            // by the card's real width would drift off the rendered dirt path
            // whenever an option's content (e.g. a long emoji+word answer) is
            // wider than the old assumed GATE_LAYOUT_SIZE.
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(
                        x = maxWidth * xFraction - GATE_LAYOUT_SIZE / 2,
                        y = maxHeight * forkLayout.gateDepth - GATE_LAYOUT_SIZE / 2
                    )
                    .size(GATE_LAYOUT_SIZE)
                    .scale(GATE_SCALE),
                contentAlignment = Alignment.Center
            ) {
                JungleAnswerCard(
                    target = target,
                    state = targetStates[target.id] ?: JungleAnswerTargetState.IDLE,
                    sequencePosition = sequencePositions[target.id],
                    onClick = { onTargetTap(target.id) },
                    modifier = if (isHintBlocked) Modifier.graphicsLayer { alpha = HINT_BLOCKED_CARD_ALPHA } else Modifier
                )
            }
        }

        val depthFraction = ((START_DEPTH - fy) / (START_DEPTH - forkLayout.gateDepth)).coerceIn(0f, 1f)
        val baseMascotSize = MASCOT_NEAR_SIZE + (MASCOT_FAR_SIZE - MASCOT_NEAR_SIZE) * depthFraction
        // Grows continuously across the whole approach (not held small until a
        // sudden late rush) — past the frame's own size (not a fixed dp) so it
        // reliably covers the screen on any device by the time it reaches the
        // camera, right before the next checkpoint takes over. compactExitEffect
        // grows off the container's own (short) height instead of
        // max(width,height) — in a 1v1 half, width stays full-screen while
        // height is short, so sizing off width alone made the finale balloon
        // past the half's top edge instead of staying inside it.
        val rushSizeBasis = if (compactExitEffect) maxHeight else maxOf(maxWidth, maxHeight)
        val cameraRushSizeFactor = if (compactExitEffect) COMPACT_CAMERA_RUSH_SIZE_FACTOR else CAMERA_RUSH_SIZE_FACTOR
        val mascotSize = if (isTraversingRoute) {
            lerp(MASCOT_NEAR_SIZE, rushSizeBasis * cameraRushSizeFactor, postLaunchProgress)
        } else {
            baseMascotSize
        }

        // A small footstep bob while actually walking — otherwise the smoothly
        // interpolated position alone reads as gliding rather than stepping.
        val bobTransition = rememberInfiniteTransition(label = "walkBob")
        val bobRaw by bobTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(WALK_BOB_MILLIS, easing = LinearEasing), repeatMode = RepeatMode.Reverse),
            label = "walkBobValue"
        )
        val walkBob = if (mascotState == JungleMascotAnimationState.WALK && !reducedMotion) {
            WALK_BOB_HEIGHT * bobRaw
        } else {
            0.dp
        }

        JungleMascotSprite(
            mascot = mascot,
            state = mascotState,
            reducedMotion = reducedMotion,
            jetpackFiring = isTraversingRoute && effectsEnabled,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = maxWidth * fx - mascotSize / 2, y = maxHeight * fy - mascotSize / 2 - walkBob)
                .size(mascotSize)
                .graphicsLayer {
                    scaleX = if (facingLeft) -1f else 1f
                    rotationZ = exitRotationZ
                }
        )

        // Tapping anywhere during the post-answer jetpack flight skips
        // straight to the next checkpoint; only present while that flight is
        // actually playing, so it never intercepts normal answer-card taps.
        if (isTraversingRoute) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(checkpoint.id) {
                        detectTapGestures { skipExit = true }
                    }
            )
        }
    }
}

