package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.catalog.HadithCatalog
import com.example.domain.model.PlanStatus
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserProgress
import com.example.notifications.ReminderConstants
import com.example.ui.components.toArabicDigits
import com.example.ui.screens.CreatePlanDialog
import com.example.ui.screens.HadithListScreen
import com.example.ui.screens.HadithReaderScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.MemorizationHubScreen
import com.example.ui.screens.MemorizationSessionScreen
import com.example.ui.screens.MyLibraryScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AlHafezTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class AppTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("الرئيسية", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    BOOKS("الكتب", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, "nav_books"),
    MEMORIZE("الحفظ", Icons.Rounded.Timer, Icons.Outlined.Timer, "nav_memorize"),
    MY_LIBRARY("مكتبتي", Icons.Rounded.Bookmark, Icons.Outlined.BookmarkBorder, "nav_my_library"),
    SETTINGS("الإعدادات", Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
}

private sealed interface AppRoute {
    data class TabRoot(val tab: AppTab) : AppRoute
    data class HadithList(
        val bookId: Long? = null,
        val collectionId: Long? = null,
        val readyTemplateId: String? = null
    ) : AppRoute
    data class Reader(val hadithId: Long, val scopeIds: List<Long>? = null) : AppRoute
    data class Session(val hadithIds: List<Long>) : AppRoute
    data object Search : AppRoute
}

private data class NotificationDeepLink(
    val target: String,
    val hadithId: Long?,
    val nonce: Long = System.currentTimeMillis()
)

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels {
        MainViewModel.Factory((application as AlHafezApp).container)
    }

    private val pendingDeepLink = MutableStateFlow<NotificationDeepLink?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        captureDeepLink(intent)

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDark = when (settings.themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> systemDark
            }

            LaunchedEffect(isDark) {
                val bgColor = if (isDark) Color(0xFF0C1412).toArgb() else Color(0xFFF4F6F3).toArgb()
                val navColor = if (isDark) Color(0xFF141F1C).toArgb() else Color(0xFFFFFFFF).toArgb()
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) SystemBarStyle.dark(bgColor) else SystemBarStyle.light(bgColor, bgColor),
                    navigationBarStyle = if (isDark) SystemBarStyle.dark(navColor) else SystemBarStyle.light(navColor, navColor)
                )
            }

            AlHafezTheme(themeMode = settings.themeMode) {
                val deepLink by pendingDeepLink.collectAsStateWithLifecycle()
                AlHafezRoot(
                    viewModel = viewModel,
                    deepLink = deepLink,
                    onConsumeDeepLink = { pendingDeepLink.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        captureDeepLink(intent)
    }

    private fun captureDeepLink(intent: Intent?) {
        val target = intent?.getStringExtra(ReminderConstants.EXTRA_NAV_TARGET) ?: return
        val hadithId = if (intent.hasExtra(ReminderConstants.EXTRA_HADITH_ID)) {
            intent.getLongExtra(ReminderConstants.EXTRA_HADITH_ID, -1L).takeIf { it > 0L }
        } else null
        pendingDeepLink.value = NotificationDeepLink(target = target, hadithId = hadithId)
        intent.removeExtra(ReminderConstants.EXTRA_NAV_TARGET)
        intent.removeExtra(ReminderConstants.EXTRA_HADITH_ID)
    }
}

@Composable
private fun AlHafezRoot(
    viewModel: MainViewModel,
    deepLink: NotificationDeepLink?,
    onConsumeDeepLink: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val contentReady by viewModel.contentReady.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val books by viewModel.books.collectAsStateWithLifecycle()
    val chapters by viewModel.chapters.collectAsStateWithLifecycle()
    val builtInHadiths by viewModel.builtInHadiths.collectAsStateWithLifecycle()
    val allHadiths by viewModel.allHadiths.collectAsStateWithLifecycle()
    val progressMap by viewModel.progressMap.collectAsStateWithLifecycle()
    val plans by viewModel.plans.collectAsStateWithLifecycle()
    val customCollections by viewModel.customCollections.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val favoriteFolders by viewModel.favoriteFolders.collectAsStateWithLifecycle()
    val allNotes by viewModel.allNotes.collectAsStateWithLifecycle()
    val allHighlights by viewModel.allHighlights.collectAsStateWithLifecycle()
    val allVocabulary by viewModel.allVocabulary.collectAsStateWithLifecycle()
    val latestPosition by viewModel.latestPosition.collectAsStateWithLifecycle()
    val homeStats by viewModel.homeStats.collectAsStateWithLifecycle()
    val dailyHadith by viewModel.dailyHadith.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchFilter by viewModel.searchFilter.collectAsStateWithLifecycle()
    val searchHistory by viewModel.searchHistory.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()

    val pendingRestore by viewModel.pendingRestore.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val backStack = remember { mutableStateListOf<AppRoute>(AppRoute.TabRoot(AppTab.HOME)) }
    val currentRoute = backStack.lastOrNull() ?: AppRoute.TabRoot(AppTab.HOME)
    var showQuickPlanSheet by remember { mutableStateOf(false) }

    fun navigate(route: AppRoute) {
        if (backStack.lastOrNull() != route) backStack.add(route)
    }

    fun switchTab(tab: AppTab) {
        backStack.clear()
        backStack.add(AppRoute.TabRoot(tab))
    }

    fun popBack() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
        else backStack[0] = AppRoute.TabRoot(AppTab.HOME)
    }

    BackHandler(enabled = backStack.size > 1 || (currentRoute is AppRoute.TabRoot && currentRoute.tab != AppTab.HOME)) {
        if (backStack.size > 1) popBack() else switchTab(AppTab.HOME)
    }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearMessage()
    }

    LaunchedEffect(deepLink, contentReady, builtInHadiths.size) {
        val link = deepLink ?: return@LaunchedEffect
        if (!contentReady || builtInHadiths.isEmpty()) return@LaunchedEffect
        when (link.target) {
            ReminderConstants.TARGET_HADITH -> {
                val id = link.hadithId ?: builtInHadiths.first().conceptId
                navigate(AppRoute.Reader(id, builtInHadiths.map { it.conceptId }))
            }
            ReminderConstants.TARGET_REVIEW -> {
                val due = viewModel.buildDueReviewIds()
                if (due.isNotEmpty()) navigate(AppRoute.Session(due)) else switchTab(AppTab.MEMORIZE)
            }
            ReminderConstants.TARGET_WARD -> {
                val ward = viewModel.buildDailyWardIds()
                if (ward.isNotEmpty()) navigate(AppRoute.Session(ward)) else switchTab(AppTab.MEMORIZE)
            }
        }
        onConsumeDeepLink()
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                val (json, summary) = viewModel.buildBackupJson()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("تعذّر فتح مسار الحفظ")
                }
                summary
            }.onSuccess { s ->
                viewModel.showMessage(
                    "تم تصدير النسخة (${toArabicDigits(s.progressCount)} تقدّم، ${toArabicDigits(s.noteCount)} ملاحظات)"
                )
            }.onFailure { err ->
                viewModel.showMessage(err.message ?: "تعذّر تصدير النسخة الاحتياطية")
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        input.bufferedReader(Charsets.UTF_8).readText()
                    } ?: error("تعذّر قراءة الملف المختار")
                }
            }.onSuccess { json ->
                viewModel.inspectBackupJson(json)
            }.onFailure { err ->
                viewModel.showMessage(err.message ?: "تعذّرت قراءة ملف النسخة الاحتياطية")
            }
        }
    }

    if (!contentReady) {
        LoadingSplash()
        return
    }

    val cs = MaterialTheme.colorScheme
    val isRootTab = currentRoute is AppRoute.TabRoot

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        containerColor = cs.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (isRootTab) {
                val activeTab = (currentRoute as AppRoute.TabRoot).tab
                Surface(
                    color = cs.surface,
                    shadowElevation = 6.dp,
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    NavigationBar(
                        containerColor = Color.Transparent,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets(0, 0, 0, 0),
                        modifier = Modifier.navigationBarsPadding()
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { switchTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                        modifier = Modifier.size(23.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = cs.primary,
                                    selectedTextColor = cs.primary,
                                    indicatorColor = cs.primaryContainer,
                                    unselectedIconColor = cs.onSurfaceVariant,
                                    unselectedTextColor = cs.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = currentRoute,
            transitionSpec = {
                (fadeIn(animationSpec = tween(190)) + slideInVertically(animationSpec = tween(190)) { it / 28 })
                    .togetherWith(fadeOut(animationSpec = tween(140)))
            },
            label = "route_transition",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) { route ->
            when (route) {
                is AppRoute.TabRoot -> when (route.tab) {
                    AppTab.HOME -> {
                        val continueHadith = remember(allHadiths, latestPosition) {
                            val lastId = latestPosition?.lastConceptId
                            allHadiths.firstOrNull { it.conceptId == lastId } ?: builtInHadiths.firstOrNull()
                        }
                        HomeScreen(
                            stats = homeStats,
                            continueHadith = continueHadith,
                            dailyHadith = dailyHadith,
                            fontWeight = settings.fontWeight,
                            onOpenSearch = { navigate(AppRoute.Search) },
                            onContinueReading = { id ->
                                navigate(AppRoute.Reader(id, builtInHadiths.map { it.conceptId }))
                            },
                            onStartWard = {
                                val wardIds = viewModel.buildDailyWardIds()
                                if (wardIds.isNotEmpty()) navigate(AppRoute.Session(wardIds))
                                else viewModel.showMessage("لا توجد أحاديث جاهزة للورد الآن")
                            },
                            onStartReview = {
                                val dueIds = viewModel.buildDueReviewIds()
                                if (dueIds.isNotEmpty()) navigate(AppRoute.Session(dueIds))
                                else viewModel.showMessage("لا توجد مراجعات مستحقة حاليًا")
                            },
                            onOpenBook = { bookId ->
                                navigate(AppRoute.HadithList(bookId = bookId))
                            }
                        )
                    }

                    AppTab.BOOKS -> {
                        LibraryScreen(
                            books = books,
                            builtInHadiths = builtInHadiths,
                            progressMap = progressMap,
                            onOpenBook = { bookId -> navigate(AppRoute.HadithList(bookId = bookId)) },
                            onCreatePlanFromBook = { showQuickPlanSheet = true },
                            onShowMessage = viewModel::showMessage
                        )
                    }

                    AppTab.MEMORIZE -> {
                        MemorizationHubScreen(
                            stats = homeStats,
                            plans = plans,
                            builtInHadiths = builtInHadiths,
                            allHadiths = allHadiths,
                            customCollections = customCollections,
                            progressMap = progressMap,
                            onStartSession = { ids ->
                                if (ids.isNotEmpty()) navigate(AppRoute.Session(ids))
                                else viewModel.showMessage("اختر أحاديث لبدء جلسة التسميع")
                            },
                            onStartDueReview = {
                                val due = viewModel.buildDueReviewIds()
                                if (due.isNotEmpty()) navigate(AppRoute.Session(due))
                                else viewModel.showMessage("لا توجد مراجعات مستحقة حاليًا")
                            },
                            onCreatePlan = viewModel::createPlan,
                            onActivateReadyPlan = viewModel::activateReadyPlan,
                            onTogglePlanStatus = viewModel::updatePlanStatus,
                            onDeletePlan = viewModel::deletePlan,
                            onOpenHadith = { id ->
                                navigate(AppRoute.Reader(id, allHadiths.map { it.conceptId }))
                            }
                        )
                    }

                    AppTab.MY_LIBRARY -> {
                        MyLibraryScreen(
                            builtInHadiths = builtInHadiths,
                            allHadiths = allHadiths,
                            favoriteIds = favoriteIds,
                            folders = favoriteFolders,
                            customCollections = customCollections,
                            notes = allNotes,
                            highlights = allHighlights,
                            vocabulary = allVocabulary,
                            onOpenHadith = { id ->
                                navigate(AppRoute.Reader(id, allHadiths.map { it.conceptId }))
                            },
                            onOpenCollection = { colId -> navigate(AppRoute.HadithList(collectionId = colId)) },
                            onOpenReadyCollection = { tpl -> navigate(AppRoute.HadithList(readyTemplateId = tpl.id)) },
                            onActivateReadyCollection = viewModel::activateReadyCollection,
                            onCreateCollectionWithHadiths = viewModel::createCollectionWithHadiths,
                            onDeleteCollection = viewModel::deleteCustomCollection,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onCreateFolder = viewModel::createFavoriteFolder,
                            onDeleteFolder = viewModel::deleteFavoriteFolder,
                            onAddNote = { hadithId, text, tag ->
                                viewModel.addNote(hadithId, text, tag, null, null, null)
                            },
                            onDeleteNote = viewModel::deleteNote,
                            onDeleteHighlight = viewModel::deleteHighlight,
                            onDeleteVocab = viewModel::deleteVocab,
                            onShowMessage = viewModel::showMessage
                        )
                    }

                    AppTab.SETTINGS -> {
                        SettingsScreen(
                            settings = settings,
                            onSetThemeMode = viewModel::setThemeMode,
                            onSetTextSize = viewModel::setTextSize,
                            onSetFontWeight = viewModel::setFontWeight,
                            onSetLineSpacing = viewModel::setLineSpacing,
                            onSetShowDiacritics = viewModel::setShowDiacritics,
                            onSetDailyTarget = viewModel::setDailyTarget,
                            onUpdateReminders = viewModel::updateReminders,
                            onExportBackup = {
                                runCatching {
                                    val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                                    exportLauncher.launch("AlHafez_Backup_$stamp.json")
                                }.onFailure {
                                    viewModel.showMessage("تعذّر فتح مدير الملفات لتصدير النسخة")
                                }
                            },
                            onRestoreBackup = {
                                runCatching {
                                    importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                }.onFailure {
                                    viewModel.showMessage("تعذّر فتح مدير الملفات لاختيار النسخة")
                                }
                            },
                            onShowMessage = viewModel::showMessage
                        )
                    }
                }

                is AppRoute.HadithList -> {
                    val collection = route.collectionId?.let { cid -> customCollections.firstOrNull { it.id == cid } }
                    val readyTpl = route.readyTemplateId?.let { rid -> HadithCatalog.readyCollections.firstOrNull { it.id == rid } }
                    val book = books.firstOrNull { it.id == (route.bookId ?: 1L) }

                    val displayedHadiths = remember(allHadiths, builtInHadiths, collection, readyTpl) {
                        when {
                            collection != null -> {
                                val idSet = collection.hadithIds.toSet()
                                allHadiths.filter { it.conceptId in idSet }
                            }
                            readyTpl != null -> {
                                val numSet = readyTpl.hadithNumbers.toSet()
                                builtInHadiths.filter { it.numberInBook in numSet }
                            }
                            else -> builtInHadiths
                        }
                    }

                    HadithListScreen(
                        title = collection?.name ?: readyTpl?.name ?: book?.title ?: "الأربعون النووية",
                        subtitle = collection?.description?.ifBlank { "${toArabicDigits(displayedHadiths.size)} أحاديث في المجموعة" }
                            ?: readyTpl?.description
                            ?: "${toArabicDigits(displayedHadiths.size)} حديثًا بالخط العثماني",
                        chapters = if (collection != null || readyTpl != null) emptyList() else chapters,
                        hadiths = displayedHadiths,
                        progressMap = progressMap,
                        favoriteIds = favoriteIds,
                        fontWeight = settings.fontWeight,
                        onBack = { popBack() },
                        onOpenHadith = { id ->
                            navigate(AppRoute.Reader(id, displayedHadiths.map { it.conceptId }))
                        },
                        onToggleFavorite = viewModel::toggleFavorite,
                        onCreatePlan = if (collection == null && readyTpl == null) {
                            { showQuickPlanSheet = true }
                        } else null
                    )
                }

                is AppRoute.Reader -> {
                    val hadith = remember(allHadiths, route.hadithId) {
                        allHadiths.firstOrNull { it.conceptId == route.hadithId }
                    }
                    if (hadith == null) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("تعذّر العثور على هذا الحديث في المحتوى الحالي")
                                Spacer(Modifier.height(8.dp))
                                TextButton(onClick = { popBack() }) { Text("العودة") }
                            }
                        }
                    } else {
                        val scopeIds = route.scopeIds?.takeIf { it.isNotEmpty() } ?: allHadiths.map { it.conceptId }
                        val idx = scopeIds.indexOf(hadith.conceptId)
                        val hasPrev = idx > 0
                        val hasNext = idx >= 0 && idx < scopeIds.lastIndex

                        val highlights by remember(hadith.conceptId) {
                            viewModel.observeHighlights(hadith.conceptId)
                        }.collectAsStateWithLifecycle(initialValue = emptyList())
                        val notes by remember(hadith.conceptId) {
                            viewModel.observeNotes(hadith.conceptId)
                        }.collectAsStateWithLifecycle(initialValue = emptyList())
                        val vocabList by remember(hadith.conceptId) {
                            viewModel.observeVocab(hadith.conceptId)
                        }.collectAsStateWithLifecycle(initialValue = emptyList())

                        val activePlanTitle = remember(plans, hadith.conceptId) {
                            plans.firstOrNull { it.status == PlanStatus.ACTIVE && hadith.conceptId in it.targetHadithIds }?.title
                        }

                        HadithReaderScreen(
                            hadith = hadith,
                            progress = progressMap[hadith.conceptId] ?: UserProgress(hadith.conceptId),
                            isFavorite = hadith.conceptId in favoriteIds,
                            settings = settings,
                            highlights = highlights,
                            notes = notes,
                            vocabList = vocabList,
                            activePlanTitle = activePlanTitle,
                            favoriteFolders = favoriteFolders,
                            customCollections = customCollections,
                            hasPrevious = hasPrev,
                            hasNext = hasNext,
                            onBack = { popBack() },
                            onPrevious = {
                                if (hasPrev) backStack[backStack.lastIndex] = AppRoute.Reader(scopeIds[idx - 1], scopeIds)
                            },
                            onNext = {
                                if (hasNext) backStack[backStack.lastIndex] = AppRoute.Reader(scopeIds[idx + 1], scopeIds)
                            },
                            onStartRecitation = { navigate(AppRoute.Session(listOf(hadith.conceptId))) },
                            onToggleFavorite = { fav -> viewModel.toggleFavorite(hadith.conceptId, fav) },
                            onAddHighlight = { s, e, hex, snippet ->
                                viewModel.addHighlight(hadith.conceptId, s, e, hex, snippet)
                            },
                            onUpdateHighlightColor = viewModel::updateHighlightColor,
                            onDeleteHighlight = viewModel::deleteHighlight,
                            onAddNote = { text, tag, s, e, snippet ->
                                viewModel.addNote(hadith.conceptId, text, tag, s, e, snippet)
                            },
                            onUpdateNote = viewModel::updateNote,
                            onDeleteNote = viewModel::deleteNote,
                            onAddVocab = { word, meaning, src, note, s, e ->
                                viewModel.addVocab(hadith.conceptId, word, meaning, src, note, s, e)
                            },
                            onUpdateVocab = viewModel::updateVocab,
                            onDeleteVocab = viewModel::deleteVocab,
                            onAddToFolder = { folderId -> viewModel.addHadithToFolder(folderId, hadith.conceptId) },
                            onAddToCollection = { colId -> viewModel.addHadithToCollection(colId, hadith.conceptId) },
                            onSetShowDiacritics = viewModel::setShowDiacritics,
                            onSetTextSize = viewModel::setTextSize,
                            onSetFontWeight = viewModel::setFontWeight,
                            onRecordReadPosition = {
                                viewModel.recordReadPosition(hadith.bookId, hadith.conceptId, hadith.numberInBook)
                            },
                            onShowMessage = viewModel::showMessage
                        )
                    }
                }

                is AppRoute.Session -> {
                    val queue = remember(allHadiths, route.hadithIds) {
                        val map = allHadiths.associateBy { it.conceptId }
                        route.hadithIds.mapNotNull { map[it] }
                    }
                    MemorizationSessionScreen(
                        hadiths = queue,
                        progressMap = progressMap,
                        showDiacritics = settings.showDiacritics,
                        fontWeight = settings.fontWeight,
                        onBack = { popBack() },
                        onRateHadith = { id, quality, mode -> viewModel.rateHadith(id, quality, mode) }
                    )
                }

                AppRoute.Search -> {
                    SearchScreen(
                        query = searchQuery,
                        filter = searchFilter,
                        history = searchHistory,
                        results = searchResults,
                        progressMap = progressMap,
                        onQueryChange = viewModel::updateSearchQuery,
                        onSubmitQuery = viewModel::submitSearchQuery,
                        onUpdateFilter = viewModel::updateSearchFilter,
                        onClearHistory = viewModel::clearSearchHistory,
                        onOpenHadith = { id ->
                            navigate(AppRoute.Reader(id, allHadiths.map { it.conceptId }))
                        },
                        onBack = { popBack() }
                    )
                }
            }
        }
    }

    if (showQuickPlanSheet && builtInHadiths.isNotEmpty()) {
        CreatePlanDialog(
            allHadiths = builtInHadiths,
            customCollections = customCollections,
            onDismiss = { showQuickPlanSheet = false },
            onConfirm = { plan ->
                viewModel.createPlan(plan)
                showQuickPlanSheet = false
                switchTab(AppTab.MEMORIZE)
            }
        )
    }

    pendingRestore?.let { (_, summary) ->
        AlertDialog(
            onDismissRequest = viewModel::dismissPendingRestore,
            containerColor = cs.surface,
            shape = RoundedCornerShape(26.dp),
            title = { Text("تأكيد استعادة النسخة الاحتياطية") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "سيتم استبدال بيانات المستخدم الحالية بالنسخة التالية:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text("• سجلات الحفظ والمراجعة: ${toArabicDigits(summary.progressCount)}")
                    Text("• خطط الحفظ: ${toArabicDigits(summary.planCount)}")
                    Text("• الملاحظات: ${toArabicDigits(summary.noteCount)}")
                    Text("• التظليلات: ${toArabicDigits(summary.highlightCount)}")
                    Text("• مفرداتي: ${toArabicDigits(summary.vocabCount)}")
                    Text("• المجموعات المخصصة: ${toArabicDigits(summary.collectionCount)}")
                    Text("• الأحاديث المفضلة: ${toArabicDigits(summary.favoriteCount)}")
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::confirmRestore) {
                    Text("استعادة الآن", color = cs.primary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissPendingRestore) {
                    Text("إلغاء")
                }
            }
        )
    }
}

@Composable
private fun LoadingSplash() {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = cs.primary,
                modifier = Modifier.size(76.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.AutoStories,
                        contentDescription = null,
                        tint = Color(0xFFF5D388),
                        modifier = Modifier.size(38.dp)
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = "الحافظ في الأحاديث",
                style = MaterialTheme.typography.headlineMedium,
                color = cs.primary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "جارٍ تجهيز المكتبة المحلية دون اتصال…",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant
            )
            Spacer(Modifier.height(20.dp))
            CircularProgressIndicator(color = cs.primary, strokeWidth = 3.dp, modifier = Modifier.size(28.dp))
        }
    }
}
