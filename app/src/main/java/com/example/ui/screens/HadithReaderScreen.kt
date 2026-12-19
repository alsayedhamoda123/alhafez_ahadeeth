package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.engine.DiacriticOffsetMapper
import com.example.domain.model.AppSettings
import com.example.domain.model.CustomCollection
import com.example.domain.model.FavoriteFolder
import com.example.domain.model.HadithEntry
import com.example.domain.model.HadithFontWeight
import com.example.domain.model.HadithTextSize
import com.example.domain.model.HighlightSpan
import com.example.domain.model.MemorizationState
import com.example.domain.model.NoteEntry
import com.example.domain.model.UserProgress
import com.example.domain.model.UserVocabEntry
import com.example.ui.components.PaperCard
import com.example.ui.components.StateBadge
import com.example.ui.components.toArabicDigits
import com.example.ui.theme.HighlightSwatches
import com.example.ui.theme.LocalExtraColors
import com.example.ui.theme.UthmanicFontFamily as AmiriFontFamily
import com.example.ui.theme.resolveHighlightColor

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HadithReaderScreen(
    hadith: HadithEntry,
    progress: UserProgress,
    isFavorite: Boolean,
    settings: AppSettings,
    highlights: List<HighlightSpan>,
    notes: List<NoteEntry>,
    vocabList: List<UserVocabEntry>,
    activePlanTitle: String?,
    favoriteFolders: List<FavoriteFolder>,
    customCollections: List<CustomCollection>,
    hasPrevious: Boolean,
    hasNext: Boolean,
    onBack: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onStartRecitation: () -> Unit,
    onToggleFavorite: (Boolean) -> Unit,
    onAddHighlight: (start: Int, end: Int, colorHex: String, snippet: String) -> Unit,
    onUpdateHighlightColor: (id: Long, colorHex: String) -> Unit,
    onDeleteHighlight: (id: Long) -> Unit,
    onAddNote: (text: String, tag: String, start: Int?, end: Int?, snippet: String?) -> Unit,
    onUpdateNote: (NoteEntry, String, String) -> Unit,
    onDeleteNote: (id: Long) -> Unit,
    onAddVocab: (word: String, meaning: String, source: String, note: String, start: Int, end: Int) -> Unit,
    onUpdateVocab: (UserVocabEntry, String, String, String) -> Unit,
    onDeleteVocab: (id: Long) -> Unit,
    onAddToFolder: (Long) -> Unit,
    onAddToCollection: (Long) -> Unit,
    onSetShowDiacritics: (Boolean) -> Unit,
    onSetTextSize: (HadithTextSize) -> Unit,
    onSetFontWeight: (HadithFontWeight) -> Unit = {},
    onRecordReadPosition: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val extra = LocalExtraColors.current
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    LaunchedEffect(hadith.conceptId) {
        onRecordReadPosition()
    }

    // Build deterministic bidirectional offset map (ZERO drift when toggling diacritics!)
    val textMap = remember(hadith.textDisplay, settings.showDiacritics) {
        DiacriticOffsetMapper.build(hadith.textDisplay, settings.showDiacritics)
    }
    val narratorDisplay = remember(hadith.narratorIntro, settings.showDiacritics) {
        if (settings.showDiacritics) hadith.narratorIntro else DiacriticOffsetMapper.stripDiacritics(hadith.narratorIntro)
    }

    // Word tokens strictly mapped to original offsets on `textDisplay`
    val wordTokens = remember(hadith.textDisplay) {
        DiacriticOffsetMapper.tokenizeWords(hadith.textDisplay)
    }

    // Active word/phrase selection range (indices inside wordTokens)
    var selStartIdx by remember(hadith.conceptId) { mutableStateOf<Int?>(null) }
    var selEndIdx by remember(hadith.conceptId) { mutableStateOf<Int?>(null) }
    var freeSelectionMode by remember(hadith.conceptId) { mutableStateOf(false) }

    // Sheets / dialogs
    var showHighlightSheet by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var noteForWholeHadith by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<NoteEntry?>(null) }
    var showVocabDialog by remember { mutableStateOf(false) }
    var activeVocabCard by remember { mutableStateOf<UserVocabEntry?>(null) }
    var activeHighlightCard by remember { mutableStateOf<HighlightSpan?>(null) }
    var showOptionsSheet by remember { mutableStateOf(false) }
    var showSaveToSheet by remember { mutableStateOf(false) }
    var takhrijExpanded by remember { mutableStateOf(false) }
    var vocabExpanded by remember { mutableStateOf(true) }

    val selectedRange: IntRange? = remember(selStartIdx, selEndIdx, wordTokens) {
        val a = selStartIdx
        val b = selEndIdx
        if (a == null || b == null || wordTokens.isEmpty()) null
        else {
            val lo = minOf(a, b).coerceIn(0, wordTokens.lastIndex)
            val hi = maxOf(a, b).coerceIn(0, wordTokens.lastIndex)
            wordTokens[lo].startOffset until wordTokens[hi].endOffset
        }
    }
    val selectedSnippet = remember(selectedRange, hadith.textDisplay, settings.showDiacritics) {
        selectedRange?.let { r ->
            val raw = hadith.textDisplay.substring(r.first, r.last + 1)
            if (settings.showDiacritics) raw else DiacriticOffsetMapper.stripDiacritics(raw)
        }.orEmpty()
    }
    val selectedRawSnippet = remember(selectedRange, hadith.textDisplay) {
        selectedRange?.let { r -> hadith.textDisplay.substring(r.first, r.last + 1) }.orEmpty()
    }

    val matnFontSp = settings.textSize.sp.sp
    val matnFontWeight = FontWeight(settings.fontWeight.weightInt)
    val matnLineHeight = (settings.textSize.sp * settings.textSize.lineMultiplier * settings.lineSpacing.extraMultiplier).sp

    fun fullShareText(): String = buildString {
        append(hadith.textDisplay)
        append("\n\n— ")
        append(hadith.sourceName)
        append(" (الحديث ${toArabicDigits(hadith.numberInBook)})")
        if (hadith.takhrij.isNotBlank()) {
            append("\nالتخريج: ")
            append(hadith.takhrij)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background)
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("reader_back_button")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "رجوع",
                    tint = cs.onBackground
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "الأربعون النووية",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = cs.onBackground
                )
                Text(
                    text = "الحديث ${toArabicDigits(hadith.numberInBook)} • ${hadith.title}",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = { onToggleFavorite(!isFavorite) }) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (isFavorite) "إزالة من المفضلة" else "إضافة إلى المفضلة",
                    tint = if (isFavorite) cs.error else cs.onSurfaceVariant
                )
            }
            IconButton(onClick = { showOptionsSheet = true }, modifier = Modifier.testTag("reader_options_button")) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "خيارات القارئ",
                    tint = cs.onBackground
                )
            }
        }

        // Scrollable Reader Body
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Status badge & plan hint
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StateBadge(state = progress.state)
                        if (activePlanTitle != null) {
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "ضمن خطة «$activePlanTitle»",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Text(
                        text = if (freeSelectionMode) "وضع النسخ الحر" else "اضغط كلمة للتحديد",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                freeSelectionMode = !freeSelectionMode
                                selStartIdx = null
                                selEndIdx = null
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }

            // Floating Dark-Plum Contextual Toolbar (matches Reader mockup!)
            item {
                AnimatedVisibility(
                    visible = selectedRange != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(10.dp, RoundedCornerShape(16.dp), ambientColor = Color.Black.copy(alpha = 0.25f))
                            .testTag("reader_contextual_toolbar"),
                        shape = RoundedCornerShape(16.dp),
                        color = extra.toolbarBg
                    ) {
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ToolbarAction("نسخ", extra.toolbarContent) {
                                    clipboard.setText(AnnotatedString(selectedRawSnippet))
                                    onShowMessage("تم نسخ المقطع المحدد")
                                    selStartIdx = null; selEndIdx = null
                                }
                                ToolbarAction("ملاحظة", extra.toolbarContent) {
                                    noteForWholeHadith = false
                                    editingNote = null
                                    showNoteDialog = true
                                }
                                ToolbarAction("تظليل", extra.toolbarAccent) {
                                    showHighlightSheet = true
                                }
                                ToolbarAction("مفردة", extra.toolbarContent) {
                                    showVocabDialog = true
                                }
                                ToolbarAction("إلغاء", extra.toolbarContent.copy(alpha = 0.7f)) {
                                    selStartIdx = null; selEndIdx = null
                                }
                            }
                        }
                    }
                }
            }

            // Main Papyrus Hadith Card
            item {
                PaperCard(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 22.dp)) {
                    if (freeSelectionMode) {
                        SelectionContainer {
                            Text(
                                text = textMap.displayText,
                                fontFamily = AmiriFontFamily,
                                fontWeight = matnFontWeight,
                                fontSize = matnFontSp,
                                lineHeight = matnLineHeight,
                                color = cs.onSurface,
                                textAlign = TextAlign.Start
                            )
                        }
                    } else {
                        // Narrator intro subtly toned (if cleanly split)
                        if (narratorDisplay.isNotBlank() && settings.showDiacritics.let { true }) {
                            val showIntroInside = hadith.textDisplay.startsWith(hadith.narratorIntro)
                            if (showIntroInside) {
                                Text(
                                    text = "اضغط على أي كلمة، ثم اضغط كلمة أخرى لتوسيع التحديد",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.onSurfaceVariant.copy(alpha = 0.75f)
                                )
                                Spacer(Modifier.height(10.dp))
                            }
                        }

                        // Resolve valid highlight & vocab spans safely against original textDisplay
                        val resolvedHighlights = remember(highlights, hadith.textDisplay) {
                            highlights.mapNotNull { h ->
                                DiacriticOffsetMapper.resolveSafeSpan(hadith.textDisplay, h.startOffset, h.endOffset, h.snippet)
                                    ?.let { span -> h to span }
                            }
                        }
                        val resolvedVocab = remember(vocabList, hadith.textDisplay) {
                            vocabList.mapNotNull { v ->
                                DiacriticOffsetMapper.resolveSafeSpan(hadith.textDisplay, v.startOffset, v.endOffset, v.word)
                                    ?.let { span -> v to span }
                            }
                        }

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            wordTokens.forEachIndexed { idx, token ->
                                val dispRange = textMap.mapOriginalSpanToDisplay(token.startOffset, token.endOffset)
                                val displayWord = if (dispRange != null) {
                                    textMap.displayText.substring(dispRange.first, dispRange.last + 1)
                                } else {
                                    DiacriticOffsetMapper.stripDiacritics(token.text)
                                }

                                val aIdx = selStartIdx
                                val bIdx = selEndIdx
                                val isSelected = if (aIdx != null && bIdx != null) {
                                    idx in minOf(aIdx, bIdx)..maxOf(aIdx, bIdx)
                                } else false

                                val matchingHighlight = resolvedHighlights.firstOrNull { (_, span) ->
                                    token.startOffset < span.last + 1 && token.endOffset > span.first
                                }?.first

                                val matchingVocab = resolvedVocab.firstOrNull { (_, span) ->
                                    token.startOffset < span.last + 1 && token.endOffset > span.first
                                }?.first

                                val bgColor = when {
                                    isSelected -> cs.primaryContainer
                                    matchingHighlight != null -> resolveHighlightColor(matchingHighlight.colorHex, extra.isDark)
                                    matchingVocab != null -> cs.secondaryContainer.copy(alpha = 0.65f)
                                    else -> Color.Transparent
                                }

                                val isNarratorWord = hadith.narratorIntro.isNotBlank() && token.endOffset <= hadith.narratorIntro.length + 1
                                val wordColor = when {
                                    isSelected -> cs.primary
                                    isNarratorWord -> cs.onSurfaceVariant
                                    else -> cs.onSurface
                                }

                                Text(
                                    text = displayWord,
                                    fontFamily = AmiriFontFamily,
                                    fontWeight = if (isNarratorWord) FontWeight.Medium else matnFontWeight,
                                    fontSize = if (isNarratorWord) (settings.textSize.sp - 4).sp else matnFontSp,
                                    lineHeight = if (isNarratorWord) (settings.textSize.sp * 1.55f).sp else matnLineHeight,
                                    color = wordColor,
                                    textDecoration = if (matchingVocab != null) TextDecoration.Underline else TextDecoration.None,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(bgColor)
                                        .clickable {
                                            when {
                                                // If tapping a vocab word with no active range selection, open its instant card
                                                matchingVocab != null && selStartIdx == null -> {
                                                    activeVocabCard = matchingVocab
                                                }
                                                // If tapping a highlight with no selection, allow quick edit/delete
                                                matchingHighlight != null && selStartIdx == null -> {
                                                    activeHighlightCard = matchingHighlight
                                                    selStartIdx = idx
                                                    selEndIdx = idx
                                                }
                                                selStartIdx == null -> {
                                                    selStartIdx = idx
                                                    selEndIdx = idx
                                                }
                                                selStartIdx == idx && selEndIdx == idx -> {
                                                    selStartIdx = null
                                                    selEndIdx = null
                                                }
                                                else -> {
                                                    selEndIdx = idx
                                                }
                                            }
                                        }
                                        .padding(horizontal = if (bgColor != Color.Transparent) 4.dp else 1.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = cs.outline)
                    Spacer(Modifier.height(10.dp))

                    // Quick Reader Action Row (Copy / Share / Add to collection / General note)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        QuickPillIcon(Icons.Rounded.ContentCopy, "نسخ") {
                            clipboard.setText(AnnotatedString(fullShareText()))
                            onShowMessage("تم نسخ الحديث مع المصدر")
                        }
                        QuickPillIcon(Icons.Rounded.Share, "مشاركة") {
                            runCatching {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, fullShareText())
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "مشاركة الحديث"))
                            }.onFailure {
                                onShowMessage("تعذّر فتح قائمة المشاركة")
                            }
                        }
                        QuickPillIcon(Icons.Rounded.FormatQuote, "ملاحظة") {
                            noteForWholeHadith = true
                            editingNote = null
                            showNoteDialog = true
                        }
                        QuickPillIcon(Icons.Rounded.BookmarkAdd, "حفظ في") {
                            showSaveToSheet = true
                        }
                    }
                }
            }

            // Personal Note Cards (matches lavender card in mockup!)
            if (notes.isNotEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = cs.primaryContainer
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "ملاحظاتي (${toArabicDigits(notes.size)})",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = cs.primary
                            )
                            notes.forEachIndexed { i, n ->
                                if (i > 0) HorizontalDivider(color = cs.primary.copy(alpha = 0.14f))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        if (!n.snippet.isNullOrBlank()) {
                                            Text(
                                                text = "«${n.snippet}»",
                                                fontFamily = AmiriFontFamily,
                                                fontSize = 16.sp,
                                                color = cs.primary
                                            )
                                        }
                                        Text(
                                            text = n.noteText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = cs.onSurface
                                        )
                                        Text(
                                            text = n.tag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = cs.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = {
                                        editingNote = n
                                        showNoteDialog = true
                                    }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "تعديل الملاحظة", tint = cs.primary, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { onDeleteNote(n.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف الملاحظة", tint = cs.error, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Personal Vocabulary Cards for this hadith
            if (vocabList.isNotEmpty()) {
                item {
                    PaperCard(contentPadding = PaddingValues(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { vocabExpanded = !vocabExpanded },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "مفرداتي في هذا الحديث (${toArabicDigits(vocabList.size)})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = cs.onSurface
                            )
                            Icon(
                                imageVector = if (vocabExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = cs.onSurfaceVariant
                            )
                        }
                        AnimatedVisibility(visible = vocabExpanded) {
                            Column(
                                modifier = Modifier.padding(top = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                vocabList.forEach { v ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(cs.surfaceVariant.copy(alpha = 0.5f))
                                            .clickable { activeVocabCard = v }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = v.word,
                                                fontFamily = AmiriFontFamily,
                                                fontSize = 18.sp,
                                                color = cs.primary
                                            )
                                            Text(
                                                text = v.meaning,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = cs.onSurface
                                            )
                                        }
                                        IconButton(onClick = { onDeleteVocab(v.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف المفردة", tint = cs.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Collapsible Scientific Info Card (Narrator, Takhrij, Source, Warnings)
            item {
                PaperCard(
                    onClick = { takhrijExpanded = !takhrijExpanded },
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "الراوي والتخريج والمصدر",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = cs.onSurface
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = hadith.takhrij.take(24) + if (hadith.takhrij.length > 24) "…" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = if (takhrijExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = cs.onSurfaceVariant
                            )
                        }
                    }
                    AnimatedVisibility(visible = takhrijExpanded) {
                        Column(
                            modifier = Modifier.padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "التخريج والحكم كما ورد في الأصل:",
                                style = MaterialTheme.typography.labelMedium,
                                color = cs.primary
                            )
                            Text(
                                text = hadith.takhrij,
                                fontFamily = AmiriFontFamily,
                                fontSize = 18.sp,
                                lineHeight = 32.sp,
                                color = cs.onSurface
                            )
                            HorizontalDivider(color = cs.outline)
                            Text(
                                text = "المصدر: ${hadith.sourceName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant
                            )
                            Text(
                                text = "حالة التوثيق: ${hadith.verificationStatus} (${hadith.sourceDataset})",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.tertiary
                            )
                            if (!hadith.dataWarning.isNullOrBlank()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(extra.dueContainer)
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = extra.dueContent, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = hadith.dataWarning,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = extra.dueContent
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }

        // Fixed Bottom Action Bar (matches Reader mockup!)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = cs.surface,
            border = BorderStroke(1.dp, cs.outline),
            tonalElevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onPrevious,
                    enabled = hasPrevious,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = cs.surfaceVariant,
                        contentColor = cs.onSurface
                    ),
                    modifier = Modifier.height(48.dp),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
                ) {
                    Text("السابق", style = MaterialTheme.typography.labelLarge)
                }

                Button(
                    onClick = onStartRecitation,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = cs.primary,
                        contentColor = cs.onPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("reader_start_recitation_button"),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
                ) {
                    Text("ابدأ التسميع", style = MaterialTheme.typography.labelLarge)
                }

                Button(
                    onClick = onNext,
                    enabled = hasNext,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = cs.surfaceVariant,
                        contentColor = cs.onSurface
                    ),
                    modifier = Modifier.height(48.dp),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
                ) {
                    Text("التالي", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }

    // Highlight color picker sheet
    if (showHighlightSheet && selectedRange != null) {
        ModalBottomSheet(onDismissRequest = { showHighlightSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("اختيار لون التظليل", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "«$selectedSnippet»",
                    fontFamily = AmiriFontFamily,
                    fontSize = 20.sp,
                    color = cs.primary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HighlightSwatches.forEach { swatch ->
                        val bg = if (extra.isDark) swatch.darkColor else swatch.lightColor
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(bg)
                                .border(1.dp, cs.outline, RoundedCornerShape(14.dp))
                                .clickable {
                                    onAddHighlight(selectedRange.first, selectedRange.last + 1, swatch.hex, selectedRawSnippet)
                                    showHighlightSheet = false
                                    selStartIdx = null; selEndIdx = null
                                    onShowMessage("تم تظليل المقطع")
                                }
                                .padding(vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(swatch.labelAr, style = MaterialTheme.typography.labelMedium, color = cs.onSurface)
                        }
                    }
                }
                Text(
                    text = "التظليل لا يغيّر النص الشرعي الأصلي.",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }
        }
    }

    // Edit/delete existing highlight sheet
    activeHighlightCard?.let { h ->
        ModalBottomSheet(onDismissRequest = { activeHighlightCard = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("تعديل التظليل", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    HighlightSwatches.forEach { sw ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onUpdateHighlightColor(h.id, sw.hex)
                                    activeHighlightCard = null
                                },
                            color = if (extra.isDark) sw.darkColor else sw.lightColor,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, cs.outline)
                        ) {
                            Box(contentAlignment = Alignment.Center) { Text(sw.labelAr, style = MaterialTheme.typography.labelSmall) }
                        }
                    }
                }
                TextButton(onClick = {
                    onDeleteHighlight(h.id)
                    activeHighlightCard = null
                    selStartIdx = null; selEndIdx = null
                }) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = cs.error)
                    Spacer(Modifier.width(6.dp))
                    Text("إزالة التظليل", color = cs.error)
                }
            }
        }
    }

    // Add/Edit Note dialog
    if (showNoteDialog) {
        var noteText by remember(editingNote) { mutableStateOf(editingNote?.noteText.orEmpty()) }
        var tag by remember(editingNote) { mutableStateOf(editingNote?.tag ?: "فائدة") }
        val tags = listOf("فائدة", "مراجعة", "شرح", "سؤال")

        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            title = { Text(if (editingNote != null) "تعديل الملاحظة" else "إضافة ملاحظة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val snippetPreview = editingNote?.snippet ?: if (!noteForWholeHadith) selectedSnippet else null
                    if (!snippetPreview.isNullOrBlank()) {
                        Text(
                            text = "«$snippetPreview»",
                            fontFamily = AmiriFontFamily,
                            fontSize = 18.sp,
                            color = cs.primary
                        )
                    }
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("اكتب ملاحظتك هنا") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        tags.forEach { t ->
                            FilterChip(
                                selected = tag == t,
                                onClick = { tag = t },
                                label = { Text(t) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = noteText.trim().isNotEmpty(),
                    onClick = {
                        val existing = editingNote
                        if (existing != null) {
                            onUpdateNote(existing, noteText, tag)
                        } else if (!noteForWholeHadith && selectedRange != null) {
                            onAddNote(noteText, tag, selectedRange.first, selectedRange.last + 1, selectedRawSnippet)
                            selStartIdx = null; selEndIdx = null
                        } else {
                            onAddNote(noteText, tag, null, null, null)
                        }
                        showNoteDialog = false
                        onShowMessage("تم حفظ الملاحظة")
                    }
                ) { Text("حفظ") }
            },
            dismissButton = {
                TextButton(onClick = { showNoteDialog = false }) { Text("إلغاء") }
            }
        )
    }

    // Add Vocabulary dialog
    if (showVocabDialog && selectedRange != null) {
        var meaning by remember { mutableStateOf("") }
        var source by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showVocabDialog = false },
            title = { Text("إضافة إلى معجم مفرداتي") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = selectedSnippet,
                        fontFamily = AmiriFontFamily,
                        fontSize = 24.sp,
                        color = cs.primary
                    )
                    OutlinedTextField(
                        value = meaning,
                        onValueChange = { meaning = it },
                        label = { Text("المعنى") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = source,
                        onValueChange = { source = it },
                        label = { Text("المصدر أو المرجع (اختياري)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("ملاحظة سياقية (اختياري)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = meaning.trim().isNotEmpty(),
                    onClick = {
                        onAddVocab(selectedRawSnippet, meaning, source, note, selectedRange.first, selectedRange.last + 1)
                        showVocabDialog = false
                        selStartIdx = null; selEndIdx = null
                        onShowMessage("تمت إضافة المفردة لمعجمك")
                    }
                ) { Text("حفظ") }
            },
            dismissButton = {
                TextButton(onClick = { showVocabDialog = false }) { Text("إلغاء") }
            }
        )
    }

    // Instant Vocabulary meaning bottom sheet (when tapping a saved vocab word inside text)
    activeVocabCard?.let { v ->
        var editMeaning by remember(v.id) { mutableStateOf(v.meaning) }
        var editSource by remember(v.id) { mutableStateOf(v.source) }
        var editNote by remember(v.id) { mutableStateOf(v.note) }
        ModalBottomSheet(onDismissRequest = { activeVocabCard = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (settings.showDiacritics) v.word else DiacriticOffsetMapper.stripDiacritics(v.word),
                    fontFamily = AmiriFontFamily,
                    fontSize = 28.sp,
                    color = cs.primary
                )
                OutlinedTextField(
                    value = editMeaning,
                    onValueChange = { editMeaning = it },
                    label = { Text("المعنى") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = editSource,
                    onValueChange = { editSource = it },
                    label = { Text("المصدر") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = editNote,
                    onValueChange = { editNote = it },
                    label = { Text("ملاحظة") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = {
                        onDeleteVocab(v.id)
                        activeVocabCard = null
                    }) { Text("حذف", color = cs.error) }
                    Button(onClick = {
                        onUpdateVocab(v, editMeaning, editSource, editNote)
                        activeVocabCard = null
                        onShowMessage("تم تحديث المفردة")
                    }) { Text("حفظ التعديل") }
                }
            }
        }
    }

    // Reader quick settings sheet
    if (showOptionsSheet) {
        ModalBottomSheet(onDismissRequest = { showOptionsSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("إعدادات القراءة", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("إظهار التشكيل", style = MaterialTheme.typography.bodyLarge)
                        Text("يُخفى على العرض فقط دون تعديل الأصل", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    }
                    Switch(checked = settings.showDiacritics, onCheckedChange = onSetShowDiacritics)
                }
                Text("وزن الخط العثماني", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HadithFontWeight.entries.forEach { fw ->
                        FilterChip(
                            selected = settings.fontWeight == fw,
                            onClick = { onSetFontWeight(fw) },
                            shape = CircleShape,
                            label = { Text(fw.labelAr) }
                        )
                    }
                }
                Text("حجم خط المتن (Scheherazade New)", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HadithTextSize.entries.forEach { sz ->
                        FilterChip(
                            selected = settings.textSize == sz,
                            onClick = { onSetTextSize(sz) },
                            shape = CircleShape,
                            label = { Text("${sz.labelAr} (${toArabicDigits(sz.sp)})") }
                        )
                    }
                }
                HorizontalDivider(color = cs.outline)
                TextButton(onClick = {
                    clipboard.setText(AnnotatedString(fullShareText()))
                    showOptionsSheet = false
                    onShowMessage("تم نسخ الحديث كاملًا مع المصدر")
                }) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("نسخ الحديث كاملًا مع المصدر")
                }
            }
        }
    }

    // Save to favorite folder / custom collection sheet
    if (showSaveToSheet) {
        ModalBottomSheet(onDismissRequest = { showSaveToSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("حفظ الحديث في", style = MaterialTheme.typography.titleMedium)
                if (favoriteFolders.isEmpty() && customCollections.isEmpty()) {
                    Text(
                        text = "يمكنك إنشاء مجلدات مفضلة من تبويب «مكتبتي» أو مجموعات مخصصة من «الكتب».",
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant
                    )
                }
                if (favoriteFolders.isNotEmpty()) {
                    Text("مجلدات المفضلة", style = MaterialTheme.typography.labelLarge, color = cs.primary)
                    favoriteFolders.forEach { folder ->
                        PaperCard(
                            onClick = {
                                onAddToFolder(folder.id)
                                showSaveToSheet = false
                                onShowMessage("تم الحفظ في «${folder.name}»")
                            },
                            contentPadding = PaddingValues(14.dp)
                        ) { Text(folder.name, style = MaterialTheme.typography.bodyLarge) }
                    }
                }
                if (customCollections.isNotEmpty()) {
                    Text("مجموعاتي المخصصة", style = MaterialTheme.typography.labelLarge, color = cs.primary)
                    customCollections.forEach { col ->
                        PaperCard(
                            onClick = {
                                onAddToCollection(col.id)
                                showSaveToSheet = false
                                onShowMessage("تمت الإضافة إلى «${col.name}»")
                            },
                            contentPadding = PaddingValues(14.dp)
                        ) { Text(col.name, style = MaterialTheme.typography.bodyLarge) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolbarAction(label: String, color: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = color
        )
    }
}

@Composable
private fun QuickPillIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
