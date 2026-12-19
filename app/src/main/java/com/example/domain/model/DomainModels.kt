package com.example.domain.model

enum class MemorizationState(val labelAr: String) {
    NOT_STARTED("جديد"),
    LEARNING("قيد الحفظ"),
    REVIEWING("مراجعة"),
    MEMORIZED("محفوظ"),
    DEFERRED("مؤجل")
}

enum class ReviewQuality(val labelAr: String, val subtitleAr: String, val score: Int) {
    AGAIN("لم أتذكر", "أعدها الآن", 1),
    HARD("صعب", "مراجعة قريبة", 3),
    GOOD("جيد", "موعد طبيعي", 4),
    EASY("متقن", "تباعد أطول", 5)
}

enum class MemorizationMode(val labelAr: String) {
    HIDE_REVEAL("إخفاء كامل"),
    WORD_BY_WORD("كلمة بكلمة"),
    CLOZE("إكمال الفراغات"),
    FIRST_WORDS("أوائل الجمل")
}

enum class ThemeMode(val labelAr: String) {
    LIGHT("فاتح"),
    DARK("ليلي"),
    SYSTEM("النظام")
}

enum class HadithTextSize(val labelAr: String, val sp: Int, val lineMultiplier: Float) {
    SMALL("هادئ", 23, 1.90f),
    MEDIUM("مريح", 29, 2.00f),
    LARGE("كبير", 35, 2.10f)
}

enum class HadithFontWeight(val labelAr: String, val weightInt: Int) {
    REGULAR("عادي", 400),
    MEDIUM("متوسط", 500),
    SEMIBOLD("شبه عريض", 600),
    BOLD("عريض", 700)
}

enum class HadithLineSpacing(val labelAr: String, val extraMultiplier: Float) {
    COMPACT("متقارب", 0.92f),
    COMFORTABLE("مريح", 1.0f),
    SPACIOUS("واسع", 1.15f)
}

enum class PlanStatus(val labelAr: String) {
    ACTIVE("نشطة"),
    PAUSED("متوقفة"),
    COMPLETED("مكتملة")
}

data class BookInfo(
    val id: Long,
    val collectionCode: String,
    val title: String,
    val author: String,
    val description: String,
    val hadithCount: Int,
    val sourceAttribution: String,
    val licenseNote: String,
    val releaseVersion: String
)

data class FamousBook(
    val id: String,
    val title: String,
    val author: String,
    val shortSummary: String,
    val approxHadithCount: String,
    val volumesLabel: String,
    val coverColorHex: Long,
    val accentHex: Long,
    val isBuiltIn: Boolean = false,
    val builtInBookId: Long? = null,
    val pdfUrl: String,
    val noorBookUrl: String = "",
    val coverImageUrl: String = "",
    val whatsappLabel: String = "شراء واتساب"
)

data class BookBundleOffer(
    val id: String,
    val title: String,
    val subtitle: String,
    val includedBooks: List<String>,
    val volumesSummary: String,
    val discountBadge: String,
    val highlightTag: String,
    val coverColorHex: Long,
    val accentHex: Long
)

data class ReadyPlanTemplate(
    val id: String,
    val title: String,
    val subtitle: String,
    val hadithNumbers: List<Int>,
    val dailyTargetCount: Int,
    val badgeLabel: String
)

data class ReadyCollectionTemplate(
    val id: String,
    val name: String,
    val description: String,
    val hadithNumbers: List<Int>,
    val accentColorHex: Long
)

data class CustomHadithDraft(
    val title: String,
    val textDisplay: String,
    val narratorIntro: String = "",
    val takhrij: String = "",
    val sourceName: String = "مجموعة مخصصة"
)

data class ChapterInfo(
    val id: Long,
    val bookId: Long,
    val number: Int,
    val title: String,
    val hadithCount: Int
)

data class HadithEntry(
    val conceptId: Long,
    val bookId: Long,
    val chapterId: Long,
    val chapterTitle: String,
    val numberInBook: Int,
    val title: String,
    val textDisplay: String,
    val fullRawText: String,
    val narratorIntro: String,
    val takhrij: String,
    val sourceName: String,
    val sourceDataset: String,
    val verificationStatus: String,
    val dataWarning: String?,
    val shortExcerpt: String,
    val isCustom: Boolean = false
)

data class UserProgress(
    val hadithId: Long,
    val state: MemorizationState = MemorizationState.NOT_STARTED,
    val masteryLevel: Int = 0,
    val easeFactor: Double = 2.5,
    val intervalDays: Int = 0,
    val repetitions: Int = 0,
    val lapses: Int = 0,
    val lastReviewedAt: Long? = null,
    val nextReviewDueAt: Long? = null,
    val reviewCount: Int = 0,
    val consecutiveCorrect: Int = 0
)

data class MemorizationPlan(
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val bookId: Long = 1L,
    val targetHadithIds: List<Long>,
    val dailyTargetCount: Int = 2,
    val activeWeekdays: Set<Int> = setOf(1, 2, 3, 4, 5, 6, 7),
    val startDateMillis: Long = System.currentTimeMillis(),
    val status: PlanStatus = PlanStatus.ACTIVE,
    val reminderHour: Int? = null,
    val reminderMinute: Int? = null
)

data class HighlightSpan(
    val id: Long = 0,
    val hadithId: Long,
    val startOffset: Int,
    val endOffset: Int,
    val colorHex: String,
    val snippet: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class NoteEntry(
    val id: Long = 0,
    val hadithId: Long,
    val noteText: String,
    val tag: String = "فائدة",
    val startOffset: Int? = null,
    val endOffset: Int? = null,
    val snippet: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class UserVocabEntry(
    val id: Long = 0,
    val hadithId: Long,
    val word: String,
    val meaning: String,
    val source: String = "",
    val note: String = "",
    val startOffset: Int,
    val endOffset: Int,
    val createdAt: Long = System.currentTimeMillis()
)

data class FavoriteFolder(
    val id: Long = 0,
    val name: String,
    val description: String = "",
    val hadithCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

data class CustomCollection(
    val id: Long = 0,
    val name: String,
    val description: String = "",
    val hadithIds: List<Long> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)

data class ReadingPosition(
    val bookId: Long,
    val lastConceptId: Long,
    val lastHadithNumber: Int,
    val lastReadAt: Long
)

data class ReviewEventEntry(
    val id: Long = 0,
    val hadithId: Long,
    val qualityScore: Int,
    val modeName: String,
    val reviewedAt: Long,
    val nextDueAt: Long,
    val intervalDays: Int
)

data class ReminderSettings(
    val wardDailyEnabled: Boolean = true,
    val wardHour: Int = 7,
    val wardMinute: Int = 30,
    val wardWeekdays: Set<Int> = setOf(1, 2, 3, 4, 5, 6, 7),
    val reviewDueEnabled: Boolean = true,
    val inactivityEnabled: Boolean = true,
    val inactivityDaysThreshold: Int = 2,
    val dailyHadithEnabled: Boolean = false,
    val dailyHadithHour: Int = 12,
    val dailyHadithMinute: Int = 0
)

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val textSize: HadithTextSize = HadithTextSize.MEDIUM,
    val fontWeight: HadithFontWeight = HadithFontWeight.REGULAR,
    val lineSpacing: HadithLineSpacing = HadithLineSpacing.COMFORTABLE,
    val showDiacritics: Boolean = true,
    val dailyTarget: Int = 3,
    val onboardingCompleted: Boolean = false,
    val lastAppOpenAt: Long = 0L,
    val lastMemorizedAt: Long = 0L,
    val reminders: ReminderSettings = ReminderSettings()
)

data class SearchFilter(
    val bookId: Long? = null,
    val stateFilter: MemorizationState? = null,
    val includeNotes: Boolean = true,
    val includeVocab: Boolean = true
)

data class SearchResults(
    val query: String = "",
    val hadiths: List<HadithEntry> = emptyList(),
    val notes: List<NoteEntry> = emptyList(),
    val vocabulary: List<UserVocabEntry> = emptyList()
)

data class HomeStats(
    val notStartedCount: Int = 0,
    val learningCount: Int = 0,
    val reviewingCount: Int = 0,
    val memorizedCount: Int = 0,
    val dueTodayCount: Int = 0,
    val reviewedTodayCount: Int = 0,
    val dailyTarget: Int = 3,
    val streakDays: Int = 0,
    val totalHadiths: Int = 0
)
