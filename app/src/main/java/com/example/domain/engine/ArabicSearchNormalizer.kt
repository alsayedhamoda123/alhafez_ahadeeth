package com.example.domain.engine

/**
 * Pure Kotlin Arabic search normalizer and safe FTS4 MATCH query builder.
 * Never mutates display text (`textDisplay`); operates strictly on queries and indexed copies.
 */
object ArabicSearchNormalizer {

    const val MAX_TOKENS = 12
    const val MAX_CODE_POINTS = 128
    const val MAX_RESULTS = 100

    private val bidiRegex = Regex("[\\u200E\\u200F\\u202A-\\u202E\\u2066-\\u2069]")
    private val diacriticsRegex = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")
    private val nonWordRegex = Regex("[^\\p{L}\\p{N}\\s]")
    private val whitespaceRegex = Regex("\\s+")

    fun normalize(input: String): String {
        if (input.isBlank()) return ""
        val capped = capCodePoints(input, MAX_CODE_POINTS)
        return capped
            .replace(bidiRegex, "")
            .replace(diacriticsRegex, "")
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ٱ', 'ا')
            .replace('ى', 'ي')
            .replace('ة', 'ه')
            .replace('ؤ', 'و')
            .replace('ئ', 'ي')
            .replace(nonWordRegex, " ")
            .replace(whitespaceRegex, " ")
            .trim()
    }

    /**
     * Builds an FTS4 prefix + AND match expression safely escaped.
     * Example: "إنما الأعمال" -> "انما* AND الاعمال*"
     */
    fun buildFtsMatchQuery(rawQuery: String): String? {
        val normalized = normalize(rawQuery)
        if (normalized.isEmpty()) return null
        val tokens = normalized
            .split(' ')
            .filter { it.isNotBlank() }
            .distinct()
            .take(MAX_TOKENS)
        if (tokens.isEmpty()) return null
        return tokens.joinToString(" AND ") { token ->
            val safe = token.replace("\"", "").replace("*", "")
            "$safe*"
        }
    }

    fun isDigitsQuery(rawQuery: String): Int? {
        val trimmed = rawQuery.trim().map { ch ->
            when (ch) {
                in '٠'..'٩' -> ('0'.code + (ch.code - '٠'.code)).toChar()
                in '۰'..'۹' -> ('0'.code + (ch.code - '۰'.code)).toChar()
                else -> ch
            }
        }.joinToString("")
        return trimmed.toIntOrNull()?.takeIf { it > 0 }
    }

    private fun capCodePoints(text: String, maxCodePoints: Int): String {
        val count = text.codePointCount(0, text.length)
        if (count <= maxCodePoints) return text
        val endIndex = text.offsetByCodePoints(0, maxCodePoints)
        return text.substring(0, endIndex)
    }
}
