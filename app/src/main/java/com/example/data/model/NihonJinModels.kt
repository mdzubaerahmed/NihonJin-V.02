package com.example.data.model

enum class AppLanguage(val code: String, val displayName: String) {
    BN("bn", "বাংলা"),
    EN("en", "English");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: EN
    }
}

enum class JlptLevel(val code: String) {
    N5("N5"),
    N4("N4"),
    N3("N3"),
    N2("N2"),
    N1("N1");

    companion object {
        val studyOrder = listOf(N5, N4, N3, N2, N1)
        val mockOrder = listOf(N1, N2, N3, N4, N5)
        fun fromCode(code: String): JlptLevel =
            entries.firstOrNull { it.code == code } ?: N5
    }
}

data class UnitQuestion(
    val kind: String? = null,
    val p: String,
    val a: String,
    val d: List<String>,
    val pe: String? = null,
    val ae: String? = null,
    val de: List<String>? = null
)

data class UnitSentence(
    val jp: String,
    val bn: String,
    val en: String? = null
)

data class LessonUnit(
    val n: Int,
    val title: String,
    val html: String,
    val qs: List<UnitQuestion>,
    val sents: List<UnitSentence>
)

data class VocabEntry(
    val w: String,
    val r: String,
    val ro: String,
    val l: String,
    val en: List<String>,
    val bn: String
)

data class KanjiEntry(
    val c: String,
    val l: String,
    val on: List<String>,
    val kun: List<String>,
    val en: List<String>,
    val bn: String
)

data class KanjiBreakdownEntry(
    val c: String,
    val l: String,
    val st: Int?,
    val rad: String?,
    val radn: Int?,
    val on: List<String>,
    val kun: List<String>,
    val en: List<String>,
    val bn: String,
    val words: List<String>
)

data class V2Sentence(
    val level: String,
    val jp: String,
    val bn: String,
    val en: String,
    val ro: String,
    val tok: List<String>,
    val slots: List<Int>
)

data class V2Cloze(
    val level: String,
    val prompt: String,
    val answer: String,
    val options: List<String>,
    val bn: String
)

data class V2KanjiComp(
    val c: String,
    val components: List<String>,
    val componentMeaningsEn: Map<String, String>,
    val componentMeaningsBn: Map<String, String>,
    val atomic: Boolean
)

data class ConfusedExample(
    val ja: String,
    val romaji: String,
    val bn: String,
    val en: String
)

data class ConfusedSide(
    val word: String,
    val reading: String,
    val romaji: String,
    val meaningEn: String,
    val meaningBn: String,
    val usageBn: String,
    val example: ConfusedExample?
)

data class ConfusedPair(
    val level: String,
    val a: ConfusedSide,
    val b: ConfusedSide,
    val differenceBn: String,
    val differenceEn: String,
    val aCtx: String,
    val bCtx: String
)

data class CollocItem(
    val word: String,
    val reading: String,
    val romaji: String,
    val meaningEn: String,
    val meaningBn: String
)

data class CollocEntry(
    val word: String,
    val collocations: List<CollocItem>,
    val family: List<CollocItem>,
    val usageTipsBn: String
)

data class StudyDataset(
    val unitsByLevel: Map<String, List<LessonUnit>>,
    val englishLessons: Map<String, String>,
    val vocab: List<VocabEntry>,
    val kanji: List<KanjiEntry>,
    val kanjiBreakdown: List<KanjiBreakdownEntry>,
    val sentences: List<V2Sentence>,
    val cloze: List<V2Cloze>,
    val kcompByChar: Map<String, V2KanjiComp>,
    val confusedPairs: List<ConfusedPair>,
    val collocByWord: Map<String, CollocEntry>,
    val vocabByWord: Map<String, VocabEntry>,
    val wordsMap: Map<String, Pair<String, String>>, // word/reading -> (reading, romaji)
    val romajiMap: Map<String, String>,              // word -> romaji
    val sentEnByBn: Map<String, String>,
    val kbByChar: Map<String, KanjiBreakdownEntry>
)

data class QuizQuestion(
    val itemKey: String,
    val prompt: String,
    val subtitle: String = "",
    val furiganaParts: List<RubySegment> = emptyList(),
    val correctAnswer: String,
    val options: List<String>
)

data class RubySegment(
    val text: String,
    val ruby: String? = null
)

data class ClozeQuestion(
    val itemKey: String,
    val blankPrompt: String,
    val meaning: String,
    val answer: String,
    val options: List<String>
)

enum class QuizType(val id: String) {
    WORDS("words"),
    SENTENCES("sent"),
    HIRAGANA("hira"),
    KATAKANA("kata"),
    KANJI("kanji")
}

enum class MockSection(val id: String, val enTitle: String, val bnTitle: String, val enFormat: String, val bnFormat: String) {
    VOCAB(
        "vocab",
        "Characters & Vocabulary",
        "文字・語彙 (অক্ষর ও শব্দভান্ডার)",
        "Kanji reading · vocabulary format",
        "漢字読み · 語彙 · 表記 形式"
    ),
    GRAMMAR(
        "grammar",
        "Grammar",
        "文法 (ব্যাকরণ)",
        "Grammar form · sentence construction format",
        "文法形式判断 · 文の組み立て 形式"
    ),
    READING(
        "reading",
        "Reading",
        "読解 (পাঠ বোধগম্যতা)",
        "Reading comprehension format",
        "読解 · 内容理解 形式 (পাঠ থেকে)"
    ),
    FULL(
        "full",
        "Full Mock",
        "フルモック (মিশ্র)",
        "Mixed JLPT-style format",
        "JLPT-এর মিশ্র ফরম্যাট"
    )
}
