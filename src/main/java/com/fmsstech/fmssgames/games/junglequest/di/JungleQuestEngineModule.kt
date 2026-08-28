package com.fmsstech.fmssgames.games.junglequest.di

import com.fmsstech.fmssgames.games.junglequest.content.ArabicJungleLanguageContentProvider
import com.fmsstech.fmssgames.games.junglequest.content.ArabicJungleMathContentProvider
import com.fmsstech.fmssgames.games.junglequest.content.EnglishJungleLanguageContentProvider
import com.fmsstech.fmssgames.games.junglequest.content.EnglishJungleMathContentProvider
import com.fmsstech.fmssgames.games.junglequest.content.JungleContentPackProvider
import com.fmsstech.fmssgames.games.junglequest.content.SwahiliJungleLanguageContentProvider
import com.fmsstech.fmssgames.games.junglequest.content.SwahiliJungleMathContentProvider
import com.fmsstech.fmssgames.games.junglequest.content.TurkishJungleLanguageContentProvider
import com.fmsstech.fmssgames.games.junglequest.content.TurkishJungleMathContentProvider
import com.fmsstech.fmssgames.games.junglequest.engine.DefaultJungleQuestEngine
import com.fmsstech.fmssgames.games.junglequest.engine.JungleQuestEngine
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

/**
 * Internal wiring for this game module's own engine/content classes — unrelated
 * to [JungleQuestGameBindingModule], which registers the
 * [com.fmsstech.fmssgames.core.game.api.GamePlugin] itself.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class JungleQuestEngineModule {

    @Binds
    abstract fun bindJungleQuestEngine(impl: DefaultJungleQuestEngine): JungleQuestEngine

    @Binds
    @IntoSet
    abstract fun bindEnglishMathContentProvider(impl: EnglishJungleMathContentProvider): JungleContentPackProvider

    @Binds
    @IntoSet
    abstract fun bindTurkishMathContentProvider(impl: TurkishJungleMathContentProvider): JungleContentPackProvider

    @Binds
    @IntoSet
    abstract fun bindSwahiliMathContentProvider(impl: SwahiliJungleMathContentProvider): JungleContentPackProvider

    @Binds
    @IntoSet
    abstract fun bindArabicMathContentProvider(impl: ArabicJungleMathContentProvider): JungleContentPackProvider

    @Binds
    @IntoSet
    abstract fun bindEnglishLanguageContentProvider(impl: EnglishJungleLanguageContentProvider): JungleContentPackProvider

    @Binds
    @IntoSet
    abstract fun bindTurkishLanguageContentProvider(impl: TurkishJungleLanguageContentProvider): JungleContentPackProvider

    @Binds
    @IntoSet
    abstract fun bindSwahiliLanguageContentProvider(impl: SwahiliJungleLanguageContentProvider): JungleContentPackProvider

    @Binds
    @IntoSet
    abstract fun bindArabicLanguageContentProvider(impl: ArabicJungleLanguageContentProvider): JungleContentPackProvider
}
