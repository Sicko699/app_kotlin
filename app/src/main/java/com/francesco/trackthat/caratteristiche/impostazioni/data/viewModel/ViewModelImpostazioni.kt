package com.francesco.trackthat.caratteristiche.impostazioni.data.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.francesco.trackthat.caratteristiche.impostazioni.data.repository.RepositoryImpostazioni
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Stato dell'UI per la schermata delle impostazioni
 * @param darkTheme Indica se il tema scuro è attivato
 * @param notifiche Indica se le notifiche sono attivate
 */
data class ImpostazioniUiState(
    val darkTheme: Boolean = false,
    val notifiche: Boolean = true
)

/**
 * ViewModel per la gestione delle impostazioni dell'applicazione
 * @param repository Repository per le operazioni sulle impostazioni
 */
class ViewModelImpostazioni(
    private val repository: RepositoryImpostazioni
) : ViewModel() {

    private val _uiState = MutableStateFlow(ImpostazioniUiState())
    val uiState: StateFlow<ImpostazioniUiState> = _uiState

    init {
        viewModelScope.launch {
            repository.darkTheme.collectLatest { value ->
                _uiState.value = _uiState.value.copy(darkTheme = value)
            }
        }
        viewModelScope.launch {
            repository.notifiche.collectLatest { value ->
                _uiState.value = _uiState.value.copy(notifiche = value)
            }
        }
    }

    /**
     * Attiva o disattiva il tema scuro
     * @param enabled True per attivare il tema scuro
     */
    fun toggleDarkTheme(enabled: Boolean) {
        viewModelScope.launch { repository.setDarkTheme(enabled) }
    }

    fun toggleNotifiche(enabled: Boolean) {
        viewModelScope.launch { repository.setNotifiche(enabled) }
    }
}
