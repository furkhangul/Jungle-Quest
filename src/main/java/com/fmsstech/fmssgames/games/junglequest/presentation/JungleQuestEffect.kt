package com.fmsstech.fmssgames.games.junglequest.presentation

import com.fmsstech.fmssgames.core.model.LocalizedText

/** One-shot events the UI observes once (sound, accessibility announcement, exit). */
sealed interface JungleQuestEffect {
    data class PlaySound(val sound: JungleQuestSound) : JungleQuestEffect
    data class Announce(val text: LocalizedText) : JungleQuestEffect
    data object RequestExitConfirmation : JungleQuestEffect
    data object ExitGame : JungleQuestEffect
}
