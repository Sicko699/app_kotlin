package com.francesco.trackthat.caratteristiche.impostazioni.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.francesco.trackthat.R
import com.francesco.trackthat.caratteristiche.autenticazione.data.viewModel.ViewModelUtente
import com.francesco.trackthat.caratteristiche.categorie.data.viewModel.ViewModelCategorie
import com.francesco.trackthat.caratteristiche.data.model.Categoria
import com.francesco.trackthat.caratteristiche.data.model.Sottocategoria
import com.francesco.trackthat.caratteristiche.common.ui.cards.CategoriaCard
import com.francesco.trackthat.caratteristiche.common.dialogs.CategoriaDialog
import com.francesco.trackthat.caratteristiche.common.dialogs.SottocategoriaDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestioneCategorieScreen(
    viewModelUtente: ViewModelUtente,
    viewModelCategorie: ViewModelCategorie,
    onBack: () -> Unit
) {
    val userId = viewModelUtente.utenteCorrente?.uid ?: return
    val uiState by viewModelCategorie.uiState.collectAsState()

    LaunchedEffect(userId) { viewModelCategorie.caricaCategorie(userId) }

    var nuovaCategoria by remember { mutableStateOf(false) }
    var categoriaDaModificare by remember { mutableStateOf<Categoria?>(null) }
    var categoriaPerSottocategoria by remember { mutableStateOf<Categoria?>(null) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.manage_categories)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { nuovaCategoria = true }) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_category_content_desc))
            }
        }
    ) { padding ->
        when {
            uiState.isLoading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            uiState.error != null -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("${stringResource(R.string.error_prefix)} ${uiState.error}")
                }
            }
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Header migliorato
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
                                Icons.Default.Category,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    stringResource(R.string.your_categories),
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    if (uiState.categorie.isEmpty()) stringResource(R.string.no_categories_configured) else stringResource(R.string.categories_count_format).format(uiState.categorie.size),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }

                    // Lista categorie o messaggio vuoto
                    if (uiState.categorie.isEmpty()) {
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
                                    Icons.Default.Palette,
                                    contentDescription = null,
                                    modifier = Modifier.size(64.dp),
                                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    stringResource(R.string.no_categories_yet),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    stringResource(R.string.create_categories_message),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                                OutlinedButton(
                                    onClick = { nuovaCategoria = true },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(stringResource(R.string.create_first_category))
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(uiState.categorie) { categoria ->
                                CategoriaCard(
                                    categoria = categoria,
                                    onEdit = { categoriaDaModificare = categoria },
                                    onDelete = { viewModelCategorie.eliminaCategoria(userId, categoria.id) },
                                    onAddSub = { categoriaPerSottocategoria = categoria },
                                    onDeleteSub = { sub -> viewModelCategorie.eliminaSottocategoria(userId, categoria, sub) }
                                )
                            }
                            item {
                                Spacer(modifier = Modifier.height(80.dp)) // spazio per il FAB
                            }
                        }
                    }
                }
            }
        }
    }

    if (nuovaCategoria) {
        CategoriaDialog(
            onConferma = { nome, icona, colore ->
                val nuova = Categoria(nome = nome, icona = icona, coloreIcona = colore)
                viewModelCategorie.aggiungiCategoria(userId, nuova)
                nuovaCategoria = false
            },
            onAnnulla = { nuovaCategoria = false }
        )
    }

    if (categoriaDaModificare != null) {
        CategoriaDialog(
            prefillNome = categoriaDaModificare!!.nome,
            prefillIcon = categoriaDaModificare!!.icona,
            prefillColor = categoriaDaModificare!!.coloreIcona,
            onConferma = { nome, icona, colore ->
                viewModelCategorie.aggiornaCategoria(
                    userId,
                    categoriaDaModificare!!.copy(nome = nome, icona = icona, coloreIcona = colore)
                )
                categoriaDaModificare = null
            },
            onAnnulla = { categoriaDaModificare = null }
        )
    }

    if (categoriaPerSottocategoria != null) {
        SottocategoriaDialog(
            onConferma = { nome ->
                val nuova = Sottocategoria(id = categoriaPerSottocategoria!!.sottocategorie.size.toString(), nome = nome)
                viewModelCategorie.aggiungiSottocategoria(userId, categoriaPerSottocategoria!!, nuova)
                categoriaPerSottocategoria = null
            },
            onAnnulla = { categoriaPerSottocategoria = null }
        )
    }
}


