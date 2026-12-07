package com.example

import com.example.data.local.ItemStatEntity
import com.example.domain.JapaneseTextUtils
import com.example.domain.SrsQuizEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun romajiAndNormalizerWork() {
        assertEquals("nihongo", JapaneseTextUtils.romaji("にほんご"))
        assertEquals("benkyo", JapaneseTextUtils.romNorm("benkyō"))
        assertEquals("benkyo", JapaneseTextUtils.romNorm("benkyou"))
    }

    @Test
    fun srsUpdatesEaseAndInterval() {
        val first = SrsQuizEngine.updateStat(null, "w:猫", true, "2026-12-07")
        assertEquals(1, first.attempts)
        assertEquals(1, first.correct)
        assertEquals(1, first.intervalDays)

        val second = SrsQuizEngine.updateStat(first, "w:猫", true, "2026-12-07")
        assertEquals(3, second.intervalDays)

        val missed = SrsQuizEngine.updateStat(second, "w:猫", false, "2026-12-07")
        assertEquals(0, missed.intervalDays)
        assertEquals(0, missed.streak)
        assertTrue(SrsQuizEngine.weightOf(missed) > SrsQuizEngine.weightOf(second))
    }
}
