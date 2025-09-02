package com.francesco.trackthat.navigation
import com.francesco.trackthat.caratteristiche.impostazioni.ui.ModificaProfiloScreen
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.compose.composable
import androidx.compose.runtime.remember
import androidx.navigation.compose.rememberNavController
import com.francesco.trackthat.caratteristiche.autenticazione.data.repository.RepositoryUtente
import com.francesco.trackthat.caratteristiche.autenticazione.ui.Login
import com.francesco.trackthat.caratteristiche.autenticazione.ui.PasswordDimenticata
import com.francesco.trackthat.caratteristiche.autenticazione.ui.Registrazione
import com.francesco.trackthat.caratteristiche.autenticazione.data.viewModel.ViewModelUtente
import com.francesco.trackthat.caratteristiche.autenticazione.ui.SchermataVerificaEmail
import com.francesco.trackthat.caratteristiche.home.ui.MainScreen
import com.francesco.trackthat.caratteristiche.onboarding.ui.SchermataDiOnboarding
import com.francesco.trackthat.caratteristiche.onboarding.data.repository.RepositoryOnboarding
import com.francesco.trackthat.caratteristiche.onboarding.data.viewModel.ViewModelOnboarding
import com.francesco.trackthat.caratteristiche.home.data.viewModel.ViewModelHome
import com.francesco.trackthat.caratteristiche.transazioni.data.repository.TransazioniRepositoryUnified
import com.francesco.trackthat.caratteristiche.transazioni.data.viewModel.ViewModelTransazioni
import com.francesco.trackthat.caratteristiche.conti.data.repository.ContiRepositoryUnified
import com.francesco.trackthat.caratteristiche.conti.data.viewModel.ViewModelConti
import com.francesco.trackthat.caratteristiche.impostazioni.data.viewModel.ViewModelImpostazioni
import com.francesco.trackthat.caratteristiche.impostazioni.ui.ModificaPasswordScreen
import com.francesco.trackthat.navigation.BottomNavItem
import com.francesco.trackthat.caratteristiche.categorie.data.repository.CategorieRepositoryUnified
import com.francesco.trackthat.caratteristiche.categorie.data.viewModel.ViewModelCategorie
import com.francesco.trackthat.caratteristiche.obiettivi.data.repository.RepositoryObiettiviRisparmio
import com.francesco.trackthat.caratteristiche.obiettivi.data.viewModel.ViewModelObiettiviRisparmio
import com.francesco.trackthat.caratteristiche.home.data.repository.WidgetRepository
import com.francesco.trackthat.caratteristiche.home.data.viewModel.WidgetViewModel
import com.francesco.trackthat.caratteristiche.investimenti.data.repository.InvestimentiRepositoryUnified
import com.francesco.trackthat.caratteristiche.investimenti.data.viewModel.ViewModelInvestimenti
import com.francesco.trackthat.caratteristiche.investimenti.data.datasource.InvestimentiLocalDataSource
import com.francesco.trackthat.caratteristiche.investimenti.data.datasource.InvestimentiRemoteDataSource
import com.francesco.trackthat.caratteristiche.investimenti.data.api.StockApiService
import com.google.firebase.firestore.FirebaseFirestore
import com.francesco.trackthat.caratteristiche.data.DatabaseManager
import com.francesco.trackthat.caratteristiche.transazioni.data.datasource.TransazioniLocalDataSource
import com.francesco.trackthat.caratteristiche.transazioni.data.datasource.TransazioniRemoteDataSource
import com.francesco.trackthat.caratteristiche.conti.data.datasource.ContiLocalDataSource
import com.francesco.trackthat.caratteristiche.conti.data.datasource.ContiRemoteDataSource
import com.francesco.trackthat.caratteristiche.categorie.data.datasource.CategorieLocalDataSource
import com.francesco.trackthat.caratteristiche.categorie.data.datasource.CategorieRemoteDataSource
import com.francesco.trackthat.caratteristiche.home.data.repository.HomeRepositoryUnified
import com.francesco.trackthat.caratteristiche.home.data.datasource.HomeLocalDataSource
import com.francesco.trackthat.caratteristiche.home.data.datasource.HomeRemoteDataSource
import com.francesco.trackthat.caratteristiche.obiettivi.data.repository.ObiettiviRepositoryUnified
import com.francesco.trackthat.caratteristiche.obiettivi.data.datasource.ObiettiviLocalDataSource
import com.francesco.trackthat.caratteristiche.obiettivi.data.datasource.ObiettiviRemoteDataSource

/**
 * Grafo di navigazione principale che gestisce la navigazione dell'app
 * Configura tutte le rotte di navigazione e gestisce il flusso tra le schermate
 * @param viewModelImpostazioni ViewModel per le impostazioni app condivise nella navigazione
 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavGraph(viewModelImpostazioni: ViewModelImpostazioni){
    val contesto = LocalContext.current
    val navController = rememberNavController()
    val repositoryUtente = remember { RepositoryUtente(contesto) }
    val viewModelUtente = remember { ViewModelUtente(repositoryUtente, contesto) }
    val viewModelOnboarding = remember { ViewModelOnboarding(RepositoryOnboarding()) }
    val viewModelHome = remember { 
        ViewModelHome(HomeRepositoryUnified(
            HomeLocalDataSource(contesto),
            HomeRemoteDataSource(FirebaseFirestore.getInstance()),
            contesto
        ))
    }
    
    // Inizializza database e DataSource
    val database = remember { DatabaseManager.getDatabase(contesto) }
    val firestore = remember { FirebaseFirestore.getInstance() }
    
    // DataSource per Transazioni
    val transazioniLocalDataSource = remember { TransazioniLocalDataSource(database.transazioneDao()) }
    val transazioniRemoteDataSource = remember { TransazioniRemoteDataSource(firestore) }
    val contiLocalDataSource = remember { ContiLocalDataSource(database.contoDao()) }
    
    // Repository unificati
    val transazioniRepository = remember {
        TransazioniRepositoryUnified(transazioniLocalDataSource, transazioniRemoteDataSource, contiLocalDataSource, contesto)
    }
    
    val contiRemoteDataSource = remember { ContiRemoteDataSource(firestore) }
    val contiRepository = remember {
        ContiRepositoryUnified(contiLocalDataSource, contiRemoteDataSource, contesto)
    }
    
    val categorieLocalDataSource = remember { CategorieLocalDataSource(database.categoriaDao()) }
    val categorieRemoteDataSource = remember { CategorieRemoteDataSource(firestore) }
    val categorieRepository = remember {
        CategorieRepositoryUnified(categorieLocalDataSource, categorieRemoteDataSource, contesto)
    }
    
    // ViewModels con repository unificati
    val viewModelTransazioni = remember { ViewModelTransazioni(transazioniRepository) }
    val viewModelConti = remember { ViewModelConti(contiRepository, transazioniRepository) }
    val viewModelCategorie = remember { ViewModelCategorie(categorieRepository) }

    val viewModelObiettiviRisparmio = remember {
        ViewModelObiettiviRisparmio(
            ObiettiviRepositoryUnified(
                ObiettiviLocalDataSource(contesto),
                ObiettiviRemoteDataSource(FirebaseFirestore.getInstance()),
                contesto
            )
        )
    }

    val viewModelInvestimenti = remember {
        ViewModelInvestimenti(
InvestimentiRepositoryUnified(
                InvestimentiLocalDataSource(contesto),
                InvestimentiRemoteDataSource(firestore),
                StockApiService(),
                contesto
            )
        )
    }

    val widgetViewModel = remember {
        WidgetViewModel(WidgetRepository(contesto))
    }

    val startDestination = if (repositoryUtente.getUtenteAttuale() != null) {
        Schermate.Home.route
    } else {
        Schermate.Login.route
    }

    if (startDestination == Schermate.Home.route) {
        LaunchedEffect(Unit) {
            viewModelUtente.caricaProfiloUtente()
        }
    }

    NavHost(navController = navController, startDestination = startDestination){
        composable(Schermate.Login.route) {
            Login(
                viewModel = viewModelUtente,
                onLoginRiuscito = { navController.navigate(Schermate.Home.route) },
                onVaiARegistrazione = { navController.navigate(Schermate.Registrazione.route) },
                onVaiAResetPassword = { navController.navigate(Schermate.PasswordDimenticata.route) },
                onMostraOnboarding = { navController.navigate(Schermate.Onboarding.route) }
            )
        }
        composable(Schermate.Registrazione.route) {
            Registrazione(
                viewModel = viewModelUtente,
                onRegistrazioneRiuscita = {
                    navController.navigate(Schermate.Onboarding.route)
                },
                onBackToLogin = { navController.popBackStack() }
            )
        }
        composable(Schermate.PasswordDimenticata.route) {
            PasswordDimenticata(
                viewModel = viewModelUtente,
                onBackToLogin = { navController.popBackStack() }
            )
        }
        composable(route = Schermate.VerificaEmail.route) {
            SchermataVerificaEmail(navController)
        }
        composable(Schermate.Onboarding.route) {
            SchermataDiOnboarding(
                navController = navController,
                viewModel = viewModelOnboarding
            )
        }
        composable(Schermate.Home.route) {
            MainScreen(
                viewModelUtente = viewModelUtente,
                viewModelHome = viewModelHome,
                viewModelTransazioni = viewModelTransazioni,
                viewModelConti = viewModelConti,
                viewModelCategorie = viewModelCategorie,
                viewModelImpostazioni = viewModelImpostazioni,
                viewModelObiettiviRisparmio = viewModelObiettiviRisparmio,
                viewModelInvestimenti = viewModelInvestimenti,
                widgetViewModel = widgetViewModel,
                onVediTutteTransazioni = { navController.navigate(Schermate.ListaTransazioni.route) },
                onVediTuttiObiettivi = { navController.navigate(Schermate.ListaObiettivi.route) },
                onLogout = {
                    navController.navigate(Schermate.Login.route) {
                        popUpTo(Schermate.Home.route) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        // --- PROFILE AND SETTINGS ROUTES ---
        composable(Schermate.ModificaProfilo.route) {
            ModificaProfiloScreen(
                viewModelUtente = viewModelUtente,
                onBack = { navController.popBackStack() },
            )
        }
        composable(Schermate.ModificaPassword.route) {
            ModificaPasswordScreen(
                viewModelUtente = viewModelUtente,
                onBack = { navController.popBackStack() }
            )
        }
    }
}