package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CustomQuestionEntity
import com.example.data.local.ItemStatEntity
import com.example.data.model.AppLanguage
import com.example.data.model.JlptLevel
import com.example.data.model.MockSection
import com.example.data.model.QuizType
import com.example.data.model.StudyDataset
import com.example.domain.SrsQuizEngine
import com.example.ui.components.FloatingEmoji
import com.example.ui.components.FuriganaText
import com.example.ui.components.GlassCard
import com.example.ui.components.OptionFeedbackState
import com.example.ui.components.ProgressMeter
import com.example.ui.components.SubScreenHeader
import com.example.ui.components.TactileButton3D
import com.example.ui.components.TactileOptionButton
import com.example.ui.components.TactileTile3D
import com.example.ui.theme.LocalNihonJinColors
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuizLevelScreen(
    language: AppLanguage,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onSelectLevel: (String) -> Unit
) {
    val isEn = language == AppLanguage.EN
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 760.dp)) {
            SubScreenHeader(
                title = if (isEn) "Quiz" else "কুইজ",
                onBack = onBack,
                onHome = onHome
            )
            GlassCard {
                Text(
                    text = if (isEn) "Level" else "লেভেল",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    JlptLevel.studyOrder.forEach { lv ->
                        TactileButton3D(
                            text = lv.code,
                            onClick = { onSelectLevel(lv.code) },
                            testTag = "quiz_level_${lv.code}"
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(92.dp))
        }
    }
}

@Composable
fun QuizTypeScreen(
    level: String,
    language: AppLanguage,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onStartQuiz: (QuizType) -> Unit,
    onOpenLetters: () -> Unit
) {
    val isEn = language == AppLanguage.EN
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 760.dp)) {
            SubScreenHeader(
                title = "$level · " + if (isEn) "Quiz" else "কুইজ",
                onBack = onBack,
                onHome = onHome
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TactileTile3D(
                    onClick = { onStartQuiz(QuizType.WORDS) },
                    modifier = Modifier.weight(1f).testTag("quiz_type_words")
                ) {
                    FloatingEmoji("🈶", delayMs = 0)
                    Spacer(Modifier.height(6.dp))
                    Text(if (isEn) "Words" else "শব্দ", style = MaterialTheme.typography.labelLarge)
                }
                TactileTile3D(
                    onClick = { onStartQuiz(QuizType.SENTENCES) },
                    modifier = Modifier.weight(1f).testTag("quiz_type_sent")
                ) {
                    FloatingEmoji("💬", delayMs = 250)
                    Spacer(Modifier.height(6.dp))
                    Text(if (isEn) "Sentences" else "বাক্য", style = MaterialTheme.typography.labelLarge)
                }
                TactileTile3D(
                    onClick = onOpenLetters,
                    modifier = Modifier.weight(1f).testTag("quiz_type_letters")
                ) {
                    FloatingEmoji("あ", delayMs = 500)
                    Spacer(Modifier.height(6.dp))
                    Text(if (isEn) "Letters" else "অক্ষর", style = MaterialTheme.typography.labelLarge)
                }
            }
            Spacer(modifier = Modifier.height(92.dp))
        }
    }
}

@Composable
fun QuizLettersScreen(
    level: String,
    language: AppLanguage,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onStartQuiz: (QuizType) -> Unit
) {
    val isEn = language == AppLanguage.EN
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 760.dp)) {
            SubScreenHeader(
                title = "$level · " + if (isEn) "Letters" else "অক্ষর",
                onBack = onBack,
                onHome = onHome
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TactileTile3D(
                    onClick = { onStartQuiz(QuizType.HIRAGANA) },
                    modifier = Modifier.weight(1f).testTag("quiz_letter_hira")
                ) {
                    FloatingEmoji("あ", delayMs = 0)
                    Spacer(Modifier.height(6.dp))
                    Text(if (isEn) "Hiragana" else "হিরাগানা", style = MaterialTheme.typography.labelLarge)
                }
                TactileTile3D(
                    onClick = { onStartQuiz(QuizType.KATAKANA) },
                    modifier = Modifier.weight(1f).testTag("quiz_letter_kata")
                ) {
                    FloatingEmoji("ア", delayMs = 250)
                    Spacer(Modifier.height(6.dp))
                    Text(if (isEn) "Katakana" else "কাতাকানা", style = MaterialTheme.typography.labelLarge)
                }
                TactileTile3D(
                    onClick = { onStartQuiz(QuizType.KANJI) },
                    modifier = Modifier.weight(1f).testTag("quiz_letter_kanji")
                ) {
                    FloatingEmoji("字", delayMs = 500)
                    Spacer(Modifier.height(6.dp))
                    Text(if (isEn) "Kanji" else "কাঞ্জি", style = MaterialTheme.typography.labelLarge)
                }
            }
            Spacer(modifier = Modifier.height(92.dp))
        }
    }
}

@Composable
fun QuizSessionScreen(
    level: String,
    quizType: QuizType,
    language: AppLanguage,
    dataset: StudyDataset,
    itemStats: Map<String, ItemStatEntity>,
    onRecordAnswer: (String, Boolean) -> Unit,
    onBack: () -> Unit,
    onHome: () -> Unit
) {
    val isEn = language == AppLanguage.EN
    val ext = LocalNihonJinColors.current
    var sessionSeed by remember { mutableIntStateOf(0) }

    val questions = remember(level, quizType, language, sessionSeed) {
        SrsQuizEngine.buildQuizQuestions(
            type = quizType,
            level = level,
            count = 30,
            lang = language,
            dataset = dataset,
            statsMap = itemStats
        )
    }

    var currentIndex by remember(sessionSeed) { mutableIntStateOf(0) }
    var score by remember(sessionSeed) { mutableIntStateOf(0) }
    var selectedIdx by remember(sessionSeed, currentIndex) { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 760.dp)) {
            SubScreenHeader(
                title = "$level · " + if (isEn) "Quiz" else "কুইজ",
                onBack = onBack,
                onHome = onHome
            )

            if (questions.isEmpty()) {
                GlassCard {
                    Text(if (isEn) "No questions available." else "কোনো প্রশ্ন নেই।")
                }
            } else if (currentIndex >= questions.size) {
                val pct = (score * 100 / questions.size)
                GlassCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = (if (isEn) "Score" else "স্কোর") + ": $score / ${questions.size} ($pct%)",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            TactileButton3D(
                                text = if (isEn) "Get started" else "আবার শুরু করুন",
                                onClick = { sessionSeed++ },
                                testTag = "quiz_restart_button"
                            )
                            TactileButton3D(
                                text = if (isEn) "Home" else "হোম",
                                onClick = onHome,
                                testTag = "quiz_home_button"
                            )
                        }
                    }
                }
            } else {
                val q = questions[currentIndex]
                GlassCard {
                    Text(
                        text = "${currentIndex + 1}/${questions.size} · " +
                            (if (isEn) "Score" else "স্কোর") + " $score",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.mutedText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ProgressMeter(progress = currentIndex.toFloat() / questions.size)
                    Spacer(modifier = Modifier.height(18.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (q.furiganaParts.isNotEmpty()) {
                            FuriganaText(segments = q.furiganaParts, mainFontSizeSp = 26f)
                        } else {
                            Text(
                                text = q.prompt,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                        }
                        if (q.subtitle.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = q.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.mutedText,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    val answered = selectedIdx != null
                    q.options.forEachIndexed { idx, opt ->
                        val state = when {
                            !answered -> OptionFeedbackState.DEFAULT
                            opt == q.correctAnswer -> OptionFeedbackState.CORRECT
                            idx == selectedIdx -> OptionFeedbackState.WRONG
                            else -> OptionFeedbackState.DEFAULT
                        }
                        TactileOptionButton(
                            text = opt,
                            state = state,
                            enabled = !answered,
                            onClick = {
                                selectedIdx = idx
                                val ok = opt == q.correctAnswer
                                if (ok) score++
                                onRecordAnswer(q.itemKey, ok)
                            },
                            modifier = Modifier
                                .padding(bottom = 8.dp)
                                .testTag("quiz_option_$idx")
                        )
                    }

                    if (answered) {
                        val isOk = q.options[selectedIdx!!] == q.correctAnswer
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (isOk) {
                                if (isEn) "Correct!" else "সঠিক!"
                            } else {
                                (if (isEn) "Wrong" else "ভুল") + " — ${q.correctAnswer}"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isOk) ext.correct else ext.wrong,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            TactileButton3D(
                                text = if (isEn) "Next" else "পরের",
                                onClick = { currentIndex++ },
                                testTag = "quiz_next_button"
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(92.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MockLevelScreen(
    language: AppLanguage,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onSelectLevel: (String) -> Unit
) {
    val isEn = language == AppLanguage.EN
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 760.dp)) {
            SubScreenHeader(
                title = if (isEn) "Mock Test" else "মক টেস্ট",
                onBack = onBack,
                onHome = onHome
            )
            GlassCard {
                Text(
                    text = if (isEn) "Level" else "লেভেল",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    JlptLevel.studyOrder.forEach { lv ->
                        TactileButton3D(
                            text = lv.code,
                            onClick = { onSelectLevel(lv.code) },
                            testTag = "mock_level_${lv.code}"
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(92.dp))
        }
    }
}

@Composable
fun MockSectionScreen(
    level: String,
    language: AppLanguage,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onSelectSection: (MockSection) -> Unit
) {
    val isEn = language == AppLanguage.EN
    val ext = LocalNihonJinColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 760.dp)) {
            SubScreenHeader(
                title = "JLPT $level · " + if (isEn) "Mock Test" else "মক টেস্ট",
                onBack = onBack,
                onHome = onHome
            )
            GlassCard {
                Text(
                    text = if (isEn) {
                        "Choose a section. 20 questions each. Practice format — not an official JLPT exam paper."
                    } else {
                        "একটি সেকশন বেছে নিন। প্রতি সেকশনে ২০টি প্রশ্ন। এগুলো অনুশীলন প্রশ্ন, অফিসিয়াল পরীক্ষার প্রশ্ন নয়।"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.mutedText
                )
                Spacer(modifier = Modifier.height(12.dp))
                MockSection.entries.forEach { sec ->
                    TactileTile3D(
                        onClick = { onSelectSection(sec) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .testTag("mock_sec_${sec.id}")
                    ) {
                        Text(
                            text = if (isEn) sec.enTitle else sec.bnTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isEn) sec.enFormat else sec.bnFormat,
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.mutedText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(92.dp))
        }
    }
}

private data class MockWrongReview(
    val question: String,
    val chosen: String,
    val correct: String
)

@Composable
fun MockSessionScreen(
    level: String,
    section: MockSection,
    language: AppLanguage,
    dataset: StudyDataset,
    itemStats: Map<String, ItemStatEntity>,
    customQuestions: List<CustomQuestionEntity>,
    onRecordAnswer: (String, Boolean) -> Unit,
    onSaveMockResult: (String, String, Int, Int) -> Unit,
    onBack: () -> Unit,
    onHome: () -> Unit
) {
    val isEn = language == AppLanguage.EN
    val ext = LocalNihonJinColors.current
    var sessionSeed by remember { mutableIntStateOf(0) }

    val questions = remember(level, section, language, sessionSeed) {
        SrsQuizEngine.buildMockQuestions(
            level = level,
            section = section,
            lang = language,
            dataset = dataset,
            statsMap = itemStats,
            customQuestions = customQuestions
        )
    }

    val totalSeconds = if (section == MockSection.FULL) 60 * 60 else 30 * 60
    var secondsLeft by remember(sessionSeed) { mutableIntStateOf(totalSeconds) }
    var currentIndex by remember(sessionSeed) { mutableIntStateOf(0) }
    var score by remember(sessionSeed) { mutableIntStateOf(0) }
    var selectedIdx by remember(sessionSeed, currentIndex) { mutableStateOf<Int?>(null) }
    var finished by remember(sessionSeed) { mutableStateOf(false) }
    val wrongItems = remember(sessionSeed) { mutableStateListOf<MockWrongReview>() }

    LaunchedEffect(sessionSeed, finished) {
        while (!finished && secondsLeft > 0) {
            delay(1000)
            secondsLeft--
            if (secondsLeft == 0) {
                finished = true
                if (questions.isNotEmpty()) {
                    onSaveMockResult(level, section.id, score, questions.size)
                }
            }
        }
    }

    val mm = (secondsLeft / 60).toString().padStart(2, '0')
    val ss = (secondsLeft % 60).toString().padStart(2, '0')

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 760.dp)) {
            SubScreenHeader(
                title = "JLPT $level · ${if (isEn) section.enTitle else section.bnTitle}",
                onBack = onBack,
                onHome = onHome
            )

            if (questions.isEmpty()) {
                GlassCard {
                    Text(if (isEn) "No questions available." else "প্রশ্ন নেই।")
                }
            } else if (finished || currentIndex >= questions.size) {
                val pct = (score * 100 / questions.size)
                GlassCard {
                    Text(
                        text = (if (isEn) "Score" else "স্কোর") + ": $score / ${questions.size} ($pct%)",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = if (isEn) "Review of wrong answers" else "ভুল উত্তরের রিভিউ",
                        style = MaterialTheme.typography.titleMedium,
                        color = ext.sakuraAccent
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (wrongItems.isEmpty()) {
                        Text(
                            text = if (isEn) "All correct!" else "সব সঠিক!",
                            style = MaterialTheme.typography.bodyLarge,
                            color = ext.correct
                        )
                    } else {
                        wrongItems.forEach { w ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = w.question,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = (if (isEn) "You chose" else "আপনার উত্তর") + ": ${w.chosen} · " +
                                            (if (isEn) "Correct" else "সঠিক") + ": ${w.correct}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ext.mutedText
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
                    ) {
                        TactileButton3D(
                            text = if (isEn) "Get started" else "আবার",
                            onClick = { sessionSeed++ }
                        )
                        TactileButton3D(
                            text = if (isEn) "Home" else "হোম",
                            onClick = onHome
                        )
                    }
                }
            } else {
                val q = questions[currentIndex]
                GlassCard {
                    Text(
                        text = "${currentIndex + 1}/${questions.size} · " +
                            (if (isEn) "Score" else "স্কোর") + " $score · ⏱ $mm:$ss",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.mutedText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ProgressMeter(progress = currentIndex.toFloat() / questions.size)
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = q.prompt,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (q.subtitle.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = q.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.mutedText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(modifier = Modifier.height(18.dp))

                    val answered = selectedIdx != null
                    q.options.forEachIndexed { idx, opt ->
                        val state = when {
                            !answered -> OptionFeedbackState.DEFAULT
                            opt == q.correctAnswer -> OptionFeedbackState.CORRECT
                            idx == selectedIdx -> OptionFeedbackState.WRONG
                            else -> OptionFeedbackState.DEFAULT
                        }
                        TactileOptionButton(
                            text = opt,
                            state = state,
                            enabled = !answered,
                            onClick = {
                                selectedIdx = idx
                                val ok = opt == q.correctAnswer
                                if (ok) score++
                                else wrongItems.add(MockWrongReview(q.prompt, opt, q.correctAnswer))
                                onRecordAnswer(q.itemKey, ok)
                            },
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    if (answered) {
                        val isOk = q.options[selectedIdx!!] == q.correctAnswer
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (isOk) {
                                if (isEn) "Correct!" else "সঠিক!"
                            } else {
                                (if (isEn) "Wrong" else "ভুল") + " — ${q.correctAnswer}"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isOk) ext.correct else ext.wrong,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            TactileButton3D(
                                text = if (isEn) "Next" else "পরের",
                                onClick = {
                                    if (currentIndex + 1 >= questions.size) {
                                        finished = true
                                        onSaveMockResult(level, section.id, score, questions.size)
                                    } else {
                                        currentIndex++
                                    }
                                }
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(92.dp))
        }
    }
}
