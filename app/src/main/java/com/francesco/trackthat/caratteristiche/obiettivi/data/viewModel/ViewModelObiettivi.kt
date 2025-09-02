package com.francesco.trackthat.caratteristiche.obiettivi.data.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.francesco.trackthat.caratteristiche.data.model.ObiettivoRisparmio
import com.francesco.trackthat.caratteristiche.obiettivi.data.repository.ObiettiviRepositoryUnified
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel per la gestione degli obiettivi di risparmio con pattern Unified.
 */
data class ObiettiviUiState(
    val obiettivi: List<ObiettivoRisparmio> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val isOnline: Boolean = true,
    val hasPendingSync: Boolean = false,
    val totaleRisparmiato: Double = 0.0,
    val totaleTarget: Double = 0.0,
    val obiettiviCompletati: Int = 0
)

class ViewModelObiettivi(
    private val repository: ObiettiviRepositoryUnified
) : ViewModel() {

    private val _uiState = MutableStateFlow(ObiettiviUiState())
    val uiState: StateFlow<ObiettiviUiState> = _uiState

    fun caricaObiettivi(userId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val obiettivi = repository.getData(userId)
                val totaleRisparmiato = repository.calcolaTotaleRisparmiato(userId)
                val totaleTarget = repository.calcolaTotaleTarget(userId)
                val obiettiviCompletati = repository.getObiettiviCompletati(userId).size
                
                _uiState.value = ObiettiviUiState(
                    obiettivi = obiettivi,
                    isLoading = false,
                    isOnline = repository.isOnline(),
                    hasPendingSync = repository.hasPendingSync(userId),
                    totaleRisparmiato = totaleRisparmiato,
                    totaleTarget = totaleTarget,
                    obiettiviCompletati = obiettiviCompletati
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    fun aggiungiObiettivo(userId: String, obiettivo: ObiettivoRisparmio) {
        viewModelScope.launch {
            try {
                repository.aggiungiItem(userId, obiettivo)
                caricaObiettivi(userId)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    fun aggiornaObiettivo(userId: String, obiettivo: ObiettivoRisparmio) {
        viewModelScope.launch {
            try {
                repository.aggiornaItem(userId, obiettivo)
                caricaObiettivi(userId)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    fun eliminaObiettivo(userId: String, obiettivoId: String) {
        viewModelScope.launch {
            try {
                repository.eliminaItem(userId, obiettivoId)
                caricaObiettivi(userId)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    fun allocaFondi(userId: String, obiettivoId: String, importo: Double) {
        viewModelScope.launch {
            try {
                val obiettivi = repository.getData(userId)
                val obiettivo = obiettivi.find { it.id == obiettivoId }
                obiettivo?.let {
                    val nuovoImporto = it.importoAttuale + importo
                    repository.aggiornaImportoAttuale(userId, obiettivoId, nuovoImporto)
                    caricaObiettivi(userId)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }
}