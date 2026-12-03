package com.vladusecho.editorialapp

import com.vladusecho.editorialapp.core.common.ReadingMetrics
import org.junit.Assert.assertEquals
import org.junit.Test

class ReadingMetricsTest {

    @Test
    fun `wordCount handles blank and multi-whitespace strings`() {
        assertEquals(0, ReadingMetrics.wordCount("   \n\t "))
        assertEquals(4, ReadingMetrics.wordCount("Привет  мир\nиз   Compose"))
    }

    @Test
    fun `readingMinutes returns at least 1 minute and scales by 200 wpm`() {
        assertEquals(1, ReadingMetrics.readingMinutes("Короткий текст"))
        val words450 = (1..450).joinToString(" ") { "слово" }
        assertEquals(3, ReadingMetrics.readingMinutes(words450))
    }

    @Test
    fun `formatWordCount uses Russian pluralization`() {
        assertEquals("1 слово", ReadingMetrics.formatWordCount(1))
        assertEquals("2 слова", ReadingMetrics.formatWordCount(2))
        assertEquals("5 слов", ReadingMetrics.formatWordCount(5))
        assertEquals("21 слово", ReadingMetrics.formatWordCount(21))
        assertEquals("1 840 слов", ReadingMetrics.formatWordCount(1840))
    }

    @Test
    fun `extractExcerpt strips markdown syntax`() {
        val md = "## Заголовок\n\n> Цитата с **жирным** текстом и `кодом`."
        val excerpt = ReadingMetrics.extractExcerpt(md, 100)
        assertEquals("Заголовок Цитата с жирным текстом и кодом.", excerpt)
    }
}
