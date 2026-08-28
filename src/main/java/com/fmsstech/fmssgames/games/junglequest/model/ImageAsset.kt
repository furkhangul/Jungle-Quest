package com.fmsstech.fmssgames.games.junglequest.model

import androidx.annotation.DrawableRes

/**
 * A visual concept image used by [JungleAnswerContent.Image] / [JungleAnswerContent.IconAndText].
 * Must be an original, child-safe FMSS vector drawable — no photographic or
 * copyrighted artwork. Every entry must be registered in
 * `docs/licenses/ASSET_LICENSES.md` (`jungle_quest_steps.md` Section 14).
 */
sealed class ImageAsset {
    data class Vector(@DrawableRes val resId: Int) : ImageAsset()
}
