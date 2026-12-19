package com.example.data.repository

import com.example.data.local.user.CustomCollectionDao
import com.example.data.local.user.CustomCollectionEntity
import com.example.data.local.user.CustomCollectionItemEntity
import com.example.data.local.user.CustomHadithDao
import com.example.data.local.user.CustomHadithEntity
import com.example.data.local.user.FavoriteCrossRefEntity
import com.example.data.local.user.FavoriteFolderEntity
import com.example.data.local.user.FavoriteStatusEntity
import com.example.data.local.user.FavoritesDao
import com.example.domain.catalog.HadithCatalog
import com.example.domain.model.CustomCollection
import com.example.domain.model.CustomHadithDraft
import com.example.domain.model.FavoriteFolder
import com.example.domain.model.HadithEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

/**
 * Real Room-backed LibraryRepository persisting custom collections, custom/imported hadiths,
 * favorite statuses, and favorite folders permanently in user_data.db.
 */
class LibraryRepository(
    private val customCollectionDao: CustomCollectionDao,
    private val favoritesDao: FavoritesDao,
    private val customHadithDao: CustomHadithDao
) {

    fun observeCustomHadiths(): Flow<List<HadithEntry>> =
        customHadithDao.observeAll().map { list ->
            list.mapIndexed { idx, e ->
                HadithEntry(
                    conceptId = HadithCatalog.CUSTOM_HADITH_ID_OFFSET + e.id,
                    bookId = 99L,
                    chapterId = 99L,
                    chapterTitle = "مضاف يدويًا / مستورد",
                    numberInBook = idx + 1,
                    title = e.title,
                    textDisplay = e.textDisplay,
                    fullRawText = e.textDisplay,
                    narratorIntro = e.narratorIntro,
                    takhrij = e.takhrij.ifBlank { "مُضاف من المستخدم — يُنصح بمراجعة المصدر الأصلي" },
                    sourceName = e.sourceName.ifBlank { "مجموعة مخصصة" },
                    sourceDataset = "custom_user",
                    verificationStatus = "مُضاف من المستخدم",
                    dataWarning = null,
                    shortExcerpt = e.textDisplay.take(96),
                    isCustom = true
                )
            }
        }

    fun observeCustomCollections(): Flow<List<CustomCollection>> =
        combine(
            customCollectionDao.observeCollections(),
            customCollectionDao.observeAllItems()
        ) { collections, items ->
            val grouped = items.groupBy { it.collectionId }
            collections.map { c ->
                CustomCollection(
                    id = c.id,
                    name = c.name,
                    description = c.description,
                    hadithIds = grouped[c.id].orEmpty().map { it.hadithId },
                    createdAt = c.createdAt
                )
            }
        }

    suspend fun createCustomCollection(name: String, description: String): Long =
        customCollectionDao.insertCollection(
            CustomCollectionEntity(
                name = name.trim(),
                description = description.trim(),
                createdAt = System.currentTimeMillis()
            )
        )

    suspend fun createCollectionWithHadiths(
        name: String,
        description: String,
        existingHadithIds: List<Long>,
        newHadithDrafts: List<CustomHadithDraft>
    ): Long {
        val now = System.currentTimeMillis()
        val collectionId = customCollectionDao.insertCollection(
            CustomCollectionEntity(
                name = name.trim(),
                description = description.trim(),
                createdAt = now
            )
        )
        val combinedIds = LinkedHashSet<Long>(existingHadithIds)
        if (newHadithDrafts.isNotEmpty()) {
            val entities = newHadithDrafts.map { d ->
                CustomHadithEntity(
                    title = d.title.trim().ifBlank { d.textDisplay.take(36) },
                    textDisplay = d.textDisplay.trim(),
                    narratorIntro = d.narratorIntro.trim(),
                    takhrij = d.takhrij.trim(),
                    sourceName = d.sourceName.trim().ifBlank { "مجموعة مخصصة" },
                    createdAt = now
                )
            }
            val insertedRowIds = customHadithDao.insertAll(entities)
            insertedRowIds.forEach { rowId ->
                combinedIds.add(HadithCatalog.CUSTOM_HADITH_ID_OFFSET + rowId)
            }
        }
        combinedIds.forEach { hId ->
            customCollectionDao.insertItem(
                CustomCollectionItemEntity(
                    collectionId = collectionId,
                    hadithId = hId,
                    addedAt = now
                )
            )
        }
        return collectionId
    }

    suspend fun deleteCustomCollection(collectionId: Long) {
        customCollectionDao.deleteItemsForCollection(collectionId)
        customCollectionDao.deleteCollection(collectionId)
    }

    suspend fun addHadithToCollection(collectionId: Long, hadithId: Long) {
        customCollectionDao.insertItem(
            CustomCollectionItemEntity(
                collectionId = collectionId,
                hadithId = hadithId,
                addedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun removeHadithFromCollection(collectionId: Long, hadithId: Long) {
        customCollectionDao.removeItem(collectionId, hadithId)
    }

    fun observeFavoriteIds(): Flow<Set<Long>> =
        favoritesDao.observeFavorites().map { list -> list.map { it.hadithId }.toSet() }

    fun observeIsFavorite(hadithId: Long): Flow<Boolean> =
        favoritesDao.observeFavoriteStatus(hadithId).map { it?.isFavorite == true }

    suspend fun toggleFavorite(hadithId: Long, makeFavorite: Boolean) {
        favoritesDao.upsertStatus(
            FavoriteStatusEntity(
                hadithId = hadithId,
                isFavorite = makeFavorite,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    fun observeFavoriteFolders(): Flow<List<FavoriteFolder>> =
        combine(
            favoritesDao.observeFolders(),
            favoritesDao.observeAllCrossRefs()
        ) { folders, refs ->
            val grouped = refs.groupBy { it.folderId }
            folders.map { f ->
                FavoriteFolder(
                    id = f.id,
                    name = f.name,
                    description = f.description,
                    hadithCount = grouped[f.id].orEmpty().size,
                    createdAt = f.createdAt
                )
            }
        }

    fun observeFolderHadithIds(folderId: Long): Flow<List<Long>> =
        favoritesDao.observeFolderHadithIds(folderId)

    suspend fun createFavoriteFolder(name: String, description: String = ""): Long =
        favoritesDao.insertFolder(
            FavoriteFolderEntity(
                name = name.trim(),
                description = description.trim(),
                createdAt = System.currentTimeMillis()
            )
        )

    suspend fun deleteFavoriteFolder(folderId: Long) {
        favoritesDao.deleteCrossRefsForFolder(folderId)
        favoritesDao.deleteFolder(folderId)
    }

    suspend fun addHadithToFolder(folderId: Long, hadithId: Long) {
        favoritesDao.addHadithToFolder(
            FavoriteCrossRefEntity(
                folderId = folderId,
                hadithId = hadithId,
                addedAt = System.currentTimeMillis()
            )
        )
        toggleFavorite(hadithId, true)
    }

    suspend fun removeHadithFromFolder(folderId: Long, hadithId: Long) {
        favoritesDao.removeHadithFromFolder(folderId, hadithId)
    }
}
