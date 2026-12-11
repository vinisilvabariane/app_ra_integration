package com.raintegration.core.data.mapper

object StarsMapper {
    fun encode(stars: Map<String, Int>): String =
        stars.entries.sortedBy { it.key }.joinToString(";") { "${it.key}=${it.value}" }

    fun decode(text: String): Map<String, Int> =
        text.split(';')
            .mapNotNull { entry ->
                val key = entry.substringBefore('=', "").trim()
                val value = entry.substringAfter('=', "").trim().toIntOrNull()
                if (key.isEmpty() || value == null) null else key to value
            }
            .toMap()
}
