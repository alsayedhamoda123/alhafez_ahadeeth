package com.example

import android.app.Application
import android.content.Context
import com.example.data.local.content.ContentDatabase
import com.example.data.local.content.ContentDatabaseSeeder
import com.example.data.local.preferences.SettingsDataStore
import com.example.data.local.user.UserDatabase
import com.example.data.repository.AnnotationRepository
import com.example.data.repository.BackupRepository
import com.example.data.repository.HadithRepository
import com.example.data.repository.LibraryRepository
import com.example.data.repository.SearchRepository
import com.example.data.repository.UserRepository
import com.example.notifications.ReminderConstants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Clean constructor-injected application dependency container (zero heavy DI overhead, zero Fakes).
 */
class AppContainer(val context: Context) {
    val contentDb: ContentDatabase = ContentDatabase.getInstance(context)
    val userDb: UserDatabase = UserDatabase.getInstance(context)
    val settingsStore: SettingsDataStore = SettingsDataStore(context)

    val hadithRepository = HadithRepository(contentDb.readDao())
    val userRepository = UserRepository(
        progressDao = userDb.progressDao(),
        planDao = userDb.planDao(),
        readingPositionDao = userDb.readingPositionDao(),
        reviewEventDao = userDb.reviewEventDao(),
        settingsDataStore = settingsStore
    )
    val libraryRepository = LibraryRepository(
        customCollectionDao = userDb.customCollectionDao(),
        favoritesDao = userDb.favoritesDao(),
        customHadithDao = userDb.customHadithDao()
    )
    val annotationRepository = AnnotationRepository(userDb.annotationDao())
    val searchRepository = SearchRepository(
        hadithRepository = hadithRepository,
        annotationDao = userDb.annotationDao(),
        searchHistoryDao = userDb.searchHistoryDao()
    )
    val backupRepository = BackupRepository(userDb)

    private val _contentReady = MutableStateFlow(false)
    val contentReady: StateFlow<Boolean> = _contentReady.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun initialize() {
        ReminderConstants.ensureChannels(context)
        scope.launch {
            runCatching {
                ContentDatabaseSeeder.ensureSeeded(context, contentDb)
                settingsStore.markAppOpened()
                val settings = settingsStore.getSettings()
                ReminderConstants.scheduleAll(context, settings.reminders)
            }
            _contentReady.value = true
        }
    }
}

class AlHafezApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.initialize()
    }
}
