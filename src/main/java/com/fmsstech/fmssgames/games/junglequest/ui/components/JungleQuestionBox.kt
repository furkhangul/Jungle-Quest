package com.fmsstech.fmssgames.games.junglequest.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.fmsstech.fmssgames.core.designsystem.theme.LocalFMSSSpacing
import com.fmsstech.fmssgames.core.designsystem.theme.TextDefault

// A warm, saturated gradient card instead of a near-white system-tooltip pill —
// the prompt needs to read as its own decorated object against the busy forest
// photo, matching how vivid the answer gates already are, not a washed-out
// afterthought sitting on top of the scene.
private val PromptGradientTop = Color(0xFFFFF3C4)
private val PromptGradientBottom = Color(0xFFFFCB61)
private val PromptBorder = Color(0xFFE07A1F)
private val PromptPearl = Color(0xFFFFFFFF)

private val PROMPT_CORNER_RADIUS = 22.dp
private val PROMPT_BORDER_WIDTH = 3.dp
private val PROMPT_PEARL_RADIUS = 3.dp
private val PROMPT_PEARL_SPACING = 15.dp
private val PROMPT_PEARL_INSET = 8.dp

/**
 * The prompt/question card shown above the fork scene. A lace-trimmed card —
 * a beaded/pearl ring following the card's own rounded outline, sitting inside
 * a vivid warm gradient — instead of a flat translucent pill, so it reads as a
 * distinct, decorated piece of the scene rather than a generic tooltip.
 */
@Composable
fun JungleQuestionBox(text: String, modifier: Modifier = Modifier) {
    val spacing = LocalFMSSSpacing.current
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = TextDefault,
        textAlign = TextAlign.Center,
        modifier = modifier
            .widthIn(max = 480.dp)
            .drawBehind { drawLaceCard() }
            .padding(PROMPT_PEARL_INSET * 2)
            .padding(horizontal = spacing.space3, vertical = spacing.space2)
    )
}

private fun DrawScope.drawLaceCard() {
    val cornerPx = PROMPT_CORNER_RADIUS.toPx()
    val borderPx = PROMPT_BORDER_WIDTH.toPx()
    val outerPath = Path().apply {
        addRoundRect(RoundRect(Rect(Offset.Zero, size), CornerRadius(cornerPx)))
    }

    drawPath(outerPath, brush = Brush.verticalGradient(listOf(PromptGradientTop, PromptGradientBottom)))
    drawPath(outerPath, color = PromptBorder, style = Stroke(width = borderPx))

    // Pearl trim following the same rounded outline, inset from the border.
    val insetPx = PROMPT_PEARL_INSET.toPx()
    val trimRect = Rect(Offset(insetPx, insetPx), Size(size.width - insetPx * 2, size.height - insetPx * 2))
    if (trimRect.width <= 0f || trimRect.height <= 0f) return
    val trimPath = Path().apply {
        addRoundRect(RoundRect(trimRect, CornerRadius((cornerPx - insetPx).coerceAtLeast(0f))))
    }

    val measure = PathMeasure().apply { setPath(trimPath, forceClosed = true) }
    val length = measure.length
    if (length <= 0f) return
    val spacingPx = PROMPT_PEARL_SPACING.toPx()
    val count = (length / spacingPx).toInt().coerceAtLeast(3)
    val actualSpacing = length / count
    val pearlRadiusPx = PROMPT_PEARL_RADIUS.toPx()
    for (i in 0 until count) {
        val position = measure.getPosition(i * actualSpacing)
        drawCircle(color = PromptPearl, radius = pearlRadiusPx, center = position)
        drawCircle(color = PromptBorder, radius = pearlRadiusPx, center = position, style = Stroke(width = 0.8.dp.toPx()))
    }
}
