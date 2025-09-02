package com.francesco.trackthat.caratteristiche.transazioni.ui

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.francesco.trackthat.R
import com.francesco.trackthat.caratteristiche.autenticazione.data.viewModel.ViewModelUtente
import com.francesco.trackthat.caratteristiche.home.data.viewModel.ViewModelHome
import com.francesco.trackthat.caratteristiche.transazioni.data.viewModel.ViewModelTransazioni
import com.francesco.trackthat.caratteristiche.common.ui.cards.TransazioneCard
import com.francesco.trackthat.caratteristiche.common.ui.components.RadioButtonTrans
import com.francesco.trackthat.caratteristiche.data.model.Categoria
import com.francesco.trackthat.caratteristiche.data.model.Transazione
import com.francesco.trackthat.caratteristiche.obiettivi.data.viewModel.ViewModelObiettiviRisparmio
import com.francesco.trackthat.caratteristiche.utils.Constants

@RequiresApi(Build.VERSION_CODES.O)
fun formatDateLocale(dateIso: String): String {
    return runCatching {
        val d = java.time.LocalDate.parse(dateIso)
        d.format(
            java.time.format.DateTimeFormatter.ofLocalizedDate(java.time.format.FormatStyle.LONG)
                .withLocale(java.util.Locale.getDefault())
        )
    }.getOrElse { dateIso }
}

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ListaTransazioniScreen(
    viewModelUtente: ViewModelUtente,
    viewModelTransazioni: ViewModelTransazioni,
    viewModelHome: ViewModelHome,
    viewModelObiettiviRisparmio: ViewModelObiettiviRisparmio,
    onBack: () -> Unit
) {
    val userId = viewModelUtente.utenteCorrente?.uid ?: return
    val transazioniState by viewModelTransazioni.uiState.collectAsState()
    val homeState by viewModelHome.uiState.collectAsState()
    val obiettiviState by viewModelObiettiviRisparmio.uiState.collectAsState()

    LaunchedEffect(userId) {
        viewModelHome.caricaDati(userId)
        viewModelTransazioni.caricaTransazioni(userId)
        viewModelObiettiviRisparmio.caricaObiettivi(userId)
    }

    var transazioneDaModificare by remember { mutableStateOf<Transazione?>(null) }
    var transazioneDaEliminare by remember { mutableStateOf<Transazione?>(null) }

    // Get string resources outside remember block
    val allText = stringResource(R.string.all)
    val incomeTransactionText = stringResource(R.string.income_transaction)
    val expenseTransactionText = stringResource(R.string.expense_transaction)
    val transferShortText = stringResource(R.string.transfer_short)
    
    var filtroTipo by remember { mutableStateOf(allText) }
    var ricerca by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.all_transactions)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.go_back))
                    }
                }
            )
        }
    ) { padding ->
        if (transazioniState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            val listaFiltrata = remember(
                transazioniState.transazioni,
                filtroTipo,
                ricerca,
                homeState.categorie,
                obiettiviState.obiettivi,
                allText,
                incomeTransactionText,
                expenseTransactionText,
                transferShortText
            ) {
                transazioniState.transazioni.filter { t ->
                    val tipoFiltrato = when(filtroTipo) {
                        incomeTransactionText -> Constants.TransactionTypes.INCOME
                        expenseTransactionText -> Constants.TransactionTypes.EXPENSE
                        transferShortText -> Constants.TransactionTypes.TRANSFER
                        else -> null
                    }
                    (filtroTipo == allText || t.tipo == tipoFiltrato) &&
                            run {
                                if (ricerca.isBlank()) true else {
                                    val categoria = if (t.obiettivoId.isNotBlank()) {
                                        val obiettivo =
                                            obiettiviState.obiettivi.find { it.id == t.obiettivoId }
                                        obiettivo?.nome
                                            ?: homeState.categorie.find { it.id == t.categoriaId }?.nome
                                            ?: ""
                                    } else {
                                        homeState.categorie.find { it.id == t.categoriaId }?.nome
                                            ?: ""
                                    }
                                    val sottocat =
                                        homeState.categorie.find { it.id == t.categoriaId }?.sottocategorie?.find { it.id == t.sottocategoriaId }?.nome
                                            ?: ""
                                    val q = ricerca.lowercase()
                                    t.nome.lowercase().contains(q) || categoria.lowercase()
                                        .contains(q) || sottocat.lowercase().contains(q)
                                }
                            }
                }
            }

            val transazioniPerData = listaFiltrata.groupBy { it.data }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        OutlinedTextField(
                            value = ricerca,
                            onValueChange = { ricerca = it },
                            label = { Text(stringResource(R.string.search)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        RadioButtonTrans(
                            options = listOf(allText, incomeTransactionText, expenseTransactionText, transferShortText),
                            selectedOption = filtroTipo,
                            onSelect = { filtroTipo = it },
                            colors = listOf(
                                MaterialTheme.colorScheme.secondary,
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.error,
                                MaterialTheme.colorScheme.tertiary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                transazioniPerData.forEach { (data, transazioni) ->
                    item {
                        Text(
                            text = formatDateLocale(data),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.background)
                                .padding(vertical = 4.dp, horizontal = 24.dp), // vuoi meno o più padding qui? Modifica pure
                            style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.Start
                        )
                    }
                    items(transazioni) { transazione ->
                        val categoria = if (transazione.obiettivoId.isNotBlank()) {
                            val obiettivo =
                                obiettiviState.obiettivi.find { it.id == transazione.obiettivoId }
                            if (obiettivo != null) {
                                Categoria(
                                    id = obiettivo.id,
                                    nome = obiettivo.nome,
                                    icona = obiettivo.icona,
                                    coloreIcona = obiettivo.coloreIcona
                                )
                            } else {
                                homeState.categorie.find { it.id == transazione.categoriaId }
                                    ?: Categoria(nome = stringResource(R.string.unknown))
                            }
                        } else {
                            homeState.categorie.find { it.id == transazione.categoriaId }
                                ?: Categoria(nome = stringResource(R.string.unknown_category))
                        }
                        val sottocategoria =
                            categoria.sottocategorie.find { it.id == transazione.sottocategoriaId }
                        val contoOrigine = if (transazione.tipo == Constants.TransactionTypes.TRANSFER) {
                            homeState.conti.find { it.id == transazione.contoId }?.nome
                        } else null
                        val contoDest = if (transazione.tipo == Constants.TransactionTypes.TRANSFER) {
                            homeState.conti.find { it.id == transazione.contoDestId }?.nome
                        } else null
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp) // << Padding laterale alla card
                        ) {
                            TransazioneCard(
                                transazione = transazione,
                                categoria = categoria,
                                sottocategoria = sottocategoria,
                                contoOrigine = contoOrigine,
                                contoDestinazione = contoDest,
                                onEdit = { transazioneDaModificare = transazione },
                                onDelete = { transazioneDaEliminare = transazione }
                            )
                        }
                    }
                }
            }
        }

        if (transazioneDaModificare != null) {
            TransazioneDialog(
                transazione = transazioneDaModificare!!,
                conti = homeState.conti,
                categorie = homeState.categorie,
                onConferma = {
                    viewModelTransazioni.aggiornaTransazione(userId, it)
                    transazioneDaModificare = null
                },
                onAnnulla = { transazioneDaModificare = null }
            )
        }

        if (transazioneDaEliminare != null) {
            AlertDialog(
                onDismissRequest = { transazioneDaEliminare = null },
                confirmButton = {
                    TextButton(onClick = {
                        viewModelTransazioni.eliminaTransazione(userId, transazioneDaEliminare!!)
                        transazioneDaEliminare = null
                    }) { Text(stringResource(R.string.delete_action)) }
                },
                dismissButton = {
                    TextButton(onClick = {
                        transazioneDaEliminare = null
                    }) { Text(stringResource(R.string.cancel)) }
                },
                title = { Text(stringResource(R.string.delete_transaction_title)) },
                text = { Text("${stringResource(R.string.delete_transaction_message)} \"${transazioneDaEliminare!!.nome}\"?") }
            )
        }
    }
}