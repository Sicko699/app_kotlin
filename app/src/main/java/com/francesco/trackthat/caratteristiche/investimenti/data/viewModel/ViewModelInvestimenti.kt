package com.francesco.trackthat.caratteristiche.investimenti.data.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.francesco.trackthat.caratteristiche.data.model.Investimento
import com.francesco.trackthat.caratteristiche.investimenti.data.repository.InvestimentiRepositoryUnified
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Stato dell'interfaccia utente per la schermata degli Investimenti
 * @property investimenti Lista degli investimenti dell'utente
 * @property profitti Mappa degli investimenti con i relativi profitti/perdite calcolati
 * @property suggerimenti Lista dei ticker suggeriti durante la ricerca
 * @property isLoading Indica se è in corso il caricamento dei dati
 * @property error Messaggio di errore, null se non ci sono errori
 * @property isOnline Indica se l'app è online per API prezzi real-time
 * @property hasPendingSync Indica se ci sono investimenti da sincronizzare
 */
data class InvestimentiUiState(
    val investimenti: List<Investimento> = emptyList(),
    val profitti: Map<String, Double> = emptyMap(),
    val suggerimenti: List<String> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val isOnline: Boolean = true,
    val hasPendingSync: Boolean = false
)

/**
 * ViewModel per la gestione degli investimenti che coordina le operazioni
 * CRUD e il calcolo dei profitti/perdite per gli investimenti dell'utente
 * Ora utilizza il pattern Unified per supporto offline-first
 */
class ViewModelInvestimenti(
    /** Repository unificato per l'accesso ai dati degli investimenti con supporto offline */
    private val repository: InvestimentiRepositoryUnified
) : ViewModel() {

    /** Stato privato mutabile dell'UI */
    private val _uiState = MutableStateFlow(InvestimentiUiState())
    
    /** Stato pubblico immutable dell'UI esposto alle viste */
    val uiState: StateFlow<InvestimentiUiState> = _uiState

    /**
     * Carica i dati degli investimenti con calcolo dei profitti
     * @param userId ID dell'utente di cui caricare gli investimenti
     */
    fun caricaInvestimenti(userId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val investimenti = repository.getData(userId)
                val profitti = repository.calcolaProfitti(userId)
                
                _uiState.value = InvestimentiUiState(
                    investimenti = investimenti,
                    profitti = profitti,
                    isLoading = false,
                    isOnline = repository.isOnline(),
                    hasPendingSync = repository.hasPendingSync(userId)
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
     * Aggiunge un nuovo investimento al portfolio
     * @param userId ID dell'utente
     * @param investimento Investimento da aggiungere
     */
    fun aggiungiInvestimento(userId: String, investimento: Investimento) {
        viewModelScope.launch {
            try {
                repository.aggiungiItem(userId, investimento)
                caricaInvestimenti(userId)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    /**
     * Aggiorna un investimento esistente
     * @param userId ID dell'utente
     * @param investimento Investimento aggiornato
     */
    fun aggiornaInvestimento(userId: String, investimento: Investimento) {
        viewModelScope.launch {
            try {
                repository.aggiornaItem(userId, investimento)
                caricaInvestimenti(userId)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    /**
     * Elimina un investimento dal portfolio
     * @param userId ID dell'utente
     * @param investimento Investimento da eliminare
     */
    fun eliminaInvestimento(userId: String, investimento: Investimento) {
        viewModelScope.launch {
            try {
                repository.eliminaItem(userId, investimento.id)
                caricaInvestimenti(userId)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    /**
     * Vende un investimento
     * @param userId ID dell'utente
     * @param investimento Investimento da vendere
     * @param prezzoVendita Prezzo di vendita (opzionale)
     */
    fun vendiInvestimento(userId: String, investimento: Investimento, prezzoVendita: Double? = null) {
        viewModelScope.launch {
            try {
                repository.vendiInvestimento(userId, investimento.id, prezzoVendita)
                caricaInvestimenti(userId)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    /**
     * Cerca ticker per suggerimenti durante l'inserimento
     * @param query Testo ricerca ticker
     */
    fun cercaTicker(query: String) {
        viewModelScope.launch {
            try {
                val suggerimenti = repository.getSuggerimentiTicker(query)
                _uiState.value = _uiState.value.copy(suggerimenti = suggerimenti)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(suggerimenti = emptyList())
            }
        }
    }

    /**
     * Pulisce i suggerimenti ticker
     */
    fun pulisciSuggerimenti() {
        _uiState.value = _uiState.value.copy(suggerimenti = emptyList())
    }
    
    /**
     * Forza la sincronizzazione con Firebase quando torna la connessione
     * @param userId ID dell'utente
     */
    fun forzaSync(userId: String) {
        viewModelScope.launch {
            try {
                repository.syncPendingChanges(userId)
                caricaInvestimenti(userId)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Errore sincronizzazione: ${e.message}")
            }
        }
    }
}