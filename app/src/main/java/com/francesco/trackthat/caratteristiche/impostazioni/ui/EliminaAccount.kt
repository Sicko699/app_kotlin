package com.francesco.trackthat.caratteristiche.impostazioni.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.francesco.trackthat.R
import com.francesco.trackthat.caratteristiche.autenticazione.data.viewModel.ViewModelUtente

@Composable
fun EliminaAccountScreen(
    viewModelUtente: ViewModelUtente,
    onAccountDeleted: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(R.string.delete_account))
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.operation_irreversible))
        Row(modifier = Modifier.padding(top = 16.dp)) {
            Button(onClick = {
                viewModelUtente.eliminaAccount()
                onAccountDeleted()
            }) { Text(stringResource(R.string.ok)) }
            Spacer(Modifier.width(8.dp))
            Button(onClick = onBack) { Text(stringResource(R.string.cancel)) }
        }
    }
}
