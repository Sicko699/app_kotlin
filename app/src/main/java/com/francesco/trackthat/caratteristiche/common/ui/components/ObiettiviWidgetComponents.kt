package com.francesco.trackthat.caratteristiche.common.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Euro
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import com.francesco.trackthat.R
import com.francesco.trackthat.caratteristiche.data.model.Conto
import com.francesco.trackthat.caratteristiche.data.model.ObiettivoRisparmio
import com.francesco.trackthat.caratteristiche.obiettivi.data.viewModel.ObiettiviRisparmioUiState
import com.francesco.trackthat.caratteristiche.utils.colorToHex
import com.francesco.trackthat.caratteristiche.common.dialogs.IconPickerDialog
import com.francesco.trackthat.caratteristiche.utils.hexToColor
import com.francesco.trackthat.caratteristiche.utils.iconNameToImage
import com.francesco.trackthat.caratteristiche.utils.imageToIconName
import com.francesco.trackthat.caratteristiche.common.ui.CampoInput
import com.francesco.trackthat.caratteristiche.common.dialogs.ColorPickerDialog

@Composable
fun ObiettiviWidgetContent(
    obiettiviState: ObiettiviRisparmioUiState,
    conti: List<Conto>,
    onAdd: (String, Double, String, String) -> Unit,
    onAllocate: (ObiettivoRisparmio, String, Double) -> Unit,
    onViewAll: (() -> Unit)? = null
) {
    var showAdd by remember { mutableStateOf(false) }
    var allocateFor by remember { mutableStateOf<ObiettivoRisparmio?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (obiettiviState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
            }
        } else {
            // Filtra obiettivi non completati e prendi max 3 per il widget home
            val obiettiviNonCompletati = obiettiviState.obiettivi.filter { 
                (it.importoAttuale / it.importoTarget) < 1.0 
            }
            val obiettiviDaMostrare = if (onViewAll != null) {
                obiettiviNonCompletati.take(3) // Widget home: max 3
            } else {
                obiettiviNonCompletati // Schermata dedicata: tutti
            }
            
            if (obiettiviDaMostrare.isEmpty()) {
                // Empty state
                EmptyStateCard(onAddClick = { showAdd = true })
            } else {
                // Goals list
                obiettiviDaMostrare.forEach { obiettivo ->
                    GoalCard(obiettivo) { allocateFor = obiettivo }
                }
                
                // Bottoni in fondo
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Bottone "Vedi tutti" solo se nel widget home e ci sono più di 3 obiettivi
                    if (onViewAll != null && obiettiviNonCompletati.size > 3) {
                        OutlinedButton(
                            onClick = onViewAll,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text(
                                stringResource(R.string.see_all_goals),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                    
                    // Add button
                    Card(
                        onClick = { showAdd = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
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
                                contentDescription = stringResource(R.string.new_goal),
                                modifier = Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                LocalContext.current.getString(R.string.new_goal),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        ObiettivoDialog(onConferma = { n, t, i, c ->
            onAdd(n, t, i, c)
            showAdd = false
        }, onAnnulla = { showAdd = false })
    }

    if (allocateFor != null) {
        AllocaFondiDialog(
            obiettivo = allocateFor!!,
            conti = conti,
            onConferma = { contoId, imp ->
                onAllocate(allocateFor!!, contoId, imp)
                allocateFor = null
            },
            onAnnulla = { allocateFor = null }
        )
    }
}

@Composable
fun GoalCard(obiettivo: ObiettivoRisparmio, onAllocate: () -> Unit) {
    val progress = (obiettivo.importoAttuale / obiettivo.importoTarget).toFloat().coerceIn(0f, 1f)
    val isCompleted = progress >= 1f
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) 
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
            else 
                MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            1.dp, 
            if (isCompleted) 
                MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
            else 
                MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconWithBg(
                    icon = iconNameToImage(obiettivo.icona),
                    bgColor = hexToColor(obiettivo.coloreIcona),
                    iconColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(40.dp)
                )
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = obiettivo.nome,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isCompleted) 
                            LocalContext.current.getString(R.string.goal_completed)
                        else 
                            LocalContext.current.getString(R.string.in_progress),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isCompleted) 
                            MaterialTheme.colorScheme.primary 
                        else 
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                if (!isCompleted) {
                    FilledTonalButton(
                        onClick = onAllocate,
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text(
                            LocalContext.current.getString(R.string.allocate),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
            
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = LocalContext.current.getString(R.string.progress, (progress * 100).toInt()),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "€${String.format("%.2f", obiettivo.importoAttuale)} / €${String.format("%.2f", obiettivo.importoTarget)}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (isCompleted) 
                        MaterialTheme.colorScheme.primary 
                    else 
                        MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun EmptyStateCard(onAddClick: () -> Unit) {
    Card(
        onClick = onAddClick,
        modifier = Modifier.fillMaxWidth(),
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconWithBg(
                icon = iconNameToImage("Savings"),
                bgColor = MaterialTheme.colorScheme.primary,
                iconColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = LocalContext.current.getString(R.string.no_goals),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = LocalContext.current.getString(R.string.tap_to_add_goal),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ObiettivoDialog(
    onConferma: (String, Double, String, String) -> Unit,
    onAnnulla: () -> Unit
) {
    val context = LocalContext.current
    var nome by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("") }
    var icona by remember { mutableStateOf(iconNameToImage("Savings")) }
    var colore by remember { mutableStateOf(hexToColor("#B0BEC5")) }
    var showIconPicker by remember { mutableStateOf(false) }
    var showColorPicker by remember { mutableStateOf(false) }
    var errore by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onAnnulla) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.new_goal_title),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.create_goal_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onAnnulla) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = stringResource(R.string.close),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Preview card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconWithBg(
                            icon = icona,
                            bgColor = colore,
                            iconColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(40.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (nome.isBlank()) stringResource(R.string.goal_name_placeholder) else nome,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = if (nome.isBlank()) 
                                    MaterialTheme.colorScheme.onSurfaceVariant 
                                else 
                                    MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (target.isBlank()) 
                                    "€0.00" 
                                else 
                                    "€${target.replace(",", ".")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Form inputs
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = nome,
                        onValueChange = { nome = it },
                        label = { Text(stringResource(R.string.goal_name)) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Flag,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        isError = errore != null && nome.isBlank()
                    )

                    OutlinedTextField(
                        value = target,
                        onValueChange = { target = it },
                        label = { Text(stringResource(R.string.goal_target_amount)) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Euro,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        isError = errore != null && target.isNotBlank() && target.replace(",", ".").toDoubleOrNull() == null
                    )

                    // Customization options
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Card(
                            onClick = { showIconPicker = true },
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    icona,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    stringResource(R.string.icon),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Card(
                            onClick = { showColorPicker = true },
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IconWithBg(
                                    icon = Icons.Default.Palette,
                                    bgColor = colore,
                                    iconColor = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    stringResource(R.string.color),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    if (errore != null) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f))
                        ) {
                            Text(
                                text = errore!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End)
                ) {
                    OutlinedButton(
                        onClick = onAnnulla,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(stringResource(R.string.cancel))
                    }
                    
                    Button(
                        onClick = {
                            errore = null
                            val t = target.replace(",", ".").toDoubleOrNull()
                            when {
                                nome.isBlank() -> errore = context.getString(R.string.enter_goal_name_error)
                                target.isBlank() -> errore = context.getString(R.string.enter_goal_amount_error)
                                t == null || t <= 0 -> errore = context.getString(R.string.invalid_goal_amount_error)
                                else -> onConferma(nome.trim(), t, imageToIconName(icona), colorToHex(colore))
                            }
                        },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(stringResource(R.string.create_goal))
                    }
                }
            }
        }
    }

    if (showIconPicker) {
        IconPickerDialog(onPick = { icona = it; showIconPicker = false }, onDismiss = { showIconPicker = false })
    }
    if (showColorPicker) {
        ColorPickerDialog(onPick = { colore = it; showColorPicker = false }, onDismiss = { showColorPicker = false })
    }
}

@Composable
fun AllocaFondiDialog(
    obiettivo: ObiettivoRisparmio,
    conti: List<Conto>,
    onConferma: (String, Double) -> Unit,
    onAnnulla: () -> Unit
) {
    val context = LocalContext.current
    var importo by remember { mutableStateOf("") }
    var contoId by remember { mutableStateOf<String?>(null) }
    var expandedConto by remember { mutableStateOf(false) }
    var campoContoWidth by remember { mutableStateOf(0) }
    val density = LocalDensity.current
    var errore by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onAnnulla) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Header con obiettivo
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.allocate_funds),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.allocate_funds_for, obiettivo.nome),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onAnnulla) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = stringResource(R.string.close),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Goal info card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconWithBg(
                            icon = iconNameToImage(obiettivo.icona),
                            bgColor = hexToColor(obiettivo.coloreIcona),
                            iconColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(32.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = obiettivo.nome,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "€${String.format("%.2f", obiettivo.importoAttuale)} / €${String.format("%.2f", obiettivo.importoTarget)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Form inputs
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = importo,
                        onValueChange = { importo = it },
                        label = { Text(stringResource(R.string.amount_to_allocate)) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Euro,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        isError = errore != null && importo.isNotBlank()
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentSize(Alignment.TopStart)
                    ) {
                        CampoInput(
                            label = stringResource(R.string.account),
                            value = conti.firstOrNull { it.id == contoId }?.let { "${it.nome} (€${String.format("%.2f", it.saldo)})" } ?: "",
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
                            conti.forEach { conto ->
                                DropdownMenuItem(
                                    text = { 
                                        Column {
                                            Text(
                                                conto.nome,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = FontWeight.Medium
                                                )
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

                    if (errore != null) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f))
                        ) {
                            Text(
                                text = errore!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End)
                ) {
                    OutlinedButton(
                        onClick = onAnnulla,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(stringResource(R.string.cancel))
                    }
                    
                    Button(
                        onClick = {
                            errore = null
                            val imp = importo.replace(",", ".").toDoubleOrNull()
                            when {
                                importo.isBlank() -> errore = context.getString(R.string.enter_amount_error)
                                imp == null || imp <= 0 -> errore = context.getString(R.string.invalid_amount_error)
                                contoId == null -> errore = context.getString(R.string.select_account_error)
                                else -> onConferma(contoId!!, imp)
                            }
                        },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(stringResource(R.string.allocate_funds_button))
                    }
                }
            }
        }
    }
}
