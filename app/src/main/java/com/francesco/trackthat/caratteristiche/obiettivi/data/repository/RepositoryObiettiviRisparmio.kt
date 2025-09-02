package com.francesco.trackthat.caratteristiche.obiettivi.data.repository

import com.francesco.trackthat.caratteristiche.data.model.ObiettivoRisparmio
import com.francesco.trackthat.caratteristiche.utils.Constants
import com.francesco.trackthat.caratteristiche.data.model.Transazione
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.time.LocalDate
import kotlinx.coroutines.tasks.await

/**
 * Repository per la gestione degli obiettivi di risparmio su Firebase Firestore.
 * Gestisce le operazioni CRUD per gli obiettivi e l'allocazione dei fondi.
 */
class RepositoryObiettiviRisparmio(
    /** Istanza di Firebase Firestore per l'accesso remoto ai dati */
    private val firestore: FirebaseFirestore
) {

    /**
     * Recupera tutti gli obiettivi di risparmio dell'utente
     * @param userId ID dell'utente di cui recuperare gli obiettivi
     * @return Lista degli obiettivi di risparmio dell'utente
     */
    suspend fun getObiettivi(userId: String): List<ObiettivoRisparmio> {
        val snapshot = firestore
            .collection("utenti")
            .document(userId)
            .collection("obiettivi_risparmio")
            .get()
            .await()
        return snapshot.documents.mapNotNull {
            it.toObject(ObiettivoRisparmio::class.java)?.copy(id = it.id)
        }
    }

    /**
     * Aggiunge un nuovo obiettivo di risparmio per l'utente
     * @param userId ID dell'utente proprietario dell'obiettivo
     * @param obiettivo Obiettivo di risparmio da aggiungere
     */
    suspend fun aggiungiObiettivo(userId: String, obiettivo: ObiettivoRisparmio) {
        firestore
            .collection("utenti")
            .document(userId)
            .collection("obiettivi_risparmio")
            .add(obiettivo.copy(profileId = userId))
            .await()
    }

    /**
     * Aggiorna un obiettivo di risparmio esistente
     * @param userId ID dell'utente proprietario dell'obiettivo
     * @param obiettivo Obiettivo di risparmio con i dati aggiornati
     */
    suspend fun aggiornaObiettivo(userId: String, obiettivo: ObiettivoRisparmio) {
        firestore
            .collection("utenti")
            .document(userId)
            .collection("obiettivi_risparmio")
            .document(obiettivo.id)
            .set(obiettivo.copy(profileId = userId))
            .await()
    }

    /**
     * Elimina un obiettivo di risparmio esistente
     * @param userId ID dell'utente proprietario dell'obiettivo
     * @param obiettivoId ID dell'obiettivo da eliminare
     */
    suspend fun eliminaObiettivo(userId: String, obiettivoId: String) {
        firestore
            .collection("utenti")
            .document(userId)
            .collection("obiettivi_risparmio")
            .document(obiettivoId)
            .delete()
            .await()
    }

    /**
     * Alloca fondi da un conto verso un obiettivo di risparmio.
     * Crea una transazione di allocazione fondi, aggiorna il saldo del conto
     * e incrementa l'importo attuale dell'obiettivo.
     * @param userId ID dell'utente
     * @param obiettivoId ID dell'obiettivo verso cui allocare i fondi
     * @param contoId ID del conto da cui prelevare i fondi
     * @param importo Importo da allocare all'obiettivo
     */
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

        firestore
            .collection("utenti")
            .document(userId)
            .collection("obiettivi_risparmio")
            .document(obiettivoId)
            .update("importoAttuale", FieldValue.increment(importo))
            .await()
    }
}
