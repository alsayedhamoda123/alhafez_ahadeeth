package com.example

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.BackupSummary
import com.example.domain.catalog.HadithCatalog
import com.example.domain.engine.Sm2Scheduler
import com.example.domain.model.AppSettings
import com.example.domain.model.BookInfo
import com.example.domain.model.ChapterInfo
import com.example.domain.model.CustomCollection
import com.example.domain.model.CustomHadithDraft
import com.example.domain.model.FavoriteFolder
import com.example.domain.model.HadithEntry
import com.example.domain.model.HadithFontWeight
import com.example.domain.model.HadithLineSpacing
import com.example.domain.model.HadithTextSize
import com.example.domain.model.HighlightSpan
import com.example.domain.model.HomeStats
import com.example.domain.model.MemorizationMode
import com.example.domain.model.MemorizationPlan
import com.example.domain.model.NoteEntry
import com.example.domain.model.PlanStatus
import com.example.domain.model.ReadingPosition
import com.example.domain.model.ReadyCollectionTemplate
import com.example.domain.model.ReadyPlanTemplate
import com.example.domain.model.ReminderSettings
import com.example.domain.model.ReviewQuality
import com.example.domain.model.SearchFilter
import com.example.domain.model.SearchResults
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserProgress
import com.example.domain.model.UserVocabEntry
import com.example.notifications.ReminderConstants
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

@OptIn(FlowPreview::class)
class MainViewModel(private val container: AppContainer) : ViewModel() {

    val contentReady: StateFlow<Boolean> = container.contentReady

    val settings: StateFlow<AppSettings> = container.settingsStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    val books: StateFlow<List<BookInfo>> = container.hadithRepository.observeBooks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val chapters: StateFlow<List<ChapterInfo>> = container.hadithRepository.observeChapters(1L)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val builtInHadiths: StateFlow<List<HadithEntry>> = container.hadithRepository.observeHadithsByBook(1L)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val customHadiths: StateFlow<List<HadithEntry>> = container.libraryRepository.observeCustomHadiths()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allHadiths: StateFlow<List<HadithEntry>> = combine(builtInHadiths, customHadiths) { builtIn, custom ->
        builtIn + custom
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val progressMap: StateFlow<Map<Long, UserProgress>> = container.userRepository.observeAllProgress()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val plans: StateFlow<List<MemorizationPlan>> = container.userRepository.observePlans()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val customCollections: StateFlow<List<CustomCollection>> = container.libraryRepository.observeCustomCollections()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val favoriteIds: StateFlow<Set<Long>> = container.libraryRepository.observeFavoriteIds()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    val favoriteFolders: StateFlow<List<FavoriteFolder>> = container.libraryRepository.observeFavoriteFolders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allNotes: StateFlow<List<NoteEntry>> = container.annotationRepository.observeAllNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allHighlights: StateFlow<List<HighlightSpan>> = container.annotationRepository.observeAllHighlights()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allVocabulary: StateFlow<List<UserVocabEntry>> = container.annotationRepository.observeAllVocabulary()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val latestPosition: StateFlow<ReadingPosition?> = container.userRepository.observeLatestPosition()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val reviewEvents = container.userRepository.observeReviewEvents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val homeStats: StateFlow<HomeStats> = combine(
        allHadiths,
        progressMap,
        reviewEvents,
        settings
    ) { hadiths, prog, events, appSettings ->
        container.userRepository.computeHomeStats(
            totalHadiths = hadiths.size,
            progressMap = prog,
            events = events,
            dailyTarget = appSettings.dailyTarget
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeStats())

    val dailyHadith: StateFlow<HadithEntry?> = allHadiths
        .combine(MutableStateFlow(Unit)) { list, _ ->
            if (list.isEmpty()) null
            else {
                val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
                list[(day - 1).coerceAtLeast(0) % list.size]
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // Search state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchFilter = MutableStateFlow(SearchFilter())
    val searchFilter: StateFlow<SearchFilter> = _searchFilter.asStateFlow()

    private val _searchResults = MutableStateFlow(SearchResults())
    val searchResults: StateFlow<SearchResults> = _searchResults.asStateFlow()

    val searchHistory: StateFlow<List<String>> = container.searchRepository.observeHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Backup confirmation state
    private val _pendingRestore = MutableStateFlow<Pair<String, BackupSummary>?>(null)
    val pendingRestore: StateFlow<Pair<String, BackupSummary>?> = _pendingRestore.asStateFlow()

    // One-shot snackbar feedback
    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                _searchQuery.debounce(180),
                _searchFilter,
                progressMap
            ) { q, f, p -> Triple(q, f, p) }
                .collect { (q, f, p) ->
                    if (q.isBlank()) {
                        _searchResults.value = SearchResults()
                    } else {
                        _searchResults.value = container.searchRepository.search(q, f, p)
                    }
                }
        }
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun clearMessage() {
        _snackbarMessage.value = null
    }

    // Per-hadith streams for Reader
    fun observeHighlights(hadithId: Long): Flow<List<HighlightSpan>> =
        container.annotationRepository.observeHighlights(hadithId)

    fun observeNotes(hadithId: Long): Flow<List<NoteEntry>> =
        container.annotationRepository.observeNotes(hadithId)

    fun observeVocab(hadithId: Long): Flow<List<UserVocabEntry>> =
        container.annotationRepository.observeVocabulary(hadithId)

    // Queues for recitation sessions
    fun buildDueReviewIds(): List<Long> {
        val now = System.currentTimeMillis()
        val ids = progressMap.value.values
            .filter { Sm2Scheduler.isDue(it, now) }
            .sortedBy { it.nextReviewDueAt ?: Long.MAX_VALUE }
            .map { it.hadithId }
        return ids
    }

    fun buildDailyWardIds(): List<Long> {
        val target = settings.value.dailyTarget.coerceAtLeast(1)
        val dueIds = buildDueReviewIds()
        if (dueIds.size >= target) return dueIds.take(target)

        val picked = dueIds.toMutableList()
        val activePlanIds = plans.value
            .filter { it.status == PlanStatus.ACTIVE }
            .flatMap { it.targetHadithIds }
            .distinct()

        val prog = progressMap.value
        val planNext = activePlanIds.filter { id ->
            id !in picked && (prog[id]?.state ?: com.example.domain.model.MemorizationState.NOT_STARTED) !=
                com.example.domain.model.MemorizationState.MEMORIZED
        }
        picked.addAll(planNext.take(target - picked.size))

        if (picked.size < target) {
            val fresh = allHadiths.value
                .map { it.conceptId }
                .filter { id ->
                    id !in picked && (prog[id]?.state ?: com.example.domain.model.MemorizationState.NOT_STARTED) !=
                        com.example.domain.model.MemorizationState.MEMORIZED
                }
            picked.addAll(fresh.take(target - picked.size))
        }

        if (picked.isEmpty()) {
            return allHadiths.value.take(target).map { it.conceptId }
        }
        return picked
    }

    // Search actions
    fun updateSearchQuery(q: String) {
        _searchQuery.value = q
    }

    fun submitSearchQuery(q: String) {
        _searchQuery.value = q
        viewModelScope.launch {
            container.searchRepository.recordQuery(q)
            _searchResults.value = container.searchRepository.search(q, _searchFilter.value, progressMap.value)
        }
    }

    fun updateSearchFilter(filter: SearchFilter) {
        _searchFilter.value = filter
    }

    fun clearSearchHistory() {
        viewModelScope.launch {
            container.searchRepository.clearHistory()
            showMessage("تم مسح سجل البحث")
        }
    }

    // Reading position & SM-2 reviews
    fun recordReadPosition(bookId: Long, conceptId: Long, numberInBook: Int) {
        viewModelScope.launch {
            container.userRepository.saveReadingPosition(bookId, conceptId, numberInBook)
        }
    }

    fun rateHadith(hadithId: Long, quality: ReviewQuality, mode: MemorizationMode): String {
        val now = System.currentTimeMillis()
        val current = progressMap.value[hadithId] ?: UserProgress(hadithId)
        val preview = Sm2Scheduler.schedule(current, quality, now)
        viewModelScope.launch {
            runCatching {
                container.userRepository.recordReview(hadithId, quality, mode, now)
                val updatedSettings = container.settingsStore.getSettings()
                ReminderConstants.scheduleAll(container.context, updatedSettings.reminders)
            }
        }
        return preview.dueLabelAr
    }

    // Plans
    fun createPlan(plan: MemorizationPlan) {
        viewModelScope.launch {
            container.userRepository.createPlan(plan)
            showMessage("تم اعتماد خطة «${plan.title}»")
        }
    }

    fun updatePlanStatus(planId: Long, status: PlanStatus) {
        viewModelScope.launch {
            container.userRepository.updatePlanStatus(planId, status)
            val label = if (status == PlanStatus.ACTIVE) "تم استئناف الخطة" else "تم إيقاف الخطة مؤقتًا"
            showMessage(label)
        }
    }

    fun deletePlan(planId: Long) {
        viewModelScope.launch {
            container.userRepository.deletePlan(planId)
            showMessage("تم حذف الخطة")
        }
    }

    // Favorites, folders & custom collections
    fun toggleFavorite(hadithId: Long, makeFavorite: Boolean) {
        viewModelScope.launch {
            container.libraryRepository.toggleFavorite(hadithId, makeFavorite)
            showMessage(if (makeFavorite) "أُضيف إلى المفضلة" else "أُزيل من المفضلة")
        }
    }

    fun createFavoriteFolder(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            container.libraryRepository.createFavoriteFolder(name)
            showMessage("تم إنشاء المجلد «${name.trim()}»")
        }
    }

    fun deleteFavoriteFolder(folderId: Long) {
        viewModelScope.launch {
            container.libraryRepository.deleteFavoriteFolder(folderId)
            showMessage("تم حذف المجلد")
        }
    }

    fun addHadithToFolder(folderId: Long, hadithId: Long) {
        viewModelScope.launch {
            container.libraryRepository.addHadithToFolder(folderId, hadithId)
            showMessage("حُفظ الحديث في المجلد")
        }
    }

    fun activateReadyPlan(template: ReadyPlanTemplate) {
        val numberToId = builtInHadiths.value.associate { it.numberInBook to it.conceptId }
        val ids = template.hadithNumbers.mapNotNull { numberToId[it] }
        if (ids.isEmpty()) {
            showMessage("جارٍ تجهيز الأحاديث، حاول مرة أخرى")
            return
        }
        createPlan(
            MemorizationPlan(
                title = template.title,
                description = template.subtitle,
                bookId = 1L,
                targetHadithIds = ids,
                dailyTargetCount = template.dailyTargetCount
            )
        )
    }

    fun activateReadyCollection(template: ReadyCollectionTemplate) {
        val numberToId = builtInHadiths.value.associate { it.numberInBook to it.conceptId }
        val ids = template.hadithNumbers.mapNotNull { numberToId[it] }
        if (ids.isEmpty()) {
            showMessage("جارٍ تجهيز الأحاديث، حاول مرة أخرى")
            return
        }
        createCollectionWithHadiths(
            name = template.name,
            desc = template.description,
            existingHadithIds = ids,
            newDrafts = emptyList()
        )
    }

    fun createCollectionWithHadiths(
        name: String,
        desc: String,
        existingHadithIds: List<Long>,
        newDrafts: List<CustomHadithDraft>
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            runCatching {
                container.libraryRepository.createCollectionWithHadiths(
                    name = name,
                    description = desc,
                    existingHadithIds = existingHadithIds,
                    newHadithDrafts = newDrafts
                )
            }.onSuccess {
                val total = existingHadithIds.size + newDrafts.size
                showMessage("تم إنشاء مجموعة «${name.trim()}» ($total أحاديث)")
            }.onFailure {
                showMessage("تعذّر حفظ المجموعة، حاول مرة أخرى")
            }
        }
    }

    fun createCustomCollection(name: String, desc: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            container.libraryRepository.createCustomCollection(name, desc)
            showMessage("تم إنشاء مجموعة «${name.trim()}»")
        }
    }

    fun deleteCustomCollection(collectionId: Long) {
        viewModelScope.launch {
            container.libraryRepository.deleteCustomCollection(collectionId)
            showMessage("تم حذف المجموعة")
        }
    }

    fun addHadithToCollection(collectionId: Long, hadithId: Long) {
        viewModelScope.launch {
            container.libraryRepository.addHadithToCollection(collectionId, hadithId)
            showMessage("أُضيف الحديث إلى المجموعة")
        }
    }

    // Highlights, Notes & Vocabulary
    fun addHighlight(hadithId: Long, start: Int, end: Int, colorHex: String, snippet: String) {
        viewModelScope.launch {
            container.annotationRepository.addHighlight(hadithId, start, end, colorHex, snippet)
            showMessage("تم حفظ التظليل")
        }
    }

    fun updateHighlightColor(id: Long, colorHex: String) {
        viewModelScope.launch {
            container.annotationRepository.updateHighlightColor(id, colorHex)
        }
    }

    fun deleteHighlight(id: Long) {
        viewModelScope.launch {
            container.annotationRepository.deleteHighlight(id)
            showMessage("تم حذف التظليل")
        }
    }

    fun addNote(hadithId: Long, text: String, tag: String, start: Int?, end: Int?, snippet: String?) {
        if (text.isBlank()) return
        viewModelScope.launch {
            container.annotationRepository.addNote(hadithId, text, tag, start, end, snippet)
            showMessage("تم حفظ الملاحظة")
        }
    }

    fun updateNote(note: NoteEntry, newText: String, newTag: String) {
        if (newText.isBlank()) return
        viewModelScope.launch {
            container.annotationRepository.updateNote(note, newText, newTag)
            showMessage("تم تحديث الملاحظة")
        }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch {
            container.annotationRepository.deleteNote(id)
            showMessage("تم حذف الملاحظة")
        }
    }

    fun addVocab(hadithId: Long, word: String, meaning: String, source: String, note: String, start: Int, end: Int) {
        if (word.isBlank() || meaning.isBlank()) return
        viewModelScope.launch {
            container.annotationRepository.addVocabulary(hadithId, word, meaning, source, note, start, end)
            showMessage("تم حفظ معنى «${word.trim()}»")
        }
    }

    fun updateVocab(entry: UserVocabEntry, meaning: String, source: String, note: String) {
        if (meaning.isBlank()) return
        viewModelScope.launch {
            container.annotationRepository.updateVocabulary(entry, meaning, source, note)
            showMessage("تم تحديث المفردة")
        }
    }

    fun deleteVocab(id: Long) {
        viewModelScope.launch {
            container.annotationRepository.deleteVocabulary(id)
            showMessage("تم حذف المفردة")
        }
    }

    // Settings & Smart Notifications
    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { container.settingsStore.setThemeMode(mode) }
    }

    fun setTextSize(size: HadithTextSize) {
        viewModelScope.launch { container.settingsStore.setTextSize(size) }
    }

    fun setFontWeight(weight: HadithFontWeight) {
        viewModelScope.launch { container.settingsStore.setFontWeight(weight) }
    }

    fun setLineSpacing(spacing: HadithLineSpacing) {
        viewModelScope.launch { container.settingsStore.setLineSpacing(spacing) }
    }

    fun setShowDiacritics(show: Boolean) {
        viewModelScope.launch { container.settingsStore.setShowDiacritics(show) }
    }

    fun setDailyTarget(target: Int) {
        viewModelScope.launch { container.settingsStore.setDailyTarget(target) }
    }

    fun updateReminders(reminders: ReminderSettings) {
        viewModelScope.launch {
            runCatching {
                container.settingsStore.updateReminders(reminders)
                ReminderConstants.scheduleAll(container.context, reminders)
            }
        }
    }

    // Local Backup / Restore via SAF
    suspend fun buildBackupJson(): Pair<String, BackupSummary> =
        container.backupRepository.exportJson()

    fun inspectBackupJson(json: String) {
        val result = container.backupRepository.inspectBackup(json)
        result.onSuccess { summary ->
            _pendingRestore.value = json to summary
        }.onFailure { err ->
            showMessage(err.message ?: "تعذّرت قراءة ملف النسخة الاحتياطية")
        }
    }

    fun dismissPendingRestore() {
        _pendingRestore.value = null
    }

    fun confirmRestore() {
        val payload = _pendingRestore.value ?: return
        _pendingRestore.value = null
        viewModelScope.launch {
            container.backupRepository.restoreFromJson(payload.first)
                .onSuccess { s ->
                    showMessage("تمت الاستعادة بنجاح: ${s.progressCount} تقدّم، ${s.noteCount} ملاحظات")
                }
                .onFailure { err ->
                    showMessage(err.message ?: "تعذّرت استعادة النسخة الاحتياطية")
                }
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(container) as T
        }
    }
}
