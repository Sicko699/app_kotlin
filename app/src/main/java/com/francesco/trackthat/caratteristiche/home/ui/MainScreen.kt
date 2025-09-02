package com.francesco.trackthat.caratteristiche.home.ui

import com.francesco.trackthat.caratteristiche.impostazioni.ui.ModificaProfiloScreen
import com.francesco.trackthat.caratteristiche.transazioni.ui.TransazioniScreen
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.francesco.trackthat.caratteristiche.autenticazione.data.viewModel.ViewModelUtente
import com.francesco.trackthat.caratteristiche.home.data.viewModel.ViewModelHome
import com.francesco.trackthat.caratteristiche.conti.ui.ContiScreen
import com.francesco.trackthat.caratteristiche.conti.data.viewModel.ViewModelConti
import com.francesco.trackthat.caratteristiche.home.ui.DynamicHomeScreen
import com.francesco.trackthat.caratteristiche.transazioni.data.viewModel.ViewModelTransazioni
import com.francesco.trackthat.caratteristiche.transazioni.ui.ListaTransazioniScreen
import com.francesco.trackthat.caratteristiche.investimenti.ui.InvestimentiScreen
import com.francesco.trackthat.caratteristiche.investimenti.data.viewModel.ViewModelInvestimenti
import com.francesco.trackthat.caratteristiche.impostazioni.ui.ImpostazioniScreen
import com.francesco.trackthat.caratteristiche.impostazioni.ui.GestioneCategorieScreen
import com.francesco.trackthat.caratteristiche.categorie.data.viewModel.ViewModelCategorie
import com.francesco.trackthat.caratteristiche.impostazioni.ui.LinguaScreen
import com.francesco.trackthat.caratteristiche.impostazioni.ui.SupportoScreen
import com.francesco.trackthat.caratteristiche.impostazioni.ui.InfoAppScreen
import com.francesco.trackthat.caratteristiche.impostazioni.ui.EliminaAccountScreen
import com.francesco.trackthat.caratteristiche.impostazioni.data.viewModel.ViewModelImpostazioni
import com.francesco.trackthat.caratteristiche.home.data.viewModel.WidgetViewModel
import com.francesco.trackthat.caratteristiche.obiettivi.data.viewModel.ViewModelObiettiviRisparmio
import com.francesco.trackthat.caratteristiche.obiettivi.ui.ListaObiettiviScreen
import com.francesco.trackthat.navigation.CustomBottomNavBar
import com.francesco.trackthat.navigation.BottomNavItem
import com.francesco.trackthat.navigation.Schermate

/**
 * Main screen that contains the bottom navigation and all main app screens
 * Manages navigation between Home, Accounts, Transactions, Investments, and Settings
 * @param viewModelUtente ViewModel for user authentication and profile
 * @param viewModelHome ViewModel for home screen data
 * @param viewModelTransazioni ViewModel for transaction management
 * @param viewModelConti ViewModel for account management
 * @param viewModelCategorie ViewModel for category management
 * @param viewModelImpostazioni ViewModel for app settings
 * @param viewModelObiettiviRisparmio ViewModel for savings goals
 * @param viewModelInvestimenti ViewModel for investment management
 * @param widgetViewModel ViewModel for widget management
 * @param onVediTutteTransazioni Callback when user wants to see all transactions
 * @param onLogout Callback when user logs out
 */
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MainScreen(
    viewModelUtente: ViewModelUtente,
    viewModelHome: ViewModelHome,
    viewModelTransazioni: ViewModelTransazioni,
    viewModelConti: ViewModelConti,
    viewModelCategorie: ViewModelCategorie,
    viewModelImpostazioni: ViewModelImpostazioni,
    viewModelObiettiviRisparmio: ViewModelObiettiviRisparmio,
    viewModelInvestimenti: ViewModelInvestimenti,
    widgetViewModel: WidgetViewModel,
    onVediTutteTransazioni: () -> Unit,
    onVediTuttiObiettivi: () -> Unit,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Conti,
        BottomNavItem.Transazioni,
        BottomNavItem.Investimenti,
        BottomNavItem.Impostazioni
    )
    Scaffold(
        bottomBar = { CustomBottomNavBar(navController, items) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomNavItem.Home.route) {
                DynamicHomeScreen(
                    viewModelUtente = viewModelUtente,
                    viewModelHome = viewModelHome,
                    viewModelTransazioni = viewModelTransazioni,
                    viewModelObiettiviRisparmio = viewModelObiettiviRisparmio,
                    widgetViewModel = widgetViewModel,
                    onVediTutteTransazioni = { navController.navigate(Schermate.ListaTransazioni.route) },
                    onVediTuttiObiettivi = { navController.navigate(Schermate.ListaObiettivi.route) },
                    onLogout = onLogout
                )
            }
            composable(BottomNavItem.Conti.route) {
                ContiScreen(
                    viewModelUtente = viewModelUtente,
                    viewModelConti = viewModelConti
                )
            }
            composable(BottomNavItem.Transazioni.route) {
                TransazioniScreen(
                    viewModelUtente = viewModelUtente,
                    viewModelTransazioni = viewModelTransazioni,
                    viewModelHome = viewModelHome
                )
            }
            composable(BottomNavItem.Investimenti.route) {
                InvestimentiScreen(
                    viewModelUtente = viewModelUtente,
                    viewModelInvestimenti = viewModelInvestimenti,
                    viewModelHome = viewModelHome
                )
            }
            composable(BottomNavItem.Impostazioni.route) {
                ImpostazioniScreen(
                    viewModelUtente = viewModelUtente,
                    viewModelImpostazioni = viewModelImpostazioni,
                    navController = navController,
                    onLogout = onLogout
                )
            }

            composable(Schermate.ListaTransazioni.route) {
                ListaTransazioniScreen(
                    viewModelUtente = viewModelUtente,
                    viewModelTransazioni = viewModelTransazioni,
                    viewModelHome = viewModelHome,
                    viewModelObiettiviRisparmio = viewModelObiettiviRisparmio,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Schermate.ListaObiettivi.route) {
                ListaObiettiviScreen(
                    viewModelUtente = viewModelUtente,
                    viewModelObiettiviRisparmio = viewModelObiettiviRisparmio,
                    viewModelHome = viewModelHome,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Schermate.ModificaProfilo.route) {
                ModificaProfiloScreen(
                    viewModelUtente = viewModelUtente,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Schermate.GestioneCategorie.route) {
                GestioneCategorieScreen(
                    viewModelUtente = viewModelUtente,
                    viewModelCategorie = viewModelCategorie,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Schermate.Lingua.route) {
                LinguaScreen { navController.popBackStack() }
            }

            composable(Schermate.Supporto.route) {
                SupportoScreen { navController.popBackStack() }
            }

            composable(Schermate.InfoApp.route) {
                InfoAppScreen { navController.popBackStack() }
            }

            composable(Schermate.EliminaAccount.route) {
                EliminaAccountScreen(
                    viewModelUtente = viewModelUtente,
                    onAccountDeleted = onLogout,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
