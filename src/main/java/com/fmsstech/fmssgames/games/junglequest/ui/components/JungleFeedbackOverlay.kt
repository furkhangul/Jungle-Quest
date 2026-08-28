package com.fmsstech.fmssgames.games.junglequest.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.fmsstech.fmssgames.core.designsystem.theme.Error
import com.fmsstech.fmssgames.core.designsystem.theme.FMSSRadius
import com.fmsstech.fmssgames.core.designsystem.theme.LocalFMSSSpacing
import com.fmsstech.fmssgames.core.designsystem.theme.Neutral0
import com.fmsstech.fmssgames.core.designsystem.theme.Success
import com.fmsstech.fmssgames.games.junglequest.R
import kotlinx.coroutines.delay

private const val FADE_MILLIS = 200
private const val CORRECT_DISPLAY_MILLIS = 900L
private const val INCORRECT_DISPLAY_MILLIS = 1_100L

/**
 * Short, functional banner — never a full-screen flash (`jungle_quest_steps.md`
 * Section 13). Auto-dismisses and calls [onCompleted]; the ViewModel decides
 * what happens next (retry vs. traverse the route).
 */
@Composable
fun JungleFeedbackOverlay(
    isCorrect: Boolean?,
    reducedMotion: Boolean,
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = LocalFMSSSpacing.current

    // isCorrect goes true/false -> null once the ViewModel moves on (see
    // JungleQuestViewModel.handleFeedbackCompleted/handleRouteTraversalCompleted).
    // AnimatedVisibility keeps recomposing this content for the whole fade-out
    // after `visible` flips to false, so reading `isCorrect` directly here
    // meant the text/color re-evaluated against the new `null` and briefly
    // flashed the "Olmadı — tekrar dene." (incorrect) branch while a CORRECT
    // banner was fading out. Latching the last non-null value keeps the
    // fade-out showing whatever was actually being displayed.
    var displayedIsCorrect by remember { mutableStateOf(false) }
    LaunchedEffect(isCorrect) {
        if (isCorrect == null) return@LaunchedEffect
        displayedIsCorrect = isCorrect
        delay(if (isCorrect) CORRECT_DISPLAY_MILLIS else INCORRECT_DISPLAY_MILLIS)
        onCompleted()
    }

    AnimatedVisibility(
        visible = isCorrect != null,
        enter = fadeIn(if (reducedMotion) snap() else tween(FADE_MILLIS)),
        exit = fadeOut(if (reducedMotion) snap() else tween(FADE_MILLIS)),
        modifier = modifier
    ) {
        val text = stringResource(
            if (displayedIsCorrect) R.string.game_jungle_quest_correct else R.string.game_jungle_quest_try_again
        )
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = Neutral0,
            modifier = Modifier
                .background(color = if (displayedIsCorrect) Success else Error, shape = FMSSRadius.lg)
                .padding(horizontal = spacing.space4, vertical = spacing.space2)
                .semantics { liveRegion = LiveRegionMode.Assertive }
        )
    }
}
