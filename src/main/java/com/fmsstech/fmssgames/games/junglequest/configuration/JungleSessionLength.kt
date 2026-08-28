package com.fmsstech.fmssgames.games.junglequest.configuration

sealed class JungleSessionLength {
    data object Untimed : JungleSessionLength()
    data class TimedSeconds(val seconds: Int) : JungleSessionLength()
}
