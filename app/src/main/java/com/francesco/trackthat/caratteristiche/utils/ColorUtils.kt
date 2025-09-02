package com.francesco.trackthat.caratteristiche.utils

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

/**
 * Converte un Color Compose in una stringa esadecimale
 * @param color Il colore da convertire
 * @return La rappresentazione esadecimale del colore (es. "#FF5722")
 */
fun colorToHex(color: Color): String = "#%06X".format(0xFFFFFF and color.toArgb())

/**
 * Converte una stringa esadecimale in un Color Compose
 * @param hex La stringa esadecimale del colore (es. "#FF5722")
 * @return Il colore corrispondente o Color.Unspecified se la conversione fallisce
 */
fun hexToColor(hex: String): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (_: Exception) {
    Color.Unspecified
}
