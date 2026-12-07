package com.example.domain

import com.example.data.local.CustomQuestionEntity
import com.example.data.local.ItemStatEntity
import com.example.data.local.todayIsoDate
import com.example.data.model.AppLanguage
import com.example.data.model.ClozeQuestion
import com.example.data.model.MockSection
import com.example.data.model.QuizQuestion
import com.example.data.model.QuizType
import com.example.data.model.StudyDataset
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

object SrsQuizEngine {

    fun weightOf(stat: ItemStatEntity?): Double {
        if (stat == null) return 2.0
        return max(0.2, 1.0 + stat.wrongWeight * 1.6 - min(stat.streak, 5) * 0.45)
    }

    fun updateStat(existing: ItemStatEntity?, key: String, ok: Boolean, today: String = todayIsoDate()): ItemStatEntity {
        val base = existing ?: ItemStatEntity(itemKey = key, dueDate = today)
        val q = if (ok) 4 else 1
        val newEase = max(1.3, base.ease + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)))
        val newInterval = if (!ok) {
            0
        } else {
            when (base.intervalDays) {
                0 -> 1
                1 -> 3
                else -> (base.intervalDays * newEase).roundToInt()
            }
        }
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, if (ok) newInterval else 0)
        val nextDue = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
        return base.copy(
            attempts = base.attempts + 1,
            correct = base.correct + if (ok) 1 else 0,
            wrongWeight = if (ok) max(0.0, base.wrongWeight - 0.5) else base.wrongWeight + 1.0,
            streak = if (ok) base.streak + 1 else 0,
            ease = newEase,
            intervalDays = newInterval,
            dueDate = nextDue
        )
    }

    fun <T> pickWeighted(
        items: List<T>,
        count: Int,
        statsMap: Map<String, ItemStatEntity>,
        keySelector: (T) -> String
    ): List<T> {
        val rest = items.toMutableList()
        val out = mutableListOf<T>()
        val today = todayIsoDate()
        while (out.size < count && rest.isNotEmpty()) {
            val useSrs = Random.nextDouble() < 0.5
            val idx = if (useSrs) {
                val due = rest.indices
                    .filter { i ->
                        val st = statsMap[keySelector(rest[i])]
                        (st?.dueDate ?: today) <= today
                    }
                    .sortedBy { i -> statsMap[keySelector(rest[i])]?.dueDate ?: today }
                val fresh = rest.indices.filter { i -> !statsMap.containsKey(keySelector(rest[i])) }
                when {
                    due.isNotEmpty() -> due.first()
                    fresh.isNotEmpty() -> fresh.random()
                    else -> rest.indices.random()
                }
            } else {
                val weights = rest.map { weightOf(statsMap[keySelector(it)]) }
                val total = weights.sum()
                var r = Random.nextDouble() * total
                var chosen = rest.lastIndex
                for (i in weights.indices) {
                    r -= weights[i]
                    if (r <= 0.0) {
                        chosen = i
                        break
                    }
                }
                chosen
            }
            out.add(rest.removeAt(idx))
        }
        return out
    }

    fun buildQuizQuestions(
        type: QuizType,
        level: String,
        count: Int,
        lang: AppLanguage,
        dataset: StudyDataset,
        statsMap: Map<String, ItemStatEntity>
    ): List<QuizQuestion> {
        val isEn = lang == AppLanguage.EN
        val raw = mutableListOf<QuizQuestion>()

        when (type) {
            QuizType.WORDS -> {
                val pool = dataset.vocab.filter {
                    it.l == level && (if (isEn) it.en.isNotEmpty() else it.bn.isNotEmpty())
                }
                val picks = pickWeighted(pool, count, statsMap) { "w:${it.w}" }
                for (x in picks) {
                    val meaning = if (isEn) x.en.first() else x.bn
                    val reverse = Random.nextDouble() < 0.35
                    val others = pool.filter { it.w != x.w }.shuffled().take(3)
                    if (!reverse) {
                        val distractors = others.map { if (isEn) it.en.first() else it.bn }
                        raw.add(
                            QuizQuestion(
                                itemKey = "w:${x.w}",
                                prompt = x.w,
                                subtitle = "${x.r} · ${x.ro}",
                                correctAnswer = meaning,
                                options = (listOf(meaning) + distractors).shuffled()
                            )
                        )
                    } else {
                        val ans = "${x.w} (${x.ro})"
                        val distractors = others.map { "${it.w} (${it.ro})" }
                        raw.add(
                            QuizQuestion(
                                itemKey = "w:${x.w}",
                                prompt = meaning,
                                subtitle = if (isEn) "English → Japanese" else "অর্থ → জাপানি",
                                correctAnswer = ans,
                                options = (listOf(ans) + distractors).shuffled()
                            )
                        )
                    }
                }
            }

            QuizType.SENTENCES -> {
                val pool = buildSentencePool(level, dataset)
                val picks = pickWeighted(pool, count, statsMap) { "s:${it.jp}" }
                for (s in picks) {
                    val ann = JapaneseTextUtils.annotate(s.jp, dataset.wordsMap)
                    val correctText = if (isEn) (s.en.ifEmpty { s.bn }) else s.bn
                    val wrong = pool.filter { it.jp != s.jp }.shuffled().take(3)
                        .map { if (isEn) (it.en.ifEmpty { it.bn }) else it.bn }
                    val partialNote = if (ann.partial) {
                        if (isEn) " (some kanji readings unknown)" else " (কিছু কাঞ্জির উচ্চারণ অজানা)"
                    } else ""
                    raw.add(
                        QuizQuestion(
                            itemKey = "s:${s.jp}",
                            prompt = s.jp,
                            subtitle = (ann.romaji.ifEmpty { s.ro }) + partialNote,
                            furiganaParts = ann.segments,
                            correctAnswer = correctText,
                            options = (listOf(correctText) + wrong).shuffled()
                        )
                    )
                }
            }

            QuizType.HIRAGANA, QuizType.KATAKANA -> {
                val arr = if (type == QuizType.HIRAGANA) JapaneseTextUtils.HIRAGANA else JapaneseTextUtils.KATAKANA
                val prefix = type.id
                val picks = pickWeighted(arr, count, statsMap) { "$prefix:${it.first}" }
                for (x in picks) {
                    val wrong = arr.filter { it.first != x.first }.shuffled().take(3).map { it.second }
                    raw.add(
                        QuizQuestion(
                            itemKey = "$prefix:${x.first}",
                            prompt = x.first,
                            subtitle = if (isEn) "What is the pronunciation?" else "উচ্চারণ কী?",
                            correctAnswer = x.second,
                            options = (listOf(x.second) + wrong).shuffled()
                        )
                    )
                }
            }

            QuizType.KANJI -> {
                val pool = dataset.kanji.filter {
                    it.l == level && (if (isEn) it.en.isNotEmpty() else it.bn.isNotEmpty())
                }
                val picks = pickWeighted(pool, count, statsMap) { "k:${it.c}" }
                for (x in picks) {
                    val meaning = if (isEn) x.en.first() else x.bn
                    val wrong = pool.filter { it.c != x.c }.shuffled().take(3)
                        .map { if (isEn) it.en.first() else it.bn }
                    val readings = (x.on.joinToString("、") + " " + x.kun.joinToString("、")).trim()
                    raw.add(
                        QuizQuestion(
                            itemKey = "k:${x.c}",
                            prompt = x.c,
                            subtitle = readings,
                            correctAnswer = meaning,
                            options = (listOf(meaning) + wrong).shuffled()
                        )
                    )
                }
            }
        }
        return raw
    }

    fun buildMockQuestions(
        level: String,
        section: MockSection,
        lang: AppLanguage,
        dataset: StudyDataset,
        statsMap: Map<String, ItemStatEntity>,
        customQuestions: List<CustomQuestionEntity>
    ): List<QuizQuestion> {
        val total = 20
        val isEn = lang == AppLanguage.EN

        fun kanjiReadQs(n: Int): List<QuizQuestion> {
            val pool = dataset.kanji.filter { it.l == level && (it.on.isNotEmpty() || it.kun.isNotEmpty()) }
            return pickWeighted(pool, n, statsMap) { "kr:${it.c}" }.mapNotNull { x ->
                val rd = x.on + x.kun
                val ans = rd.randomOrNull() ?: return@mapNotNull null
                val wrong = dataset.kanji
                    .filter { it.c != x.c && (it.on.isNotEmpty() || it.kun.isNotEmpty()) }
                    .shuffled()
                    .mapNotNull { (it.on + it.kun).firstOrNull() }
                    .filter { it != ans }
                    .distinct()
                    .take(3)
                QuizQuestion(
                    itemKey = "kr:${x.c}",
                    prompt = x.c,
                    subtitle = if (isEn) "Which is the correct reading? (kanji reading)" else "সঠিক উচ্চারণ কোনটি? (漢字読み)",
                    correctAnswer = ans,
                    options = (listOf(ans) + wrong).shuffled()
                )
            }
        }

        fun vocabMeaningQs(n: Int): List<QuizQuestion> {
            val pool = dataset.vocab.filter {
                it.l == level && (if (isEn) it.en.isNotEmpty() else it.bn.isNotEmpty())
            }
            return pickWeighted(pool, n, statsMap) { "v:${it.w}" }.map { x ->
                val m = if (isEn) x.en.first() else x.bn
                val wrong = pool.filter { it.w != x.w }.shuffled().take(3)
                    .map { if (isEn) it.en.first() else it.bn }
                QuizQuestion(
                    itemKey = "v:${x.w}",
                    prompt = x.w,
                    subtitle = "${x.r} · ${x.ro}" + if (isEn) " — meaning (語彙)" else " — শব্দের অর্থ (語彙)",
                    correctAnswer = m,
                    options = (listOf(m) + wrong).shuffled()
                )
            }
        }

        fun grammarQs(n: Int): List<QuizQuestion> {
            val pool = mutableListOf<Pair<String, com.example.data.model.UnitQuestion>>()
            (dataset.unitsByLevel[level] ?: emptyList()).forEach { u ->
                u.qs.forEach { q -> pool.add("g:$level${u.n}${q.p}" to q) }
            }
            return pickWeighted(pool, n, statsMap) { it.first }.map { (key, q) ->
                val useEn = isEn && !q.pe.isNullOrEmpty()
                val prompt = if (useEn) q.pe!! else q.p
                val ans = if (useEn) (q.ae ?: q.a) else q.a
                val dist = if (useEn) (q.de ?: q.d) else q.d
                QuizQuestion(
                    itemKey = key,
                    prompt = prompt,
                    subtitle = if (useEn) "Grammar · JLPT $level" else "文法 · JLPT $level",
                    correctAnswer = ans,
                    options = (listOf(ans) + dist).shuffled()
                )
            }
        }

        fun readingQs(n: Int): List<QuizQuestion> {
            val sents = buildSentencePool(level, dataset)
            if (sents.size < 4) return emptyList()
            return pickWeighted(sents, n, statsMap) { "r:${it.jp}" }.map { s ->
                val ans = if (isEn) s.en.ifEmpty { s.bn } else s.bn
                val wrong = sents.filter { it.jp != s.jp }.shuffled().take(3)
                    .map { if (isEn) it.en.ifEmpty { it.bn } else it.bn }
                QuizQuestion(
                    itemKey = "r:${s.jp}",
                    prompt = s.jp,
                    subtitle = if (isEn) "Reading · What is the meaning of this sentence?" else "読解 · この文の意味は？",
                    correctAnswer = ans,
                    options = (listOf(ans) + wrong).shuffled()
                )
            }
        }

        val generated = when (section) {
            MockSection.VOCAB -> (kanjiReadQs(ceil(total / 2.0).toInt()) + vocabMeaningQs(floor(total / 2.0).toInt())).take(total)
            MockSection.GRAMMAR -> grammarQs(total)
            MockSection.READING -> readingQs(total)
            MockSection.FULL -> {
                val per = ceil(total / 3.0).toInt()
                (kanjiReadQs(per) + grammarQs(per) + readingQs(per)).take(total)
            }
        }

        val customPool = customQuestions
            .filter { it.level == level && (section == MockSection.FULL || it.section == section.id) }
            .map { c ->
                val opts = listOf(c.answer, c.distractor1, c.distractor2, c.distractor3).shuffled()
                QuizQuestion(
                    itemKey = "c:${c.id}",
                    prompt = c.question,
                    subtitle = "Custom · JLPT $level",
                    correctAnswer = c.answer,
                    options = opts
                )
            }

        return (customPool.take(6) + generated).take(total).shuffled()
    }

    fun buildClozeQuestions(
        level: String,
        count: Int,
        lang: AppLanguage,
        dataset: StudyDataset,
        statsMap: Map<String, ItemStatEntity>
    ): List<ClozeQuestion> {
        val isEn = lang == AppLanguage.EN
        val pool = dataset.cloze.filter { it.level == level }.mapIndexed { idx, c ->
            "cz2:$level$idx" to c
        }
        return pickWeighted(pool, count, statsMap) { it.first }.map { (key, c) ->
            val meaning = if (isEn) (dataset.sentEnByBn[c.bn] ?: c.bn) else c.bn
            ClozeQuestion(
                itemKey = key,
                blankPrompt = c.prompt,
                meaning = meaning,
                answer = c.answer,
                options = c.options.shuffled()
            )
        }
    }

    data class SentencePoolItem(
        val jp: String,
        val bn: String,
        val en: String,
        val ro: String
    )

    fun buildSentencePool(level: String, dataset: StudyDataset): List<SentencePoolItem> {
        val out = mutableListOf<SentencePoolItem>()
        dataset.sentences.filter { it.level == level }.forEach {
            out.add(SentencePoolItem(jp = it.jp, bn = it.bn, en = it.en, ro = it.ro))
        }
        (dataset.unitsByLevel[level] ?: emptyList()).forEach { u ->
            u.sents.forEach { s ->
                val en = s.en ?: dataset.sentEnByBn[s.bn] ?: s.bn
                out.add(SentencePoolItem(jp = s.jp, bn = s.bn, en = en, ro = ""))
            }
            u.qs.filter { it.kind == "sentbn" || it.kind == "jp" }.forEach { q ->
                val jp = if (q.kind == "sentbn") q.p else q.a
                val bn = if (q.kind == "sentbn") q.a else q.p
                val en = (if (q.kind == "sentbn") q.ae else q.pe) ?: dataset.sentEnByBn[bn] ?: bn
                out.add(SentencePoolItem(jp = jp, bn = bn, en = en, ro = ""))
            }
        }
        return out.distinctBy { it.jp }
    }
}
