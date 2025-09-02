package com.francesco.trackthat.caratteristiche.investimenti.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Euro
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.res.stringResource
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.material.icons.filled.DateRange
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import com.francesco.trackthat.caratteristiche.autenticazione.data.viewModel.ViewModelUtente
import com.francesco.trackthat.R
import com.francesco.trackthat.caratteristiche.common.ui.cards.CardInvestimento
import com.francesco.trackthat.caratteristiche.data.model.Investimento
import com.francesco.trackthat.caratteristiche.data.model.Conto
import com.francesco.trackthat.caratteristiche.home.data.viewModel.ViewModelHome
import com.francesco.trackthat.caratteristiche.investimenti.data.viewModel.ViewModelInvestimenti
import com.francesco.trackthat.caratteristiche.common.ui.CampoInput
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Schermata per la gestione degli investimenti dell'utente
 * @param viewModelUtente ViewModel per la gestione dell'utente
 * @param viewModelInvestimenti ViewModel per la gestione degli investimenti
 * @param viewModelHome ViewModel per i dati della home
 * @param onBack Callback opzionale per tornare alla schermata precedente
 */
@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvestimentiScreen(
    viewModelUtente: ViewModelUtente,
    viewModelInvestimenti: ViewModelInvestimenti,
    viewModelHome: ViewModelHome,
    onBack: (() -> Unit)? = null
) {
    val userId = viewModelUtente.utenteCorrente?.uid ?: return
    val uiState by viewModelInvestimenti.uiState.collectAsState()
    val homeState by viewModelHome.uiState.collectAsState()

    LaunchedEffect(userId) {
        viewModelInvestimenti.caricaInvestimenti(userId)
        viewModelHome.caricaDati(userId)
    }

    var mostraDialog by remember { mutableStateOf(false) }
    var investimentoDaModificare by remember { mutableStateOf<Investimento?>(null) }
    var investimentoDaEliminare by remember { mutableStateOf<Investimento?>(null) }
    var investimentoDaVendere by remember { mutableStateOf<Investimento?>(null) }

    Scaffold(
        topBar = {
            if (onBack != null) {
                CenterAlignedTopAppBar(
                    title = { Text(stringResource(R.string.nav_investments)) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.back))
                        }
                    }
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { mostraDialog = true }
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_investment_content_desc))
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            stringResource(R.string.nav_investments),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            if (uiState.investimenti.isEmpty()) stringResource(R.string.no_investments_configured) else stringResource(R.string.investments_configured_count, uiState.investimenti.size),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }
            
            // Content
            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize()) {
                    CircularProgressIndicator(Modifier.align(Alignment.Center))
                }
            } else if (uiState.error != null) {
                Text("${stringResource(R.string.error)}: ${uiState.error}")
            } else if (uiState.investimenti.isEmpty()) {
                // Messaggio vuoto con lo stesso stile dei conti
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
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.TrendingUp,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            stringResource(R.string.no_investments_yet),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            stringResource(R.string.add_first_investment_message),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        OutlinedButton(
                            onClick = { mostraDialog = true },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.add_investment))
                        }
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.investimenti) { investimento ->
                        val profitto = uiState.profitti[investimento.id] ?: 0.0
                        val prezzoAttuale = investimento.importoInvestito + profitto

                        CardInvestimento(
                            investimento = investimento,
                            profitto = profitto,
                            prezzoAttuale = prezzoAttuale,
                            contoNome = homeState.conti.firstOrNull { it.id == investimento.contoId }?.nome,
                            onModifica = { investimentoDaModificare = investimento },
                            onElimina = { investimentoDaEliminare = investimento },
                            onVendi = { investimentoDaVendere = investimento }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(80.dp)) // spazio per il FAB
                    }
                }
            }
        }
    }

    if (mostraDialog) {
        NuovoInvestimentoDialog(
            viewModel = viewModelInvestimenti,
            userId = userId,
            conti = homeState.conti,
            onConferma = { nome, investito, quantita, data, conto ->
                val nuovo = Investimento(
                    nome = nome,
                    importoInvestito = investito,
                    quantita = quantita,
                    dataAcquisto = data,
                    contoId = conto
                )
                viewModelInvestimenti.aggiungiInvestimento(userId, nuovo)
                mostraDialog = false
            },
            onAnnulla = { mostraDialog = false }
        )
    }

    if (investimentoDaModificare != null) {
        NuovoInvestimentoDialog(
            viewModel = viewModelInvestimenti,
            userId = userId,
            conti = homeState.conti,
            prefillNome = investimentoDaModificare!!.nome,
            prefillInvestito = investimentoDaModificare!!.importoInvestito.toString(),
            prefillQuantita = investimentoDaModificare!!.quantita.toString(),
            prefillData = investimentoDaModificare!!.dataAcquisto,
            prefillContoId = investimentoDaModificare!!.contoId,
            onConferma = { nome, investito, quantita, data, conto ->
                val aggiornato = investimentoDaModificare!!.copy(
                    nome = nome,
                    importoInvestito = investito,
                    quantita = quantita,
                    dataAcquisto = data,
                    contoId = conto
                )
                viewModelInvestimenti.aggiornaInvestimento(userId, aggiornato)
                investimentoDaModificare = null
            },
            onAnnulla = { investimentoDaModificare = null }
        )
    }

    if (investimentoDaEliminare != null) {
        Dialog(
            onDismissRequest = { investimentoDaEliminare = null },
            properties = DialogProperties(
                dismissOnBackPress = true,
                dismissOnClickOutside = true,
                usePlatformDefaultWidth = false
            )
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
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
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Header con indicatore di pericolo
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.error,
                                    shape = CircleShape
                                )
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            stringResource(R.string.warning_title),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    
                    // Messaggio di warning
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    stringResource(R.string.warning_title),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                String.format(stringResource(R.string.delete_investment_confirmation), investimentoDaEliminare!!.nome.uppercase()),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                stringResource(R.string.action_irreversible),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                    
                    // Action buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { investimentoDaEliminare = null },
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
                                viewModelInvestimenti.eliminaInvestimento(userId, investimentoDaEliminare!!)
                                investimentoDaEliminare = null
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text(
                                stringResource(R.string.delete),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onError
                            )
                        }
                    }
                }
            }
        }
    }

    if (investimentoDaVendere != null) {
        val profitto = uiState.profitti[investimentoDaVendere!!.id] ?: 0.0
        val prezzoAttuale = investimentoDaVendere!!.importoInvestito + profitto
        val isProfittoPositivo = profitto >= 0
        
        Dialog(
            onDismissRequest = { investimentoDaVendere = null },
            properties = DialogProperties(
                dismissOnBackPress = true,
                dismissOnClickOutside = true,
                usePlatformDefaultWidth = false
            )
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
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
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Header con indicatore
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.tertiary,
                                    shape = CircleShape
                                )
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            stringResource(R.string.sell_investment),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    
                    // Informazioni vendita
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isProfittoPositivo) 
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                            else 
                                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            // Ticker
                            Text(
                                investimentoDaVendere!!.nome.uppercase(),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(12.dp))
                            
                            // Dettagli vendita
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        stringResource(R.string.initially_invested),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                    )
                                    Text(
                                        stringResource(R.string.balance_format, String.format("%.2f", investimentoDaVendere!!.importoInvestito)),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        if (isProfittoPositivo) stringResource(R.string.profit) else stringResource(R.string.loss),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isProfittoPositivo) 
                                            Color(0xFF4CAF50) else Color(0xFFF44336)
                                    )
                                    Text(
                                        "${if (isProfittoPositivo) "+" else ""}" + stringResource(R.string.balance_format, String.format("%.2f", profitto)),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (isProfittoPositivo) 
                                            Color(0xFF4CAF50) else Color(0xFFF44336)
                                    )
                                }
                            }
                            
                            Spacer(Modifier.height(12.dp))
                            
                            // Totale incasso
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        stringResource(R.string.you_will_receive),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        stringResource(R.string.balance_format, String.format("%.2f", prezzoAttuale)),
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                            }
                        }
                    }
                    
                    // Action buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { investimentoDaVendere = null },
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
                                viewModelInvestimenti.vendiInvestimento(userId, investimentoDaVendere!!)
                                investimentoDaVendere = null
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiary
                            )
                        ) {
                            Text(
                                stringResource(R.string.confirm_sale),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onTertiary
                            )
                        }
                    }
                }
            }
        }
    }
}


@RequiresApi(Build.VERSION_CODES.O)
@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun NuovoInvestimentoDialog(
    viewModel: ViewModelInvestimenti,
    userId: String,
    conti: List<Conto>,
    prefillNome: String = "",
    prefillInvestito: String = "",
    prefillQuantita: String = "1",
    prefillData: String = "",
    prefillContoId: String? = null,
    onConferma: (String, Double, Int, String, String) -> Unit,
    onAnnulla: () -> Unit
) {
    val context = LocalContext.current
    var nome by remember { mutableStateOf(prefillNome) }
    var investito by remember { mutableStateOf(prefillInvestito) }
    var quantita by remember { mutableStateOf(prefillQuantita) }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.getDefault()) }
    var data by remember { 
        val dateStr = prefillData
        mutableStateOf(
            if (dateStr.isNotBlank()) {
                try { LocalDate.parse(dateStr, dateFormatter) }
                catch (e: Exception) { LocalDate.now() }
            } else LocalDate.now()
        )
    }
    var mostraDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = data.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    )
    var contoId by remember { mutableStateOf(prefillContoId) }
    var errore by remember { mutableStateOf<String?>(null) }
    var campoNomeWidth by remember { mutableStateOf(0) }
    val density = LocalDensity.current

    val uiState by viewModel.uiState.collectAsState()
    var expanded by remember { mutableStateOf(false) }
    var searchJob by remember { mutableStateOf<Job?>(null) }
    var expandedConto by remember { mutableStateOf(false) }
    var campoContoWidth by remember { mutableStateOf(0) }
    val coroutineScope = rememberCoroutineScope()

    // Quando cambia il nome, lancia una ricerca con debounce
    fun onNomeChange(value: String) {
        nome = value
        searchJob?.cancel()
        if (value.length >= 2) {
            searchJob = coroutineScope.launch {
                delay(300) // debounce
                viewModel.cercaTicker(value)
                expanded = true
            }
        } else {
            expanded = false
        }
    }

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
                // Header con indicatore colorato
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(
                                color = Color(0xFFFF9800), // Arancione per investimenti
                                shape = CircleShape
                            )
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        if (prefillNome.isBlank()) stringResource(R.string.add_investment) else stringResource(R.string.manage_investment),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                
                Spacer(Modifier.height(24.dp))
                
                // Content scrollabile
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 500.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Ticker section
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.ShowChart,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    stringResource(R.string.investment_symbol),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .wrapContentSize(Alignment.TopStart)
                            ) {
                                OutlinedTextField(
                                    value = nome,
                                    onValueChange = { onNomeChange(it) },
                                    placeholder = { Text(stringResource(R.string.stock_placeholder)) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onGloballyPositioned { campoNomeWidth = it.size.width },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                    )
                                )
                                DropdownMenu(
                                    expanded = expanded && uiState.suggerimenti.isNotEmpty(),
                                    onDismissRequest = { expanded = false },
                                    modifier = Modifier.width(with(density) { (campoNomeWidth / density.density).dp })
                                ) {
                                    uiState.suggerimenti.forEach { ticker ->
                                        DropdownMenuItem(
                                            text = { Text(ticker) },
                                            onClick = {
                                                nome = ticker
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Dettagli investimento
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Euro,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    stringResource(R.string.investment_details),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedTextField(
                                    value = investito,
                                    onValueChange = { investito = it },
                                    label = { Text(stringResource(R.string.price_per_share_euro)) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                    )
                                )
                                OutlinedTextField(
                                    value = quantita,
                                    onValueChange = { quantita = it },
                                    label = { Text(stringResource(R.string.quantity)) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                    )
                                )
                            }
                            
                            // Indicatore importo totale
                            val prezzoUnitarioCalc = investito.replace(",", ".").toDoubleOrNull()
                            val quantitaCalc = quantita.toIntOrNull()
                            val importoTotaleCalc = if (prezzoUnitarioCalc != null && quantitaCalc != null && prezzoUnitarioCalc > 0 && quantitaCalc > 0) {
                                prezzoUnitarioCalc * quantitaCalc
                            } else null
                            
                            if (importoTotaleCalc != null) {
                                Spacer(Modifier.height(8.dp))
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            stringResource(R.string.total_amount_to_invest),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            stringResource(R.string.balance_format, String.format("%.2f", importoTotaleCalc)),
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Conto section
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.AccountBalance,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    stringResource(R.string.reference_account),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .wrapContentSize(Alignment.TopStart)
                            ) {
                                CampoInput(
                                    label = stringResource(R.string.select_account),
                                    value = conti.firstOrNull { it.id == contoId }?.let { stringResource(R.string.account_with_balance, it.nome, String.format("%.2f", it.saldo)) } ?: "",
                                    onClick = { expandedConto = true },
                                    placeholder = stringResource(R.string.select_investment_account_placeholder),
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
                                                        stringResource(R.string.balance_format, String.format("%.2f", conto.saldo)),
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
                        }
                    }

                    // Data section (opzionale)
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    stringResource(R.string.purchase_date_optional),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            // Campo data acquisto
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        stringResource(R.string.purchase_date_optional),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        data.format(dateFormatter),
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
                        }
                    }
                    
                    // Messaggio di errore
                    if (errore != null) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Error,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    errore!!,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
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
                            errore = null
                            val prezzoUnitario = investito.replace(",", ".").toDoubleOrNull()
                            val qta = quantita.toIntOrNull()
                            val importoTotale = if (prezzoUnitario != null && qta != null) prezzoUnitario * qta else null
                            when {
                                nome.isBlank() -> errore = context.getString(R.string.enter_ticker)
                                prezzoUnitario == null || prezzoUnitario <= 0 -> errore = context.getString(R.string.invalid_price_per_share)
                                qta == null || qta <= 0 -> errore = context.getString(R.string.invalid_quantity_error)
                                contoId == null -> errore = context.getString(R.string.select_account_error)
                                importoTotale == null -> errore = context.getString(R.string.total_amount_calculation_error)
                                else -> onConferma(nome, importoTotale, qta, data.format(dateFormatter), contoId!!)
                            }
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
                    }) { Text(stringResource(R.string.confirm)) }
                },
                dismissButton = { TextButton(onClick = { mostraDatePicker = false }) { Text(stringResource(R.string.cancel)) } }
            ) { DatePicker(state = datePickerState) }
        }
    }
}

