package com.fmsstech.fmssgames.games.junglequest.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.fmsstech.fmssgames.core.designsystem.theme.AppSurface
import com.fmsstech.fmssgames.core.designsystem.theme.Blue
import com.fmsstech.fmssgames.core.designsystem.theme.BlueSoft
import com.fmsstech.fmssgames.core.designsystem.theme.BorderDefault
import com.fmsstech.fmssgames.core.designsystem.theme.DisabledBg
import com.fmsstech.fmssgames.core.designsystem.theme.Error
import com.fmsstech.fmssgames.core.designsystem.theme.Error10
import com.fmsstech.fmssgames.core.designsystem.theme.FMSSRadius
import com.fmsstech.fmssgames.core.designsystem.theme.LocalFMSSSpacing
import com.fmsstech.fmssgames.core.designsystem.theme.Success
import com.fmsstech.fmssgames.core.designsystem.theme.Success10
import com.fmsstech.fmssgames.core.designsystem.theme.TextDefault
import com.fmsstech.fmssgames.core.designsystem.theme.TextPlaceholder
import com.fmsstech.fmssgames.core.ui.resolve
import com.fmsstech.fmssgames.games.junglequest.R
import com.fmsstech.fmssgames.games.junglequest.model.ArithmeticOperator
import com.fmsstech.fmssgames.games.junglequest.model.ImageAsset
import com.fmsstech.fmssgames.games.junglequest.model.JungleAnswerContent
import com.fmsstech.fmssgames.games.junglequest.model.JungleAnswerTarget
import com.fmsstech.fmssgames.games.junglequest.model.JungleAnswerTargetState

private val CARD_MIN_SIZE = 120.dp
private val BADGE_SIZE = 30.dp

// Fixed, not just a min-size — the old min-only box let the shape/emoji
// image grow to fill however much of the card was available, which read as
// oversized against the card's own border.
private val ANSWER_IMAGE_SIZE = 56.dp

// A vivid sunny gold instead of a pale cream — the earlier near-white fill
// still read as dull/washed-out against the colorful forest scene. Kept light
// enough that TextDefault stays readable, but pushed noticeably more
// saturated so the gate pops as a bright, playful object.
private val JungleCardIdleBackground = Color(0xFFFFE8A3)
private val JungleCardIdleBorder = Color(0xFFE8790E)

/**
 * Renders one answer gate. Color is never the only signal — a check/cross
 * icon always accompanies [JungleAnswerTargetState.CORRECT] /
 * [JungleAnswerTargetState.INCORRECT] (`jungle_quest_steps.md` Section 16).
 * [sequencePosition] shows a 1-based badge once a [com.fmsstech.fmssgames.games.junglequest.model.JungleChallenge.Sequence]
 * target has been tapped.
 */
@Composable
fun JungleAnswerCard(
    target: JungleAnswerTarget,
    state: JungleAnswerTargetState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    sequencePosition: Int? = null
) {
    val spacing = LocalFMSSSpacing.current
    val (background, border) = colorsFor(state)
    val clickable = state != JungleAnswerTargetState.DISABLED &&
        state != JungleAnswerTargetState.CORRECT &&
        state != JungleAnswerTargetState.INCORRECT

    val suffix = when (state) {
        JungleAnswerTargetState.CORRECT -> stringResource(R.string.game_jungle_quest_a11y_gate_correct_suffix)
        JungleAnswerTargetState.INCORRECT -> stringResource(R.string.game_jungle_quest_a11y_gate_incorrect_suffix)
        else -> ""
    }
    val description = target.accessibilityLabel.resolve() + suffix

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val settleSpec = spring<Float>(dampingRatio = 0.55f, stiffness = 380f)
    val scale by animateFloatAsState(
        targetValue = when {
            isPressed && clickable -> 0.94f
            state == JungleAnswerTargetState.CORRECT -> 1.05f
            else -> 1f
        },
        animationSpec = settleSpec,
        label = "answerCardScale"
    )
    val elevation by animateDpAsState(
        targetValue = when (state) {
            JungleAnswerTargetState.CORRECT, JungleAnswerTargetState.INCORRECT -> 12.dp
            JungleAnswerTargetState.SELECTED, JungleAnswerTargetState.FOCUSED -> 9.dp
            JungleAnswerTargetState.DISABLED -> 0.dp
            JungleAnswerTargetState.IDLE, JungleAnswerTargetState.HOVERED -> 7.dp
        },
        label = "answerCardElevation"
    )
    // A thicker ring only while selected — the old fixed 2.5dp border barely
    // read as "picked" once the color alone changed to blue against a
    // similarly light card background.
    val borderWidth by animateDpAsState(
        targetValue = if (state == JungleAnswerTargetState.SELECTED || state == JungleAnswerTargetState.FOCUSED) 5.dp else 2.5.dp,
        label = "answerCardBorderWidth"
    )

    // Rounder + a heavier floating shadow than the flat-list default — these
    // cards sit on top of a busy forest photo (not a plain list), so they need
    // to visually pop as a distinct object rather than read as a generic form
    // control dropped onto a scene.
    Surface(
        shape = FMSSRadius.xl,
        color = background,
        border = BorderStroke(borderWidth, border),
        shadowElevation = elevation,
        modifier = modifier
            .defaultMinSize(minWidth = CARD_MIN_SIZE, minHeight = CARD_MIN_SIZE)
            .scale(scale)
            .clickable(
                enabled = clickable,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .semantics { contentDescription = description; role = Role.Button }
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(spacing.space3)) {
            AnswerContentBody(content = target.content)

            if (sequencePosition != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .background(Blue, FMSSRadius.pill)
                        .defaultMinSize(minWidth = 24.dp, minHeight = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = sequencePosition.toString(), color = AppSurface, style = MaterialTheme.typography.labelMedium)
                }
            }

            if (state == JungleAnswerTargetState.CORRECT) {
                AnswerBadge(background = Success, icon = Icons.Default.Check, modifier = Modifier.align(Alignment.TopStart))
            } else if (state == JungleAnswerTargetState.INCORRECT) {
                AnswerBadge(background = Error, icon = Icons.Default.Close, modifier = Modifier.align(Alignment.TopStart))
            }
        }
    }
}

@Composable
private fun AnswerBadge(background: Color, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(BADGE_SIZE)
            .background(AppSurface, FMSSRadius.pill)
            .padding(2.dp)
            .background(background, FMSSRadius.pill),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = AppSurface, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun AnswerContentBody(content: JungleAnswerContent) {
    when (content) {
        is JungleAnswerContent.Number -> Text(
            text = content.value.toString(),
            style = MaterialTheme.typography.headlineLarge,
            color = TextDefault
        )

        is JungleAnswerContent.Text -> Text(
            text = content.value.resolve(),
            style = MaterialTheme.typography.displayMedium,
            color = TextDefault
        )

        is JungleAnswerContent.Expression -> Text(
            text = "${content.expression.first} ${symbolFor(content.expression.operator)} ${content.expression.second}",
            style = MaterialTheme.typography.headlineSmall,
            color = TextDefault
        )

        is JungleAnswerContent.FractionValue -> Text(
            text = "${content.fraction.numerator}/${content.fraction.denominator}",
            style = MaterialTheme.typography.headlineSmall,
            color = TextDefault
        )

        is JungleAnswerContent.Image -> Box(
            modifier = Modifier
                .size(ANSWER_IMAGE_SIZE)
                .paint(painterResource(content.asset.resId()))
        )

        is JungleAnswerContent.IconAndText -> Text(
            text = content.text.resolve(),
            style = MaterialTheme.typography.titleMedium,
            color = TextDefault
        )
    }
}

private fun ImageAsset.resId(): Int = when (this) {
    is ImageAsset.Vector -> resId
}

private fun symbolFor(operator: ArithmeticOperator): String = when (operator) {
    ArithmeticOperator.ADDITION -> "+"
    ArithmeticOperator.SUBTRACTION -> "−"
    ArithmeticOperator.MULTIPLICATION -> "×"
    ArithmeticOperator.DIVISION -> "÷"
}

@Composable
private fun colorsFor(state: JungleAnswerTargetState): Pair<Color, Color> = when (state) {
    JungleAnswerTargetState.CORRECT -> Success10 to Success
    JungleAnswerTargetState.INCORRECT -> Error10 to Error
    JungleAnswerTargetState.SELECTED, JungleAnswerTargetState.FOCUSED -> BlueSoft to Blue
    JungleAnswerTargetState.DISABLED -> DisabledBg to TextPlaceholder
    JungleAnswerTargetState.IDLE, JungleAnswerTargetState.HOVERED -> JungleCardIdleBackground to JungleCardIdleBorder
}
