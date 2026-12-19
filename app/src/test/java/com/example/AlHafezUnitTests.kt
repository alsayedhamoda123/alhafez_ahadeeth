package com.example

import com.example.domain.engine.ArabicSearchNormalizer
import com.example.domain.engine.DiacriticOffsetMapper
import com.example.domain.engine.IdListCodec
import com.example.domain.engine.MemorizationModes
import com.example.domain.engine.Sm2Scheduler
import com.example.domain.model.MemorizationState
import com.example.domain.model.ReviewQuality
import com.example.domain.model.UserProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AlHafezUnitTests {

    // ---------- ArabicSearchNormalizer ----------

    @Test
    fun normalizer_stripsDiacriticsAndUnifiesLetters() {
        val raw = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى"
        val norm = ArabicSearchNormalizer.normalize(raw)
        assertEquals("انما الاعمال بالنيات وانما لكل امري ما نوي", norm)
    }

    @Test
    fun normalizer_unifiesTaaMarbutaAndHamzaForms() {
        assertEquals("صلاه مومن سول", ArabicSearchNormalizer.normalize("صلاة مؤمن سؤل"))
        assertEquals("ابراهيم امه", ArabicSearchNormalizer.normalize("إبراهيم أمة"))
    }

    @Test
    fun buildFtsMatchQuery_usesPrefixAndOperatorAndCapsTokens() {
        assertEquals("انما* AND الاعمال*", ArabicSearchNormalizer.buildFtsMatchQuery("إنَّمَا الأَعْمَالُ"))
        assertNull(ArabicSearchNormalizer.buildFtsMatchQuery("   "))

        val manyWords = (1..20).joinToString(" ") { "كلمة$it" }
        val fts = ArabicSearchNormalizer.buildFtsMatchQuery(manyWords)
        assertNotNull(fts)
        val parts = fts!!.split(" AND ")
        assertEquals(ArabicSearchNormalizer.MAX_TOKENS, parts.size)
        assertTrue(parts.all { it.endsWith("*") })
    }

    @Test
    fun isDigitsQuery_parsesArabicIndicAndLatinDigits() {
        assertEquals(12, ArabicSearchNormalizer.isDigitsQuery("١٢"))
        assertEquals(7, ArabicSearchNormalizer.isDigitsQuery("۷"))
        assertEquals(42, ArabicSearchNormalizer.isDigitsQuery(" 42 "))
        assertNull(ArabicSearchNormalizer.isDigitsQuery("النيات"))
        assertNull(ArabicSearchNormalizer.isDigitsQuery("0"))
    }

    // ---------- DiacriticOffsetMapper ----------

    @Test
    fun diacriticMapper_preservesHighlightSpanWithoutDrift() {
        val vocalized = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى"
        val targetWord = "الأَعْمَالُ"
        val origStart = vocalized.indexOf(targetWord)
        val origEnd = origStart + targetWord.length

        val unvocalizedMap = DiacriticOffsetMapper.build(vocalized, showDiacritics = false)
        assertEquals("إنما الأعمال بالنيات، وإنما لكل امرئ ما نوى", unvocalizedMap.displayText)

        val dispRange = unvocalizedMap.mapOriginalSpanToDisplay(origStart, origEnd)
        assertNotNull(dispRange)
        val displayedSlice = unvocalizedMap.displayText.substring(dispRange!!.first, dispRange.last + 1)
        assertEquals("الأعمال", displayedSlice)

        // Round-trip back to original vocalized span
        val backRange = unvocalizedMap.mapDisplaySpanToOriginal(dispRange.first, dispRange.last + 1)
        assertNotNull(backRange)
        val roundTripped = vocalized.substring(backRange!!.first, backRange.last + 1)
        assertEquals(targetWord, roundTripped)
    }

    @Test
    fun diacriticMapper_tokenizeWordsTrimsPunctuation() {
        val text = "«إِنَّمَا الأَعْمَالُ»؛ بِالنِّيَّاتِ."
        val tokens = DiacriticOffsetMapper.tokenizeWords(text)
        assertEquals(listOf("إِنَّمَا", "الأَعْمَالُ", "بِالنِّيَّاتِ"), tokens.map { it.text })
        tokens.forEach { t ->
            assertEquals(t.text, text.substring(t.startOffset, t.endOffset))
        }
    }

    @Test
    fun diacriticMapper_resolveSafeSpanRelocatesSnippet() {
        val text = "الدين النصيحة قلنا لمن قال لله ولكتابه"
        val relocated = DiacriticOffsetMapper.resolveSafeSpan(text, 25, 32, "النصيحة")
        assertNotNull(relocated)
        assertEquals("النصيحة", text.substring(relocated!!.first, relocated.last + 1))
    }

    // ---------- Sm2Scheduler ----------

    @Test
    fun sm2_againResetsRepetitionsAndSchedulesTenMinutes() {
        val base = UserProgress(
            hadithId = 1L,
            state = MemorizationState.MEMORIZED,
            masteryLevel = 80,
            easeFactor = 2.5,
            intervalDays = 10,
            repetitions = 3,
            lapses = 0
        )
        val now = 1_000_000L
        val res = Sm2Scheduler.schedule(base, ReviewQuality.AGAIN, now)
        assertEquals(0, res.updatedProgress.repetitions)
        assertEquals(0, res.updatedProgress.intervalDays)
        assertEquals(1, res.updatedProgress.lapses)
        assertEquals(MemorizationState.REVIEWING, res.updatedProgress.state)
        assertEquals(now + Sm2Scheduler.TEN_MINUTES_MILLIS, res.updatedProgress.nextReviewDueAt)
        assertEquals("مراجعة بعد ١٠ دقائق", res.dueLabelAr)
    }

    @Test
    fun sm2_goodProgressionAndEaseFloor() {
        val start = UserProgress(hadithId = 2L)
        val r1 = Sm2Scheduler.schedule(start, ReviewQuality.GOOD, 0L)
        assertEquals(1, r1.updatedProgress.intervalDays)
        assertEquals(MemorizationState.LEARNING, r1.updatedProgress.state)

        val r2 = Sm2Scheduler.schedule(r1.updatedProgress, ReviewQuality.GOOD, 0L)
        assertEquals(4, r2.updatedProgress.intervalDays)
        assertEquals(MemorizationState.MEMORIZED, r2.updatedProgress.state)

        // Repeated AGAIN never drops easeFactor below 1.3
        var p = r2.updatedProgress
        repeat(15) {
            p = Sm2Scheduler.schedule(p, ReviewQuality.AGAIN, 0L).updatedProgress
        }
        assertTrue(p.easeFactor >= 1.3)
    }

    @Test
    fun sm2_isDueRespectsStateAndTimestamp() {
        val notStarted = UserProgress(hadithId = 1L, state = MemorizationState.NOT_STARTED, nextReviewDueAt = 100L)
        assertFalse(Sm2Scheduler.isDue(notStarted, 500L))

        val due = UserProgress(hadithId = 2L, state = MemorizationState.LEARNING, nextReviewDueAt = 500L)
        assertTrue(Sm2Scheduler.isDue(due, 500L))
        assertFalse(Sm2Scheduler.isDue(due, 499L))

        val deferred = due.copy(state = MemorizationState.DEFERRED)
        assertFalse(Sm2Scheduler.isDue(deferred, 999L))
    }

    // ---------- MemorizationModes ----------

    @Test
    fun clozeModes_hideMoreWordsAtHigherLevels() {
        val matn = "إنما الأعمال بالنيات وإنما لكل امرئ ما نوى فمن كانت هجرته إلى الله ورسوله"
        val l1 = MemorizationModes.buildClozeWords(matn, 1).count { it.isHidden }
        val l2 = MemorizationModes.buildClozeWords(matn, 2).count { it.isHidden }
        val l3 = MemorizationModes.buildClozeWords(matn, 3).count { it.isHidden }
        assertTrue("Expected l1($l1) > 0", l1 > 0)
        assertTrue("Expected l2($l2) >= l1($l1)", l2 >= l1)
        assertTrue("Expected l3($l3) > l2($l2)", l3 > l2)
    }

    @Test
    fun firstWordsHints_splitsArabicClauses() {
        val text = "إنما الأعمال بالنيات، وإنما لكل امرئ ما نوى، فمن كانت هجرته إلى الله ورسوله"
        val hints = MemorizationModes.buildFirstWordsHints(text, wordsPerClause = 2)
        assertEquals(3, hints.size)
        assertTrue(hints[0].startsWith("إنما الأعمال"))
        assertTrue(hints[1].startsWith("وإنما لكل"))
        assertTrue(hints[2].startsWith("فمن كانت"))
    }

    // ---------- IdListCodec ----------

    @Test
    fun idListCodec_roundTripsLongsAndWeekdays() {
        val ids = listOf(1L, 7L, 12L, 42L)
        assertEquals(ids, IdListCodec.decodeLongs(IdListCodec.encodeLongs(ids)))
        assertEquals(emptyList<Long>(), IdListCodec.decodeLongs(""))

        val days = setOf(1, 3, 5, 7)
        assertEquals(days, IdListCodec.decodeInts(IdListCodec.encodeInts(days)))
        assertEquals(setOf(1, 2, 3, 4, 5, 6, 7), IdListCodec.decodeInts(""))
    }
}
