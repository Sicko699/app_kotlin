package com.francesco.trackthat.caratteristiche.transazioni.data.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.francesco.trackthat.caratteristiche.data.model.Transazione
import com.francesco.trackthat.caratteristiche.transazioni.data.repository.TransazioniRepositoryUnified
import com.francesco.trackthat.caratteristiche.utils.NetworkUtils
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class TransazioniOfflineUiState(
    val transazioni: List<Transazione> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val isOnline: Boolean = true,
    val hasPendingSync: Boolean = false
)

class ViewModelTransazioniOffline(
    private val repository: TransazioniRepositoryUnified
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransazioniOfflineUiState())
    val uiState: StateFlow<TransazioniOfflineUiState> = _uiState

    // Flow reattivo per le transazioni che si aggiorna automaticamente
    fun observeTransazioni(userId: String): Flow<TransazioniOfflineUiState> {
        return combine(
            repository.getTransazioniFlow(userId),
            NetworkUtils.isConnected
        ) { transazioni, isOnline ->
            TransazioniOfflineUiState(
                transazioni = transazioni,
                isLoading = false,
                isOnline = isOnline,
                hasPendingSync = false // Potremmo implementare un controllo per questo
            )
        }.catch { e ->
            emit(
                TransazioniOfflineUiState(
                    isLoading = false,
                    error = e.message,
                    isOnline = NetworkUtils.isConnected.value
                )
            )
        }
    }

    fun caricaTransazioni(userId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val lista = repository.getTransazioni(userId)
                _uiState.value = TransazioniOfflineUiState(
                    transazioni = lista,
                    isLoading = false,
                    isOnline = NetworkUtils.isConnected.value
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message,
                    isOnline = NetworkUtils.isConnected.value
                )
            }
        }
    }

    fun aggiungiTransazione(userId: String, transazione: Transazione) {
        viewModelScope.launch {
            try {
                repository.aggiungiTransazione(userId, transazione)
                // Non serve ricaricare - il Flow si aggiorna automaticamente
                if (!NetworkUtils.isConnected.value) {
                    _uiState.value = _uiState.value.copy(
                        hasPendingSync = true
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    fun aggiornaTransazione(userId: String, transazione: Transazione) {
        viewModelScope.launch {
            try {
                repository.aggiornaTransazione(userId, transazione)
                if (!NetworkUtils.isConnected.value) {
                    _uiState.value = _uiState.value.copy(
                        hasPendingSync = true
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    fun eliminaTransazione(userId: String, transazione: Transazione) {
        viewModelScope.launch {
            try {
                repository.eliminaTransazione(userId, transazione)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    fun syncData(userId: String) {
        viewModelScope.launch {
            try {
                repository.syncPendingChanges(userId)
                _uiState.value = _uiState.value.copy(
                    hasPendingSync = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Sync failed: ${e.message}"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}