package com.francesco.trackthat.caratteristiche.common.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.lazy.grid.items
import com.francesco.trackthat.R

/**
 * Lista predefinita di colori disponibili per la selezione
 */
val colorList = listOf(
    Color(0xFFE53E3E), // Rosso vibrante
    Color(0xFFFF6B6B), // Rosa-rosso vivace
    Color(0xFFFF9500), // Arancione brillante
    Color(0xFFFFD60A), // Giallo vivace
    Color(0xFF30D158), // Verde lime
    Color(0xFF00C896), // Verde turchese
    Color(0xFF007AFF), // Blu elettrico
    Color(0xFF5856D6), // Viola intenso
    Color(0xFFAF52DE), // Magenta vibrante
    Color(0xFFFF2D92), // Rosa shocking
    Color(0xFF00D7FF), // Ciano brillante
    Color(0xFF66CC99), // Verde menta
    Color(0xFFFF6B35), // Arancione corallo
    Color(0xFFFF3366), // Rosa elettrico
    Color(0xFF8B5CF6), // Viola lavanda
    Color(0xFFEF4444)  // Rosso cremisi
)

/**
 * Dialog per la selezione di colori predefiniti
 * @param onPick Callback chiamata quando un colore viene selezionato
 * @param onDismiss Callback chiamata quando il dialog viene chiuso
 */
@Composable
fun ColorPickerDialog(
    onPick: (Color) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.choose_color)) },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.height(200.dp)
            ) {
                items(colorList.size) { i ->
                    IconButton(
                        modifier = Modifier.height(56.dp),
                        onClick = { onPick(colorList[i]) }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(colorList[i], shape = CircleShape)
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } }
    )
}
