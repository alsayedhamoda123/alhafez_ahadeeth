package com.example.domain.engine

/**
 * Deterministic bidirectional offset mapper between vocalized `textDisplay` and
 * unvocalized display text. Guarantees highlights, notes, and user vocabulary stay
 * accurately anchored when toggling Arabic diacritics.
 */
data class DiacriticTextMap(
    val originalText: String,
    val displayText: String,
    val showDiacritics: Boolean,
    /** Length = originalText.length + 1. Maps original index -> display index. */
    val originalToDisplay: IntArray,
    /** Length = displayText.length + 1. Maps display index -> original start index. */
    val displayToOriginal: IntArray
) {
    fun mapOriginalSpanToDisplay(start: Int, end: Int): IntRange? {
        val clampedStart = start.coerceIn(0, originalText.length)
        val clampedEnd = end.coerceIn(0, originalText.length)
        if (clampedEnd <= clampedStart) return null
        val dStart = originalToDisplay[clampedStart]
        val dEnd = originalToDisplay[clampedEnd]
        if (dEnd <= dStart) return null
        return dStart until dEnd
    }

    fun mapDisplaySpanToOriginal(start: Int, end: Int): IntRange? {
        val clampedStart = start.coerceIn(0, displayText.length)
        val clampedEnd = end.coerceIn(0, displayText.length)
        if (clampedEnd <= clampedStart) return null
        val oStart = displayToOriginal[clampedStart]
        // Extend end past any trailing diacritics that belong to the final selected base char
        var oEnd = displayToOriginal[clampedEnd]
        if (!showDiacritics && clampedEnd == displayText.length) {
            oEnd = originalText.length
        } else if (!showDiacritics) {
            while (oEnd > oStart && oEnd < originalText.length && DiacriticOffsetMapper.isDiacritic(originalText[oEnd])) {
                // Keep trailing diacritics attached to the previous letter
                oEnd++
            }
            // Wait: displayToOriginal[clampedEnd] points to start of NEXT base char,
            // so trim trailing diacritics of next char only if needed
            val exactPrevEnd = if (clampedEnd > 0) displayToOriginal[clampedEnd - 1] else 0
            if (oEnd < exactPrevEnd) oEnd = exactPrevEnd
        }
        return oStart.coerceIn(0, originalText.length) until oEnd.coerceIn(oStart, originalText.length)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DiacriticTextMap) return false
        return originalText == other.originalText &&
            displayText == other.displayText &&
            showDiacritics == other.showDiacritics &&
            originalToDisplay.contentEquals(other.originalToDisplay) &&
            displayToOriginal.contentEquals(other.displayToOriginal)
    }

    override fun hashCode(): Int {
        var result = originalText.hashCode()
        result = 31 * result + displayText.hashCode()
        result = 31 * result + showDiacritics.hashCode()
        result = 31 * result + originalToDisplay.contentHashCode()
        result = 31 * result + displayToOriginal.contentHashCode()
        return result
    }
}

object DiacriticOffsetMapper {

    fun isDiacritic(ch: Char): Boolean {
        val code = ch.code
        return (code in 0x0610..0x061A) ||
            (code in 0x064B..0x065F) ||
            code == 0x0670 ||
            (code in 0x06D6..0x06ED) ||
            code == 0x0640 // tatweel
    }

    fun stripDiacritics(text: String): String =
        buildString(text.length) {
            for (ch in text) {
                if (!isDiacritic(ch)) append(ch)
            }
        }

    fun build(originalText: String, showDiacritics: Boolean): DiacriticTextMap {
        val origLen = originalText.length
        if (showDiacritics) {
            val identity = IntArray(origLen + 1) { it }
            return DiacriticTextMap(
                originalText = originalText,
                displayText = originalText,
                showDiacritics = true,
                originalToDisplay = identity,
                displayToOriginal = identity
            )
        }

        val sb = StringBuilder(origLen)
        val origToDisp = IntArray(origLen + 1)
        val dispToOrigList = ArrayList<Int>(origLen + 1)

        var dIdx = 0
        for (oIdx in 0 until origLen) {
            origToDisp[oIdx] = dIdx
            val ch = originalText[oIdx]
            if (!isDiacritic(ch)) {
                dispToOrigList.add(oIdx)
                sb.append(ch)
                dIdx++
            }
        }
        origToDisp[origLen] = dIdx
        dispToOrigList.add(origLen)

        return DiacriticTextMap(
            originalText = originalText,
            displayText = sb.toString(),
            showDiacritics = false,
            originalToDisplay = origToDisp,
            displayToOriginal = dispToOrigList.toIntArray()
        )
    }

    /**
     * Resolves word tokens (preserving punctuation trimming) with ORIGINAL offsets so
     * tapping any word always returns clean original-string offsets.
     */
    data class WordToken(
        val text: String,
        val startOffset: Int,
        val endOffset: Int
    )

    private val punctuationTrim = setOf('«', '»', '"', '\'', '،', '؛', ':', '.', '!', '؟', '(', ')', '[', ']', '-', '–', '—')

    fun tokenizeWords(originalText: String): List<WordToken> {
        val result = ArrayList<WordToken>()
        var i = 0
        val n = originalText.length
        while (i < n) {
            while (i < n && originalText[i].isWhitespace()) i++
            if (i >= n) break
            var start = i
            while (i < n && !originalText[i].isWhitespace()) i++
            var end = i
            while (start < end && originalText[start] in punctuationTrim) start++
            while (end > start && originalText[end - 1] in punctuationTrim) end--
            if (end > start) {
                result.add(WordToken(originalText.substring(start, end), start, end))
            }
        }
        return result
    }

    /**
     * Verifies snippet against original text; if text changed slightly, tries to relocate
     * the first exact match cleanly instead of highlighting the wrong word.
     */
    fun resolveSafeSpan(
        originalText: String,
        startOffset: Int,
        endOffset: Int,
        snippet: String?
    ): IntRange? {
        if (startOffset in 0..originalText.length &&
            endOffset in (startOffset + 1)..originalText.length
        ) {
            val slice = originalText.substring(startOffset, endOffset)
            if (snippet.isNullOrBlank() || slice == snippet || stripDiacritics(slice) == stripDiacritics(snippet)) {
                return startOffset until endOffset
            }
        }
        if (!snippet.isNullOrBlank()) {
            val idx = originalText.indexOf(snippet)
            if (idx >= 0) return idx until (idx + snippet.length)
        }
        return null
    }
}
