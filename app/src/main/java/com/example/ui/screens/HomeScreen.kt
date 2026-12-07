package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.DailyStatEntity
import com.example.data.local.UnitProgressEntity
import com.example.data.model.AppLanguage
import com.example.ui.components.FloatingEmoji
import com.example.ui.components.GlassCard
import com.example.ui.components.TactileButton3D
import com.example.ui.components.TactileTile3D
import com.example.ui.components.animatedGradientBackground
import com.example.ui.theme.LocalNihonJinColors

private data class HomeTileItem(
    val route: String,
    val emoji: String,
    val titleEn: String,
    val titleBn: String,
    val delayMs: Int
)

@Composable
fun HomeScreen(
    userName: String,
    language: AppLanguage,
    unitProgress: Map<String, UnitProgressEntity>,
    dailyStats: List<DailyStatEntity>,
    onSelectLanguage: (AppLanguage) -> Unit,
    onNavigate: (String) -> Unit
) {
    val isEn = language == AppLanguage.EN
    val ext = LocalNihonJinColors.current
    var langMenuOpen by remember { mutableStateOf(false) }

    val completedUnits = remember(unitProgress) { unitProgress.values.count { it.completed } }
    val totalAnswered = remember(dailyStats) { dailyStats.sumOf { it.attempts } }
    val totalCorrect = remember(dailyStats) { dailyStats.sumOf { it.correct } }
    val accuracy = if (totalAnswered > 0) (totalCorrect * 100 / totalAnswered) else 0

    val tiles = remember {
        listOf(
            HomeTileItem("lessons", "📘", "Lessons", "লেসনস", 0),
            HomeTileItem("quiz", "✅", "Quiz", "কুইজ", 200),
            HomeTileItem("dict", "🔍", "Dictionary", "অভিধান", 400),
            HomeTileItem("mock", "📋", "Mock Test", "মক টেস্ট", 600),
            HomeTileItem("kanjib", "🧩", "Kanji Breakdown", "Kanji Breakdown", 800),
            HomeTileItem("sentlab", "🧱", "Sentence Lab", "Sentence Lab", 1000),
            HomeTileItem("family", "🌳", "Vocabulary Family", "Vocabulary Family", 1200),
            HomeTileItem("confuse", "⚖️", "Confused Words", "Confused Words", 1400),
            HomeTileItem("cloze", "✍️", "Particles", "Particles", 1600)
        )
    }

    val greeting = when {
        userName.isNotBlank() && isEn -> "Hello, $userName!"
        userName.isNotBlank() -> "হ্যালো, $userName"
        isEn -> "Welcome!"
        else -> "স্বাগতম!"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GlassCard(modifier = Modifier.widthIn(max = 760.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isEn) {
                            "Get started · $completedUnits/160 units · ${accuracy}% acc"
                        } else {
                            "শুরু করুন · $completedUnits/160 ইউনিট · ${accuracy}% নির্ভুলতা"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.mutedText
                    )
                }

                Box {
                    TactileButton3D(
                        text = if (isEn) "🌐 EN" else "🌐 বাংলা",
                        onClick = { langMenuOpen = true },
                        useAnimatedGradient = true,
                        testTag = "home_lang_button"
                    )
                    val menuTextColor = if (ext.isDark) Color.White else Color.Black
                    val menuBgStops = if (ext.isDark) {
                        listOf(Color(0xFF0B0B0B), Color(0xFF3A3A3A), Color(0xFF0B0B0B))
                    } else {
                        listOf(Color(0xFFFFFFFF), Color(0xFFEEEEEE), Color(0xFFFFFFFF))
                    }
                    DropdownMenu(
                        expanded = langMenuOpen,
                        onDismissRequest = { langMenuOpen = false },
                        containerColor = if (ext.isDark) Color(0xFF141418) else Color(0xFFF6F6FA)
                    ) {
                        Column(modifier = Modifier.animatedGradientBackground(menuBgStops)) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "বাংলা",
                                        color = menuTextColor,
                                        fontWeight = if (!isEn) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    onSelectLanguage(AppLanguage.BN)
                                    langMenuOpen = false
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "English",
                                        color = menuTextColor,
                                        fontWeight = if (isEn) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    onSelectLanguage(AppLanguage.EN)
                                    langMenuOpen = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3x3 Grid matching HTML .grid3
            val rows = tiles.chunked(3)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { item ->
                            TactileTile3D(
                                onClick = { onNavigate(item.route) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_tile_${item.route}")
                            ) {
                                FloatingEmoji(emoji = item.emoji, delayMs = item.delayMs, fontSizeSp = 28f)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (isEn) item.titleEn else item.titleBn,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }

                // Centered Vocabularies tile (matching v17)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    TactileTile3D(
                        onClick = { onNavigate("wordlist") },
                        modifier = Modifier
                            .fillMaxWidth(0.58f)
                            .widthIn(max = 260.dp)
                            .testTag("home_tile_wordlist")
                    ) {
                        FloatingEmoji(emoji = "📚", delayMs = 300, fontSizeSp = 28f)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isEn) "Vocabularies" else "Vocabularies · শব্দতালিকা",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(92.dp))
    }
}
