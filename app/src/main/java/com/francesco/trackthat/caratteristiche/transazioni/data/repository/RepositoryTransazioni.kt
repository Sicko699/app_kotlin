package com.francesco.trackthat.caratteristiche.transazioni.data.repository

import com.francesco.trackthat.caratteristiche.data.model.Transazione
import com.francesco.trackthat.caratteristiche.utils.Constants
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

/**
 * Repository per la gestione delle transazioni su Firebase Firestore
 * Gestisce le operazioni CRUD per le transazioni e l'aggiornamento
 * automatico dei saldi dei conti associati
 * @param firestore Istanza di Firebase Firestore
 */
class RepositoryTransazioni(private val firestore: FirebaseFirestore) {

    /**
     * Recupera tutte le transazioni dell'utente da Firebase Firestore
     * ordinate per timestamp in ordine decrescente (più recenti per prime)
     * @param userId ID dell'utente di cui recuperare le transazioni
     * @return Lista delle transazioni dell'utente
     */
    suspend fun getTransazioni(userId: String): List<Transazione> {
        val snapshot = firestore
            .collection("utenti")
            .document(userId)
            .collection("transazioni")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .await()

        return snapshot.documents.mapNotNull { it.toObject(Transazione::class.java)?.copy(id = it.id) }
    }

    /**
     * Aggiunge una nuova transazione e aggiorna automaticamente i saldi dei conti
     * Crea la transazione su Firestore e aggiorna il saldo del conto principale.
     * Se è un trasferimento, aggiorna anche il saldo del conto destinazione.
     * @param userId ID dell'utente proprietario della transazione
     * @param transazione Transazione da aggiungere
     */
    suspend fun aggiungiTransazione(userId: String, transazione: Transazione) {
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

        firestore
            .collection("utenti")
            .document(userId)
            .collection("conti")
            .document(transazione.contoId)
            .update("saldo", FieldValue.increment(transazione.importo))
            .await()

        if (transazione.tipo == Constants.TransactionTypes.TRANSFER && transazione.contoDestId.isNotBlank()) {
            firestore
                .collection("utenti")
                .document(userId)
                .collection("conti")
                .document(transazione.contoDestId)
                .update("saldo", FieldValue.increment(-transazione.importo))
                .await()
        }
    }

    /**
     * Aggiorna una transazione esistente e ricalcola i saldi dei conti
     * Prima reverte gli effetti della transazione precedente sui saldi,
     * poi applica i nuovi valori della transazione aggiornata
     * @param userId ID dell'utente proprietario della transazione
     * @param transazione Transazione con i dati aggiornati
     */
    suspend fun aggiornaTransazione(userId: String, transazione: Transazione) {
        val transazioniCollection = firestore
            .collection("utenti")
            .document(userId)
            .collection("transazioni")

        val docRef = transazioniCollection.document(transazione.id)
        val oldSnapshot = docRef.get().await()
        val vecchia = oldSnapshot.toObject(Transazione::class.java)?.copy(id = transazione.id)

        if (vecchia != null) {
            firestore
                .collection("utenti")
                .document(userId)
                .collection("conti")
                .document(vecchia.contoId)
                .update("saldo", FieldValue.increment(-vecchia.importo))
                .await()

            if (vecchia.tipo == Constants.TransactionTypes.TRANSFER && vecchia.contoDestId.isNotBlank()) {
                firestore
                    .collection("utenti")
                    .document(userId)
                    .collection("conti")
                    .document(vecchia.contoDestId)
                    .update("saldo", FieldValue.increment(vecchia.importo))
                    .await()
            }

            if (vecchia.obiettivoId.isNotBlank()) {
                firestore
                    .collection("utenti")
                    .document(userId)
                    .collection("obiettivi_risparmio")
                    .document(vecchia.obiettivoId)
                    .update("importoAttuale", FieldValue.increment(-kotlin.math.abs(vecchia.importo)))
                    .await()
            }
        }

        docRef
            .set(
                transazione.copy(
                    profileId = userId,
                    timestamp = transazione.timestamp.takeIf { it != 0L } ?: System.currentTimeMillis()
                )
            )
            .await()

        firestore
            .collection("utenti")
            .document(userId)
            .collection("conti")
            .document(transazione.contoId)
            .update("saldo", FieldValue.increment(transazione.importo))
            .await()

        if (transazione.tipo == Constants.TransactionTypes.TRANSFER && transazione.contoDestId.isNotBlank()) {
            firestore
                .collection("utenti")
                .document(userId)
                .collection("conti")
                .document(transazione.contoDestId)
                .update("saldo", FieldValue.increment(-transazione.importo))
                .await()
        }

        if (transazione.obiettivoId.isNotBlank()) {
            firestore
                .collection("utenti")
                .document(userId)
                .collection("obiettivi_risparmio")
                .document(transazione.obiettivoId)
                .update("importoAttuale", FieldValue.increment(kotlin.math.abs(transazione.importo)))
                .await()
        }
    }

    /**
     * Elimina una transazione e reverte i suoi effetti sui saldi dei conti
     * Rimuove la transazione da Firestore e annulla le modifiche ai saldi
     * che erano state applicate quando la transazione era stata creata
     * @param userId ID dell'utente proprietario della transazione
     * @param transazione Transazione da eliminare
     */
    suspend fun eliminaTransazione(userId: String, transazione: Transazione) {
        firestore
            .collection("utenti")
            .document(userId)
            .collection("transazioni")
            .document(transazione.id)
            .delete()
            .await()

        firestore
            .collection("utenti")
            .document(userId)
            .collection("conti")
            .document(transazione.contoId)
            .update("saldo", FieldValue.increment(-transazione.importo))
            .await()

        if (transazione.tipo == Constants.TransactionTypes.TRANSFER && transazione.contoDestId.isNotBlank()) {
            firestore
                .collection("utenti")
                .document(userId)
                .collection("conti")
                .document(transazione.contoDestId)
                .update("saldo", FieldValue.increment(transazione.importo))
                .await()
        }

        if (transazione.obiettivoId.isNotBlank()) {
            firestore
                .collection("utenti")
                .document(userId)
                .collection("obiettivi_risparmio")
                .document(transazione.obiettivoId)
                .update("importoAttuale", FieldValue.increment(-kotlin.math.abs(transazione.importo)))
                .await()
        }
    }
}
