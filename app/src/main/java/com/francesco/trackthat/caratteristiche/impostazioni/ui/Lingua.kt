package com.francesco.trackthat.caratteristiche.impostazioni.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.francesco.trackthat.R
import com.francesco.trackthat.caratteristiche.impostazioni.data.repository.Language
import com.francesco.trackthat.caratteristiche.impostazioni.data.repository.LanguageRepository
import com.francesco.trackthat.caratteristiche.impostazioni.data.viewModel.LanguageViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LinguaScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val languageRepository = remember { LanguageRepository(context) }
    val viewModel = remember { LanguageViewModel(languageRepository) }
    val uiState by viewModel.uiState.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        context.getString(R.string.select_language),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = context.getString(R.string.back))
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            items(uiState.languages) { language ->
                LanguageCard(
                    language = language,
                    isSelected = uiState.selectedLanguage == language.code,
                    onClick = { viewModel.selectLanguage(language.code) }
                )
            }
            
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
    
    if (uiState.showRestartDialog) {
        RestartDialog(
            onDismiss = { viewModel.dismissRestartDialog() }
        )
    }
}

@Composable
private fun LanguageCard(
    language: Language,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) 
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
            else 
                MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            1.dp, 
            if (isSelected) 
                MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
            else 
                MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = language.flag,
                style = MaterialTheme.typography.headlineMedium
            )
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when (language.code) {
                        LanguageRepository.LANGUAGE_ITALIAN -> stringResource(R.string.language_italian)
                        LanguageRepository.LANGUAGE_ENGLISH -> stringResource(R.string.language_english)
                        else -> language.name
                    },
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = when (language.code) {
                        LanguageRepository.LANGUAGE_ITALIAN -> stringResource(R.string.italian)
                        LanguageRepository.LANGUAGE_ENGLISH -> stringResource(R.string.english)
                        else -> language.name
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            if (isSelected) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun RestartDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(context.getString(R.string.done))
            }
        },
        title = {
            Text(context.getString(R.string.language_changed))
        },
        text = {
            Text(context.getString(R.string.restart_required))
        }
    )
}
