package com.example.domain

import com.example.data.model.RubySegment

object JapaneseTextUtils {

    val HIRAGANA: List<Pair<String, String>> = listOf(
        "あ" to "a", "い" to "i", "う" to "u", "え" to "e", "お" to "o",
        "か" to "ka", "き" to "ki", "く" to "ku", "け" to "ke", "こ" to "ko",
        "さ" to "sa", "し" to "shi", "す" to "su", "せ" to "se", "そ" to "so",
        "た" to "ta", "ち" to "chi", "つ" to "tsu", "て" to "te", "と" to "to",
        "な" to "na", "に" to "ni", "ぬ" to "nu", "ね" to "ne", "の" to "no",
        "は" to "ha", "ひ" to "hi", "ふ" to "fu", "へ" to "he", "ほ" to "ho",
        "ま" to "ma", "み" to "mi", "む" to "mu", "め" to "me", "も" to "mo",
        "や" to "ya", "ゆ" to "yu", "よ" to "yo",
        "ら" to "ra", "り" to "ri", "る" to "ru", "れ" to "re", "ろ" to "ro",
        "わ" to "wa", "を" to "wo", "ん" to "n"
    )

    val KATAKANA: List<Pair<String, String>> = listOf(
        "ア" to "a", "イ" to "i", "ウ" to "u", "エ" to "e", "オ" to "o",
        "カ" to "ka", "キ" to "ki", "ク" to "ku", "ケ" to "ke", "コ" to "ko",
        "サ" to "sa", "シ" to "shi", "ス" to "su", "セ" to "se", "ソ" to "so",
        "タ" to "ta", "チ" to "chi", "ツ" to "tsu", "テ" to "te", "ト" to "to",
        "ナ" to "na", "ニ" to "ni", "ヌ" to "nu", "ネ" to "ne", "ノ" to "no",
        "ハ" to "ha", "ヒ" to "hi", "フ" to "fu", "ヘ" to "he", "ホ" to "ho",
        "マ" to "ma", "ミ" to "mi", "ム" to "mu", "メ" to "me", "モ" to "mo",
        "ヤ" to "ya", "ユ" to "yu", "ヨ" to "yo",
        "ラ" to "ra", "リ" to "ri", "ル" to "ru", "レ" to "re", "ロ" to "ro",
        "ワ" to "wa", "ヲ" to "wo", "ン" to "n"
    )

    private val KR = mapOf(
        "きゃ" to "kya", "きゅ" to "kyu", "きょ" to "kyo",
        "しゃ" to "sha", "しゅ" to "shu", "しょ" to "sho",
        "ちゃ" to "cha", "ちゅ" to "chu", "ちょ" to "cho",
        "にゃ" to "nya", "にゅ" to "nyu", "にょ" to "nyo",
        "ひゃ" to "hya", "ひゅ" to "hyu", "ひょ" to "hyo",
        "みゃ" to "mya", "みゅ" to "myu", "みょ" to "myo",
        "りゃ" to "rya", "りゅ" to "ryu", "りょ" to "ryo",
        "ぎゃ" to "gya", "ぎゅ" to "gyu", "ぎょ" to "gyo",
        "じゃ" to "ja", "じゅ" to "ju", "じょ" to "jo",
        "びゃ" to "bya", "びゅ" to "byu", "びょ" to "byo",
        "ぴゃ" to "pya", "ぴゅ" to "pyu", "ぴょ" to "pyo"
    )

    private val KB = mapOf(
        'あ' to "a", 'い' to "i", 'う' to "u", 'え' to "e", 'お' to "o",
        'か' to "ka", 'き' to "ki", 'く' to "ku", 'け' to "ke", 'こ' to "ko",
        'さ' to "sa", 'し' to "shi", 'す' to "su", 'せ' to "se", 'そ' to "so",
        'た' to "ta", 'ち' to "chi", 'つ' to "tsu", 'て' to "te", 'と' to "to",
        'な' to "na", 'に' to "ni", 'ぬ' to "nu", 'ね' to "ne", 'の' to "no",
        'は' to "ha", 'ひ' to "hi", 'ふ' to "fu", 'へ' to "he", 'ほ' to "ho",
        'ま' to "ma", 'み' to "mi", 'む' to "mu", 'め' to "me", 'も' to "mo",
        'や' to "ya", 'ゆ' to "yu", 'よ' to "yo",
        'ら' to "ra", 'り' to "ri", 'る' to "ru", 'れ' to "re", 'ろ' to "ro",
        'わ' to "wa", 'を' to "wo", 'ん' to "n",
        'が' to "ga", 'ぎ' to "gi", 'ぐ' to "gu", 'げ' to "ge", 'ご' to "go",
        'ざ' to "za", 'じ' to "ji", 'ず' to "zu", 'ぜ' to "ze", 'ぞ' to "zo",
        'だ' to "da", 'ぢ' to "ji", 'づ' to "zu", 'で' to "de", 'ど' to "do",
        'ば' to "ba", 'び' to "bi", 'ぶ' to "bu", 'べ' to "be", 'ぼ' to "bo",
        'ぱ' to "pa", 'ぴ' to "pi", 'ぷ' to "pu", 'ぺ' to "pe", 'ぽ' to "po",
        'ぁ' to "a", 'ぃ' to "i", 'ぅ' to "u", 'ぇ' to "e", 'ぉ' to "o",
        'ゃ' to "ya", 'ゅ' to "yu", 'ょ' to "yo", 'っ' to "_", 'ー' to "-"
    )

    fun kataToHira(s: String): String {
        val sb = StringBuilder(s.length)
        for (ch in s) {
            if (ch in '\u30A1'..'\u30F6') {
                sb.append((ch.code - 0x60).toChar())
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun hasKanji(text: String): Boolean = text.any { it in '\u4E00'..'\u9FFF' }

    private fun isKana(ch: Char): Boolean = ch in '\u3040'..'\u30FF'

    private fun isKanji(ch: Char): Boolean = ch in '\u4E00'..'\u9FFF'

    fun romaji(text: String): String {
        val s = kataToHira(text)
        val out = StringBuilder()
        var i = 0
        while (i < s.length) {
            if (i + 1 < s.length) {
                val two = s.substring(i, i + 2)
                val krVal = KR[two]
                if (krVal != null) {
                    out.append(krVal)
                    i += 2
                    continue
                }
            }
            val c = s[i]
            when {
                c == ' ' || c == '、' -> out.append(' ')
                c == '。' -> out.append(". ")
                c == 'ー' -> {
                    val lastVowel = out.lastOrNull { it in "aiueo" }
                    if (lastVowel != null) out.append(lastVowel)
                }
                KB.containsKey(c) -> {
                    if (c == 'っ') {
                        val nextTwo = if (i + 2 <= s.length) s.substring(i + 1, minOf(i + 3, s.length)) else ""
                        val nc = KR[nextTwo] ?: KB[s.getOrNull(i + 1)] ?: ""
                        if (nc.isNotEmpty()) out.append(nc[0])
                    } else {
                        out.append(KB[c])
                    }
                }
                else -> out.append(c)
            }
            i++
        }
        return out.toString().replace(Regex("\\s+"), " ").trim()
    }

    fun romNorm(input: String): String {
        return input.lowercase()
            .replace("ā", "aa")
            .replace("ī", "ii")
            .replace("ū", "uu")
            .replace("ē", "ei")
            .replace("ō", "ou")
            .replace(Regex("[^a-z]"), "")
            .replace("ou", "o")
            .replace("uu", "u")
            .replace("ii", "i")
            .replace("ei", "e")
            .replace("aa", "a")
    }

    fun tokenize(jp: String, wordsMap: Map<String, Pair<String, String>>): List<String> {
        val toks = mutableListOf<String>()
        var i = 0
        val maxLen = 8
        while (i < jp.length) {
            var hit: String? = null
            for (len in minOf(maxLen, jp.length - i) downTo 1) {
                val w = jp.substring(i, i + len)
                if (len == 1 && !isKanji(w[0])) continue
                if (wordsMap.containsKey(w)) {
                    hit = w
                    break
                }
            }
            if (hit != null) {
                toks.add(hit)
                i += hit.length
                continue
            }
            val ch = jp[i]
            if (ch in setOf('。', '、', '！', '？', '!', '?', '「', '」') || ch.isWhitespace()) {
                i++
                continue
            }
            var j = i + 1
            if (isKana(ch)) {
                while (
                    j < jp.length &&
                    isKana(jp[j]) &&
                    !wordsMap.containsKey(jp.substring(j, j + 1)) &&
                    (j - i) < 4
                ) {
                    j++
                }
            }
            toks.add(jp.substring(i, j))
            i = j
        }
        return toks
    }

    data class AnnotationResult(
        val segments: List<RubySegment>,
        val romaji: String,
        val partial: Boolean
    )

    fun annotate(jp: String, wordsMap: Map<String, Pair<String, String>>): AnnotationResult {
        val segments = mutableListOf<RubySegment>()
        val rom = mutableListOf<String>()
        val cur = StringBuilder()
        var unknownKanji = false
        var i = 0
        val maxLen = 8

        fun flush() {
            if (cur.isNotEmpty()) {
                rom.add(cur.toString())
                cur.clear()
            }
        }

        while (i < jp.length) {
            var hitWord: String? = null
            var hitData: Pair<String, String>? = null
            for (len in minOf(maxLen, jp.length - i) downTo 1) {
                val w = jp.substring(i, i + len)
                if (len == 1 && !isKanji(w[0])) continue
                val data = wordsMap[w]
                if (data != null) {
                    hitWord = w
                    hitData = data
                    break
                }
            }
            if (hitWord != null && hitData != null) {
                flush()
                val hasK = hasKanji(hitWord)
                segments.add(RubySegment(text = hitWord, ruby = if (hasK) hitData.first else null))
                if (hitData.second.isNotEmpty()) rom.add(hitData.second)
                i += hitWord.length
                continue
            }
            val c = jp[i]
            if (isKanji(c)) {
                unknownKanji = true
                flush()
                segments.add(RubySegment(text = c.toString()))
                rom.add("?")
                i++
                continue
            }
            if (isKana(c)) {
                segments.add(RubySegment(text = c.toString()))
                cur.append(if (c == 'は' && i > 0) "wa" else romaji(c.toString()))
                i++
                continue
            }
            flush()
            segments.add(RubySegment(text = c.toString()))
            i++
        }
        flush()
        return AnnotationResult(
            segments = segments,
            romaji = rom.filter { it.isNotBlank() }.joinToString(" ").replace(Regex("\\s+"), " ").trim(),
            partial = unknownKanji
        )
    }

    val RADICAL_BN = mapOf(
        "亻" to "মানুষ (人)", "人" to "মানুষ", "木" to "গাছ", "口" to "মুখ",
        "日" to "সূর্য/দিন", "水" to "পানি", "氵" to "পানি", "火" to "আগুন",
        "女" to "নারী", "心" to "হৃদয়", "忄" to "হৃদয়", "扌" to "হাত",
        "手" to "হাত", "言" to "কথা", "足" to "পা", "金" to "ধাতু/টাকা",
        "土" to "মাটি", "山" to "পাহাড়", "川" to "নদী", "田" to "মাঠ",
        "目" to "চোখ", "耳" to "কান", "車" to "গাড়ি", "食" to "খাবার",
        "糸" to "সুতা", "門" to "দরজা", "雨" to "বৃষ্টি", "石" to "পাথর",
        "力" to "শক্তি", "刀" to "ছুরি", "刂" to "ছুরি", "月" to "চাঁদ/মাস",
        "竹" to "বাঁশ", "草" to "ঘাস", "艹" to "গাছপালা", "辶" to "পথ/হাঁটা",
        "宀" to "ছাদ/বাড়ি", "广" to "ভবন", "貝" to "কড়ি/অর্থ", "見" to "দেখা",
        "走" to "দৌড়ানো", "疒" to "রোগ", "阝" to "স্থান", "十" to "দশ",
        "八" to "আট", "又" to "হাত", "工" to "কারিগরি", "毛" to "পশম", "羽" to "পালক"
    )

    val RADICAL_EN = mapOf(
        "亻" to "person", "人" to "person", "木" to "tree", "口" to "mouth",
        "日" to "sun/day", "水" to "water", "氵" to "water", "火" to "fire",
        "女" to "woman", "心" to "heart", "忄" to "heart", "扌" to "hand",
        "手" to "hand", "言" to "speech", "足" to "foot", "金" to "metal/money",
        "土" to "earth", "山" to "mountain", "川" to "river", "田" to "rice field",
        "目" to "eye", "耳" to "ear", "車" to "vehicle", "食" to "food",
        "糸" to "thread", "門" to "gate", "雨" to "rain", "石" to "stone",
        "力" to "power", "刀" to "sword", "刂" to "sword", "月" to "moon/month",
        "竹" to "bamboo", "草" to "grass", "艹" to "plant", "辶" to "walk/road",
        "宀" to "roof/house", "广" to "building", "貝" to "shell/wealth", "見" to "see",
        "走" to "run", "疒" to "illness", "阝" to "place", "十" to "ten",
        "八" to "eight", "又" to "hand", "工" to "craft", "毛" to "hair", "羽" to "feather"
    )

    val GUIDE_EN: List<Pair<String, String>> = listOf(
        "1. Start here" to "Open Home. Choose your language (Bangla or English) from the top, then pick a segment.",
        "2. Lessons (study first)" to "Pick a level (N5 to N1). Each level has 32 units. Read a unit, then answer its 5–10 questions and press Submit. A unit counts as completed when you submit with 90%+. Go in order: the Grammar Graph shows this order.",
        "3. Kanji Breakdown" to "After a lesson, learn the kanji. Each kanji shows its radical, components with meanings, on and kun readings, stroke count, related kanji, example words and sentences.",
        "4. Vocabulary Family" to "Look up a word to see its collocations (for example 勉強する), related words and shared kanji. Learn how a word is used, not just its meaning.",
        "5. Sentence Lab" to "Put the words of a sentence in the right order. Then read the romaji and check the grammar.",
        "6. Particles" to "Fill in the missing particle (は, が, を, に, で…) in a sentence. Particles are the glue of Japanese grammar, so practise them often.",
        "7. Confused Words" to "Learn pairs of similar words (for example 見る and 観る). Each pair has a difference explained with examples.",
        "8. Quiz" to "Practise words, sentences and letters (hiragana, katakana, kanji). Each session has 30 questions. Questions you get wrong come back more often.",
        "9. Mock Test" to "Test yourself in JLPT style: 20 questions per section with a timer. Review your wrong answers at the end. These are practice questions, not official exam papers.",
        "10. Dictionary" to "Search in any direction: Japanese to English or Bangla, and English or Bangla to Japanese.",
        "11. Profile and Progress" to "Profile shows your progress: daily results, lesson completion for each level, mock test scores and your weakest items.",
        "Suggested study order" to "Finish the lessons of one level in order, then kanji breakdown, vocabulary family and particles, then the quiz for the same level. Do a mock test after each level.",
        "Tip" to "Study 20–30 minutes a day. Short, regular practice works better than long sessions."
    )

    val GUIDE_BN: List<Pair<String, String>> = listOf(
        "১. শুরু করুন" to "হোম খুলুন। উপরে থেকে ভাষা (বাংলা বা English) বেছে নিন, তারপর একটি সেগমেন্ট বাছুন।",
        "২. লেসনস (আগে পড়ুন)" to "একটি লেভেল বাছুন (N5 থেকে N1)। প্রতি লেভেলে ৩২টি ইউনিট। ইউনিট পড়ে প্রশ্নগুলোর উত্তর দিন এবং Submit চাপুন। ৯০%+ সঠিক হলে ইউনিট সম্পন্ন ধরা হবে। গ্রামার গ্রাফে ক্রম দেখা যায়।",
        "৩. Kanji Breakdown" to "লেসনের পর কাঞ্জি শিখুন। প্রতিটি কাঞ্জিতে রয়েছে radical, উপাদান ও অর্থ, অন ও কুন পড়া, স্ট্রোক সংখ্যা, সম্পর্কিত কাঞ্জি, শব্দ ও বাক্য।",
        "৪. Vocabulary Family" to "একটি শব্দ খুঁজে তার কলোকেশন (যেমন 勉強する), সম্পর্কিত শব্দ ও একই কাঞ্জি দেখুন। শুধু অর্থ নয়, ব্যবহারও শিখুন।",
        "৫. Sentence Lab" to "বাক্যের শব্দগুলো সঠিক ক্রমে সাজান। তারপর Romaji পড়ে ব্যাকরণ মিলিয়ে নিন।",
        "৬. Particles" to "বাক্যের ফাঁকা Particle (は, が, を, に, で…) পূরণ করুন। Particle জাপানি ব্যাকরণের জোড়া, তাই বারবার অনুশীলন করুন।",
        "৭. Confused Words" to "কাছাকাছি অর্থের শব্দজোড় শিখুন (যেমন 見る ও 観る)। প্রতিটি জোড়ায় উদাহরণসহ পার্থক্য দেওয়া আছে।",
        "৮. Quiz" to "শব্দ, বাক্য ও অক্ষর (হিরাগানা, কাতাকানা, কাঞ্জি) অনুশীলন করুন। প্রতি সেশনে ৩০টি প্রশ্ন। ভুল প্রশ্ন বেশি আসবে।",
        "৯. Mock Test" to "JLPT ধাঁচে নিজেকে যাচাই করুন: প্রতি সেকশনে ২০টি প্রশ্ন। শেষে ভুলগুলো রিভিউ করুন। এগুলো অনুশীলন প্রশ্ন, অফিসিয়াল পরীক্ষার প্রশ্ন নয়।",
        "১০. Dictionary" to "যেকোনো দিকে খুঁজুন: জাপানি থেকে English বা বাংলা, এবং English বা বাংলা থেকে জাপানি।",
        "১১. Profile ও Progress" to "Profile-এ অগ্রগতি দেখুন: দৈনিক ফলাফল, প্রতি লেভেলের লেসন সম্পন্নতা, মক টেস্ট স্কোর ও দুর্বল আইটেম।",
        "প্রস্তাবিত পড়ার ক্রম" to "একটি লেভেলের লেসন ক্রম অনুযায়ী শেষ করুন, এরপর কাঞ্জি, Vocabulary Family ও Particles, তারপর ওই লেভেলের Quiz। প্রতি লেভেলের পরে একটি মক টেস্ট দিন।",
        "পরামর্শ" to "দিনে ২০–৩০ মিনিট পড়ুন। ছোট ও নিয়মিত অনুশীলন লম্বা সেশনের চেয়ে ভালো কাজ করে।"
    )
}
