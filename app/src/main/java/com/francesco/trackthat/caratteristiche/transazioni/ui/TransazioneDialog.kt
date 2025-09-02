package com.francesco.trackthat.caratteristiche.transazioni.ui

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.francesco.trackthat.R
import com.francesco.trackthat.caratteristiche.data.model.Categoria
import com.francesco.trackthat.caratteristiche.data.model.Conto
import com.francesco.trackthat.caratteristiche.data.model.Sottocategoria
import com.francesco.trackthat.caratteristiche.data.model.Transazione
import com.francesco.trackthat.caratteristiche.common.ui.components.RadioButtonTrans
import com.francesco.trackthat.caratteristiche.common.ui.CampoInput
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Dialog per la creazione e modifica di una transazione
 * @param transazione La transazione da modificare o una transazione vuota per la creazione
 * @param conti Lista dei conti disponibili per la transazione
 * @param categorie Lista delle categorie disponibili per la transazione
 * @param onConferma Callback chiamata quando l'utente conferma la transazione
 * @param onAnnulla Callback chiamata quando l'utente annulla l'operazione
 */
@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TransazioneDialog(
    transazione: Transazione,
    conti: List<Conto>,
    categorie: List<Categoria>,
    onConferma: (Transazione) -> Unit,
    onAnnulla: () -> Unit
) {
    val context = LocalContext.current
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.getDefault()) }
    var data by remember { mutableStateOf(LocalDate.parse(transazione.data)) }
    var mostraDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = data.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    )
    var tipo by remember { mutableStateOf(transazione.tipo.ifBlank { if (transazione.importo < 0) context.getString(R.string.transaction_type_expense) else context.getString(R.string.transaction_type_income) }) }
    var nome by remember { mutableStateOf(transazione.nome) }
    var contoId by remember { mutableStateOf(transazione.contoId) }
    var contoDestId by remember { mutableStateOf(transazione.contoDestId.ifBlank { null }) }
    var categoriaId by remember { mutableStateOf(transazione.categoriaId) }
    var sottocategoriaId by remember { mutableStateOf(transazione.sottocategoriaId.ifBlank { null }) }
    var importo by remember { mutableStateOf(kotlin.math.abs(transazione.importo).toString()) }
    var note by remember { mutableStateOf(transazione.note) }

    var expandedConto by remember { mutableStateOf(false) }
    var expandedContoDest by remember { mutableStateOf(false) }
    var expandedCat by remember { mutableStateOf(false) }
    var expandedSubCat by remember { mutableStateOf(false) }

    var campoContoWidth by remember { mutableStateOf(0) }
    var campoContoDestWidth by remember { mutableStateOf(0) }
    var campoCategoriaWidth by remember { mutableStateOf(0) }
    var campoSottocategoriaWidth by remember { mutableStateOf(0) }
    val density = LocalDensity.current

    Dialog(
        onDismissRequest = onAnnulla,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (transazione.id.isEmpty()) stringResource(R.string.new_transaction) else stringResource(R.string.edit_transaction),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Content in scrollable column
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 500.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Data Section
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.DateRange,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    stringResource(R.string.date),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                                Text(
                                    dateFormatter.format(data),
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            TextButton(onClick = { mostraDatePicker = true }) {
                                Text(
                                    stringResource(R.string.change),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                        }
                    }
                    
                    // Tipo transazione con design migliorato
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                stringResource(R.string.transaction_type),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            RadioButtonTrans(
                                options = listOf(stringResource(R.string.income), stringResource(R.string.expense), stringResource(R.string.transfer)),
                                selectedOption = tipo,
                                onSelect = { tipo = it },
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.error,
                                    MaterialTheme.colorScheme.tertiary
                                )
                            )
                        }
                    }
                    // Nome e Importo in una card
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                stringResource(R.string.transaction_details),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                            CampoInput(
                                label = stringResource(R.string.transaction_name),
                                value = nome,
                                onValueChange = { nome = it },
                                placeholder = stringResource(R.string.enter_name)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CampoInput(
                                    label = stringResource(R.string.amount_euro),
                                    value = importo,
                                    onValueChange = { importo = it },
                                    keyboardType = KeyboardType.Number,
                                    placeholder = stringResource(R.string.default_amount),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                    // Conti section
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                if (tipo == stringResource(R.string.transfer)) stringResource(R.string.accounts) else stringResource(R.string.account),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                            
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .wrapContentSize(Alignment.TopStart)
                            ) {
                                CampoInput(
                                    label = if (tipo == stringResource(R.string.transfer)) stringResource(R.string.source_account) else stringResource(R.string.account),
                                    value = conti.firstOrNull { it.id == contoId }?.let { "${it.nome} (€${String.format("%.2f", it.saldo)})" } ?: "",
                                    onClick = { expandedConto = true },
                                    placeholder = stringResource(R.string.select_account),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onGloballyPositioned { campoContoWidth = it.size.width }
                                )
                                DropdownMenu(
                                    expanded = expandedConto,
                                    onDismissRequest = { expandedConto = false },
                                    modifier = Modifier.width(with(density) { (campoContoWidth / density.density).dp })
                                ) {
                                    conti.forEach { conto ->
                                        DropdownMenuItem(
                                            text = { 
                                                Column {
                                                    Text(
                                                        conto.nome,
                                                        style = MaterialTheme.typography.bodyMedium
                                                    )
                                                    Text(
                                                        "€${String.format("%.2f", conto.saldo)}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = if (conto.saldo >= 0) 
                                                            MaterialTheme.colorScheme.primary 
                                                        else 
                                                            MaterialTheme.colorScheme.error
                                                    )
                                                }
                                            },
                                            onClick = {
                                                contoId = conto.id
                                                expandedConto = false
                                            }
                                        )
                                    }
                                }
                            }
                            
                            if (tipo == stringResource(R.string.transfer)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .wrapContentSize(Alignment.TopStart)
                                ) {
                                    CampoInput(
                                        label = stringResource(R.string.destination_account),
                                        value = conti.firstOrNull { it.id == contoDestId }?.let { "${it.nome} (€${String.format("%.2f", it.saldo)})" } ?: "",
                                        onClick = { expandedContoDest = true },
                                        placeholder = stringResource(R.string.select_account),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .onGloballyPositioned { campoContoDestWidth = it.size.width }
                                    )
                                    DropdownMenu(
                                        expanded = expandedContoDest,
                                        onDismissRequest = { expandedContoDest = false },
                                        modifier = Modifier.width(with(density) { (campoContoDestWidth / density.density).dp })
                                    ) {
                                        conti.forEach { conto ->
                                            DropdownMenuItem(
                                                text = { 
                                                    Column {
                                                        Text(
                                                            conto.nome,
                                                            style = MaterialTheme.typography.bodyMedium
                                                        )
                                                        Text(
                                                            "€${String.format("%.2f", conto.saldo)}",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = if (conto.saldo >= 0) 
                                                                MaterialTheme.colorScheme.primary 
                                                            else 
                                                                MaterialTheme.colorScheme.error
                                                        )
                                                    }
                                                },
                                                onClick = {
                                                    contoDestId = conto.id
                                                    expandedContoDest = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    // Categorie section (solo se non è trasferimento)
                    if (tipo != stringResource(R.string.transfer)) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text(
                                    stringResource(R.string.category),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                                
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .wrapContentSize(Alignment.TopStart)
                                ) {
                                    CampoInput(
                                        label = stringResource(R.string.category),
                                        value = categorie.firstOrNull { it.id == categoriaId }?.nome ?: "",
                                        onClick = { expandedCat = true },
                                        placeholder = stringResource(R.string.select_category),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .onGloballyPositioned { campoCategoriaWidth = it.size.width }
                                    )
                                    DropdownMenu(
                                        expanded = expandedCat,
                                        onDismissRequest = { expandedCat = false },
                                        modifier = Modifier.width(with(density) { (campoCategoriaWidth / density.density).dp })
                                    ) {
                                        categorie.forEach { cat ->
                                            DropdownMenuItem(
                                                text = { Text(cat.nome) },
                                                onClick = {
                                                    categoriaId = cat.id
                                                    sottocategoriaId = null
                                                    expandedCat = false
                                                }
                                            )
                                        }
                                    }
                                }
    
                                val categoriaSelezionata = categorie.firstOrNull { it.id == categoriaId }
                                val sottocategorie = categoriaSelezionata?.sottocategorie ?: emptyList()
                                if (sottocategorie.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .wrapContentSize(Alignment.TopStart)
                                    ) {
                                        CampoInput(
                                            label = stringResource(R.string.subcategory),
                                            value = sottocategorie.firstOrNull { it.id == sottocategoriaId }?.nome ?: "",
                                            onClick = { expandedSubCat = true },
                                            placeholder = stringResource(R.string.select_subcategory_optional),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .onGloballyPositioned { campoSottocategoriaWidth = it.size.width }
                                        )
                                        DropdownMenu(
                                            expanded = expandedSubCat,
                                            onDismissRequest = { expandedSubCat = false },
                                            modifier = Modifier.width(with(density) { (campoSottocategoriaWidth / density.density).dp })
                                        ) {
                                            sottocategorie.forEach { sub ->
                                                DropdownMenuItem(
                                                    text = { Text(sub.nome) },
                                                    onClick = {
                                                        sottocategoriaId = sub.id
                                                        expandedSubCat = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    // Note section
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Notes,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    stringResource(R.string.notes_optional),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                            
                            OutlinedTextField(
                                value = note,
                                onValueChange = { note = it },
                                placeholder = { 
                                    Text(
                                        stringResource(R.string.add_transaction_note),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                    ) 
                                },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 2,
                                maxLines = 4,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                )
                            )
                        }
                    }
                }
                
                // Action buttons
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onAnnulla,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            stringResource(R.string.cancel),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                    
                    Button(
                        onClick = {
                            val parsed = importo.replace(",", ".").toDoubleOrNull() ?: 0.0
                            val finalImporto = if (tipo == context.getString(R.string.income)) parsed else -parsed
                            onConferma(
                                transazione.copy(
                                    importo = finalImporto,
                                    data = data.toString(),
                                    contoId = contoId,
                                    contoDestId = if (tipo == context.getString(R.string.transfer)) contoDestId ?: "" else "",
                                    categoriaId = if (tipo == context.getString(R.string.transfer)) "" else categoriaId,
                                    sottocategoriaId = if (tipo == context.getString(R.string.transfer)) "" else sottocategoriaId ?: "",
                                    nome = nome,
                                    tipo = tipo,
                                    note = note
                                )
                            )
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(
                            stringResource(R.string.save),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
        
        // Date picker dialog
        if (mostraDatePicker) {
            DatePickerDialog(
                onDismissRequest = { mostraDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            data = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
                        }
                        mostraDatePicker = false
                    }) { Text(stringResource(R.string.ok)) }
                },
                dismissButton = { TextButton(onClick = { mostraDatePicker = false }) { Text(stringResource(R.string.cancel)) } }
            ) { DatePicker(state = datePickerState) }
        }
    }
}
