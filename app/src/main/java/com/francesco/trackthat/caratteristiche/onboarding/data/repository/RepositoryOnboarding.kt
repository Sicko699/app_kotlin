package com.francesco.trackthat.caratteristiche.onboarding.data.repository

import com.francesco.trackthat.caratteristiche.data.model.Categoria
import com.francesco.trackthat.caratteristiche.data.model.Conto
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Repository per la gestione del processo di onboarding dell'utente
 * Gestisce il salvataggio iniziale dei dati dell'utente (conti e categorie)
 * e l'aggiornamento dello stato del primo accesso
 */
class RepositoryOnboarding {
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    /**
     * Recupera l'ID dell'utente attualmente autenticato
     * @return ID dell'utente corrente se autenticato, null altrimenti
     */
    fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }

    /**
     * Salva i dati iniziali dell'onboarding per l'utente
     * Memorizza su Firebase i conti e le categorie create durante
     * il processo di setup iniziale dell'applicazione
     * @param userId ID dell'utente per cui salvare i dati
     * @param conti Lista dei conti iniziali da creare
     * @param categorie Lista delle categorie iniziali da creare
     */
    suspend fun salvaDatiOnboarding(userId: String, conti: List<Conto>, categorie: List<Categoria>) {
        val contiRef = firestore.collection("utenti").document(userId).collection("conti")
        for (conto in conti) {
            val contoConProfilo = conto.copy(profileId = userId)
            contiRef.document(contoConProfilo.id).set(contoConProfilo).await()
        }

        val categorieRef = firestore.collection("utenti").document(userId).collection("categorie")
        for (categoria in categorie) {
            val categoriaConProfilo = categoria.copy(profileId = userId)
            categorieRef.document(categoriaConProfilo.id).set(categoriaConProfilo).await()
        }
    }

    /**
     * Aggiorna il flag di primo accesso dell'utente
     * Marca l'utente come non più al primo accesso dopo aver
     * completato il processo di onboarding
     * @param userId ID dell'utente di cui aggiornare lo stato
     */
    suspend fun updateFirstLogin(userId: String) {
        firestore.collection("utenti").document(userId)
            .update("primoAccesso", false).await()
    }
}
