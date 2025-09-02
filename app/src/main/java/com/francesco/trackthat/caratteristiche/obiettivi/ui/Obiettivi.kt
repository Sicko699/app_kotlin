package com.francesco.trackthat.caratteristiche.obiettivi.ui

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.francesco.trackthat.R
import com.francesco.trackthat.caratteristiche.autenticazione.data.viewModel.ViewModelUtente
import com.francesco.trackthat.caratteristiche.data.model.ObiettivoRisparmio
import com.francesco.trackthat.caratteristiche.obiettivi.data.viewModel.ViewModelObiettivi
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ObiettiviScreen(
    viewModelUtente: ViewModelUtente,
    viewModelObiettivi: ViewModelObiettivi
) {
    val userId = viewModelUtente.utenteCorrente?.uid ?: return
    val uiState by viewModelObiettivi.uiState.collectAsState()

    LaunchedEffect(userId) { viewModelObiettivi.caricaObiettivi(userId) }

    var mostraDialog by remember { mutableStateOf(false) }
    var obiettivoDaModificare by remember { mutableStateOf<ObiettivoRisparmio?>(null) }
    var obiettivoDaEliminare by remember { mutableStateOf<ObiettivoRisparmio?>(null) }

    Box(Modifier.fillMaxSize()) {
        if (uiState.isLoading) {
            CircularProgressIndicator(Modifier.align(Alignment.Center))
        } else if (uiState.error != null) {
            Text("${stringResource(R.string.error_prefix)} ${uiState.error}", modifier = Modifier.align(Alignment.Center))
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 80.dp)
            ) {
                items(uiState.obiettivi) { obiettivo ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text(obiettivo.nome, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${obiettivo.importoAttuale} / ${obiettivo.importoTarget}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text("${stringResource(R.string.due_date_prefix)} ${obiettivo.dataScadenza}", style = MaterialTheme.typography.bodySmall)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TextButton(onClick = { obiettivoDaModificare = obiettivo }) { Text(stringResource(R.string.edit)) }
                                TextButton(onClick = { obiettivoDaEliminare = obiettivo }) { Text(stringResource(R.string.delete)) }
                            }
                        }
                    }
                }
            }
            Button(
                onClick = { mostraDialog = true },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            ) { Text(stringResource(R.string.add_goal)) }
        }
    }

    if (mostraDialog) {
        NuovoObiettivoDialog(onConferma = { nome, target, scadenza ->
            val nuovo = ObiettivoRisparmio(nome = nome, importoTarget = target, dataScadenza = scadenza)
            viewModelObiettivi.aggiungiObiettivo(userId, nuovo)
            mostraDialog = false
        }, onAnnulla = { mostraDialog = false })
    }

    if (obiettivoDaModificare != null) {
        NuovoObiettivoDialog(
            prefillNome = obiettivoDaModificare!!.nome,
            prefillTarget = obiettivoDaModificare!!.importoTarget.toString(),
            prefillScadenza = obiettivoDaModificare!!.dataScadenza,
            onConferma = { nome, target, scadenza ->
                val aggiornato = obiettivoDaModificare!!.copy(nome = nome, importoTarget = target, dataScadenza = scadenza)
                viewModelObiettivi.aggiornaObiettivo(userId, aggiornato)
                obiettivoDaModificare = null
            },
            onAnnulla = { obiettivoDaModificare = null }
        )
    }

    if (obiettivoDaEliminare != null) {
        AlertDialog(
            onDismissRequest = { obiettivoDaEliminare = null },
            confirmButton = {
                TextButton(onClick = {
                    viewModelObiettivi.eliminaObiettivo(userId, obiettivoDaEliminare!!.id)
                    obiettivoDaEliminare = null
                }) { Text(stringResource(R.string.delete)) }
            },
            dismissButton = { TextButton(onClick = { obiettivoDaEliminare = null }) { Text(stringResource(R.string.cancel)) } },
            title = { Text(stringResource(R.string.delete_goal_title)) },
            text = { Text(stringResource(R.string.delete_goal_message_format).format(obiettivoDaEliminare!!.nome)) }
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NuovoObiettivoDialog(
    prefillNome: String = "",
    prefillTarget: String = "",
    prefillScadenza: String = "",
    onConferma: (String, Double, String) -> Unit,
    onAnnulla: () -> Unit
) {
    val context = LocalContext.current
    var nome by remember { mutableStateOf(prefillNome) }
    var target by remember { mutableStateOf(prefillTarget) }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.getDefault()) }
    var scadenza by remember { 
        val dateStr = prefillScadenza
        mutableStateOf(
            if (dateStr.isNotBlank()) {
                try { LocalDate.parse(dateStr, dateFormatter) }
                catch (e: Exception) { LocalDate.now().plusMonths(1) }
            } else LocalDate.now().plusMonths(1)
        )
    }
    var mostraDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = scadenza.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    )
    var errore by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onAnnulla,
        confirmButton = {
            TextButton(onClick = {
                errore = null
                val targetNum = target.replace(",", ".").toDoubleOrNull()
                when {
                    nome.isBlank() -> errore = context.getString(R.string.enter_name_error)
                    targetNum == null -> errore = context.getString(R.string.invalid_amount_error)
                    else -> onConferma(nome, targetNum, scadenza.format(dateFormatter))
                }
            }) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onAnnulla) { Text(stringResource(R.string.cancel)) } },
        title = { Text(if (prefillNome.isBlank()) stringResource(R.string.new_goal) else stringResource(R.string.edit_goal)) },
        text = {
            Column {
                OutlinedTextField(
                    value = nome,
                    onValueChange = { nome = it },
                    label = { Text(stringResource(R.string.name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = target,
                    onValueChange = { target = it },
                    label = { Text(stringResource(R.string.amount)) },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                // Campo data scadenza
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            stringResource(R.string.expiry_date_format),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            scadenza.format(dateFormatter),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    TextButton(onClick = { mostraDatePicker = true }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.DateRange,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.change))
                        }
                    }
                }
                if (errore != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(errore!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    )
    
    // Date picker dialog
    if (mostraDatePicker) {
        DatePickerDialog(
            onDismissRequest = { mostraDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        scadenza = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
                    }
                    mostraDatePicker = false
                }) { Text(stringResource(R.string.confirm)) }
            },
            dismissButton = { TextButton(onClick = { mostraDatePicker = false }) { Text(stringResource(R.string.cancel)) } }
        ) { DatePicker(state = datePickerState) }
    }
}

