package com.example.domain.engine

/**
 * Generates active-recall training prompts for the 2 assisted memorization modes:
 * 1. Cloze (gradual word hiding / fill-in-the-blank)
 * 2. First-words hint per clause/sentence
 */
object MemorizationModes {

    data class ClozeWord(
        val index: Int,
        val text: String,
        val isHidden: Boolean
    )

    /**
     * Hides a deterministic subset of words based on `hideLevel` (1 = light ~30%, 2 = medium ~50%, 3 = heavy ~75%).
     * Keeps very short particles occasionally visible at level 1 so recitation stays encouraging.
     */
    fun buildClozeWords(text: String, hideLevel: Int): List<ClozeWord> {
        val rawWords = text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (rawWords.isEmpty()) return emptyList()
        val clamped = hideLevel.coerceIn(1, 3)
        return rawWords.mapIndexed { idx, word ->
            val hidden = when (clamped) {
                1 -> idx % 3 == 2 && idx != 0
                2 -> idx % 2 == 1
                else -> idx % 4 != 0
            }
            ClozeWord(index = idx, text = word, isHidden = hidden)
        }
    }

    /**
     * Breaks the hadith into natural Arabic clauses and reveals only the first `wordsPerClause` words
     * of each clause as a recitation cue.
     */
    fun buildFirstWordsHints(text: String, wordsPerClause: Int = 2): List<String> {
        val clauses = text
            .split(Regex("[،؛:.!؟\\n]+"))
            .map { it.trim() }
            .filter { it.length >= 4 }
        if (clauses.isEmpty()) {
            val words = text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            return listOf(words.take(wordsPerClause).joinToString(" ") + " ...")
        }
        return clauses.map { clause ->
            val words = clause.split(Regex("\\s+")).filter { it.isNotEmpty() }
            if (words.size <= wordsPerClause) {
                words.joinToString(" ")
            } else {
                words.take(wordsPerClause).joinToString(" ") + " ......"
            }
        }
    }
}
