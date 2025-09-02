package com.francesco.trackthat.caratteristiche.conti.data.datasource

import com.francesco.trackthat.caratteristiche.data.model.Conto
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * DataSource remoto per la gestione dei conti tramite Firestore
 * @param firestore Istanza di Firebase Firestore per l'accesso ai dati remoti
 */
class ContiRemoteDataSource(private val firestore: FirebaseFirestore) {
    
    suspend fun getConti(userId: String): List<Conto> {
        val snapshot = firestore
            .collection("utenti")
            .document(userId)
            .collection("conti")
            .get()
            .await()
        return snapshot.documents.mapNotNull { 
            it.toObject(Conto::class.java)?.copy(id = it.id) 
        }
    }
    
    suspend fun insert(userId: String, conto: Conto) {
        firestore
            .collection("utenti")
            .document(userId)
            .collection("conti")
            .add(conto.copy(profileId = userId))
            .await()
    }
    
    suspend fun update(userId: String, conto: Conto) {
        firestore
            .collection("utenti")
            .document(userId)
            .collection("conti")
            .document(conto.id)
            .set(conto.copy(profileId = userId))
            .await()
    }
    
    suspend fun delete(userId: String, contoId: String) {
        firestore
            .collection("utenti")
            .document(userId)
            .collection("conti")
            .document(contoId)
            .delete()
            .await()
    }
}