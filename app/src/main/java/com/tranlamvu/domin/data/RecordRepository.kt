package com.tranlamvu.domin.data

import android.content.Context
import com.tranlamvu.domin.model.Difficulty

class RecordRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getBestTime(difficulty: Difficulty): Int? {
        if (!difficulty.savesRecord) return null
        val key = keyFor(difficulty)
        val value = prefs.getInt(key, NO_RECORD)
        return if (value == NO_RECORD) null else value
    }

    fun saveBestTimeIfBetter(difficulty: Difficulty, seconds: Int): Boolean {
        if (!difficulty.savesRecord) return false
        val currentBest = getBestTime(difficulty)
        if (currentBest == null || seconds < currentBest) {
            prefs.edit().putInt(keyFor(difficulty), seconds).apply()
            return true
        }
        return false
    }

    private fun keyFor(difficulty: Difficulty): String = "best_time_${difficulty.name}"

    companion object {
        private const val PREFS_NAME = "domin_records"
        private const val NO_RECORD = -1
    }
}
