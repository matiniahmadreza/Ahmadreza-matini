package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ai.ArmenianAiRepository
import com.example.audio.ArmenianAudioManager
import com.example.data.LearningRepository
import com.example.data.UserProfile
import com.example.firebase.authStateFlow
import com.example.firebase.configureAppCheck
import com.example.ui.components.EmptyStateBox
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ConversationScreen
import com.example.ui.screens.DailyPlanScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.GrammarScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LeitnerScreen
import com.example.ui.screens.ListeningScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TestsScreen
import com.example.ui.screens.VocabularyScreen
import com.example.ui.theme.ArmenianYarTheme
import com.example.viewmodel.AppViewModel
import com.example.viewmodel.DataUiState
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private data class AppNavDestination(
    val route: String,
    val title: String,
    val icon: ImageVector,
    val primaryBar: Boolean = false
)

private val appDestinations = listOf(
    AppNavDestination("home", "خانه", Icons.Default.Home, primaryBar = true),
    AppNavDestination("vocabulary", "لغات", Icons.Default.Translate, primaryBar = true),
    AppNavDestination("grammar", "گرامر", Icons.AutoMirrored.Filled.MenuBook, primaryBar = true),
    AppNavDestination("conversation", "مکالمه", Icons.AutoMirrored.Filled.Chat),
    AppNavDestination("leitner", "جعبه لایتنر", Icons.Default.Style, primaryBar = true),
    AppNavDestination("listening", "شنیداری", Icons.Default.Headphones),
    AppNavDestination("explore", "اکسپلور", Icons.Default.Explore),
    AppNavDestination("tests", "آزمون‌ها", Icons.Default.Quiz),
    AppNavDestination("daily_plan", "برنامه روزانه", Icons.Default.DateRange),
    AppNavDestination("progress", "پیشرفت من", Icons.Default.Timeline),
    AppNavDestination("ai_tutor", "معلم هوشمند", Icons.Default.AutoAwesome, primaryBar = true),
    AppNavDestination("settings", "تنظیمات", Icons.Default.Settings)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current
            val db = remember {
                FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
            }
            val currentUser by Firebase.auth.authStateFlow().collectAsStateWithLifecycle(
                initialValue = Firebase.auth.currentUser
            )

            if (currentUser == null) {
                ArmenianYarTheme {
                    AuthScreen(onAuthSuccess = {})
                }
            } else {
                val uid = currentUser!!.uid
                val displayName = currentUser!!.displayName.orEmpty().ifBlank { "زبان‌آموز" }
                key(uid) {
                    val vm: AppViewModel = viewModel(
                        key = uid,
                        factory = viewModelFactory {
                            initializer {
                                AppViewModel(
                                    repository = LearningRepository(db = db),
                                    aiRepository = ArmenianAiRepository(),
                                    currentUserId = uid,
                                    userDisplayName = displayName
                                )
                            }
                        }
                    )
                    AuthenticatedAppShell(viewModel = vm)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedAppShell(viewModel: AppViewModel) {
    val context = LocalContext.current
    val audioManager = remember { ArmenianAudioManager(context.applicationContext) }
    DisposableEffect(audioManager) {
        onDispose { audioManager.release() }
    }

    val profileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val vocabState by viewModel.mergedVocabulary.collectAsStateWithLifecycle()
    val resourcesState by viewModel.mergedResources.collectAsStateWithLifecycle()
    val quizResults by viewModel.quizResults.collectAsStateWithLifecycle()
    val dailyPlan by viewModel.dailyPlan.collectAsStateWithLifecycle()
    val recommendedTasks by viewModel.recommendedDailyTasks.collectAsStateWithLifecycle()
    val tutorMessages by viewModel.tutorMessages.collectAsStateWithLifecycle()
    val aiTutorState by viewModel.aiTutorState.collectAsStateWithLifecycle()
    val rolePlayState by viewModel.rolePlayState.collectAsStateWithLifecycle()
    val adaptiveQuestion by viewModel.adaptiveQuestion.collectAsStateWithLifecycle()
    val isGeneratingQuestion by viewModel.isGeneratingQuestion.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val audioState by audioManager.state.collectAsStateWithLifecycle()

    val profile = (profileState as? DataUiState.Success)?.data
        ?: UserProfile(id = viewModel.currentUserId, userId = viewModel.currentUserId, displayName = viewModel.userDisplayName)

    val isDarkTheme = when (profile.darkThemeMode) {
        "LIGHT" -> false
        "DARK" -> true
        else -> isSystemInDarkTheme()
    }

    ArmenianYarTheme(darkTheme = isDarkTheme) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route ?: "home"
        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
        val scope = rememberCoroutineScope()
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(statusBanner) {
            statusBanner?.let { msg ->
                snackbarHostState.showSnackbar(msg)
                viewModel.clearBanner()
            }
        }

        LaunchedEffect(audioState.statusMessage) {
            audioState.statusMessage?.let { msg ->
                snackbarHostState.showSnackbar(msg)
                audioManager.clearStatusMessage()
            }
        }

        fun navigateTo(route: String) {
            navController.navigate(route) {
                popUpTo("home") { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }

        val currentTitle = appDestinations.firstOrNull {
            currentRoute == it.route || currentRoute.startsWith("${it.route}/")
        }?.title ?: "ارمنی‌یار"

        val ttsRate = profile.ttsSpeechRate.toFloat()

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 12.dp)
                    ) {
                        Text(
                            text = "ارمنی‌یار — ارمنی شرقی",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                        )
                        HorizontalDivider()
                        Spacer(Modifier.height(8.dp))
                        appDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route || currentRoute.startsWith("${dest.route}/")
                            NavigationDrawerItem(
                                label = { Text(dest.title) },
                                icon = { Icon(dest.icon, contentDescription = null) },
                                selected = selected,
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    navigateTo(dest.route)
                                },
                                modifier = Modifier
                                    .padding(horizontal = 12.dp, vertical = 2.dp)
                                    .testTag("drawer_nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp
                val primaryTabs = remember { appDestinations.filter { it.primaryBar } }

                Scaffold(
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    topBar = {
                        TopAppBar(
                            title = {
                                Text(
                                    text = currentTitle,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            },
                            navigationIcon = {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("open_drawer_btn")
                                ) {
                                    Icon(Icons.Default.Menu, contentDescription = "باز کردن منوی بخش‌ها")
                                }
                            }
                        )
                    },
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar {
                                primaryTabs.forEach { dest ->
                                    val selected = currentRoute == dest.route || currentRoute.startsWith("${dest.route}/")
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTo(dest.route) },
                                        icon = { Icon(dest.icon, contentDescription = dest.title) },
                                        label = { Text(dest.title, maxLines = 1) },
                                        modifier = Modifier.testTag("bottom_nav_${dest.route}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useRail) {
                            NavigationRail(modifier = Modifier.safeDrawingPadding()) {
                                primaryTabs.forEach { dest ->
                                    val selected = currentRoute == dest.route || currentRoute.startsWith("${dest.route}/")
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTo(dest.route) },
                                        icon = { Icon(dest.icon, contentDescription = dest.title) },
                                        label = { Text(dest.title) }
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            NavHost(
                                navController = navController,
                                startDestination = "home"
                            ) {
                                composable("home") {
                                    when (val vState = vocabState) {
                                        is DataUiState.Loading -> CenterLoading()
                                        is DataUiState.Error -> EmptyStateBox(
                                            icon = Icons.Default.Home,
                                            title = "خطا در بارگذاری اطلاعات",
                                            description = vState.message,
                                            modifier = Modifier.padding(16.dp)
                                        )
                                        is DataUiState.Success -> {
                                            HomeDashboardScreen(
                                                profile = profile,
                                                vocabulary = vState.data,
                                                dailyPlan = dailyPlan,
                                                recommendedTasks = recommendedTasks,
                                                onNavigate = { route -> navigateTo(route) },
                                                onContinueLastLesson = { lessonId ->
                                                    if (lessonId.startsWith("conv_")) {
                                                        navigateTo("conversation")
                                                    } else {
                                                        navigateTo("grammar/$lessonId")
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }

                                composable("vocabulary") {
                                    when (val vState = vocabState) {
                                        is DataUiState.Loading -> CenterLoading()
                                        is DataUiState.Error -> EmptyStateBox(
                                            icon = Icons.Default.Translate,
                                            title = "خطا در دریافت واژگان",
                                            description = vState.message,
                                            modifier = Modifier.padding(16.dp)
                                        )
                                        is DataUiState.Success -> {
                                            VocabularyScreen(
                                                vocabulary = vState.data,
                                                onSpeak = { txt -> audioManager.speakArmenian(txt, slow = false, baseRate = ttsRate) },
                                                onAddToLeitner = { item -> viewModel.addToLeitner(item) },
                                                onToggleFavorite = { item -> viewModel.toggleFavorite(item) },
                                                onChangeStatus = { item, st -> viewModel.updateLearningStatus(item, st) },
                                                onSaveVocab = { item -> viewModel.saveCustomOrEditedVocab(item) },
                                                onDeleteVocab = { item -> viewModel.deleteVocab(item) }
                                            )
                                        }
                                    }
                                }

                                composable("grammar") {
                                    GrammarScreen(
                                        lessons = viewModel.getInitialGrammarLessons(),
                                        completedIds = profile.completedGrammarIds,
                                        initialLessonId = null,
                                        onOpenLesson = { lesson -> viewModel.openLesson(lesson.id, lesson.title) },
                                        onCompleteLesson = { id -> viewModel.completeGrammarLesson(id) },
                                        onSpeak = { txt -> audioManager.speakArmenian(txt, slow = false, baseRate = ttsRate) }
                                    )
                                }

                                composable(
                                    route = "grammar/{lessonId}",
                                    arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
                                ) { backStackEntry ->
                                    val lessonId = backStackEntry.arguments?.getString("lessonId")
                                    GrammarScreen(
                                        lessons = viewModel.getInitialGrammarLessons(),
                                        completedIds = profile.completedGrammarIds,
                                        initialLessonId = lessonId,
                                        onOpenLesson = { lesson -> viewModel.openLesson(lesson.id, lesson.title) },
                                        onCompleteLesson = { id -> viewModel.completeGrammarLesson(id) },
                                        onSpeak = { txt -> audioManager.speakArmenian(txt, slow = false, baseRate = ttsRate) }
                                    )
                                }

                                composable("conversation") {
                                    ConversationScreen(
                                        lessons = viewModel.getInitialConversations(),
                                        completedIds = profile.completedConversationIds,
                                        rolePlayState = rolePlayState,
                                        onOpenLesson = { lesson -> viewModel.openLesson(lesson.id, lesson.title) },
                                        onCompleteLesson = { id -> viewModel.completeConversationLesson(id) },
                                        onStartRolePlay = { lesson -> viewModel.startRolePlay(lesson) },
                                        onSendRolePlay = { lesson, text -> viewModel.sendRolePlayResponse(lesson, text) },
                                        onSpeak = { txt -> audioManager.speakArmenian(txt, slow = false, baseRate = ttsRate) },
                                        onStartSpeechRecognition = { onResult, onErr ->
                                            audioManager.startArmenianSpeechRecognition(onResult, onErr)
                                        },
                                        onAddWordToLeitner = { item -> viewModel.addToLeitner(item) }
                                    )
                                }

                                composable("leitner") {
                                    when (val vState = vocabState) {
                                        is DataUiState.Loading -> CenterLoading()
                                        is DataUiState.Error -> EmptyStateBox(
                                            icon = Icons.Default.Style,
                                            title = "خطا در بارگذاری لایتنر",
                                            description = vState.message,
                                            modifier = Modifier.padding(16.dp)
                                        )
                                        is DataUiState.Success -> {
                                            LeitnerScreen(
                                                vocabulary = vState.data,
                                                onReviewCard = { item, rating -> viewModel.reviewLeitnerCard(item, rating) },
                                                onAddSuggestedWords = { list -> list.forEach { viewModel.addToLeitner(it) } },
                                                onSpeak = { txt -> audioManager.speakArmenian(txt, slow = false, baseRate = ttsRate) }
                                            )
                                        }
                                    }
                                }

                                composable("listening") {
                                    ListeningScreen(
                                        exercises = viewModel.getInitialListening(),
                                        audioState = audioState,
                                        onSpeak = { txt, slow -> audioManager.speakArmenian(txt, slow = slow, baseRate = ttsRate) },
                                        onStartSpeechRecognition = { onResult, onErr ->
                                            audioManager.startArmenianSpeechRecognition(onResult, onErr)
                                        }
                                    )
                                }

                                composable("explore") {
                                    when (val rState = resourcesState) {
                                        is DataUiState.Loading -> CenterLoading()
                                        is DataUiState.Error -> EmptyStateBox(
                                            icon = Icons.Default.Explore,
                                            title = "خطا در بارگذاری منابع",
                                            description = rState.message,
                                            modifier = Modifier.padding(16.dp)
                                        )
                                        is DataUiState.Success -> {
                                            ExploreScreen(
                                                resources = rState.data,
                                                onToggleSave = { res -> viewModel.toggleSaveResource(res) },
                                                onUpdateProgress = { res, done, pct, note ->
                                                    viewModel.updateResourceProgress(res, done, pct, note)
                                                },
                                                onAddCustomResource = { t, c, lvl, type, desc, url ->
                                                    viewModel.addCustomResource(t, c, lvl, type, desc, url)
                                                }
                                            )
                                        }
                                    }
                                }

                                composable("tests") {
                                    TestsScreen(
                                        questions = viewModel.getInitialTestQuestions(),
                                        adaptiveQuestion = adaptiveQuestion,
                                        isGeneratingAiQuestion = isGeneratingQuestion,
                                        onGenerateAiQuestion = { viewModel.generateAiRevisionQuestion() },
                                        onClearAdaptiveQuestion = { viewModel.clearAdaptiveQuestion() },
                                        onSpeak = { txt -> audioManager.speakArmenian(txt, slow = false, baseRate = ttsRate) },
                                        onSaveQuizResult = { topic, type, total, correct, mistakes ->
                                            viewModel.saveQuizAttempt(topic, type, total, correct, mistakes)
                                        }
                                    )
                                }

                                composable("daily_plan") {
                                    DailyPlanScreen(
                                        profile = profile,
                                        dailyPlan = dailyPlan,
                                        tasks = recommendedTasks,
                                        onToggleTask = { task -> viewModel.toggleDailyTask(task) },
                                        onSaveNotes = { notes -> viewModel.saveDailyNotes(notes) },
                                        onUpdateDailyGoal = { mins ->
                                            viewModel.updatePreferences(dailyGoalMinutes = mins)
                                        },
                                        onNavigate = { route -> navigateTo(route) }
                                    )
                                }

                                composable("progress") {
                                    val vocabList = (vocabState as? DataUiState.Success)?.data.orEmpty()
                                    ProgressScreen(
                                        profile = profile,
                                        vocabulary = vocabList,
                                        quizResults = quizResults,
                                        totalGrammarLessons = viewModel.getInitialGrammarLessons().size,
                                        totalConversationLessons = viewModel.getInitialConversations().size
                                    )
                                }

                                composable("ai_tutor") {
                                    AiTutorScreen(
                                        messages = tutorMessages,
                                        aiState = aiTutorState,
                                        onSendMessage = { msg -> viewModel.sendTutorMessage(msg) },
                                        onClearChat = { viewModel.clearTutorChat() }
                                    )
                                }

                                composable("settings") {
                                    SettingsScreen(
                                        profile = profile,
                                        onUpdatePreferences = { lvl, mins, theme, rate ->
                                            viewModel.updatePreferences(lvl, mins, theme, rate)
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
}

@Composable
private fun CenterLoading() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}
