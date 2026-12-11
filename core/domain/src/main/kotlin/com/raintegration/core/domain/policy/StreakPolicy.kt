package com.raintegration.core.domain.policy

object StreakPolicy {
    fun shown(streak: Int, lastDay: Long, today: Long): Int = if (lastDay >= today - 1) streak else 0

    fun after(streak: Int, lastDay: Long, today: Long): Int = when {
        lastDay == today -> streak.coerceAtLeast(1)
        lastDay == today - 1 -> streak + 1
        else -> 1
    }
}
