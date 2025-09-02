package com.francesco.trackthat.caratteristiche.obiettivi.data.repository

import com.francesco.trackthat.caratteristiche.data.model.ObiettivoSpesa
import com.francesco.trackthat.caratteristiche.utils.Constants
import com.francesco.trackthat.caratteristiche.data.model.Transazione
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Repository per la gestione degli obiettivi di spesa su Firebase.
 */
class RepositoryObiettivi(private val firestore: FirebaseFirestore) {

    suspend fun getObiettivi(userId: String): List<ObiettivoSpesa> {
        val snapshot = firestore
            .collection("utenti")
            .document(userId)
            .collection("obiettivi")
            .get()
            .await()
        return snapshot.documents.mapNotNull { it.toObject(ObiettivoSpesa::class.java)?.copy(id = it.id) }
    }

    suspend fun aggiungiObiettivo(userId: String, obiettivo: ObiettivoSpesa) {
        firestore
            .collection("utenti")
            .document(userId)
            .collection("obiettivi")
            .add(obiettivo.copy(profileId = userId))
            .await()
    }

    suspend fun aggiornaObiettivo(userId: String, obiettivo: ObiettivoSpesa) {
        firestore
            .collection("utenti")
            .document(userId)
            .collection("obiettivi")
            .document(obiettivo.id)
            .set(obiettivo.copy(profileId = userId))
            .await()
    }

    suspend fun eliminaObiettivo(userId: String, obiettivoId: String) {
        firestore
            .collection("utenti")
            .document(userId)
            .collection("obiettivi")
            .document(obiettivoId)
            .delete()
            .await()
    }

    suspend fun allocaFondi(
        userId: String,
        obiettivoId: String,
        contoId: String,
        importo: Double
    ) {
        val transazione = Transazione(
            importo = -importo,
            data = java.time.LocalDate.now().toString(),
            contoId = contoId,
            contoDestId = "",
            categoriaId = "",
            sottocategoriaId = "",
            profileId = userId,
            nome = Constants.TransactionTypes.GOAL_ALLOCATION,
            tipo = Constants.TransactionTypes.EXPENSE,
            obiettivoId = obiettivoId
        )

        // Aggiunge la transazione e aggiorna il saldo del conto
        val collection = firestore
            .collection("utenti")
            .document(userId)
            .collection("transazioni")

        val docRef = collection.document()
        docRef
            .set(
                transazione.copy(
                    id = docRef.id,
                    timestamp = System.currentTimeMillis()
                )
            )
            .await()

        firestore
            .collection("utenti")
            .document(userId)
            .collection("conti")
            .document(contoId)
            .update("saldo", FieldValue.increment(transazione.importo))
            .await()

        // Incrementa l'importo allocato nell'obiettivo
        firestore
            .collection("utenti")
            .document(userId)
            .collection("obiettivi")
            .document(obiettivoId)
            .update("importoAttuale", FieldValue.increment(importo))
            .await()
    }
}
