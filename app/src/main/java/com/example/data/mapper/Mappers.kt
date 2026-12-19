package com.example.data.mapper

import com.example.data.local.content.BookEntity
import com.example.data.local.content.ChapterEntity
import com.example.data.local.content.HadithConceptEntity
import com.example.data.local.user.BookReadingPositionEntity
import com.example.data.local.user.HadithHighlightEntity
import com.example.data.local.user.HadithNoteEntity
import com.example.data.local.user.MemorizationPlanEntity
import com.example.data.local.user.ReviewEventEntity
import com.example.data.local.user.UserProgressEntity
import com.example.data.local.user.UserVocabularyEntity
import com.example.domain.engine.IdListCodec
import com.example.domain.model.BookInfo
import com.example.domain.model.ChapterInfo
import com.example.domain.model.HadithEntry
import com.example.domain.model.HighlightSpan
import com.example.domain.model.MemorizationPlan
import com.example.domain.model.MemorizationState
import com.example.domain.model.NoteEntry
import com.example.domain.model.PlanStatus
import com.example.domain.model.ReadingPosition
import com.example.domain.model.ReviewEventEntry
import com.example.domain.model.UserProgress
import com.example.domain.model.UserVocabEntry

fun BookEntity.toDomain() = BookInfo(
    id = id,
    collectionCode = collectionCode,
    title = title,
    author = author,
    description = description,
    hadithCount = hadithCount,
    sourceAttribution = sourceAttribution,
    licenseNote = licenseNote,
    releaseVersion = releaseVersion
)

fun ChapterEntity.toDomain() = ChapterInfo(
    id = id,
    bookId = bookId,
    number = number,
    title = title,
    hadithCount = hadithCount
)

fun HadithConceptEntity.toDomain() = HadithEntry(
    conceptId = conceptId,
    bookId = bookId,
    chapterId = chapterId,
    chapterTitle = chapterTitle,
    numberInBook = numberInBook,
    title = title,
    textDisplay = textDisplay,
    fullRawText = fullRawText,
    narratorIntro = narratorIntro,
    takhrij = takhrij,
    sourceName = sourceName,
    sourceDataset = sourceDataset,
    verificationStatus = verificationStatus,
    dataWarning = dataWarning,
    shortExcerpt = shortExcerpt
)

fun UserProgressEntity.toDomain() = UserProgress(
    hadithId = hadithId,
    state = runCatching { MemorizationState.valueOf(state) }.getOrDefault(MemorizationState.NOT_STARTED),
    masteryLevel = masteryLevel,
    easeFactor = easeFactor,
    intervalDays = intervalDays,
    repetitions = repetitions,
    lapses = lapses,
    lastReviewedAt = lastReviewedAt,
    nextReviewDueAt = nextReviewDueAt,
    reviewCount = reviewCount,
    consecutiveCorrect = consecutiveCorrect
)

fun UserProgress.toEntity() = UserProgressEntity(
    hadithId = hadithId,
    state = state.name,
    masteryLevel = masteryLevel,
    easeFactor = easeFactor,
    intervalDays = intervalDays,
    repetitions = repetitions,
    lapses = lapses,
    lastReviewedAt = lastReviewedAt,
    nextReviewDueAt = nextReviewDueAt,
    reviewCount = reviewCount,
    consecutiveCorrect = consecutiveCorrect
)

fun MemorizationPlanEntity.toDomain() = MemorizationPlan(
    id = id,
    title = title,
    description = description,
    bookId = bookId,
    targetHadithIds = IdListCodec.decodeLongs(targetHadithIdsCsv),
    dailyTargetCount = dailyTargetCount,
    activeWeekdays = IdListCodec.decodeInts(activeWeekdaysCsv),
    startDateMillis = startDateMillis,
    status = runCatching { PlanStatus.valueOf(status) }.getOrDefault(PlanStatus.ACTIVE),
    reminderHour = reminderHour,
    reminderMinute = reminderMinute
)

fun MemorizationPlan.toEntity() = MemorizationPlanEntity(
    id = id,
    title = title,
    description = description,
    bookId = bookId,
    targetHadithIdsCsv = IdListCodec.encodeLongs(targetHadithIds),
    dailyTargetCount = dailyTargetCount,
    activeWeekdaysCsv = IdListCodec.encodeInts(activeWeekdays),
    startDateMillis = startDateMillis,
    status = status.name,
    reminderHour = reminderHour,
    reminderMinute = reminderMinute
)

fun HadithHighlightEntity.toDomain() = HighlightSpan(
    id = id,
    hadithId = hadithId,
    startOffset = startOffset,
    endOffset = endOffset,
    colorHex = colorHex,
    snippet = snippet,
    createdAt = createdAt
)

fun HadithNoteEntity.toDomain() = NoteEntry(
    id = id,
    hadithId = hadithId,
    noteText = noteText,
    tag = tag,
    startOffset = startOffset,
    endOffset = endOffset,
    snippet = snippet,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun UserVocabularyEntity.toDomain() = UserVocabEntry(
    id = id,
    hadithId = hadithId,
    word = word,
    meaning = meaning,
    source = source,
    note = note,
    startOffset = startOffset,
    endOffset = endOffset,
    createdAt = createdAt
)

fun BookReadingPositionEntity.toDomain() = ReadingPosition(
    bookId = bookId,
    lastConceptId = lastConceptId,
    lastHadithNumber = lastHadithNumber,
    lastReadAt = lastReadAt
)

fun ReviewEventEntity.toDomain() = ReviewEventEntry(
    id = id,
    hadithId = hadithId,
    qualityScore = qualityScore,
    modeName = modeName,
    reviewedAt = reviewedAt,
    nextDueAt = nextDueAt,
    intervalDays = intervalDays
)
