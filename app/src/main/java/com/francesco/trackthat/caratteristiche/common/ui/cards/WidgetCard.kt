package com.francesco.trackthat.caratteristiche.common.ui.cards

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.francesco.trackthat.R
import com.francesco.trackthat.caratteristiche.utils.iconNameToImage
import com.francesco.trackthat.caratteristiche.data.model.Categoria
import com.francesco.trackthat.caratteristiche.data.model.Conto
import com.francesco.trackthat.caratteristiche.data.model.ObiettivoRisparmio
import com.francesco.trackthat.caratteristiche.data.model.Transazione
import com.francesco.trackthat.caratteristiche.common.ui.components.ObiettiviWidgetContent
import com.francesco.trackthat.caratteristiche.common.ui.charts.PieChartSlice
import com.francesco.trackthat.caratteristiche.common.ui.charts.PieChartWithLegend
import com.francesco.trackthat.caratteristiche.home.data.viewModel.HomeUiState
import com.francesco.trackthat.caratteristiche.home.ui.WidgetType
import com.francesco.trackthat.caratteristiche.obiettivi.data.viewModel.ObiettiviRisparmioUiState
import com.francesco.trackthat.caratteristiche.transazioni.data.viewModel.TransazioniUiState
import com.francesco.trackthat.caratteristiche.utils.hexToColor
import java.time.LocalDate
import java.time.YearMonth

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun WidgetCard(
    tipo: WidgetType,
    homeState: HomeUiState,
    transazioniState: TransazioniUiState,
    obiettiviRisparmioState: ObiettiviRisparmioUiState,
    categorie: List<Categoria>,
    conti: List<Conto>,
    modifier: Modifier = Modifier,
    onVediTutteTransazioni: () -> Unit,
    onVediTuttiObiettivi: () -> Unit,
    onRimuovi: (WidgetType) -> Unit,
    onAddGoal: (String, Double, String, String) -> Unit,
    onAllocate: (ObiettivoRisparmio, String, Double) -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Box {
            IconButton(
                onClick = { onRimuovi(tipo) },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
            ) {
                Icon(
                    Icons.Default.Close, 
                    contentDescription = stringResource(R.string.remove),
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            Column(Modifier.padding(20.dp)) {
                Text(
                    text = stringResource(tipo.titoloRes), 
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(16.dp))
                when (tipo) {
                    WidgetType.SALDO_TOTALE -> SaldoTotaleWidget(homeState, transazioniState)
                    WidgetType.ULTIME_TRANSAZIONI -> UltimeTransazioniWidget(homeState, transazioniState, categorie, onVediTutteTransazioni, obiettiviRisparmioState)
                    WidgetType.SPESE_PER_CATEGORIA -> SpesePerCategoriaWidget(
                        categorie = homeState.categorie,
                        transazioni = transazioniState.transazioni
                    )
                    WidgetType.OBIETTIVI_RISPARMIO -> ObiettiviWidgetContent(
                        obiettiviState = obiettiviRisparmioState,
                        conti = homeState.conti,
                        onAdd = onAddGoal,
                        onAllocate = onAllocate,
                        onViewAll = onVediTuttiObiettivi
                    )
                    WidgetType.GRAFICO_TORTA_SPESE -> GraficoTortaWidget(homeState, transazioniState)
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun SaldoTotaleWidget(homeState: HomeUiState, transazioniState: TransazioniUiState) {
    val totale = homeState.conti.sumOf { it.saldo }
    val meseCorrente = YearMonth.now()
    val transMese = transazioniState.transazioni.filter {
        runCatching { YearMonth.from(LocalDate.parse(it.data)) == meseCorrente }.getOrDefault(false)
    }
    val entrate = transMese.filter { it.importo > 0 }.sumOf { it.importo }
    val uscite = transMese.filter { it.importo < 0 }.sumOf { -it.importo }
    
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Saldo principale con design più prominente
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    stringResource(R.string.widget_total_balance),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    String.format("€%.2f", totale),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        
        // Statistiche mensili con design migliorato
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        stringResource(R.string.income_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "+€${String.format("%.2f", entrate)}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        stringResource(R.string.expenses_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    Text(
                        "-€${String.format("%.2f", uscite)}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun UltimeTransazioniWidget(
    homeState: HomeUiState,
    transazioniState: TransazioniUiState,
    categorie: List<Categoria>,
    onVediTutteTransazioni: () -> Unit,
    obiettiviState: ObiettiviRisparmioUiState
) {
    val transazioni = transazioniState.transazioni
        .sortedByDescending { it.timestamp }
        .take(3)
        
    if (transazioni.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                stringResource(R.string.no_recent_transactions_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
        return
    }
        
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        transazioni.forEach { transazione ->
            val categoria = if (transazione.obiettivoId.isNotBlank()) {
                val obiettivo = obiettiviState.obiettivi.find { it.id == transazione.obiettivoId }
                if (obiettivo != null) {
                    Categoria(
                        id = obiettivo.id,
                        nome = obiettivo.nome,
                        icona = obiettivo.icona,
                        coloreIcona = obiettivo.coloreIcona
                    )
                } else {
                    categorie.find { it.id == transazione.categoriaId } ?: Categoria(nome = stringResource(R.string.unknown_category))
                }
            } else {
                categorie.find { it.id == transazione.categoriaId } ?: Categoria(nome = "Sconosciuta")
            }
            val sottocategoria = categoria.sottocategorie.find { it.id == transazione.sottocategoriaId }
            val contoOrigine = if (transazione.tipo == "Trasf.") {
                homeState.conti.find { it.id == transazione.contoId }?.nome
            } else null
            val contoDest = if (transazione.tipo == "Trasf.") {
                homeState.conti.find { it.id == transazione.contoDestId }?.nome
            } else null
            
            TransazioneCard(
                transazione = transazione,
                categoria = categoria,
                sottocategoria = sottocategoria,
                contoOrigine = contoOrigine,
                contoDestinazione = contoDest,
                modifier = Modifier.fillMaxWidth()
            )
        }
        
        OutlinedButton(
            onClick = onVediTutteTransazioni,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Text(
                stringResource(R.string.see_all_transactions),
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
fun SpesePerCategoriaWidget(
    categorie: List<Categoria>,
    transazioni: List<Transazione>
) {
    // Stato per gestire l'espansione delle categorie
    var categorieEspanse by remember { mutableStateOf(setOf<String>()) }
    
    val spesePerCategoria = transazioni
        .filter { it.importo < 0 }
        .groupBy { it.categoriaId }
        .mapValues { entry -> entry.value.sumOf { -it.importo } }
        .filter { it.value > 0 }

    // Calcola spese per sottocategoria
    val spesePerSottocategoria = transazioni
        .filter { it.importo < 0 && it.sottocategoriaId.isNotBlank() }
        .groupBy { "${it.categoriaId}-${it.sottocategoriaId}" }
        .mapValues { entry -> entry.value.sumOf { -it.importo } }
        .filter { it.value > 0 }

    val categorieConSpese = categorie.filter { spesePerCategoria.containsKey(it.id) }
        .sortedByDescending { spesePerCategoria[it.id] ?: 0.0 }

    if (categorieConSpese.isEmpty()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    stringResource(R.string.no_expenses_recorded_message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        categorieConSpese.forEach { categoria ->
            val totale = spesePerCategoria[categoria.id] ?: 0.0
            val hasSottocategorie = categoria.sottocategorie.isNotEmpty() && 
                categoria.sottocategorie.any { sub -> 
                    spesePerSottocategoria["${categoria.id}-${sub.id}"] != null 
                }
            val isEspansa = categorieEspanse.contains(categoria.id)
            
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column {
                    // Riga principale della categoria
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (hasSottocategorie) 
                                    Modifier.clickable {
                                        categorieEspanse = if (isEspansa) {
                                            categorieEspanse - categoria.id
                                        } else {
                                            categorieEspanse + categoria.id
                                        }
                                    }
                                else Modifier
                            )
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(
                                    hexToColor(categoria.coloreIcona),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = iconNameToImage(categoria.icona),
                                contentDescription = categoria.nome,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                categoria.nome,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (hasSottocategorie) {
                                Text(
                                    if (isEspansa) stringResource(R.string.tap_to_collapse_text) else stringResource(R.string.tap_to_expand_text),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }
                        Text(
                            "€${String.format("%.2f", totale)}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.error
                        )
                        if (hasSottocategorie) {
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = if (isEspansa) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = if (isEspansa) stringResource(R.string.collapse_action) else stringResource(R.string.expand_action),
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    
                    // Sottocategorie espanse
                    if (isEspansa && hasSottocategorie) {
                        Column {
                            categoria.sottocategorie.forEach { sottocategoria ->
                                val spesaSub = spesePerSottocategoria["${categoria.id}-${sottocategoria.id}"]
                                if (spesaSub != null && spesaSub > 0.0) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 44.dp, end = 12.dp, bottom = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .background(
                                                    hexToColor(categoria.coloreIcona).copy(alpha = 0.7f),
                                                    shape = CircleShape
                                                )
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            sottocategoria.nome,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            "€${String.format("%.2f", spesaSub)}",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                                            ),
                                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun GraficoTortaWidget(homeState: HomeUiState, transazioniState: TransazioniUiState) {
    val spesePerCategoria =
        transazioniState.transazioni
            .filter { it.importo < 0 }
            .groupBy { it.categoriaId }
            .mapValues { entry -> entry.value.sumOf { -it.importo } }

    val slices = homeState.categorie.mapNotNull { categoria ->
        val totale = spesePerCategoria[categoria.id] ?: 0.0
        if (totale == 0.0) null
        else PieChartSlice(
            label = categoria.nome,
            value = totale.toFloat(),
            color = hexToColor(categoria.coloreIcona)
        )
    }

    if (slices.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                stringResource(R.string.no_data_to_display_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
        return
    }

    PieChartWithLegend(
        data = slices,
        modifier = Modifier.fillMaxWidth(),
        chartSize = 160.dp,
        showPercentages = true,
        showValues = false,
        strokeWidth = 0.dp,
        strokeColor = Color.Transparent,
        useCard = false
    )
}
