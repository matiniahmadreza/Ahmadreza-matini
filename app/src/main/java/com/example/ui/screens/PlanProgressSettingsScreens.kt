package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.DailyPlanRecord
import com.example.data.DailyTaskBlueprint
import com.example.data.DifficultyLevel
import com.example.data.LearningStatus
import com.example.data.QuizResultRecord
import com.example.data.UserProfile
import com.example.data.VocabItem
import com.example.firebase.signOut
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.LeitnerBarChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatMetricCard
import kotlin.math.roundToInt

@Composable
fun DailyPlanScreen(
    profile: UserProfile,
    dailyPlan: DailyPlanRecord?,
    tasks: List<DailyTaskBlueprint>,
    onToggleTask: (DailyTaskBlueprint) -> Unit,
    onSaveNotes: (String) -> Unit,
    onUpdateDailyGoal: (Int) -> Unit,
    onNavigate: (String) -> Unit
) {
    val completedIds = dailyPlan?.completedTaskIds.orEmpty()
    val minutesCompleted = dailyPlan?.minutesCompleted ?: 0
    val goalMinutes = (dailyPlan?.goalMinutes ?: profile.dailyGoalMinutes).coerceAtLeast(10)
    val progress = (minutesCompleted.toFloat() / goalMinutes.toFloat()).coerceIn(0f, 1f)
    var notesDraft by remember(dailyPlan?.notes) { mutableStateOf(dailyPlan?.notes.orEmpty()) }
    var goalSlider by remember(profile.dailyGoalMinutes) { mutableFloatStateOf(profile.dailyGoalMinutes.toFloat()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "برنامه روزانه هوشمند",
                subtitle = "چیده شده بر اساس کارت‌های لایتنر، اشتباهات اخیر و درس‌های ناتمام"
            )
        }

        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "پیشرفت امروز: $minutesCompleted از $goalMinutes دقیقه",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${(progress * 100).roundToInt()}٪",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Text(
                        text = "تنظیم هدف روزانه: ${goalSlider.roundToInt()} دقیقه",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Slider(
                        value = goalSlider,
                        onValueChange = { goalSlider = it },
                        valueRange = 15f..90f,
                        steps = 14,
                        onValueChangeFinished = {
                            onUpdateDailyGoal(goalSlider.roundToInt())
                        }
                    )
                }
            }
        }

        items(tasks, key = { it.id }) { task ->
            val checked = task.id in completedIds
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleTask(task) }
                    .testTag("daily_task_${task.id}"),
                colors = CardDefaults.cardColors(
                    containerColor = if (checked) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.surface
                )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { onToggleTask(task) }
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Text(
                            text = task.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "زمان پیشنهادی: ${task.suggestedMinutes} دقیقه",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = { onNavigate(task.targetRoute) }) {
                        Icon(
                            imageVector = if (checked) Icons.Default.CheckCircle else Icons.Default.PlayArrow,
                            contentDescription = "شروع تمرین",
                            tint = if (checked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "یادداشت و بازتاب امروز",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    OutlinedTextField(
                        value = notesDraft,
                        onValueChange = { notesDraft = it },
                        label = { Text("کلمات یا عباراتی که امروز در زندگی روزمره در ارمنستان شنیدید") },
                        modifier = Modifier.fillMaxWidth().testTag("daily_notes_input"),
                        minLines = 3
                    )
                    Button(
                        onClick = { onSaveNotes(notesDraft) },
                        modifier = Modifier.fillMaxWidth().testTag("save_daily_notes_btn")
                    ) {
                        Text("ذخیره یادداشت روزانه")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProgressScreen(
    profile: UserProfile,
    vocabulary: List<VocabItem>,
    quizResults: List<QuizResultRecord>,
    totalGrammarLessons: Int,
    totalConversationLessons: Int
) {
    val masteredCount = remember(vocabulary) {
        vocabulary.count { it.statusEnum == LearningStatus.MASTERED }
    }
    val learningOrReviewCount = remember(vocabulary) {
        vocabulary.count { it.statusEnum == LearningStatus.LEARNING || it.statusEnum == LearningStatus.REVIEW }
    }
    val boxCounts = remember(vocabulary) {
        (1..5).map { b -> vocabulary.count { it.inLeitner && !it.deleted && it.leitnerBox == b } }
    }
    val avgQuizScore = remember(quizResults) {
        if (quizResults.isEmpty()) 0 else quizResults.map { it.score }.average().roundToInt()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "تحلیل پیشرفت من",
                subtitle = "گزارش تسلط بر واژگان، جعبه لایتنر، گرامر، مکالمه و آزمون‌ها"
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatMetricCard(
                        label = "تسلط کامل واژگان",
                        value = "$masteredCount واژه",
                        icon = Icons.Default.Translate,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricCard(
                        label = "در حال یادگیری/مرور",
                        value = "$learningOrReviewCount واژه",
                        icon = Icons.Default.Style,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatMetricCard(
                        label = "گرامر و مکالمه تکمیل‌شده",
                        value = "${profile.completedGrammarIds.size}/$totalGrammarLessons • ${profile.completedConversationIds.size}/$totalConversationLessons",
                        icon = Icons.Default.School,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricCard(
                        label = "میانگین نمرات آزمون",
                        value = if (quizResults.isEmpty()) "—" else "$avgQuizScore٪",
                        icon = Icons.Default.Timeline,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "وضعیت جعبه‌های لایتنر",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    LeitnerBarChart(boxCounts = boxCounts)
                }
            }
        }

        if (profile.weakTopics.isNotEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "موضوعات نیازمند تمرین بیشتر",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.error
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            profile.weakTopics.forEach { topic ->
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = topic,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "تاریخچه آزمون‌های اخیر",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        if (quizResults.isEmpty()) {
            item {
                EmptyStateBox(
                    icon = Icons.Default.RadioButtonUnchecked,
                    title = "هنوز آزمونی ثبت نشده است",
                    description = "پس از پایان اولین آزمون در بخش «آزمون‌ها»، نتیجه و تحلیل شما اینجا نمایش داده می‌شود."
                )
            }
        } else {
            items(quizResults.take(15), key = { it.id }) { res ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(res.topic, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text(
                                text = "${res.correctCount} از ${res.totalQuestions} پاسخ درست",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = if (res.score >= 70) MaterialTheme.colorScheme.tertiaryContainer
                            else MaterialTheme.colorScheme.errorContainer,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = "${res.score}٪",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    profile: UserProfile,
    onUpdatePreferences: (
        level: DifficultyLevel?,
        dailyGoalMinutes: Int?,
        darkThemeMode: String?,
        ttsSpeechRate: Double?
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var goalMinutes by remember(profile.dailyGoalMinutes) { mutableFloatStateOf(profile.dailyGoalMinutes.toFloat()) }
    var speechRate by remember(profile.ttsSpeechRate) { mutableFloatStateOf(profile.ttsSpeechRate.toFloat()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "تنظیمات شخصی",
                subtitle = "سفارشی‌سازی سطح یادگیری، هدف روزانه، سرعت تلفظ و ظاهر برنامه"
            )
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("سطح فعلی زبان ارمنی", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(DifficultyLevel.A1, DifficultyLevel.A2, DifficultyLevel.B1).forEach { lvl ->
                            FilterChip(
                                selected = DifficultyLevel.fromCode(profile.currentLevel) == lvl,
                                onClick = { onUpdatePreferences(lvl, null, null, null) },
                                label = { Text(lvl.code) },
                                modifier = Modifier.testTag("settings_level_${lvl.code}")
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "هدف مطالعه روزانه: ${goalMinutes.roundToInt()} دقیقه",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Slider(
                        value = goalMinutes,
                        onValueChange = { goalMinutes = it },
                        valueRange = 15f..90f,
                        steps = 14,
                        onValueChangeFinished = {
                            onUpdatePreferences(null, goalMinutes.roundToInt(), null, null)
                        }
                    )
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("تم ظاهری برنامه", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    val themes = listOf(
                        "SYSTEM" to "هماهنگ با سیستم",
                        "LIGHT" to "روشن",
                        "DARK" to "تیره"
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        themes.forEach { (key, label) ->
                            FilterChip(
                                selected = profile.darkThemeMode == key,
                                onClick = { onUpdatePreferences(null, null, key, null) },
                                label = { Text(label) },
                                modifier = Modifier.testTag("settings_theme_$key")
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "سرعت تلفظ صوتی (TTS): ${String.format("%.1f", speechRate)}x",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Slider(
                        value = speechRate,
                        onValueChange = { speechRate = it },
                        valueRange = 0.6f..1.3f,
                        onValueChangeFinished = {
                            onUpdatePreferences(null, null, null, speechRate.toDouble())
                        }
                    )
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("حساب کاربری گوگل و همگام‌سازی ابری", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Text(
                        text = "وارد شده با نام: ${profile.displayName.ifBlank { "زبان‌آموز ارمنی‌یار" }}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider()
                    OutlinedButton(
                        onClick = { signOut(credentialManager, scope) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth().testTag("sign_out_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("خروج از حساب کاربری")
                    }
                }
            }
        }
    }
}
