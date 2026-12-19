package com.example.domain.engine

/**
 * Pure Kotlin safe codec for lists of IDs and weekday sets (avoids org.json JVM unit test stubs).
 */
object IdListCodec {

    fun encodeLongs(ids: List<Long>): String =
        ids.joinToString(",")

    fun decodeLongs(raw: String): List<Long> =
        if (raw.isBlank()) emptyList()
        else raw.split(',').mapNotNull { it.trim().toLongOrNull() }

    fun encodeInts(values: Set<Int>): String =
        values.sorted().joinToString(",")

    fun decodeInts(raw: String, fallback: Set<Int> = setOf(1, 2, 3, 4, 5, 6, 7)): Set<Int> =
        if (raw.isBlank()) fallback
        else raw.split(',').mapNotNull { it.trim().toIntOrNull() }.toSet().ifEmpty { fallback }
}
