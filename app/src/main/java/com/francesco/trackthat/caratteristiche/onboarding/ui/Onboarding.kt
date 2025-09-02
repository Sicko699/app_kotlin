package com.francesco.trackthat.caratteristiche.onboarding.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.francesco.trackthat.R
import com.francesco.trackthat.caratteristiche.onboarding.data.viewModel.ViewModelOnboarding

@Composable
fun OnboardingScreen(
    viewModel: ViewModelOnboarding = viewModel(),
    onFinito: () -> Unit
) {
    val step = remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = when(step.value) {
                0 -> stringResource(R.string.welcome_to_trackthat)
                1 -> stringResource(R.string.organize_your_tasks)
                else -> stringResource(R.string.collaborate_with_others)
            },
            style = MaterialTheme.typography.headlineMedium
        )

        Button(
            onClick = {
                if (step.value < 2) {
                    step.value++
                } else {
                    viewModel.completaOnboarding(
                        onComplete = onFinito,
                        onError = { }
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 32.dp)
        ) {
            Text(if (step.value < 2) stringResource(R.string.next) else stringResource(R.string.start))
        }
    }
}
