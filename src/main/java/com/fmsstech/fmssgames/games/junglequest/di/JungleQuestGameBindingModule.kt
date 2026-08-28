package com.fmsstech.fmssgames.games.junglequest.di

import com.fmsstech.fmssgames.core.game.api.GamePlugin
import com.fmsstech.fmssgames.games.junglequest.JungleQuestGamePlugin
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
abstract class JungleQuestGameBindingModule {

    @Binds
    @IntoSet
    abstract fun bindJungleQuestGame(impl: JungleQuestGamePlugin): GamePlugin
}
