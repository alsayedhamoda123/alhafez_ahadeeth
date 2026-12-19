package com.example.data.local.user

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "user_progress",
    indices = [Index("state"), Index("nextReviewDueAt")]
)
data class UserProgressEntity(
    @PrimaryKey val hadithId: Long,
    val state: String,
    val masteryLevel: Int,
    val easeFactor: Double,
    val intervalDays: Int,
    val repetitions: Int,
    val lapses: Int,
    val lastReviewedAt: Long?,
    val nextReviewDueAt: Long?,
    val reviewCount: Int,
    val consecutiveCorrect: Int
)

@Entity(tableName = "memorization_plans")
data class MemorizationPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val bookId: Long,
    val targetHadithIdsCsv: String,
    val dailyTargetCount: Int,
    val activeWeekdaysCsv: String,
    val startDateMillis: Long,
    val status: String,
    val reminderHour: Int?,
    val reminderMinute: Int?
)

@Entity(
    tableName = "favorite_folders",
    indices = [Index("name")]
)
data class FavoriteFolderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
    val createdAt: Long
)

@Entity(
    tableName = "favorite_hadith_cross_ref",
    primaryKeys = ["folderId", "hadithId"],
    indices = [Index("hadithId")]
)
data class FavoriteCrossRefEntity(
    val folderId: Long,
    val hadithId: Long,
    val addedAt: Long
)

@Entity(tableName = "favorite_status")
data class FavoriteStatusEntity(
    @PrimaryKey val hadithId: Long,
    val isFavorite: Boolean,
    val updatedAt: Long
)

@Entity(tableName = "custom_collections")
data class CustomCollectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
    val createdAt: Long
)

@Entity(
    tableName = "custom_collection_items",
    primaryKeys = ["collectionId", "hadithId"],
    indices = [Index("hadithId")]
)
data class CustomCollectionItemEntity(
    val collectionId: Long,
    val hadithId: Long,
    val addedAt: Long
)

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val queryText: String,
    val createdAt: Long
)

@Entity(
    tableName = "hadith_notes",
    indices = [Index("hadithId")]
)
data class HadithNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hadithId: Long,
    val noteText: String,
    val tag: String,
    val startOffset: Int?,
    val endOffset: Int?,
    val snippet: String?,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "book_reading_positions")
data class BookReadingPositionEntity(
    @PrimaryKey val bookId: Long,
    val lastConceptId: Long,
    val lastHadithNumber: Int,
    val lastReadAt: Long
)

@Entity(
    tableName = "hadith_highlights",
    indices = [Index("hadithId")]
)
data class HadithHighlightEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hadithId: Long,
    val startOffset: Int,
    val endOffset: Int,
    val colorHex: String,
    val snippet: String,
    val createdAt: Long
)

@Entity(
    tableName = "user_vocabulary",
    indices = [Index("hadithId")]
)
data class UserVocabularyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hadithId: Long,
    val word: String,
    val meaning: String,
    val source: String,
    val note: String,
    val startOffset: Int,
    val endOffset: Int,
    val createdAt: Long
)

@Entity(
    tableName = "review_events",
    indices = [Index("hadithId"), Index("reviewedAt")]
)
data class ReviewEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hadithId: Long,
    val qualityScore: Int,
    val modeName: String,
    val reviewedAt: Long,
    val nextDueAt: Long,
    val intervalDays: Int
)

@Entity(tableName = "custom_hadiths")
data class CustomHadithEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val textDisplay: String,
    val narratorIntro: String,
    val takhrij: String,
    val sourceName: String,
    val createdAt: Long
)

