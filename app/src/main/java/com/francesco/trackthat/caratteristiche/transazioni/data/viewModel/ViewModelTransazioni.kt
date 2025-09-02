package com.francesco.trackthat.caratteristiche.transazioni.data.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.francesco.trackthat.caratteristiche.data.model.Transazione
import com.francesco.trackthat.caratteristiche.transazioni.data.repository.TransazioniRepositoryUnified
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Stato UI per la gestione delle transazioni
 * @param transazioni Lista delle transazioni caricate
 * @param isLoading Indica se è in corso un caricamento
 * @param error Messaggio di errore se presente
 * @param isOnline Indica se l'app è online
 * @param hasPendingSync Indica se ci sono sincronizzazioni in sospeso
 */
data class TransazioniUiState(
    val transazioni: List<Transazione> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val isOnline: Boolean = true,
    val hasPendingSync: Boolean = false
)

/**
 * ViewModel per la gestione delle transazioni con supporto offline/online
 * @param repository Repository unificato per operazioni sulle transazioni
 */
class ViewModelTransazioni(
    private val repository: TransazioniRepositoryUnified
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransazioniUiState())
    val uiState: StateFlow<TransazioniUiState> = _uiState

    /**
     * Carica le transazioni dell'utente usando un Flow reattivo
     * @param userId ID dell'utente di cui caricare le transazioni
     */
    fun caricaTransazioni(userId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            // Usa Flow reattivo per aggiornamenti automatici
            repository.getTransazioniFlow(userId).collect { transazioni ->
                _uiState.value = TransazioniUiState(
                    transazioni = transazioni,
                    isLoading = false,
                    isOnline = repository.isOnline(),
                    hasPendingSync = repository.hasPendingSync(userId)
                )
            }
        }
    }

    /**
     * Aggiunge una nuova transazione
     * @param userId ID dell'utente proprietario della transazione
     * @param transazione La transazione da aggiungere
     */
    fun aggiungiTransazione(userId: String, transazione: Transazione) {
        viewModelScope.launch {
            try {
                repository.aggiungiTransazione(userId, transazione)
                // Non serve ricaricare - il Flow si aggiorna automaticamente
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    /**
     * Aggiorna una transazione esistente
     * @param userId ID dell'utente proprietario della transazione
     * @param transazione La transazione aggiornata
     */
    fun aggiornaTransazione(userId: String, transazione: Transazione) {
        viewModelScope.launch {
            try {
                repository.aggiornaTransazione(userId, transazione)
                // Non serve ricaricare - il Flow si aggiorna automaticamente
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    /**
     * Elimina una transazione
     * @param userId ID dell'utente proprietario della transazione
     * @param transazione La transazione da eliminare
     */
    fun eliminaTransazione(userId: String, transazione: Transazione) {
        viewModelScope.launch {
            try {
                repository.eliminaTransazione(userId, transazione)
                // Non serve ricaricare - il Flow si aggiorna automaticamente
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }
    
    /**
     * Esegue una sincronizzazione manuale delle transazioni
     * @param userId ID dell'utente per cui sincronizzare le transazioni
     */
    fun syncNow(userId: String) {
        viewModelScope.launch {
            try {
                repository.syncPendingChanges(userId)
                // Il Flow si aggiorna automaticamente dopo la sincronizzazione
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Sync failed: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Forza il refresh completo delle transazioni da remoto
     * @param userId ID dell'utente
     */
    fun refreshTransazioni(userId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                repository.forceSync(userId)
                // Il Flow si aggiorna automaticamente
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Refresh failed: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Utility per cancellare errori
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
