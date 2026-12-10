package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.ConversationCategory
import com.example.data.ConversationLesson
import com.example.data.TutorMessageRecord
import com.example.data.VocabCategory
import com.example.data.VocabItem
import com.example.ui.components.ArmenianText
import com.example.ui.components.ArmenianTripletBlock
import com.example.ui.components.SectionHeader
import com.example.viewmodel.AiCallState
import com.example.viewmodel.RolePlayUiState

@Composable
fun ConversationScreen(
    lessons: List<ConversationLesson>,
    completedIds: List<String>,
    rolePlayState: RolePlayUiState,
    onOpenLesson: (ConversationLesson) -> Unit,
    onCompleteLesson: (String) -> Unit,
    onStartRolePlay: (ConversationLesson) -> Unit,
    onSendRolePlay: (ConversationLesson, String) -> Unit,
    onSpeak: (String) -> Unit,
    onStartSpeechRecognition: (onResult: (String) -> Unit, onError: (String) -> Unit) -> Unit,
    onAddWordToLeitner: (VocabItem) -> Unit
) {
    var selectedCategory by remember { mutableStateOf<ConversationCategory?>(null) }
    var activeLesson by remember { mutableStateOf<ConversationLesson?>(null) }

    if (activeLesson != null) {
        BackHandler { activeLesson = null }
        ConversationDetailView(
            lesson = activeLesson!!,
            isCompleted = activeLesson!!.id in completedIds,
            rolePlayState = rolePlayState,
            onBack = { activeLesson = null },
            onCompleteLesson = { onCompleteLesson(activeLesson!!.id) },
            onStartRolePlay = { onStartRolePlay(activeLesson!!) },
            onSendRolePlay = { text -> onSendRolePlay(activeLesson!!, text) },
            onSpeak = onSpeak,
            onStartSpeechRecognition = onStartSpeechRecognition,
            onAddWordToLeitner = onAddWordToLeitner
        )
        return
    }

    val filtered = remember(lessons, selectedCategory) {
        if (selectedCategory == null) lessons else lessons.filter { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "مکالمات واقعی زندگی در ارمنستان",
                subtitle = "۱۸ موقعیت کاربردی با تلفظ فارسی هر خط و تمرین نقش‌آفرینی با هوش مصنوعی"
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("همه موقعیت‌ها") }
                    )
                }
                items(ConversationCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(cat.persianTitle) }
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { lesson ->
            val done = lesson.id in completedIds
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onOpenLesson(lesson)
                        activeLesson = lesson
                    }
                    .testTag("conversation_card_${lesson.id}"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = if (done) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = lesson.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Text(
                            text = "${lesson.category.persianTitle} • ${lesson.level.persianLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = lesson.scenarioPersian,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConversationDetailView(
    lesson: ConversationLesson,
    isCompleted: Boolean,
    rolePlayState: RolePlayUiState,
    onBack: () -> Unit,
    onCompleteLesson: () -> Unit,
    onStartRolePlay: () -> Unit,
    onSendRolePlay: (String) -> Unit,
    onSpeak: (String) -> Unit,
    onStartSpeechRecognition: (onResult: (String) -> Unit, onError: (String) -> Unit) -> Unit,
    onAddWordToLeitner: (VocabItem) -> Unit
) {
    val context = LocalContext.current
    var rolePlayMode by remember(lesson.id) { mutableStateOf(false) }
    var userDraft by remember { mutableStateOf("") }
    var micNotice by remember { mutableStateOf<String?>(null) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onStartSpeechRecognition(
                { recognized -> userDraft = recognized; micNotice = null },
                { err -> micNotice = err }
            )
        } else {
            micNotice = "برای گفتن پاسخ به زبان ارمنی، دسترسی میکروفون لازم است."
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(lesson.title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    Text(lesson.scenarioPersian, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !rolePlayMode,
                    onClick = { rolePlayMode = false },
                    label = { Text("متن مکالمه و واژگان") }
                )
                FilterChip(
                    selected = rolePlayMode,
                    onClick = {
                        rolePlayMode = true
                        if (rolePlayState.activeLessonId != lesson.id) {
                            onStartRolePlay()
                        }
                    },
                    label = { Text("نقش‌آفرینی با هوش مصنوعی") },
                    modifier = Modifier.testTag("start_roleplay_chip")
                )
            }
        }

        if (!rolePlayMode) {
            items(lesson.dialogue) { line ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = line.speaker,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            IconButton(onClick = { onSpeak(line.armenian) }) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "پخش صدا")
                            }
                        }
                        ArmenianText(
                            text = line.armenian,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "تلفظ: ${line.persianPronunciation}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "معنی: ${line.persianTranslation}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("واژگان مهم این مکالمه", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        lesson.keyVocabulary.forEach { v ->
                            ArmenianTripletBlock(
                                armenian = v.armenian,
                                persianPronunciation = v.persianPronunciation,
                                persianTranslation = v.persianTranslation,
                                onSpeak = { onSpeak(v.armenian) }
                            )
                            AssistChip(
                                onClick = {
                                    onAddWordToLeitner(
                                        VocabItem(
                                            id = "conv_v_${v.armenian.hashCode()}",
                                            armenian = v.armenian,
                                            persianPronunciation = v.persianPronunciation,
                                            persianMeaning = v.persianTranslation,
                                            category = VocabCategory.DAILY_LIFE_ARMENIA.name,
                                            difficulty = lesson.level.code
                                        )
                                    )
                                },
                                label = { Text("افزودن «${v.armenian}» به لایتنر") }
                            )
                        }
                        HorizontalDivider()
                        Text("عبارات کاربردی", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        lesson.usefulExpressions.forEach { ex ->
                            ArmenianTripletBlock(
                                armenian = ex.armenian,
                                persianPronunciation = ex.persianPronunciation,
                                persianTranslation = ex.persianTranslation,
                                onSpeak = { onSpeak(ex.armenian) }
                            )
                        }
                        Button(
                            onClick = onCompleteLesson,
                            modifier = Modifier.fillMaxWidth().testTag("complete_conversation_btn")
                        ) {
                            Text(if (isCompleted) "مکالمه قبلاً ثبت شده" else "تکمیل و ثبت مکالمه")
                        }
                    }
                }
            }
        } else {
            item {
                Text(
                    text = "به ارمنی شرقی پاسخ دهید (نوشتن یا میکروفون). معلم هوشمند پاسخ شما را اصلاح، تلفظ فارسی را نمایش و مکالمه را ادامه می‌دهد.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            items(rolePlayState.turns) { turn ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (turn.isUser) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (turn.isUser) "پاسخ شما:" else "طرف مقابل:",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        ArmenianText(
                            text = turn.armenian,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (turn.pronunciation.isNotBlank()) {
                            Text("تلفظ: ${turn.pronunciation}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                        }
                        if (turn.translation.isNotBlank()) {
                            Text("معنی: ${turn.translation}", style = MaterialTheme.typography.bodySmall)
                        }
                        turn.feedback?.let { fb ->
                            HorizontalDivider()
                            Text("۱. جمله شما: ${fb.originalUserText}", style = MaterialTheme.typography.bodySmall)
                            Text("۲. جمله اصلاح‌شده / طبیعی:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                            ArmenianText(text = fb.correctedArmenian, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
                            Text("۳. تلفظ فارسی: ${fb.correctedPronunciation}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                            Text("۴. توضیح: ${fb.explanationPersian}", style = MaterialTheme.typography.bodySmall)
                            if (fb.extraExampleArmenian.isNotBlank()) {
                                Text("۵. یک مثال اضافه:", style = MaterialTheme.typography.labelSmall)
                                ArmenianTripletBlock(
                                    armenian = fb.extraExampleArmenian,
                                    persianPronunciation = fb.extraExamplePronunciation,
                                    persianTranslation = fb.extraExampleTranslation,
                                    onSpeak = { onSpeak(fb.extraExampleArmenian) }
                                )
                            }
                        }
                    }
                }
            }

            if (rolePlayState.isLoading) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Text("در حال بررسی و نوشتن پاسخ...", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            rolePlayState.errorMessage?.let { err ->
                item {
                    Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.medium) {
                        Text(err, modifier = Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onErrorContainer)
                    }
                }
            }

            micNotice?.let { msg ->
                item {
                    Text(msg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = userDraft,
                        onValueChange = { userDraft = it },
                        modifier = Modifier.weight(1f).testTag("roleplay_input"),
                        placeholder = { Text("پاسخ ارمنی خود را بنویسید...") }
                    )
                    IconButton(
                        onClick = {
                            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                                PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                onStartSpeechRecognition(
                                    { recognized -> userDraft = recognized; micNotice = null },
                                    { err -> micNotice = err }
                                )
                            } else {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = "پاسخ صوتی")
                    }
                    IconButton(
                        onClick = {
                            if (userDraft.isNotBlank()) {
                                onSendRolePlay(userDraft)
                                userDraft = ""
                            }
                        },
                        enabled = userDraft.isNotBlank() && !rolePlayState.isLoading,
                        modifier = Modifier.testTag("roleplay_send_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "ارسال")
                    }
                }
            }
        }
    }
}

@Composable
fun AiTutorScreen(
    messages: List<TutorMessageRecord>,
    aiState: AiCallState,
    onSendMessage: (String) -> Unit,
    onClearChat: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    val quickPrompts = remember {
        listOf(
            "تفاوت ուր، որտեղ و որտեղից را با مثال توضیح بده",
            "با لغات قبلی من ۳ جمله روزمره بساز",
            "چند تمرین از اشتباهات قبلی‌ام بده",
            "تفاوت لحن رسمی و دوستانه در سلام کردن ارمنی چیست؟"
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_tutor_avatar_1796925258284),
                    contentDescription = "آواتار معلم هوشمند ارمنی",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "معلم خصوصی ارمنی شرقی",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "همه توضیحات به فارسی + تلفظ فارسی و اصلاح اشتباهات شما",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onClearChat) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = "پاک کردن تاریخچه گفتگو")
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickPrompts) { prompt ->
                AssistChip(
                    onClick = { onSendMessage(prompt) },
                    label = { Text(prompt) },
                    leadingIcon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty() && aiState is AiCallState.Idle) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "سلام! من معلم خصوصی ارمنی شرقی شما هستم.",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "هر سؤالی درباره کلمات، گرامر، تلفظ، اجاره خانه، خرید یا مکالمات روزمره ایروان دارید بپرسید. همیشه املای ارمنی، تلفظ دقیق فارسی و ترجمه را برایتان می‌نویسم.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                val isUser = msg.role == "user"
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isUser) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surface,
                    tonalElevation = if (isUser) 0.dp else 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (isUser) "شما" else "معلم هوشمند",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            when (aiState) {
                is AiCallState.Loading -> {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Text("معلم در حال فکر کردن و نوشتن پاسخ است...")
                        }
                    }
                }
                is AiCallState.Streaming -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("معلم هوشمند (در حال نوشتن...)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                                Spacer(Modifier.height(4.dp))
                                Text(aiState.text, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
                is AiCallState.Error -> {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = aiState.message,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
                AiCallState.Idle -> {}
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f).testTag("tutor_input"),
                placeholder = { Text("سؤال خود را به فارسی یا ارمنی بنویسید...") },
                maxLines = 3
            )
            FilledTonalButton(
                onClick = {
                    onSendMessage(input)
                    input = ""
                },
                enabled = input.isNotBlank() && aiState !is AiCallState.Loading && aiState !is AiCallState.Streaming,
                modifier = Modifier.testTag("tutor_send_btn")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "ارسال")
            }
        }
    }
}
