package com.francesco.trackthat.caratteristiche.home.data.datasource

import com.francesco.trackthat.caratteristiche.data.model.Categoria
import com.francesco.trackthat.caratteristiche.data.model.Conto
import com.francesco.trackthat.caratteristiche.utils.Constants
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * DataSource remoto per la schermata Home che accede ai dati di Firebase Firestore
 * Fornisce conti e categorie dal cloud per sincronizzazione quando online
 */
class HomeRemoteDataSource(
    private val firestore: FirebaseFirestore
) {
    
    /**
     * Recupera tutti i conti dell'utente da Firebase Firestore
     * @param userId ID dell'utente di cui recuperare i conti
     * @return Lista dei conti dell'utente, lista vuota se non ce ne sono
     * @throws Exception se ci sono errori di rete o Firebase
     */
    suspend fun getConti(userId: String): List<Conto> {
        val snapshot = firestore
            .collection(Constants.Collections.UTENTI)
            .document(userId)
            .collection(Constants.Collections.CONTI)
            .get()
            .await()

        return snapshot.documents.mapNotNull { document ->
            document.toObject(Conto::class.java)?.copy(id = document.id)
        }
    }

    /**
     * Recupera tutte le categorie dell'utente da Firebase Firestore
     * @param userId ID dell'utente di cui recuperare le categorie
     * @return Lista delle categorie dell'utente, lista vuota se non ce ne sono
     * @throws Exception se ci sono errori di rete o Firebase
     */
    suspend fun getCategorie(userId: String): List<Categoria> {
        val snapshot = firestore
            .collection(Constants.Collections.UTENTI)
            .document(userId)
            .collection("categorie")
            .get()
            .await()

        return snapshot.documents.mapNotNull { document ->
            document.toObject(Categoria::class.java)?.copy(id = document.id)
        }
    }
}