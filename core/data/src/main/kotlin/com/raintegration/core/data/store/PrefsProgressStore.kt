package com.raintegration.core.data.store

import com.raintegration.core.data.contract.IProgressStore
import com.raintegration.core.data.mapper.StarsMapper
import com.raintegration.core.data.model.LearningProgress
import android.content.Context

class PrefsProgressStore(context: Context) : IProgressStore {
    private val prefs = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    override fun read(): LearningProgress = LearningProgress(
        xp = prefs.getInt(XP, 0),
        streak = prefs.getInt(STREAK, 0),
        lastDay = prefs.getLong(LAST_DAY, -1),
        stars = StarsMapper.decode(prefs.getString(STARS, "").orEmpty()),
    )

    override fun write(progress: LearningProgress) {
        prefs.edit()
            .putInt(XP, progress.xp)
            .putInt(STREAK, progress.streak)
            .putLong(LAST_DAY, progress.lastDay)
            .putString(STARS, StarsMapper.encode(progress.stars))
            .apply()
    }

    companion object {
        private const val FILE = "tocaai_progress"
        private const val XP = "xp"
        private const val STREAK = "streak"
        private const val LAST_DAY = "last_day"
        private const val STARS = "stars"
    }
}
