package com.fmsstech.fmssgames.games.junglequest.configuration

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.fmsstech.fmssgames.games.junglequest.model.JungleMascot
import com.fmsstech.fmssgames.games.junglequest.model.SubjectType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Remembers the teacher's last-used [JungleQuestConfiguration] choices
 * (`jungle_quest_steps.md` Section 26). Reuses the app's single
 * `DataStore<Preferences>` instance from `core:datastore` — see
 * [JungleQuestPreferencesKeys] for the namespacing rule that keeps this safe.
 *
 * This is a read/write convenience for continuity across sessions, not a
 * source of truth: [com.fmsstech.fmssgames.core.game.api.GameLaunchConfiguration]
 * from the host's settings screen always wins when it specifies a value —
 * see [JungleQuestSettingsMapper].
 */
class JungleQuestPreferencesDataStore @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    val preferencesFlow: Flow<JungleQuestStoredPreferences> = dataStore.data.map { prefs ->
        JungleQuestStoredPreferences(
            subject = prefs[JungleQuestPreferencesKeys.SUBJECT]?.toEnumOrNull<SubjectType>(),
            playerMode = prefs[JungleQuestPreferencesKeys.PLAYER_MODE]?.toEnumOrNull<JunglePlayerMode>(),
            difficulty = prefs[JungleQuestPreferencesKeys.DIFFICULTY]?.toEnumOrNull<JungleDifficulty>(),
            optionCount = prefs[JungleQuestPreferencesKeys.OPTION_COUNT],
            checkpointCount = prefs[JungleQuestPreferencesKeys.CHECKPOINT_COUNT],
            timeLimitSeconds = prefs[JungleQuestPreferencesKeys.TIME_LIMIT_SECONDS],
            effectsEnabled = prefs[JungleQuestPreferencesKeys.EFFECTS_ENABLED],
            hintsEnabled = prefs[JungleQuestPreferencesKeys.HINTS_ENABLED],
            mascot = prefs[JungleQuestPreferencesKeys.MASCOT]?.toEnumOrNull<JungleMascot>()
        )
    }

    /** Remembers the player's mascot pick across sessions — chosen on its own screen, not part of [JungleQuestConfiguration]. */
    suspend fun saveMascot(mascot: JungleMascot) {
        dataStore.edit { prefs -> prefs[JungleQuestPreferencesKeys.MASCOT] = mascot.name }
    }

    suspend fun save(configuration: JungleQuestConfiguration) {
        dataStore.edit { prefs ->
            prefs[JungleQuestPreferencesKeys.SUBJECT] = configuration.subject.name
            prefs[JungleQuestPreferencesKeys.PLAYER_MODE] = configuration.playerMode.name
            prefs[JungleQuestPreferencesKeys.DIFFICULTY] = configuration.difficulty.name
            // 0 = "Mixed" (no single option count) — mirrors the OPTION_COUNT
            // setting's own "MIXED" choice key, just as an int since this
            // preference key predates it and every real option count is >= 2.
            prefs[JungleQuestPreferencesKeys.OPTION_COUNT] = configuration.optionCount ?: 0
            prefs[JungleQuestPreferencesKeys.CHECKPOINT_COUNT] = configuration.checkpointCount
            prefs[JungleQuestPreferencesKeys.TIME_LIMIT_SECONDS] = when (val length = configuration.sessionLength) {
                is JungleSessionLength.Untimed -> 0
                is JungleSessionLength.TimedSeconds -> length.seconds
            }
            prefs[JungleQuestPreferencesKeys.EFFECTS_ENABLED] = configuration.effectsEnabled
            prefs[JungleQuestPreferencesKeys.HINTS_ENABLED] = configuration.hintsEnabled
        }
    }
}

private inline fun <reified T : Enum<T>> String.toEnumOrNull(): T? =
    runCatching { enumValueOf<T>(this) }.getOrNull()
