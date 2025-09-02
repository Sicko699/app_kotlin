package com.francesco.trackthat.caratteristiche.onboarding.data.viewModel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.francesco.trackthat.caratteristiche.data.model.Categoria
import com.francesco.trackthat.caratteristiche.data.model.Conto
import com.francesco.trackthat.caratteristiche.onboarding.data.DatiOnboarding
import com.francesco.trackthat.caratteristiche.onboarding.data.repository.RepositoryOnboarding
import kotlinx.coroutines.launch

/**
 * ViewModel per la gestione del processo di onboarding dell'utente
 * @param repository Repository per le operazioni di onboarding
 */
class ViewModelOnboarding(
    private val repository: RepositoryOnboarding = RepositoryOnboarding()
) : ViewModel() {

    /** Stato contenente tutti i dati raccolti durante l'onboarding */
    var dati = mutableStateOf(DatiOnboarding())
        private set

    /**
     * Aggiorna l'URI dell'avatar dell'utente
     * @param uri URI dell'immagine avatar selezionata
     */
    fun aggiornaAvatar(uri: String) {
        dati.value = dati.value.copy(avatarUri = uri)
    }

    /**
     * Aggiorna la lista dei conti configurati durante l'onboarding
     * @param conti Lista dei conti da salvare
     */
    fun aggiornaConti(conti: List<Conto>) {
        dati.value = dati.value.copy(conti = conti)
    }

    /**
     * Aggiorna la lista delle categorie configurate durante l'onboarding
     * @param categorie Lista delle categorie da salvare
     */
    fun aggiornaCategorie(categorie: List<Categoria>) {
        dati.value = dati.value.copy(categorie = categorie)
    }

    /**
     * Completa il processo di onboarding salvando tutti i dati raccolti
     * @param onComplete Callback eseguito al completamento con successo
     * @param onError Callback eseguito in caso di errore con messaggio di errore
     */
    fun completaOnboarding(onComplete: () -> Unit, onError: (String) -> Unit) {
        val userId = repository.getCurrentUserId()
        if (userId == null) {
            onError("Utente non loggato")
            return
        }

        viewModelScope.launch {
            try {
                repository.salvaDatiOnboarding(userId, dati.value.conti, dati.value.categorie)
                repository.updateFirstLogin(userId)
                onComplete()
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Errore")
            }
        }
    }
}
