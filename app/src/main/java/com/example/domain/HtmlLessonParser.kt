package com.example.domain

import android.text.Html

sealed interface InlineRun {
    data class Plain(val text: String) : InlineRun
    data class Bold(val text: String) : InlineRun
    data class Code(val text: String) : InlineRun
}

sealed interface LessonBlock {
    data class Heading2(val runs: List<InlineRun>) : LessonBlock
    data class Heading3(val runs: List<InlineRun>) : LessonBlock
    data class Paragraph(val runs: List<InlineRun>) : LessonBlock
    data class BulletList(val items: List<List<InlineRun>>) : LessonBlock
    data class NumberedList(val items: List<List<InlineRun>>) : LessonBlock
    data class BlockQuote(val runs: List<InlineRun>) : LessonBlock
    data class CodeBlock(val text: String) : LessonBlock
    data class TableBlock(val headers: List<String>, val rows: List<List<String>>) : LessonBlock
    data object Divider : LessonBlock
}

object HtmlLessonParser {

    private val blockPattern = Regex(
        """<(h2|h3|p|ul|ol|blockquote|pre|table)(?:\s[^>]*)?>(.*?)</\1>|<hr\s*/?>""",
        setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
    )

    private val liPattern = Regex(
        """<li(?:\s[^>]*)?>(.*?)</li>""",
        setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
    )

    private val trPattern = Regex(
        """<tr(?:\s[^>]*)?>(.*?)</tr>""",
        setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
    )

    private val cellPattern = Regex(
        """<(th|td)(?:\s[^>]*)?>(.*?)</\1>""",
        setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
    )

    private val inlinePattern = Regex(
        """<(strong|b|code)(?:\s[^>]*)?>(.*?)</\1>""",
        setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
    )

    fun parse(html: String): List<LessonBlock> {
        if (html.isBlank()) return emptyList()
        val blocks = mutableListOf<LessonBlock>()
        var lastEnd = 0

        for (match in blockPattern.findAll(html)) {
            if (match.range.first > lastEnd) {
                val between = stripTags(html.substring(lastEnd, match.range.first)).trim()
                if (between.isNotEmpty()) {
                    blocks.add(LessonBlock.Paragraph(listOf(InlineRun.Plain(between))))
                }
            }
            val rawMatch = match.value.lowercase()
            if (rawMatch.startsWith("<hr")) {
                blocks.add(LessonBlock.Divider)
            } else {
                val tag = match.groupValues[1].lowercase()
                val inner = match.groupValues[2]
                when (tag) {
                    "h2" -> blocks.add(LessonBlock.Heading2(parseInline(inner)))
                    "h3" -> blocks.add(LessonBlock.Heading3(parseInline(inner)))
                    "p" -> {
                        val runs = parseInline(inner)
                        if (runs.isNotEmpty()) blocks.add(LessonBlock.Paragraph(runs))
                    }
                    "ul" -> {
                        val items = liPattern.findAll(inner).map { parseInline(it.groupValues[1]) }.toList()
                        if (items.isNotEmpty()) blocks.add(LessonBlock.BulletList(items))
                    }
                    "ol" -> {
                        val items = liPattern.findAll(inner).map { parseInline(it.groupValues[1]) }.toList()
                        if (items.isNotEmpty()) blocks.add(LessonBlock.NumberedList(items))
                    }
                    "blockquote" -> blocks.add(LessonBlock.BlockQuote(parseInline(inner)))
                    "pre" -> blocks.add(LessonBlock.CodeBlock(stripTags(inner).trim()))
                    "table" -> {
                        val headers = mutableListOf<String>()
                        val rows = mutableListOf<List<String>>()
                        for (tr in trPattern.findAll(inner)) {
                            val cells = cellPattern.findAll(tr.groupValues[1]).toList()
                            if (cells.isEmpty()) continue
                            val isHeader = cells.all { it.groupValues[1].equals("th", ignoreCase = true) }
                            val texts = cells.map { stripTags(it.groupValues[2]).trim() }
                            if (isHeader && headers.isEmpty()) {
                                headers.addAll(texts)
                            } else {
                                rows.add(texts)
                            }
                        }
                        if (headers.isNotEmpty() || rows.isNotEmpty()) {
                            blocks.add(LessonBlock.TableBlock(headers, rows))
                        }
                    }
                }
            }
            lastEnd = match.range.last + 1
        }

        if (lastEnd < html.length) {
            val tail = stripTags(html.substring(lastEnd)).trim()
            if (tail.isNotEmpty()) {
                blocks.add(LessonBlock.Paragraph(listOf(InlineRun.Plain(tail))))
            }
        }
        return blocks
    }

    private fun parseInline(raw: String): List<InlineRun> {
        val runs = mutableListOf<InlineRun>()
        var idx = 0
        for (m in inlinePattern.findAll(raw)) {
            if (m.range.first > idx) {
                val plain = stripTags(raw.substring(idx, m.range.first))
                if (plain.isNotEmpty()) runs.add(InlineRun.Plain(plain))
            }
            val tag = m.groupValues[1].lowercase()
            val text = stripTags(m.groupValues[2])
            if (text.isNotEmpty()) {
                if (tag == "code") runs.add(InlineRun.Code(text))
                else runs.add(InlineRun.Bold(text))
            }
            idx = m.range.last + 1
        }
        if (idx < raw.length) {
            val tail = stripTags(raw.substring(idx))
            if (tail.isNotEmpty()) runs.add(InlineRun.Plain(tail))
        }
        return runs
    }

    private fun stripTags(s: String): String {
        val noTags = s.replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("<[^>]+>"), "")
            .replace("\n", "<br/>")
        return Html.fromHtml(noTags, Html.FROM_HTML_MODE_LEGACY).toString()
    }
}
