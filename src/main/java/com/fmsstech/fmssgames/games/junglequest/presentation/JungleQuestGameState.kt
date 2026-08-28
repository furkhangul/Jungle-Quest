package com.fmsstech.fmssgames.games.junglequest.presentation

import com.fmsstech.fmssgames.games.junglequest.configuration.JungleQuestConfiguration
import com.fmsstech.fmssgames.games.junglequest.model.JungleMascot
import com.fmsstech.fmssgames.games.junglequest.model.JungleQuestResult
import com.fmsstech.fmssgames.games.junglequest.model.JungleQuestSession
import com.fmsstech.fmssgames.games.junglequest.model.JungleSkybox
import com.fmsstech.fmssgames.games.junglequest.model.PlayerId

/**
 * Immutable screen state. The composable only ever renders this — it never
 * decides correctness or score itself (`jungle_quest_steps.md` Section 9).
 * No per-frame explorer/parallax position lives here; that render-only state
 * is local Compose state in the UI layer (`jungle_quest_steps.md` Section 12.2,
 * the module's second most critical rule).
 */
data class JungleQuestGameState(
    val phase: JungleQuestPhase = JungleQuestPhase.Initializing,
    val configuration: JungleQuestConfiguration? = null,
    val session: JungleQuestSession? = null,
    val playerOne: JunglePlayerRuntimeState = JunglePlayerRuntimeState(PlayerId.PLAYER_ONE),
    val playerTwo: JunglePlayerRuntimeState? = null,
    val remainingMillis: Long? = null,
    val result: JungleQuestResult? = null,
    /** Player One's pick (also the only pick in solo). */
    val selectedMascot: JungleMascot = JungleMascot.Default,
    /** Player Two's own pick — only ever chosen/shown in 1v1 (`JunglePlayerMode.ONE_VS_ONE`). */
    val playerTwoMascot: JungleMascot = JungleMascot.Default,
    val skybox: JungleSkybox = JungleSkybox.DAY
)
