package com.francesco.trackthat.caratteristiche.impostazioni.ui

import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.francesco.trackthat.R
import com.francesco.trackthat.caratteristiche.autenticazione.data.viewModel.ViewModelUtente
import com.francesco.trackthat.caratteristiche.common.ui.CampoInput

@OptIn(ExperimentalMaterial3Api::class)
/**
 * Schermata per la modifica del profilo utente
 * @param viewModelUtente ViewModel per la gestione del profilo utente
 * @param onBack Callback eseguito per tornare alla schermata precedente
 */
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ModificaProfiloScreen(
    viewModelUtente: ViewModelUtente,
    onBack: () -> Unit,
) {
    val profilo = viewModelUtente.profiloUtente
    var nome by remember { mutableStateOf(profilo?.nome ?: "") }
    var cognome by remember { mutableStateOf(profilo?.cognome ?: "") }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.getDefault()) }
    var data by remember {
        val dateStr = profilo?.dataDiNascita ?: ""
        mutableStateOf(
            if (dateStr.isNotBlank()) {
                try { LocalDate.parse(dateStr, dateFormatter) }
                catch (_: Exception) { LocalDate.now().minusYears(25) }
            } else LocalDate.now().minusYears(25)
        )
    }
    var mostraDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = data.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    )
    var avatarUri by remember { mutableStateOf<Any?>(profilo?.avatarUri) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showSuccessAnimation by remember { mutableStateOf(false) }

    // 🎨 Stili condivisi
    val cardShape = RoundedCornerShape(18.dp)
    val cardElevation = CardDefaults.cardElevation(defaultElevation = 6.dp) // ombra morbida

    // Animazione per il pulsante Salva
    val saveButtonScale by animateFloatAsState(
        targetValue = if (showSuccessAnimation) 1.04f else 1f,
        animationSpec = tween(250), label = ""
    )

    // Galleria picker
    val context = LocalContext.current
    val pickImageLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) avatarUri = uri
    }

    // Auto-hide success + back
    LaunchedEffect(showSuccessAnimation) {
        if (showSuccessAnimation) {
            kotlinx.coroutines.delay(500)
            showSuccessAnimation = false
            onBack()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.edit_profile)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.go_back)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(16.dp))

            // Header profilo
            Card(
                shape = cardShape,
                modifier = Modifier.fillMaxWidth(),
                elevation = cardElevation,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        // Avatar
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .background(
                                    if (avatarUri != null) Color.Transparent
                                    else MaterialTheme.colorScheme.primaryContainer
                                )
                                .clickable { pickImageLauncher.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            if (avatarUri != null) {
                                AsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(avatarUri)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = stringResource(R.string.user_avatar),
                                    modifier = Modifier
                                        .size(100.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Text(
                                    text = initials(nome, cognome),
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        if (avatarUri != null) {
                            IconButton(
                                onClick = { showDeleteDialog = true },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 8.dp, y = (-8).dp)
                                    .background(MaterialTheme.colorScheme.error, CircleShape)
                                    .size(32.dp)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = stringResource(R.string.delete),
                                    tint = MaterialTheme.colorScheme.onError,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = if (nome.isNotBlank() || cognome.isNotBlank()) "$nome $cognome".trim()
                        else stringResource(R.string.profile),
                        style = MaterialTheme.typography.headlineSmall
                    )

                    profilo?.email?.let { email ->
                        Text(
                            text = email,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Dati personali
            Card(
                shape = cardShape,
                modifier = Modifier.fillMaxWidth(),
                elevation = cardElevation,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {

                    CampoInput(
                        label = stringResource(R.string.name),
                        value = nome,
                        onValueChange = { nome = it },
                        placeholder = stringResource(R.string.enter_name),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    CampoInput(
                        label = stringResource(R.string.surname),
                        value = cognome,
                        onValueChange = { cognome = it },
                        placeholder = stringResource(R.string.enter_surname),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    CampoInput(
                        label = stringResource(R.string.birth_date),
                        value = data.format(dateFormatter),
                        onClick = { mostraDatePicker = true },
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
            }

            // Pulsante Salva
            Button(
                onClick = {
                    showSuccessAnimation = true
                    profilo?.let {
                        viewModelUtente.updateUserProfile(
                            it.copy(
                                nome = nome,
                                cognome = cognome,
                                dataDiNascita = data.format(dateFormatter),
                                avatarUri = avatarUri?.toString()
                            )
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .graphicsLayer(scaleX = saveButtonScale, scaleY = saveButtonScale),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (showSuccessAnimation) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.success))
                } else {
                    Text(stringResource(R.string.save))
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    // Dialog eliminazione foto
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = {
                Text(text = stringResource(R.string.delete_photo), style = MaterialTheme.typography.headlineSmall)
            },
            text = {
                Text(text = stringResource(R.string.delete_profile_photo_message), style = MaterialTheme.typography.bodyMedium)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        avatarUri = null
                        showDeleteDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
            shape = RoundedCornerShape(16.dp)
        )
    }

    // DatePicker dialog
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

// Iniziali: "Francesco Mattone" -> "FM"
private fun initials(nome: String?, cognome: String?): String {
    val n = nome?.firstOrNull()?.uppercaseChar()?.toString() ?: ""
    val c = cognome?.firstOrNull()?.uppercaseChar()?.toString() ?: ""
    return (n + c).takeIf { it.isNotBlank() } ?: "U"
}
