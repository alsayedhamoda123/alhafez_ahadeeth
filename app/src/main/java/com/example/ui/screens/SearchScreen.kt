package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.MemorizationState
import com.example.domain.model.SearchFilter
import com.example.domain.model.SearchResults
import com.example.domain.model.UserProgress
import com.example.ui.components.CalmEmptyState
import com.example.ui.components.PaperCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StateBadge
import com.example.ui.components.toArabicDigits
import com.example.ui.theme.AmiriFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    query: String,
    filter: SearchFilter,
    history: List<String>,
    results: SearchResults,
    progressMap: Map<Long, UserProgress>,
    onQueryChange: (String) -> Unit,
    onSubmitQuery: (String) -> Unit,
    onUpdateFilter: (SearchFilter) -> Unit,
    onClearHistory: () -> Unit,
    onOpenHadith: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
            }
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("ابحث بكلمة أو عبارة أو رقم الحديث...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "مسح")
                        }
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            )
        }

        // Filters
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = filter.stateFilter == null,
                    onClick = { onUpdateFilter(filter.copy(stateFilter = null)) },
                    label = { Text("الكل") }
                )
            }
            listOf(
                MemorizationState.NOT_STARTED,
                MemorizationState.LEARNING,
                MemorizationState.MEMORIZED,
                MemorizationState.REVIEWING
            ).forEach { st ->
                item {
                    FilterChip(
                        selected = filter.stateFilter == st,
                        onClick = {
                            onUpdateFilter(filter.copy(stateFilter = if (filter.stateFilter == st) null else st))
                        },
                        label = { Text(st.labelAr) }
                    )
                }
            }
            item {
                FilterChip(
                    selected = filter.includeNotes,
                    onClick = { onUpdateFilter(filter.copy(includeNotes = !filter.includeNotes)) },
                    label = { Text("الملاحظات") }
                )
            }
            item {
                FilterChip(
                    selected = filter.includeVocab,
                    onClick = { onUpdateFilter(filter.copy(includeVocab = !filter.includeVocab)) },
                    label = { Text("المفردات") }
                )
            }
        }

        if (query.isBlank()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "يدعم البحث العربي المحلي دون إنترنت، ويتسامح مع التشكيل والهمزات والتاء المربوطة/الهاء، كما يدعم البحث برقم الحديث.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                }
                if (history.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "عمليات البحث السابقة",
                            actionLabel = "مسح السجل",
                            onAction = onClearHistory
                        )
                    }
                    item {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            history.forEach { q ->
                                PaperCard(
                                    cornerRadius = 16,
                                    onClick = { onSubmitQuery(q) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(14.dp), tint = cs.onSurfaceVariant)
                                        Spacer(Modifier.width(6.dp))
                                        Text(q, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else if (results.hadiths.isEmpty() && results.notes.isEmpty() && results.vocabulary.isEmpty()) {
            CalmEmptyState(
                icon = Icons.Rounded.Search,
                title = "لم نجد نتائج مطابقة",
                subtitle = "جرّب كلمة أقصر أو رقم الحديث (مثل: 1 أو النيات أو النصيحة)."
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (results.hadiths.isNotEmpty()) {
                    item {
                        SectionHeader(title = "الأحاديث (${toArabicDigits(results.hadiths.size)})")
                    }
                    items(results.hadiths, key = { "h_${it.conceptId}" }) { h ->
                        val st = progressMap[h.conceptId]?.state ?: MemorizationState.NOT_STARTED
                        PaperCard(
                            onClick = {
                                onSubmitQuery(query)
                                onOpenHadith(h.conceptId)
                            },
                            contentPadding = PaddingValues(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${toArabicDigits(h.numberInBook)}. ${h.title}",
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.weight(1f)
                                )
                                StateBadge(state = st)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = h.shortExcerpt,
                                fontFamily = AmiriFontFamily,
                                fontSize = 18.sp,
                                lineHeight = 30.sp,
                                color = cs.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (results.notes.isNotEmpty()) {
                    item { SectionHeader(title = "في ملاحظاتي (${toArabicDigits(results.notes.size)})") }
                    items(results.notes, key = { "n_${it.id}" }) { n ->
                        PaperCard(onClick = { onOpenHadith(n.hadithId) }, contentPadding = PaddingValues(14.dp)) {
                            Text(n.noteText, style = MaterialTheme.typography.bodyMedium)
                            n.snippet?.let {
                                Text("«$it»", fontFamily = AmiriFontFamily, fontSize = 16.sp, color = cs.primary)
                            }
                        }
                    }
                }

                if (results.vocabulary.isNotEmpty()) {
                    item { SectionHeader(title = "في مفرداتي (${toArabicDigits(results.vocabulary.size)})") }
                    items(results.vocabulary, key = { "v_${it.id}" }) { v ->
                        PaperCard(onClick = { onOpenHadith(v.hadithId) }, contentPadding = PaddingValues(14.dp)) {
                            Text(v.word, fontFamily = AmiriFontFamily, fontSize = 20.sp, color = cs.primary)
                            Text(v.meaning, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
