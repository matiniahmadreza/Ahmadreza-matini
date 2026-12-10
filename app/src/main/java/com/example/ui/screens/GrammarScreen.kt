package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GrammarGroup
import com.example.data.GrammarLesson
import com.example.ui.components.ArmenianText
import com.example.ui.components.ArmenianTripletBlock
import com.example.ui.components.SectionHeader

@Composable
fun GrammarScreen(
    lessons: List<GrammarLesson>,
    completedIds: List<String>,
    initialLessonId: String? = null,
    onOpenLesson: (GrammarLesson) -> Unit,
    onCompleteLesson: (String) -> Unit,
    onSpeak: (String) -> Unit
) {
    var selectedLesson by remember(initialLessonId) {
        mutableStateOf(lessons.firstOrNull { it.id == initialLessonId })
    }

    if (selectedLesson != null) {
        BackHandler { selectedLesson = null }
        GrammarLessonDetailView(
            lesson = selectedLesson!!,
            isCompleted = selectedLesson!!.id in completedIds,
            onBack = { selectedLesson = null },
            onCompleteLesson = { onCompleteLesson(selectedLesson!!.id) },
            onSpeak = onSpeak
        )
        return
    }

    val grouped = remember(lessons) { lessons.groupBy { it.group } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("grammar_detail_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "آموزش گرامر ارمنی شرقی",
                subtitle = "درس‌های ساختاریافته با جداول صرف، تلفظ فارسی، اشتباهات رایج و آزمون پایانی"
            )
        }

        GrammarGroup.entries.forEach { group ->
            val groupLessons = grouped[group].orEmpty()
            if (groupLessons.isNotEmpty()) {
                item {
                    Text(
                        text = group.persianTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                items(groupLessons, key = { it.id }) { lesson ->
                    val done = lesson.id in completedIds
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onOpenLesson(lesson)
                                selectedLesson = lesson
                            }
                            .testTag("grammar_lesson_${lesson.id}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.School,
                                contentDescription = null,
                                tint = if (done) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = lesson.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                                )
                                Text(
                                    text = "${lesson.level.persianLabel} • ${lesson.tables.size} جدول • ${lesson.quizQuestions.size} پرسش پایانی",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (done) {
                                Surface(
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Text(
                                        text = "تکمیل‌شده",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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

@Composable
private fun GrammarLessonDetailView(
    lesson: GrammarLesson,
    isCompleted: Boolean,
    onBack: () -> Unit,
    onCompleteLesson: () -> Unit,
    onSpeak: (String) -> Unit
) {
    var quizIndex by remember(lesson.id) { mutableIntStateOf(0) }
    var selectedOption by remember(lesson.id, quizIndex) { mutableStateOf<Int?>(null) }
    var quizFinished by remember(lesson.id) { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = lesson.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "${lesson.group.persianTitle} • ${lesson.level.persianLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Persian Explanation
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "توضیح درس",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = lesson.explanationPersian,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }

        // Grammar Tables
        items(lesson.tables) { table ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = table.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    table.rows.forEach { row ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSpeak(row.armenian) }
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = row.label,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    ArmenianText(
                                        text = row.armenian,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = "تلفظ: ${row.persianPronunciation}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = "معنی: ${row.persianMeaning}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }

        // Practical Examples
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "مثال‌های کاربردی",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    lesson.examples.forEach { ex ->
                        ArmenianTripletBlock(
                            armenian = ex.armenian,
                            persianPronunciation = ex.persianPronunciation,
                            persianTranslation = ex.persianTranslation,
                            note = ex.note,
                            onSpeak = { onSpeak(ex.armenian) }
                        )
                    }
                }
            }
        }

        // Common Mistakes
        if (lesson.commonMistakes.isNotEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f))) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Text(
                                text = "اشتباهات رایج",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        lesson.commonMistakes.forEach { m ->
                            Text("نادرست:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                            ArmenianText(text = m.wrongArmenian, style = MaterialTheme.typography.bodyMedium)
                            Text("تلفظ نادرست: ${m.wrongPronunciation}", style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(4.dp))
                            Text("درست:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                            ArmenianText(text = m.correctArmenian, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                            Text("تلفظ درست: ${m.correctPronunciation}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                            Text(m.persianExplanation, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }

        // End of Lesson Quiz (One Question at a Time!)
        if (lesson.quizQuestions.isNotEmpty()) {
            item(key = "grammar_quiz_card") {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "آزمون کوتاه پایان درس",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )

                        if (quizFinished) {
                            Text(
                                text = "عالی بود! تمام پرسش‌های این درس را پاسخ دادید.",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            Button(
                                onClick = onCompleteLesson,
                                modifier = Modifier.fillMaxWidth().testTag("complete_grammar_lesson_btn")
                            ) {
                                Text(if (isCompleted) "درس قبلاً تکمیل شده" else "ثبت تکمیل درس")
                            }
                            OutlinedButton(
                                onClick = {
                                    quizIndex = 0
                                    quizFinished = false
                                    selectedOption = null
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("تمرین مجدد آزمون")
                            }
                        } else {
                            val question = lesson.quizQuestions[quizIndex]
                            Text(
                                text = "پرسش ${quizIndex + 1} از ${lesson.quizQuestions.size}: ${question.promptPersian}",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                            )

                            question.options.forEachIndexed { idx, opt ->
                                val chosen = selectedOption != null
                                val isCorrect = idx == question.correctIndex
                                val bg = when {
                                    !chosen -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    isCorrect -> MaterialTheme.colorScheme.tertiaryContainer
                                    selectedOption == idx -> MaterialTheme.colorScheme.errorContainer
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(bg)
                                        .clickable(enabled = !chosen) { selectedOption = idx }
                                        .padding(12.dp)
                                        .testTag("grammar_option_$idx"),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    ArmenianText(
                                        text = opt.armenian,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "تلفظ: ${opt.persianPronunciation}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Text(
                                        text = opt.persianTranslation,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }

                            if (selectedOption != null) {
                                val correctOpt = question.options[question.correctIndex]
                                HorizontalDivider()
                                Text(
                                    text = if (selectedOption == question.correctIndex) "آفرین! پاسخ درست است." else "نیاز به مرور:",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (selectedOption == question.correctIndex) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                                )
                                Text(question.explanationPersian, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = "پاسخ صحیح: ${correctOpt.armenian} (تلفظ: ${correctOpt.persianPronunciation})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Button(
                                    onClick = {
                                        if (quizIndex + 1 < lesson.quizQuestions.size) {
                                            quizIndex++
                                            selectedOption = null
                                        } else {
                                            quizFinished = true
                                            onCompleteLesson()
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("grammar_next_question_btn")
                                ) {
                                    Text(if (quizIndex + 1 < lesson.quizQuestions.size) "پرسش بعدی" else "پایان آزمون و ثبت درس")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
