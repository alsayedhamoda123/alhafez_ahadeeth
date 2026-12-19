package com.example.data.repository

import com.example.data.local.user.AnnotationDao
import com.example.data.local.user.HadithHighlightEntity
import com.example.data.local.user.HadithNoteEntity
import com.example.data.local.user.SearchHistoryDao
import com.example.data.local.user.SearchHistoryEntity
import com.example.data.local.user.UserVocabularyEntity
import com.example.data.mapper.toDomain
import com.example.domain.model.HighlightSpan
import com.example.domain.model.MemorizationState
import com.example.domain.model.NoteEntry
import com.example.domain.model.SearchFilter
import com.example.domain.model.SearchResults
import com.example.domain.model.UserProgress
import com.example.domain.model.UserVocabEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AnnotationRepository(private val annotationDao: AnnotationDao) {

    fun observeHighlights(hadithId: Long): Flow<List<HighlightSpan>> =
        annotationDao.observeHighlights(hadithId).map { list -> list.map { it.toDomain() } }

    fun observeAllHighlights(): Flow<List<HighlightSpan>> =
        annotationDao.observeAllHighlights().map { list -> list.map { it.toDomain() } }

    suspend fun addHighlight(
        hadithId: Long,
        startOffset: Int,
        endOffset: Int,
        colorHex: String,
        snippet: String
    ): Long = annotationDao.insertHighlight(
        HadithHighlightEntity(
            hadithId = hadithId,
            startOffset = startOffset,
            endOffset = endOffset,
            colorHex = colorHex,
            snippet = snippet,
            createdAt = System.currentTimeMillis()
        )
    )

    suspend fun updateHighlightColor(id: Long, colorHex: String) =
        annotationDao.updateHighlightColor(id, colorHex)

    suspend fun deleteHighlight(id: Long) =
        annotationDao.deleteHighlight(id)

    fun observeNotes(hadithId: Long): Flow<List<NoteEntry>> =
        annotationDao.observeNotes(hadithId).map { list -> list.map { it.toDomain() } }

    fun observeAllNotes(): Flow<List<NoteEntry>> =
        annotationDao.observeAllNotes().map { list -> list.map { it.toDomain() } }

    suspend fun addNote(
        hadithId: Long,
        noteText: String,
        tag: String = "فائدة",
        startOffset: Int? = null,
        endOffset: Int? = null,
        snippet: String? = null
    ): Long {
        val now = System.currentTimeMillis()
        return annotationDao.insertNote(
            HadithNoteEntity(
                hadithId = hadithId,
                noteText = noteText.trim(),
                tag = tag,
                startOffset = startOffset,
                endOffset = endOffset,
                snippet = snippet,
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun updateNote(note: NoteEntry, newText: String, newTag: String) {
        annotationDao.updateNote(
            HadithNoteEntity(
                id = note.id,
                hadithId = note.hadithId,
                noteText = newText.trim(),
                tag = newTag,
                startOffset = note.startOffset,
                endOffset = note.endOffset,
                snippet = note.snippet,
                createdAt = note.createdAt,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteNote(id: Long) =
        annotationDao.deleteNote(id)

    fun observeVocabulary(hadithId: Long): Flow<List<UserVocabEntry>> =
        annotationDao.observeVocabulary(hadithId).map { list -> list.map { it.toDomain() } }

    fun observeAllVocabulary(): Flow<List<UserVocabEntry>> =
        annotationDao.observeAllVocabulary().map { list -> list.map { it.toDomain() } }

    suspend fun addVocabulary(
        hadithId: Long,
        word: String,
        meaning: String,
        source: String = "",
        note: String = "",
        startOffset: Int,
        endOffset: Int
    ): Long = annotationDao.insertVocabulary(
        UserVocabularyEntity(
            hadithId = hadithId,
            word = word.trim(),
            meaning = meaning.trim(),
            source = source.trim(),
            note = note.trim(),
            startOffset = startOffset,
            endOffset = endOffset,
            createdAt = System.currentTimeMillis()
        )
    )

    suspend fun updateVocabulary(entry: UserVocabEntry, meaning: String, source: String, note: String) {
        annotationDao.updateVocabulary(
            UserVocabularyEntity(
                id = entry.id,
                hadithId = entry.hadithId,
                word = entry.word,
                meaning = meaning.trim(),
                source = source.trim(),
                note = note.trim(),
                startOffset = entry.startOffset,
                endOffset = entry.endOffset,
                createdAt = entry.createdAt
            )
        )
    }

    suspend fun deleteVocabulary(id: Long) =
        annotationDao.deleteVocabulary(id)
}

class SearchRepository(
    private val hadithRepository: HadithRepository,
    private val annotationDao: AnnotationDao,
    private val searchHistoryDao: SearchHistoryDao
) {
    fun observeHistory(): Flow<List<String>> =
        searchHistoryDao.observeHistory().map { list -> list.map { it.queryText } }

    suspend fun recordQuery(query: String) {
        val clean = query.trim()
        if (clean.length < 2) return
        searchHistoryDao.deleteByText(clean)
        searchHistoryDao.insert(SearchHistoryEntity(queryText = clean, createdAt = System.currentTimeMillis()))
    }

    suspend fun clearHistory() = searchHistoryDao.clearAll()

    suspend fun search(
        query: String,
        filter: SearchFilter,
        progressMap: Map<Long, UserProgress>
    ): SearchResults {
        val clean = query.trim()
        if (clean.isEmpty()) return SearchResults(query = "")

        val hadithHits = hadithRepository.searchHadiths(clean, filter.bookId).filter { hadith ->
            val st = filter.stateFilter ?: return@filter true
            val actual = progressMap[hadith.conceptId]?.state ?: MemorizationState.NOT_STARTED
            actual == st
        }
        val notes = if (filter.includeNotes) {
            annotationDao.searchNotes(clean).map { it.toDomain() }
        } else emptyList()
        val vocab = if (filter.includeVocab) {
            annotationDao.searchVocabulary(clean).map { it.toDomain() }
        } else emptyList()

        return SearchResults(
            query = clean,
            hadiths = hadithHits,
            notes = notes,
            vocabulary = vocab
        )
    }
}
