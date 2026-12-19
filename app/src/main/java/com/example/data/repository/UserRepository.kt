package com.example.data.repository

import com.example.data.local.preferences.SettingsDataStore
import com.example.data.local.user.BookReadingPositionEntity
import com.example.data.local.user.PlanDao
import com.example.data.local.user.ReadingPositionDao
import com.example.data.local.user.ReviewEventDao
import com.example.data.local.user.ReviewEventEntity
import com.example.data.local.user.UserProgressDao
import com.example.data.mapper.toDomain
import com.example.data.mapper.toEntity
import com.example.domain.engine.Sm2Scheduler
import com.example.domain.model.HomeStats
import com.example.domain.model.MemorizationMode
import com.example.domain.model.MemorizationPlan
import com.example.domain.model.MemorizationState
import com.example.domain.model.PlanStatus
import com.example.domain.model.ReadingPosition
import com.example.domain.model.ReviewEventEntry
import com.example.domain.model.ReviewQuality
import com.example.domain.model.UserProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar

class UserRepository(
    private val progressDao: UserProgressDao,
    private val planDao: PlanDao,
    private val readingPositionDao: ReadingPositionDao,
    private val reviewEventDao: ReviewEventDao,
    private val settingsDataStore: SettingsDataStore
) {

    fun observeAllProgress(): Flow<Map<Long, UserProgress>> =
        progressDao.observeAllProgress().map { list ->
            list.associate { it.hadithId to it.toDomain() }
        }

    fun observeProgress(hadithId: Long): Flow<UserProgress> =
        progressDao.observeProgress(hadithId).map { it?.toDomain() ?: UserProgress(hadithId) }

    fun observePlans(): Flow<List<MemorizationPlan>> =
        planDao.observePlans().map { list -> list.map { it.toDomain() } }

    fun observeLatestPosition(): Flow<ReadingPosition?> =
        readingPositionDao.observeLatestPosition().map { it?.toDomain() }

    fun observeReviewEvents(): Flow<List<ReviewEventEntry>> =
        reviewEventDao.observeAllEvents().map { list -> list.map { it.toDomain() } }

    suspend fun getDueHadithIds(nowMillis: Long = System.currentTimeMillis()): List<Long> =
        progressDao.getDueProgress(nowMillis).map { it.hadithId }

    suspend fun recordReview(
        hadithId: Long,
        quality: ReviewQuality,
        mode: MemorizationMode,
        nowMillis: Long = System.currentTimeMillis()
    ): Sm2Scheduler.ScheduleResult {
        val current = progressDao.getProgress(hadithId)?.toDomain() ?: UserProgress(hadithId)
        val result = Sm2Scheduler.schedule(current, quality, nowMillis)
        progressDao.upsert(result.updatedProgress.toEntity())
        reviewEventDao.insert(
            ReviewEventEntity(
                hadithId = hadithId,
                qualityScore = quality.score,
                modeName = mode.name,
                reviewedAt = nowMillis,
                nextDueAt = result.updatedProgress.nextReviewDueAt ?: nowMillis,
                intervalDays = result.updatedProgress.intervalDays
            )
        )
        settingsDataStore.markMemorized(nowMillis)
        return result
    }

    suspend fun setHadithState(hadithId: Long, state: MemorizationState) {
        val current = progressDao.getProgress(hadithId)?.toDomain() ?: UserProgress(hadithId)
        val now = System.currentTimeMillis()
        val updated = when (state) {
            MemorizationState.MEMORIZED -> current.copy(
                state = state,
                masteryLevel = maxOf(current.masteryLevel, 80),
                lastReviewedAt = now,
                nextReviewDueAt = current.nextReviewDueAt ?: (now + 4 * Sm2Scheduler.ONE_DAY_MILLIS),
                intervalDays = maxOf(current.intervalDays, 4)
            )
            MemorizationState.LEARNING -> current.copy(
                state = state,
                masteryLevel = maxOf(current.masteryLevel, 25),
                lastReviewedAt = now,
                nextReviewDueAt = current.nextReviewDueAt ?: (now + Sm2Scheduler.ONE_DAY_MILLIS)
            )
            else -> current.copy(state = state)
        }
        progressDao.upsert(updated.toEntity())
    }

    suspend fun saveReadingPosition(bookId: Long, conceptId: Long, hadithNumber: Int) {
        readingPositionDao.upsert(
            BookReadingPositionEntity(
                bookId = bookId,
                lastConceptId = conceptId,
                lastHadithNumber = hadithNumber,
                lastReadAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun createPlan(plan: MemorizationPlan): Long =
        planDao.insert(plan.toEntity())

    suspend fun updatePlanStatus(planId: Long, status: PlanStatus) {
        val existing = planDao.getPlanById(planId) ?: return
        planDao.update(existing.copy(status = status.name))
    }

    suspend fun deletePlan(planId: Long) =
        planDao.deleteById(planId)

    fun computeHomeStats(
        totalHadiths: Int,
        progressMap: Map<Long, UserProgress>,
        events: List<ReviewEventEntry>,
        dailyTarget: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): HomeStats {
        var learning = 0
        var reviewing = 0
        var memorized = 0
        var dueToday = 0
        progressMap.values.forEach { p ->
            when (p.state) {
                MemorizationState.LEARNING -> learning++
                MemorizationState.REVIEWING -> reviewing++
                MemorizationState.MEMORIZED -> memorized++
                else -> Unit
            }
            if (Sm2Scheduler.isDue(p, nowMillis)) dueToday++
        }
        val started = learning + reviewing + memorized
        val notStarted = (totalHadiths - started).coerceAtLeast(0)

        val todayStart = startOfDayMillis(nowMillis)
        val reviewedToday = events
            .filter { it.reviewedAt >= todayStart }
            .map { it.hadithId }
            .distinct()
            .size

        val streak = computeStreakDays(events, nowMillis)
        return HomeStats(
            notStartedCount = notStarted,
            learningCount = learning,
            reviewingCount = reviewing,
            memorizedCount = memorized,
            dueTodayCount = dueToday,
            reviewedTodayCount = reviewedToday,
            dailyTarget = dailyTarget,
            streakDays = streak,
            totalHadiths = totalHadiths
        )
    }

    private fun startOfDayMillis(timeMillis: Long): Long {
        val cal = Calendar.getInstance().apply {
            this.timeInMillis = timeMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    private fun computeStreakDays(events: List<ReviewEventEntry>, nowMillis: Long): Int {
        if (events.isEmpty()) return 0
        val daySet = events.map { startOfDayMillis(it.reviewedAt) }.toSet()
        var cursor = startOfDayMillis(nowMillis)
        if (cursor !in daySet) {
            cursor -= Sm2Scheduler.ONE_DAY_MILLIS
            if (cursor !in daySet) return 0
        }
        var streak = 0
        while (cursor in daySet) {
            streak++
            cursor -= Sm2Scheduler.ONE_DAY_MILLIS
        }
        return streak
    }
}
