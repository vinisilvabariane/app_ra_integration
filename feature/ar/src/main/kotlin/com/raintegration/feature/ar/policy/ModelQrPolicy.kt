package com.raintegration.feature.ar.policy

object ModelQrPolicy {
    const val PREFIX = "raintegration:"

    fun idFrom(raw: String): String {
        val text = raw.trim().lowercase()
        return if (text.startsWith(PREFIX)) text.removePrefix(PREFIX) else text
    }
}
