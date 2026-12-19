package com.example.data.local.user

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProgressDao {
    @Query("SELECT * FROM user_progress")
    fun observeAllProgress(): Flow<List<UserProgressEntity>>

    @Query("SELECT * FROM user_progress")
    suspend fun getAllProgress(): List<UserProgressEntity>

    @Query("SELECT * FROM user_progress WHERE hadithId = :hadithId LIMIT 1")
    fun observeProgress(hadithId: Long): Flow<UserProgressEntity?>

    @Query("SELECT * FROM user_progress WHERE hadithId = :hadithId LIMIT 1")
    suspend fun getProgress(hadithId: Long): UserProgressEntity?

    @Query("SELECT * FROM user_progress WHERE nextReviewDueAt IS NOT NULL AND nextReviewDueAt <= :nowMillis AND state NOT IN ('NOT_STARTED', 'DEFERRED') ORDER BY nextReviewDueAt ASC")
    suspend fun getDueProgress(nowMillis: Long): List<UserProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: UserProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<UserProgressEntity>)

    @Query("DELETE FROM user_progress")
    suspend fun clearAll()
}

@Dao
interface PlanDao {
    @Query("SELECT * FROM memorization_plans ORDER BY CASE status WHEN 'ACTIVE' THEN 0 WHEN 'PAUSED' THEN 1 ELSE 2 END, id DESC")
    fun observePlans(): Flow<List<MemorizationPlanEntity>>

    @Query("SELECT * FROM memorization_plans")
    suspend fun getAllPlans(): List<MemorizationPlanEntity>

    @Query("SELECT * FROM memorization_plans WHERE id = :planId LIMIT 1")
    suspend fun getPlanById(planId: Long): MemorizationPlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: MemorizationPlanEntity): Long

    @Update
    suspend fun update(entity: MemorizationPlanEntity)

    @Query("DELETE FROM memorization_plans WHERE id = :planId")
    suspend fun deleteById(planId: Long)

    @Query("DELETE FROM memorization_plans")
    suspend fun clearAll()
}

@Dao
interface FavoritesDao {
    @Query("SELECT * FROM favorite_status WHERE isFavorite = 1")
    fun observeFavorites(): Flow<List<FavoriteStatusEntity>>

    @Query("SELECT * FROM favorite_status WHERE hadithId = :hadithId LIMIT 1")
    fun observeFavoriteStatus(hadithId: Long): Flow<FavoriteStatusEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStatus(entity: FavoriteStatusEntity)

    @Query("SELECT * FROM favorite_folders ORDER BY createdAt DESC")
    fun observeFolders(): Flow<List<FavoriteFolderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFolder(entity: FavoriteFolderEntity): Long

    @Query("DELETE FROM favorite_folders WHERE id = :folderId")
    suspend fun deleteFolder(folderId: Long)

    @Query("DELETE FROM favorite_hadith_cross_ref WHERE folderId = :folderId")
    suspend fun deleteCrossRefsForFolder(folderId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addHadithToFolder(ref: FavoriteCrossRefEntity)

    @Query("DELETE FROM favorite_hadith_cross_ref WHERE folderId = :folderId AND hadithId = :hadithId")
    suspend fun removeHadithFromFolder(folderId: Long, hadithId: Long)

    @Query("SELECT * FROM favorite_hadith_cross_ref")
    fun observeAllCrossRefs(): Flow<List<FavoriteCrossRefEntity>>

    @Query("SELECT hadithId FROM favorite_hadith_cross_ref WHERE folderId = :folderId")
    fun observeFolderHadithIds(folderId: Long): Flow<List<Long>>

    @Query("SELECT * FROM favorite_status")
    suspend fun getAllStatuses(): List<FavoriteStatusEntity>

    @Query("SELECT * FROM favorite_folders")
    suspend fun getAllFolders(): List<FavoriteFolderEntity>

    @Query("SELECT * FROM favorite_hadith_cross_ref")
    suspend fun getAllCrossRefs(): List<FavoriteCrossRefEntity>

    @Query("DELETE FROM favorite_status")
    suspend fun clearStatuses()

    @Query("DELETE FROM favorite_folders")
    suspend fun clearFolders()

    @Query("DELETE FROM favorite_hadith_cross_ref")
    suspend fun clearCrossRefs()
}

@Dao
interface CustomCollectionDao {
    @Query("SELECT * FROM custom_collections ORDER BY createdAt DESC")
    fun observeCollections(): Flow<List<CustomCollectionEntity>>

    @Query("SELECT * FROM custom_collection_items")
    fun observeAllItems(): Flow<List<CustomCollectionItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollection(entity: CustomCollectionEntity): Long

    @Update
    suspend fun updateCollection(entity: CustomCollectionEntity)

    @Query("DELETE FROM custom_collections WHERE id = :id")
    suspend fun deleteCollection(id: Long)

    @Query("DELETE FROM custom_collection_items WHERE collectionId = :id")
    suspend fun deleteItemsForCollection(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: CustomCollectionItemEntity)

    @Query("DELETE FROM custom_collection_items WHERE collectionId = :collectionId AND hadithId = :hadithId")
    suspend fun removeItem(collectionId: Long, hadithId: Long)

    @Query("SELECT * FROM custom_collections")
    suspend fun getAllCollections(): List<CustomCollectionEntity>

    @Query("SELECT * FROM custom_collection_items")
    suspend fun getAllItems(): List<CustomCollectionItemEntity>

    @Query("DELETE FROM custom_collections")
    suspend fun clearCollections()

    @Query("DELETE FROM custom_collection_items")
    suspend fun clearItems()
}

@Dao
interface AnnotationDao {
    @Query("SELECT * FROM hadith_highlights WHERE hadithId = :hadithId ORDER BY startOffset ASC")
    fun observeHighlights(hadithId: Long): Flow<List<HadithHighlightEntity>>

    @Query("SELECT * FROM hadith_highlights ORDER BY createdAt DESC")
    fun observeAllHighlights(): Flow<List<HadithHighlightEntity>>

    @Query("SELECT * FROM hadith_highlights")
    suspend fun getAllHighlights(): List<HadithHighlightEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHighlight(entity: HadithHighlightEntity): Long

    @Query("UPDATE hadith_highlights SET colorHex = :colorHex WHERE id = :id")
    suspend fun updateHighlightColor(id: Long, colorHex: String)

    @Query("DELETE FROM hadith_highlights WHERE id = :id")
    suspend fun deleteHighlight(id: Long)

    @Query("DELETE FROM hadith_highlights")
    suspend fun clearHighlights()

    @Query("SELECT * FROM hadith_notes WHERE hadithId = :hadithId ORDER BY createdAt DESC")
    fun observeNotes(hadithId: Long): Flow<List<HadithNoteEntity>>

    @Query("SELECT * FROM hadith_notes ORDER BY updatedAt DESC")
    fun observeAllNotes(): Flow<List<HadithNoteEntity>>

    @Query("SELECT * FROM hadith_notes WHERE noteText LIKE '%' || :query || '%' OR IFNULL(snippet, '') LIKE '%' || :query || '%' ORDER BY updatedAt DESC LIMIT 50")
    suspend fun searchNotes(query: String): List<HadithNoteEntity>

    @Query("SELECT * FROM hadith_notes")
    suspend fun getAllNotes(): List<HadithNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(entity: HadithNoteEntity): Long

    @Update
    suspend fun updateNote(entity: HadithNoteEntity)

    @Query("DELETE FROM hadith_notes WHERE id = :id")
    suspend fun deleteNote(id: Long)

    @Query("DELETE FROM hadith_notes")
    suspend fun clearNotes()

    @Query("SELECT * FROM user_vocabulary WHERE hadithId = :hadithId ORDER BY startOffset ASC")
    fun observeVocabulary(hadithId: Long): Flow<List<UserVocabularyEntity>>

    @Query("SELECT * FROM user_vocabulary ORDER BY createdAt DESC")
    fun observeAllVocabulary(): Flow<List<UserVocabularyEntity>>

    @Query("SELECT * FROM user_vocabulary WHERE word LIKE '%' || :query || '%' OR meaning LIKE '%' || :query || '%' ORDER BY createdAt DESC LIMIT 50")
    suspend fun searchVocabulary(query: String): List<UserVocabularyEntity>

    @Query("SELECT * FROM user_vocabulary")
    suspend fun getAllVocabulary(): List<UserVocabularyEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVocabulary(entity: UserVocabularyEntity): Long

    @Update
    suspend fun updateVocabulary(entity: UserVocabularyEntity)

    @Query("DELETE FROM user_vocabulary WHERE id = :id")
    suspend fun deleteVocabulary(id: Long)

    @Query("DELETE FROM user_vocabulary")
    suspend fun clearVocabulary()
}

@Dao
interface SearchHistoryDao {
    @Query("SELECT * FROM search_history ORDER BY createdAt DESC LIMIT 12")
    fun observeHistory(): Flow<List<SearchHistoryEntity>>

    @Query("DELETE FROM search_history WHERE queryText = :queryText")
    suspend fun deleteByText(queryText: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SearchHistoryEntity)

    @Query("DELETE FROM search_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM search_history")
    suspend fun clearAll()
}

@Dao
interface ReadingPositionDao {
    @Query("SELECT * FROM book_reading_positions WHERE bookId = :bookId LIMIT 1")
    fun observePosition(bookId: Long): Flow<BookReadingPositionEntity?>

    @Query("SELECT * FROM book_reading_positions ORDER BY lastReadAt DESC LIMIT 1")
    fun observeLatestPosition(): Flow<BookReadingPositionEntity?>

    @Query("SELECT * FROM book_reading_positions ORDER BY lastReadAt DESC LIMIT 1")
    suspend fun getLatestPosition(): BookReadingPositionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: BookReadingPositionEntity)
}

@Dao
interface ReviewEventDao {
    @Query("SELECT * FROM review_events ORDER BY reviewedAt DESC")
    fun observeAllEvents(): Flow<List<ReviewEventEntity>>

    @Query("SELECT * FROM review_events WHERE reviewedAt >= :sinceMillis ORDER BY reviewedAt DESC")
    fun observeEventsSince(sinceMillis: Long): Flow<List<ReviewEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ReviewEventEntity)

    @Query("DELETE FROM review_events")
    suspend fun clearAll()
}

@Dao
interface CustomHadithDao {
    @Query("SELECT * FROM custom_hadiths ORDER BY id ASC")
    fun observeAll(): Flow<List<CustomHadithEntity>>

    @Query("SELECT * FROM custom_hadiths ORDER BY id ASC")
    suspend fun getAll(): List<CustomHadithEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CustomHadithEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<CustomHadithEntity>): List<Long>

    @Query("DELETE FROM custom_hadiths WHERE id = :id")
    suspend fun deleteById(id: Long)
}

