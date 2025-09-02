package com.francesco.trackthat.caratteristiche.common.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

/**
 * Campo di input personalizzato con supporto per modalità cliccabile o editabile
 * @param label Etichetta da mostrare sopra il campo
 * @param value Valore corrente del campo
 * @param onClick Callback per gestire il click (modalità sola lettura)
 * @param onValueChange Callback per gestire i cambiamenti del testo (modalità editabile)
 * @param keyboardType Tipo di tastiera da mostrare
 * @param modifier Modifier per personalizzare l'aspetto
 * @param placeholder Testo placeholder quando il valore è vuoto
 */
@Composable
fun CampoInput(
    label: String,
    value: String,
    onClick: (() -> Unit)? = null,
    onValueChange: ((String) -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    modifier: Modifier = Modifier,
    placeholder: String = ""
) {
    val shape = MaterialTheme.shapes.medium
    val border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .border(border, shape)
            .then(
                if (onClick != null) Modifier.clickable { onClick() } else Modifier
            )
            .padding(20.dp, 14.dp)
    ) {
        Column {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(2.dp))
            if (onValueChange == null) {
                Text(
                    value.ifBlank { placeholder },
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (value.isNotBlank()) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.outline
                )
            } else {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = keyboardType),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    decorationBox = { innerTextField ->
                        Box(Modifier.fillMaxWidth()) {
                            if (value.isBlank() && placeholder.isNotBlank()) {
                                Text(
                                    placeholder,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                            innerTextField()
                        }
                    }
                )
            }
        }
    }
}