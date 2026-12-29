package com.example.data

import android.content.Context
import android.content.SharedPreferences

class GameRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("hundred_rooms_prefs", Context.MODE_PRIVATE)

    fun getCurrentLevel(): Int = prefs.getInt(KEY_CURRENT_LEVEL, 1).coerceIn(1, 100)

    fun setCurrentLevel(level: Int) {
        prefs.edit().putInt(KEY_CURRENT_LEVEL, level.coerceIn(1, 100)).apply()
    }

    fun getMaxUnlockedLevel(): Int = prefs.getInt(KEY_MAX_UNLOCKED, 1).coerceIn(1, 100)

    fun unlockUpTo(level: Int) {
        val current = getMaxUnlockedLevel()
        val target = level.coerceIn(1, 100)
        if (target > current) {
            prefs.edit().putInt(KEY_MAX_UNLOCKED, target).apply()
        }
    }

    fun getCompletedLevels(): Set<Int> {
        val raw = prefs.getStringSet(KEY_COMPLETED, emptySet()) ?: emptySet()
        return raw.mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun markCompleted(level: Int) {
        val next = getCompletedLevels().toMutableSet()
        next.add(level.coerceIn(1, 100))
        prefs.edit().putStringSet(KEY_COMPLETED, next.map { it.toString() }.toSet()).apply()
        if (level < 100) unlockUpTo(level + 1)
    }

    fun getTotalMoves(): Int = prefs.getInt(KEY_TOTAL_MOVES, 0)

    fun addMoves(count: Int) {
        prefs.edit().putInt(KEY_TOTAL_MOVES, getTotalMoves() + count).apply()
    }

    fun isMuted(): Boolean = prefs.getBoolean(KEY_MUTED, false)

    fun setMuted(muted: Boolean) {
        prefs.edit().putBoolean(KEY_MUTED, muted).apply()
    }

    fun isBossDefeated(): Boolean = prefs.getBoolean(KEY_BOSS_DEFEATED, false)

    fun setBossDefeated(defeated: Boolean) {
        prefs.edit().putBoolean(KEY_BOSS_DEFEATED, defeated).apply()
    }

    fun getSeenChapterIntros(): Set<Int> {
        val raw = prefs.getStringSet(KEY_SEEN_INTROS, emptySet()) ?: emptySet()
        return raw.mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun markChapterIntroSeen(chapterIndex: Int) {
        val next = getSeenChapterIntros().toMutableSet()
        next.add(chapterIndex)
        prefs.edit().putStringSet(KEY_SEEN_INTROS, next.map { it.toString() }.toSet()).apply()
    }

    companion object {
        private const val KEY_CURRENT_LEVEL = "current_level"
        private const val KEY_MAX_UNLOCKED = "max_unlocked"
        private const val KEY_COMPLETED = "completed_levels"
        private const val KEY_TOTAL_MOVES = "total_moves"
        private const val KEY_MUTED = "muted"
        private const val KEY_BOSS_DEFEATED = "boss_defeated"
        private const val KEY_SEEN_INTROS = "seen_chapter_intros"
    }
}
