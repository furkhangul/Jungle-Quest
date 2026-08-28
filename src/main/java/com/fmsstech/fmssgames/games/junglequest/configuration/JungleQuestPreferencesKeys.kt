package com.fmsstech.fmssgames.games.junglequest.configuration

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

/**
 * DataStore key namespace for this game (storage rule: games use
 * the shared `DataStore<Preferences>` instance from `core:datastore` but
 * never touch `com.fmsstech.fmssgames.core.datastore.AppPreferencesKeys` —
 * every key here is prefixed `jungle_quest_` so this module can never
 * collide with app-level or another game's keys).
 *
 * These remember the teacher's last-used session settings only —
 * `jungle_quest_steps.md` Section 26 is explicit that no per-student
 * performance history is kept in V1, and there is no Room database.
 */
internal object JungleQuestPreferencesKeys {
    val SUBJECT = stringPreferencesKey("jungle_quest_subject")
    val PLAYER_MODE = stringPreferencesKey("jungle_quest_player_mode")
    val DIFFICULTY = stringPreferencesKey("jungle_quest_difficulty")
    val OPTION_COUNT = intPreferencesKey("jungle_quest_option_count")
    val CHECKPOINT_COUNT = intPreferencesKey("jungle_quest_checkpoint_count")
    val TIME_LIMIT_SECONDS = intPreferencesKey("jungle_quest_time_limit_seconds")
    val EFFECTS_ENABLED = booleanPreferencesKey("jungle_quest_effects_enabled")
    val HINTS_ENABLED = booleanPreferencesKey("jungle_quest_hints_enabled")
    val MASCOT = stringPreferencesKey("jungle_quest_mascot")
}
