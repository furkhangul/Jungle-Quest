package com.fmsstech.fmssgames.games.junglequest.model

import androidx.annotation.DrawableRes
import com.fmsstech.fmssgames.core.model.LocalizedText

/** FMSS's own exploration-robot character — culture-independent, genderless, never harmed on a wrong answer. See `jungle_quest_steps.md` Section 13. */
data class ExplorerDefinition(
    val id: String,
    val displayName: LocalizedText?,
    val artwork: ExplorerArtwork,
    val accessibilityLabel: LocalizedText
)

sealed class ExplorerArtwork {
    data class Vector(@DrawableRes val resId: Int) : ExplorerArtwork()
}
