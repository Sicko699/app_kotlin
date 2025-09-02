package com.francesco.trackthat.caratteristiche.transazioni.ui

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.material3.*
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOn
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import com.francesco.trackthat.caratteristiche.autenticazione.data.viewModel.ViewModelUtente
import com.francesco.trackthat.R
import com.francesco.trackthat.caratteristiche.utils.Constants
import com.francesco.trackthat.caratteristiche.common.ui.components.RadioButtonTrans
import com.francesco.trackthat.caratteristiche.data.model.Transazione
import com.francesco.trackthat.caratteristiche.home.data.viewModel.ViewModelHome
import com.francesco.trackthat.caratteristiche.transazioni.data.viewModel.ViewModelTransazioni
import com.francesco.trackthat.caratteristiche.common.ui.CampoInput
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Schermata principale per la gestione delle transazioni
 * @param viewModelUtente ViewModel per la gestione dell'utente
 * @param viewModelTransazioni ViewModel per la gestione delle transazioni
 * @param viewModelHome ViewModel per la gestione della home
 */
@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TransazioniScreen(
    viewModelUtente: ViewModelUtente,
    viewModelTransazioni: ViewModelTransazioni,
    viewModelHome: ViewModelHome
) {
    val context = LocalContext.current
    val userId = viewModelUtente.utenteCorrente?.uid ?: return
    val homeState by viewModelHome.uiState.collectAsState()

    LaunchedEffect(userId) {
        viewModelHome.caricaDati(userId)
    }

    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.getDefault()) }

    // Stato per la data (LocalDate)
    var data by remember { mutableStateOf(LocalDate.now()) }
    var mostraDatePicker by remember { mutableStateOf(false) }

    // Stato per il Material3 DatePicker
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = data.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    )

    var tipo by remember { mutableStateOf(context.getString(R.string.transaction_type_income)) }
    var nome by remember { mutableStateOf("") }
    var contoId by remember { mutableStateOf<String?>(null) }
    var contoDestId by remember { mutableStateOf<String?>(null) }
    var categoriaId by remember { mutableStateOf<String?>(null) }
    var sottocategoriaId by remember { mutableStateOf<String?>(null) }
    var importo by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    
    // Stati per transazioni ricorrenti
    var isRicorrente by remember { mutableStateOf(false) }
    var frequenzaRicorrenza by remember { mutableStateOf("") }
    var dataFineRicorrenza by remember { mutableStateOf<LocalDate?>(null) }
    var mostraDatePickerFine by remember { mutableStateOf(false) }
    val datePickerFineState = rememberDatePickerState()

    // Dropdown state
    var expandedConto by remember { mutableStateOf(false) }
    var expandedContoDest by remember { mutableStateOf(false) }
    var expandedCat by remember { mutableStateOf(false) }
    var expandedSubCat by remember { mutableStateOf(false) }
    var expandedFrequenza by remember { mutableStateOf(false) }

    // DYNAMIC WIDTH STATE
    var campoContoWidth by remember { mutableStateOf(0) }
    var campoContoDestWidth by remember { mutableStateOf(0) }
    var campoCategoriaWidth by remember { mutableStateOf(0) }
    var campoSottocategoriaWidth by remember { mutableStateOf(0) }
    var campoFrequenzaWidth by remember { mutableStateOf(0) }
    val density = LocalDensity.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    stringResource(R.string.new_transaction_title),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    stringResource(R.string.transaction_form_instruction),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }
        }

        // Data Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            ),
            shape = RoundedCornerShape(16.dp)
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

        // Tipo transazione
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    stringResource(R.string.transaction_type_section),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))
                RadioButtonTrans(
                    options = listOf(
                        stringResource(R.string.income_transaction),
                        stringResource(R.string.expense_transaction), 
                        stringResource(R.string.transfer_transaction)
                    ),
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

        // Dettagli transazione
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    stringResource(R.string.transaction_details_section),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                CampoInput(
                    label = stringResource(R.string.transaction_name_label),
                    value = nome,
                    onValueChange = { nome = it },
                    placeholder = stringResource(R.string.enter_name)
                )
                CampoInput(
                    label = stringResource(R.string.amount),
                    value = importo,
                    onValueChange = { importo = it },
                    keyboardType = KeyboardType.Number,
                    placeholder = "0.00"
                )
            }
        }

        // Conti section
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    if (tipo == "Trasf.") stringResource(R.string.accounts_plural) else stringResource(R.string.account_singular),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentSize(Alignment.TopStart)
                ) {
                    CampoInput(
                        label = if (tipo == "Trasf.") stringResource(R.string.source_account) else stringResource(R.string.account_singular),
                        value = homeState.conti.firstOrNull { it.id == contoId }?.let { "${it.nome} (€${String.format("%.2f", it.saldo)})" } ?: "",
                        onClick = { expandedConto = true },
                        placeholder = stringResource(R.string.select_account),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onGloballyPositioned { coordinates ->
                                campoContoWidth = coordinates.size.width
                            }
                    )
                    DropdownMenu(
                        expanded = expandedConto,
                        onDismissRequest = { expandedConto = false },
                        modifier = Modifier.width(with(density) { (campoContoWidth / density.density).dp })
                    ) {
                        homeState.conti.forEach { conto ->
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
                
                if (tipo == "Trasf.") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentSize(Alignment.TopStart)
                    ) {
                        CampoInput(
                            label = stringResource(R.string.destination_account),
                            value = homeState.conti.firstOrNull { it.id == contoDestId }?.let { "${it.nome} (€${String.format("%.2f", it.saldo)})" } ?: "",
                            onClick = { expandedContoDest = true },
                            placeholder = stringResource(R.string.select_account),
                            modifier = Modifier
                                .fillMaxWidth()
                                .onGloballyPositioned { coordinates ->
                                    campoContoDestWidth = coordinates.size.width
                                }
                        )
                        DropdownMenu(
                            expanded = expandedContoDest,
                            onDismissRequest = { expandedContoDest = false },
                            modifier = Modifier.width(with(density) { (campoContoDestWidth / density.density).dp })
                        ) {
                            homeState.conti.forEach { conto ->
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
        if (tipo != "Trasf.") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        stringResource(R.string.category),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentSize(Alignment.TopStart)
                    ) {
                        CampoInput(
                            label = stringResource(R.string.category),
                            value = homeState.categorie.firstOrNull { it.id == categoriaId }?.nome ?: "",
                            onClick = { expandedCat = true },
                            placeholder = stringResource(R.string.select_category),
                            modifier = Modifier
                                .fillMaxWidth()
                                .onGloballyPositioned { coordinates ->
                                    campoCategoriaWidth = coordinates.size.width
                                }
                        )
                        DropdownMenu(
                            expanded = expandedCat,
                            onDismissRequest = { expandedCat = false },
                            modifier = Modifier.width(with(density) { (campoCategoriaWidth / density.density).dp })
                        ) {
                            homeState.categorie.forEach { cat ->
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

                    // Sottocategoria visibile solo se la categoria selezionata ne ha
                    val categoriaSelezionata = homeState.categorie.firstOrNull { it.id == categoriaId }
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
                                    .onGloballyPositioned { coordinates ->
                                        campoSottocategoriaWidth = coordinates.size.width
                                    }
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
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            ),
            shape = RoundedCornerShape(16.dp)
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
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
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
        
        // Sezione Transazioni Ricorrenti
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (isRicorrente) Icons.Default.RepeatOn else Icons.Default.Repeat,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        stringResource(R.string.recurring_transaction),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Switch(
                        checked = isRicorrente,
                        onCheckedChange = { 
                            isRicorrente = it
                            if (!it) {
                                frequenzaRicorrenza = ""
                                dataFineRicorrenza = null
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.primary,
                            checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
                
                if (isRicorrente) {
                    // Frequenza ricorrenza
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentSize(Alignment.TopStart)
                    ) {
                        CampoInput(
                            label = stringResource(R.string.recurrence_frequency),
                            value = when (frequenzaRicorrenza) {
                                "daily" -> stringResource(R.string.daily)
                                "weekly" -> stringResource(R.string.weekly)
                                "monthly" -> stringResource(R.string.monthly)
                                "yearly" -> stringResource(R.string.yearly)
                                else -> ""
                            },
                            onClick = { expandedFrequenza = true },
                            placeholder = stringResource(R.string.select_frequency),
                            modifier = Modifier
                                .fillMaxWidth()
                                .onGloballyPositioned { coordinates ->
                                    campoFrequenzaWidth = coordinates.size.width
                                }
                        )
                        DropdownMenu(
                            expanded = expandedFrequenza,
                            onDismissRequest = { expandedFrequenza = false },
                            modifier = Modifier.width(with(density) { (campoFrequenzaWidth / density.density).dp })
                        ) {
                            listOf(
                                "daily" to stringResource(R.string.daily),
                                "weekly" to stringResource(R.string.weekly),
                                "monthly" to stringResource(R.string.monthly),
                                "yearly" to stringResource(R.string.yearly)
                            ).forEach { (value, label) ->
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = {
                                        frequenzaRicorrenza = value
                                        expandedFrequenza = false
                                    }
                                )
                            }
                        }
                    }
                    
                    // Data fine ricorrenza (opzionale)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    stringResource(R.string.end_date_optional),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    dataFineRicorrenza?.format(dateFormatter) ?: stringResource(R.string.no_end_date),
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Row {
                                if (dataFineRicorrenza != null) {
                                    TextButton(
                                        onClick = { dataFineRicorrenza = null }
                                    ) {
                                        Text(
                                            stringResource(R.string.remove),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                                TextButton(
                                    onClick = { mostraDatePickerFine = true }
                                ) {
                                    Icon(
                                        Icons.Default.DateRange,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        if (dataFineRicorrenza != null) stringResource(R.string.change) else stringResource(R.string.set_date),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Pulsante Salva
        Card(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val campiOk = if (tipo == "Trasf.") {
                    contoId != null && contoDestId != null
                } else {
                    contoId != null && categoriaId != null
                }
                if (campiOk) {
                    val parsedImporto = importo.replace(",", ".").toDoubleOrNull() ?: 0.0
                    val finalImporto = if (tipo == "Entrata") parsedImporto else -parsedImporto

                    val currentTime = System.currentTimeMillis()
                    val currentTimeString = java.time.Instant.ofEpochMilli(currentTime)
                        .atZone(java.time.ZoneId.systemDefault()).toString()
                    
                    val transazione = Transazione(
                        importo = finalImporto,
                        data = data.toString(),
                        timestamp = currentTime,
                        contoId = contoId!!,
                        contoDestId = if (tipo == "Trasf.") contoDestId!! else "",
                        contoDestinazioneId = if (tipo == "Trasf.") contoDestId!! else null,
                        categoriaId = if (tipo == "Trasf.") "" else categoriaId!!,
                        sottocategoriaId = if (tipo == "Trasf.") "" else sottocategoriaId ?: "",
                        profileId = userId,
                        nome = nome,
                        tipo = when(tipo) {
                            "Entrata" -> Constants.TransactionTypes.INCOME
                            "Uscita" -> Constants.TransactionTypes.EXPENSE
                            "Trasf." -> Constants.TransactionTypes.TRANSFER
                            else -> tipo
                        },
                        note = note,
                        titolo = nome,
                        descrizione = note,
                        dataCreazione = currentTimeString,
                        dataModifica = currentTimeString,
                        isRicorrente = isRicorrente,
                        frequenzaRicorrenza = if (isRicorrente) frequenzaRicorrenza else null,
                        dataFineRicorrenza = if (isRicorrente) dataFineRicorrenza?.toString() else null,
                        transazionePadreId = null
                    )
                    viewModelTransazioni.aggiungiTransazione(userId, transazione)

                    // Reset campi
                    nome = ""
                    contoId = null
                    contoDestId = null
                    categoriaId = null
                    sottocategoriaId = null
                    importo = ""
                    note = ""
                    isRicorrente = false
                    frequenzaRicorrenza = ""
                    dataFineRicorrenza = null
                }
            },
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    stringResource(R.string.save),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        // Date picker dialog per data transazione
        if (mostraDatePicker) {
            DatePickerDialog(
                onDismissRequest = { mostraDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        val millis = datePickerState.selectedDateMillis
                        if (millis != null) {
                            data = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
                        }
                        mostraDatePicker = false
                    }) {
                        Text(stringResource(R.string.ok))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { mostraDatePicker = false }) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
        
        // Date picker dialog per data fine ricorrenza
        if (mostraDatePickerFine) {
            DatePickerDialog(
                onDismissRequest = { mostraDatePickerFine = false },
                confirmButton = {
                    TextButton(onClick = {
                        val millis = datePickerFineState.selectedDateMillis
                        if (millis != null) {
                            dataFineRicorrenza = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
                        }
                        mostraDatePickerFine = false
                    }) {
                        Text(stringResource(R.string.ok))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { mostraDatePickerFine = false }) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            ) {
                DatePicker(
                    state = datePickerFineState,
                    colors = DatePickerDefaults.colors(
                        selectedDayContainerColor = MaterialTheme.colorScheme.primary,
                        todayDateBorderColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }
    }
}