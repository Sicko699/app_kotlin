package com.francesco.trackthat.caratteristiche.common.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Componente radio button personalizzato per la selezione dei tipi di transazione
 * @param options Lista delle opzioni disponibili
 * @param selectedOption Opzione attualmente selezionata
 * @param onSelect Callback invocato quando viene selezionata un'opzione
 * @param colors Lista dei colori corrispondenti a ciascuna opzione
 * @param modifier Modificatore per personalizzare l'aspetto del componente
 */
@Composable
fun RadioButtonTrans(
    options: List<String>,
    selectedOption: String,
    onSelect: (String) -> Unit,
    colors: List<androidx.compose.ui.graphics.Color>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEachIndexed { idx, option ->
            val selected = selectedOption == option
            OutlinedButton(
                onClick = { onSelect(option) },
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (selected) colors[idx] else MaterialTheme.colorScheme.surface,
                    contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                ),
                border = if (selected)
                    BorderStroke(2.dp, colors[idx])
                else
                    BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.weight(1f)
            ) {
                Text(option)
            }
        }
    }
}