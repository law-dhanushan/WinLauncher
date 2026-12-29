package com.metrorust.launcher.ui

import androidx.compose.ui.graphics.Color

fun parseHexColor(hex: String, fallback: Color = Color(0xFF0078D7)): Color {
    return try {
        val clean = hex.removePrefix("#")
        val parsed = clean.toLong(16)
        when (clean.length) {
            6 -> Color(parsed or 0xFF000000L)
            8 -> Color(parsed)
            else -> fallback
        }
    } catch (_: Exception) {
        fallback
    }
}
