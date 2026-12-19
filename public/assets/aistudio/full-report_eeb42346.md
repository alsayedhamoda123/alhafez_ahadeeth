# التقرير الشامل الكامل — تطبيق «الحافظ في الأحاديث» (`AlHafezInAhadeath`)

> تاريخ التقرير: `2026-12-18`  
> هذا الملف يجمع كل تفاصيل البنية الحالية للمشروع، قواعد البيانات، البحث، المحتوى، الفجوات، وملخص صفحات قاعدة المعرفة (`wiki/`) في مرجع واحد.  
> أما **البرومبت الجاهز للنسخ فقط** فموجود بشكل مستقل في: [prompt.md](file:///d:/aa/Desktop/exammmm/web/AlHafezInAhadeath/docs/prompt.md).

---

## 1. نظرة عامة والستاك التقني الفعلي

| العنصر | القيمة الفعلية في المستودع |
|---|---|
| اسم الحزمة (`applicationId`) | `com.example.alhafezinahadeath` |
| المنصة وSDK | Android Native — `minSdk = 24`, `compileSdk = 35`, `targetSdk = 35` |
| اللغة وأداة البناء | Kotlin `2.2.10`، Java `17`، AGP `9.1.1`، KSP `2.2.10-2.0.2` |
| واجهة المستخدم | Jetpack Compose (BOM `2024.09.03`) + Material 3 + Material Icons Extended |
| التنقل | Navigation Compose `2.8.2` مع Type-safe Routes (`kotlinx-serialization-json 1.8.1`) |
| حقن الاعتماديات | Hilt `2.60.1` + `hilt-navigation-compose 1.2.0` |
| قواعد البيانات | Room `2.7.1` (قاعدتان منفصلتان تمامًا) + DataStore Preferences `1.1.2` |
| غير المتزامن | Kotlin Coroutines `1.10.2` |
| تحميل الصور | Coil Compose `2.7.0` |
| الاختبارات المضافة | JUnit `4.13.2`، AndroidX JUnit `1.3.0`، Espresso `3.7.0`، Room Testing |

---

## 2. المعمارية واتجاه الاعتماد

التنظيم هجين بين **Feature-based** و**Clean Architecture**:

- `feature/`: الميزات والشاشات والـ ViewModels (`home`, `library`, `memorization`, `favorites`, `search`, `settings`).
- `domain/`: النماذج المشتركة (`model/`) وواجهات المستودعات (`repository/`).
- `data/`: قواعد البيانات (`local/`), الـ DAOs, الـ Entities, الـ Mappers, تنفيذ المستودعات (`repository/`), ومحرك البحث (`search/`).
- `di/`: ربط الاعتماديات عبر Hilt (`DatabaseModule.kt`, `RepositoryModule.kt`).
- `navigation/`: مسارات التنقل الآمنة (`AppRoutes.kt`, `AppNavHost.kt`).
- `ui/`: المكونات العامة (`MainAppScaffold.kt`, `ArabicDisplayText.kt`, والـ Theme).

**اتجاه الاعتماد الصارم:**  
`Compose → ViewModel → Domain Repository → Data Repository → DAO / DataStore`

- الـ Composable يعرض الحالة ويرسل الأحداث فقط.
- الـ ViewModel يدير منطق الشاشة ويجمع `Flow` بحالات صريحة (`Idle / Loading / Content / Empty / Error`).
- واجهات Repository داخل `domain/` والتنفيذ داخل `data/`.
- UI وViewModel لا يتعاملان مع DAO مباشرة.
- Room Entities منفصلة عن Domain Models عبر Mappers.

---

## 3. معمارية فصل قواعد البيانات (Dual-Database Architecture)

يوجد ملفا SQLite منفصلان تمامًا دون أي Foreign Keys بينهما؛ الربط الوحيد هو `Long` ثابت (Concept/Hadith ID):

### أ. قاعدة المحتوى الشرعي: `hadith_content.db` (`ContentDatabase` v5 — 24 كيانًا)
- **للقراءة فقط في Runtime**: لا توجد `@Insert` أو `@Update` أو `@Delete` في DAOs المحتوى.
- مضمّنة في `app/src/main/assets/databases/hadith_content.db`.
- مسموح استبدالها بالكامل عند إصدار محتوى موثق أحدث.
- الـ DAOs: `CatalogDao`, `HadithDao`, `HadithDetailsDao`, `ContentMetadataDao`.

**المجموعات الرئيسية للجداول:**
1. **المصدر والإصدار:** `source_metadata`, `content_releases` (المصدر، الرابط، الترخيص، الإصدار، checksum).
2. **الفهرس:** `collections`, `books`, `chapters`, `hadith_references`.
3. **نموذج هوية الحديث (`Hadith Identity Model`):**
   - `hadith_concepts`: الهوية المستقرة (الـ ID الذي ترتبط به المفضلة والملاحظات والحفظ والتقدم).
   - `hadith_variants`: الروايات والنصوص الموثقة بدقة (`textDisplay` لا يُغيّر أبدًا).
   - `hadith_occurrences`: مواضع كل رواية داخل الكتب والأبواب والترقيم.
   - `collection_entries`: ترتيب القراءة/الحفظ (يشير إلى concept + variant + occurrence).
   - `hadith_variant_fts`: فهرس البحث النصي للروايات.
4. **طبقة التوافق السابقة:** `hadiths`, `hadith_fts` (Room FTS4).
5. **السند:** `narrators`, `hadith_chains`, `hadith_narrators`.
6. **التفاصيل العلمية:** `scholars`, `hadith_gradings`, `hadith_explanations`, `hadith_vocabulary`, `hadith_alternate_narrations`, `hadith_topics`, `hadith_topic_cross_ref`, `hadith_external_links`.

### ب. قاعدة بيانات المستخدم: `user_data.db` (`UserDatabase` v8 — 10 كيانات)
- **يُمنع أي Destructive Migration عليها**؛ جميع التحديثات عبر Migrations آمنة.
- إذا اختفى حديث في إصدار محتوى أحدث، تبقى إشارة المستخدم ويعاملها Repository كمحتوى مفقود دون اختراع بديل.
- الـ DAOs: `UserProgressDao`, `PlanDao`, `FavoritesDao`, `SearchHistoryDao`, `NotesDao`, `ReadingPositionDao`, `HighlightDao`, `UserVocabularyDao`.

| الجدول | الحقول الأساسية |
|---|---|
| `user_progress` | `hadithId`, `state`, `masteryLevel`, `lastReviewedAtTimestamp`, `nextReviewDueTimestamp`, `reviewCount`, `consecutiveCorrectAnswers` |
| `memorization_plans` | `id`, `title`, `description`, `collectionId`, `bookId`, `targetHadithIdsJson`, `dailyTargetCount`, `startDateTimestamp`, `isActive`, `colorHex` |
| `favorite_folders` | مجلدات المفضلة |
| `favorite_hadith_cross_ref` | ربط الأحاديث بمجلدات المفضلة |
| `favorite_status` | `hadithId`, `isFavorite`, `updatedAt` |
| `search_history` | سجل البحث |
| `hadith_notes` | `id`, `hadithId`, `noteText`, `startOffset?`, `endOffset?`, `createdAtTimestamp`, `updatedAtTimestamp` |
| `book_reading_positions` | `bookId`, `lastReadEntryId`, `lastReadConceptId`, `lastReadSortOrder`, `lastReadAt` |
| `hadith_highlights` | `id`, `hadithId`, `startOffset`, `endOffset`, `colorHex`, `highlightedSnippet?`, `createdAtTimestamp` |
| `user_vocabulary` | `id`, `hadithId`, `word`, `meaning`, `note?`, `startOffset?`, `endOffset?`, `createdAt` |

### ج. DataStore Preferences
- تفضيلات القراءة: `textSize` (`SMALL / MEDIUM / LARGE`، الافتراضي `MEDIUM`)، `lineSpacing` (`COMPACT / COMFORTABLE / SPACIOUS`، الافتراضي `COMFORTABLE`)، `showDiacritics` (`true` افتراضيًا؛ الإخفاء يتم على نسخة العرض فقط عبر `withoutArabicDiacritics()`).
- الهدف اليومي: `1..20` (الافتراضي `3`).
- وضع المظهر: `LIGHT / DARK / SYSTEM`.
- تفضيل الإشعارات: `Boolean` فقط (**دون جدولة فعلية**).

---

## 4. البحث العربي المحلي (Offline Search)

- المسار: `ArabicSearchNormalizer → FtsMatchQueryBuilder → HadithRepository → HadithDao → hadith_fts`.
- `textDisplay` يبقى النص الأصلي الموثق ولا يدخل في أي تطبيع.
- `textSearch` حقل مشتق يبنيه الـ Import Pipeline.
- الاستعلام يطبع الإدخال، ويبني `MATCH` ببحث Prefix و`AND`.
- قيود الأداء والأمان:
  - حد أقصى `12` token.
  - حد أقصى `128` Unicode code point.
  - حد أقصى `100` نتيجة.
  - لا يوجد `getAllAhadith()` في عقد الإنتاج.

---

## 5. المحتوى المدمج حاليًا

- **الكتاب الوحيد المدمج:** الأربعون النووية (`nawawi40`) — `42` حديثًا.
- سكريبت الاستيراد: `tools/content-import/import_nawawi40.py` مع اختبارات Python في `tools/content-import/tests/`.
- تقرير التحقق (`content/releases/nawawi40/validation-report.json`):
  - `hadithCount: 42`
  - `status: "valid"`
  - تحذير واحد: `hadith 12: incomplete source reference marker [رقم:]`

---

## 6. التفاعل داخل متن الحديث (Word Annotations)

الجداول موجودة بالفعل في `UserDatabase` v8 (`hadith_highlights`, `hadith_notes`, `user_vocabulary`) وموصولة بـ `BookReaderUiState` وRepositories الخاصة بها.

**التحدي التقني الأهم عند إعادة البناء:**  
إخفاء التشكيل عبر `withoutArabicDiacritics()` يغيّر طول السلسلة النصية المعروضة، وبالتالي أي `startOffset/endOffset` خام محفوظ على النص بالتشكيل سينزاح عند إخفاء التشكيل. لذلك يجب بناء **Offset Mapping** دقيق وحتمي بين النص المرجعي (`textDisplay`) والنص الخالي من التشكيل، مع كتابة اختبارات وحدة له.

**التجربة المستهدفة داخل القارئ:**
- الضغط/الضغط المطول على كلمة أو عبارة يفتح شريط إجراءات عائم (تظليل، معنى كلمة، ملاحظة شخصية، عرض الشرح/المفردات المرجعية، نسخ/مشاركة).
- تمييز الكلمات التي لها معنى مضاف من المستخدم بعرض تفاعلي يفتح البطاقة فورًا.
- شاشة مجمّعة لتصفح وتعديل وحذف كل الملاحظات والمفردات.

---

## 7. الحفظ بالتكرار المتباعد والتذكيرات (SRS & Reminders)

- **الوضع الحالي:**
  - `MemorizationSessionViewModel` يجمع أحاديث `LEARNING / REVIEWING` أو يعود افتراضيًا لأول `3` أحاديث عند عدم وجود تقدم.
  - لا توجد خوارزمية SM-2 أو FSRS فعلية لحساب `nextReviewDueTimestamp`.
  - لا يوجد `WorkManager` أو `AlarmManager` أو `NotificationChannel` أو طلب صلاحية `POST_NOTIFICATIONS`.
- **المستهدف في إعادة البناء:**
  - خوارزمية SM-2 أو FSRS بأزرار تقييم (نسيت / صعب / جيد / سهل).
  - أوضاع مساعدة على الحفظ (إخفاء كامل، إخفاء تدريجي للكلمات Cloze، تلميح بأوائل الجمل).
  - تذكيرات فعلية بالورد اليومي والمراجعات المستحقة وحديث يومي اختياري مع `BOOT_COMPLETED` وأزرار سريعة (ابدأ الورد / تأجيل ساعة).

---

## 8. خريطة المستودعات والربط (DI & Navigation)

من `di/RepositoryModule.kt` و`navigation/AppNavHost.kt`:
- **مربوطة بتنفيذ حقيقي:** `HadithRepository`, `UserProgressRepository`, `PlanRepository`, `SettingsRepository`, `CollectionRepository`, `ContentMetadataRepository`, `FavoritesRepository`, `SearchRepository`, `NotesRepository`, `ReadingPositionRepository`, `HighlightRepository`, `UserVocabularyRepository`.
- **مربوطة بـ Fake حاليًا:** `LibraryRepository → FakeLibraryRepository` (في الذاكرة فقط).
- **مسارات Navigation (`AppRoutes.kt`):** `HomeRoute`, `WardSessionRoute`, `PlanSelectionRoute`, `CreatePlanRoute`, `SettingsRoute`, `LibraryRoute`, `BookReaderRoute`, `FavoritesRoute`, `SearchRoute`.
- **ملاحظة:** `onCollectionClick` داخل `LibraryRoute` ما زال `/* TODO */`.

---

## 9. ملاحظة حول الهوية البصرية السابقة (للإشارة فقط — غير معتمدة لإعادة البناء)

كانت المحاولة السابقة تعتمد أسلوب `Minimal Modern Islamic` (الأخضر الزمردي `#176B5B` والعاجي الدافئ `#FCFBF7` مع خطي `Noto Sans Arabic` و`Noto Naskh Arabic` وترتيب شريط تنقل سفلي RTL: الرئيسية، الحفظ، مكتبتي، المفضلة، البحث).  
**قرار المستخدم الحالي:** عدم نقل الألوان والهوية البصرية السابقة إلى البرومبت الجديد وطلب تصميم هوية بصرية جديدة كليًا.

---

## 10. جدول حالة الميزات (ملخص سريع)

| الميزة / المكوّن | الحالة الحالية | الأولوية في إعادة البناء |
|---|---|---|
| فصل قاعدتي البيانات (`ContentDatabase` + `UserDatabase`) | ✅ جاهز وممتاز | الإبقاء عليه |
| نموذج الهوية (`concepts / variants / occurrences`) | ✅ جاهز | الإبقاء عليه |
| البحث العربي المحلي FTS4 + اختبارات الوحدة | ✅ جاهز | الإبقاء والتوسيع بالفلاتر |
| قارئ الكتاب (`BookReaderScreen`) والأقسام العلمية | ✅ هيكل جيد | تحسين وإضافة التفاعل السلس |
| التظليل والملاحظات ومعاني الكلمات | ⚠️ الجداول جاهزة، تجربة التحديد وOffset Mapping تحتاج إكمال | أولوية عالية |
| مكتبتي (`LibraryRepository`) | ❌ Fake في الذاكرة | أولوية عالية (تخزين حقيقي) |
| جلسة الحفظ وخوارزمية SRS | ⚠️ أولية بلا SM-2/FSRS | أولوية عالية |
| التذكيرات والإشعارات الفعلية | ❌ غير منفذة | أولوية عالية |
| الهوية البصرية الجديدة | 🔄 مطلوبة من الصفر | أولوية عالية |
