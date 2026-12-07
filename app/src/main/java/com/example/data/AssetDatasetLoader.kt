package com.example.data

import android.content.Context
import com.example.data.model.CollocEntry
import com.example.data.model.CollocItem
import com.example.data.model.ConfusedExample
import com.example.data.model.ConfusedPair
import com.example.data.model.ConfusedSide
import com.example.data.model.KanjiBreakdownEntry
import com.example.data.model.KanjiEntry
import com.example.data.model.LessonUnit
import com.example.data.model.StudyDataset
import com.example.data.model.UnitQuestion
import com.example.data.model.UnitSentence
import com.example.data.model.V2Cloze
import com.example.data.model.V2KanjiComp
import com.example.data.model.V2Sentence
import com.example.data.model.VocabEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class AssetDatasetLoader(private val context: Context) {

    suspend fun load(): StudyDataset = withContext(Dispatchers.IO) {
        val unitsObj = JSONObject(readAsset("units.json"))
        val enPackObj = JSONObject(readAsset("en_pack.json")).optJSONObject("units") ?: JSONObject()
        val dictObj = JSONObject(readAsset("dict.json"))
        val kbArr = JSONArray(readAsset("kb.json"))
        val v2Obj = JSONObject(readAsset("v2.json"))

        val unitsByLevel = mutableMapOf<String, List<LessonUnit>>()
        val lvKeys = unitsObj.keys()
        while (lvKeys.hasNext()) {
            val lv = lvKeys.next()
            val arr = unitsObj.getJSONArray(lv)
            val list = ArrayList<LessonUnit>(arr.length())
            for (i in 0 until arr.length()) {
                val uo = arr.getJSONObject(i)
                val qsArr = uo.optJSONArray("qs") ?: JSONArray()
                val qs = ArrayList<UnitQuestion>(qsArr.length())
                for (qIdx in 0 until qsArr.length()) {
                    val qo = qsArr.getJSONObject(qIdx)
                    qs.add(
                        UnitQuestion(
                            kind = qo.optString("kind").takeIf { it.isNotEmpty() },
                            p = qo.optString("p"),
                            a = qo.optString("a"),
                            d = qo.optJSONArray("d").toStringList(),
                            pe = qo.optString("pe").takeIf { it.isNotEmpty() },
                            ae = qo.optString("ae").takeIf { it.isNotEmpty() },
                            de = qo.optJSONArray("de")?.toStringList()
                        )
                    )
                }
                val sentsArr = uo.optJSONArray("sents") ?: JSONArray()
                val sents = ArrayList<UnitSentence>(sentsArr.length())
                for (sIdx in 0 until sentsArr.length()) {
                    val so = sentsArr.getJSONObject(sIdx)
                    sents.add(
                        UnitSentence(
                            jp = so.optString("jp"),
                            bn = so.optString("bn"),
                            en = so.optString("en").takeIf { it.isNotEmpty() }
                        )
                    )
                }
                list.add(
                    LessonUnit(
                        n = uo.optInt("n"),
                        title = uo.optString("title"),
                        html = uo.optString("html"),
                        qs = qs,
                        sents = sents
                    )
                )
            }
            unitsByLevel[lv] = list
        }

        val englishLessons = mutableMapOf<String, String>()
        val enKeys = enPackObj.keys()
        while (enKeys.hasNext()) {
            val k = enKeys.next()
            val html = enPackObj.optJSONObject(k)?.optString("html") ?: ""
            if (html.isNotEmpty()) englishLessons[k] = html
        }

        val vocabArr = dictObj.optJSONArray("vocab") ?: JSONArray()
        val vocab = ArrayList<VocabEntry>(vocabArr.length())
        for (i in 0 until vocabArr.length()) {
            val vo = vocabArr.getJSONObject(i)
            vocab.add(
                VocabEntry(
                    w = vo.optString("w"),
                    r = vo.optString("r"),
                    ro = vo.optString("ro"),
                    l = vo.optString("l"),
                    en = vo.optJSONArray("en").toStringList(),
                    bn = vo.optString("bn")
                )
            )
        }

        val kanjiArr = dictObj.optJSONArray("kanji") ?: JSONArray()
        val kanji = ArrayList<KanjiEntry>(kanjiArr.length())
        for (i in 0 until kanjiArr.length()) {
            val ko = kanjiArr.getJSONObject(i)
            kanji.add(
                KanjiEntry(
                    c = ko.optString("c"),
                    l = ko.optString("l"),
                    on = ko.optJSONArray("on").toStringList(),
                    kun = ko.optJSONArray("kun").toStringList(),
                    en = ko.optJSONArray("en").toStringList(),
                    bn = ko.optString("bn")
                )
            )
        }

        val kanjiBreakdown = ArrayList<KanjiBreakdownEntry>(kbArr.length())
        for (i in 0 until kbArr.length()) {
            val kbo = kbArr.getJSONObject(i)
            kanjiBreakdown.add(
                KanjiBreakdownEntry(
                    c = kbo.optString("c"),
                    l = kbo.optString("l"),
                    st = if (kbo.has("st") && !kbo.isNull("st")) kbo.optInt("st") else null,
                    rad = kbo.optString("rad").takeIf { it.isNotEmpty() },
                    radn = if (kbo.has("radn") && !kbo.isNull("radn")) kbo.optInt("radn") else null,
                    on = kbo.optJSONArray("on").toStringList(),
                    kun = kbo.optJSONArray("kun").toStringList(),
                    en = kbo.optJSONArray("en").toStringList(),
                    bn = kbo.optString("bn"),
                    words = kbo.optJSONArray("words").toStringList()
                )
            )
        }

        val sentArr = v2Obj.optJSONArray("sentences") ?: JSONArray()
        val sentences = ArrayList<V2Sentence>(sentArr.length())
        for (i in 0 until sentArr.length()) {
            val so = sentArr.getJSONObject(i)
            val slotsArr = so.optJSONArray("slots") ?: JSONArray()
            val slots = ArrayList<Int>(slotsArr.length())
            for (j in 0 until slotsArr.length()) slots.add(slotsArr.optInt(j))
            sentences.add(
                V2Sentence(
                    level = so.optString("level"),
                    jp = so.optString("jp"),
                    bn = so.optString("bn"),
                    en = so.optString("en"),
                    ro = so.optString("ro"),
                    tok = so.optJSONArray("tok").toStringList(),
                    slots = slots
                )
            )
        }

        val clozeArr = v2Obj.optJSONArray("cloze") ?: JSONArray()
        val cloze = ArrayList<V2Cloze>(clozeArr.length())
        for (i in 0 until clozeArr.length()) {
            val co = clozeArr.getJSONObject(i)
            cloze.add(
                V2Cloze(
                    level = co.optString("level"),
                    prompt = co.optString("prompt"),
                    answer = co.optString("answer"),
                    options = co.optJSONArray("options").toStringList(),
                    bn = co.optString("bn")
                )
            )
        }

        val kcompObj = v2Obj.optJSONObject("kcomp") ?: JSONObject()
        val kcompByChar = mutableMapOf<String, V2KanjiComp>()
        val kcompKeys = kcompObj.keys()
        while (kcompKeys.hasNext()) {
            val ch = kcompKeys.next()
            val ko = kcompObj.getJSONObject(ch)
            kcompByChar[ch] = V2KanjiComp(
                c = ko.optString("c", ch),
                components = ko.optJSONArray("components").toStringList(),
                componentMeaningsEn = ko.optJSONObject("component_meanings_en").toStringMap(),
                componentMeaningsBn = ko.optJSONObject("component_meanings_bn").toStringMap(),
                atomic = ko.optBoolean("atomic", false)
            )
        }

        val confArr = v2Obj.optJSONArray("confused") ?: JSONArray()
        val confusedPairs = ArrayList<ConfusedPair>(confArr.length())
        for (i in 0 until confArr.length()) {
            val po = confArr.getJSONObject(i)
            confusedPairs.add(
                ConfusedPair(
                    level = po.optString("level"),
                    a = parseConfusedSide(po.getJSONObject("a")),
                    b = parseConfusedSide(po.getJSONObject("b")),
                    differenceBn = po.optString("difference_bn"),
                    differenceEn = po.optString("difference_en"),
                    aCtx = po.optString("aCtx"),
                    bCtx = po.optString("bCtx")
                )
            )
        }

        val collocArr = v2Obj.optJSONArray("colloc") ?: JSONArray()
        val collocByWord = mutableMapOf<String, CollocEntry>()
        for (i in 0 until collocArr.length()) {
            val co = collocArr.getJSONObject(i)
            val entry = CollocEntry(
                word = co.optString("word"),
                collocations = parseCollocList(co.optJSONArray("collocations")),
                family = parseCollocList(co.optJSONArray("family")),
                usageTipsBn = co.optString("usage_tips_bn")
            )
            collocByWord[entry.word] = entry
        }

        val vocabByWord = mutableMapOf<String, VocabEntry>()
        val wordsMap = mutableMapOf<String, Pair<String, String>>()
        val romajiMap = mutableMapOf<String, String>()
        for (v in vocab) {
            if (v.w.isNotEmpty()) {
                vocabByWord.putIfAbsent(v.w, v)
                if (v.r.isNotEmpty()) wordsMap.putIfAbsent(v.w, v.r to v.ro)
                if (v.ro.isNotEmpty()) romajiMap.putIfAbsent(v.w, v.ro)
            }
            if (v.r.isNotEmpty() && v.ro.isNotEmpty()) {
                wordsMap.putIfAbsent(v.r, v.r to v.ro)
            }
        }

        val sentEnByBn = mutableMapOf<String, String>()
        for (s in sentences) {
            if (s.bn.isNotEmpty() && s.en.isNotEmpty()) {
                sentEnByBn.putIfAbsent(s.bn, s.en)
            }
        }

        val kbByChar = kanjiBreakdown.associateBy { it.c }

        StudyDataset(
            unitsByLevel = unitsByLevel,
            englishLessons = englishLessons,
            vocab = vocab,
            kanji = kanji,
            kanjiBreakdown = kanjiBreakdown,
            sentences = sentences,
            cloze = cloze,
            kcompByChar = kcompByChar,
            confusedPairs = confusedPairs,
            collocByWord = collocByWord,
            vocabByWord = vocabByWord,
            wordsMap = wordsMap,
            romajiMap = romajiMap,
            sentEnByBn = sentEnByBn,
            kbByChar = kbByChar
        )
    }

    private fun readAsset(name: String): String =
        context.assets.open(name).bufferedReader(Charsets.UTF_8).use { it.readText() }

    private fun parseConfusedSide(o: JSONObject): ConfusedSide {
        val exObj = o.optJSONObject("example")
        val ex = exObj?.let {
            ConfusedExample(
                ja = it.optString("ja"),
                romaji = it.optString("romaji"),
                bn = it.optString("bn"),
                en = it.optString("en")
            )
        }
        return ConfusedSide(
            word = o.optString("word"),
            reading = o.optString("reading"),
            romaji = o.optString("romaji"),
            meaningEn = o.optString("meaning_en"),
            meaningBn = o.optString("meaning_bn"),
            usageBn = o.optString("usage_bn"),
            example = ex
        )
    }

    private fun parseCollocList(arr: JSONArray?): List<CollocItem> {
        if (arr == null) return emptyList()
        val list = ArrayList<CollocItem>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
                CollocItem(
                    word = o.optString("word"),
                    reading = o.optString("reading"),
                    romaji = o.optString("romaji"),
                    meaningEn = o.optString("meaning_en"),
                    meaningBn = o.optString("meaning_bn")
                )
            )
        }
        return list
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        val out = ArrayList<String>(length())
        for (i in 0 until length()) out.add(optString(i))
        return out
    }

    private fun JSONObject?.toStringMap(): Map<String, String> {
        if (this == null) return emptyMap()
        val out = mutableMapOf<String, String>()
        val ks = keys()
        while (ks.hasNext()) {
            val k = ks.next()
            out[k] = optString(k)
        }
        return out
    }
}
