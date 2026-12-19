package com.example.data.local.user

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Separate writable SQLite database for all user-authored records.
 * STRICT RULE: Never enable destructive migration on `user_data.db`.
 */
@Database(
    entities = [
        UserProgressEntity::class,
        MemorizationPlanEntity::class,
        FavoriteFolderEntity::class,
        FavoriteCrossRefEntity::class,
        FavoriteStatusEntity::class,
        CustomCollectionEntity::class,
        CustomCollectionItemEntity::class,
        SearchHistoryEntity::class,
        HadithNoteEntity::class,
        BookReadingPositionEntity::class,
        HadithHighlightEntity::class,
        UserVocabularyEntity::class,
        ReviewEventEntity::class,
        CustomHadithEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class UserDatabase : RoomDatabase() {
    abstract fun progressDao(): UserProgressDao
    abstract fun planDao(): PlanDao
    abstract fun favoritesDao(): FavoritesDao
    abstract fun customCollectionDao(): CustomCollectionDao
    abstract fun annotationDao(): AnnotationDao
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun readingPositionDao(): ReadingPositionDao
    abstract fun reviewEventDao(): ReviewEventDao
    abstract fun customHadithDao(): CustomHadithDao

    companion object {
        private const val DB_NAME = "user_data.db"

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `custom_hadiths` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `textDisplay` TEXT NOT NULL,
                        `narratorIntro` TEXT NOT NULL,
                        `takhrij` TEXT NOT NULL,
                        `sourceName` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var INSTANCE: UserDatabase? = null

        fun getInstance(context: Context): UserDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    UserDatabase::class.java,
                    DB_NAME
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
