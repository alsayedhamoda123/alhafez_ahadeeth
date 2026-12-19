package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.domain.catalog.HadithCatalog
import com.example.domain.model.BookBundleOffer
import com.example.domain.model.BookInfo
import com.example.domain.model.ChapterInfo
import com.example.domain.model.FamousBook
import com.example.domain.model.HadithEntry
import com.example.domain.model.HadithFontWeight
import com.example.domain.model.MemorizationState
import com.example.domain.model.UserProgress
import com.example.ui.components.CalmEmptyState
import com.example.ui.components.PaperCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedToggleRow
import com.example.ui.components.StateBadge
import com.example.ui.components.toArabicDigits
import com.example.ui.theme.LocalExtraColors
import com.example.ui.theme.UthmanicFontFamily

@Composable
fun LibraryScreen(
    books: List<BookInfo>,
    builtInHadiths: List<HadithEntry>,
    progressMap: Map<Long, UserProgress>,
    onOpenBook: (Long) -> Unit,
    onCreatePlanFromBook: (Long) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val extra = LocalExtraColors.current
    val context = LocalContext.current

    var subTab by remember { mutableIntStateOf(0) } // 0 = كتب مفردة, 1 = عروض المجلدات

    val memorizedBuiltIn = remember(builtInHadiths, progressMap) {
        builtInHadiths.count { progressMap[it.conceptId]?.state == MemorizationState.MEMORIZED }
    }

    fun openExternalUrl(url: String, failMsg: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            onShowMessage(failMsg)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "الكتب والعروض",
                style = MaterialTheme.typography.displaySmall,
                color = cs.primary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "أشهر مصنفات السنة النبوية منفردة أو في باقات وعروض المجلدات",
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant
            )
            Spacer(Modifier.height(14.dp))
            SegmentedToggleRow(
                options = listOf("كتب مفردة", "عروض المجلدات"),
                selectedIndex = subTab,
                onSelect = { subTab = it }
            )
        }

        if (subTab == 0) {
            // Built-in Nawawi 40 Highlight Card
            item {
                val totalBuiltIn = builtInHadiths.size.coerceAtLeast(1)
                val ratio = (memorizedBuiltIn.toFloat() / totalBuiltIn).coerceIn(0f, 1f)
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = extra.heroCardBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .background(Brush.linearGradient(listOf(extra.heroCardBg, extra.heroCardEnd)))
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.16f)) {
                                Text(
                                    text = "متاح داخل التطبيق دون اتصال",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = extra.heroAccentText,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "${toArabicDigits(memorizedBuiltIn)} / ${toArabicDigits(totalBuiltIn)}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = extra.heroCardContent
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "الأربعون النووية",
                            style = MaterialTheme.typography.headlineMedium,
                            color = extra.heroCardContent
                        )
                        Text(
                            text = "الإمام يحيى بن شرف النووي • ٤٢ حديثًا مضبوطًا بالشكل",
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.heroCardContent.copy(alpha = 0.85f)
                        )
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(CircleShape),
                            color = extra.heroAccentText,
                            trackColor = Color.White.copy(alpha = 0.2f)
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onOpenBook(1L) },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = extra.heroAccentText,
                                    contentColor = Color(0xFF1A231E)
                                ),
                                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                                modifier = Modifier.weight(1f).height(46.dp).testTag("open_nawawi_button")
                            ) {
                                Icon(Icons.Rounded.AutoStories, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("اقرأ واحفظ", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                            }
                            OutlinedButton(
                                onClick = { onCreatePlanFromBook(1L) },
                                shape = CircleShape,
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                modifier = Modifier.height(46.dp)
                            ) {
                                Text("إنشاء خطة", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader(title = "كتب الحديث المفردة (${toArabicDigits(HadithCatalog.famousBooks.size)})")
            }

            items(HadithCatalog.famousBooks, key = { it.id }) { book ->
                FamousBookCard(
                    book = book,
                    onOpenInApp = if (book.isBuiltIn && book.builtInBookId != null) {
                        { onOpenBook(book.builtInBookId) }
                    } else null,
                    onBuyWhatsApp = {
                        openExternalUrl(
                            HadithCatalog.buildWhatsAppOrderUrl(book.title),
                            "تعذّر فتح واتساب — يمكنك مراسلتنا على 01208969671"
                        )
                    },
                    onDownloadPdf = {
                        openExternalUrl(
                            book.pdfUrl,
                            "تعذّر فتح المتصفح لتحميل ملف PDF"
                        )
                    },
                    onOpenNoorBook = {
                        if (book.noorBookUrl.isNotBlank()) {
                            openExternalUrl(
                                book.noorBookUrl,
                                "تعذّر فتح صفحة مكتبة نور"
                            )
                        }
                    }
                )
            }
        } else {
            // Volume Bundle Offers Sub-tab
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF174A5B),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF0E5A4C), Color(0xFF1B4F5C))
                                )
                            )
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White.copy(alpha = 0.16f),
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalOffer,
                                    contentDescription = null,
                                    tint = Color(0xFFF5D388),
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "عروض خاصة على المجلدات",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "اطلب باقتك مباشرة عبر واتساب على الرقم 01208969671 لمعرفة السعر والتوصيل.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            item {
                SectionHeader(title = "الباقات والأطقم المتاحة (${toArabicDigits(HadithCatalog.bundleOffers.size)})")
            }

            items(HadithCatalog.bundleOffers, key = { it.id }) { offer ->
                BundleOfferCard(
                    offer = offer,
                    onOrderWhatsApp = {
                        openExternalUrl(
                            HadithCatalog.buildBundleWhatsAppUrl(offer.title),
                            "تعذّر فتح واتساب — يمكنك مراسلتنا على 01208969671"
                        )
                    }
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun BookCoverArtwork(
    title: String,
    coverImageUrl: String,
    coverColorHex: Long,
    accentHex: Long
) {
    val coverColor = Color(coverColorHex)
    val accentColor = Color(accentHex)

    @Composable
    fun UnifiedFallbackCover() {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(coverColor, coverColor.copy(alpha = 0.80f))))
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.14f),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, lineHeight = 13.sp),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

    Box(
        modifier = Modifier
            .width(74.dp)
            .height(104.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(coverColor)
    ) {
        if (coverImageUrl.isBlank()) {
            UnifiedFallbackCover()
        } else {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(coverImageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = "غلاف كتاب $title",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = { UnifiedFallbackCover() },
                error = { UnifiedFallbackCover() }
            )
        }
    }
}

@Composable
private fun FamousBookCard(
    book: FamousBook,
    onOpenInApp: (() -> Unit)?,
    onBuyWhatsApp: () -> Unit,
    onDownloadPdf: () -> Unit,
    onOpenNoorBook: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val extra = LocalExtraColors.current

    PaperCard(
        onClick = onOpenInApp,
        contentPadding = PaddingValues(14.dp),
        modifier = Modifier.testTag("famous_book_${book.id}")
    ) {
        Row(verticalAlignment = Alignment.Top) {
            BookCoverArtwork(
                title = book.title,
                coverImageUrl = book.coverImageUrl,
                coverColorHex = book.coverColorHex,
                accentHex = book.accentHex
            )

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = cs.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    if (book.isBuiltIn) {
                        Surface(shape = CircleShape, color = extra.memorizedContainer) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Verified, contentDescription = null, tint = extra.memorizedContent, modifier = Modifier.size(12.dp))
                                Spacer(Modifier.width(3.dp))
                                Text("مدمج", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = extra.memorizedContent)
                            }
                        }
                    }
                }
                Text(
                    text = book.author,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = cs.primary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = book.shortSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(shape = CircleShape, color = cs.surfaceVariant) {
                        Text(
                            text = "${book.approxHadithCount} • ${book.volumesLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onBuyWhatsApp,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = extra.whatsappBg,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier.weight(1f).height(44.dp)
            ) {
                Icon(Icons.Rounded.ShoppingBag, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text("شراء واتساب", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1)
            }
            OutlinedButton(
                onClick = onDownloadPdf,
                shape = CircleShape,
                border = BorderStroke(1.dp, cs.primary.copy(alpha = 0.45f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = cs.primary),
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier.weight(1f).height(44.dp)
            ) {
                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text("تنزيل PDF", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1)
            }
        }

        if (book.noorBookUrl.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = CircleShape,
                color = cs.secondaryContainer.copy(alpha = 0.55f),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .clickable(onClick = onOpenNoorBook)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInBrowser,
                        contentDescription = null,
                        tint = cs.onSecondaryContainer,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "فتح صفحة الكتاب في مكتبة نور (مجاني)",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = cs.onSecondaryContainer
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BundleOfferCard(
    offer: BookBundleOffer,
    onOrderWhatsApp: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val extra = LocalExtraColors.current
    val coverColor = Color(offer.coverColorHex)
    val accentColor = Color(offer.accentHex)

    PaperCard(
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier.testTag("bundle_offer_${offer.id}")
    ) {
        // Vibrant header strip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(coverColor, coverColor.copy(alpha = 0.85f))))
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.16f),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.LibraryBooks, contentDescription = null, tint = accentColor, modifier = Modifier.size(22.dp))
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = offer.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = offer.volumesSummary,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Surface(shape = CircleShape, color = accentColor) {
                    Text(
                        text = offer.discountBadge,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color(0xFF1A231E),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = cs.primaryContainer) {
                    Text(
                        text = offer.highlightTag,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = cs.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${toArabicDigits(offer.includedBooks.size)} عناوين داخل العرض",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = offer.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                offer.includedBooks.forEach { bookName ->
                    Surface(
                        shape = CircleShape,
                        color = cs.surfaceVariant,
                        border = BorderStroke(1.dp, cs.outline)
                    ) {
                        Text(
                            text = bookName,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = cs.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onOrderWhatsApp,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = extra.whatsappBg,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("اطلب العرض عبر واتساب", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

@Composable
fun HadithListScreen(
    title: String,
    subtitle: String,
    chapters: List<ChapterInfo>,
    hadiths: List<HadithEntry>,
    progressMap: Map<Long, UserProgress>,
    favoriteIds: Set<Long>,
    fontWeight: HadithFontWeight = HadithFontWeight.REGULAR,
    onBack: () -> Unit,
    onOpenHadith: (Long) -> Unit,
    onToggleFavorite: (Long, Boolean) -> Unit,
    onCreatePlan: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var selectedChapterId by remember { mutableStateOf<Long?>(null) }
    var selectedState by remember { mutableStateOf<MemorizationState?>(null) }
    val cs = MaterialTheme.colorScheme
    val resolvedWeight = FontWeight(fontWeight.weightInt)

    val filtered = remember(hadiths, selectedChapterId, selectedState, progressMap) {
        hadiths.filter { h ->
            val chOk = selectedChapterId == null || h.chapterId == selectedChapterId
            val actualState = progressMap[h.conceptId]?.state ?: MemorizationState.NOT_STARTED
            val stOk = selectedState == null || actualState == selectedState
            chOk && stOk
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "رجوع",
                    tint = cs.onBackground
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = cs.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }
            if (onCreatePlan != null) {
                Surface(
                    shape = CircleShape,
                    color = cs.primaryContainer,
                    modifier = Modifier.clip(CircleShape).clickable(onClick = onCreatePlan)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = cs.primary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("خطة", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = cs.primary)
                    }
                }
            }
        }

        if (chapters.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedChapterId == null,
                        onClick = { selectedChapterId = null },
                        label = { Text("كل الأبواب") },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = cs.primaryContainer,
                            selectedLabelColor = cs.primary
                        )
                    )
                }
                items(chapters, key = { it.id }) { ch ->
                    FilterChip(
                        selected = selectedChapterId == ch.id,
                        onClick = { selectedChapterId = if (selectedChapterId == ch.id) null else ch.id },
                        label = { Text(ch.title) },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = cs.primaryContainer,
                            selectedLabelColor = cs.primary
                        )
                    )
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedState == null,
                    onClick = { selectedState = null },
                    shape = CircleShape,
                    label = { Text("الكل (${toArabicDigits(hadiths.size)})") }
                )
            }
            listOf(
                MemorizationState.NOT_STARTED,
                MemorizationState.LEARNING,
                MemorizationState.REVIEWING,
                MemorizationState.MEMORIZED
            ).forEach { st ->
                item {
                    FilterChip(
                        selected = selectedState == st,
                        onClick = { selectedState = if (selectedState == st) null else st },
                        shape = CircleShape,
                        label = { Text(st.labelAr) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            CalmEmptyState(
                icon = Icons.Rounded.MenuBook,
                title = "لا توجد أحاديث مطابقة",
                subtitle = "جرّب تغيير الباب أو حالة الحفظ لعرض الأحاديث."
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.conceptId }) { hadith ->
                    val state = progressMap[hadith.conceptId]?.state ?: MemorizationState.NOT_STARTED
                    val isFav = hadith.conceptId in favoriteIds

                    PaperCard(
                        onClick = { onOpenHadith(hadith.conceptId) },
                        contentPadding = PaddingValues(16.dp),
                        modifier = Modifier.testTag("hadith_row_${hadith.conceptId}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = cs.primaryContainer,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = toArabicDigits(hadith.numberInBook),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = cs.primary
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = hadith.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = cs.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = hadith.chapterTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onToggleFavorite(hadith.conceptId, !isFav) }) {
                                Icon(
                                    imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = if (isFav) "إزالة من المفضلة" else "إضافة للمفضلة",
                                    tint = if (isFav) cs.error else cs.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = hadith.shortExcerpt,
                            fontFamily = UthmanicFontFamily,
                            fontWeight = resolvedWeight,
                            fontSize = 20.sp,
                            lineHeight = 36.sp,
                            color = cs.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StateBadge(state = state)
                            Text(
                                text = "اقرأ الحديث ←",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = cs.primary
                            )
                        }
                    }
                }
                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}
