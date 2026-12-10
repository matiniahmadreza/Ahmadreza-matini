package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.audio.AudioCapabilityState
import com.example.data.LeitnerRating
import com.example.data.LeitnerScheduler
import com.example.data.ListeningExercise
import com.example.data.VocabCategory
import com.example.data.VocabItem
import com.example.ui.components.ArmenianText
import com.example.ui.components.ArmenianTripletBlock
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.SectionHeader

@Composable
fun LeitnerScreen(
    vocabulary: List<VocabItem>,
    onReviewCard: (VocabItem, LeitnerRating) -> Unit,
    onAddSuggestedWords: (List<VocabItem>) -> Unit,
    onSpeak: (String) -> Unit
) {
    val nowMs = remember { System.currentTimeMillis() }
    var selectedCategory by remember { mutableStateOf<VocabCategory?>(null) }
    var armenianToPersian by remember { mutableStateOf(true) }
    var shuffleMode by remember { mutableStateOf(false) }
    var onlyDueToday by remember { mutableStateOf(true) }
    var revealed by remember { mutableStateOf(false) }
    var currentIndex by remember { mutableIntStateOf(0) }

    val leitnerCards = remember(vocabulary, selectedCategory, onlyDueToday, shuffleMode) {
        val base = vocabulary.filter { item ->
            item.inLeitner && !item.deleted &&
                (selectedCategory == null || item.categoryEnum == selectedCategory) &&
                (!onlyDueToday || LeitnerScheduler.isDue(item, nowMs))
        }
        if (shuffleMode) base.shuffled() else base
    }

    val boxCounts = remember(vocabulary) {
        (1..5).map { b -> vocabulary.count { it.inLeitner && !it.deleted && it.leitnerBox == b } }
    }

    val boxLabels = remember {
        listOf(
            "جعبه ۱: مرور هر روز",
            "جعبه ۲: هر ۲ روز",
            "جعبه ۳: هر ۴ روز",
            "جعبه ۴: هر ۷ روز",
            "جعبه ۵: هر ۱۴ روز"
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "سیستم تکرار فاصله‌دار لایتنر",
                subtitle = "۵ جعبه با زمان‌بندی واقعی مرور (۱، ۲، ۴، ۷ و ۱۴ روز)"
            )
        }

        // 5 Boxes Summary Strip
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items((1..5).toList()) { box ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "${boxCounts[box - 1]} کارت",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = boxLabels[box - 1],
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }

        // Controls Row
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = onlyDueToday,
                        onClick = {
                            onlyDueToday = !onlyDueToday
                            currentIndex = 0
                            revealed = false
                        },
                        label = { Text(if (onlyDueToday) "فقط کارت‌های آماده مرور" else "همه کارت‌های لایتنر") }
                    )
                }
                item {
                    FilterChip(
                        selected = !armenianToPersian,
                        onClick = {
                            armenianToPersian = !armenianToPersian
                            revealed = false
                        },
                        label = { Text(if (armenianToPersian) "ارمنی به فارسی" else "فارسی به ارمنی") },
                        leadingIcon = { Icon(Icons.Default.SwapHoriz, contentDescription = null) }
                    )
                }
                item {
                    FilterChip(
                        selected = shuffleMode,
                        onClick = {
                            shuffleMode = !shuffleMode
                            currentIndex = 0
                            revealed = false
                        },
                        label = { Text("حالت تصادفی") },
                        leadingIcon = { Icon(Icons.Default.Shuffle, contentDescription = null) }
                    )
                }
            }
        }

        // Category Filter
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null; currentIndex = 0; revealed = false },
                        label = { Text("همه دسته‌ها") }
                    )
                }
                items(VocabCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = {
                            selectedCategory = if (selectedCategory == cat) null else cat
                            currentIndex = 0
                            revealed = false
                        },
                        label = { Text(cat.persianTitle) }
                    )
                }
            }
        }

        if (leitnerCards.isEmpty()) {
            item {
                val totalInLeitner = vocabulary.count { it.inLeitner && !it.deleted }
                EmptyStateBox(
                    icon = Icons.Default.Style,
                    title = if (totalInLeitner == 0) "هنوز کارتی در لایتنر ندارید" else "مرور امروز تمام شد!",
                    description = if (totalInLeitner == 0)
                        "از بخش لغات روی «+ لایتنر» بزنید یا لغات پایه امروز را همینجا اضافه کنید."
                    else "تمام کارت‌های موعددار امروز را مرور کردید. می‌توانید حالت «همه کارت‌های لایتنر» را انتخاب کنید."
                )
                if (totalInLeitner == 0) {
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            onAddSuggestedWords(vocabulary.take(5))
                        },
                        modifier = Modifier.fillMaxWidth().testTag("seed_leitner_btn")
                    ) {
                        Text("افزودن ۵ لغت پایه اول به جعبه ۱ لایتنر")
                    }
                }
            }
        } else {
            val safeIndex = currentIndex.coerceIn(0, leitnerCards.lastIndex)
            val card = leitnerCards[safeIndex]

            item {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "کارت ${safeIndex + 1} از ${leitnerCards.size}",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = "جعبه ${card.leitnerBox} (${LeitnerScheduler.intervalDaysForBox(card.leitnerBox)} روزه)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        HorizontalDivider()

                        // Front of Flashcard
                        if (armenianToPersian) {
                            ArmenianText(
                                text = card.armenian,
                                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            FilledTonalButton(onClick = { onSpeak(card.armenian) }) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("شنیدن تلفظ")
                            }
                        } else {
                            Text(
                                text = card.persianMeaning,
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = card.categoryEnum.persianTitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (!revealed) {
                            Button(
                                onClick = { revealed = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("leitner_reveal_btn")
                            ) {
                                Icon(Icons.Default.Visibility, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("نمایش پاسخ و تلفظ فارسی")
                            }
                        } else {
                            HorizontalDivider()
                            if (!armenianToPersian) {
                                ArmenianText(
                                    text = card.armenian,
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "تلفظ فارسی: ${card.persianPronunciation}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.secondary
                            )
                            if (armenianToPersian) {
                                Text(
                                    text = "معنی فارسی: ${card.persianMeaning}",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                            if (card.exampleArmenian.isNotBlank()) {
                                ArmenianTripletBlock(
                                    armenian = card.exampleArmenian,
                                    persianPronunciation = card.examplePronunciation,
                                    persianTranslation = card.exampleTranslation,
                                    onSpeak = { onSpeak(card.exampleArmenian) }
                                )
                            }

                            Text(
                                text = "چقدر این کارت را به خاطر داشتید؟",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        onReviewCard(card, LeitnerRating.FORGOT)
                                        revealed = false
                                        currentIndex = (safeIndex + 1) % leitnerCards.size.coerceAtLeast(1)
                                    },
                                    modifier = Modifier.weight(1f).testTag("leitner_forgot_btn")
                                ) {
                                    Text("فراموش کردم")
                                }
                                OutlinedButton(
                                    onClick = {
                                        onReviewCard(card, LeitnerRating.DIFFICULT)
                                        revealed = false
                                        currentIndex = (safeIndex + 1) % leitnerCards.size.coerceAtLeast(1)
                                    },
                                    modifier = Modifier.weight(1f).testTag("leitner_difficult_btn")
                                ) {
                                    Text("سخت بود")
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        onReviewCard(card, LeitnerRating.REMEMBERED)
                                        revealed = false
                                        currentIndex = (safeIndex + 1) % leitnerCards.size.coerceAtLeast(1)
                                    },
                                    modifier = Modifier.weight(1f).testTag("leitner_remembered_btn")
                                ) {
                                    Text("یادم بود")
                                }
                                Button(
                                    onClick = {
                                        onReviewCard(card, LeitnerRating.EASY)
                                        revealed = false
                                        currentIndex = (safeIndex + 1) % leitnerCards.size.coerceAtLeast(1)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.tertiary,
                                        contentColor = MaterialTheme.colorScheme.onTertiary
                                    ),
                                    modifier = Modifier.weight(1f).testTag("leitner_easy_btn")
                                ) {
                                    Text("آسان بود")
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
fun ListeningScreen(
    exercises: List<ListeningExercise>,
    audioState: AudioCapabilityState,
    onSpeak: (String, Boolean) -> Unit,
    onStartSpeechRecognition: (onResult: (String) -> Unit, onError: (String) -> Unit) -> Unit
) {
    val context = LocalContext.current
    var practiceResultById by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            practiceResultById = practiceResultById + ("_err" to "دسترسی میکروفون داده نشد.")
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "شنیداری و تمرین تلفظ (Shadowing)",
                subtitle = "گوش دادن با سرعت عادی و آهسته به همراه تکرار صوتی"
            )
        }

        // Honest TTS / Speech availability card
        item {
            Surface(
                color = if (audioState.armenianTtsAvailable) MaterialTheme.colorScheme.tertiaryContainer
                else MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Headphones, contentDescription = null)
                    Text(
                        text = audioState.statusMessage ?: if (audioState.armenianTtsAvailable)
                            "تلفظ صوتی ارمنی (hy-AM) روی این دستگاه آماده است. سرعت عادی یا آهسته را انتخاب کنید."
                        else
                            "توجه: بسته صوتی زبان ارمنی (hy-AM) روی این دستگاه نصب نشده است. می‌توانید تلفظ دقیق فارسی هر عبارت را بخوانید و در صورت پشتیبانی دستگاه از میکروفون استفاده کنید.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        items(exercises, key = { it.id }) { ex ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(ex.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = "${ex.typeLabel} • ${ex.level.code}",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    ArmenianTripletBlock(
                        armenian = ex.armenian,
                        persianPronunciation = ex.persianPronunciation,
                        persianTranslation = ex.persianTranslation,
                        note = ex.tipPersian
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onSpeak(ex.armenian, false) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("سرعت عادی")
                        }
                        FilledTonalButton(
                            onClick = { onSpeak(ex.armenian, true) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.SlowMotionVideo, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("سرعت آهسته")
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                                PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                onStartSpeechRecognition(
                                    { spoken ->
                                        val cleanTarget = ex.armenian.replace(Regex("[՞։,.]"), "").trim()
                                        val cleanSpoken = spoken.replace(Regex("[՞։,.]"), "").trim()
                                        val feedback = if (cleanSpoken.contains(cleanTarget, ignoreCase = true) ||
                                            cleanTarget.contains(cleanSpoken, ignoreCase = true)
                                        ) {
                                            "عالی! تشخیص گفتار: «$spoken» (تطابق خوب با عبارت هدف)"
                                        } else {
                                            "تشخیص داده‌شده: «$spoken». دوباره با تلفظ «${ex.persianPronunciation}» تمرین کنید."
                                        }
                                        practiceResultById = practiceResultById + (ex.id to feedback)
                                    },
                                    { err ->
                                        practiceResultById = practiceResultById + (ex.id to err)
                                    }
                                )
                            } else {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("تکرار و بررسی تلفظ با میکروفون")
                    }

                    practiceResultById[ex.id]?.let { result ->
                        Text(
                            text = result,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
    }
}
