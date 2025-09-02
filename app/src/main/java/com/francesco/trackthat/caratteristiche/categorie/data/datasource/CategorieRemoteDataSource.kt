package com.francesco.trackthat.caratteristiche.categorie.data.datasource

import com.francesco.trackthat.caratteristiche.data.model.Categoria
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * DataSource remoto per la gestione delle categorie tramite Firestore
 * @param firestore Istanza di Firebase Firestore per l'accesso ai dati remoti
 */
class CategorieRemoteDataSource(private val firestore: FirebaseFirestore) {
    
    suspend fun getCategorie(userId: String): List<Categoria> {
        val snapshot = firestore
            .collection("utenti")
            .document(userId)
            .collection("categorie")
            .get()
            .await()
        return snapshot.documents.mapNotNull { 
            it.toObject(Categoria::class.java)?.copy(id = it.id) 
        }
    }
    
    suspend fun insert(userId: String, categoria: Categoria) {
        firestore
            .collection("utenti")
            .document(userId)
            .collection("categorie")
            .add(categoria.copy(profileId = userId))
            .await()
    }
    
    suspend fun update(userId: String, categoria: Categoria) {
        firestore
            .collection("utenti")
            .document(userId)
            .collection("categorie")
            .document(categoria.id)
            .set(categoria.copy(profileId = userId))
            .await()
    }
    
    suspend fun delete(userId: String, categoriaId: String) {
        firestore
            .collection("utenti")
            .document(userId)
            .collection("categorie")
            .document(categoriaId)
            .delete()
            .await()
    }
}