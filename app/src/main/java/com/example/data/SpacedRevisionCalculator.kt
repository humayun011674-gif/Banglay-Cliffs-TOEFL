package com.example.data

import java.util.concurrent.TimeUnit
import kotlin.math.max

/**
 * Computes expanding spaced-revision intervals according to Neural Web v2.2 Part 11.4,
 * scaled to the learner's remaining days before the exam.
 */
object SpacedRevisionCalculator {

    private val dayMs = TimeUnit.DAYS.toMillis(1)

    fun scheduleDays(daysLeft: Int): List<Int> = when {
        daysLeft <= 14 -> listOf(1, 3, 6, 10)
        daysLeft <= 30 -> listOf(1, 3, 7, 14, 24)
        daysLeft <= 60 -> listOf(1, 3, 7, 16, 30, 50)
        daysLeft <= 120 -> listOf(1, 3, 7, 16, 35, 70)
        else -> listOf(1, 3, 7, 16, 35, 70, 120)
    }

    fun nextIntervalDays(reviewCount: Int, daysLeft: Int): Int {
        val schedule = scheduleDays(daysLeft.coerceAtLeast(1))
        val idx = reviewCount.coerceIn(0, schedule.lastIndex)
        val delta = if (idx == 0) schedule[0] else max(1, schedule[idx] - schedule[idx - 1])
        return delta
    }

    fun computeNextReviewEpochMs(
        reviewCount: Int,
        daysLeft: Int,
        nowMs: Long = System.currentTimeMillis()
    ): Long {
        val intervalDays = nextIntervalDays(reviewCount, daysLeft)
        return nowMs + intervalDays * dayMs
    }

    fun formatDueLabel(nextReviewEpochMs: Long, nowMs: Long = System.currentTimeMillis()): String {
        if (nextReviewEpochMs <= 0L) return "Due now"
        val diffMs = nextReviewEpochMs - nowMs
        if (diffMs <= 0L) return "Due today"
        val days = ((diffMs + dayMs - 1) / dayMs).toInt()
        return when (days) {
            0 -> "Due today"
            1 -> "Due tomorrow"
            else -> "In $days days"
        }
    }

    fun isDueNow(nextReviewEpochMs: Long, nowMs: Long = System.currentTimeMillis()): Boolean {
        return nextReviewEpochMs <= nowMs
    }

    fun scheduleSummaryText(daysLeft: Int): String {
        val days = scheduleDays(daysLeft)
        return days.joinToString(" → ") { "Day $it" }
    }
}
