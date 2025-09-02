package com.francesco.trackthat.caratteristiche.obiettivi.data.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.francesco.trackthat.caratteristiche.data.model.ObiettivoRisparmio
import com.francesco.trackthat.caratteristiche.obiettivi.data.repository.ObiettiviRepositoryUnified
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Stato dell'interfaccia utente per la schermata degli Obiettivi di Risparmio
 * @property obiettivi Lista degli obiettivi di risparmio dell'utente
 * @property isLoading Indica se è in corso il caricamento dei dati
 * @property error Messaggio di errore, null se non ci sono errori
 * @property isOnline Indica se l'app è online
 * @property hasPendingSync Indica se ci sono obiettivi da sincronizzare
 * @property totaleRisparmiato Totale importo risparmiato dall'utente
 * @property percentualeComplessiva Percentuale complessiva di completamento
 */
data class ObiettiviRisparmioUiState(
    val obiettivi: List<ObiettivoRisparmio> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isOnline: Boolean = true,
    val hasPendingSync: Boolean = false,
    val totaleRisparmiato: Double = 0.0,
    val percentualeComplessiva: Double = 0.0
)

/**
 * ViewModel per la gestione degli obiettivi di risparmio dell'utente.
 * Coordina le operazioni CRUD e l'allocazione dei fondi verso gli obiettivi.
 * Ora utilizza il pattern Unified per supporto offline-first
 */
class ViewModelObiettiviRisparmio(
    /** Repository unificato per l'accesso ai dati degli obiettivi di risparmio con supporto offline */
    private val repository: ObiettiviRepositoryUnified,
) : ViewModel() {

    /** Stato privato mutabile dell'UI */
    private val _uiState = MutableStateFlow(ObiettiviRisparmioUiState())
    
    /** Stato pubblico immutable dell'UI esposto alle viste */
    val uiState: StateFlow<ObiettiviRisparmioUiState> = _uiState

    /**
     * Carica tutti gli obiettivi di risparmio dell'utente con statistiche aggiuntive
     * Ora usa approccio offline-first senza loading - mostra subito i dati cached
     * @param userId ID dell'utente di cui caricare gli obiettivi
     */
    fun caricaObiettivi(userId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(error = null)
            try {
                val obiettivi = repository.getData(userId)
                val totaleRisparmiato = repository.calcolaTotaleRisparmiato(userId)
                val totaleTarget = repository.calcolaTotaleTarget(userId)
                val percentualeComplessiva = if (totaleTarget > 0) {
                    (totaleRisparmiato / totaleTarget) * 100
                } else 0.0
                
                _uiState.value = ObiettiviRisparmioUiState(
                    obiettivi = obiettivi,
                    isLoading = false,
                    isOnline = repository.isOnline(),
                    hasPendingSync = repository.hasPendingSync(userId),
                    totaleRisparmiato = totaleRisparmiato,
                    percentualeComplessiva = percentualeComplessiva
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    /**
     * Aggiunge un nuovo obiettivo di risparmio
     * @param userId ID dell'utente
     * @param obiettivo Obiettivo da aggiungere
     */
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

    /**
     * Aggiorna un obiettivo di risparmio esistente
     * @param userId ID dell'utente
     * @param obiettivo Obiettivo aggiornato
     */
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

    /**
     * Elimina un obiettivo di risparmio
     * @param userId ID dell'utente
     * @param obiettivoId ID dell'obiettivo da eliminare
     */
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

    /**
     * Alloca fondi verso un obiettivo di risparmio specifico
     * @param userId ID dell'utente
     * @param obiettivoId ID dell'obiettivo
     * @param importo Importo da allocare
     */
    fun allocaFondi(userId: String, obiettivoId: String, importo: Double) {
        viewModelScope.launch {
            try {
                repository.aggiornaImportoAttuale(userId, obiettivoId, importo)
                caricaObiettivi(userId)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }
    
    /**
     * Inizializza i dati con Flow reattivo per aggiornamenti automatici UI
     * Approccio offline-first: mostra immediatamente i dati cached, sync in background
     * @param userId ID dell'utente
     */
    fun inizializzaConFlow(userId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(error = null)
            try {
                repository.getDataFlow(userId).collect { obiettivi ->
                    val totaleRisparmiato = repository.calcolaTotaleRisparmiato(userId)
                    val totaleTarget = repository.calcolaTotaleTarget(userId)
                    val percentualeComplessiva = if (totaleTarget > 0) {
                        (totaleRisparmiato / totaleTarget) * 100
                    } else 0.0
                    
                    _uiState.value = ObiettiviRisparmioUiState(
                        obiettivi = obiettivi,
                        isLoading = false,
                        isOnline = repository.isOnline(),
                        hasPendingSync = repository.hasPendingSync(userId),
                        totaleRisparmiato = totaleRisparmiato,
                        percentualeComplessiva = percentualeComplessiva
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }
}