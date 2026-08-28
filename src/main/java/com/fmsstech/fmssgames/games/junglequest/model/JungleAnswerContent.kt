package com.fmsstech.fmssgames.games.junglequest.model

import com.fmsstech.fmssgames.core.model.LocalizedText

/** What an answer gate/card actually displays. See `jungle_quest_steps.md` Section 4. */
sealed interface JungleAnswerContent {

    data class Text(val value: LocalizedText) : JungleAnswerContent

    data class Number(val value: Long) : JungleAnswerContent

    data class Expression(val expression: ArithmeticExpression) : JungleAnswerContent

    data class FractionValue(val fraction: Fraction) : JungleAnswerContent

    data class Image(val conceptId: String, val asset: ImageAsset) : JungleAnswerContent

    data class IconAndText(val icon: ImageAsset, val text: LocalizedText) : JungleAnswerContent
}
