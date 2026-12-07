package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CustomQuestionEntity
import com.example.data.local.DailyStatEntity
import com.example.data.local.ItemStatEntity
import com.example.data.local.MockResultEntity
import com.example.data.local.UnitProgressEntity
import com.example.data.model.AppLanguage
import com.example.data.model.JlptLevel
import com.example.data.model.MockSection
import com.example.domain.JapaneseTextUtils
import com.example.ui.components.GlassCard
import com.example.ui.components.NihonJinLogo
import com.example.ui.components.ProgressMeter
import com.example.ui.components.SubScreenHeader
import com.example.ui.components.TactileButton3D
import com.example.ui.components.TactileTile3D
import com.example.ui.theme.LocalNihonJinColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    userName: String,
    language: AppLanguage,
    isDarkTheme: Boolean,
    onUpdateName: (String) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleTheme: () -> Unit,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
    onHome: () -> Unit
) {
    val isEn = language == AppLanguage.EN
    var nameDraft by remember(userName) { mutableStateOf(userName) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 760.dp)) {
            SubScreenHeader(
                title = if (isEn) "Profile" else "প্রোফাইল",
                onBack = onBack,
                onHome = onHome
            )

            GlassCard {
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = {
                        nameDraft = it
                        onUpdateName(it)
                    },
                    singleLine = true,
                    label = { Text(if (isEn) "Your name" else "আপনার নাম") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_name_input")
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = if (isEn) "Language" else "ভাষা",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TactileButton3D(
                        text = "বাংলা",
                        selected = !isEn,
                        onClick = { onSelectLanguage(AppLanguage.BN) },
                        modifier = Modifier.weight(1f)
                    )
                    TactileButton3D(
                        text = "English",
                        selected = isEn,
                        onClick = { onSelectLanguage(AppLanguage.EN) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TactileButton3D(
                        text = if (isDarkTheme) "☀️ Light Theme" else "🌙 Dark Theme",
                        onClick = onToggleTheme
                    )
                    TactileButton3D(
                        text = if (isEn) "Progress" else "প্রোগ্রেশন",
                        onClick = { onNavigate("progress") },
                        testTag = "profile_progress_btn"
                    )
                    TactileButton3D(
                        text = if (isEn) "Add question" else "প্রশ্ন যোগ করুন",
                        onClick = { onNavigate("addq") },
                        testTag = "profile_addq_btn"
                    )
                    TactileButton3D(
                        text = if (isEn) "Guide (how to study)" else "গাইড (কীভাবে পড়বেন)",
                        onClick = { onNavigate("guide") },
                        testTag = "profile_guide_btn"
                    )
                    TactileButton3D(
                        text = "About",
                        onClick = { onNavigate("about") },
                        testTag = "profile_about_btn"
                    )
                    TactileButton3D(
                        text = "Donate us",
                        onClick = { onNavigate("donate") },
                        testTag = "profile_donate_btn"
                    )
                }
            }
            Spacer(modifier = Modifier.height(92.dp))
        }
    }
}

@Composable
fun ProgressScreen(
    startDate: String,
    language: AppLanguage,
    unitProgress: Map<String, UnitProgressEntity>,
    itemStats: Map<String, ItemStatEntity>,
    dailyStats: List<DailyStatEntity>,
    mockResults: List<MockResultEntity>,
    customQuestionsCount: Int,
    onBack: () -> Unit,
    onHome: () -> Unit
) {
    val isEn = language == AppLanguage.EN
    val ext = LocalNihonJinColors.current

    val daysList = remember(startDate) {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val out = mutableListOf<String>()
        val startCal = Calendar.getInstance()
        try {
            startCal.time = sdf.parse(startDate) ?: startCal.time
        } catch (_: Exception) {
        }
        val todayCal = Calendar.getInstance()
        var safety = 0
        while (!startCal.after(todayCal) && safety < 365) {
            out.add(sdf.format(startCal.time))
            startCal.add(Calendar.DAY_OF_YEAR, 1)
            safety++
        }
        if (out.isEmpty()) out.add(sdf.format(todayCal.time))
        out
    }

    val dailyMap = remember(dailyStats) { dailyStats.associateBy { it.date } }
    val totalAnswered = remember(dailyStats) { dailyStats.sumOf { it.attempts } }
    val totalCorrect = remember(dailyStats) { dailyStats.sumOf { it.correct } }
    val acc = if (totalAnswered > 0) (totalCorrect * 100 / totalAnswered) else 0

    val weakest = remember(itemStats) {
        itemStats.values
            .filter { it.attempts > 0 }
            .sortedBy { it.correct.toDouble() / it.attempts }
            .take(12)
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
                title = if (isEn) "Progress" else "প্রোগ্রেশন",
                onBack = onBack,
                onHome = onHome
            )

            GlassCard {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = (if (isEn) "Started: " else "শুরু: ") + startDate,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = (if (isEn) "Days used: " else "ব্যবহারের দিন: ") + daysList.size,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = (if (isEn) "Total answers: " else "মোট উত্তর: ") + totalAnswered,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = (if (isEn) "Accuracy: " else "নির্ভুলতা: ") + "$acc%",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = if (isEn) "Daily results (correct/total, last 30 days)" else "দৈনিক ফলাফল (সঠিক/মোট, সর্বশেষ ৩০ দিন)",
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.sakuraAccent
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    daysList.takeLast(30).forEach { d ->
                        val st = dailyMap[d]
                        val ratio = if (st != null && st.attempts > 0) {
                            (st.correct.toFloat() / st.attempts).coerceIn(0.05f, 1f)
                        } else 0.02f
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(22.dp)
                                    .weight(1f)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(MaterialTheme.colorScheme.outline),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight(ratio)
                                        .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(MaterialTheme.colorScheme.onSurface, Color(0xFF777777))
                                            )
                                        )
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(d.takeLast(5), fontSize = 10.sp, color = ext.mutedText)
                            Text("${st?.correct ?: 0}/${st?.attempts ?: 0}", fontSize = 10.sp, color = ext.mutedText)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = if (isEn) "Lesson completion (by level)" else "লেসন কমপ্লিট (লেভেল অনুযায়ী)",
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.sakuraAccent
                )
                Spacer(modifier = Modifier.height(8.dp))
                JlptLevel.mockOrder.forEach { lv ->
                    val count = unitProgress.values.count { it.level == lv.code && it.completed }
                    val pct = count * 100 / 32
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(lv.code, modifier = Modifier.width(34.dp), fontWeight = FontWeight.Bold)
                        ProgressMeter(progress = count / 32f, modifier = Modifier.weight(1f))
                        Text("$pct%", modifier = Modifier.width(42.dp), textAlign = TextAlign.End)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = if (isEn) "Mock Test" else "মক টেস্ট",
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.sakuraAccent
                )
                if (mockResults.isEmpty()) {
                    Text(
                        text = if (isEn) "No mock test taken yet" else "এখনো মক টেস্ট দেওয়া হয়নি",
                        color = ext.mutedText
                    )
                } else {
                    mockResults.take(10).forEach { m ->
                        val p = if (m.total > 0) m.correct * 100 / m.total else 0
                        Text(
                            text = "${m.date} · ${m.level} (${m.section}) · ${m.correct}/${m.total} ($p%)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.mutedText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = if (isEn) "Weakest items" else "কম সঠিক আইটেম",
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.sakuraAccent
                )
                if (weakest.isEmpty()) {
                    Text(if (isEn) "None yet" else "এখনো নেই", color = ext.mutedText)
                } else {
                    weakest.forEach { w ->
                        val p = w.correct * 100 / w.attempts
                        Text(
                            text = "${w.itemKey} — $p% (${w.attempts})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.mutedText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = (if (isEn) "Custom questions: " else "নিজের যোগ করা প্রশ্ন: ") + customQuestionsCount,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.mutedText
                )
            }
            Spacer(modifier = Modifier.height(92.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddCustomQuestionScreen(
    language: AppLanguage,
    customQuestions: List<CustomQuestionEntity>,
    onAddQuestion: (String, String, String, String, String, String, String) -> Unit,
    onDeleteQuestion: (Long) -> Unit,
    onBack: () -> Unit,
    onHome: () -> Unit
) {
    val isEn = language == AppLanguage.EN
    val ext = LocalNihonJinColors.current

    var question by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }
    var d1 by remember { mutableStateOf("") }
    var d2 by remember { mutableStateOf("") }
    var d3 by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("N5") }
    var section by remember { mutableStateOf(MockSection.VOCAB) }
    var errorMsg by remember { mutableStateOf("") }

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
                title = if (isEn) "Add question" else "প্রশ্ন যোগ করুন",
                onBack = onBack,
                onHome = onHome
            )

            GlassCard {
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    label = { Text(if (isEn) "Question" else "প্রশ্ন (Question)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = answer,
                    onValueChange = { answer = it },
                    label = { Text(if (isEn) "Correct answer" else "সঠিক উত্তর") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = d1,
                    onValueChange = { d1 = it },
                    label = { Text(if (isEn) "Wrong answer 1" else "ভুল উত্তর ১") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = d2,
                    onValueChange = { d2 = it },
                    label = { Text(if (isEn) "Wrong answer 2" else "ভুল উত্তর ২") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = d3,
                    onValueChange = { d3 = it },
                    label = { Text(if (isEn) "Wrong answer 3" else "ভুল উত্তর ৩") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text(if (isEn) "Level" else "লেভেল", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    JlptLevel.studyOrder.forEach { lv ->
                        TactileButton3D(
                            text = lv.code,
                            selected = level == lv.code,
                            onClick = { level = lv.code }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(if (isEn) "Section" else "সেকশন", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(MockSection.VOCAB, MockSection.GRAMMAR, MockSection.READING).forEach { sec ->
                        TactileButton3D(
                            text = if (isEn) sec.enTitle else sec.bnTitle,
                            selected = section == sec,
                            onClick = { section = sec }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                TactileButton3D(
                    text = if (isEn) "Save" else "সেভ করুন",
                    onClick = {
                        if (question.isBlank() || answer.isBlank() || d1.isBlank() || d2.isBlank() || d3.isBlank()) {
                            errorMsg = if (isEn) {
                                "Fill question, correct answer and 3 wrong answers."
                            } else {
                                "প্রশ্ন, সঠিক উত্তর ও ৩টি ভুল উত্তর লিখুন।"
                            }
                        } else {
                            onAddQuestion(level, section.id, question, answer, d1, d2, d3)
                            question = ""
                            answer = ""
                            d1 = ""
                            d2 = ""
                            d3 = ""
                            errorMsg = ""
                        }
                    }
                )
                if (errorMsg.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(errorMsg, color = ext.wrong)
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = (if (isEn) "Saved" else "সেভ করা প্রশ্ন") + " (${customQuestions.size})",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                customQuestions.take(20).forEach { c ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "[${c.level} · ${c.section}] ${c.question} → ${c.answer}",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { onDeleteQuestion(c.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete")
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
fun GuideScreen(
    language: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onBack: () -> Unit,
    onHome: () -> Unit
) {
    val isEn = language == AppLanguage.EN
    val items = if (isEn) JapaneseTextUtils.GUIDE_EN else JapaneseTextUtils.GUIDE_BN

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 760.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SubScreenHeader(
                title = if (isEn) "Guide" else "গাইড",
                onBack = onBack,
                onHome = onHome
            )

            GlassCard {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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

            items.forEach { (heading, body) ->
                GlassCard {
                    Text(
                        text = heading,
                        style = MaterialTheme.typography.titleMedium,
                        color = LocalNihonJinColors.current.sakuraAccent
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
            Spacer(modifier = Modifier.height(92.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AboutScreen(
    onBack: () -> Unit,
    onHome: () -> Unit
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val ext = LocalNihonJinColors.current
    val invertedTextColor = if (ext.isDark) Color.White else Color.Black
    val socials = remember {
        listOf(
            Triple("Facebook", "f", "https://www.facebook.com/mehthezulfiqar"),
            Triple("Instagram", "ig", "https://www.instagram.com/mdahmedzubair?dmpr=MTQ3M3k4aDd0a3l1eQ=="),
            Triple("Threads", "th", "https://www.threads.com/@mdahmedzubair"),
            Triple("GitHub", "gh", "https://github.com/mdzubaerahmed"),
            Triple("LinkedIn", "in", "https://www.linkedin.com/in/md-zubaer-ahmed-durjoy-332208217?utm_source=share_via&utm_content=profile&utm_medium=member_android")
        )
    }

    fun openSocialUrl(url: String) {
        val opened = runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.isSuccess
        if (!opened) {
            runCatching {
                uriHandler.openUri(url)
            }.onFailure {
                Toast.makeText(context, "Unable to open link", Toast.LENGTH_SHORT).show()
            }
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
            SubScreenHeader(title = "About", onBack = onBack, onHome = onHome)
            GlassCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    NihonJinLogo(
                        modifier = Modifier.size(168.dp),
                        animateFloatBob = true,
                        outlineWidthDp = 2.dp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "This app was developed by MD Zubaer Ahmed Durjoy. He's a student of Physics major, aspiring study goal on Japan, till the date Dec,2026",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = invertedTextColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("about_developer_bio")
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        socials.forEach { (name, badge, url) ->
                            TactileTile3D(
                                onClick = { openSocialUrl(url) },
                                modifier = Modifier
                                    .width(96.dp)
                                    .testTag("social_${name.lowercase()}")
                            ) {
                                Text(
                                    text = badge,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = invertedTextColor
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = invertedTextColor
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
fun DonateScreen(
    onBack: () -> Unit,
    onHome: () -> Unit
) {
    val context = LocalContext.current
    val bkashNumber = "01305234085"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 760.dp)) {
            SubScreenHeader(title = "Donate us", onBack = onBack, onHome = onHome)
            GlassCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "You can send donation on Bkash.",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Bkash number: $bkashNumber",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("Bkash Number", bkashNumber))
                                    Toast.makeText(context, "Copied: $bkashNumber", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy Bkash number")
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(92.dp))
        }
    }
}
