package com.example.data.local.content

import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "source_metadata")
data class SourceMetadataEntity(
    @PrimaryKey val id: Long = 1L,
    val releaseVersion: String,
    val collectionCode: String,
    val sourceAttribution: String,
    val licenseNote: String,
    val hadithCount: Int
)

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: Long,
    val collectionCode: String,
    val title: String,
    val author: String,
    val description: String,
    val hadithCount: Int,
    val sourceAttribution: String,
    val licenseNote: String,
    val releaseVersion: String
)

@Entity(
    tableName = "chapters",
    indices = [Index("bookId")]
)
data class ChapterEntity(
    @PrimaryKey val id: Long,
    val bookId: Long,
    val number: Int,
    val title: String,
    val hadithCount: Int
)

@Entity(
    tableName = "hadith_concepts",
    indices = [Index("bookId"), Index("chapterId"), Index("numberInBook")]
)
data class HadithConceptEntity(
    @PrimaryKey val conceptId: Long,
    val bookId: Long,
    val chapterId: Long,
    val chapterTitle: String,
    val numberInBook: Int,
    val title: String,
    val textDisplay: String,
    val fullRawText: String,
    val narratorIntro: String,
    val takhrij: String,
    val textSearch: String,
    val sourceName: String,
    val sourceDataset: String,
    val verificationStatus: String,
    val dataWarning: String?,
    val shortExcerpt: String
)

@Fts4(contentEntity = HadithConceptEntity::class)
@Entity(tableName = "hadith_fts")
data class HadithFtsEntity(
    val title: String,
    val textSearch: String,
    val takhrij: String
)
