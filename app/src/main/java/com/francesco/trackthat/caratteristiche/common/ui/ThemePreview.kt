package com.francesco.trackthat.caratteristiche.common.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.francesco.trackthat.ui.theme.TrackThatTheme

/**
 * Componente di utilità per visualizzare i colori del tema corrente
 * Utile per verificare contrasti e leggibilità in dark/light mode
 */
@Composable
fun ThemeColorPreview() {
    val colors = listOf(
        "Primary" to MaterialTheme.colorScheme.primary,
        "OnPrimary" to MaterialTheme.colorScheme.onPrimary,
        "PrimaryContainer" to MaterialTheme.colorScheme.primaryContainer,
        "OnPrimaryContainer" to MaterialTheme.colorScheme.onPrimaryContainer,
        "Secondary" to MaterialTheme.colorScheme.secondary,
        "OnSecondary" to MaterialTheme.colorScheme.onSecondary,
        "SecondaryContainer" to MaterialTheme.colorScheme.secondaryContainer,
        "OnSecondaryContainer" to MaterialTheme.colorScheme.onSecondaryContainer,
        "Tertiary" to MaterialTheme.colorScheme.tertiary,
        "OnTertiary" to MaterialTheme.colorScheme.onTertiary,
        "Background" to MaterialTheme.colorScheme.background,
        "OnBackground" to MaterialTheme.colorScheme.onBackground,
        "Surface" to MaterialTheme.colorScheme.surface,
        "OnSurface" to MaterialTheme.colorScheme.onSurface,
        "SurfaceVariant" to MaterialTheme.colorScheme.surfaceVariant,
        "OnSurfaceVariant" to MaterialTheme.colorScheme.onSurfaceVariant,
        "SurfaceContainer" to MaterialTheme.colorScheme.surfaceContainer,
        "Error" to MaterialTheme.colorScheme.error,
        "OnError" to MaterialTheme.colorScheme.onError,
        "ErrorContainer" to MaterialTheme.colorScheme.errorContainer,
        "OnErrorContainer" to MaterialTheme.colorScheme.onErrorContainer,
        "Outline" to MaterialTheme.colorScheme.outline
    )
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(colors) { (name, color) ->
            ColorSampleCard(name = name, color = color)
        }
    }
}

/**
 * Card che visualizza un campione di colore con il nome e il valore esadecimale
 * @param name Nome del colore
 * @param color Colore da visualizzare
 */
@Composable
private fun ColorSampleCard(name: String, color: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = color),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium
                ),
                color = getContrastColor(color)
            )
            Text(
                text = colorToHex(color),
                style = MaterialTheme.typography.bodySmall,
                color = getContrastColor(color).copy(alpha = 0.7f)
            )
        }
    }
}

/**
 * Calcola il colore del testo ottimale per garantire il contrasto con lo sfondo
 * @param backgroundColor Colore di sfondo
 * @return Colore bianco o nero per massimizzare il contrasto
 */
private fun getContrastColor(backgroundColor: Color): Color {
    // Calcola la luminanza per determinare se usare testo bianco o nero
    val luminance = 0.299 * backgroundColor.red + 0.587 * backgroundColor.green + 0.114 * backgroundColor.blue
    return if (luminance > 0.5f) Color.Black else Color.White
}

/**
 * Converte un colore Compose nel formato esadecimale
 * @param color Colore da convertire
 * @return Stringa esadecimale del colore (es. #FF5733)
 */
private fun colorToHex(color: Color): String {
    return "#%06X".format(0xFFFFFF and color.value.toInt())
}

@Preview(showBackground = true, name = "Light Theme Colors")
@Composable
private fun ThemeColorPreviewLight() {
    TrackThatTheme(darkTheme = false) {
        ThemeColorPreview()
    }
}

@Preview(showBackground = true, name = "Dark Theme Colors")
@Composable
private fun ThemeColorPreviewDark() {
    TrackThatTheme(darkTheme = true) {
        ThemeColorPreview()
    }
}