package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.LibraryAdd
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.catalog.HadithCatalog
import com.example.domain.model.CustomCollection
import com.example.domain.model.CustomHadithDraft
import com.example.domain.model.HadithEntry
import com.example.ui.components.PaperCard
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.toArabicDigits
import com.example.ui.theme.LocalExtraColors
import com.example.ui.theme.UthmanicFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCollectionSheet(
    builtInHadiths: List<HadithEntry>,
    existingCollections: List<CustomCollection>,
    onDismiss: () -> Unit,
    onCreate: (name: String, desc: String, existingIds: List<Long>, newDrafts: List<CustomHadithDraft>) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val extra = LocalExtraColors.current
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var sourceTab by remember { mutableIntStateOf(0) } // 0=Book, 1=Collections, 2=Manual, 3=AI JSON

    val selectedIds = remember { mutableStateListOf<Long>() }
    val draftHadiths = remember { mutableStateListOf<CustomHadithDraft>() }

    // Tab 0 search
    var bookSearch by remember { mutableStateOf("") }

    // Tab 2 manual fields
    var manualTitle by remember { mutableStateOf("") }
    var manualNarrator by remember { mutableStateOf("") }
    var manualText by remember { mutableStateOf("") }
    var manualTakhrij by remember { mutableStateOf("") }
    var manualSource by remember { mutableStateOf("") }

    // Tab 3 AI JSON fields
    var jsonInput by remember { mutableStateOf("") }
    var jsonFeedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    val jsonFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use {
                        it.bufferedReader(Charsets.UTF_8).readText()
                    } ?: error("تعذّرت قراءة الملف")
                }
            }.onSuccess { raw ->
                jsonInput = raw
                HadithCatalog.parseCustomHadithsJson(raw)
                    .onSuccess { (suggestedName, parsed) ->
                        if (name.isBlank() && !suggestedName.isNullOrBlank()) name = suggestedName
                        draftHadiths.addAll(parsed)
                        jsonFeedback = true to "تم استيراد ${toArabicDigits(parsed.size)} حديثًا بنجاح إلى مسودة المجموعة!"
                    }
                    .onFailure { err ->
                        jsonFeedback = false to (err.message ?: "تنسيق JSON غير صالح")
                    }
            }.onFailure {
                jsonFeedback = false to "تعذّر فتح ملف JSON المختار"
            }
        }
    }

    val totalCount = selectedIds.size + draftHadiths.size

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = cs.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "إنشاء مجموعة حديث جديدة",
                        style = MaterialTheme.typography.headlineSmall,
                        color = cs.primary
                    )
                    Text(
                        text = "اختر أحاديث من الكتاب أو مجموعات سابقة أو أضفها يدويًا أو عبر AI JSON",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                }
                Surface(shape = CircleShape, color = cs.primaryContainer) {
                    Text(
                        text = "${toArabicDigits(totalCount)} محدد",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = cs.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("اسم المجموعة (مثال: أحاديث التوبة، بر الوالدين)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("وصف مختصر (اختياري)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            val tabLabels = listOf("من الكتاب", "مجموعات سابقة", "كتابة نص", "استيراد AI/JSON")
            ScrollableTabRow(
                selectedTabIndex = sourceTab,
                containerColor = Color.Transparent,
                contentColor = cs.primary,
                edgePadding = 0.dp,
                divider = { HorizontalDivider(color = cs.outline) }
            ) {
                tabLabels.forEachIndexed { idx, label ->
                    Tab(
                        selected = sourceTab == idx,
                        onClick = { sourceTab = idx },
                        text = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (sourceTab == idx) FontWeight.Bold else FontWeight.Normal
                                )
                            )
                        }
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Dynamic source picker area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 210.dp, max = 310.dp)
            ) {
                when (sourceTab) {
                    0 -> {
                        // Select from built-in book
                        val filtered = remember(builtInHadiths, bookSearch) {
                            if (bookSearch.isBlank()) builtInHadiths
                            else builtInHadiths.filter {
                                it.title.contains(bookSearch, ignoreCase = true) ||
                                    it.textDisplay.contains(bookSearch, ignoreCase = true) ||
                                    it.numberInBook.toString() == bookSearch.trim()
                            }
                        }
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = bookSearch,
                                    onValueChange = { bookSearch = it },
                                    placeholder = { Text("ابحث في الأربعين النووية...") },
                                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = {
                                    if (selectedIds.size == builtInHadiths.size) selectedIds.clear()
                                    else {
                                        selectedIds.clear()
                                        selectedIds.addAll(builtInHadiths.map { it.conceptId })
                                    }
                                }) {
                                    Text(if (selectedIds.size == builtInHadiths.size) "إلغاء الكل" else "الكل")
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(filtered, key = { it.conceptId }) { h ->
                                    val checked = h.conceptId in selectedIds
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (checked) cs.primaryContainer else cs.surfaceVariant.copy(alpha = 0.55f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable {
                                                if (checked) selectedIds.remove(h.conceptId)
                                                else selectedIds.add(h.conceptId)
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(
                                                checked = checked,
                                                onCheckedChange = {
                                                    if (checked) selectedIds.remove(h.conceptId)
                                                    else selectedIds.add(h.conceptId)
                                                },
                                                colors = CheckboxDefaults.colors(checkedColor = cs.primary)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${toArabicDigits(h.numberInBook)}. ${h.title}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = cs.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = h.shortExcerpt,
                                                    fontFamily = UthmanicFontFamily,
                                                    fontSize = 15.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    color = cs.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        // Import from ready-made or previous custom collections
                        val numberToId = remember(builtInHadiths) {
                            builtInHadiths.associate { it.numberInBook to it.conceptId }
                        }
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                Text("مجموعات جاهزة", style = MaterialTheme.typography.labelLarge, color = cs.primary)
                            }
                            items(HadithCatalog.readyCollections, key = { it.id }) { tpl ->
                                val ids = tpl.hadithNumbers.mapNotNull { numberToId[it] }
                                PaperCard(
                                    cornerRadius = 16,
                                    containerColor = cs.surfaceVariant.copy(alpha = 0.5f),
                                    contentPadding = PaddingValues(12.dp),
                                    onClick = {
                                        ids.forEach { id -> if (id !in selectedIds) selectedIds.add(id) }
                                        if (name.isBlank()) name = tpl.name
                                        if (description.isBlank()) description = tpl.description
                                        onShowMessage("أُضيفت ${toArabicDigits(ids.size)} أحاديث من «${tpl.name}»")
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(tpl.name, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                "${toArabicDigits(ids.size)} أحاديث • اضغط للإضافة",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = cs.onSurfaceVariant
                                            )
                                        }
                                        Icon(Icons.Rounded.LibraryAdd, contentDescription = null, tint = cs.primary)
                                    }
                                }
                            }
                            if (existingCollections.isNotEmpty()) {
                                item {
                                    Spacer(Modifier.height(6.dp))
                                    Text("مجموعاتي السابقة", style = MaterialTheme.typography.labelLarge, color = cs.primary)
                                }
                                items(existingCollections, key = { "ex_${it.id}" }) { col ->
                                    PaperCard(
                                        cornerRadius = 16,
                                        contentPadding = PaddingValues(12.dp),
                                        onClick = {
                                            col.hadithIds.forEach { id -> if (id !in selectedIds) selectedIds.add(id) }
                                            onShowMessage("أُضيفت ${toArabicDigits(col.hadithIds.size)} أحاديث من «${col.name}»")
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(col.name, style = MaterialTheme.typography.titleSmall)
                                                Text(
                                                    "${toArabicDigits(col.hadithIds.size)} أحاديث",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = cs.onSurfaceVariant
                                                )
                                            }
                                            Icon(Icons.Rounded.Add, contentDescription = null, tint = cs.primary)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        // Manual Hadith entry / paste text
                        Column(
                            modifier = Modifier.verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = manualTitle,
                                onValueChange = { manualTitle = it },
                                label = { Text("عنوان مختصر للحديث") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = manualNarrator,
                                onValueChange = { manualNarrator = it },
                                label = { Text("الراوي (اختياري)") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = manualText,
                                onValueChange = { manualText = it },
                                label = { Text("الصق أو اكتب متن الحديث هنا *") },
                                minLines = 3,
                                maxLines = 5,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = manualTakhrij,
                                    onValueChange = { manualTakhrij = it },
                                    label = { Text("التخريج") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = manualSource,
                                    onValueChange = { manualSource = it },
                                    label = { Text("المصدر") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            SecondaryActionButton(
                                text = "إضافة هذا الحديث للمجموعة",
                                icon = Icons.Rounded.EditNote,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    if (manualText.trim().isNotEmpty()) {
                                        draftHadiths.add(
                                            CustomHadithDraft(
                                                title = manualTitle.trim().ifBlank { manualText.trim().take(34) },
                                                textDisplay = manualText.trim(),
                                                narratorIntro = manualNarrator.trim(),
                                                takhrij = manualTakhrij.trim(),
                                                sourceName = manualSource.trim().ifBlank { name.trim().ifBlank { "مجموعة مخصصة" } }
                                            )
                                        )
                                        manualTitle = ""; manualNarrator = ""; manualText = ""; manualTakhrij = ""; manualSource = ""
                                        onShowMessage("أُضيف الحديث إلى مسودة المجموعة")
                                    }
                                }
                            )
                            if (draftHadiths.isNotEmpty()) {
                                Spacer(Modifier.height(4.dp))
                                Text("الأحاديث المضافة (${toArabicDigits(draftHadiths.size)})", style = MaterialTheme.typography.labelMedium, color = cs.primary)
                                draftHadiths.forEachIndexed { idx, d ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = cs.primaryContainer.copy(alpha = 0.6f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = d.title,
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                                modifier = Modifier.weight(1f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            IconButton(onClick = { draftHadiths.removeAt(idx) }) {
                                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف", modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        // Tab 3: AI Prompt + JSON Paste / File Import
                        Column(
                            modifier = Modifier.verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = extra.learningContainer,
                                border = BorderStroke(1.dp, cs.secondary.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = extra.learningContent, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "الخطوة ١: انسخ البرومبت للذكاء الاصطناعي",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = extra.learningContent
                                        )
                                    }
                                    Text(
                                        text = "الصقه في أي أداة ذكاء اصطناعي واكتب الموضوع (مثل: التوبة)، ثم احفظ الناتج أو الصقه هنا كـ JSON.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = extra.learningContent.copy(alpha = 0.88f)
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Surface(
                                            shape = CircleShape,
                                            color = cs.primary,
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .clickable {
                                                    clipboard.setText(AnnotatedString(HadithCatalog.AI_JSON_PROMPT))
                                                    onShowMessage("تم نسخ برومبت الذكاء الاصطناعي — الصقه الآن في محادثة AI")
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = cs.onPrimary, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("نسخ البرومبت", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = cs.onPrimary)
                                            }
                                        }
                                        Surface(
                                            shape = CircleShape,
                                            color = cs.surface,
                                            border = BorderStroke(1.dp, cs.primary.copy(alpha = 0.4f)),
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .clickable {
                                                    runCatching {
                                                        jsonFileLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                                    }.onFailure {
                                                        onShowMessage("تعذّر فتح مدير الملفات — يمكنك لصق كود JSON مباشرة بالأسفل")
                                                    }
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Rounded.FileUpload, contentDescription = null, tint = cs.primary, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("رفع ملف JSON", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = cs.primary)
                                            }
                                        }
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = jsonInput,
                                onValueChange = { jsonInput = it; jsonFeedback = null },
                                label = { Text("الخطوة ٢: الصق كود JSON هنا") },
                                placeholder = { Text("{ \"collectionName\": \"التوبة\", \"hadiths\": [ ... ] }") },
                                minLines = 3,
                                maxLines = 5,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            SecondaryActionButton(
                                text = "تحليل وإضافة الأحاديث من JSON",
                                icon = Icons.Rounded.CheckCircle,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    HadithCatalog.parseCustomHadithsJson(jsonInput)
                                        .onSuccess { (suggestedName, parsed) ->
                                            if (name.isBlank() && !suggestedName.isNullOrBlank()) name = suggestedName
                                            draftHadiths.addAll(parsed)
                                            jsonFeedback = true to "نجح التحليل: أُضيف ${toArabicDigits(parsed.size)} حديثًا (الإجمالي: ${toArabicDigits(draftHadiths.size)})"
                                        }
                                        .onFailure { err ->
                                            jsonFeedback = false to (err.message ?: "خطأ في قراءة JSON")
                                        }
                                }
                            )

                            jsonFeedback?.let { (ok, msg) ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (ok) extra.memorizedContainer else extra.dueContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = msg,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (ok) extra.memorizedContent else extra.dueContent,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            PrimaryActionButton(
                text = if (totalCount > 0) "إنشاء المجموعة (${toArabicDigits(totalCount)} أحاديث)" else "إنشاء المجموعة",
                enabled = name.trim().isNotEmpty(),
                icon = Icons.Rounded.MenuBook,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    onCreate(name.trim(), description.trim(), selectedIds.toList(), draftHadiths.toList())
                    onDismiss()
                }
            )
        }
    }
}
