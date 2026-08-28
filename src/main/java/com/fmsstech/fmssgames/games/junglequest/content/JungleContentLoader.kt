package com.fmsstech.fmssgames.games.junglequest.content

import android.util.Log
import com.fmsstech.fmssgames.games.junglequest.model.LanguageCode
import com.fmsstech.fmssgames.games.junglequest.model.SubjectType
import javax.inject.Inject

private const val LOG_TAG = "JungleQuest"

/**
 * Safe entry point the presentation layer calls instead of touching
 * [JungleContentPackRegistry] or [JungleContentValidator] directly. Invalid
 * or missing content is logged and excluded — it never propagates as a
 * crash (`jungle_quest_steps.md` Section 6).
 */
class JungleContentLoader @Inject constructor(
    private val registry: JungleContentPackRegistry
) {

    fun loadPack(language: LanguageCode, subject: SubjectType): JungleContentPack? {
        if (subject == SubjectType.MIXED) return loadMixedPack(language)

        val provider = registry.providerFor(language, subject)
        if (provider == null) {
            Log.e(LOG_TAG, "No content provider registered for language=$language subject=$subject")
            return null
        }

        return validated(provider.loadPack())
    }

    /**
     * [SubjectType.MIXED] has no provider of its own — it merges the MATH and
     * LANGUAGE packs' challenges into one synthetic pack, unioning the grade/
     * mode support each contributes, so a "Mixed" session can draw from both.
     */
    private fun loadMixedPack(language: LanguageCode): JungleContentPack? {
        val mathPack = registry.providerFor(language, SubjectType.MATH)?.loadPack()?.let(::validated)
        val languagePack = registry.providerFor(language, SubjectType.LANGUAGE)?.loadPack()?.let(::validated)
        val parts = listOfNotNull(mathPack, languagePack)
        if (parts.isEmpty()) {
            Log.e(LOG_TAG, "No content available to mix for language=$language")
            return null
        }

        return JungleContentPack(
            id = "jungle_quest_mixed_${language.name.lowercase()}",
            version = 1,
            language = language,
            subject = SubjectType.MIXED,
            supportedGrades = parts.flatMap { it.supportedGrades }.toSet(),
            supportedModes = parts.flatMap { it.supportedModes }.toSet(),
            challenges = parts.flatMap { it.challenges }
        )
    }

    private fun validated(pack: JungleContentPack): JungleContentPack? {
        return when (val result = JungleContentValidator.validate(pack)) {
            is JungleContentValidationResult.Valid -> result.pack
            is JungleContentValidationResult.Invalid -> {
                Log.e(LOG_TAG, "Pack '${result.packId}' failed validation: ${result.reasons}")
                null
            }
        }
    }
}
