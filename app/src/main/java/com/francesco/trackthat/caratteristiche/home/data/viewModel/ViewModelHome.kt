package com.francesco.trackthat.caratteristiche.home.data.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.francesco.trackthat.caratteristiche.data.model.Categoria
import com.francesco.trackthat.caratteristiche.data.model.Conto
import com.francesco.trackthat.caratteristiche.home.data.repository.HomeRepositoryUnified
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Stato dell'interfaccia utente per la schermata Home
 * @property conti Lista dei conti dell'utente
 * @property categorie Lista delle categorie dell'utente
 * @property isLoading Indica se è in corso il caricamento dei dati
 * @property error Messaggio di errore, null se non ci sono errori
 * @property isOnline Indica se l'app è online
 * @property hasPendingSync Indica se ci sono sincronizzazioni in sospeso
 */
data class HomeUiState(
    val conti: List<Conto> = emptyList(),
    val categorie: List<Categoria> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val isOnline: Boolean = true,
    val hasPendingSync: Boolean = false
)

/**
 * ViewModel per la schermata Home che gestisce lo stato e le operazioni
 * relative alla visualizzazione dei dati principali dell'utente
 * Ora utilizza il pattern Unified per supporto offline-first
 */
class ViewModelHome(
    /** Repository unificato per l'accesso ai dati della home con supporto offline */
    private val repositoryHome: HomeRepositoryUnified
) : ViewModel() {

    /** Stato privato mutabile dell'UI */
    private val _uiState = MutableStateFlow(HomeUiState())
    
    /** Stato pubblico immutable dell'UI esposto alle viste */
    val uiState: StateFlow<HomeUiState> = _uiState

    /**
     * Carica i dati necessari per la schermata Home (conti e categorie)
     * Utilizza il pattern Unified per supporto offline-first
     * @param userId ID dell'utente di cui caricare i dati
     */
    fun caricaDati(userId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val homeData = repositoryHome.getData(userId).firstOrNull()
                _uiState.value = HomeUiState(
                    conti = homeData?.conti ?: emptyList(),
                    categorie = homeData?.categorie ?: emptyList(),
                    isLoading = false,
                    isOnline = repositoryHome.isOnline(),
                    hasPendingSync = repositoryHome.hasPendingSync(userId)
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
    
    /**
     * Inizializza i dati con Flow reattivo per aggiornamenti automatici UI
     * Questo metodo è più efficiente per la UI che si deve aggiornare in tempo reale
     * @param userId ID dell'utente
     */
    fun inizializzaConFlow(userId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                repositoryHome.getDataFlow(userId).collect { homeDataList ->
                    val homeData = homeDataList.firstOrNull()
                    _uiState.value = HomeUiState(
                        conti = homeData?.conti ?: emptyList(),
                        categorie = homeData?.categorie ?: emptyList(),
                        isLoading = false,
                        isOnline = repositoryHome.isOnline(),
                        hasPendingSync = repositoryHome.hasPendingSync(userId)
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
    
    /**
     * Forza la sincronizzazione con Firebase quando torna la connessione
     * @param userId ID dell'utente
     */
    fun forzaSync(userId: String) {
        viewModelScope.launch {
            try {
                repositoryHome.syncPendingChanges(userId)
                // Ricarica i dati dopo la sync
                caricaDati(userId)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Errore sincronizzazione: ${e.message}")
            }
        }
    }
}

