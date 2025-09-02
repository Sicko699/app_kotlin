package com.francesco.trackthat.caratteristiche.obiettivi.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.francesco.trackthat.R
import com.francesco.trackthat.caratteristiche.autenticazione.data.viewModel.ViewModelUtente
import com.francesco.trackthat.caratteristiche.obiettivi.data.viewModel.ViewModelObiettiviRisparmio
import com.francesco.trackthat.caratteristiche.home.data.viewModel.ViewModelHome
import com.francesco.trackthat.caratteristiche.common.ui.components.ObiettiviWidgetContent
import com.francesco.trackthat.caratteristiche.data.model.ObiettivoRisparmio
import com.francesco.trackthat.caratteristiche.common.ui.components.GoalCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaObiettiviScreen(
    viewModelUtente: ViewModelUtente,
    viewModelObiettiviRisparmio: ViewModelObiettiviRisparmio,
    viewModelHome: ViewModelHome,
    onBack: () -> Unit
) {
    val userId = viewModelUtente.utenteCorrente?.uid ?: return
    val obiettiviState by viewModelObiettiviRisparmio.uiState.collectAsState()
    val homeState by viewModelHome.uiState.collectAsState()

    LaunchedEffect(userId) {
        viewModelObiettiviRisparmio.inizializzaConFlow(userId)
        viewModelHome.caricaDati(userId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        stringResource(R.string.savings_goals),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }
            
            // Sezione obiettivi non completati
            val obiettiviNonCompletati = obiettiviState.obiettivi.filter { 
                (it.importoAttuale / it.importoTarget) < 1.0 
            }
            
            if (obiettiviNonCompletati.isNotEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.active_goals),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                
                items(obiettiviNonCompletati) { obiettivo ->
                    GoalCard(obiettivo) { 
                        // TODO: Implementare allocazione fondi
                    }
                }
            }
            
            // Sezione obiettivi completati
            val obiettiviCompletati = obiettiviState.obiettivi.filter { 
                (it.importoAttuale / it.importoTarget) >= 1.0 
            }
            
            if (obiettiviCompletati.isNotEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.completed_goals),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                
                items(obiettiviCompletati) { obiettivo ->
                    GoalCard(obiettivo) { 
                        // Gli obiettivi completati non hanno il bottone Alloca
                    }
                }
            }
            
            // Empty state se non ci sono obiettivi
            if (obiettiviState.obiettivi.isEmpty() && !obiettiviState.isLoading) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = LocalContext.current.getString(R.string.no_goals),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.create_first_goal_description),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            
            // Bottone per aggiungere nuovo obiettivo
            item {
                Card(
                    onClick = { 
                        // TODO: Implementare aggiunta obiettivo
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            stringResource(R.string.add_new_goal),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}