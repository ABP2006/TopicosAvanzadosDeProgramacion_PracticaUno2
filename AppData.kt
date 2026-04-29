package com.tuapp.braintrainer

import java.text.SimpleDateFormat
import java.util.*

object AppData {
    val sessions = mutableListOf<GameSession>()

    fun addSession(score: Int, total: Int, level: String) {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        sessions.add(GameSession(score, total, level, sdf.format(Date())))
    }

    fun averageAll(): Double =
        if (sessions.isEmpty()) 0.0
        else sessions.map { it.score.toDouble() }.average()

    fun averageByLevel(level: String): Double {
        val filtered = sessions.filter { it.level == level }
        return if (filtered.isEmpty()) 0.0
        else filtered.map { it.score.toDouble() }.average()
    }
}