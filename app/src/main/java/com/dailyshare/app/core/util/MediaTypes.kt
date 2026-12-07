package com.dailyshare.app.core.util

/** Infers a media kind from the file extension when the API omits `media_type`. */
fun guessMediaType(url: String?, fallback: String): String {
    val path = url?.substringBefore('?')?.lowercase() ?: return fallback
    return when {
        listOf(".jpg", ".jpeg", ".png", ".webp", ".heic", ".gif").any(path::endsWith) -> "photo"
        listOf(".m4a", ".mp3", ".aac", ".wav", ".ogg", ".3gp", ".amr", ".opus").any(path::endsWith) -> "audio"
        else -> fallback
    }
}
