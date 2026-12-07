package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.JlptLevel
import com.example.data.model.StudyDataset
import com.example.domain.JapaneseTextUtils
import com.example.ui.components.GlassCard
import com.example.ui.components.SubScreenHeader
import com.example.ui.components.TactileButton3D
import com.example.ui.theme.LocalNihonJinColors

private enum class DictDirection(val label: String) {
    JP_EN("Japanese → English"),
    JP_BN("Japanese → বাংলা"),
    EN_JP("English → Japanese"),
    BN_JP("বাংলা → Japanese")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DictionaryScreen(
    language: AppLanguage,
    dataset: StudyDataset,
    onBack: () -> Unit,
    onHome: () -> Unit
) {
    val isEn = language == AppLanguage.EN
    val ext = LocalNihonJinColors.current
    var direction by remember {
        mutableStateOf(if (isEn) DictDirection.JP_EN else DictDirection.JP_BN)
    }
    var query by remember { mutableStateOf("") }

    val results = remember(query, direction, dataset) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else {
            when (direction) {
                DictDirection.JP_EN, DictDirection.JP_BN -> {
                    dataset.vocab.filter {
                        it.w.lowercase().contains(q) ||
                            it.r.lowercase().contains(q) ||
                            it.ro.lowercase().contains(q)
                    }.take(60)
                }
                DictDirection.EN_JP -> {
                    dataset.vocab.filter {
                        it.en.joinToString(" ").lowercase().contains(q)
                    }.take(60)
                }
                DictDirection.BN_JP -> {
                    dataset.vocab.filter {
                        it.bn.lowercase().contains(q)
                    }.take(60)
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 760.dp)) {
                SubScreenHeader(
                    title = if (isEn) "Dictionary" else "অভিধান",
                    onBack = onBack,
                    onHome = onHome
                )
                GlassCard {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DictDirection.entries.forEach { d ->
                            TactileButton3D(
                                text = d.label,
                                selected = direction == d,
                                onClick = { direction = d }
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
                            Text(if (isEn) "Dictionary" else "শব্দ লিখুন...")
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dict_search_input")
                    )
                }
            }
        }

        if (query.isNotBlank() && results.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.widthIn(max = 760.dp)) {
                    Text(
                        text = if (isEn) "No results yet" else "কোনো ফল নেই",
                        color = ext.mutedText
                    )
                }
            }
        }

        items(results, key = { "${it.w}_${it.r}_${it.l}" }) { entry ->
            val meaning = if (direction == DictDirection.JP_EN || direction == DictDirection.EN_JP) {
                entry.en.joinToString(", ")
            } else {
                entry.bn.ifBlank { entry.en.joinToString(", ") }
            }
            GlassCard(modifier = Modifier.widthIn(max = 760.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = entry.w,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = entry.l,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Text(
                    text = "${entry.r} · ${entry.ro}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.mutedText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = meaning,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        item { Spacer(modifier = Modifier.height(92.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordListLevelScreen(
    language: AppLanguage,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onSelectLevel: (String) -> Unit
) {
    val isEn = language == AppLanguage.EN
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 760.dp)) {
            SubScreenHeader(
                title = "Vocabularies",
                onBack = onBack,
                onHome = onHome
            )
            GlassCard {
                Text(
                    text = if (isEn) "Choose JLPT Level" else "JLPT লেভেল বেছে নিন",
                    style = MaterialTheme.typography.titleLarge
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
                            testTag = "wordlist_level_${lv.code}"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WordListScreen(
    level: String,
    language: AppLanguage,
    dataset: StudyDataset,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onPracticeQuiz: () -> Unit
) {
    val isEn = language == AppLanguage.EN
    val ext = LocalNihonJinColors.current
    var query by remember { mutableStateOf("") }
    var visibleLimit by remember(level) { mutableIntStateOf(200) }

    val sortedLevelWords = remember(level, dataset) {
        dataset.vocab
            .filter { it.l == level }
            .sortedWith(
                compareBy(
                    { JapaneseTextUtils.kataToHira(it.r.ifEmpty { it.w }) },
                    { it.w }
                )
            )
    }

    val filtered = remember(sortedLevelWords, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) sortedLevelWords
        else sortedLevelWords.filter {
            (it.w + " " + it.r + " " + it.ro + " " + it.bn + " " + it.en.joinToString(" "))
                .lowercase()
                .contains(q)
        }
    }

    val shown = remember(filtered, visibleLimit) { filtered.take(visibleLimit) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 760.dp)) {
                SubScreenHeader(
                    title = "$level · Vocabularies",
                    onBack = onBack,
                    onHome = onHome
                )
                GlassCard {
                    OutlinedTextField(
                        value = query,
                        onValueChange = {
                            query = it
                            visibleLimit = 200
                        },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        placeholder = {
                            Text(
                                if (isEn) "Search word, reading, romaji or meaning"
                                else "শব্দ, উচ্চারণ, রোমাজি বা অর্থ খুঁজুন"
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${filtered.size} " + if (isEn) "words" else "টি শব্দ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.mutedText
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TactileButton3D(
                        text = if (isEn) "Practise this level (quiz)" else "এই লেভেলের কুইজ (অনুশীলন)",
                        onClick = onPracticeQuiz
                    )
                }
            }
        }

        items(shown, key = { "${it.w}_${it.r}_${it.ro}" }) { item ->
            val meaning = if (isEn) {
                item.en.take(3).joinToString(", ").ifBlank { item.bn }
            } else {
                item.bn.ifBlank { item.en.take(3).joinToString(", ") }
            }
            GlassCard(modifier = Modifier.widthIn(max = 760.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.w,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = listOfNotNull(
                            item.r.takeIf { it.isNotBlank() && it != item.w },
                            item.ro.takeIf { it.isNotBlank() }
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.mutedText
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = meaning,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        if (shown.size < filtered.size) {
            item {
                TactileButton3D(
                    text = if (isEn) "Show more (${filtered.size - shown.size} left)" else "আরও দেখান",
                    onClick = { visibleLimit += 200 }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(92.dp)) }
    }
}
