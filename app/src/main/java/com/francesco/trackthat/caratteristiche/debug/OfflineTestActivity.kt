package com.francesco.trackthat.caratteristiche.debug

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.francesco.trackthat.caratteristiche.data.DatabaseManager
import com.francesco.trackthat.caratteristiche.data.model.Transazione
import com.francesco.trackthat.caratteristiche.transazioni.data.repository.TransazioniRepositoryUnified
import com.francesco.trackthat.caratteristiche.transazioni.data.datasource.TransazioniLocalDataSource
import com.francesco.trackthat.caratteristiche.transazioni.data.datasource.TransazioniRemoteDataSource
import com.francesco.trackthat.caratteristiche.conti.data.datasource.ContiLocalDataSource
import com.francesco.trackthat.caratteristiche.transazioni.data.viewModel.ViewModelTransazioniOffline
import com.francesco.trackthat.caratteristiche.utils.NetworkUtils
import com.francesco.trackthat.ui.theme.TrackThatTheme
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class OfflineTestActivity : ComponentActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val database = DatabaseManager.getDatabase(this)
        val repository = TransazioniRepositoryUnified(
            TransazioniLocalDataSource(database.transazioneDao()),
            TransazioniRemoteDataSource(FirebaseFirestore.getInstance()),
            ContiLocalDataSource(database.contoDao()),
            this
        )
        
        setContent {
            TrackThatTheme {
                OfflineTestScreen(repository = repository)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfflineTestScreen(
    repository: TransazioniRepositoryUnified
) {
    val viewModel: ViewModelTransazioniOffline = viewModel {
        ViewModelTransazioniOffline(repository)
    }
    
    val isOnline by NetworkUtils.isConnected.collectAsState()
    val testUserId = "test-user-offline-123" // ID utente di test
    
    val transazioni by viewModel.observeTransazioni(testUserId).collectAsState(
        initial = com.francesco.trackthat.caratteristiche.transazioni.data.viewModel.TransazioniOfflineUiState()
    )
    
    LaunchedEffect(Unit) {
        viewModel.caricaTransazioni(testUserId)
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header con stato connessione
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (isOnline) Color(0xFF4CAF50) else Color(0xFFFF9800)
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isOnline) Icons.Default.CloudQueue else Icons.Default.WifiOff,
                    contentDescription = null,
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isOnline) "ONLINE - Dati sincronizzati" else "OFFLINE - Solo cache locale",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Pulsanti di test
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    val nuovaTransazione = Transazione(
                        importo = (10..100).random().toDouble(),
                        nome = "Test Offline ${System.currentTimeMillis()}",
                        data = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                            .format(Date()),
                        timestamp = System.currentTimeMillis(),
                        tipo = "Spesa",
                        contoId = "test-conto",
                        categoriaId = "test-categoria"
                    )
                    viewModel.aggiungiTransazione(testUserId, nuovaTransazione)
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Aggiungi Test")
            }
            
            Button(
                onClick = {
                    viewModel.syncData(testUserId)
                },
                modifier = Modifier.weight(1f),
                enabled = isOnline
            ) {
                Text("Sync Now")
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Lista transazioni
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Transazioni Offline (${transazioni.transazioni.size})",
                        style = MaterialTheme.typography.titleMedium
                    )
                    
                    if (transazioni.hasPendingSync) {
                        Icon(
                            imageVector = Icons.Default.CloudOff,
                            contentDescription = "Dati da sincronizzare",
                            tint = Color(0xFFFF9800)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                if (transazioni.isLoading) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else if (transazioni.transazioni.isEmpty()) {
                    Text(
                        text = "Nessuna transazione. Aggiungi una transazione di test!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 400.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(transazioni.transazioni) { transazione ->
                            TransazioneTestItem(
                                transazione = transazione,
                                onDelete = { 
                                    viewModel.eliminaTransazione(testUserId, transazione)
                                }
                            )
                        }
                    }
                }
                
                transazioni.error?.let { error ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Errore: $error",
                        color = Color.Red,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Istruzioni di test
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "🧪 Come testare:",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = """
                    1. Aggiungi transazioni ONLINE
                    2. Attiva MODALITÀ AEREO
                    3. Aggiungi altre transazioni OFFLINE  
                    4. Disattiva modalità aereo
                    5. Premi "Sync Now" per sincronizzare
                    """.trimIndent(),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun TransazioneTestItem(
    transazione: Transazione,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transazione.nome,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "€${transazione.importo} - ${transazione.data}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
            
            TextButton(onClick = onDelete) {
                Text("Elimina", color = Color.Red)
            }
        }
    }
}