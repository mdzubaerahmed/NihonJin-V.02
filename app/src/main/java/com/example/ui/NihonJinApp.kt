package com.example.ui

import android.app.Activity
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.AppLanguage
import com.example.data.model.MockSection
import com.example.data.model.QuizType
import com.example.ui.components.NihonJinBackdrop
import com.example.ui.components.NihonJinTopBar
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AddCustomQuestionScreen
import com.example.ui.screens.ConfusedWordsScreen
import com.example.ui.screens.DictionaryScreen
import com.example.ui.screens.DonateScreen
import com.example.ui.screens.GrammarGraphScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IntroFlowOverlay
import com.example.ui.screens.KanjiBreakdownScreen
import com.example.ui.screens.KanjiDetailScreen
import com.example.ui.screens.LessonsLevelsScreen
import com.example.ui.screens.MockLevelScreen
import com.example.ui.screens.MockSectionScreen
import com.example.ui.screens.MockSessionScreen
import com.example.ui.screens.ParticlesLevelScreen
import com.example.ui.screens.ParticlesSessionScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.QuizLettersScreen
import com.example.ui.screens.QuizLevelScreen
import com.example.ui.screens.QuizSessionScreen
import com.example.ui.screens.QuizTypeScreen
import com.example.ui.screens.SentenceLabLevelScreen
import com.example.ui.screens.SentenceLabSessionScreen
import com.example.ui.screens.UnitDetailScreen
import com.example.ui.screens.UnitsGridScreen
import com.example.ui.screens.VocabFamilyScreen
import com.example.ui.screens.WordListLevelScreen
import com.example.ui.screens.WordListScreen
import com.example.ui.theme.LocalNihonJinColors
import com.example.ui.theme.NihonJinTheme

private data class NavTabItem(
    val route: String,
    val labelEn: String,
    val labelBn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun NihonJinApp(vm: NihonJinViewModel = viewModel()) {
    val datasetState by vm.datasetState.collectAsStateWithLifecycle()
    val prefs by vm.userPrefs.collectAsStateWithLifecycle()
    val unitProgress by vm.unitProgress.collectAsStateWithLifecycle()
    val itemStats by vm.itemStats.collectAsStateWithLifecycle()
    val dailyStats by vm.dailyStats.collectAsStateWithLifecycle()
    val mockResults by vm.mockResults.collectAsStateWithLifecycle()
    val customQuestions by vm.customQuestions.collectAsStateWithLifecycle()

    var showIntro by remember { mutableStateOf(true) }
    var showExitConfirm by remember { mutableStateOf(false) }

    val isBangla = prefs.language == AppLanguage.BN
    val isEn = !isBangla
    val context = LocalContext.current

    NihonJinTheme(
        darkTheme = prefs.isDarkTheme,
        isBangla = isBangla
    ) {
        if (showIntro) {
            IntroFlowOverlay(
                initialName = prefs.userName,
                language = prefs.language,
                onSelectLanguage = { vm.setLanguage(it) },
                onFinish = { enteredName ->
                    if (enteredName.isNotBlank()) vm.setUserName(enteredName)
                    showIntro = false
                }
            )
            return@NihonJinTheme
        }

        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route ?: "home"

        val goHome: () -> Unit = {
            navController.navigate("home") {
                popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                launchSingleTop = true
            }
        }
        val goBack: () -> Unit = {
            if (!navController.popBackStack()) {
                showExitConfirm = true
            }
        }
        val switchTab: (String) -> Unit = { tabRoute ->
            navController.navigate(tabRoute) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        if (currentRoute == "home") {
            BackHandler {
                showExitConfirm = true
            }
        }

        val navTabs = remember {
            listOf(
                NavTabItem("home", "Home", "হোম", Icons.Filled.Home, Icons.Outlined.Home),
                NavTabItem("lessons", "Lessons", "লেসনস", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
                NavTabItem("quiz", "Quiz", "কুইজ", Icons.Filled.CheckCircle, Icons.Outlined.CheckCircle),
                NavTabItem("dict", "Dict", "অভিধান", Icons.Filled.Search, Icons.Outlined.Search),
                NavTabItem("profile", "Profile", "প্রোফাইল", Icons.Filled.Person, Icons.Outlined.Person)
            )
        }

        fun isTabSelected(tabRoute: String): Boolean {
            return when (tabRoute) {
                "home" -> currentRoute == "home"
                "lessons" -> currentRoute.startsWith("lessons") || currentRoute.startsWith("units") ||
                    currentRoute.startsWith("unit/") || currentRoute == "graph"
                "quiz" -> currentRoute.startsWith("quiz") || currentRoute.startsWith("qtype") ||
                    currentRoute.startsWith("letters") || currentRoute.startsWith("qsession")
                "dict" -> currentRoute == "dict"
                "profile" -> currentRoute in setOf("profile", "progress", "addq", "guide", "about", "donate")
                else -> false
            }
        }

        NihonJinBackdrop {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 720.dp

                Row(modifier = Modifier.fillMaxSize()) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = LocalNihonJinColors.current.glassSurface,
                            windowInsets = WindowInsets(0, 0, 0, 0),
                            modifier = Modifier
                                .fillMaxHeight()
                                .statusBarsPadding()
                                .navigationBarsPadding()
                        ) {
                            Spacer(modifier = Modifier.height(16.dp))
                            navTabs.forEach { tab ->
                                val sel = isTabSelected(tab.route)
                                NavigationRailItem(
                                    selected = sel,
                                    onClick = { switchTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (sel) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = if (isEn) tab.labelEn else tab.labelBn
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = if (isEn) tab.labelEn else tab.labelBn,
                                            maxLines = 1
                                        )
                                    }
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                        ) {
                            NihonJinTopBar(
                                language = prefs.language,
                                isDarkTheme = prefs.isDarkTheme,
                                onToggleLanguage = {
                                    vm.setLanguage(if (prefs.language == AppLanguage.EN) AppLanguage.BN else AppLanguage.EN)
                                },
                                onToggleTheme = { vm.toggleTheme() }
                            )

                            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                when (val ds = datasetState) {
                                    is DatasetUiState.Loading -> {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                CircularProgressIndicator()
                                                Spacer(modifier = Modifier.height(12.dp))
                                                Text(
                                                    text = if (isEn) "Loading JLPT N1–N5 data..." else "JLPT N1–N5 ডেটা লোড হচ্ছে...",
                                                    style = MaterialTheme.typography.bodyMedium
                                                )
                                            }
                                        }
                                    }

                                    is DatasetUiState.Error -> {
                                        Box(
                                            modifier = Modifier.fillMaxSize().padding(24.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(text = ds.message, color = MaterialTheme.colorScheme.error)
                                        }
                                    }

                                    is DatasetUiState.Ready -> {
                                        val dataset = ds.dataset
                                        NavHost(
                                            navController = navController,
                                            startDestination = "home",
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            composable("home") {
                                                HomeScreen(
                                                    userName = prefs.userName,
                                                    language = prefs.language,
                                                    unitProgress = unitProgress,
                                                    dailyStats = dailyStats,
                                                    onSelectLanguage = { vm.setLanguage(it) },
                                                    onNavigate = { route -> navController.navigate(route) }
                                                )
                                            }

                                            composable("lessons") {
                                                LessonsLevelsScreen(
                                                    language = prefs.language,
                                                    unitProgress = unitProgress,
                                                    onBack = goBack,
                                                    onHome = goHome,
                                                    onSelectLevel = { lv -> navController.navigate("units/$lv") },
                                                    onOpenGraph = { navController.navigate("graph") }
                                                )
                                            }

                                            composable(
                                                route = "units/{lv}",
                                                arguments = listOf(navArgument("lv") { type = NavType.StringType })
                                            ) { entry ->
                                                val lv = entry.arguments?.getString("lv") ?: "N5"
                                                UnitsGridScreen(
                                                    level = lv,
                                                    language = prefs.language,
                                                    unitProgress = unitProgress,
                                                    onBack = goBack,
                                                    onHome = goHome,
                                                    onSelectUnit = { n -> navController.navigate("unit/$lv/$n") }
                                                )
                                            }

                                            composable(
                                                route = "unit/{lv}/{n}",
                                                arguments = listOf(
                                                    navArgument("lv") { type = NavType.StringType },
                                                    navArgument("n") { type = NavType.IntType }
                                                )
                                            ) { entry ->
                                                val lv = entry.arguments?.getString("lv") ?: "N5"
                                                val n = entry.arguments?.getInt("n") ?: 1
                                                UnitDetailScreen(
                                                    level = lv,
                                                    unitNumber = n,
                                                    language = prefs.language,
                                                    dataset = dataset,
                                                    onSelectLanguage = { vm.setLanguage(it) },
                                                    onRecordAnswer = { k, ok -> vm.recordAnswer(k, ok) },
                                                    onCompleteUnit = { lvl, num, pct -> vm.completeUnit(lvl, num, pct) },
                                                    onBack = goBack,
                                                    onHome = goHome
                                                )
                                            }

                                            composable("graph") {
                                                GrammarGraphScreen(
                                                    language = prefs.language,
                                                    unitProgress = unitProgress,
                                                    onBack = goBack,
                                                    onHome = goHome,
                                                    onOpenUnit = { lv, n -> navController.navigate("unit/$lv/$n") }
                                                )
                                            }

                                            composable("quiz") {
                                                QuizLevelScreen(
                                                    language = prefs.language,
                                                    onBack = goBack,
                                                    onHome = goHome,
                                                    onSelectLevel = { lv -> navController.navigate("qtype/$lv") }
                                                )
                                            }

                                            composable(
                                                route = "qtype/{lv}",
                                                arguments = listOf(navArgument("lv") { type = NavType.StringType })
                                            ) { entry ->
                                                val lv = entry.arguments?.getString("lv") ?: "N5"
                                                QuizTypeScreen(
                                                    level = lv,
                                                    language = prefs.language,
                                                    onBack = goBack,
                                                    onHome = goHome,
                                                    onStartQuiz = { qt -> navController.navigate("qsession/$lv/${qt.id}") },
                                                    onOpenLetters = { navController.navigate("letters/$lv") }
                                                )
                                            }

                                            composable(
                                                route = "letters/{lv}",
                                                arguments = listOf(navArgument("lv") { type = NavType.StringType })
                                            ) { entry ->
                                                val lv = entry.arguments?.getString("lv") ?: "N5"
                                                QuizLettersScreen(
                                                    level = lv,
                                                    language = prefs.language,
                                                    onBack = goBack,
                                                    onHome = goHome,
                                                    onStartQuiz = { qt -> navController.navigate("qsession/$lv/${qt.id}") }
                                                )
                                            }

                                            composable(
                                                route = "qsession/{lv}/{type}",
                                                arguments = listOf(
                                                    navArgument("lv") { type = NavType.StringType },
                                                    navArgument("type") { type = NavType.StringType }
                                                )
                                            ) { entry ->
                                                val lv = entry.arguments?.getString("lv") ?: "N5"
                                                val typeId = entry.arguments?.getString("type") ?: "words"
                                                val qt = QuizType.entries.firstOrNull { it.id == typeId } ?: QuizType.WORDS
                                                QuizSessionScreen(
                                                    level = lv,
                                                    quizType = qt,
                                                    language = prefs.language,
                                                    dataset = dataset,
                                                    itemStats = itemStats,
                                                    onRecordAnswer = { k, ok -> vm.recordAnswer(k, ok) },
                                                    onBack = goBack,
                                                    onHome = goHome
                                                )
                                            }

                                            composable("mock") {
                                                MockLevelScreen(
                                                    language = prefs.language,
                                                    onBack = goBack,
                                                    onHome = goHome,
                                                    onSelectLevel = { lv -> navController.navigate("mocksec/$lv") }
                                                )
                                            }

                                            composable(
                                                route = "mocksec/{lv}",
                                                arguments = listOf(navArgument("lv") { type = NavType.StringType })
                                            ) { entry ->
                                                val lv = entry.arguments?.getString("lv") ?: "N5"
                                                MockSectionScreen(
                                                    level = lv,
                                                    language = prefs.language,
                                                    onBack = goBack,
                                                    onHome = goHome,
                                                    onSelectSection = { sec -> navController.navigate("mocksession/$lv/${sec.id}") }
                                                )
                                            }

                                            composable(
                                                route = "mocksession/{lv}/{sec}",
                                                arguments = listOf(
                                                    navArgument("lv") { type = NavType.StringType },
                                                    navArgument("sec") { type = NavType.StringType }
                                                )
                                            ) { entry ->
                                                val lv = entry.arguments?.getString("lv") ?: "N5"
                                                val secId = entry.arguments?.getString("sec") ?: "full"
                                                val sec = MockSection.entries.firstOrNull { it.id == secId } ?: MockSection.FULL
                                                MockSessionScreen(
                                                    level = lv,
                                                    section = sec,
                                                    language = prefs.language,
                                                    dataset = dataset,
                                                    itemStats = itemStats,
                                                    customQuestions = customQuestions,
                                                    onRecordAnswer = { k, ok -> vm.recordAnswer(k, ok) },
                                                    onSaveMockResult = { lvl, s, c, t -> vm.saveMockResult(lvl, s, c, t) },
                                                    onBack = goBack,
                                                    onHome = goHome
                                                )
                                            }

                                            composable("dict") {
                                                DictionaryScreen(
                                                    language = prefs.language,
                                                    dataset = dataset,
                                                    onBack = goBack,
                                                    onHome = goHome
                                                )
                                            }

                                            composable("wordlist") {
                                                WordListLevelScreen(
                                                    language = prefs.language,
                                                    onBack = goBack,
                                                    onHome = goHome,
                                                    onSelectLevel = { lv -> navController.navigate("wordlistlv/$lv") }
                                                )
                                            }

                                            composable(
                                                route = "wordlistlv/{lv}",
                                                arguments = listOf(navArgument("lv") { type = NavType.StringType })
                                            ) { entry ->
                                                val lv = entry.arguments?.getString("lv") ?: "N5"
                                                WordListScreen(
                                                    level = lv,
                                                    language = prefs.language,
                                                    dataset = dataset,
                                                    onBack = goBack,
                                                    onHome = goHome,
                                                    onPracticeQuiz = { navController.navigate("qsession/$lv/words") }
                                                )
                                            }

                                            composable("kanjib") {
                                                KanjiBreakdownScreen(
                                                    language = prefs.language,
                                                    dataset = dataset,
                                                    onBack = goBack,
                                                    onHome = goHome,
                                                    onOpenKanji = { ch -> navController.navigate("kanjidetail/${Uri.encode(ch)}") }
                                                )
                                            }

                                            composable(
                                                route = "kanjidetail/{char}",
                                                arguments = listOf(navArgument("char") { type = NavType.StringType })
                                            ) { entry ->
                                                val ch = Uri.decode(entry.arguments?.getString("char") ?: "")
                                                KanjiDetailScreen(
                                                    kanjiChar = ch,
                                                    language = prefs.language,
                                                    dataset = dataset,
                                                    onBack = goBack,
                                                    onHome = goHome,
                                                    onOpenKanji = { next -> navController.navigate("kanjidetail/${Uri.encode(next)}") }
                                                )
                                            }

                                            composable("sentlab") {
                                                SentenceLabLevelScreen(
                                                    language = prefs.language,
                                                    onBack = goBack,
                                                    onHome = goHome,
                                                    onSelectLevel = { lv -> navController.navigate("sentlabsession/$lv") }
                                                )
                                            }

                                            composable(
                                                route = "sentlabsession/{lv}",
                                                arguments = listOf(navArgument("lv") { type = NavType.StringType })
                                            ) { entry ->
                                                val lv = entry.arguments?.getString("lv") ?: "N5"
                                                SentenceLabSessionScreen(
                                                    level = lv,
                                                    language = prefs.language,
                                                    dataset = dataset,
                                                    itemStats = itemStats,
                                                    onRecordAnswer = { k, ok -> vm.recordAnswer(k, ok) },
                                                    onBack = goBack,
                                                    onHome = goHome
                                                )
                                            }

                                            composable("family") {
                                                VocabFamilyScreen(
                                                    language = prefs.language,
                                                    dataset = dataset,
                                                    onBack = goBack,
                                                    onHome = goHome
                                                )
                                            }

                                            composable("confuse") {
                                                ConfusedWordsScreen(
                                                    language = prefs.language,
                                                    dataset = dataset,
                                                    onRecordAnswer = { k, ok -> vm.recordAnswer(k, ok) },
                                                    onBack = goBack,
                                                    onHome = goHome
                                                )
                                            }

                                            composable("cloze") {
                                                ParticlesLevelScreen(
                                                    language = prefs.language,
                                                    onBack = goBack,
                                                    onHome = goHome,
                                                    onSelectLevel = { lv -> navController.navigate("clozesession/$lv") }
                                                )
                                            }

                                            composable(
                                                route = "clozesession/{lv}",
                                                arguments = listOf(navArgument("lv") { type = NavType.StringType })
                                            ) { entry ->
                                                val lv = entry.arguments?.getString("lv") ?: "N5"
                                                ParticlesSessionScreen(
                                                    level = lv,
                                                    language = prefs.language,
                                                    dataset = dataset,
                                                    itemStats = itemStats,
                                                    onRecordAnswer = { k, ok -> vm.recordAnswer(k, ok) },
                                                    onBack = goBack,
                                                    onHome = goHome
                                                )
                                            }

                                            composable("profile") {
                                                ProfileScreen(
                                                    userName = prefs.userName,
                                                    language = prefs.language,
                                                    isDarkTheme = prefs.isDarkTheme,
                                                    onUpdateName = { vm.setUserName(it) },
                                                    onSelectLanguage = { vm.setLanguage(it) },
                                                    onToggleTheme = { vm.toggleTheme() },
                                                    onNavigate = { r -> navController.navigate(r) },
                                                    onBack = goBack,
                                                    onHome = goHome
                                                )
                                            }

                                            composable("progress") {
                                                ProgressScreen(
                                                    startDate = prefs.startDate,
                                                    language = prefs.language,
                                                    unitProgress = unitProgress,
                                                    itemStats = itemStats,
                                                    dailyStats = dailyStats,
                                                    mockResults = mockResults,
                                                    customQuestionsCount = customQuestions.size,
                                                    onBack = goBack,
                                                    onHome = goHome
                                                )
                                            }

                                            composable("addq") {
                                                AddCustomQuestionScreen(
                                                    language = prefs.language,
                                                    customQuestions = customQuestions,
                                                    onAddQuestion = { lv, s, q, a, d1, d2, d3 ->
                                                        vm.addCustomQuestion(lv, s, q, a, d1, d2, d3)
                                                    },
                                                    onDeleteQuestion = { vm.deleteCustomQuestion(it) },
                                                    onBack = goBack,
                                                    onHome = goHome
                                                )
                                            }

                                            composable("guide") {
                                                GuideScreen(
                                                    language = prefs.language,
                                                    onSelectLanguage = { vm.setLanguage(it) },
                                                    onBack = goBack,
                                                    onHome = goHome
                                                )
                                            }

                                            composable("about") {
                                                AboutScreen(onBack = goBack, onHome = goHome)
                                            }

                                            composable("donate") {
                                                DonateScreen(onBack = goBack, onHome = goHome)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Floating Glass Bottom Navigation Bar (on Compact/Medium screens)
                        if (!useRail) {
                            val ext = LocalNihonJinColors.current
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .navigationBarsPadding()
                                    .padding(horizontal = 10.dp, vertical = 10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = ext.glassSurface,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    tonalElevation = 6.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 6.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceAround,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        navTabs.forEach { tab ->
                                            val sel = isTabSelected(tab.route)
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .background(
                                                        if (sel) MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                                                        else androidx.compose.ui.graphics.Color.Transparent
                                                    )
                                                    .clickable { switchTab(tab.route) }
                                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                                    .testTag("nav_${tab.route}")
                                            ) {
                                                Icon(
                                                    imageVector = if (sel) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = if (isEn) tab.labelEn else tab.labelBn,
                                                    tint = if (sel) MaterialTheme.colorScheme.onSurface else ext.mutedText,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                                Text(
                                                    text = if (isEn) tab.labelEn else tab.labelBn,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (sel) MaterialTheme.colorScheme.onSurface else ext.mutedText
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
        }

        if (showExitConfirm) {
            AlertDialog(
                onDismissRequest = { showExitConfirm = false },
                title = {
                    Text(if (isEn) "Exit NihonJin?" else "NihonJin থেকে বের হবেন?")
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showExitConfirm = false
                            (context as? Activity)?.finish()
                        }
                    ) {
                        Text(if (isEn) "Exit" else "হ্যাঁ")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showExitConfirm = false }) {
                        Text(if (isEn) "Stay" else "না")
                    }
                }
            )
        }
    }
}
