package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FormatColorFill
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.catalog.HadithCatalog
import com.example.domain.model.CustomCollection
import com.example.domain.model.CustomHadithDraft
import com.example.domain.model.FavoriteFolder
import com.example.domain.model.HadithEntry
import com.example.domain.model.HighlightSpan
import com.example.domain.model.NoteEntry
import com.example.domain.model.ReadyCollectionTemplate
import com.example.domain.model.UserVocabEntry
import com.example.ui.components.CalmEmptyState
import com.example.ui.components.PaperCard
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.toArabicDigits
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalExtraColors
import com.example.ui.theme.resolveHighlightColor

private data class LibraryTabSpec(
    val title: String,
    val count: Int,
    val icon: ImageVector,
    val accent: Color,
    val softBg: Color
)

@Composable
fun MyLibraryScreen(
    builtInHadiths: List<HadithEntry>,
    allHadiths: List<HadithEntry>,
    favoriteIds: Set<Long>,
    folders: List<FavoriteFolder>,
    customCollections: List<CustomCollection>,
    notes: List<NoteEntry>,
    highlights: List<HighlightSpan>,
    vocabulary: List<UserVocabEntry>,
    onOpenHadith: (Long) -> Unit,
    onOpenCollection: (Long) -> Unit,
    onOpenReadyCollection: (ReadyCollectionTemplate) -> Unit,
    onActivateReadyCollection: (ReadyCollectionTemplate) -> Unit,
    onCreateCollectionWithHadiths: (name: String, desc: String, existingIds: List<Long>, newDrafts: List<CustomHadithDraft>) -> Unit,
    onDeleteCollection: (Long) -> Unit,
    onToggleFavorite: (Long, Boolean) -> Unit,
    onCreateFolder: (String) -> Unit,
    onDeleteFolder: (Long) -> Unit,
    onAddNote: (hadithId: Long, text: String, tag: String) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onDeleteHighlight: (Long) -> Unit,
    onDeleteVocab: (Long) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val extra = LocalExtraColors.current
    var tabIndex by remember { mutableIntStateOf(0) } // 0=المفضلة, 1=المجموعات, 2=الملاحظات, 3=المفردات, 4=التظليلات
    var filterQuery by remember { mutableStateOf("") }
    var showFolderDialog by remember { mutableStateOf(false) }
    var showCreateCollectionSheet by remember { mutableStateOf(false) }
    var showAddNoteSheet by remember { mutableStateOf(false) }

    val hadithMap = remember(allHadiths) { allHadiths.associateBy { it.conceptId } }

    val tabs = listOf(
        LibraryTabSpec("المفضلة", favoriteIds.size, Icons.Rounded.Favorite, Color(0xFFC2415B), Color(0xFFFDECEF)),
        LibraryTabSpec("المجموعات", customCollections.size + HadithCatalog.readyCollections.size, Icons.Rounded.CollectionsBookmark, Color(0xFF0E5A4C), Color(0xFFE4F2EE)),
        LibraryTabSpec("الملاحظات", notes.size, Icons.Rounded.EditNote, Color(0xFFB7791F), Color(0xFFFCF3E1)),
        LibraryTabSpec("المفردات", vocabulary.size, Icons.Rounded.Translate, Color(0xFF2B6CB0), Color(0xFFE8F1FB)),
        LibraryTabSpec("التظليلات", highlights.size, Icons.Rounded.FormatColorFill, Color(0xFF6B46C1), Color(0xFFF1EBFA))
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background)
    ) {
        // Modern Header + Search Bar
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            Text(
                text = "مكتبتي",
                style = MaterialTheme.typography.displaySmall,
                color = cs.primary
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "مفضلتك ومجموعاتك وملاحظاتك ومفرداتك وتظليلاتك في مكان واحد",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = filterQuery,
                onValueChange = { filterQuery = it },
                placeholder = { Text("ابحث داخل مكتبتي...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = cs.onSurfaceVariant) },
                singleLine = true,
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Colorful Modern Pill Tabs
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(tabs) { idx, spec ->
                val selected = tabIndex == idx
                val bgColor = when {
                    selected -> spec.accent
                    extra.isDark -> spec.accent.copy(alpha = 0.22f)
                    else -> spec.softBg
                }
                val contentColor = when {
                    selected -> Color.White
                    extra.isDark -> Color.White.copy(alpha = 0.9f)
                    else -> spec.accent
                }

                Surface(
                    shape = CircleShape,
                    color = bgColor,
                    border = if (selected) null else BorderStroke(1.dp, spec.accent.copy(alpha = 0.22f)),
                    modifier = Modifier
                        .height(44.dp)
                        .clip(CircleShape)
                        .clickable { tabIndex = idx }
                        .testTag("my_library_tab_$idx")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = spec.icon,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = spec.title,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = contentColor
                        )
                        Surface(
                            shape = CircleShape,
                            color = if (selected) Color.White.copy(alpha = 0.24f) else spec.accent.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = toArabicDigits(spec.count),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = contentColor,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        AnimatedContent(
            targetState = tabIndex,
            transitionSpec = { fadeIn(tween(170)) togetherWith fadeOut(tween(120)) },
            label = "my_library_tab_content",
            modifier = Modifier.weight(1f)
        ) { currentTab ->
            when (currentTab) {
                0 -> {
                    // FAVORITES
                    val favHadiths = allHadiths.filter {
                        it.conceptId in favoriteIds &&
                            (filterQuery.isBlank() || it.title.contains(filterQuery) || it.textDisplay.contains(filterQuery))
                    }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            SectionHeader(
                                title = "مجلدات المفضلة",
                                actionLabel = "+ مجلد",
                                onAction = { showFolderDialog = true }
                            )
                        }
                        items(folders, key = { "folder_${it.id}" }) { folder ->
                            PaperCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = Color(0xFFFDECEF),
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, tint = Color(0xFFC2415B), modifier = Modifier.size(20.dp))
                                            }
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text(folder.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                            Text("${toArabicDigits(folder.hadithCount)} أحاديث", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                                        }
                                    }
                                    IconButton(onClick = { onDeleteFolder(folder.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف المجلد", tint = cs.onSurfaceVariant, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }

                        item {
                            Spacer(Modifier.height(4.dp))
                            SectionHeader(title = "الأحاديث المفضلة")
                        }
                        if (favHadiths.isEmpty()) {
                            item {
                                CalmEmptyState(
                                    icon = Icons.Rounded.BookmarkBorder,
                                    title = "لا توجد أحاديث مفضلة بعد",
                                    subtitle = "اضغط على رمز القلب داخل أي حديث ليظهر هنا للرجوع السريع."
                                )
                            }
                        } else {
                            items(favHadiths, key = { it.conceptId }) { h ->
                                PaperCard(
                                    onClick = { onOpenHadith(h.conceptId) },
                                    contentPadding = PaddingValues(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${toArabicDigits(h.numberInBook)}. ${h.title}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                            Text(h.chapterTitle, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                                        }
                                        TextButton(onClick = { onToggleFavorite(h.conceptId, false) }) {
                                            Text("إزالة", color = cs.error)
                                        }
                                    }
                                }
                            }
                        }
                        item { Spacer(Modifier.height(14.dp)) }
                    }
                }

                1 -> {
                    // COLLECTIONS (Moved from Books + Redesigned Modern Cards)
                    val filteredReady = HadithCatalog.readyCollections.filter {
                        filterQuery.isBlank() || it.name.contains(filterQuery) || it.description.contains(filterQuery)
                    }
                    val filteredCustom = customCollections.filter {
                        filterQuery.isBlank() || it.name.contains(filterQuery) || it.description.contains(filterQuery)
                    }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            PrimaryActionButton(
                                text = "إنشاء مجموعة حديث جديدة (أو AI JSON)",
                                icon = Icons.Rounded.Add,
                                onClick = { showCreateCollectionSheet = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("create_collection_button")
                            )
                        }

                        item {
                            SectionHeader(title = "مجموعاتي الخاصة (${toArabicDigits(filteredCustom.size)})")
                        }

                        if (filteredCustom.isEmpty()) {
                            item {
                                CalmEmptyState(
                                    icon = Icons.Rounded.CollectionsBookmark,
                                    title = "لا توجد مجموعات خاصة بعد",
                                    subtitle = "أنشئ مجموعة عن التوبة أو الأخلاق واختر أحاديثها من الكتاب أو استوردها بصيغة JSON عبر الذكاء الاصطناعي.",
                                    actionLabel = "إنشاء مجموعة الآن",
                                    onAction = { showCreateCollectionSheet = true }
                                )
                            }
                        } else {
                            items(filteredCustom, key = { "col_${it.id}" }) { collection ->
                                PaperCard(
                                    onClick = { onOpenCollection(collection.id) },
                                    contentPadding = PaddingValues(16.dp),
                                    modifier = Modifier.testTag("custom_collection_${collection.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = cs.primaryContainer,
                                                modifier = Modifier.size(46.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(Icons.Rounded.CollectionsBookmark, contentDescription = null, tint = cs.primary, modifier = Modifier.size(22.dp))
                                                }
                                            }
                                            Spacer(Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(collection.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = cs.onSurface)
                                                if (collection.description.isNotBlank()) {
                                                    Text(
                                                        text = collection.description,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = cs.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Text(
                                                    text = "${toArabicDigits(collection.hadithIds.size)} أحاديث",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = cs.primary
                                                )
                                            }
                                        }
                                        IconButton(onClick = { onDeleteCollection(collection.id) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "حذف المجموعة",
                                                tint = cs.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Spacer(Modifier.height(4.dp))
                            SectionHeader(title = "مجموعات موضوعية جاهزة (${toArabicDigits(filteredReady.size)})")
                        }

                        items(filteredReady, key = { it.id }) { tpl ->
                            val accent = Color(tpl.accentColorHex)
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = cs.surface,
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.22f)),
                                shadowElevation = if (extra.isDark) 0.dp else 1.5.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Brush.linearGradient(listOf(accent, accent.copy(alpha = 0.80f))))
                                            .padding(horizontal = 16.dp, vertical = 14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = Color.White.copy(alpha = 0.18f),
                                                    modifier = Modifier.size(40.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(Icons.Rounded.CollectionsBookmark, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                                    }
                                                }
                                                Spacer(Modifier.width(12.dp))
                                                Text(
                                                    text = tpl.name,
                                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = Color.White
                                                )
                                            }
                                            Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.22f)) {
                                                Text(
                                                    text = "${toArabicDigits(tpl.hadithNumbers.size)} أحاديث",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = tpl.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = cs.onSurfaceVariant
                                        )
                                        Spacer(Modifier.height(12.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = { onOpenReadyCollection(tpl) },
                                                shape = CircleShape,
                                                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                                                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                                                modifier = Modifier.weight(1f).height(42.dp)
                                            ) {
                                                Text("تصفّح المجموعة", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                            }
                                            OutlinedButton(
                                                onClick = { onActivateReadyCollection(tpl) },
                                                shape = CircleShape,
                                                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = accent),
                                                modifier = Modifier.height(42.dp)
                                            ) {
                                                Text("حفظ في مجموعاتي", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item { Spacer(Modifier.height(14.dp)) }
                    }
                }

                2 -> {
                    // NOTES (With New "+ ملاحظة جديدة" button & sheet)
                    val filtered = notes.filter {
                        filterQuery.isBlank() || it.noteText.contains(filterQuery) || (it.snippet?.contains(filterQuery) == true)
                    }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            PrimaryActionButton(
                                text = "إضافة ملاحظة جديدة",
                                icon = Icons.Rounded.Add,
                                containerColor = Color(0xFFB7791F),
                                contentColor = Color.White,
                                onClick = { showAddNoteSheet = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("add_note_button")
                            )
                        }
                        if (filtered.isEmpty()) {
                            item {
                                CalmEmptyState(
                                    icon = Icons.Rounded.EditNote,
                                    title = "لا توجد ملاحظات بعد",
                                    subtitle = "اضغط «إضافة ملاحظة جديدة» بالأعلى، أو حدّد أي عبارة داخل القارئ لإضافة فائدتك."
                                )
                            }
                        } else {
                            items(filtered, key = { it.id }) { n ->
                                val h = hadithMap[n.hadithId]
                                PaperCard(
                                    onClick = { onOpenHadith(n.hadithId) },
                                    borderColor = Color(0xFFB7791F).copy(alpha = 0.25f),
                                    contentPadding = PaddingValues(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Surface(shape = CircleShape, color = Color(0xFFFCF3E1)) {
                                                    Text(
                                                        text = n.tag,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = Color(0xFF9C6515),
                                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                                    )
                                                }
                                                Text(
                                                    text = if (h != null) "الحديث ${toArabicDigits(h.numberInBook)} • ${h.title}" else "حديث #${n.hadithId}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = cs.primary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            if (!n.snippet.isNullOrBlank()) {
                                                Spacer(Modifier.height(6.dp))
                                                Text("«${n.snippet}»", fontFamily = AmiriFontFamily, fontSize = 17.sp, color = cs.onSurfaceVariant)
                                            }
                                            Spacer(Modifier.height(6.dp))
                                            Text(n.noteText, style = MaterialTheme.typography.bodyMedium, color = cs.onSurface)
                                        }
                                        IconButton(onClick = { onDeleteNote(n.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف الملاحظة", tint = cs.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                        item { Spacer(Modifier.height(14.dp)) }
                    }
                }

                3 -> {
                    // VOCABULARY
                    val filtered = vocabulary.filter {
                        filterQuery.isBlank() || it.word.contains(filterQuery) || it.meaning.contains(filterQuery)
                    }
                    if (filtered.isEmpty()) {
                        CalmEmptyState(
                            icon = Icons.Rounded.Translate,
                            title = "معجم مفرداتك فارغ",
                            subtitle = "اضغط على أي كلمة داخل الحديث لإضافة معناها والرجوع إليه في أي وقت."
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filtered, key = { it.id }) { v ->
                                val h = hadithMap[v.hadithId]
                                PaperCard(
                                    onClick = { onOpenHadith(v.hadithId) },
                                    borderColor = Color(0xFF2B6CB0).copy(alpha = 0.22f),
                                    contentPadding = PaddingValues(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(v.word, fontFamily = AmiriFontFamily, fontSize = 24.sp, color = Color(0xFF2B6CB0))
                                            Text(v.meaning, style = MaterialTheme.typography.bodyLarge, color = cs.onSurface)
                                            if (v.source.isNotBlank()) {
                                                Text("المصدر: ${v.source}", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                                            }
                                            if (h != null) {
                                                Text(
                                                    "الحديث ${toArabicDigits(h.numberInBook)} • ${h.title}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = cs.primary
                                                )
                                            }
                                        }
                                        IconButton(onClick = { onDeleteVocab(v.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف المفردة", tint = cs.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                            item { Spacer(Modifier.height(14.dp)) }
                        }
                    }
                }

                else -> {
                    // HIGHLIGHTS
                    val filtered = highlights.filter {
                        filterQuery.isBlank() || it.snippet.contains(filterQuery)
                    }
                    if (filtered.isEmpty()) {
                        CalmEmptyState(
                            icon = Icons.Rounded.FormatColorFill,
                            title = "لا توجد تظليلات بعد",
                            subtitle = "اضغط على أي عبارة داخل متن الحديث واختر لونًا هادئًا لتظليلها."
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filtered, key = { it.id }) { hl ->
                                val h = hadithMap[hl.hadithId]
                                PaperCard(
                                    onClick = { onOpenHadith(hl.hadithId) },
                                    borderColor = Color(0xFF6B46C1).copy(alpha = 0.22f),
                                    contentPadding = PaddingValues(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (h != null) "الحديث ${toArabicDigits(h.numberInBook)} • ${h.title}" else "حديث #${hl.hadithId}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color(0xFF6B46C1)
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = resolveHighlightColor(hl.colorHex, extra.isDark)
                                            ) {
                                                Text(
                                                    text = hl.snippet,
                                                    fontFamily = AmiriFontFamily,
                                                    fontSize = 20.sp,
                                                    color = cs.onSurface,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        IconButton(onClick = { onDeleteHighlight(hl.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف التظليل", tint = cs.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                            item { Spacer(Modifier.height(14.dp)) }
                        }
                    }
                }
            }
        }
    }

    if (showFolderDialog) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showFolderDialog = false },
            containerColor = cs.surface,
            shape = RoundedCornerShape(24.dp),
            title = { Text("إنشاء مجلد مفضلة") },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم المجلد") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    enabled = name.trim().isNotEmpty(),
                    onClick = {
                        onCreateFolder(name)
                        showFolderDialog = false
                    }
                ) { Text("إنشاء") }
            },
            dismissButton = {
                TextButton(onClick = { showFolderDialog = false }) { Text("إلغاء") }
            }
        )
    }

    if (showCreateCollectionSheet) {
        CreateCollectionSheet(
            builtInHadiths = builtInHadiths,
            existingCollections = customCollections,
            onDismiss = { showCreateCollectionSheet = false },
            onCreate = onCreateCollectionWithHadiths,
            onShowMessage = onShowMessage
        )
    }

    if (showAddNoteSheet) {
        AddNoteFromLibrarySheet(
            hadiths = allHadiths,
            onDismiss = { showAddNoteSheet = false },
            onSave = { hadithId, text, tag ->
                onAddNote(hadithId, text, tag)
                showAddNoteSheet = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddNoteFromLibrarySheet(
    hadiths: List<HadithEntry>,
    onDismiss: () -> Unit,
    onSave: (hadithId: Long, text: String, tag: String) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedHadithId by remember { mutableStateOf(hadiths.firstOrNull()?.conceptId ?: 1L) }
    var searchHadith by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    val tags = listOf("فائدة", "تدبر", "حفظ", "سؤال", "عمل")
    var selectedTag by remember { mutableStateOf("فائدة") }

    val filteredHadiths = remember(hadiths, searchHadith) {
        if (searchHadith.isBlank()) hadiths
        else hadiths.filter {
            it.title.contains(searchHadith, ignoreCase = true) ||
                it.numberInBook.toString() == searchHadith.trim()
        }
    }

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
                text = "إضافة ملاحظة جديدة",
                style = MaterialTheme.typography.headlineSmall,
                color = Color(0xFFB7791F)
            )
            Text(
                text = "اختر الحديث المرتبط بالملاحظة، ثم اكتب فائدتك أو تدبرك.",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant
            )

            OutlinedTextField(
                value = searchHadith,
                onValueChange = { searchHadith = it },
                placeholder = { Text("ابحث عن حديث بالاسم أو الرقم...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp, max = 180.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filteredHadiths, key = { it.conceptId }) { h ->
                    val active = h.conceptId == selectedHadithId
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) Color(0xFFFCF3E1) else cs.surfaceVariant.copy(alpha = 0.5f),
                        border = if (active) BorderStroke(1.dp, Color(0xFFB7791F)) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { selectedHadithId = h.conceptId }
                    ) {
                        Text(
                            text = "${toArabicDigits(h.numberInBook)}. ${h.title}",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (active) Color(0xFF9C6515) else cs.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                tags.forEach { tag ->
                    FilterChip(
                        selected = selectedTag == tag,
                        onClick = { selectedTag = tag },
                        shape = CircleShape,
                        label = { Text(tag) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFB7791F),
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text("اكتب ملاحظتك هنا...") },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            PrimaryActionButton(
                text = "حفظ الملاحظة",
                enabled = noteText.trim().isNotEmpty(),
                containerColor = Color(0xFFB7791F),
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth(),
                onClick = { onSave(selectedHadithId, noteText.trim(), selectedTag) }
            )
        }
    }
}
