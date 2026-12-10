package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DifficultyLevel
import com.example.data.LearningStatus
import com.example.data.VocabCategory
import com.example.data.VocabItem
import com.example.ui.components.ArmenianText
import com.example.ui.components.ArmenianTripletBlock
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.QuickActionIconsRow
import com.example.ui.components.SectionHeader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun VocabularyScreen(
    vocabulary: List<VocabItem>,
    onSpeak: (String) -> Unit,
    onAddToLeitner: (VocabItem) -> Unit,
    onToggleFavorite: (VocabItem) -> Unit,
    onChangeStatus: (VocabItem, LearningStatus) -> Unit,
    onSaveVocab: (VocabItem) -> Unit,
    onDeleteVocab: (VocabItem) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<VocabCategory?>(null) }
    var onlyFavorites by remember { mutableStateOf(false) }
    var sortAlphabetically by remember { mutableStateOf(false) }
    var selectedCustomList by remember { mutableStateOf<String?>(null) }
    var selectedStatus by remember { mutableStateOf<LearningStatus?>(null) }

    var editingItem by remember { mutableStateOf<VocabItem?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val customLists = remember(vocabulary) {
        vocabulary.mapNotNull { it.customListName.takeIf { name -> name.isNotBlank() } }.distinct()
    }

    val filtered = remember(
        vocabulary,
        searchQuery,
        selectedCategory,
        onlyFavorites,
        sortAlphabetically,
        selectedCustomList,
        selectedStatus
    ) {
        vocabulary.filter { item ->
            val matchesSearch = searchQuery.isBlank() ||
                item.armenian.contains(searchQuery, ignoreCase = true) ||
                item.persianMeaning.contains(searchQuery, ignoreCase = true) ||
                item.persianPronunciation.contains(searchQuery, ignoreCase = true) ||
                item.englishMeaning.contains(searchQuery, ignoreCase = true)
            val matchesCat = selectedCategory == null || item.categoryEnum == selectedCategory
            val matchesFav = !onlyFavorites || item.favorite
            val matchesList = selectedCustomList == null || item.customListName == selectedCustomList
            val matchesStatus = selectedStatus == null || item.statusEnum == selectedStatus
            matchesSearch && matchesCat && matchesFav && matchesList && matchesStatus
        }.let { list ->
            if (sortAlphabetically) list.sortedBy { it.armenian } else list
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.testTag("add_vocab_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "افزودن واژه جدید")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionHeader(
                    title = "بانک واژگان ارمنی شرقی",
                    subtitle = "${filtered.size} واژه نمایش داده شده (همه با تلفظ فارسی و مثال)"
                )
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vocab_search_input"),
                    placeholder = { Text("جستجو به ارمنی، تلفظ فارسی یا معنی...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = sortAlphabetically,
                            onClick = { sortAlphabetically = !sortAlphabetically },
                            label = { Text("مرتب‌سازی الفبایی") },
                            leadingIcon = { Icon(Icons.Default.SortByAlpha, contentDescription = null) }
                        )
                    }
                    item {
                        FilterChip(
                            selected = onlyFavorites,
                            onClick = { onlyFavorites = !onlyFavorites },
                            label = { Text("علاقه‌مندی‌ها") },
                            leadingIcon = { Icon(Icons.Default.Favorite, contentDescription = null) }
                        )
                    }
                    items(LearningStatus.entries) { st ->
                        FilterChip(
                            selected = selectedStatus == st,
                            onClick = { selectedStatus = if (selectedStatus == st) null else st },
                            label = { Text(st.persianLabel) }
                        )
                    }
                    items(customLists) { listName ->
                        FilterChip(
                            selected = selectedCustomList == listName,
                            onClick = { selectedCustomList = if (selectedCustomList == listName) null else listName },
                            label = { Text("لیست: $listName") }
                        )
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("همه دسته‌ها") }
                        )
                    }
                    items(VocabCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                            label = { Text(cat.persianTitle) }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateBox(
                        icon = Icons.Default.Translate,
                        title = "واژه‌ای یافت نشد",
                        description = "عبارت جستجو یا فیلترها را تغییر دهید، یا با دکمه + واژه جدید اضافه کنید."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { item ->
                    VocabWordCard(
                        item = item,
                        onSpeak = { onSpeak(item.armenian) },
                        onSpeakExample = {
                            if (item.exampleArmenian.isNotBlank()) onSpeak(item.exampleArmenian)
                        },
                        onToggleFavorite = { onToggleFavorite(item) },
                        onAddToLeitner = { onAddToLeitner(item) },
                        onChangeStatus = { newStatus -> onChangeStatus(item, newStatus) },
                        onEdit = { editingItem = item },
                        onDelete = { onDeleteVocab(item) }
                    )
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (showAddDialog) {
        VocabEditDialog(
            initial = null,
            onDismiss = { showAddDialog = false },
            onSave = { newItem ->
                onSaveVocab(newItem)
                showAddDialog = false
            }
        )
    }

    editingItem?.let { target ->
        VocabEditDialog(
            initial = target,
            onDismiss = { editingItem = null },
            onSave = { updated ->
                onSaveVocab(updated)
                editingItem = null
            }
        )
    }
}

@Composable
private fun VocabWordCard(
    item: VocabItem,
    onSpeak: () -> Unit,
    onSpeakExample: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToLeitner: () -> Unit,
    onChangeStatus: (LearningStatus) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var statusMenuExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("vocab_card_${item.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ArmenianText(
                        text = item.armenian,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "تلفظ: ${item.persianPronunciation}",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "معنی: ${item.persianMeaning}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (item.englishMeaning.isNotBlank()) {
                        Text(
                            text = "معادل انگلیسی: ${item.englishMeaning}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = item.difficultyEnum.code,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Box {
                        AssistChip(
                            onClick = { statusMenuExpanded = true },
                            label = { Text(item.statusEnum.persianLabel) }
                        )
                        DropdownMenu(
                            expanded = statusMenuExpanded,
                            onDismissRequest = { statusMenuExpanded = false }
                        ) {
                            LearningStatus.entries.forEach { st ->
                                DropdownMenuItem(
                                    text = { Text(st.persianLabel) },
                                    onClick = {
                                        onChangeStatus(st)
                                        statusMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${item.categoryEnum.persianTitle} • ${item.partOfSpeech.ifBlank { "واژه" }}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (item.customListName.isNotBlank()) {
                    Text(
                        text = "• لیست: ${item.customListName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }

            if (item.exampleArmenian.isNotBlank()) {
                ArmenianTripletBlock(
                    armenian = item.exampleArmenian,
                    persianPronunciation = item.examplePronunciation,
                    persianTranslation = item.exampleTranslation,
                    onSpeak = onSpeakExample
                )
            }

            if (item.lastReviewEpochMs > 0L) {
                val formattedDate = remember(item.lastReviewEpochMs) {
                    SimpleDateFormat("yyyy/MM/dd", Locale.US).format(Date(item.lastReviewEpochMs))
                }
                Text(
                    text = "جعبه لایتنر: ${item.leitnerBox} • آخرین مرور: $formattedDate",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuickActionIconsRow(
                    isFavorite = item.favorite,
                    inLeitner = item.inLeitner,
                    onSpeak = onSpeak,
                    onToggleFavorite = onToggleFavorite,
                    onAddToLeitner = onAddToLeitner
                )
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "ویرایش واژه")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "حذف واژه",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VocabEditDialog(
    initial: VocabItem?,
    onDismiss: () -> Unit,
    onSave: (VocabItem) -> Unit
) {
    var armenian by remember { mutableStateOf(initial?.armenian.orEmpty()) }
    var pronunciation by remember { mutableStateOf(initial?.persianPronunciation.orEmpty()) }
    var meaning by remember { mutableStateOf(initial?.persianMeaning.orEmpty()) }
    var english by remember { mutableStateOf(initial?.englishMeaning.orEmpty()) }
    var pos by remember { mutableStateOf(initial?.partOfSpeech.orEmpty().ifBlank { "اسم" }) }
    var category by remember { mutableStateOf(initial?.categoryEnum ?: VocabCategory.DAILY_LIFE_ARMENIA) }
    var level by remember { mutableStateOf(initial?.difficultyEnum ?: DifficultyLevel.A1) }
    var exArm by remember { mutableStateOf(initial?.exampleArmenian.orEmpty()) }
    var exPron by remember { mutableStateOf(initial?.examplePronunciation.orEmpty()) }
    var exTrans by remember { mutableStateOf(initial?.exampleTranslation.orEmpty()) }
    var customList by remember { mutableStateOf(initial?.customListName.orEmpty()) }
    var catMenu by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "افزودن واژه جدید" else "ویرایش واژه") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = armenian,
                    onValueChange = { armenian = it },
                    label = { Text("کلمه ارمنی *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("dialog_armenian_input")
                )
                OutlinedTextField(
                    value = pronunciation,
                    onValueChange = { pronunciation = it },
                    label = { Text("تلفظ فارسی *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("dialog_pronunciation_input")
                )
                OutlinedTextField(
                    value = meaning,
                    onValueChange = { meaning = it },
                    label = { Text("معنی فارسی *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("dialog_meaning_input")
                )
                OutlinedTextField(
                    value = english,
                    onValueChange = { english = it },
                    label = { Text("معنی انگلیسی (اختیاری)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pos,
                        onValueChange = { pos = it },
                        label = { Text("نقش دستوری") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { catMenu = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(category.persianTitle, maxLines = 1)
                        }
                        DropdownMenu(expanded = catMenu, onDismissRequest = { catMenu = false }) {
                            VocabCategory.entries.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text(c.persianTitle) },
                                    onClick = {
                                        category = c
                                        catMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(DifficultyLevel.A1, DifficultyLevel.A2, DifficultyLevel.B1).forEach { lvl ->
                        FilterChip(
                            selected = level == lvl,
                            onClick = { level = lvl },
                            label = { Text(lvl.code) }
                        )
                    }
                }
                OutlinedTextField(
                    value = exArm,
                    onValueChange = { exArm = it },
                    label = { Text("جمله مثال به ارمنی") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = exPron,
                    onValueChange = { exPron = it },
                    label = { Text("تلفظ فارسی مثال") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = exTrans,
                    onValueChange = { exTrans = it },
                    label = { Text("ترجمه فارسی مثال") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = customList,
                    onValueChange = { customList = it },
                    label = { Text("نام لیست شخصی (اختیاری)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val saved = (initial ?: VocabItem(
                        id = "custom_${System.currentTimeMillis()}",
                        custom = true
                    )).copy(
                        armenian = armenian.trim(),
                        persianPronunciation = pronunciation.trim(),
                        persianMeaning = meaning.trim(),
                        englishMeaning = english.trim(),
                        partOfSpeech = pos.trim().ifBlank { "واژه" },
                        category = category.name,
                        difficulty = level.code,
                        exampleArmenian = exArm.trim(),
                        examplePronunciation = exPron.trim(),
                        exampleTranslation = exTrans.trim(),
                        customListName = customList.trim()
                    )
                    onSave(saved)
                },
                enabled = armenian.isNotBlank() && pronunciation.isNotBlank() && meaning.isNotBlank(),
                modifier = Modifier.testTag("dialog_save_vocab_btn")
            ) {
                Text("ذخیره")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        }
    )
}
