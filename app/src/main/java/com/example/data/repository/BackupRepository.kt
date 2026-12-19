package com.example.data.repository

import com.example.data.local.user.CustomCollectionEntity
import com.example.data.local.user.CustomCollectionItemEntity
import com.example.data.local.user.FavoriteCrossRefEntity
import com.example.data.local.user.FavoriteFolderEntity
import com.example.data.local.user.FavoriteStatusEntity
import com.example.data.local.user.HadithHighlightEntity
import com.example.data.local.user.HadithNoteEntity
import com.example.data.local.user.MemorizationPlanEntity
import com.example.data.local.user.UserDatabase
import com.example.data.local.user.UserProgressEntity
import com.example.data.local.user.UserVocabularyEntity
import org.json.JSONArray
import org.json.JSONObject

data class BackupSummary(
    val formatVersion: Int,
    val exportedAt: Long,
    val progressCount: Int,
    val planCount: Int,
    val noteCount: Int,
    val highlightCount: Int,
    val vocabCount: Int,
    val collectionCount: Int,
    val favoriteCount: Int
)

/**
 * Local JSON backup/restore repository using Storage Access Framework URIs (zero broad storage permissions).
 */
class BackupRepository(private val userDb: UserDatabase) {

    suspend fun exportJson(): Pair<String, BackupSummary> {
        val progress = userDb.progressDao().getAllProgress()
        val plans = userDb.planDao().getAllPlans()
        val notes = userDb.annotationDao().getAllNotes()
        val highlights = userDb.annotationDao().getAllHighlights()
        val vocab = userDb.annotationDao().getAllVocabulary()
        val favStatuses = userDb.favoritesDao().getAllStatuses()
        val favFolders = userDb.favoritesDao().getAllFolders()
        val favRefs = userDb.favoritesDao().getAllCrossRefs()
        val collections = userDb.customCollectionDao().getAllCollections()
        val collectionItems = userDb.customCollectionDao().getAllItems()

        val now = System.currentTimeMillis()
        val root = JSONObject().apply {
            put("app", "AlHafezInAhadeath")
            put("formatVersion", 1)
            put("exportedAt", now)

            put("progress", JSONArray().apply {
                progress.forEach { p ->
                    put(JSONObject().apply {
                        put("hadithId", p.hadithId)
                        put("state", p.state)
                        put("masteryLevel", p.masteryLevel)
                        put("easeFactor", p.easeFactor)
                        put("intervalDays", p.intervalDays)
                        put("repetitions", p.repetitions)
                        put("lapses", p.lapses)
                        if (p.lastReviewedAt != null) put("lastReviewedAt", p.lastReviewedAt)
                        if (p.nextReviewDueAt != null) put("nextReviewDueAt", p.nextReviewDueAt)
                        put("reviewCount", p.reviewCount)
                        put("consecutiveCorrect", p.consecutiveCorrect)
                    })
                }
            })

            put("plans", JSONArray().apply {
                plans.forEach { pl ->
                    put(JSONObject().apply {
                        put("id", pl.id)
                        put("title", pl.title)
                        put("description", pl.description)
                        put("bookId", pl.bookId)
                        put("targetHadithIdsCsv", pl.targetHadithIdsCsv)
                        put("dailyTargetCount", pl.dailyTargetCount)
                        put("activeWeekdaysCsv", pl.activeWeekdaysCsv)
                        put("startDateMillis", pl.startDateMillis)
                        put("status", pl.status)
                        if (pl.reminderHour != null) put("reminderHour", pl.reminderHour)
                        if (pl.reminderMinute != null) put("reminderMinute", pl.reminderMinute)
                    })
                }
            })

            put("notes", JSONArray().apply {
                notes.forEach { n ->
                    put(JSONObject().apply {
                        put("hadithId", n.hadithId)
                        put("noteText", n.noteText)
                        put("tag", n.tag)
                        if (n.startOffset != null) put("startOffset", n.startOffset)
                        if (n.endOffset != null) put("endOffset", n.endOffset)
                        if (n.snippet != null) put("snippet", n.snippet)
                        put("createdAt", n.createdAt)
                        put("updatedAt", n.updatedAt)
                    })
                }
            })

            put("highlights", JSONArray().apply {
                highlights.forEach { h ->
                    put(JSONObject().apply {
                        put("hadithId", h.hadithId)
                        put("startOffset", h.startOffset)
                        put("endOffset", h.endOffset)
                        put("colorHex", h.colorHex)
                        put("snippet", h.snippet)
                        put("createdAt", h.createdAt)
                    })
                }
            })

            put("vocabulary", JSONArray().apply {
                vocab.forEach { v ->
                    put(JSONObject().apply {
                        put("hadithId", v.hadithId)
                        put("word", v.word)
                        put("meaning", v.meaning)
                        put("source", v.source)
                        put("note", v.note)
                        put("startOffset", v.startOffset)
                        put("endOffset", v.endOffset)
                        put("createdAt", v.createdAt)
                    })
                }
            })

            put("favoriteStatuses", JSONArray().apply {
                favStatuses.forEach { fs ->
                    put(JSONObject().apply {
                        put("hadithId", fs.hadithId)
                        put("isFavorite", fs.isFavorite)
                        put("updatedAt", fs.updatedAt)
                    })
                }
            })

            put("favoriteFolders", JSONArray().apply {
                favFolders.forEach { f ->
                    put(JSONObject().apply {
                        put("id", f.id)
                        put("name", f.name)
                        put("description", f.description)
                        put("createdAt", f.createdAt)
                    })
                }
            })

            put("favoriteRefs", JSONArray().apply {
                favRefs.forEach { r ->
                    put(JSONObject().apply {
                        put("folderId", r.folderId)
                        put("hadithId", r.hadithId)
                        put("addedAt", r.addedAt)
                    })
                }
            })

            put("customCollections", JSONArray().apply {
                collections.forEach { c ->
                    put(JSONObject().apply {
                        put("id", c.id)
                        put("name", c.name)
                        put("description", c.description)
                        put("createdAt", c.createdAt)
                    })
                }
            })

            put("customCollectionItems", JSONArray().apply {
                collectionItems.forEach { ci ->
                    put(JSONObject().apply {
                        put("collectionId", ci.collectionId)
                        put("hadithId", ci.hadithId)
                        put("addedAt", ci.addedAt)
                    })
                }
            })
        }

        val summary = BackupSummary(
            formatVersion = 1,
            exportedAt = now,
            progressCount = progress.size,
            planCount = plans.size,
            noteCount = notes.size,
            highlightCount = highlights.size,
            vocabCount = vocab.size,
            collectionCount = collections.size,
            favoriteCount = favStatuses.count { it.isFavorite }
        )
        return root.toString(2) to summary
    }

    fun inspectBackup(json: String): Result<BackupSummary> = runCatching {
        val root = JSONObject(json)
        require(root.optString("app") == "AlHafezInAhadeath") { "الملف ليس نسخة احتياطية صالحة للتطبيق" }
        val version = root.optInt("formatVersion", 0)
        require(version >= 1) { "إصدار النسخة الاحتياطية غير مدعوم" }
        val favArr = root.optJSONArray("favoriteStatuses") ?: JSONArray()
        var favCount = 0
        for (i in 0 until favArr.length()) {
            if (favArr.getJSONObject(i).optBoolean("isFavorite")) favCount++
        }
        BackupSummary(
            formatVersion = version,
            exportedAt = root.optLong("exportedAt", 0L),
            progressCount = root.optJSONArray("progress")?.length() ?: 0,
            planCount = root.optJSONArray("plans")?.length() ?: 0,
            noteCount = root.optJSONArray("notes")?.length() ?: 0,
            highlightCount = root.optJSONArray("highlights")?.length() ?: 0,
            vocabCount = root.optJSONArray("vocabulary")?.length() ?: 0,
            collectionCount = root.optJSONArray("customCollections")?.length() ?: 0,
            favoriteCount = favCount
        )
    }

    suspend fun restoreFromJson(json: String): Result<BackupSummary> = runCatching {
        val summary = inspectBackup(json).getOrThrow()
        val root = JSONObject(json)

        userDb.progressDao().clearAll()
        userDb.planDao().clearAll()
        userDb.annotationDao().clearNotes()
        userDb.annotationDao().clearHighlights()
        userDb.annotationDao().clearVocabulary()
        userDb.favoritesDao().clearCrossRefs()
        userDb.favoritesDao().clearFolders()
        userDb.favoritesDao().clearStatuses()
        userDb.customCollectionDao().clearItems()
        userDb.customCollectionDao().clearCollections()

        root.optJSONArray("progress")?.let { arr ->
            val list = ArrayList<UserProgressEntity>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    UserProgressEntity(
                        hadithId = o.getLong("hadithId"),
                        state = o.optString("state", "NOT_STARTED"),
                        masteryLevel = o.optInt("masteryLevel", 0),
                        easeFactor = o.optDouble("easeFactor", 2.5),
                        intervalDays = o.optInt("intervalDays", 0),
                        repetitions = o.optInt("repetitions", 0),
                        lapses = o.optInt("lapses", 0),
                        lastReviewedAt = if (o.has("lastReviewedAt")) o.getLong("lastReviewedAt") else null,
                        nextReviewDueAt = if (o.has("nextReviewDueAt")) o.getLong("nextReviewDueAt") else null,
                        reviewCount = o.optInt("reviewCount", 0),
                        consecutiveCorrect = o.optInt("consecutiveCorrect", 0)
                    )
                )
            }
            userDb.progressDao().upsertAll(list)
        }

        root.optJSONArray("plans")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                userDb.planDao().insert(
                    MemorizationPlanEntity(
                        id = o.optLong("id", 0),
                        title = o.getString("title"),
                        description = o.optString("description", ""),
                        bookId = o.optLong("bookId", 1L),
                        targetHadithIdsCsv = o.optString("targetHadithIdsCsv", ""),
                        dailyTargetCount = o.optInt("dailyTargetCount", 2),
                        activeWeekdaysCsv = o.optString("activeWeekdaysCsv", "1,2,3,4,5,6,7"),
                        startDateMillis = o.optLong("startDateMillis", System.currentTimeMillis()),
                        status = o.optString("status", "ACTIVE"),
                        reminderHour = if (o.has("reminderHour")) o.getInt("reminderHour") else null,
                        reminderMinute = if (o.has("reminderMinute")) o.getInt("reminderMinute") else null
                    )
                )
            }
        }

        root.optJSONArray("notes")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                userDb.annotationDao().insertNote(
                    HadithNoteEntity(
                        hadithId = o.getLong("hadithId"),
                        noteText = o.getString("noteText"),
                        tag = o.optString("tag", "فائدة"),
                        startOffset = if (o.has("startOffset")) o.getInt("startOffset") else null,
                        endOffset = if (o.has("endOffset")) o.getInt("endOffset") else null,
                        snippet = if (o.has("snippet")) o.getString("snippet") else null,
                        createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                    )
                )
            }
        }

        root.optJSONArray("highlights")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                userDb.annotationDao().insertHighlight(
                    HadithHighlightEntity(
                        hadithId = o.getLong("hadithId"),
                        startOffset = o.getInt("startOffset"),
                        endOffset = o.getInt("endOffset"),
                        colorHex = o.optString("colorHex", "#F4D98B"),
                        snippet = o.optString("snippet", ""),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
        }

        root.optJSONArray("vocabulary")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                userDb.annotationDao().insertVocabulary(
                    UserVocabularyEntity(
                        hadithId = o.getLong("hadithId"),
                        word = o.getString("word"),
                        meaning = o.getString("meaning"),
                        source = o.optString("source", ""),
                        note = o.optString("note", ""),
                        startOffset = o.getInt("startOffset"),
                        endOffset = o.getInt("endOffset"),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
        }

        root.optJSONArray("favoriteStatuses")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                userDb.favoritesDao().upsertStatus(
                    FavoriteStatusEntity(
                        hadithId = o.getLong("hadithId"),
                        isFavorite = o.optBoolean("isFavorite", false),
                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                    )
                )
            }
        }

        root.optJSONArray("favoriteFolders")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                userDb.favoritesDao().insertFolder(
                    FavoriteFolderEntity(
                        id = o.optLong("id", 0),
                        name = o.getString("name"),
                        description = o.optString("description", ""),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
        }

        root.optJSONArray("favoriteRefs")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                userDb.favoritesDao().addHadithToFolder(
                    FavoriteCrossRefEntity(
                        folderId = o.getLong("folderId"),
                        hadithId = o.getLong("hadithId"),
                        addedAt = o.optLong("addedAt", System.currentTimeMillis())
                    )
                )
            }
        }

        root.optJSONArray("customCollections")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                userDb.customCollectionDao().insertCollection(
                    CustomCollectionEntity(
                        id = o.optLong("id", 0),
                        name = o.getString("name"),
                        description = o.optString("description", ""),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
        }

        root.optJSONArray("customCollectionItems")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                userDb.customCollectionDao().insertItem(
                    CustomCollectionItemEntity(
                        collectionId = o.getLong("collectionId"),
                        hadithId = o.getLong("hadithId"),
                        addedAt = o.optLong("addedAt", System.currentTimeMillis())
                    )
                )
            }
        }

        summary
    }
}
