package com.example.data.repository

import com.example.data.local.content.ContentReadDao
import com.example.data.mapper.toDomain
import com.example.domain.engine.ArabicSearchNormalizer
import com.example.domain.model.BookInfo
import com.example.domain.model.ChapterInfo
import com.example.domain.model.HadithEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HadithRepository(private val readDao: ContentReadDao) {

    fun observeBooks(): Flow<List<BookInfo>> =
        readDao.observeBooks().map { list -> list.map { it.toDomain() } }

    fun observeChapters(bookId: Long): Flow<List<ChapterInfo>> =
        readDao.observeChapters(bookId).map { list -> list.map { it.toDomain() } }

    fun observeHadithsByBook(bookId: Long): Flow<List<HadithEntry>> =
        readDao.observeHadithsByBook(bookId).map { list -> list.map { it.toDomain() } }

    fun observeHadithsByChapter(chapterId: Long): Flow<List<HadithEntry>> =
        readDao.observeHadithsByChapter(chapterId).map { list -> list.map { it.toDomain() } }

    fun observeHadithById(conceptId: Long): Flow<HadithEntry?> =
        readDao.observeHadithById(conceptId).map { it?.toDomain() }

    suspend fun getHadithById(conceptId: Long): HadithEntry? =
        readDao.getHadithById(conceptId)?.toDomain()

    suspend fun getHadithsByIds(ids: List<Long>): List<HadithEntry> {
        if (ids.isEmpty()) return emptyList()
        return readDao.getHadithsByIds(ids).map { it.toDomain() }
    }

    suspend fun getHadithsByBook(bookId: Long): List<HadithEntry> =
        readDao.getHadithsByBook(bookId).map { it.toDomain() }

    suspend fun searchHadiths(rawQuery: String, bookId: Long? = null): List<HadithEntry> {
        val number = ArabicSearchNormalizer.isDigitsQuery(rawQuery)
        if (number != null) {
            return readDao.getHadithsByNumber(number)
                .filter { bookId == null || it.bookId == bookId }
                .map { it.toDomain() }
        }
        val matchQuery = ArabicSearchNormalizer.buildFtsMatchQuery(rawQuery) ?: return emptyList()
        val ftsHits = runCatching {
            readDao.searchHadithsFts(matchQuery, ArabicSearchNormalizer.MAX_RESULTS)
        }.getOrElse {
            emptyList()
        }
        return ftsHits
            .filter { bookId == null || it.bookId == bookId }
            .map { it.toDomain() }
    }

    suspend fun getDailyHadith(dayOfYear: Int): HadithEntry? {
        val all = readDao.getHadithsByBook(1L)
        if (all.isEmpty()) return null
        val index = ((dayOfYear - 1).coerceAtLeast(0)) % all.size
        return all[index].toDomain()
    }
}
