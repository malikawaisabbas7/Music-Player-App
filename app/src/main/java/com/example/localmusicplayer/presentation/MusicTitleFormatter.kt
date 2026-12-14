package com.example.localmusicplayer.presentation

object MusicTitleFormatter {

    fun format(title: String): String {
        val cleaned = title
            .replace(Regex("[_]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

        return cleaned.ifBlank {
            "Unknown Title"
        }
    }
}
