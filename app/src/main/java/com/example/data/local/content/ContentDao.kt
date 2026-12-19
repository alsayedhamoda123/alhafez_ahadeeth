package com.example.data.local.content

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Strictly read-only DAO for runtime usage.
 * Only `ContentSeedDao` performs one-time database seeding from verified assets.
 */
@Dao
interface ContentReadDao {
    @Query("SELECT * FROM books ORDER BY id ASC")
    fun observeBooks(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books ORDER BY id ASC")
    suspend fun getBooks(): List<BookEntity>

    @Query("SELECT * FROM chapters WHERE bookId = :bookId ORDER BY number ASC")
    fun observeChapters(bookId: Long): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM hadith_concepts WHERE bookId = :bookId ORDER BY numberInBook ASC")
    fun observeHadithsByBook(bookId: Long): Flow<List<HadithConceptEntity>>

    @Query("SELECT * FROM hadith_concepts WHERE bookId = :bookId ORDER BY numberInBook ASC")
    suspend fun getHadithsByBook(bookId: Long): List<HadithConceptEntity>

    @Query("SELECT * FROM hadith_concepts WHERE chapterId = :chapterId ORDER BY numberInBook ASC")
    fun observeHadithsByChapter(chapterId: Long): Flow<List<HadithConceptEntity>>

    @Query("SELECT * FROM hadith_concepts WHERE conceptId = :conceptId LIMIT 1")
    fun observeHadithById(conceptId: Long): Flow<HadithConceptEntity?>

    @Query("SELECT * FROM hadith_concepts WHERE conceptId = :conceptId LIMIT 1")
    suspend fun getHadithById(conceptId: Long): HadithConceptEntity?

    @Query("SELECT * FROM hadith_concepts WHERE conceptId IN (:ids) ORDER BY numberInBook ASC")
    suspend fun getHadithsByIds(ids: List<Long>): List<HadithConceptEntity>

    @Query("SELECT * FROM hadith_concepts WHERE numberInBook = :number LIMIT 10")
    suspend fun getHadithsByNumber(number: Int): List<HadithConceptEntity>

    @Query(
        """
        SELECT h.* FROM hadith_concepts h
        JOIN hadith_fts f ON h.conceptId = f.docid
        WHERE hadith_fts MATCH :matchQuery
        ORDER BY h.numberInBook ASC
        LIMIT :limit
        """
    )
    suspend fun searchHadithsFts(matchQuery: String, limit: Int): List<HadithConceptEntity>

    @Query("SELECT COUNT(*) FROM hadith_concepts")
    suspend fun countHadiths(): Int

    @Query("SELECT * FROM source_metadata LIMIT 1")
    suspend fun getMetadata(): SourceMetadataEntity?
}

@Dao
interface ContentSeedDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMetadata(metadata: SourceMetadataEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: BookEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapters(chapters: List<ChapterEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHadiths(hadiths: List<HadithConceptEntity>)
}
