package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UnitProgressEntity
import com.example.data.model.AppLanguage
import com.example.data.model.JlptLevel
import com.example.data.model.StudyDataset
import com.example.ui.components.GlassCard
import com.example.ui.components.LessonHtmlContent
import com.example.ui.components.OptionFeedbackState
import com.example.ui.components.ProgressMeter
import com.example.ui.components.SubScreenHeader
import com.example.ui.components.TactileButton3D
import com.example.ui.components.TactileOptionButton
import com.example.ui.components.TactileTile3D
import com.example.ui.components.animatedDoneGradientStops
import com.example.ui.components.animatedGradientBackground
import com.example.ui.theme.LocalNihonJinColors

@Composable
fun LessonsLevelsScreen(
    language: AppLanguage,
    unitProgress: Map<String, UnitProgressEntity>,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onSelectLevel: (String) -> Unit,
    onOpenGraph: () -> Unit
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
                title = if (isEn) "Lessons" else "লেসনস",
                onBack = onBack,
                onHome = onHome
            )

            JlptLevel.mockOrder.forEach { lv ->
                val doneCount = unitProgress.values.count { it.level == lv.code && it.completed }
                val pct = (doneCount * 100 / 32)
                TactileTile3D(
                    onClick = { onSelectLevel(lv.code) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .testTag("lesson_level_${lv.code}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.linearGradient(
                                        if (ext.isDark) {
                                            listOf(Color(0xFFFFFFFF), Color(0xFF9C9CA6))
                                        } else {
                                            listOf(Color(0xFF111111), Color(0xFF555555))
                                        }
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = lv.code,
                                color = if (ext.isDark) Color.Black else Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "JLPT ${lv.code}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "$doneCount/32",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ext.mutedText
                                )
                            }
                            ProgressMeter(progress = doneCount / 32f)
                            Text(
                                text = "$pct% " + if (isEn) "Done" else "সম্পন্ন",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.mutedText
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            GlassCard {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TactileButton3D(
                        text = if (isEn) "Grammar graph" else "গ্রামার গ্রাফ",
                        onClick = onOpenGraph,
                        testTag = "open_grammar_graph_button"
                    )
                }
            }
            Spacer(modifier = Modifier.height(92.dp))
        }
    }
}

@Composable
fun UnitsGridScreen(
    level: String,
    language: AppLanguage,
    unitProgress: Map<String, UnitProgressEntity>,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onSelectUnit: (Int) -> Unit
) {
    val isEn = language == AppLanguage.EN
    val ext = LocalNihonJinColors.current
    val unitNumbers = remember { (1..32).toList() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 760.dp)) {
            SubScreenHeader(
                title = "JLPT $level · " + if (isEn) "Lessons" else "লেসনস",
                onBack = onBack,
                onHome = onHome
            )

            unitNumbers.chunked(4).forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { n ->
                        val done = unitProgress["$level-$n"]?.completed == true
                        val doneTextColor = if (ext.isDark) Color.White else Color.Black
                        TactileTile3D(
                            onClick = { onSelectUnit(n) },
                            completed = done,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .testTag("unit_tile_${level}_$n")
                        ) {
                            Text(
                                text = "$n",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (done) doneTextColor else MaterialTheme.colorScheme.onSurface
                            )
                            if (done) {
                                Text(
                                    text = "✔",
                                    fontSize = 12.sp,
                                    color = doneTextColor
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(92.dp))
        }
    }
}

@Composable
fun UnitDetailScreen(
    level: String,
    unitNumber: Int,
    language: AppLanguage,
    dataset: StudyDataset,
    onSelectLanguage: (AppLanguage) -> Unit,
    onRecordAnswer: (String?, Boolean) -> Unit,
    onCompleteUnit: (String, Int, Int) -> Unit,
    onBack: () -> Unit,
    onHome: () -> Unit
) {
    val isEn = language == AppLanguage.EN
    val ext = LocalNihonJinColors.current
    val unit = remember(level, unitNumber, dataset) {
        dataset.unitsByLevel[level]?.firstOrNull { it.n == unitNumber }
    }

    if (unit == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            SubScreenHeader(title = "—", onBack = onBack, onHome = onHome)
            GlassCard {
                Text(if (isEn) "Unit not found." else "এই ইউনিট এখনো যুক্ত হয়নি।")
            }
        }
        return
    }

    val enTitle = remember(unit.title) {
        Regex("""\(([^)]+)\)""").find(unit.title)?.groupValues?.getOrNull(1) ?: "Unit $unitNumber"
    }
    val displayTitle = if (isEn) enTitle else unit.title
    val lessonHtml = remember(level, unitNumber, isEn, dataset) {
        if (isEn) dataset.englishLessons["$level-$unitNumber"] ?: unit.html else unit.html
    }

    // Prepare unit questions with shuffled options (remembered per unit + language)
    data class PreparedUnitQ(
        val prompt: String,
        val correct: String,
        val options: List<String>
    )

    val preparedQuestions = remember(level, unitNumber, isEn) {
        unit.qs.take(10).map { q ->
            val useEn = isEn && !q.pe.isNullOrEmpty()
            val p = if (useEn) q.pe!! else q.p
            val a = if (useEn) (q.ae ?: q.a) else q.a
            val d = if (useEn) (q.de ?: q.d) else q.d
            PreparedUnitQ(prompt = p, correct = a, options = (listOf(a) + d).shuffled())
        }
    }

    val selectedOptions = remember(level, unitNumber, isEn) { mutableStateMapOf<Int, Int>() }
    var submitted by remember(level, unitNumber, isEn) { mutableStateOf(false) }
    var scoreCount by remember(level, unitNumber, isEn) { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 760.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SubScreenHeader(
                title = "JLPT $level · Unit $unitNumber",
                onBack = onBack,
                onHome = onHome
            )

            // Quick language switcher for the lesson
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TactileButton3D(
                        text = "English",
                        selected = isEn,
                        onClick = { onSelectLanguage(AppLanguage.EN) },
                        modifier = Modifier.weight(1f)
                    )
                    TactileButton3D(
                        text = "বাংলা",
                        selected = !isEn,
                        onClick = { onSelectLanguage(AppLanguage.BN) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Lesson body
            GlassCard {
                Text(
                    text = displayTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(10.dp))
                LessonHtmlContent(html = lessonHtml)
            }

            // Unit Questions
            GlassCard {
                Text(
                    text = if (isEn) {
                        "Questions (${preparedQuestions.size})"
                    } else {
                        "এই লেসনের প্রশ্ন (${preparedQuestions.size})"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(10.dp))

                if (preparedQuestions.isEmpty()) {
                    Text(
                        text = if (isEn) "No questions for this unit." else "কোনো প্রশ্ন নেই।",
                        color = ext.mutedText
                    )
                } else {
                    preparedQuestions.forEachIndexed { qIdx, pq ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.Transparent,
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "${qIdx + 1}. ${pq.prompt}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                pq.options.forEachIndexed { oIdx, optText ->
                                    val chosen = selectedOptions[qIdx] == oIdx
                                    val isCorrectOpt = optText == pq.correct
                                    val state = when {
                                        !submitted && chosen -> OptionFeedbackState.SELECTED
                                        !submitted -> OptionFeedbackState.DEFAULT
                                        isCorrectOpt -> OptionFeedbackState.CORRECT
                                        chosen -> OptionFeedbackState.WRONG
                                        else -> OptionFeedbackState.DEFAULT
                                    }
                                    TactileOptionButton(
                                        text = optText,
                                        state = state,
                                        enabled = !submitted,
                                        onClick = { selectedOptions[qIdx] = oIdx },
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        TactileButton3D(
                            text = if (isEn) "Submit" else "Submit",
                            enabled = !submitted,
                            onClick = {
                                var c = 0
                                preparedQuestions.forEachIndexed { idx, pq ->
                                    val sel = selectedOptions[idx]
                                    val ok = sel != null && pq.options[sel] == pq.correct
                                    if (ok) c++
                                    onRecordAnswer(null, ok)
                                }
                                scoreCount = c
                                val pct = if (preparedQuestions.isNotEmpty()) {
                                    (c * 100 / preparedQuestions.size)
                                } else 0
                                onCompleteUnit(level, unitNumber, pct)
                                submitted = true
                            },
                            testTag = "unit_submit_button"
                        )
                    }

                    if (submitted) {
                        val pct = if (preparedQuestions.isNotEmpty()) {
                            scoreCount * 100 / preparedQuestions.size
                        } else 0
                        val passed = pct >= 90
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (passed) ext.correctContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isEn) {
                                    "Score: $scoreCount/${preparedQuestions.size} ($pct%) — " +
                                        if (passed) "Lesson completed ✔" else "Score 90% or more to complete this lesson"
                                } else {
                                    "স্কোর: $scoreCount/${preparedQuestions.size} ($pct%) — " +
                                        if (passed) "লেসন সম্পন্ন ✔" else "সম্পন্ন করতে ৯০% বা তার বেশি সঠিক উত্তর দিন"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = if (passed) Color.White else MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(92.dp))
        }
    }
}

@Composable
fun GrammarGraphScreen(
    language: AppLanguage,
    unitProgress: Map<String, UnitProgressEntity>,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onOpenUnit: (String, Int) -> Unit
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
                title = if (isEn) "Grammar graph" else "গ্রামার গ্রাফ",
                onBack = onBack,
                onHome = onHome
            )

            GlassCard {
                Text(
                    text = if (isEn) {
                        "Each unit depends on the one before it (within the level) and on all lower levels. Filled nodes are completed. Tap a node to open its lesson."
                    } else {
                        "প্রতিটি ইউনিট আগের ইউনিটের (একই লেভেলে) ওপর নির্ভর করে, এবং নিচের সব লেভেলের ওপর। ভরাট নোড সম্পন্ন। নোডে ট্যাপ করলে লেসন খুলবে।"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.mutedText
                )
                Spacer(modifier = Modifier.height(14.dp))

                JlptLevel.studyOrder.forEach { lv ->
                    Text(
                        text = "JLPT ${lv.code}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (n in 1..32) {
                            val done = unitProgress["${lv.code}-$n"]?.completed == true
                            val doneTextColor = if (ext.isDark) Color.White else Color.Black
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .let { base ->
                                        if (done) {
                                            base.animatedGradientBackground(animatedDoneGradientStops(ext.isDark))
                                        } else {
                                            base.background(
                                                Brush.linearGradient(listOf(ext.tileTop, ext.tileMid, ext.tileBottom))
                                            )
                                        }
                                    }
                                    .border(
                                        1.dp,
                                        if (done) Color.Transparent else ext.tileBorder,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onOpenUnit(lv.code, n) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$n",
                                    fontWeight = FontWeight.Bold,
                                    color = if (done) doneTextColor else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (n < 32) {
                                Text(
                                    text = " → ",
                                    color = ext.mutedText,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(92.dp))
        }
    }
}
