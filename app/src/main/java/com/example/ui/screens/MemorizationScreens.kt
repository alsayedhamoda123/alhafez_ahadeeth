package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.catalog.HadithCatalog
import com.example.domain.engine.DiacriticOffsetMapper
import com.example.domain.engine.MemorizationModes
import com.example.domain.engine.Sm2Scheduler
import com.example.domain.model.CustomCollection
import com.example.domain.model.HadithEntry
import com.example.domain.model.HadithFontWeight
import com.example.domain.model.HomeStats
import com.example.domain.model.MemorizationMode
import com.example.domain.model.MemorizationPlan
import com.example.domain.model.MemorizationState
import com.example.domain.model.PlanStatus
import com.example.domain.model.ReadyPlanTemplate
import com.example.domain.model.ReviewQuality
import com.example.domain.model.UserProgress
import com.example.ui.components.CalmEmptyState
import com.example.ui.components.PaperCard
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StateBadge
import com.example.ui.components.toArabicDigits
import com.example.ui.theme.LocalExtraColors
import com.example.ui.theme.UthmanicFontFamily
import kotlin.math.ceil

@Composable
fun MemorizationHubScreen(
    stats: HomeStats,
    plans: List<MemorizationPlan>,
    builtInHadiths: List<HadithEntry>,
    allHadiths: List<HadithEntry>,
    customCollections: List<CustomCollection>,
    progressMap: Map<Long, UserProgress>,
    onStartSession: (List<Long>) -> Unit,
    onStartDueReview: () -> Unit,
    onCreatePlan: (MemorizationPlan) -> Unit,
    onActivateReadyPlan: (ReadyPlanTemplate) -> Unit,
    onTogglePlanStatus: (Long, PlanStatus) -> Unit,
    onDeletePlan: (Long) -> Unit,
    onOpenHadith: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val extra = LocalExtraColors.current
    var showCreatePlanSheet by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "مركز الحفظ والتسميع",
                style = MaterialTheme.typography.displaySmall,
                color = cs.primary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "تكرار متباعد ذكي (SM-2) و٤ أوضاع تفاعلية للتسميع",
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant
            )
        }

        // Hero Gradient Summary Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = extra.heroCardBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .background(Brush.linearGradient(listOf(extra.heroCardBg, extra.heroCardEnd)))
                        .padding(20.dp)
                ) {
                    Text(
                        text = "ملخص إنجازك اليوم",
                        style = MaterialTheme.typography.labelLarge,
                        color = extra.heroAccentText
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        HubMetric(toArabicDigits(stats.reviewedTodayCount), "أُنجز اليوم", extra.heroCardContent)
                        HubMetric(toArabicDigits(stats.dueTodayCount), "مستحق", extra.heroAccentText)
                        HubMetric(toArabicDigits(stats.streakDays), "أيام متتالية", extra.heroCardContent)
                        HubMetric(toArabicDigits(stats.memorizedCount), "محفوظ", extra.heroCardContent)
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                val active = plans.firstOrNull { it.status == PlanStatus.ACTIVE }
                                val pool = if (active != null && active.targetHadithIds.isNotEmpty()) {
                                    val pending = active.targetHadithIds.filter { id ->
                                        (progressMap[id]?.state ?: MemorizationState.NOT_STARTED) != MemorizationState.MEMORIZED
                                    }
                                    (pending.ifEmpty { active.targetHadithIds }).take(active.dailyTargetCount)
                                } else {
                                    val due = progressMap.values
                                        .filter { Sm2Scheduler.isDue(it, System.currentTimeMillis()) }
                                        .map { it.hadithId }
                                    val unstarted = allHadiths.filter {
                                        (progressMap[it.conceptId]?.state ?: MemorizationState.NOT_STARTED) != MemorizationState.MEMORIZED
                                    }.map { it.conceptId }
                                    (due + unstarted).distinct().take(stats.dailyTarget.coerceAtLeast(1))
                                }
                                if (pool.isNotEmpty()) onStartSession(pool)
                            },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("hub_start_ward_button"),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = extra.heroAccentText,
                                contentColor = Color(0xFF14211D)
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
                        ) {
                            Text("ابدأ ورد اليوم", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        }
                        if (stats.dueTodayCount > 0) {
                            Button(
                                onClick = onStartDueReview,
                                modifier = Modifier.height(48.dp),
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White.copy(alpha = 0.16f),
                                    contentColor = Color.White
                                ),
                                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
                            ) {
                                Text("المراجعة (${toArabicDigits(stats.dueTodayCount)})")
                            }
                        }
                    }
                }
            }
        }

        // Ready-Made Plans Section
        item {
            SectionHeader(title = "خطط جاهزة للبدء الفوري")
        }
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(HadithCatalog.readyPlans, key = { it.id }) { tpl ->
                    PaperCard(
                        modifier = Modifier.width(248.dp),
                        cornerRadius = 20,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = CircleShape, color = cs.primaryContainer) {
                                Text(
                                    text = tpl.badgeLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = cs.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = cs.secondary, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = tpl.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = cs.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = tpl.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { onActivateReadyPlan(tpl) },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = cs.primary, contentColor = cs.onPrimary),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                            modifier = Modifier.fillMaxWidth().height(42.dp)
                        ) {
                            Text("تفعيل الخطة", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }

        // Prominent Create Custom Plan Button
        item {
            Spacer(Modifier.height(4.dp))
            PrimaryActionButton(
                text = "إنشاء خطة حفظ مخصصة",
                icon = Icons.Rounded.Add,
                onClick = { showCreatePlanSheet = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("create_custom_plan_button")
            )
        }

        // User Plans Header
        item {
            Spacer(Modifier.height(2.dp))
            SectionHeader(title = "خططي (${toArabicDigits(plans.size)})")
        }

        if (plans.isEmpty()) {
            item {
                CalmEmptyState(
                    icon = Icons.Rounded.Psychology,
                    title = "لا توجد خطة مفعّلة بعد",
                    subtitle = "اختر إحدى الخطط الجاهزة بالأعلى أو صمّم خطتك الخاصة حسب الكتاب وعدد الأيام.",
                    actionLabel = "تصميم خطة جديدة",
                    onAction = { showCreatePlanSheet = true }
                )
            }
        } else {
            items(plans, key = { it.id }) { plan ->
                val doneCount = plan.targetHadithIds.count { id ->
                    progressMap[id]?.state == MemorizationState.MEMORIZED
                }
                val total = plan.targetHadithIds.size.coerceAtLeast(1)
                val ratio = (doneCount.toFloat() / total).coerceIn(0f, 1f)
                val nextDaysEstimate = ((total - doneCount) + plan.dailyTargetCount - 1) / plan.dailyTargetCount.coerceAtLeast(1)

                PaperCard(contentPadding = PaddingValues(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(plan.title, style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                            Text(
                                text = "${toArabicDigits(plan.dailyTargetCount)} أحاديث يوميًا • متبقٍ نحو ${toArabicDigits(nextDaysEstimate)} يوم",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = when (plan.status) {
                                PlanStatus.ACTIVE -> extra.memorizedContainer
                                PlanStatus.PAUSED -> extra.learningContainer
                                PlanStatus.COMPLETED -> cs.primaryContainer
                            }
                        ) {
                            Text(
                                text = plan.status.labelAr,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = when (plan.status) {
                                    PlanStatus.ACTIVE -> extra.memorizedContent
                                    PlanStatus.PAUSED -> extra.learningContent
                                    PlanStatus.COMPLETED -> cs.primary
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(CircleShape),
                        color = cs.tertiary,
                        trackColor = cs.surfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "أُتقن ${toArabicDigits(doneCount)} من ${toArabicDigits(total)} حديثًا",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    val pending = plan.targetHadithIds.filter {
                                        (progressMap[it]?.state ?: MemorizationState.NOT_STARTED) != MemorizationState.MEMORIZED
                                    }
                                    val batch = (pending.ifEmpty { plan.targetHadithIds }).take(plan.dailyTargetCount)
                                    if (batch.isNotEmpty()) onStartSession(batch)
                                },
                                shape = CircleShape,
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                                modifier = Modifier.height(40.dp)
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("تابع الحفظ", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                            }
                            TextButton(onClick = {
                                val nextStatus = if (plan.status == PlanStatus.ACTIVE) PlanStatus.PAUSED else PlanStatus.ACTIVE
                                onTogglePlanStatus(plan.id, nextStatus)
                            }) {
                                Icon(
                                    if (plan.status == PlanStatus.ACTIVE) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(if (plan.status == PlanStatus.ACTIVE) "إيقاف" else "استئناف")
                            }
                        }
                        IconButton(onClick = { onDeletePlan(plan.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف الخطة", tint = cs.onSurfaceVariant, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        if (progressMap.isNotEmpty()) {
            item {
                Spacer(Modifier.height(4.dp))
                SectionHeader(title = "أحاديث قيد المراجعة والحفظ")
            }
            val tracked = allHadiths.filter {
                val st = progressMap[it.conceptId]?.state ?: MemorizationState.NOT_STARTED
                st != MemorizationState.NOT_STARTED
            }.take(8)
            items(tracked, key = { it.conceptId }) { h ->
                val p = progressMap[h.conceptId] ?: UserProgress(h.conceptId)
                PaperCard(
                    onClick = { onOpenHadith(h.conceptId) },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${toArabicDigits(h.numberInBook)}. ${h.title}",
                                style = MaterialTheme.typography.titleSmall,
                                color = cs.onSurface
                            )
                            Text(
                                text = if (p.intervalDays > 0) "فاصل المراجعة: ${toArabicDigits(p.intervalDays)} يوم • مراجعات: ${toArabicDigits(p.reviewCount)}"
                                else "مراجعة قريبة مطلوبة",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                        StateBadge(state = p.state)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showCreatePlanSheet) {
        CreatePlanDialog(
            allHadiths = builtInHadiths.ifEmpty { allHadiths },
            customCollections = customCollections,
            onDismiss = { showCreatePlanSheet = false },
            onConfirm = { plan ->
                onCreatePlan(plan)
                showCreatePlanSheet = false
            }
        )
    }
}

@Composable
private fun HubMetric(value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color.copy(alpha = 0.85f)
        )
    }
}

private data class PlanSourceOption(
    val key: String,
    val label: String,
    val hadithIds: List<Long>
)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CreatePlanDialog(
    allHadiths: List<HadithEntry>,
    customCollections: List<CustomCollection> = emptyList(),
    onDismiss: () -> Unit,
    onConfirm: (MemorizationPlan) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val sources = remember(allHadiths, customCollections) {
        val numberToId = allHadiths.associate { it.numberInBook to it.conceptId }
        buildList {
            add(PlanSourceOption("book_nawawi", "الأربعون النووية (${toArabicDigits(allHadiths.size)})", allHadiths.map { it.conceptId }))
            HadithCatalog.readyCollections.forEach { tpl ->
                val ids = tpl.hadithNumbers.mapNotNull { numberToId[it] }
                if (ids.isNotEmpty()) add(PlanSourceOption("ready_${tpl.id}", tpl.name, ids))
            }
            customCollections.filter { it.hadithIds.isNotEmpty() }.forEach { col ->
                add(PlanSourceOption("col_${col.id}", col.name, col.hadithIds))
            }
        }
    }

    var selectedSourceKey by remember { mutableStateOf(sources.firstOrNull()?.key ?: "book_nawawi") }
    val activeSource = sources.firstOrNull { it.key == selectedSourceKey } ?: sources.first()
    val poolSize = activeSource.hadithIds.size.coerceAtLeast(1)

    // Mode: 0 = By Total Days ("أريد إنهاؤها في X يوم"), 1 = By Daily Count
    var paceMode by remember { mutableIntStateOf(0) }
    var targetDays by remember { mutableFloatStateOf(30f) }
    var dailyTarget by remember { mutableFloatStateOf(2f) }
    var rangeLimit by remember(selectedSourceKey) { mutableIntStateOf(poolSize) }
    var weekdays by remember { mutableStateOf(setOf(1, 2, 3, 4, 5, 6, 7)) }
    var title by remember(selectedSourceKey) { mutableStateOf("خطة حفظ ${activeSource.label.substringBefore(" (")}") }

    val selectedIds = activeSource.hadithIds.take(rangeLimit.coerceIn(1, poolSize))
    val computedDaily = if (paceMode == 0) {
        ceil(selectedIds.size.toFloat() / targetDays.coerceAtLeast(1f)).toInt().coerceIn(1, selectedIds.size.coerceAtLeast(1))
    } else {
        dailyTarget.toInt().coerceIn(1, 15)
    }
    val computedDays = if (paceMode == 0) {
        targetDays.toInt().coerceAtLeast(1)
    } else {
        ceil(selectedIds.size.toFloat() / computedDaily.coerceAtLeast(1)).toInt()
    }

    val dayNames = listOf(1 to "س", 2 to "ح", 3 to "ن", 4 to "ث", 5 to "ر", 6 to "خ", 7 to "ج")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = cs.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "تصميم خطة حفظ مخصصة",
                style = MaterialTheme.typography.headlineSmall,
                color = cs.primary
            )
            Text(
                text = "اختر الكتاب أو المجموعة، وحدّد المدة المناسبة لك ليتكفّل التطبيق بتقسيم الورد اليومي.",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant
            )

            // 1. Source Book / Collection
            Text("١. اختر الكتاب أو المجموعة", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                sources.forEach { src ->
                    FilterChip(
                        selected = selectedSourceKey == src.key,
                        onClick = { selectedSourceKey = src.key },
                        shape = CircleShape,
                        label = { Text(src.label, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = cs.primary,
                            selectedLabelColor = cs.onPrimary
                        )
                    )
                }
            }

            // 2. Range quick pick
            if (poolSize > 10) {
                Text(
                    text = "٢. عدد الأحاديث (${toArabicDigits(selectedIds.size)} من ${toArabicDigits(poolSize)})",
                    style = MaterialTheme.typography.titleSmall,
                    color = cs.onSurface
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(10, 20, poolSize).distinct().forEach { count ->
                        FilterChip(
                            selected = rangeLimit == count,
                            onClick = { rangeLimit = count },
                            shape = CircleShape,
                            label = {
                                Text(if (count == poolSize) "الكل (${toArabicDigits(poolSize)})" else "أول ${toArabicDigits(count)}")
                            }
                        )
                    }
                }
            }

            // 3. Smart Pace Switcher: By Days OR By Daily Target
            Text("٣. حدّد وتيرة الحفظ", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = paceMode == 0,
                    onClick = { paceMode = 0 },
                    shape = CircleShape,
                    label = { Text("حسب مدة الإتمام (بالأيام)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = cs.primaryContainer,
                        selectedLabelColor = cs.primary
                    )
                )
                FilterChip(
                    selected = paceMode == 1,
                    onClick = { paceMode = 1 },
                    shape = CircleShape,
                    label = { Text("حسب الورد اليومي") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = cs.primaryContainer,
                        selectedLabelColor = cs.primary
                    )
                )
            }

            if (paceMode == 0) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(7, 14, 21, 30, 42, 60).forEach { d ->
                        FilterChip(
                            selected = targetDays.toInt() == d,
                            onClick = { targetDays = d.toFloat() },
                            shape = CircleShape,
                            label = { Text("${toArabicDigits(d)} يومًا") }
                        )
                    }
                }
                Slider(
                    value = targetDays,
                    onValueChange = { targetDays = it },
                    valueRange = 3f..90f
                )
            } else {
                Text("الورد اليومي: ${toArabicDigits(dailyTarget.toInt())} أحاديث", style = MaterialTheme.typography.bodyMedium, color = cs.primary)
                Slider(
                    value = dailyTarget,
                    onValueChange = { dailyTarget = it },
                    valueRange = 1f..10f,
                    steps = 8
                )
            }

            // 4. Active Weekdays
            Text("٤. أيام الحفظ الأسبوعية", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                dayNames.forEach { (id, label) ->
                    FilterChip(
                        selected = id in weekdays,
                        onClick = {
                            weekdays = if (id in weekdays && weekdays.size > 1) weekdays - id else weekdays + id
                        },
                        shape = CircleShape,
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = cs.primaryContainer,
                            selectedLabelColor = cs.primary
                        )
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("اسم الخطة") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Live Emerald Summary Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = cs.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "ملخص خطتك",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = cs.primary
                        )
                        Text(
                            text = "${toArabicDigits(selectedIds.size)} حديثًا • وردك اليومي: ${toArabicDigits(computedDaily)} أحاديث",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onPrimaryContainer
                        )
                    }
                    Surface(shape = CircleShape, color = cs.primary) {
                        Text(
                            text = "${toArabicDigits(computedDays)} يومًا",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = cs.onPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            PrimaryActionButton(
                text = "اعتماد وبدء الخطة",
                enabled = title.trim().isNotEmpty() && selectedIds.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    onConfirm(
                        MemorizationPlan(
                            title = title.trim(),
                            description = "${toArabicDigits(selectedIds.size)} حديثًا في ${toArabicDigits(computedDays)} يومًا",
                            bookId = 1L,
                            targetHadithIds = selectedIds,
                            dailyTargetCount = computedDaily,
                            activeWeekdays = weekdays
                        )
                    )
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MemorizationSessionScreen(
    hadiths: List<HadithEntry>,
    progressMap: Map<Long, UserProgress>,
    showDiacritics: Boolean,
    fontWeight: HadithFontWeight = HadithFontWeight.REGULAR,
    onBack: () -> Unit,
    onRateHadith: (hadithId: Long, quality: ReviewQuality, mode: MemorizationMode) -> String,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val extra = LocalExtraColors.current
    val resolvedWeight = FontWeight(fontWeight.weightInt)

    var currentIndex by remember { mutableIntStateOf(0) }
    var mode by remember { mutableStateOf(MemorizationMode.WORD_BY_WORD) }
    var revealed by remember(currentIndex, mode) { mutableStateOf(false) }
    var clozeLevel by remember { mutableIntStateOf(1) }
    var revealedWordIndices by remember(currentIndex, clozeLevel, mode) { mutableStateOf(setOf<Int>()) }
    var wbwCount by remember(currentIndex, mode) { mutableIntStateOf(0) }
    var sessionDone by remember { mutableStateOf(false) }
    var lastFeedback by remember { mutableStateOf<String?>(null) }
    var ratedCount by remember { mutableIntStateOf(0) }
    var retryQueue by remember { mutableStateOf(hadiths) }

    if (retryQueue.isEmpty() || sessionDone) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(cs.background)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = cs.tertiary,
                modifier = Modifier.size(68.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text("أحسنت! اكتملت الجلسة", style = MaterialTheme.typography.headlineMedium, color = cs.primary)
            Spacer(Modifier.height(6.dp))
            Text(
                text = "تم تقييم ${toArabicDigits(ratedCount)} مراجعات وتحديث جدول التكرار المتباعد بنجاح.",
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            lastFeedback?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, style = MaterialTheme.typography.labelLarge, color = cs.tertiary)
            }
            Spacer(Modifier.height(24.dp))
            PrimaryActionButton(text = "العودة", onClick = onBack, modifier = Modifier.fillMaxWidth())
        }
        return
    }

    val safeIndex = currentIndex.coerceIn(0, retryQueue.lastIndex)
    val hadith = retryQueue[safeIndex]
    val progress = progressMap[hadith.conceptId] ?: UserProgress(hadith.conceptId)
    val displayBody = remember(hadith.textDisplay, showDiacritics) {
        if (showDiacritics) hadith.textDisplay else DiacriticOffsetMapper.stripDiacritics(hadith.textDisplay)
    }
    val allWords = remember(displayBody) {
        displayBody.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
            }
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "جلسة الحفظ والتسميع",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "${toArabicDigits(safeIndex + 1)} من ${toArabicDigits(retryQueue.size)} • الحديث ${toArabicDigits(hadith.numberInBook)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(48.dp))
        }

        LinearProgressIndicator(
            progress = { ((safeIndex + 1).toFloat() / retryQueue.size.coerceAtLeast(1)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(6.dp)
                .clip(CircleShape),
            color = cs.primary,
            trackColor = cs.surfaceVariant
        )

        // 4 Training mode chips (scrollable cleanly)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(MemorizationMode.entries) { m ->
                FilterChip(
                    selected = mode == m,
                    onClick = { mode = m },
                    shape = CircleShape,
                    label = { Text(m.labelAr, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = cs.primary,
                        selectedLabelColor = cs.onPrimary
                    )
                )
            }
        }

        // Prompt Card
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PaperCard(contentPadding = PaddingValues(20.dp)) {
                    Text(
                        text = hadith.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = cs.primary
                    )
                    if (hadith.narratorIntro.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (showDiacritics) hadith.narratorIntro else DiacriticOffsetMapper.stripDiacritics(hadith.narratorIntro),
                            fontFamily = UthmanicFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 19.sp,
                            color = cs.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = cs.outline)
                    Spacer(Modifier.height(14.dp))

                    when {
                        revealed -> {
                            Text(
                                text = displayBody,
                                fontFamily = UthmanicFontFamily,
                                fontWeight = resolvedWeight,
                                fontSize = 27.sp,
                                lineHeight = 54.sp,
                                color = cs.onSurface
                            )
                        }
                        mode == MemorizationMode.WORD_BY_WORD -> {
                            val clamped = wbwCount.coerceIn(0, allWords.size)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "اضغط «الكلمة التالية» لإظهار الحديث كلمةً بكلمة",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.onSurfaceVariant
                                )
                                Surface(shape = CircleShape, color = cs.primaryContainer) {
                                    Text(
                                        text = "${toArabicDigits(clamped)} / ${toArabicDigits(allWords.size)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = cs.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { clamped.toFloat() / allWords.size.coerceAtLeast(1) },
                                modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                                color = cs.secondary,
                                trackColor = cs.surfaceVariant
                            )
                            Spacer(Modifier.height(14.dp))
                            if (clamped == 0) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Rounded.TouchApp, contentDescription = null, tint = cs.primary, modifier = Modifier.size(38.dp))
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = "ابدأ التسميع ثم اضغط زر «الكلمة التالية» للتأكد كلمة بكلمة",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = cs.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            } else {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    allWords.take(clamped).forEachIndexed { idx, w ->
                                        val isLatest = idx == clamped - 1
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isLatest) cs.primaryContainer else Color.Transparent
                                        ) {
                                            Text(
                                                text = w,
                                                fontFamily = UthmanicFontFamily,
                                                fontWeight = resolvedWeight,
                                                fontSize = 27.sp,
                                                lineHeight = 50.sp,
                                                color = if (isLatest) cs.primary else cs.onSurface,
                                                modifier = Modifier.padding(horizontal = if (isLatest) 6.dp else 1.dp)
                                            )
                                        }
                                    }
                                    if (clamped < allWords.size) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = cs.surfaceVariant,
                                            border = BorderStroke(1.dp, cs.primary.copy(alpha = 0.25f)),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { wbwCount = (clamped + 1).coerceAtMost(allWords.size) }
                                        ) {
                                            Text(
                                                text = "  • • •  ",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = cs.primary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        mode == MemorizationMode.HIDE_REVEAL -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VisibilityOff,
                                    contentDescription = null,
                                    tint = cs.onSurfaceVariant,
                                    modifier = Modifier.size(38.dp)
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = "سمّع الحديث غيبًا، ثم اضغط «إظهار النص» للمراجعة الذاتية.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = cs.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        mode == MemorizationMode.CLOZE -> {
                            val words = remember(displayBody, clozeLevel) {
                                MemorizationModes.buildClozeWords(displayBody, clozeLevel)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("اضغط على الفراغ لإظهار الكلمة", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    listOf(1 to "سهل", 2 to "متوسط", 3 to "صعب").forEach { (lvl, lbl) ->
                                        FilterChip(
                                            selected = clozeLevel == lvl,
                                            onClick = { clozeLevel = lvl },
                                            shape = CircleShape,
                                            label = { Text(lbl, style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                words.forEach { w ->
                                    val isBlank = w.isHidden && w.index !in revealedWordIndices
                                    if (isBlank) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = cs.primaryContainer,
                                            border = BorderStroke(1.dp, cs.primary.copy(alpha = 0.35f)),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { revealedWordIndices = revealedWordIndices + w.index }
                                        ) {
                                            Text(
                                                text = "ـــــ",
                                                fontFamily = UthmanicFontFamily,
                                                fontWeight = resolvedWeight,
                                                fontSize = 24.sp,
                                                color = cs.primary,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = w.text,
                                            fontFamily = UthmanicFontFamily,
                                            fontWeight = resolvedWeight,
                                            fontSize = 26.sp,
                                            lineHeight = 48.sp,
                                            color = if (w.isHidden) cs.tertiary else cs.onSurface
                                        )
                                    }
                                }
                            }
                        }
                        mode == MemorizationMode.FIRST_WORDS -> {
                            val hints = remember(displayBody) {
                                MemorizationModes.buildFirstWordsHints(displayBody, wordsPerClause = 2)
                            }
                            Text("أوائل الجمل للتلميح:", style = MaterialTheme.typography.labelMedium, color = cs.primary)
                            Spacer(Modifier.height(8.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                hints.forEach { hint ->
                                    Text(
                                        text = "• $hint",
                                        fontFamily = UthmanicFontFamily,
                                        fontWeight = resolvedWeight,
                                        fontSize = 26.sp,
                                        lineHeight = 44.sp,
                                        color = cs.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            lastFeedback?.let { msg ->
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = extra.memorizedContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelLarge,
                            color = extra.memorizedContent,
                            modifier = Modifier.padding(14.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Bottom Controls
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = cs.surface,
            border = BorderStroke(1.dp, cs.outline)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!revealed && mode == MemorizationMode.WORD_BY_WORD && wbwCount < allWords.size) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PrimaryActionButton(
                            text = "الكلمة التالية",
                            icon = Icons.Rounded.TouchApp,
                            onClick = {
                                val next = (wbwCount + 1).coerceAtMost(allWords.size)
                                wbwCount = next
                                if (next >= allWords.size) revealed = true
                            },
                            modifier = Modifier.weight(1f).testTag("session_next_word_button")
                        )
                        OutlinedButton(
                            onClick = { wbwCount = (wbwCount - 1).coerceAtLeast(0) },
                            enabled = wbwCount > 0,
                            shape = CircleShape,
                            modifier = Modifier.height(52.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "رجوع كلمة", modifier = Modifier.size(18.dp))
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = {
                            val next = (wbwCount + 3).coerceAtMost(allWords.size)
                            wbwCount = next
                            if (next >= allWords.size) revealed = true
                        }) {
                            Text("إظهار ٣ كلمات")
                        }
                        TextButton(onClick = { revealed = true }) {
                            Text("إظهار الكل والتقييم")
                        }
                    }
                } else if (!revealed) {
                    PrimaryActionButton(
                        text = "إظهار النص وتقييم حفظي",
                        icon = Icons.Rounded.Visibility,
                        onClick = { revealed = true },
                        modifier = Modifier.fillMaxWidth().testTag("session_reveal_button")
                    )
                } else {
                    Text(
                        text = "كيف كان استرجاعك للحديث؟",
                        style = MaterialTheme.typography.labelLarge,
                        color = cs.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val styles = listOf(
                            ReviewQuality.AGAIN to (extra.dueContainer to extra.dueContent),
                            ReviewQuality.HARD to (extra.learningContainer to extra.learningContent),
                            ReviewQuality.GOOD to (cs.primaryContainer to cs.primary),
                            ReviewQuality.EASY to (extra.memorizedContainer to extra.memorizedContent)
                        )
                        styles.forEach { (q, colors) ->
                            val preview = Sm2Scheduler.previewLabel(progress, q)
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = colors.first,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(64.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        val dueLabel = onRateHadith(hadith.conceptId, q, mode)
                                        lastFeedback = "«${hadith.title}» — $dueLabel"
                                        ratedCount++
                                        if (q == ReviewQuality.AGAIN) {
                                            retryQueue = retryQueue + hadith
                                        }
                                        if (safeIndex + 1 >= retryQueue.size) {
                                            sessionDone = true
                                        } else {
                                            currentIndex = safeIndex + 1
                                        }
                                    }
                                    .testTag("sm2_rate_${q.name.lowercase()}")
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                ) {
                                    Text(
                                        text = q.labelAr,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = colors.second,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = preview,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.second.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
