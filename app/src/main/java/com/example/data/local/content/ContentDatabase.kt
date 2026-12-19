package com.example.data.local.content

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import org.json.JSONObject

@Database(
    entities = [
        SourceMetadataEntity::class,
        BookEntity::class,
        ChapterEntity::class,
        HadithConceptEntity::class,
        HadithFtsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ContentDatabase : RoomDatabase() {
    abstract fun readDao(): ContentReadDao
    internal abstract fun seedDao(): ContentSeedDao

    companion object {
        private const val DB_NAME = "hadith_content.db"

        @Volatile
        private var INSTANCE: ContentDatabase? = null

        fun getInstance(context: Context): ContentDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ContentDatabase::class.java,
                    DB_NAME
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}

object ContentDatabaseSeeder {
    private const val SEED_ASSET_PATH = "content/nawawi40_seed.json"

    suspend fun ensureSeeded(context: Context, database: ContentDatabase) {
        if (database.readDao().countHadiths() > 0) return
        val jsonText = context.assets.open(SEED_ASSET_PATH).bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        val root = JSONObject(jsonText)
        val releaseVersion = root.optString("releaseVersion", "1.0.0")
        val collectionCode = root.optString("collectionId", "nawawi40")
        val bookId = root.optLong("bookId", 1L)
        val bookTitle = root.getString("bookTitle")
        val author = root.getString("author")
        val description = root.getString("description")
        val sourceAttribution = root.getString("sourceAttribution")
        val licenseNote = root.getString("licenseNote")
        val hadithsArray = root.getJSONArray("hadiths")

        val hadiths = ArrayList<HadithConceptEntity>(hadithsArray.length())
        val chapterCounts = linkedMapOf<Long, Pair<Int, String>>()

        for (i in 0 until hadithsArray.length()) {
            val obj = hadithsArray.getJSONObject(i)
            val chId = obj.getLong("chapterId")
            val chTitle = obj.getString("chapterTitle")
            chapterCounts[chId] = Pair((chapterCounts[chId]?.first ?: 0) + 1, chTitle)
            hadiths.add(
                HadithConceptEntity(
                    conceptId = obj.getLong("id"),
                    bookId = bookId,
                    chapterId = chId,
                    chapterTitle = chTitle,
                    numberInBook = obj.getInt("number"),
                    title = obj.getString("title"),
                    textDisplay = obj.getString("textDisplay"),
                    fullRawText = obj.getString("fullRawText"),
                    narratorIntro = obj.optString("narratorIntro", ""),
                    takhrij = obj.optString("takhrij", "غير متوفر في بيانات هذا الإصدار"),
                    textSearch = obj.getString("textSearch"),
                    sourceName = obj.optString("sourceName", bookTitle),
                    sourceDataset = obj.optString("sourceDataset", sourceAttribution),
                    verificationStatus = obj.optString("verificationStatus", "موثق من مصدر مفتوح"),
                    dataWarning = obj.optString("dataWarning", "").ifBlank { null },
                    shortExcerpt = obj.optString("shortExcerpt", "")
                )
            )
        }

        val chapters = chapterCounts.entries.mapIndexed { idx, (chId, info) ->
            ChapterEntity(
                id = chId,
                bookId = bookId,
                number = idx + 1,
                title = info.second,
                hadithCount = info.first
            )
        }

        val seedDao = database.seedDao()
        seedDao.insertMetadata(
            SourceMetadataEntity(
                id = 1L,
                releaseVersion = releaseVersion,
                collectionCode = collectionCode,
                sourceAttribution = sourceAttribution,
                licenseNote = licenseNote,
                hadithCount = hadiths.size
            )
        )
        seedDao.insertBook(
            BookEntity(
                id = bookId,
                collectionCode = collectionCode,
                title = bookTitle,
                author = author,
                description = description,
                hadithCount = hadiths.size,
                sourceAttribution = sourceAttribution,
                licenseNote = licenseNote,
                releaseVersion = releaseVersion
            )
        )
        seedDao.insertChapters(chapters)
        seedDao.insertHadiths(hadiths)
    }
}
