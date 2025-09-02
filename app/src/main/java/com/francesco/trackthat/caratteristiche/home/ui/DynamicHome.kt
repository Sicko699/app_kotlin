package com.francesco.trackthat.caratteristiche.home.ui

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.francesco.trackthat.R
import com.francesco.trackthat.caratteristiche.autenticazione.data.viewModel.ViewModelUtente
import com.francesco.trackthat.caratteristiche.home.data.viewModel.ViewModelHome
import com.francesco.trackthat.caratteristiche.home.data.viewModel.WidgetViewModel
import com.francesco.trackthat.caratteristiche.home.ui.WidgetType
import com.francesco.trackthat.caratteristiche.home.data.viewModel.HomeUiState
import com.francesco.trackthat.caratteristiche.transazioni.data.viewModel.ViewModelTransazioni
import com.francesco.trackthat.caratteristiche.transazioni.data.viewModel.TransazioniUiState
import com.francesco.trackthat.caratteristiche.obiettivi.data.viewModel.ViewModelObiettiviRisparmio
import com.francesco.trackthat.caratteristiche.obiettivi.data.viewModel.ObiettiviRisparmioUiState
import com.francesco.trackthat.caratteristiche.common.dialogs.AddWidgetDialog
import com.francesco.trackthat.caratteristiche.common.ui.cards.WidgetCard
import com.francesco.trackthat.caratteristiche.data.model.ObiettivoRisparmio
import com.francesco.trackthat.caratteristiche.data.model.Categoria
import com.francesco.trackthat.caratteristiche.data.model.Conto


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DynamicHomeScreen(
    viewModelUtente: ViewModelUtente,
    viewModelHome: ViewModelHome,
    viewModelTransazioni: ViewModelTransazioni,
    viewModelObiettiviRisparmio: ViewModelObiettiviRisparmio,
    widgetViewModel: WidgetViewModel,
    onVediTutteTransazioni: () -> Unit,
    onVediTuttiObiettivi: () -> Unit,
    onLogout: () -> Unit
) {
    val widgetAggiunti by widgetViewModel.widgets.collectAsState()
    var mostraDialog by remember { mutableStateOf(false) }

    val userId = viewModelUtente.utenteCorrente?.uid ?: return
    val homeState by viewModelHome.uiState.collectAsState()
    val transazioniState by viewModelTransazioni.uiState.collectAsState()
    val obiettiviState by viewModelObiettiviRisparmio.uiState.collectAsState()

    LaunchedEffect(userId) {
        viewModelHome.caricaDati(userId)
        viewModelTransazioni.caricaTransazioni(userId)
        viewModelObiettiviRisparmio.caricaObiettivi(userId)
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
            items(widgetAggiunti) { tipo ->
                WidgetCard(
                    tipo = tipo,
                    homeState = homeState,
                    transazioniState = transazioniState,
                    obiettiviRisparmioState = obiettiviState,
                    categorie = homeState.categorie,
                    conti = homeState.conti,
                    modifier = Modifier,
                    onVediTutteTransazioni = onVediTutteTransazioni,
                    onVediTuttiObiettivi = onVediTuttiObiettivi,
                    onRimuovi = { widgetViewModel.removeWidget(tipo) },
                    onAddGoal = { nome, target, icona, colore ->
                        val nuovo = ObiettivoRisparmio(
                            nome = nome,
                            importoTarget = target,
                            icona = icona,
                            coloreIcona = colore
                        )
                        viewModelObiettiviRisparmio.aggiungiObiettivo(userId, nuovo)
                    },
                    onAllocate = { obiettivo, contoId, importo ->
                        viewModelObiettiviRisparmio.allocaFondi(userId, obiettivo.id, importo)
                    }
                )
            }
            
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    onClick = { mostraDialog = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = stringResource(R.string.add_widget),
                            modifier = Modifier.size(24.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            LocalContext.current.getString(R.string.add_widget),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }

        if (mostraDialog) {
            val disponibili = WidgetType.values().filter { it !in widgetAggiunti }
            AddWidgetDialog(
                widgetDisponibili = disponibili,
                onAggiungi = {
                    widgetViewModel.addWidget(it)
                    mostraDialog = false
                },
                onDismiss = { mostraDialog = false }
            )
        }
    }
}
