package com.francesco.trackthat.caratteristiche.conti.data.viewModel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.francesco.trackthat.caratteristiche.conti.data.repository.ContiRepositoryUnified
import com.francesco.trackthat.caratteristiche.data.model.Conto
import com.francesco.trackthat.caratteristiche.data.model.Transazione
import com.francesco.trackthat.caratteristiche.transazioni.data.repository.TransazioniRepositoryUnified
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

/**
 * Dettagli di un conto con informazioni sui movimenti mensili
 * @param conto Il conto di riferimento
 * @param entrateMensili Totale delle entrate del mese corrente
 * @param usciteMensili Totale delle uscite del mese corrente
 */
data class ContoDettagli(
    val conto: Conto,
    val entrateMensili: Double,
    val usciteMensili: Double
)

/**
 * Stato UI per la gestione dei conti
 * @param conti Lista dei conti con i relativi dettagli
 * @param isLoading Indica se è in corso un caricamento
 * @param error Messaggio di errore se presente
 */
data class ContiUiState(
    val conti: List<ContoDettagli> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

/**
 * ViewModel per la gestione dei conti con calcolo automatico dei movimenti mensili
 * @param repositoryConti Repository per le operazioni sui conti
 * @param repositoryTransazioni Repository per le operazioni sulle transazioni
 */
class ViewModelConti(
    private val repositoryConti: ContiRepositoryUnified,
    private val repositoryTransazioni: TransazioniRepositoryUnified
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContiUiState())
    val uiState: StateFlow<ContiUiState> = _uiState

    /**
     * Carica i conti dell'utente combinando dati di conti e transazioni
     * @param userId ID dell'utente di cui caricare i conti
     */
    @RequiresApi(Build.VERSION_CODES.O)
    fun caricaConti(userId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            // Usa Flow combinati per UI reattiva con aggiornamenti automatici
            combine(
                repositoryConti.getContiFlow(userId),
                repositoryTransazioni.getTransazioniFlow(userId)
            ) { conti, transazioni ->
                val meseCorrente = YearMonth.now()
                val dettagli = conti.map { conto ->
                    val transCon = transazioni.filter { it.contoId == conto.id }
                    val transMese = transCon.filter { tr -> parseData(tr)?.let { YearMonth.from(it) } == meseCorrente }
                    val entrate = transMese.filter { it.importo > 0 }.sumOf { it.importo }
                    val uscite = transMese.filter { it.importo < 0 }.sumOf { -it.importo }
                    ContoDettagli(conto, entrate, uscite)
                }
                ContiUiState(conti = dettagli, isLoading = false)
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    /**
     * Aggiunge un nuovo conto
     * @param userId ID dell'utente proprietario del conto
     * @param conto Il conto da aggiungere
     */
    fun aggiungiConto(userId: String, conto: Conto) {
        viewModelScope.launch {
            try {
                repositoryConti.aggiungiConto(userId, conto)
                // Non serve più ricaricare - il Flow si aggiorna automaticamente
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    /**
     * Modifica un conto esistente
     * @param userId ID dell'utente proprietario del conto
     * @param conto Il conto modificato
     */
    fun modificaConto(userId: String, conto: Conto) {
        viewModelScope.launch {
            try {
                repositoryConti.aggiornaConto(userId, conto)
                // Non serve più ricaricare - il Flow si aggiorna automaticamente
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    /**
     * Elimina un conto
     * @param userId ID dell'utente proprietario del conto
     * @param contoId ID del conto da eliminare
     */
    fun eliminaConto(userId: String, contoId: String) {
        viewModelScope.launch {
            try {
                repositoryConti.eliminaConto(userId, contoId)
                // Non serve più ricaricare - il Flow si aggiorna automaticamente
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    /**
     * Converte la data stringa della transazione in LocalDate
     * @param tr La transazione di cui parsare la data
     * @return LocalDate se il parsing è riuscito, null altrimenti
     */
    private fun parseData(tr: Transazione): LocalDate? = try {
        LocalDate.parse(tr.data)
    } catch (_: Exception) {
        null
    }
}
