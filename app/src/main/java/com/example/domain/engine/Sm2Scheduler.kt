package com.example.domain.engine

import com.example.domain.model.MemorizationState
import com.example.domain.model.ReviewQuality
import com.example.domain.model.UserProgress
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Pure Kotlin SM-2 Spaced Repetition Scheduler with Arabic-friendly due descriptions.
 */
object Sm2Scheduler {

    const val ONE_DAY_MILLIS = 86_400_000L
    const val TEN_MINUTES_MILLIS = 600_000L

    data class ScheduleResult(
        val updatedProgress: UserProgress,
        val dueLabelAr: String
    )

    fun schedule(
        current: UserProgress,
        quality: ReviewQuality,
        nowMillis: Long = System.currentTimeMillis()
    ): ScheduleResult {
        val q = quality.score
        var ef = current.easeFactor
        var reps = current.repetitions
        var interval = current.intervalDays
        var lapses = current.lapses
        var consecutive = current.consecutiveCorrect

        val nextDueMillis: Long
        val nextState: MemorizationState
        val mastery: Int

        when (quality) {
            ReviewQuality.AGAIN -> {
                reps = 0
                interval = 0
                lapses += 1
                consecutive = 0
                ef = max(1.3, ef - 0.20)
                nextDueMillis = nowMillis + TEN_MINUTES_MILLIS
                nextState = MemorizationState.REVIEWING
                mastery = max(10, current.masteryLevel - 20)
            }
            ReviewQuality.HARD -> {
                reps = max(1, reps)
                interval = when (interval) {
                    0 -> 1
                    else -> max(interval + 1, (interval * 1.2).roundToInt())
                }
                consecutive += 1
                ef = max(1.3, ef - 0.14)
                nextDueMillis = nowMillis + interval * ONE_DAY_MILLIS
                nextState = MemorizationState.LEARNING
                mastery = (current.masteryLevel + 12).coerceAtMost(85)
            }
            ReviewQuality.GOOD -> {
                reps += 1
                interval = when (reps) {
                    1 -> 1
                    2 -> 4
                    else -> max(interval + 1, (interval * ef).roundToInt())
                }
                consecutive += 1
                // Standard SM-2 ease update
                ef = max(1.3, ef + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)))
                nextDueMillis = nowMillis + interval * ONE_DAY_MILLIS
                nextState = if (reps >= 2 || interval >= 4) {
                    MemorizationState.MEMORIZED
                } else {
                    MemorizationState.LEARNING
                }
                mastery = (current.masteryLevel + 22).coerceAtMost(95)
            }
            ReviewQuality.EASY -> {
                reps += 1
                interval = when (reps) {
                    1 -> 4
                    2 -> 10
                    else -> max(interval + 2, (interval * ef * 1.3).roundToInt())
                }
                consecutive += 1
                ef = max(1.3, ef + 0.15)
                nextDueMillis = nowMillis + interval * ONE_DAY_MILLIS
                nextState = MemorizationState.MEMORIZED
                mastery = (current.masteryLevel + 30).coerceAtMost(100)
            }
        }

        val updated = current.copy(
            state = nextState,
            masteryLevel = mastery,
            easeFactor = ((ef * 100.0).roundToInt() / 100.0),
            intervalDays = interval,
            repetitions = reps,
            lapses = lapses,
            lastReviewedAt = nowMillis,
            nextReviewDueAt = nextDueMillis,
            reviewCount = current.reviewCount + 1,
            consecutiveCorrect = consecutive
        )

        return ScheduleResult(updated, formatDueLabel(interval, quality))
    }

    fun formatDueLabel(intervalDays: Int, quality: ReviewQuality): String = when {
        quality == ReviewQuality.AGAIN || intervalDays <= 0 -> "مراجعة بعد ١٠ دقائق"
        intervalDays == 1 -> "مراجعة غدًا"
        intervalDays == 2 -> "تثبيت بعد يومين"
        intervalDays in 3..10 -> "تثبيت بعد $intervalDays أيام"
        else -> "تثبيت بعد $intervalDays يومًا"
    }

    fun isDue(progress: UserProgress, nowMillis: Long): Boolean {
        val due = progress.nextReviewDueAt ?: return false
        if (progress.state == MemorizationState.NOT_STARTED || progress.state == MemorizationState.DEFERRED) {
            return false
        }
        return due <= nowMillis
    }

    /**
     * Previews approximate next interval label for each button before the user taps.
     */
    fun previewLabel(current: UserProgress, quality: ReviewQuality): String {
        val days = schedule(current, quality, 0L).updatedProgress.intervalDays
        return when {
            quality == ReviewQuality.AGAIN -> "١٠ د"
            days == 1 -> "غدًا"
            days == 2 -> "يومين"
            days in 3..10 -> "$days أيام"
            else -> "$days يومًا"
        }
    }
}
