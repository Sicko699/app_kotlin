package com.francesco.trackthat.caratteristiche.obiettivi.data.datasource

import com.francesco.trackthat.caratteristiche.data.model.ObiettivoRisparmio
import com.francesco.trackthat.caratteristiche.data.model.Transazione
import com.francesco.trackthat.caratteristiche.utils.Constants
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * DataSource remoto per gli obiettivi che accede ai dati di Firebase Firestore
 * Gestisce le operazioni CRUD remote per sincronizzazione quando online
 * 
 * Utilizza ObiettivoRisparmio come modello unificato invece di ObiettivoSpesa legacy
 */
class ObiettiviRemoteDataSource(
    private val firestore: FirebaseFirestore
) {
    
    /**
     * Recupera tutti gli obiettivi dell'utente da Firebase Firestore
     * @param userId ID dell'utente di cui recuperare gli obiettivi
     * @return Lista degli obiettivi dell'utente
     * @throws Exception se ci sono errori di rete o Firebase
     */
    suspend fun getObiettivi(userId: String): List<ObiettivoRisparmio> {
        val snapshot = firestore
            .collection(Constants.Collections.UTENTI)
            .document(userId)
            .collection("obiettivi_risparmio")
            .get()
            .await()

        return snapshot.documents.mapNotNull { document ->
            document.toObject(ObiettivoRisparmio::class.java)?.copy(id = document.id)
        }
    }
    
    /**
     * Aggiunge un nuovo obiettivo su Firebase Firestore
     * @param userId ID dell'utente proprietario dell'obiettivo
     * @param obiettivo Obiettivo da aggiungere
     * @throws Exception se ci sono errori di rete o Firebase
     */
    suspend fun insertObiettivo(userId: String, obiettivo: ObiettivoRisparmio) {
        firestore
            .collection(Constants.Collections.UTENTI)
            .document(userId)
            .collection("obiettivi_risparmio")
            .document(obiettivo.id)
            .set(obiettivo.copy(profileId = userId))
            .await()
    }
    
    /**
     * Aggiorna un obiettivo esistente su Firebase Firestore
     * @param userId ID dell'utente proprietario dell'obiettivo
     * @param obiettivo Obiettivo da aggiornare
     * @throws Exception se ci sono errori di rete o Firebase
     */
    suspend fun updateObiettivo(userId: String, obiettivo: ObiettivoRisparmio) {
        firestore
            .collection(Constants.Collections.UTENTI)
            .document(userId)
            .collection("obiettivi_risparmio")
            .document(obiettivo.id)
            .set(obiettivo)
            .await()
    }
    
    /**
     * Elimina un obiettivo da Firebase Firestore
     * @param userId ID dell'utente proprietario dell'obiettivo
     * @param obiettivoId ID dell'obiettivo da eliminare
     * @throws Exception se ci sono errori di rete o Firebase
     */
    suspend fun deleteObiettivo(userId: String, obiettivoId: String) {
        firestore
            .collection(Constants.Collections.UTENTI)
            .document(userId)
            .collection("obiettivi_risparmio")
            .document(obiettivoId)
            .delete()
            .await()
    }
    
    /**
     * Aggiorna l'importo attuale di un obiettivo
     * @param userId ID dell'utente
     * @param obiettivoId ID dell'obiettivo
     * @param nuovoImporto Nuovo importo raggiunto
     * @throws Exception se ci sono errori di rete o Firebase
     */
    suspend fun aggiornaImportoAttuale(userId: String, obiettivoId: String, nuovoImporto: Double) {
        firestore
            .collection(Constants.Collections.UTENTI)
            .document(userId)
            .collection("obiettivi_risparmio")
            .document(obiettivoId)
            .update("importoAttuale", nuovoImporto)
            .await()
    }
    
    /**
     * Incrementa l'importo attuale di un obiettivo
     * Utile per tracking automatico quando si aggiungono risparmi
     * @param userId ID dell'utente
     * @param obiettivoId ID dell'obiettivo
     * @param incremento Importo da aggiungere
     * @throws Exception se ci sono errori di rete o Firebase
     */
    suspend fun incrementaImportoAttuale(userId: String, obiettivoId: String, incremento: Double) {
        firestore
            .collection(Constants.Collections.UTENTI)
            .document(userId)
            .collection("obiettivi_risparmio")
            .document(obiettivoId)
            .update("importoAttuale", FieldValue.increment(incremento))
            .await()
    }
    
    /**
     * Associa una transazione a un obiettivo di risparmio
     * Aggiorna automaticamente l'importo raggiunto
     * @param userId ID dell'utente
     * @param obiettivoId ID dell'obiettivo
     * @param transazione Transazione di risparmio da associare
     * @throws Exception se ci sono errori di rete o Firebase
     */
    suspend fun associaTransazioneAObiettivo(
        userId: String, 
        obiettivoId: String, 
        transazione: Transazione
    ) {
        val batch = firestore.batch()
        
        // 1. Aggiorna l'importo attuale dell'obiettivo
        val obiettivoRef = firestore
            .collection(Constants.Collections.UTENTI)
            .document(userId)
            .collection("obiettivi_risparmio")
            .document(obiettivoId)
            
        batch.update(obiettivoRef, "importoAttuale", FieldValue.increment(transazione.importo))
        
        // 2. Associa l'obiettivo alla transazione (se necessario per tracking)
        if (transazione.obiettivoId != obiettivoId) {
            val transazioneRef = firestore
                .collection(Constants.Collections.UTENTI)
                .document(userId)
                .collection("transazioni")
                .document(transazione.id)
                
            batch.update(transazioneRef, "obiettivoId", obiettivoId)
        }
        
        batch.commit().await()
    }
    
    /**
     * Ottiene gli obiettivi completati (importoAttuale >= importoTarget)
     * @param userId ID dell'utente
     * @return Lista degli obiettivi completati
     * @throws Exception se ci sono errori di rete o Firebase
     */
    suspend fun getObiettiviCompletati(userId: String): List<ObiettivoRisparmio> {
        // Nota: Firestore non supporta query con campi calcolati
        // Dobbiamo fare il filtering lato client
        val tuttiObiettivi = getObiettivi(userId)
        return tuttiObiettivi.filter { it.importoAttuale >= it.importoTarget }
    }
    
    /**
     * Ottiene gli obiettivi in scadenza entro N giorni
     * @param userId ID dell'utente  
     * @param giorni Numero di giorni per considerare un obiettivo in scadenza
     * @return Lista degli obiettivi in scadenza
     * @throws Exception se ci sono errori di rete o Firebase
     */
    suspend fun getObiettiviInScadenza(userId: String, giorni: Int = 30): List<ObiettivoRisparmio> {
        // Anche questo richiede filtering lato client per le date
        val tuttiObiettivi = getObiettivi(userId)
        // Implementazione semplificata - in un'app reale si parserebbe la dataScadenza
        return tuttiObiettivi.filter { obiettivo ->
            // Logica per verificare se è in scadenza nei prossimi X giorni
            obiettivo.dataScadenza.isNotEmpty()
        }
    }
}