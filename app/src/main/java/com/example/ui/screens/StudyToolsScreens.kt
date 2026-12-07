package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ItemStatEntity
import com.example.data.model.AppLanguage
import com.example.data.model.JlptLevel
import com.example.data.model.StudyDataset
import com.example.domain.JapaneseTextUtils
import com.example.domain.SrsQuizEngine
import com.example.ui.components.FuriganaText
import com.example.ui.components.GlassCard
import com.example.ui.components.OptionFeedbackState
import com.example.ui.components.ProgressMeter
import com.example.ui.components.SubScreenHeader
import com.example.ui.components.TactileButton3D
import com.example.ui.components.TactileOptionButton
import com.example.ui.components.TactileTile3D
import com.example.ui.theme.LocalNihonJinColors

/* ---------- 1. Kanji Breakdown Studio & Detail ---------- */

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KanjiBreakdownScreen(
    language: AppLanguage,
    dataset: StudyDataset,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onOpenKanji: (String) -> Unit
) {
    val isEn = language == AppLanguage.EN
    val ext = LocalNihonJinColors.current
    var selectedLevel by remember { mutableStateOf("N5") }
    var query by remember { mutableStateOf("") }

    val kanjiList = remember(selectedLevel, query, dataset) {
        val q = query.trim().lowercase()
        if (q.isNotEmpty()) {
            dataset.kanjiBreakdown.filter {
                it.c == q ||
                    it.bn.lowercase().contains(q) ||
                    it.en.joinToString(" ").lowercase().contains(q)
            }.take(90)
        } else {
            dataset.kanjiBreakdown.filter { it.l == selectedLevel }.take(120)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 760.dp)) {
            SubScreenHeader(
                title = "Kanji Breakdown Studio",
                onBack = onBack,
                onHome = onHome
            )

            GlassCard {
                Text(
                    text = if (isEn) {
                        "Learn each kanji by breaking it down. Understand instead of memorizing blindly."
                    } else {
                        "মুখস্থ না করে ভেঙে শিখুন। প্রতিটি Kanji-র অংশ, অর্থ, পড়া ও শব্দ দেখুন।"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.mutedText
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    JlptLevel.studyOrder.forEach { lv ->
                        TactileButton3D(
                            text = lv.code,
                            selected = query.isBlank() && selectedLevel == lv.code,
                            onClick = {
                                query = ""
                                selectedLevel = lv.code
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    placeholder = {
                        Text(if (isEn) "Search Kanji (e.g. 休 or rest)" else "Kanji খুঁজুন (যেমন 休)")
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                kanjiList.forEach { item ->
                    TactileTile3D(
                        onClick = { onOpenKanji(item.c) },
                        modifier = Modifier.widthIn(min = 66.dp)
                    ) {
                        Text(
                            text = item.c,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(92.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KanjiDetailScreen(
    kanjiChar: String,
    language: AppLanguage,
    dataset: StudyDataset,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onOpenKanji: (String) -> Unit
) {
    val isEn = language == AppLanguage.EN
    val ext = LocalNihonJinColors.current
    val k = remember(kanjiChar, dataset) { dataset.kbByChar[kanjiChar] }
    val comp = remember(kanjiChar, dataset) { dataset.kcompByChar[kanjiChar] }

    val rad = k?.rad
    val radDesc = if (!rad.isNullOrEmpty()) {
        val enR = JapaneseTextUtils.RADICAL_EN[rad] ?: ""
        val bnR = JapaneseTextUtils.RADICAL_BN[rad] ?: ""
        "$rad ($enR · $bnR)"
    } else "—"

    val relatedKanji = remember(kanjiChar, rad, dataset) {
        if (rad.isNullOrEmpty()) emptyList()
        else dataset.kanjiBreakdown.filter { it.rad == rad && it.c != kanjiChar }.take(10)
    }

    val commonVocab = remember(kanjiChar, dataset) {
        dataset.vocab.filter { it.w.contains(kanjiChar) }.take(12)
    }

    val examples = remember(kanjiChar, k, dataset) {
        SrsQuizEngine.buildSentencePool(k?.l ?: "N5", dataset)
            .filter { it.jp.contains(kanjiChar) }
            .take(4)
    }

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
                title = "Kanji · $kanjiChar",
                onBack = onBack,
                onHome = onHome
            )

            // Big Kanji hero card
            GlassCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = kanjiChar,
                        fontSize = 84.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "JLPT ${k?.l ?: ""}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.mutedText
                    )
                }
            }

            // Component breakdown (from V2.kcomp)
            if (comp != null) {
                GlassCard {
                    Text(
                        text = if (isEn) "Components / Breakdown" else "অংশ / বিশ্লেষণ",
                        style = MaterialTheme.typography.titleMedium,
                        color = ext.sakuraAccent
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "$kanjiChar = ${comp.components.joinToString(" + ")}",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        comp.components.forEach { p ->
                            val mBn = comp.componentMeaningsBn[p] ?: ""
                            val mEn = comp.componentMeaningsEn[p] ?: ""
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Text(
                                    text = "$p  ${listOf(mBn, mEn).filter { it.isNotBlank() }.joinToString(" · ")}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Core info card
            GlassCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Radical", style = MaterialTheme.typography.labelLarge, color = ext.mutedText)
                        Text(radDesc, style = MaterialTheme.typography.bodyLarge)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Stroke count", style = MaterialTheme.typography.labelLarge, color = ext.mutedText)
                        Text("${k?.st ?: "—"}", style = MaterialTheme.typography.bodyLarge)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Onyomi", style = MaterialTheme.typography.labelLarge, color = ext.mutedText)
                        Text(k?.on?.joinToString("、")?.ifEmpty { "—" } ?: "—", style = MaterialTheme.typography.bodyLarge)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Kunyomi", style = MaterialTheme.typography.labelLarge, color = ext.mutedText)
                        Text(k?.kun?.joinToString("、")?.ifEmpty { "—" } ?: "—", style = MaterialTheme.typography.bodyLarge)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                if (!isEn && !k?.bn.isNullOrBlank()) {
                    Text("বাংলা অর্থ", style = MaterialTheme.typography.labelLarge, color = ext.mutedText)
                    Text(k!!.bn, style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Text("English", style = MaterialTheme.typography.labelLarge, color = ext.mutedText)
                Text(k?.en?.joinToString(", ")?.ifEmpty { "—" } ?: "—", style = MaterialTheme.typography.bodyLarge)
            }

            // Radical formula breakdown
            GlassCard {
                Text("Breakdown", style = MaterialTheme.typography.titleMedium, color = ext.sakuraAccent)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (!rad.isNullOrEmpty()) {
                        "$kanjiChar = $rad + " + if (isEn) "(rest)" else "(বাকি অংশ)"
                    } else "—",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Related Kanji
            GlassCard {
                Text(
                    text = if (isEn) "Related Kanji (Same Radical)" else "Related Kanji (একই Radical)",
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.sakuraAccent
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (relatedKanji.isEmpty()) {
                    Text("—", color = ext.mutedText)
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        relatedKanji.forEach { rk ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.clickable { onOpenKanji(rk.c) }
                            ) {
                                Text(
                                    text = rk.c,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Common Vocabulary
            GlassCard {
                Text(
                    text = if (isEn) "Common Vocabulary" else "সাধারণ শব্দাবলি",
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.sakuraAccent
                )
                Spacer(modifier = Modifier.height(6.dp))
                if (commonVocab.isEmpty()) {
                    Text("—", color = ext.mutedText)
                } else {
                    commonVocab.forEach { v ->
                        val meaning = if (isEn) (v.en.firstOrNull() ?: v.bn) else v.bn.ifBlank { v.en.firstOrNull() ?: "" }
                        Text(
                            text = "${v.w} (${v.r} · ${v.ro}) — $meaning",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(vertical = 3.dp)
                        )
                    }
                }
            }

            // Example Sentences
            GlassCard {
                Text(
                    text = if (isEn) "Example Sentences" else "উদাহরণ বাক্য",
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.sakuraAccent
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (examples.isEmpty()) {
                    Text(
                        text = if (isEn) "No example sentences at this level" else "এই লেভেলে উদাহরণ বাক্য নেই",
                        color = ext.mutedText
                    )
                } else {
                    examples.forEach { s ->
                        val ann = remember(s.jp) { JapaneseTextUtils.annotate(s.jp, dataset.wordsMap) }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                FuriganaText(segments = ann.segments, mainFontSizeSp = 20f)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (isEn) s.en.ifEmpty { s.bn } else s.bn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ext.mutedText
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

/* ---------- 2. Sentence Construction Lab ---------- */

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SentenceLabLevelScreen(
    language: AppLanguage,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onSelectLevel: (String) -> Unit
) {
    val isEn = language == AppLanguage.EN
    val ext = LocalNihonJinColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 760.dp)) {
            SubScreenHeader(
                title = "Sentence Construction Lab",
                onBack = onBack,
                onHome = onHome
            )
            GlassCard {
                Text(
                    text = if (isEn) {
                        "Read the meaning, then arrange the words in the correct Japanese order."
                    } else {
                        "অর্থ দেখে শব্দগুলো সঠিক ক্রমে সাজিয়ে জাপানি বাক্য তৈরি করুন।"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.mutedText
                )
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    JlptLevel.studyOrder.forEach { lv ->
                        TactileButton3D(
                            text = lv.code,
                            onClick = { onSelectLevel(lv.code) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SentenceLabSessionScreen(
    level: String,
    language: AppLanguage,
    dataset: StudyDataset,
    itemStats: Map<String, ItemStatEntity>,
    onRecordAnswer: (String, Boolean) -> Unit,
    onBack: () -> Unit,
    onHome: () -> Unit
) {
    val isEn = language == AppLanguage.EN
    val ext = LocalNihonJinColors.current

    val pool = remember(level, dataset) {
        SrsQuizEngine.buildSentencePool(level, dataset).filter {
            JapaneseTextUtils.tokenize(it.jp, dataset.wordsMap).size >= 3
        }
    }

    var score by remember(level) { mutableIntStateOf(0) }
    var roundSeed by remember(level) { mutableIntStateOf(0) }

    val currentSentence = remember(level, roundSeed) {
        if (pool.isEmpty()) null
        else SrsQuizEngine.pickWeighted(pool, 1, itemStats) { "sl:${it.jp}" }.firstOrNull()
    }

    val targetTokens = remember(currentSentence) {
        currentSentence?.let { JapaneseTextUtils.tokenize(it.jp, dataset.wordsMap) } ?: emptyList()
    }
    val bankTokens = remember(currentSentence, roundSeed) { targetTokens.shuffled() }
    val selectedBankIndices = remember(currentSentence, roundSeed) { mutableStateListOf<Int>() }
    var checkedResult by remember(currentSentence, roundSeed) { mutableStateOf<Boolean?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 760.dp)) {
            SubScreenHeader(
                title = "$level · Sentence Lab",
                onBack = onBack,
                onHome = onHome
            )

            if (currentSentence == null) {
                GlassCard {
                    Text(if (isEn) "No sentences at this level." else "এই লেভেলে বাক্য নেই।")
                }
            } else {
                GlassCard {
                    Text(
                        text = (if (isEn) "Score" else "স্কোর") + " $score",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.mutedText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isEn) currentSentence.en.ifEmpty { currentSentence.bn } else currentSentence.bn,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isEn) "Tap the words in the right order" else "শব্দগুলো সঠিক ক্রমে ট্যাপ করুন",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.mutedText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // Built sentence area
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.padding(12.dp)) {
                            if (selectedBankIndices.isEmpty()) {
                                Text(
                                    text = if (isEn) "Words will appear here" else "এখানে শব্দ আসবে",
                                    color = ext.mutedText
                                )
                            } else {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    selectedBankIndices.forEachIndexed { pos, bankIdx ->
                                        TactileButton3D(
                                            text = bankTokens[bankIdx],
                                            selected = true,
                                            enabled = checkedResult == null,
                                            onClick = { selectedBankIndices.removeAt(pos) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Bank area
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        bankTokens.forEachIndexed { idx, tok ->
                            val used = idx in selectedBankIndices
                            TactileButton3D(
                                text = tok,
                                enabled = !used && checkedResult == null,
                                onClick = { selectedBankIndices.add(idx) },
                                modifier = Modifier.alpha(if (used) 0.35f else 1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                    ) {
                        TactileButton3D(
                            text = if (isEn) "Clear" else "মুছুন",
                            enabled = checkedResult == null,
                            onClick = { selectedBankIndices.clear() }
                        )
                        TactileButton3D(
                            text = if (isEn) "Check" else "যাচাই",
                            enabled = checkedResult == null && selectedBankIndices.isNotEmpty(),
                            onClick = {
                                val builtStr = selectedBankIndices.joinToString("") { bankTokens[it] }
                                val targetStr = targetTokens.joinToString("")
                                val ok = builtStr == targetStr
                                if (ok) score++
                                onRecordAnswer("sl:${currentSentence.jp}", ok)
                                checkedResult = ok
                            }
                        )
                    }

                    if (checkedResult != null) {
                        val ok = checkedResult!!
                        val rom = remember(currentSentence) {
                            currentSentence.ro.ifEmpty {
                                JapaneseTextUtils.annotate(currentSentence.jp, dataset.wordsMap).romaji
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = (if (ok) (if (isEn) "Correct!" else "সঠিক!") else (if (isEn) "Wrong" else "ভুল")) +
                                " — " + (if (isEn) "Correct sentence: " else "সঠিক বাক্য: ") + currentSentence.jp,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (ok) ext.correct else ext.wrong,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (rom.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = rom,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.mutedText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            TactileButton3D(
                                text = if (isEn) "Next sentence" else "পরের বাক্য",
                                onClick = { roundSeed++ }
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(92.dp))
        }
    }
}

/* ---------- 3. Vocabulary Family & Collocation ---------- */

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VocabFamilyScreen(
    language: AppLanguage,
    dataset: StudyDataset,
    onBack: () -> Unit,
    onHome: () -> Unit
) {
    val isEn = language == AppLanguage.EN
    val ext = LocalNihonJinColors.current
    var query by remember { mutableStateOf("") }

    val matchedWord = remember(query, dataset) {
        val q = query.trim()
        if (q.isEmpty()) null
        else {
            val nq = JapaneseTextUtils.romNorm(q)
            dataset.vocab.firstOrNull { it.w == q }
                ?: dataset.vocab.firstOrNull { it.r == q }
                ?: dataset.vocab.firstOrNull { JapaneseTextUtils.romNorm(it.ro) == nq }
                ?: dataset.vocab.firstOrNull { it.w.startsWith(q) }
                ?: dataset.vocab.firstOrNull { nq.isNotEmpty() && JapaneseTextUtils.romNorm(it.ro).startsWith(nq) }
        }
    }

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
                title = "Vocabulary Family & Collocation",
                onBack = onBack,
                onHome = onHome
            )

            GlassCard {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    placeholder = {
                        Text(
                            if (isEn) "Type a word (e.g. 勉強 or benkyou)"
                            else "শব্দ লিখুন (যেমন 勉強)"
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isEn) {
                        "Related words, collocations and usage of a word."
                    } else {
                        "একটি শব্দের সঙ্গে সম্পর্কিত শব্দ, কলোকেশন ও ব্যবহার।"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.mutedText
                )
            }

            if (query.isNotBlank() && matchedWord == null) {
                GlassCard {
                    Text(
                        text = if (isEn) "Word not found" else "শব্দ পাওয়া যায়নি",
                        color = ext.mutedText
                    )
                }
            } else if (matchedWord != null) {
                val collocData = remember(matchedWord, dataset) { dataset.collocByWord[matchedWord.w] }
                val suru = remember(matchedWord, dataset) { dataset.vocabByWord["${matchedWord.w}する"] }
                val family = remember(matchedWord, dataset) {
                    dataset.vocab.filter {
                        it.w != matchedWord.w && it.w.contains(matchedWord.w)
                    }.take(20)
                }
                val sharedKanji = remember(matchedWord, dataset) {
                    dataset.kanjiBreakdown.filter { matchedWord.w.contains(it.c) }.map { it.c }.distinct()
                }

                if (collocData != null) {
                    GlassCard {
                        Text(
                            text = if (isEn) "Collocations" else "কলোকেশন",
                            style = MaterialTheme.typography.titleMedium,
                            color = ext.sakuraAccent
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        collocData.collocations.forEach { c ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 6.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("${c.word} (${c.romaji})", fontWeight = FontWeight.Bold)
                                    Text(
                                        text = if (isEn) c.meaningEn else c.meaningBn.ifBlank { c.meaningEn },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ext.mutedText
                                    )
                                }
                            }
                        }
                        if (collocData.usageTipsBn.isNotBlank()) {
                            Text(
                                text = collocData.usageTipsBn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.mutedText
                            )
                        }
                    }
                }

                GlassCard {
                    Text(
                        text = matchedWord.w,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${matchedWord.r} · ${matchedWord.ro}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.mutedText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isEn) matchedWord.en.joinToString(", ") else matchedWord.bn.ifBlank { matchedWord.en.joinToString(", ") },
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isEn) "Collocation (~する)" else "কলোকেশন (~する)",
                        style = MaterialTheme.typography.titleMedium,
                        color = ext.sakuraAccent
                    )
                    if (suru != null) {
                        Text(
                            text = "${suru.w} — ${if (isEn) suru.en.firstOrNull() ?: suru.bn else suru.bn}",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    } else {
                        Text(
                            text = if (isEn) "No direct \"~する\" form in the dictionary" else "এই শব্দের সরাসরি \"~する\" রূপ অভিধানে নেই",
                            color = ext.mutedText
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isEn) "Related words" else "সম্পর্কিত শব্দ",
                        style = MaterialTheme.typography.titleMedium,
                        color = ext.sakuraAccent
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    if (family.isEmpty()) {
                        Text("—", color = ext.mutedText)
                    } else {
                        family.forEach { v ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 6.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("${v.w} · ${v.ro}", fontWeight = FontWeight.Bold)
                                    Text(
                                        text = if (isEn) (v.en.firstOrNull() ?: v.bn) else v.bn.ifBlank { v.en.firstOrNull() ?: "" },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ext.mutedText
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isEn) "Shared kanji" else "একই কাঞ্জি",
                        style = MaterialTheme.typography.titleMedium,
                        color = ext.sakuraAccent
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    if (sharedKanji.isEmpty()) {
                        Text("—", color = ext.mutedText)
                    } else {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            sharedKanji.forEach { ch ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Text(
                                        text = ch,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(92.dp))
        }
    }
}

/* ---------- 4. Commonly Confused Words ---------- */

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConfusedWordsScreen(
    language: AppLanguage,
    dataset: StudyDataset,
    onRecordAnswer: (String, Boolean) -> Unit,
    onBack: () -> Unit,
    onHome: () -> Unit
) {
    val isEn = language == AppLanguage.EN
    val ext = LocalNihonJinColors.current
    var levelFilter by remember { mutableStateOf("ALL") }

    val pairs = remember(levelFilter, dataset) {
        if (levelFilter == "ALL") dataset.confusedPairs
        else dataset.confusedPairs.filter { it.level == levelFilter }
    }

    // Track inline quiz state per pair index
    val activeQuizPrompts = remember { mutableStateMapOf<Int, Pair<String, String>>() } // idx -> (promptSentence, correctWord)
    val answeredQuizResults = remember { mutableStateMapOf<Int, Pair<String, Boolean>>() } // idx -> (chosen, isOk)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 760.dp)) {
                SubScreenHeader(
                    title = "Commonly Confused Words",
                    onBack = onBack,
                    onHome = onHome
                )
                GlassCard {
                    Text(
                        text = if (isEn) {
                            "Words with similar meanings, their differences and usage."
                        } else {
                            "যেসব শব্দের অর্থ কাছাকাছি, তাদের পার্থক্য ও প্রসঙ্গ।"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.mutedText
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("ALL", "N5", "N4", "N3", "N2", "N1").forEach { lv ->
                            TactileButton3D(
                                text = lv,
                                selected = levelFilter == lv,
                                onClick = { levelFilter = lv }
                            )
                        }
                    }
                }
            }
        }

        itemsIndexed(pairs, key = { idx, p -> "${idx}_${p.a.word}_${p.b.word}" }) { idx, pair ->
            GlassCard(modifier = Modifier.widthIn(max = 760.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${pair.a.word}  vs  ${pair.b.word}",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = pair.level,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                val diff = if (isEn) pair.differenceEn else pair.differenceBn.ifBlank { pair.differenceEn }
                if (diff.isNotBlank()) {
                    Text(text = diff, style = MaterialTheme.typography.bodyMedium, color = ext.sakuraAccent)
                    Spacer(modifier = Modifier.height(8.dp))
                }

                listOf(pair.a to pair.aCtx, pair.b to pair.bCtx).forEach { (side, ctx) ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "${side.word} (${side.reading} · ${side.romaji}) — " +
                                    if (isEn) side.meaningEn else "${side.meaningBn} · ${side.meaningEn}",
                                fontWeight = FontWeight.SemiBold
                            )
                            if (ctx.isNotBlank()) {
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(text = ctx, style = MaterialTheme.typography.bodyMedium, color = ext.mutedText)
                            }
                        }
                    }
                }

                TactileButton3D(
                    text = "Quiz",
                    onClick = {
                        val useA = kotlin.random.Random.nextBoolean()
                        val targetCtx = if (useA) pair.aCtx else pair.bCtx
                        val correctW = if (useA) pair.a.word else pair.b.word
                        activeQuizPrompts[idx] = targetCtx to correctW
                        answeredQuizResults.remove(idx)
                    }
                )

                val quizPrompt = activeQuizPrompts[idx]
                if (quizPrompt != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    val parts = quizPrompt.first.split(" — ")
                    Text(
                        text = parts.firstOrNull() ?: quizPrompt.first,
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (parts.size > 1) {
                        Text(
                            text = parts[1],
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.mutedText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    val result = answeredQuizResults[idx]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(pair.a.word, pair.b.word).forEach { opt ->
                            val state = when {
                                result == null -> OptionFeedbackState.DEFAULT
                                opt == quizPrompt.second -> OptionFeedbackState.CORRECT
                                opt == result.first -> OptionFeedbackState.WRONG
                                else -> OptionFeedbackState.DEFAULT
                            }
                            TactileOptionButton(
                                text = opt,
                                state = state,
                                enabled = result == null,
                                onClick = {
                                    val ok = opt == quizPrompt.second
                                    answeredQuizResults[idx] = opt to ok
                                    onRecordAnswer("cf:${pair.a.word}", ok)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    if (result != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (result.second) {
                                if (isEn) "Correct!" else "সঠিক!"
                            } else {
                                (if (isEn) "Wrong — correct: " else "ভুল — সঠিক: ") + quizPrompt.second
                            },
                            color = if (result.second) ext.correct else ext.wrong,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(92.dp)) }
    }
}

/* ---------- 5. Particles / Cloze ---------- */

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParticlesLevelScreen(
    language: AppLanguage,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onSelectLevel: (String) -> Unit
) {
    val isEn = language == AppLanguage.EN
    val ext = LocalNihonJinColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 760.dp)) {
            SubScreenHeader(
                title = "Particles · Fill in the Blank",
                onBack = onBack,
                onHome = onHome
            )
            GlassCard {
                Text(
                    text = if (isEn) {
                        "A particle is missing in the sentence. Choose the right one."
                    } else {
                        "বাক্যের মধ্যে একটি শব্দ/Particle বাদ। সঠিকটি বাছুন।"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.mutedText
                )
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    JlptLevel.studyOrder.forEach { lv ->
                        TactileButton3D(
                            text = lv.code,
                            onClick = { onSelectLevel(lv.code) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ParticlesSessionScreen(
    level: String,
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

    val questions = remember(level, language, sessionSeed) {
        SrsQuizEngine.buildClozeQuestions(
            level = level,
            count = 20,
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
                title = "$level · Cloze",
                onBack = onBack,
                onHome = onHome
            )

            if (questions.isEmpty()) {
                GlassCard {
                    Text(if (isEn) "No questions at this level." else "এই লেভেলে প্রশ্ন নেই।")
                }
            } else if (currentIndex >= questions.size) {
                GlassCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Score $score / ${questions.size}",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        TactileButton3D(
                            text = if (isEn) "Again" else "আবার",
                            onClick = { sessionSeed++ }
                        )
                    }
                }
            } else {
                val q = questions[currentIndex]
                GlassCard {
                    Text(
                        text = "${currentIndex + 1}/${questions.size} · $score",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.mutedText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ProgressMeter(progress = currentIndex.toFloat() / questions.size)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = q.blankPrompt,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = q.meaning,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.mutedText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    val answered = selectedIdx != null
                    q.options.forEachIndexed { idx, opt ->
                        val state = when {
                            !answered -> OptionFeedbackState.DEFAULT
                            opt == q.answer -> OptionFeedbackState.CORRECT
                            idx == selectedIdx -> OptionFeedbackState.WRONG
                            else -> OptionFeedbackState.DEFAULT
                        }
                        TactileOptionButton(
                            text = opt,
                            state = state,
                            enabled = !answered,
                            onClick = {
                                selectedIdx = idx
                                val ok = opt == q.answer
                                if (ok) score++
                                onRecordAnswer(q.itemKey, ok)
                            },
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    if (answered) {
                        val isOk = q.options[selectedIdx!!] == q.answer
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (isOk) {
                                if (isEn) "Correct!" else "সঠিক!"
                            } else {
                                (if (isEn) "Wrong — correct: " else "ভুল — সঠিক: ") + q.answer
                            },
                            color = if (isOk) ext.correct else ext.wrong,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            TactileButton3D(
                                text = if (isEn) "Next" else "পরের",
                                onClick = { currentIndex++ }
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(92.dp))
        }
    }
}
