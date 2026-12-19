package com.example.domain.catalog

import com.example.domain.model.BookBundleOffer
import com.example.domain.model.CustomHadithDraft
import com.example.domain.model.FamousBook
import com.example.domain.model.ReadyCollectionTemplate
import com.example.domain.model.ReadyPlanTemplate
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder

object HadithCatalog {

    const val WHATSAPP_NUMBER_INTL = "201208969671"
    const val CUSTOM_HADITH_ID_OFFSET = 100_000L

    fun buildWhatsAppOrderUrl(bookTitle: String): String {
        val message = "السلام عليكم ورحمة الله، أرغب في الاستفسار عن شراء كتاب: $bookTitle (من تطبيق الحافظ في الأحاديث)."
        val encoded = runCatching { URLEncoder.encode(message, "UTF-8") }.getOrDefault("")
        return "https://wa.me/$WHATSAPP_NUMBER_INTL?text=$encoded"
    }

    fun buildBundleWhatsAppUrl(offerTitle: String): String {
        val message = "السلام عليكم ورحمة الله، أرغب في طلب عرض المجلدات: $offerTitle ومعرفة السعر والتفاصيل (من تطبيق الحافظ في الأحاديث)."
        val encoded = runCatching { URLEncoder.encode(message, "UTF-8") }.getOrDefault("")
        return "https://wa.me/$WHATSAPP_NUMBER_INTL?text=$encoded"
    }

    val famousBooks: List<FamousBook> = listOf(
        FamousBook(
            id = "nawawi40",
            title = "الأربعون النووية",
            author = "الإمام يحيى بن شرف النووي",
            shortSummary = "متن جامع لأصول الدين والإيمان والأخلاق، متاح كاملًا داخل التطبيق للقراءة والحفظ والتسميع دون اتصال.",
            approxHadithCount = "٤٢ حديثًا",
            volumesLabel = "مجلد واحد",
            coverColorHex = 0xFF0E5A4C,
            accentHex = 0xFFE6BE6A,
            isBuiltIn = true,
            builtInBookId = 1L,
            pdfUrl = "https://archive.org/download/ArbaoonNawawi-DarulMinhaj/ArbaoonNawawi-DarulMinhaj.pdf",
            noorBookUrl = "https://www.noor-book.com/%D9%83%D8%AA%D8%A7%D8%A8-%D8%A7%D9%84%D8%A3%D8%B1%D8%A8%D8%B9%D9%88%D9%86-%D8%A7%D9%84%D9%86%D9%88%D9%88%D9%8A%D8%A9-pdf",
            coverImageUrl = "https://archive.org/services/img/ArbaoonNawawi-DarulMinhaj"
        ),
        FamousBook(
            id = "bukhari",
            title = "صحيح البخاري",
            author = "الإمام محمد بن إسماعيل البخاري",
            shortSummary = "أصحّ كتاب بعد كتاب الله تعالى، جمع فيه الإمام البخاري الصحيح المسند من حديث رسول الله ﷺ.",
            approxHadithCount = "٧٥٦٣ حديثًا",
            volumesLabel = "٩ مجلدات",
            coverColorHex = 0xFF174A5B,
            accentHex = 0xFFDFB86B,
            pdfUrl = "https://archive.org/details/sahih-al-bukhari-arabic-full",
            noorBookUrl = "https://www.noor-book.com/%D9%83%D8%AA%D8%A7%D8%A8-%D8%B5%D8%AD%D9%8A%D8%AD-%D8%A7%D9%84%D8%A8%D8%AE%D8%A7%D8%B1%D9%8A-pdf",
            coverImageUrl = "https://archive.org/services/img/sahih-al-bukhari-arabic-full"
        ),
        FamousBook(
            id = "muslim",
            title = "صحيح مسلم",
            author = "الإمام مسلم بن الحجاج القشيري",
            shortSummary = "الجامع الصحيح الذي امتاز بحسن الترتيب وسوق الأسانيد والمتابعات في موضع واحد.",
            approxHadithCount = "٧٤٥٣ حديثًا",
            volumesLabel = "٥ مجلدات",
            coverColorHex = 0xFF28475C,
            accentHex = 0xFFE7C780,
            pdfUrl = "https://archive.org/details/saheeh_moslem_Abdulbaqy",
            noorBookUrl = "https://www.noor-book.com/%D9%83%D8%AA%D8%A7%D8%A8-%D8%B5%D8%AD%D9%8A%D8%AD-%D9%85%D8%B3%D9%84%D9%85-pdf",
            coverImageUrl = "https://archive.org/services/img/saheeh_moslem_Abdulbaqy"
        ),
        FamousBook(
            id = "riyad",
            title = "رياض الصالحين",
            author = "الإمام يحيى بن شرف النووي",
            shortSummary = "من أشهر كتب الآداب والرقائق والتربية الإيمانية، مرتّب على الأبواب في السلوك والعبادات.",
            approxHadithCount = "١٨٩٦ حديثًا",
            volumesLabel = "مجلد واحد",
            coverColorHex = 0xFF1E5641,
            accentHex = 0xFFEDC979,
            pdfUrl = "https://archive.org/details/active_20170125",
            noorBookUrl = "https://www.noor-book.com/%D9%83%D8%AA%D8%A7%D8%A8-%D8%B1%D9%8A%D8%A7%D8%B6-%D8%A7%D9%84%D8%B5%D8%A7%D9%84%D8%AD%D9%8A%D9%86-pdf",
            coverImageUrl = "https://archive.org/services/img/active_20170125"
        ),
        FamousBook(
            id = "lulu",
            title = "اللؤلؤ والمرجان",
            author = "محمد فؤاد عبد الباقي",
            shortSummary = "مجموع الأحاديث التي اتفق على إخراجها الإمامان البخاري ومسلم في صحيحيهما.",
            approxHadithCount = "١٩٠٦ حديثًا",
            volumesLabel = "٣ مجلدات",
            coverColorHex = 0xFF4A3B63,
            accentHex = 0xFFE8C171,
            pdfUrl = "https://archive.org/details/01046101",
            noorBookUrl = "https://www.noor-book.com/book/review/11417",
            coverImageUrl = "https://archive.org/services/img/01046101"
        ),
        FamousBook(
            id = "umdat",
            title = "عمدة الأحكام",
            author = "الحافظ عبد الغني المقدسي",
            shortSummary = "مختصر رفيع في أحاديث الأحكام الفقهية مما اتفق عليه الشيخان البخاري ومسلم.",
            approxHadithCount = "٤٣٠ حديثًا",
            volumesLabel = "مجلد واحد",
            coverColorHex = 0xFF5D3A2E,
            accentHex = 0xFFEBC679,
            pdfUrl = "https://archive.org/details/0702AlUmdahFiAlAhkaamAlQasim",
            noorBookUrl = "https://www.noor-book.com/book/review/2944",
            coverImageUrl = "https://archive.org/services/img/0702AlUmdahFiAlAhkaamAlQasim"
        ),
        FamousBook(
            id = "bulugh",
            title = "بلوغ المرام",
            author = "الحافظ ابن حجر العسقلاني",
            shortSummary = "كتاب أساس لطالب العلم في أحاديث الأحكام مع بيان من أخرج الحديث ودرجته بإيجاز.",
            approxHadithCount = "١٥٩٦ حديثًا",
            volumesLabel = "مجلد واحد",
            coverColorHex = 0xFF2B4C3F,
            accentHex = 0xFFE8C478,
            pdfUrl = "https://archive.org/details/bulughul-maram-alqasim",
            noorBookUrl = "https://www.noor-book.com/book/review/311746",
            coverImageUrl = "https://archive.org/services/img/bulughul-maram-alqasim"
        ),
        FamousBook(
            id = "adab",
            title = "الأدب المفرد",
            author = "الإمام محمد بن إسماعيل البخاري",
            shortSummary = "كتاب ماتع في الآداب والأخلاق الإسلامية وبر الوالدين وصلة الرحم وحسن الجوار.",
            approxHadithCount = "١٣٢٢ حديثًا",
            volumesLabel = "مجلد واحد",
            coverColorHex = 0xFF3A4F5C,
            accentHex = 0xFFEAC87A,
            pdfUrl = "https://archive.org/details/AlAdabAlMufrad",
            noorBookUrl = "https://www.noor-book.com/book/review/30815",
            coverImageUrl = "https://archive.org/services/img/AlAdabAlMufrad"
        ),
        FamousBook(
            id = "shamail",
            title = "الشمائل المحمدية",
            author = "الإمام أبو عيسى الترمذي",
            shortSummary = "وصف بديع لخِلقة النبي ﷺ وأخلاقه وهديه في عبادته ومعيشته وأدبه.",
            approxHadithCount = "٤٠٠ حديث",
            volumesLabel = "مجلد واحد",
            coverColorHex = 0xFF6B4226,
            accentHex = 0xFFF0CB7E,
            pdfUrl = "https://archive.org/details/chamael_fahl",
            noorBookUrl = "https://www.noor-book.com/s/%D8%A7%D9%84%D8%B4%D9%85%D8%A7%D8%A6%D9%84-%D8%A7%D9%84%D9%85%D8%AD%D9%85%D8%AF%D9%8A%D8%A9-pdf",
            coverImageUrl = "https://archive.org/services/img/chamael_fahl"
        ),
        FamousBook(
            id = "muwatta",
            title = "موطأ الإمام مالك",
            author = "الإمام مالك بن أنس",
            shortSummary = "من أقدم المصنفات في الحديث والفقه على ترتيب الأبواب الفقهية بعمل أهل المدينة.",
            approxHadithCount = "١٨٥٠ حديثًا وأثرًا",
            volumesLabel = "مجلدان",
            coverColorHex = 0xFF2F3E46,
            accentHex = 0xFFE6C275,
            pdfUrl = "https://archive.org/details/Muata3Zayid",
            noorBookUrl = "https://www.noor-book.com/book/review/338965",
            coverImageUrl = "https://archive.org/services/img/Muata3Zayid"
        )
    )

    val bundleOffers: List<BookBundleOffer> = listOf(
        BookBundleOffer(
            id = "offer_kutub_sittah",
            title = "موسوعة الكتب الستة كاملة",
            subtitle = "أمهات دواوين السنة النبوية في طقم فاخر موحّد التجليد مع فهارس شاملة.",
            includedBooks = listOf("صحيح البخاري", "صحيح مسلم", "سنن أبي داود", "جامع الترمذي", "سنن النسائي", "سنن ابن ماجه"),
            volumesSummary = "طقم متكامل • طبعة فاخرة مجلدة",
            discountBadge = "عرض خاص",
            highlightTag = "الأكثر طلبًا",
            coverColorHex = 0xFF0E5A4C,
            accentHex = 0xFFF2D28B
        ),
        BookBundleOffer(
            id = "offer_sahihayn",
            title = "مجموعة الصحيحين (البخاري ومسلم)",
            subtitle = "أصحّ كتابين بعد كتاب الله تعالى في مجلدات محققة ومضبوطة بالشكل.",
            includedBooks = listOf("صحيح البخاري", "صحيح مسلم", "اللؤلؤ والمرجان"),
            volumesSummary = "طقم ٣ أمهات • ورق شامواه مريح للعين",
            discountBadge = "توفير على الطقم",
            highlightTag = "موصى به",
            coverColorHex = 0xFF174A5B,
            accentHex = 0xFFE6C372
        ),
        BookBundleOffer(
            id = "offer_nawawi_set",
            title = "مجموعة الإمام النووي الكاملة",
            subtitle = "باقة روحانية جامعة من كتب التزكية والحديث المختارة للإمام النووي رحمه الله.",
            includedBooks = listOf("رياض الصالحين", "الأربعون النووية", "الأذكار النووية"),
            volumesSummary = "٣ مجلدات أنيقة • مثالية للمنزل والإهداء",
            discountBadge = "باقة مميزة",
            highlightTag = "مناسبة للإهداء",
            coverColorHex = 0xFF285943,
            accentHex = 0xFFEED083
        ),
        BookBundleOffer(
            id = "offer_student_pack",
            title = "حقيبة طالب العلم المبتدئ في الحديث",
            subtitle = "متون الحفظ الأساسية المرتبة بالتدرج لمن يبدأ رحلته مع حفظ السنة النبوية.",
            includedBooks = listOf("الأربعون النووية", "عمدة الأحكام", "بلوغ المرام", "رياض الصالحين"),
            volumesSummary = "٤ كتب أساسية • طبعات جيب ومكتبية",
            discountBadge = "خصم الحقيبة",
            highlightTag = "للمبتدئين",
            coverColorHex = 0xFF4A3B63,
            accentHex = 0xFFEEC878
        ),
        BookBundleOffer(
            id = "offer_akhlaq_shamail",
            title = "مجموعة الآداب والشمائل النبوية",
            subtitle = "كتب رقيقة وممتعة تعرّفك بأخلاق النبي ﷺ وصفاته وهديه في الحياة اليومية.",
            includedBooks = listOf("الأدب المفرد", "الشمائل المحمدية", "موطأ الإمام مالك"),
            volumesSummary = "٣ عناوين مختارة • إخراج فني راقٍ",
            discountBadge = "عرض الباقة",
            highlightTag = "قراءة عائلية",
            coverColorHex = 0xFF6B4226,
            accentHex = 0xFFF3CF82
        )
    )

    val readyPlans: List<ReadyPlanTemplate> = listOf(
        ReadyPlanTemplate(
            id = "plan_beginner_10",
            title = "خطة المبتدئ",
            subtitle = "أول ١٠ أحاديث جامعة من الأربعين النووية • حديث يوميًا",
            hadithNumbers = (1..10).toList(),
            dailyTargetCount = 1,
            badgeLabel = "١٠ أيام"
        ),
        ReadyPlanTemplate(
            id = "plan_nawawi_21",
            title = "الأربعون النووية في ٣ أسابيع",
            subtitle = "الأربعون النووية كاملة • حديثان يوميًا بتوازن ممتاز",
            hadithNumbers = (1..42).toList(),
            dailyTargetCount = 2,
            badgeLabel = "٢١ يومًا"
        ),
        ReadyPlanTemplate(
            id = "plan_nawawi_42",
            title = "الأربعون النووية الهادئة",
            subtitle = "الأربعون النووية كاملة • حديث واحد يوميًا لثبات أعمق",
            hadithNumbers = (1..42).toList(),
            dailyTargetCount = 1,
            badgeLabel = "٤٢ يومًا"
        ),
        ReadyPlanTemplate(
            id = "plan_iman",
            title = "أصول الإيمان والإحسان",
            subtitle = "أحاديث النية وأركان الإسلام واليقين والمراقبة",
            hadithNumbers = listOf(1, 2, 3, 4, 16, 18, 19, 20, 21, 25, 38, 42),
            dailyTargetCount = 1,
            badgeLabel = "١٢ يومًا"
        ),
        ReadyPlanTemplate(
            id = "plan_intensive",
            title = "مكثّف المراجعة الأسبوعي",
            subtitle = "الأربعون النووية كاملة لمن سبق له حفظها • ٦ أحاديث يوميًا",
            hadithNumbers = (1..42).toList(),
            dailyTargetCount = 6,
            badgeLabel = "٧ أيام"
        )
    )

    val readyCollections: List<ReadyCollectionTemplate> = listOf(
        ReadyCollectionTemplate(
            id = "col_faith",
            name = "أصول الإيمان والإخلاص",
            description = "الأحاديث الجامعة في النية وأركان الدين والإحسان واليقين بالله.",
            hadithNumbers = listOf(1, 2, 3, 4, 21, 38, 42),
            accentColorHex = 0xFF0E5A4C
        ),
        ReadyCollectionTemplate(
            id = "col_akhlaq",
            name = "الأخلاق وحسن التعامل",
            description = "الأخوة الإسلامية والحياء وكفّ اللسان وتجنب الغضب والأذى.",
            hadithNumbers = listOf(7, 13, 15, 16, 18, 20, 32, 35, 36),
            accentColorHex = 0xFFC48A2B
        ),
        ReadyCollectionTemplate(
            id = "col_tawbah_zuhd",
            name = "التوبة والورع والزهد",
            description = "مغفرة الله الواسعة وترك الشبهات والعمل الصالح وقيمة الدنيا.",
            hadithNumbers = listOf(6, 11, 12, 27, 31, 39, 40, 42),
            accentColorHex = 0xFF174A5B
        ),
        ReadyCollectionTemplate(
            id = "col_worship",
            name = "العبادة والذكر والدعاء",
            description = "الصلوات والطهارة والصدقات وحفظ حدود الله والاستعانة به.",
            hadithNumbers = listOf(19, 22, 23, 25, 26, 28, 29, 30),
            accentColorHex = 0xFF4A3B63
        ),
        ReadyCollectionTemplate(
            id = "col_halal",
            name = "الحلال والحرام والعدل",
            description = "تحريم الظلم والبيّنات وقاعدة لا ضرر ولا ضرار وحفظ الدماء والأموال.",
            hadithNumbers = listOf(6, 8, 10, 14, 24, 32, 33, 34),
            accentColorHex = 0xFF5D3A2E
        )
    )

    val AI_JSON_PROMPT: String = """
أريد منك تجهيز قائمة أحاديث نبوية صحيحة وموثّقة فقط (دون اختلاق أو أحاديث ضعيفة أو موضوعة) عن موضوع: [اكتب الموضوع هنا، مثال: التوبة والاستغفار أو بر الوالدين].

أرجو إرجاع النتيجة بصيغة JSON صالحة فقط بدون أي شرح إضافي خارج كود JSON، وفق البنية التالية:

{
  "collectionName": "اسم المجموعة",
  "description": "وصف مختصر للموضوع",
  "hadiths": [
    {
      "title": "عنوان مختصر للحديث",
      "narratorIntro": "عَنْ أَبِي هُرَيْرَةَ رَضِيَ اللَّهُ عَنْهُ قَالَ: قَالَ رَسُولُ اللَّهِ ﷺ:",
      "textDisplay": "نَصُّ الحَدِيثِ كَامِلًا مَضْبُوطًا بِالتَّشْكِيلِ الصَّحِيحِ...",
      "takhrij": "رواه البخاري (رقم ...) أو مسلم (رقم ...)",
      "sourceName": "اسم الكتاب المصدري"
    }
  ]
}

قواعد مهمة:
1. اكتب متن الحديث مضبوطًا بالتشكيل الكامل قدر الإمكان.
2. لا تضف أي نصوص خارج كائن JSON.
3. تأكد من صحة التخريج ونسبة الحديث لمصدره الأصلي فقط.
""".trimIndent()

    /**
     * Parses AI-generated or user-imported JSON safely.
     * Supports:
     * - `{ "hadiths": [ ... ] }`
     * - `[ ... ]`
     * - single `{ "title": ..., "textDisplay": ... }` object
     * Automatically strips ```json ... ``` markdown code fences if present.
     */
    fun parseCustomHadithsJson(rawInput: String): Result<Pair<String?, List<CustomHadithDraft>>> = runCatching {
        val cleaned = rawInput
            .trim()
            .removePrefix("```json")
            .removePrefix("```JSON")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()

        require(cleaned.isNotEmpty()) { "ملف أو نص JSON فارغ" }

        var suggestedName: String? = null
        val array: JSONArray = when {
            cleaned.startsWith("[") -> JSONArray(cleaned)
            cleaned.startsWith("{") -> {
                val obj = JSONObject(cleaned)
                val optName = obj.optString("collectionName").ifBlank { obj.optString("name") }.trim()
                if (optName.isNotEmpty()) suggestedName = optName
                when {
                    obj.has("hadiths") && obj.get("hadiths") is JSONArray -> obj.getJSONArray("hadiths")
                    obj.has("items") && obj.get("items") is JSONArray -> obj.getJSONArray("items")
                    else -> JSONArray().put(obj)
                }
            }
            else -> error("تأكد من أن النص يبدأ بـ { أو [ بصيغة JSON صحيحة")
        }

        val drafts = ArrayList<CustomHadithDraft>(array.length())
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val text = item.optString("textDisplay")
                .ifBlank { item.optString("text") }
                .ifBlank { item.optString("matn") }
                .ifBlank { item.optString("hadith") }
                .trim()
            if (text.isEmpty()) continue
            val title = item.optString("title")
                .ifBlank { text.take(36).trim() }
                .trim()
            drafts.add(
                CustomHadithDraft(
                    title = title,
                    textDisplay = text,
                    narratorIntro = item.optString("narratorIntro").ifBlank { item.optString("narrator") }.trim(),
                    takhrij = item.optString("takhrij").ifBlank { item.optString("reference") }.trim(),
                    sourceName = item.optString("sourceName").ifBlank { item.optString("source") }.ifBlank { "استيراد مخصص" }.trim()
                )
            )
        }
        require(drafts.isNotEmpty()) { "لم يُعثر على أي حديث صالح داخل ملف JSON (تأكد من وجود حقل textDisplay)" }
        suggestedName to drafts
    }
}
