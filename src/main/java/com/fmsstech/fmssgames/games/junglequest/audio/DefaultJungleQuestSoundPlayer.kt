package com.fmsstech.fmssgames.games.junglequest.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.fmsstech.fmssgames.games.junglequest.R
import com.fmsstech.fmssgames.games.junglequest.model.PlayerId
import com.fmsstech.fmssgames.games.junglequest.presentation.JungleQuestSound
import java.util.concurrent.ConcurrentHashMap

// Headroom for 1v1's two explorers each flying (their own flight whoosh)
// plus a click/correct/wrong/win chime landing at the same moment.
private const val MAX_STREAMS = 6
private const val EFFECT_VOLUME = 0.85f
private const val CLICK_VOLUME = 0.6f
private const val MUSIC_VOLUME = 0.18f
private const val FLIGHT_VOLUME = 0.7f

/**
 * [SoundPool] for the short one-shot clips (correct/wrong/win/click — all
 * well under a second and can overlap), plus a separate looping [MediaPlayer]
 * for the background music bed. A 2MB music track fully decoded into
 * [SoundPool]'s PCM buffer would be wasteful and isn't reusable mid-stream
 * the way [MediaPlayer]'s `isLooping` is, so it gets its own player rather
 * than sharing the pool the short clips use.
 */
class DefaultJungleQuestSoundPlayer(private val context: Context) : JungleQuestSoundPlayer {

    /** Sound ids the async loader has reported ready; written from SoundPool's own thread. */
    private val readySoundIds = ConcurrentHashMap.newKeySet<Int>()
    private val soundIds = mutableMapOf<JungleQuestSound, Int>()
    private var clickSoundId: Int? = null
    private var flightSoundId: Int? = null

    /** Active stream id per player, so stopping one explorer's flight sound never touches the other's. */
    private val flightStreamIds = mutableMapOf<PlayerId, Int>()

    private var soundPool: SoundPool? = SoundPool.Builder()
        .setMaxStreams(MAX_STREAMS)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private var musicPlayer: MediaPlayer? = null

    init {
        val pool = requireNotNull(soundPool)
        pool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) readySoundIds.add(sampleId)
        }
        // Only CORRECT/INCORRECT/TRAIL_COMPLETE have a shipped clip
        // (JungleQuestSound.CHECKPOINT_COMPLETE has none) — play() below
        // silently no-ops for any sound missing from this map instead of
        // crashing, same as a not-yet-decoded clip.
        soundIds[JungleQuestSound.CORRECT] = pool.load(context, R.raw.jungle_quest_correct, 1)
        soundIds[JungleQuestSound.INCORRECT] = pool.load(context, R.raw.jungle_quest_wrong, 1)
        soundIds[JungleQuestSound.TRAIL_COMPLETE] = pool.load(context, R.raw.jungle_quest_win, 1)
        clickSoundId = pool.load(context, R.raw.jungle_quest_click, 1)
        flightSoundId = pool.load(context, R.raw.jungle_quest_flight, 1)
    }

    override fun play(sound: JungleQuestSound) {
        val pool = soundPool ?: return
        val soundId = soundIds[sound] ?: return
        // Dropping a not-yet-decoded clip is better than delaying it: a chime
        // that arrives after the feedback overlay has gone reads as a glitch.
        if (soundId !in readySoundIds) return
        pool.play(soundId, EFFECT_VOLUME, EFFECT_VOLUME, /* priority = */ 1, /* loop = */ 0, /* rate = */ 1f)
    }

    override fun playClick() {
        val pool = soundPool ?: return
        val soundId = clickSoundId ?: return
        if (soundId !in readySoundIds) return
        pool.play(soundId, CLICK_VOLUME, CLICK_VOLUME, /* priority = */ 0, /* loop = */ 0, /* rate = */ 1f)
    }

    override fun startMusic() {
        if (musicPlayer != null) return // already playing — idempotent
        val player = MediaPlayer.create(context, R.raw.jungle_quest_music) ?: return
        player.isLooping = true
        player.setVolume(MUSIC_VOLUME, MUSIC_VOLUME)
        player.start()
        musicPlayer = player
    }

    override fun stopMusic() {
        musicPlayer?.apply {
            stop()
            release()
        }
        musicPlayer = null
    }

    override fun startFlightEffect(playerId: PlayerId) {
        val pool = soundPool ?: return
        val soundId = flightSoundId ?: return
        if (soundId !in readySoundIds) return
        // Stop any stream already running for this player before starting a
        // fresh one — shouldn't normally happen (one flight at a time per
        // explorer) but guards against a leaked stream id.
        flightStreamIds[playerId]?.let { pool.stop(it) }
        val streamId = pool.play(soundId, FLIGHT_VOLUME, FLIGHT_VOLUME, /* priority = */ 1, /* loop = */ 0, /* rate = */ 1f)
        flightStreamIds[playerId] = streamId
    }

    override fun stopFlightEffect(playerId: PlayerId) {
        val streamId = flightStreamIds.remove(playerId) ?: return
        soundPool?.stop(streamId)
    }

    override fun release() {
        stopMusic()
        soundPool?.release()
        soundPool = null
        readySoundIds.clear()
        soundIds.clear()
        clickSoundId = null
        flightSoundId = null
        flightStreamIds.clear()
    }
}

/**
 * Creates a [JungleQuestSoundPlayer] tied to the calling composition and
 * releases it on dispose. Deliberately not a Hilt singleton: [SoundPool] and
 * [MediaPlayer] hold native decoder resources that must not outlive the game
 * screen.
 */
@Composable
fun rememberJungleQuestSoundPlayer(): JungleQuestSoundPlayer {
    val context = LocalContext.current
    val player = remember(context) { DefaultJungleQuestSoundPlayer(context.applicationContext) }
    DisposableEffect(player) {
        onDispose { player.release() }
    }
    return player
}
