package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DifficultyLevel
import com.example.data.ExerciseType
import com.example.data.ExploreResource
import com.example.data.InteractiveQuestion
import com.example.ui.components.ArmenianText
import com.example.ui.components.ArmenianTripletBlock
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.SectionHeader
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExploreScreen(
    resources: List<ExploreResource>,
    onToggleSave: (ExploreResource) -> Unit,
    onUpdateProgress: (ExploreResource, Boolean, Int, String) -> Unit,
    onAddCustomResource: (
        title: String,
        creator: String,
        level: DifficultyLevel,
        contentType: String,
        description: String,
        url: String
    ) -> Unit
) {
    val context = LocalContext.current
    var selectedLevel by remember { mutableStateOf<DifficultyLevel?>(null) }
    var onlySaved by remember { mutableStateOf(false) }
    var editingNoteTarget by remember { mutableStateOf<ExploreResource?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var linkError by remember { mutableStateOf<String?>(null) }

    val filtered = remember(resources, selectedLevel, onlySaved) {
        resources.filter { res ->
            val levelMatches = selectedLevel == null || res.levelEnum == selectedLevel
            val savedMatches = !onlySaved || res.saved
            levelMatches && savedMatches
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "اکسپلور پادکست، ویدئو و منابع ارمنی شرقی",
                subtitle = "منابع معتبر برگزیده برای سطوح A1 تا B2 با امکان ذخیره، ثبت پیشرفت و یادداشت شخصی"
            )
        }

        item {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "تمام لینک‌های زیر منابع واقعی و معتبر آموزش ارمنی شرقی هستند و در مرورگر باز می‌شوند. همچنین می‌توانید پادکست یا کانال دلخواه خود را اضافه کنید.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedLevel == null && !onlySaved,
                            onClick = {
                                selectedLevel = null
                                onlySaved = false
                            },
                            label = { Text("همه") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = onlySaved,
                            onClick = { onlySaved = !onlySaved },
                            label = { Text("ذخیره‌شده") },
                            leadingIcon = { Icon(Icons.Default.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("explore_filter_saved")
                        )
                    }
                    items(DifficultyLevel.entries) { lvl ->
                        FilterChip(
                            selected = selectedLevel == lvl,
                            onClick = { selectedLevel = if (selectedLevel == lvl) null else lvl },
                            label = { Text(lvl.code) }
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                FilledTonalButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.testTag("add_resource_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("افزودن")
                }
            }
        }

        linkError?.let { msg ->
            item {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = msg,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateBox(
                    icon = Icons.Default.Explore,
                    title = "منبعی در این فیلتر یافت نشد",
                    description = "فیلتر سطح یا ذخیره‌شده‌ها را تغییر دهید یا منبع جدیدی اضافه کنید."
                )
            }
        } else {
            items(filtered, key = { it.id }) { res ->
                var sliderValue by remember(res.id, res.progressPercent) {
                    mutableFloatStateOf(res.progressPercent.toFloat())
                }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("explore_card_${res.id}"),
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
                                Text(
                                    text = res.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "${res.creator} • ${res.contentType}" +
                                        if (res.duration.isNotBlank()) " • ${res.duration}" else "",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = res.levelEnum.code,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = res.persianDescription,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (res.topics.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                res.topics.forEach { topic ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = topic,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "پیشرفت مطالعه/شنیدن: ${sliderValue.roundToInt()}٪",
                                    style = MaterialTheme.typography.labelMedium
                                )
                                if (res.completed) {
                                    Text(
                                        text = "تکمیل‌شده",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                            }
                            Slider(
                                value = sliderValue,
                                onValueChange = { sliderValue = it },
                                valueRange = 0f..100f,
                                onValueChangeFinished = {
                                    val pct = sliderValue.roundToInt()
                                    onUpdateProgress(res, pct >= 100 || res.completed, pct, res.personalNote)
                                }
                            )
                        }

                        if (res.personalNote.isNotBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "یادداشت من: ${res.personalNote}",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        HorizontalDivider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    try {
                                        val safeUrl = if (res.url.startsWith("http://") || res.url.startsWith("https://")) {
                                            res.url
                                        } else {
                                            "https://${res.url}"
                                        }
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl))
                                        context.startActivity(intent)
                                        linkError = null
                                    } catch (e: Exception) {
                                        linkError = "امکان باز کردن لینک وجود ندارد: ${res.url}"
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("باز کردن")
                            }
                            IconButton(
                                onClick = { onToggleSave(res) },
                                modifier = Modifier.testTag("explore_save_${res.id}")
                            ) {
                                Icon(
                                    imageVector = if (res.saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = if (res.saved) "حذف از ذخیره‌شده‌ها" else "ذخیره منبع",
                                    tint = if (res.saved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = {
                                    val nextDone = !res.completed
                                    val nextPct = if (nextDone) 100 else res.progressPercent
                                    onUpdateProgress(res, nextDone, nextPct, res.personalNote)
                                },
                                modifier = Modifier.testTag("explore_complete_${res.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "علامت‌گذاری تکمیل",
                                    tint = if (res.completed) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { editingNoteTarget = res },
                                modifier = Modifier.testTag("explore_note_btn_${res.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.EditNote,
                                    contentDescription = "افزودن یادداشت شخصی"
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    editingNoteTarget?.let { target ->
        var noteText by remember(target.id) { mutableStateOf(target.personalNote) }
        AlertDialog(
            onDismissRequest = { editingNoteTarget = null },
            title = { Text("یادداشت شخصی برای منبع") },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("نکات یا لغات جدید این منبع") },
                    modifier = Modifier.fillMaxWidth().testTag("explore_note_input"),
                    minLines = 3
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProgress(target, target.completed, target.progressPercent, noteText.trim())
                        editingNoteTarget = null
                    },
                    modifier = Modifier.testTag("explore_note_save_btn")
                ) {
                    Text("ذخیره")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingNoteTarget = null }) { Text("انصراف") }
            }
        )
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var creator by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("https://") }
        var contentType by remember { mutableStateOf("پادکست / ویدئو") }
        var desc by remember { mutableStateOf("") }
        var level by remember { mutableStateOf(DifficultyLevel.A1) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("افزودن منبع جدید") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("عنوان منبع *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = url,
                        onValueChange = { url = it },
                        label = { Text("لینک وب‌سایت یا ویدئو *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = creator,
                        onValueChange = { creator = it },
                        label = { Text("سازنده یا کانال") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = contentType,
                        onValueChange = { contentType = it },
                        label = { Text("نوع محتوا") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        DifficultyLevel.entries.forEach { lvl ->
                            FilterChip(
                                selected = level == lvl,
                                onClick = { level = lvl },
                                label = { Text(lvl.code) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("توضیح کوتاه") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddCustomResource(title.trim(), creator.trim(), level, contentType.trim(), desc.trim(), url.trim())
                        showAddDialog = false
                    },
                    enabled = title.isNotBlank() && url.trim().length > 8
                ) {
                    Text("افزودن")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("انصراف") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TestsScreen(
    questions: List<InteractiveQuestion>,
    adaptiveQuestion: InteractiveQuestion?,
    isGeneratingAiQuestion: Boolean,
    onGenerateAiQuestion: () -> Unit,
    onClearAdaptiveQuestion: () -> Unit,
    onSpeak: (String) -> Unit,
    onSaveQuizResult: (topic: String, exerciseType: String, total: Int, correct: Int, mistakes: List<String>) -> Unit
) {
    var selectedType by remember { mutableStateOf<ExerciseType?>(null) }

    val activeDeck = remember(questions, selectedType) {
        if (selectedType == null) questions else questions.filter { it.type == selectedType }
    }

    var currentIndex by remember(selectedType) { mutableIntStateOf(0) }
    var selectedOption by remember(selectedType, currentIndex, adaptiveQuestion?.id) { mutableStateOf<Int?>(null) }
    var typedAnswer by remember(selectedType, currentIndex, adaptiveQuestion?.id) { mutableStateOf("") }
    var arrangedWords by remember(selectedType, currentIndex, adaptiveQuestion?.id) { mutableStateOf<List<String>>(emptyList()) }
    var hasSubmitted by remember(selectedType, currentIndex, adaptiveQuestion?.id) { mutableStateOf(false) }
    var isCurrentCorrect by remember(selectedType, currentIndex, adaptiveQuestion?.id) { mutableStateOf(false) }
    var correctCount by remember(selectedType) { mutableIntStateOf(0) }
    var mistakes by remember(selectedType) { mutableStateOf<List<String>>(emptyList()) }
    var sessionCompleted by remember(selectedType) { mutableStateOf(false) }

    val currentQuestion = adaptiveQuestion ?: activeDeck.getOrNull(currentIndex)

    fun normalizeArmenian(raw: String): String =
        raw.replace(Regex("[՞։,.!؟«»\"'\\s]+"), " ").trim().lowercase()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "آزمون‌ها و تمرین‌های تعاملی",
                subtitle = "هر بار یک سؤال، با بررسی فوری، توضیح فارسی و تلفظ پاسخ درست"
            )
        }

        item {
            FilledTonalButton(
                onClick = onGenerateAiQuestion,
                enabled = !isGeneratingAiQuestion,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("generate_ai_question_btn")
            ) {
                if (isGeneratingAiQuestion) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("در حال طراحی سؤال هوشمند از اشتباهات شما...")
                } else {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("تولید سؤال هوشمند متناسب با نقاط ضعف من")
                }
            }
        }

        if (adaptiveQuestion == null) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedType == null,
                            onClick = { selectedType = null },
                            label = { Text("آزمون جامع (${questions.size})") }
                        )
                    }
                    items(ExerciseType.entries) { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = if (selectedType == type) null else type },
                            label = { Text(type.persianTitle) }
                        )
                    }
                }
            }
        } else {
            item {
                AssistChip(
                    onClick = onClearAdaptiveQuestion,
                    label = { Text("بازگشت به مجموعه آزمون‌های درس") }
                )
            }
        }

        if (sessionCompleted && adaptiveQuestion == null) {
            val total = activeDeck.size.coerceAtLeast(1)
            val pct = (correctCount * 100) / total
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "نتیجه آزمون: $pct٪ ($correctCount از $total پاسخ درست)",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (mistakes.isEmpty()) {
                            Text(
                                text = "فوق‌العاده بود! تمام سؤالات این بخش را بدون اشتباه پاسخ دادید.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        } else {
                            Text(
                                text = "موارد نیازمند مرور (${mistakes.size}):",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            mistakes.forEach { m ->
                                Text(text = "• $m", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        Button(
                            onClick = {
                                currentIndex = 0
                                correctCount = 0
                                mistakes = emptyList()
                                sessionCompleted = false
                            },
                            modifier = Modifier.fillMaxWidth().testTag("restart_test_btn")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("شروع مجدد آزمون")
                        }
                    }
                }
            }
        } else if (currentQuestion == null) {
            item {
                EmptyStateBox(
                    icon = Icons.Default.Quiz,
                    title = "سؤالی در این دسته نیست",
                    description = "نوع تمرین دیگری را انتخاب کنید."
                )
            }
        } else {
            item {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (adaptiveQuestion != null) "سؤال هوشمند شخصی‌سازی‌شده"
                                else "پرسش ${currentIndex + 1} از ${activeDeck.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = currentQuestion.type.persianTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = currentQuestion.promptPersian,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                        )

                        if (currentQuestion.armenianPrompt.isNotBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        ArmenianText(
                                            text = currentQuestion.armenianPrompt,
                                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (currentQuestion.armenianPromptPronunciation.isNotBlank()) {
                                            Text(
                                                text = "تلفظ: ${currentQuestion.armenianPromptPronunciation}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                    }
                                    IconButton(onClick = { onSpeak(currentQuestion.armenianPrompt) }) {
                                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "شنیدن عبارت")
                                    }
                                }
                            }
                        }

                        when {
                            currentQuestion.options.isNotEmpty() -> {
                                currentQuestion.options.forEachIndexed { idx, opt ->
                                    val isCorrect = idx == currentQuestion.correctOptionIndex
                                    val bg = when {
                                        !hasSubmitted && selectedOption == idx -> MaterialTheme.colorScheme.primaryContainer
                                        !hasSubmitted -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                        isCorrect -> MaterialTheme.colorScheme.tertiaryContainer
                                        selectedOption == idx -> MaterialTheme.colorScheme.errorContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                    }
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(bg)
                                            .clickable(enabled = !hasSubmitted) { selectedOption = idx }
                                            .padding(12.dp)
                                            .testTag("test_option_$idx"),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        if (currentQuestion.type == ExerciseType.ARMENIAN_TO_PERSIAN && !hasSubmitted) {
                                            Text(
                                                text = opt.persianTranslation,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                                            )
                                        } else {
                                            ArmenianText(
                                                text = opt.armenian,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                            )
                                            Text(
                                                text = "تلفظ: ${opt.persianPronunciation}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                            if (hasSubmitted) {
                                                Text(
                                                    text = "معنی: ${opt.persianTranslation}",
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            currentQuestion.type == ExerciseType.ARRANGE_WORDS && currentQuestion.wordTiles.isNotEmpty() -> {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("جمله ساخته‌شده شما:", style = MaterialTheme.typography.labelMedium)
                                        ArmenianText(
                                            text = arrangedWords.joinToString(" ").ifBlank { "..." },
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    currentQuestion.wordTiles.forEach { tile ->
                                        val used = tile in arrangedWords
                                        FilterChip(
                                            selected = used,
                                            onClick = {
                                                if (!hasSubmitted) {
                                                    arrangedWords = if (used) arrangedWords - tile else arrangedWords + tile
                                                }
                                            },
                                            label = { ArmenianText(text = tile, style = MaterialTheme.typography.bodyLarge) }
                                        )
                                    }
                                }
                                if (!hasSubmitted && arrangedWords.isNotEmpty()) {
                                    OutlinedButton(onClick = { arrangedWords = emptyList() }) {
                                        Text("پاک کردن چیدمان")
                                    }
                                }
                            }

                            else -> {
                                OutlinedTextField(
                                    value = typedAnswer,
                                    onValueChange = { typedAnswer = it },
                                    enabled = !hasSubmitted,
                                    label = { Text("پاسخ ارمنی خود را بنویسید") },
                                    modifier = Modifier.fillMaxWidth().testTag("test_text_input")
                                )
                            }
                        }

                        if (!hasSubmitted) {
                            val canSubmit = when {
                                currentQuestion.options.isNotEmpty() -> selectedOption != null
                                currentQuestion.type == ExerciseType.ARRANGE_WORDS -> arrangedWords.isNotEmpty()
                                else -> typedAnswer.isNotBlank()
                            }
                            Button(
                                onClick = {
                                    val right = when {
                                        currentQuestion.options.isNotEmpty() ->
                                            selectedOption == currentQuestion.correctOptionIndex
                                        currentQuestion.type == ExerciseType.ARRANGE_WORDS ->
                                            normalizeArmenian(arrangedWords.joinToString(" ")) ==
                                                normalizeArmenian(currentQuestion.expectedArmenianAnswer)
                                        else ->
                                            normalizeArmenian(typedAnswer) ==
                                                normalizeArmenian(currentQuestion.expectedArmenianAnswer)
                                    }
                                    isCurrentCorrect = right
                                    hasSubmitted = true
                                    if (adaptiveQuestion == null) {
                                        if (right) {
                                            correctCount++
                                        } else {
                                            mistakes = mistakes + "${currentQuestion.topic}|${currentQuestion.expectedArmenianAnswer} (${currentQuestion.expectedPronunciation})"
                                        }
                                    }
                                },
                                enabled = canSubmit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("test_submit_btn")
                            ) {
                                Text("بررسی پاسخ")
                            }
                        } else {
                            HorizontalDivider()
                            Text(
                                text = if (isCurrentCorrect) "آفرین! پاسخ کاملاً درست است." else "نیاز به مرور:",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isCurrentCorrect) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = currentQuestion.explanationPersian,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            ArmenianTripletBlock(
                                armenian = currentQuestion.expectedArmenianAnswer,
                                persianPronunciation = currentQuestion.expectedPronunciation,
                                persianTranslation = currentQuestion.expectedTranslation,
                                onSpeak = { onSpeak(currentQuestion.expectedArmenianAnswer) }
                            )
                            Button(
                                onClick = {
                                    if (adaptiveQuestion != null) {
                                        onClearAdaptiveQuestion()
                                    } else if (currentIndex + 1 < activeDeck.size) {
                                        currentIndex++
                                    } else {
                                        sessionCompleted = true
                                        onSaveQuizResult(
                                            selectedType?.persianTitle ?: "آزمون جامع",
                                            (selectedType ?: ExerciseType.MULTIPLE_CHOICE).name,
                                            activeDeck.size,
                                            correctCount,
                                            mistakes
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("test_next_btn")
                            ) {
                                Text(
                                    when {
                                        adaptiveQuestion != null -> "تمام"
                                        currentIndex + 1 < activeDeck.size -> "سؤال بعدی"
                                        else -> "مشاهده نتیجه نهایی و ثبت پیشرفت"
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
