package com.francesco.trackthat.caratteristiche.onboarding.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.francesco.trackthat.R
import androidx.navigation.NavController
import com.francesco.trackthat.caratteristiche.onboarding.data.viewModel.ViewModelOnboarding
import com.francesco.trackthat.navigation.Schermate
import kotlinx.coroutines.launch

@Composable
fun SchermataDiOnboarding(
    navController: NavController,
    viewModel: ViewModelOnboarding = viewModel()
) {
    val pagerState = rememberPagerState(initialPage = 0, initialPageOffsetFraction = 0f) { 3 }
    val dati = viewModel.dati.value
    val scope = rememberCoroutineScope()

    Box(Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            when (page) {
                0 -> StepAvatar(
                    avatarUri = dati.avatarUri,
                    onAvatarChange = { uri -> viewModel.aggiornaAvatar(uri) }
                )
                1 -> StepConti(
                    conti = dati.conti,
                    onContiChange = { conti -> viewModel.aggiornaConti(conti) }
                )
                2 -> StepCategorie(
                    categorie = dati.categorie,
                    onCategorieChange = { categorie -> viewModel.aggiornaCategorie(categorie) }
                )
            }
        }

        // Bottoni avanti/indietro e salvataggio finale
        Row(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (pagerState.currentPage > 0) {
                Button(onClick = {
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                }) {
                    Text(stringResource(R.string.back))
                }
            }
            Spacer(Modifier.weight(1f))
            if (pagerState.currentPage < 2) {
                Button(onClick = {
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                }) {
                    Text(stringResource(R.string.next))
                }
            } else {
                Button(
                    onClick = {
                        viewModel.completaOnboarding(
                            onComplete = {
                                navController.navigate(Schermate.Home.route) {
                                    popUpTo(Schermate.Login.route) { inclusive = true }
                                }
                            },
                            onError = { /* Gestisci errore se necessario */ }
                        )
                    }
                ) {
                    Text(stringResource(R.string.confirm))
                }
            }
        }
    }
}
