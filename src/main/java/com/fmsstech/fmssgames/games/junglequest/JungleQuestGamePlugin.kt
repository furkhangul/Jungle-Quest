package com.fmsstech.fmssgames.games.junglequest

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.Composable
import com.fmsstech.fmssgames.core.game.api.GameLaunchConfiguration
import com.fmsstech.fmssgames.core.game.api.GameMetadata
import com.fmsstech.fmssgames.core.game.api.GamePlugin
import com.fmsstech.fmssgames.games.junglequest.configuration.JungleQuestSettingsMapper
import com.fmsstech.fmssgames.games.junglequest.metadata.JungleQuestMetadata
import com.fmsstech.fmssgames.games.junglequest.model.LanguageCode
import com.fmsstech.fmssgames.games.junglequest.ui.JungleQuestRoute
import javax.inject.Inject

class JungleQuestGamePlugin @Inject constructor(
    private val settingsMapper: JungleQuestSettingsMapper
) : GamePlugin {

    override val metadata: GameMetadata = JungleQuestMetadata.value

    @Composable
    override fun GameContent(
        configuration: GameLaunchConfiguration,
        onExit: () -> Unit
    ) {
        val jungleQuestConfiguration = settingsMapper.toConfiguration(configuration)

        JungleQuestRoute(
            configuration = jungleQuestConfiguration,
            language = currentContentLanguage(),
            // TODO: wire to AppPreferencesDataStore's reduced_motion setting once
            // GamePlugin.GameContent can receive it (requires a core:game-api
            // change) — same known limitation as games/category-flow and
            // games/body-builder.
            reducedMotion = false,
            onExit = onExit
        )
    }
}

/**
 * Content language mirrors the app's current UI language for V1 — there is no
 * separate content-language selector yet. Falls back to English for any
 * locale this game doesn't ship content for.
 */
private fun currentContentLanguage(): LanguageCode =
    when (AppCompatDelegate.getApplicationLocales().get(0)?.language) {
        "tr" -> LanguageCode.TR
        "sw" -> LanguageCode.SW
        "ar" -> LanguageCode.AR
        else -> LanguageCode.EN
    }
