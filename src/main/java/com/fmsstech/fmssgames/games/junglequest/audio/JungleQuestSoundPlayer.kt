package com.fmsstech.fmssgames.games.junglequest.audio

import com.fmsstech.fmssgames.games.junglequest.model.PlayerId
import com.fmsstech.fmssgames.games.junglequest.presentation.JungleQuestSound

/**
 * Plays the gameplay chimes behind
 * [com.fmsstech.fmssgames.games.junglequest.presentation.JungleQuestEffect.PlaySound],
 * a click tone for taps outside actual answer-selection, the looping
 * background music bed for the [com.fmsstech.fmssgames.games.junglequest.presentation.JungleQuestPhase.Playing] phase,
 * and the exit-flight whoosh for the post-correct-answer camera-rush finale.
 * Every method here is expected to already be gated by the `EFFECTS_ENABLED`
 * setting by the caller (`JungleQuestRoute`) — this class has no opinion on
 * that setting itself, it just plays whatever it's told to.
 */
interface JungleQuestSoundPlayer {

    /** Plays [sound] once. Silently ignored if there's no clip mapped to it or it hasn't finished decoding yet. */
    fun play(sound: JungleQuestSound)

    /** The generic tap tone for every button outside of choosing a path/answer (menus, settings, pause, etc). */
    fun playClick()

    /** Starts the looping background bed, quietly, if not already playing. Idempotent. */
    fun startMusic()

    /** Stops the background bed. Idempotent — safe to call even if it was never started. */
    fun stopMusic()

    /**
     * Starts the exit-flight whoosh for [playerId]'s explorer. Tracked per
     * player (not a single shared stream) so 1v1's two explorers flying at
     * once — or one flying while the other taps to skip theirs — never stop
     * each other's sound.
     */
    fun startFlightEffect(playerId: PlayerId)

    /** Stops [playerId]'s flight whoosh, e.g. when the player taps to skip the finale. Idempotent. */
    fun stopFlightEffect(playerId: PlayerId)

    /** Frees the underlying native audio resources. Must be called when the game screen leaves composition. */
    fun release()
}
