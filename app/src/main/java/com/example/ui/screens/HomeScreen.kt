package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.HadithEntry
import com.example.domain.model.HadithFontWeight
import com.example.domain.model.HomeStats
import com.example.ui.components.PaperCard
import com.example.ui.components.toArabicDigits
import com.example.ui.theme.LocalExtraColors
import com.example.ui.theme.UthmanicFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HomeScreen(
    stats: HomeStats,
    continueHadith: HadithEntry?,
    dailyHadith: HadithEntry?,
    fontWeight: HadithFontWeight = HadithFontWeight.REGULAR,
    onOpenSearch: () -> Unit,
    onContinueReading: (Long) -> Unit,
    onStartWard: () -> Unit,
    onStartReview: () -> Unit,
    onOpenBook: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalExtraColors.current
    val cs = MaterialTheme.colorScheme
    val resolvedWeight = FontWeight(fontWeight.weightInt)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Clean modern Header Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "السلام عليكم ورحمة الله",
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "الحافظ في الأحاديث",
                        style = MaterialTheme.typography.displaySmall,
                        color = cs.primary
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = cs.surface,
                    shadowElevation = if (extra.isDark) 0.dp else 1.dp,
                    modifier = Modifier
                        .size(48.dp)
                        .border(1.dp, cs.outline, CircleShape)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenSearch)
                        .testTag("home_search_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "البحث في الأحاديث",
                            tint = cs.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // Modern Emerald Gradient Hero Card
        item {
            val targetId = continueHadith?.conceptId ?: 1L
            val number = continueHadith?.numberInBook ?: 1
            val quoteTitle = continueHadith?.title ?: "إنما الأعمال بالنيات"

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Brush.linearGradient(listOf(extra.heroCardBg, extra.heroCardEnd)))
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val center = Offset(x = size.width * 0.14f, y = size.height * 0.2f)
                    val radius = size.width * 0.45f
                    val rayColor = Color.White.copy(alpha = 0.07f)
                    val rayCount = 20
                    for (i in 0 until rayCount) {
                        val angle = (i.toDouble() / rayCount) * 2.0 * PI
                        val end = Offset(
                            center.x + (cos(angle) * radius).toFloat(),
                            center.y + (sin(angle) * radius).toFloat()
                        )
                        drawLine(
                            color = rayColor,
                            start = center,
                            end = end,
                            strokeWidth = 5.dp.toPx()
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 22.dp)
                ) {
                    Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.14f)) {
                        Text(
                            text = "أكمل من حيث توقفت",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = extra.heroAccentText,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "الأربعون النووية • الحديث ${toArabicDigits(number)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.heroCardContent.copy(alpha = 0.85f)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "«$quoteTitle»",
                        fontFamily = UthmanicFontFamily,
                        fontWeight = resolvedWeight,
                        fontSize = 30.sp,
                        lineHeight = 46.sp,
                        color = extra.heroCardContent,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(18.dp))
                    Button(
                        onClick = { onContinueReading(targetId) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("home_continue_button"),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = extra.heroAccentText,
                            contentColor = Color(0xFF14211D)
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
                    ) {
                        Text(
                            text = "تابع القراءة",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold)
                        )
                    }
                }
            }
        }

        // Daily Ward Progress Card
        item {
            val target = stats.dailyTarget.coerceAtLeast(1)
            val progress = (stats.reviewedTodayCount.toFloat() / target).coerceIn(0f, 1f)
            val ringTrack = cs.surfaceVariant
            val ringActive = cs.primary

            PaperCard(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = 8.dp.toPx()
                                val inset = stroke / 2f
                                drawArc(
                                    color = ringTrack,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = Size(size.width - stroke, size.height - stroke),
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                                if (progress > 0f) {
                                    drawArc(
                                        color = ringActive,
                                        startAngle = -90f,
                                        sweepAngle = 360f * progress,
                                        useCenter = false,
                                        topLeft = Offset(inset, inset),
                                        size = Size(size.width - stroke, size.height - stroke),
                                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                                    )
                                }
                            }
                            Text(
                                text = "${toArabicDigits((progress * 100).toInt())}٪",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = cs.primary
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text("ورد اليوم", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                            Text(
                                text = "${toArabicDigits(stats.reviewedTodayCount)} من ${toArabicDigits(target)} أحاديث",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = cs.onSurface
                            )
                            if (stats.streakDays > 0) {
                                Text(
                                    text = "سلسلة الالتزام: ${toArabicDigits(stats.streakDays)} يوم",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.tertiary
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onStartWard,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = cs.primary, contentColor = cs.onPrimary),
                        modifier = Modifier.height(46.dp).testTag("home_start_ward_button"),
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
                    ) {
                        Text("ابدأ", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }

        // Due Reviews Banner
        if (stats.dueTodayCount > 0) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = extra.dueContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${toArabicDigits(stats.dueTodayCount)} مراجعات مستحقة",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = extra.dueContent
                            )
                            Text(
                                text = "راجعها الآن لتثبيت الحفظ",
                                style = MaterialTheme.typography.bodySmall,
                                color = extra.dueContent.copy(alpha = 0.85f)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Button(
                            onClick = onStartReview,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = cs.error, contentColor = cs.onError),
                            modifier = Modifier.height(44.dp).testTag("home_review_now_button"),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
                        ) {
                            Text("راجع الآن", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // 3 Modern Status Counter Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CounterTile(
                    count = stats.notStartedCount,
                    label = "جديد",
                    numberColor = cs.onSurface,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenBook(1L) }
                )
                CounterTile(
                    count = stats.learningCount + stats.reviewingCount,
                    label = "قيد الحفظ",
                    numberColor = extra.learningContent,
                    modifier = Modifier.weight(1f),
                    onClick = onStartWard
                )
                CounterTile(
                    count = stats.memorizedCount,
                    label = "محفوظ",
                    numberColor = cs.primary,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenBook(1L) }
                )
            }
        }

        // Daily Hadith card in Uthmanic Script
        if (dailyHadith != null) {
            item {
                PaperCard(
                    onClick = { onContinueReading(dailyHadith.conceptId) },
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = CircleShape, color = cs.primaryContainer, modifier = Modifier.size(32.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = cs.primary, modifier = Modifier.size(16.dp))
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "حديث اليوم • ${dailyHadith.title}",
                            style = MaterialTheme.typography.titleSmall,
                            color = cs.primary
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = dailyHadith.shortExcerpt,
                        fontFamily = UthmanicFontFamily,
                        fontWeight = resolvedWeight,
                        fontSize = 23.sp,
                        lineHeight = 44.sp,
                        color = cs.onSurface,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "الأربعون النووية • الحديث ${toArabicDigits(dailyHadith.numberInBook)} — اضغط للقراءة والتأمل",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                }
            }
        }

        // Redesigned modern الأربعون النووية feature card
        item {
            val total = stats.totalHadiths.coerceAtLeast(42)
            val progressRatio = (stats.memorizedCount.toFloat() / total).coerceIn(0f, 1f)
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = cs.surface,
                shadowElevation = if (extra.isDark) 0.dp else 2.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, cs.primary.copy(alpha = 0.14f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .clickable { onOpenBook(1L) }
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(cs.primary.copy(alpha = 0.12f), cs.secondary.copy(alpha = 0.08f))
                                )
                            )
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = cs.primary,
                            modifier = Modifier.size(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = extra.heroAccentText,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "الأربعون النووية",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = cs.onSurface
                                )
                                Surface(shape = CircleShape, color = cs.primaryContainer) {
                                    Text(
                                        text = "${toArabicDigits(total)} حديثًا",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = cs.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = "متن مضبوط بالشكل العثماني الكامل ومتاح دون اتصال",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                    }

                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "تقدّمك في الحفظ: ${toArabicDigits(stats.memorizedCount)} من ${toArabicDigits(total)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = cs.onSurfaceVariant
                            )
                            Text(
                                text = "${toArabicDigits((progressRatio * 100).toInt())}٪",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = cs.primary
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        androidx.compose.material3.LinearProgressIndicator(
                            progress = { progressRatio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(CircleShape),
                            color = cs.primary,
                            trackColor = cs.surfaceVariant
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = { onOpenBook(1L) },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = cs.primary,
                                contentColor = cs.onPrimary
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                            modifier = Modifier.fillMaxWidth().height(46.dp)
                        ) {
                            Text(
                                text = "تصفّح الكتاب كاملًا",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun CounterTile(
    count: Int,
    label: String,
    numberColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    PaperCard(
        modifier = modifier,
        cornerRadius = 20,
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 16.dp)
    ) {
        Text(
            text = toArabicDigits(count),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = numberColor
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
