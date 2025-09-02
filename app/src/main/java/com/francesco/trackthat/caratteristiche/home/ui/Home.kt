package com.francesco.trackthat.caratteristiche.home.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.francesco.trackthat.R
import com.francesco.trackthat.caratteristiche.autenticazione.data.viewModel.ViewModelUtente
import com.francesco.trackthat.caratteristiche.home.data.viewModel.ViewModelHome
import com.francesco.trackthat.caratteristiche.transazioni.data.viewModel.ViewModelTransazioni

/**
 * Schermata principale dell'app che mostra una panoramica di conti, categorie e transazioni recenti
 * @param viewModelUtente ViewModel per la gestione dell'autenticazione utente
 * @param viewModelHome ViewModel per i dati della home page
 * @param viewModelTransazioni ViewModel per la gestione delle transazioni
 * @param onVediTutteTransazioni Callback eseguito quando si vuole visualizzare tutte le transazioni
 * @param onLogout Callback eseguito quando l'utente effettua il logout
 */
@Composable
fun Home(
    viewModelUtente: ViewModelUtente,
    viewModelHome: ViewModelHome,
    viewModelTransazioni: ViewModelTransazioni,
    onVediTutteTransazioni: () -> Unit,
    onLogout: () -> Unit
) {
    val userId = viewModelUtente.utenteCorrente?.uid ?: return
    val uiState by viewModelHome.uiState.collectAsState()
    val transazioniState by viewModelTransazioni.uiState.collectAsState()

    // Carica dati al primo avvio
    LaunchedEffect(userId) {
        viewModelHome.caricaDati(userId)
        viewModelTransazioni.caricaTransazioni(userId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(R.string.home), style = MaterialTheme.typography.headlineMedium)

        if (uiState.isLoading) {
            CircularProgressIndicator()
        } else if (uiState.error != null) {
            Text("${stringResource(R.string.error_prefix)} ${uiState.error}")
        } else {
            Spacer(modifier = Modifier.height(16.dp))
            Text(stringResource(R.string.accounts_label))
            uiState.conti.forEach {
                Text(stringResource(R.string.list_item_prefix, it.nome))
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(stringResource(R.string.categories_label))
            uiState.categorie.forEach {
                Text(stringResource(R.string.list_item_prefix, it.nome))
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.all_transactions))
                TextButton(onClick = onVediTutteTransazioni) {
                    Text(stringResource(R.string.see_all_button))
                }
            }
            transazioniState.transazioni
                .sortedByDescending { it.data }
                .take(3)
                .forEach {
                    Text(stringResource(R.string.list_item_prefix, "${it.categoriaId}: ${it.importo}"))
                }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = {
            viewModelUtente.signOut()
            onLogout()
        }) {
            Text(stringResource(R.string.logout))
        }
    }
}