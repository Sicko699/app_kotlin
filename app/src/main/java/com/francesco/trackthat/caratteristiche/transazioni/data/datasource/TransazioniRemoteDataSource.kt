package com.francesco.trackthat.caratteristiche.transazioni.data.datasource

import com.francesco.trackthat.caratteristiche.data.model.Transazione
import com.francesco.trackthat.caratteristiche.utils.Constants
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class TransazioniRemoteDataSource(private val firestore: FirebaseFirestore) {
    
    suspend fun getTransazioni(userId: String): List<Transazione> {
        val snapshot = firestore
            .collection("utenti")
            .document(userId)
            .collection("transazioni")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .await()

        return snapshot.documents.mapNotNull { 
            it.toObject(Transazione::class.java)?.copy(id = it.id) 
        }
    }
    
    suspend fun insert(userId: String, transazione: Transazione) {
        val collection = firestore
            .collection("utenti")
            .document(userId)
            .collection("transazioni")

        // Genera un nuovo documento in modo da avere l'id disponibile
        val docRef = collection.document()
        docRef
            .set(
                transazione.copy(
                    id = docRef.id,
                    profileId = userId,
                    timestamp = transazione.timestamp.takeIf { it != 0L } ?: System.currentTimeMillis()
                )
            )
            .await()

        // Aggiorna saldo conto principale
        updateContoSaldo(userId, transazione.contoId, transazione.importo)

        // Se è un trasferimento, aggiorna anche il conto destinazione
        if (transazione.tipo == Constants.TransactionTypes.TRANSFER && transazione.contoDestId.isNotBlank()) {
            updateContoSaldo(userId, transazione.contoDestId, -transazione.importo)
        }
        
        // Se è collegata a un obiettivo, aggiorna l'obiettivo
        if (transazione.obiettivoId.isNotBlank()) {
            updateObiettivoImporto(userId, transazione.obiettivoId, kotlin.math.abs(transazione.importo))
        }
    }
    
    suspend fun update(userId: String, transazione: Transazione) {
        val transazioniCollection = firestore
            .collection("utenti")
            .document(userId)
            .collection("transazioni")

        val docRef = transazioniCollection.document(transazione.id)
        val oldSnapshot = docRef.get().await()
        val vecchia = oldSnapshot.toObject(Transazione::class.java)?.copy(id = transazione.id)

        // Reverta la transazione precedente
        if (vecchia != null) {
            updateContoSaldo(userId, vecchia.contoId, -vecchia.importo)

            if (vecchia.tipo == Constants.TransactionTypes.TRANSFER && vecchia.contoDestId.isNotBlank()) {
                updateContoSaldo(userId, vecchia.contoDestId, vecchia.importo)
            }

            if (vecchia.obiettivoId.isNotBlank()) {
                updateObiettivoImporto(userId, vecchia.obiettivoId, -kotlin.math.abs(vecchia.importo))
            }
        }

        // Applica la nuova transazione
        docRef
            .set(
                transazione.copy(
                    profileId = userId,
                    timestamp = transazione.timestamp.takeIf { it != 0L } ?: System.currentTimeMillis()
                )
            )
            .await()

        updateContoSaldo(userId, transazione.contoId, transazione.importo)

        if (transazione.tipo == Constants.TransactionTypes.TRANSFER && transazione.contoDestId.isNotBlank()) {
            updateContoSaldo(userId, transazione.contoDestId, -transazione.importo)
        }

        if (transazione.obiettivoId.isNotBlank()) {
            updateObiettivoImporto(userId, transazione.obiettivoId, kotlin.math.abs(transazione.importo))
        }
    }
    
    suspend fun delete(userId: String, transazione: Transazione) {
        firestore
            .collection("utenti")
            .document(userId)
            .collection("transazioni")
            .document(transazione.id)
            .delete()
            .await()

        // Reverta gli effetti della transazione
        updateContoSaldo(userId, transazione.contoId, -transazione.importo)

        if (transazione.tipo == Constants.TransactionTypes.TRANSFER && transazione.contoDestId.isNotBlank()) {
            updateContoSaldo(userId, transazione.contoDestId, transazione.importo)
        }

        if (transazione.obiettivoId.isNotBlank()) {
            updateObiettivoImporto(userId, transazione.obiettivoId, -kotlin.math.abs(transazione.importo))
        }
    }
    
    private suspend fun updateContoSaldo(userId: String, contoId: String, importo: Double) {
        firestore
            .collection("utenti")
            .document(userId)
            .collection("conti")
            .document(contoId)
            .update("saldo", FieldValue.increment(importo))
            .await()
    }
    
    private suspend fun updateObiettivoImporto(userId: String, obiettivoId: String, importo: Double) {
        firestore
            .collection("utenti")
            .document(userId)
            .collection("obiettivi_risparmio")
            .document(obiettivoId)
            .update("importoAttuale", FieldValue.increment(importo))
            .await()
    }
}