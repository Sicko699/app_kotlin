package com.francesco.trackthat.caratteristiche.categorie.data.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.francesco.trackthat.caratteristiche.categorie.data.repository.CategorieRepositoryUnified
import com.francesco.trackthat.caratteristiche.data.model.Categoria
import com.francesco.trackthat.caratteristiche.data.model.Sottocategoria
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Stato UI per la gestione delle categorie
 * @param categorie Lista delle categorie caricate
 * @param isLoading Indica se è in corso un caricamento
 * @param error Messaggio di errore se presente
 */
data class CategorieUiState(
    val categorie: List<Categoria> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

/**
 * ViewModel per la gestione delle categorie e sottocategorie
 * @param repository Repository unificato per le operazioni sulle categorie
 */
class ViewModelCategorie(
    private val repository: CategorieRepositoryUnified
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategorieUiState())
    val uiState: StateFlow<CategorieUiState> = _uiState

    /**
     * Carica le categorie dell'utente usando un Flow reattivo
     * @param userId ID dell'utente di cui caricare le categorie
     */
    fun caricaCategorie(userId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            // Usa Flow reattivo per aggiornamenti automatici
            repository.getCategorieFlow(userId).collect { categorie ->
                _uiState.value = CategorieUiState(categorie = categorie, isLoading = false)
            }
        }
    }

    /**
     * Aggiunge una nuova categoria
     * @param userId ID dell'utente proprietario della categoria
     * @param categoria La categoria da aggiungere
     */
    fun aggiungiCategoria(userId: String, categoria: Categoria) {
        viewModelScope.launch {
            try {
                repository.aggiungiCategoria(userId, categoria)
                // Non serve ricaricare - il Flow si aggiorna automaticamente
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    /**
     * Aggiorna una categoria esistente
     * @param userId ID dell'utente proprietario della categoria
     * @param categoria La categoria aggiornata
     */
    fun aggiornaCategoria(userId: String, categoria: Categoria) {
        viewModelScope.launch {
            try {
                repository.aggiornaCategoria(userId, categoria)
                // Non serve ricaricare - il Flow si aggiorna automaticamente
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    /**
     * Elimina una categoria
     * @param userId ID dell'utente proprietario della categoria
     * @param categoriaId ID della categoria da eliminare
     */
    fun eliminaCategoria(userId: String, categoriaId: String) {
        viewModelScope.launch {
            try {
                repository.eliminaCategoria(userId, categoriaId)
                // Non serve ricaricare - il Flow si aggiorna automaticamente
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    /**
     * Aggiunge una sottocategoria a una categoria esistente
     * @param userId ID dell'utente proprietario della categoria
     * @param categoria La categoria a cui aggiungere la sottocategoria
     * @param sottocategoria La sottocategoria da aggiungere
     */
    fun aggiungiSottocategoria(userId: String, categoria: Categoria, sottocategoria: Sottocategoria) {
        val aggiornata = categoria.copy(sottocategorie = categoria.sottocategorie + sottocategoria)
        aggiornaCategoria(userId, aggiornata)
    }

    /**
     * Rimuove una sottocategoria da una categoria
     * @param userId ID dell'utente proprietario della categoria
     * @param categoria La categoria da cui rimuovere la sottocategoria
     * @param sottocategoria La sottocategoria da rimuovere
     */
    fun eliminaSottocategoria(userId: String, categoria: Categoria, sottocategoria: Sottocategoria) {
        val aggiornata = categoria.copy(sottocategorie = categoria.sottocategorie.filterNot { it.id == sottocategoria.id })
        aggiornaCategoria(userId, aggiornata)
    }
}
