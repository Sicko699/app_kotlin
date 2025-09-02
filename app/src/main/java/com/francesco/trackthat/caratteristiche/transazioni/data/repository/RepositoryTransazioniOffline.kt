package com.francesco.trackthat.caratteristiche.transazioni.data.repository

import android.content.Context
import com.francesco.trackthat.caratteristiche.data.local.TrackThatDatabase
import com.francesco.trackthat.caratteristiche.data.local.entity.toEntity
import com.francesco.trackthat.caratteristiche.data.local.entity.toTransazione
import com.francesco.trackthat.caratteristiche.data.model.Transazione
import com.francesco.trackthat.caratteristiche.utils.NetworkUtils
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

/**
 * Repository offline per la gestione delle transazioni con sincronizzazione opzionale
 * Implementa una strategia offline-first che mantiene i dati localmente e sincronizza
 * con Firebase quando la connessione è disponibile
 * @param firestore Istanza Firestore per la sincronizzazione remota
 * @param database Database locale Room per la persistenza offline
 * @param context Context dell'applicazione per verificare la connettività
 */
class RepositoryTransazioniOffline(
    private val firestore: FirebaseFirestore,
    private val database: TrackThatDatabase,
    private val context: Context
) {
    private val transazioneDao = database.transazioneDao()
    private val originalRepo = RepositoryTransazioni(firestore)

    /**
     * Fornisce un Flow reattivo delle transazioni dell'utente dal database locale
     * @param userId ID dell'utente di cui recuperare le transazioni
     * @return Flow<List<Transazione>> che emette aggiornamenti automatici della lista
     */
    fun getTransazioniFlow(userId: String): Flow<List<Transazione>> {
        return transazioneDao.getAllByProfileId(userId).map { entities ->
            entities.map { it.toTransazione() }
        }
    }

    /**
     * Recupera tutte le transazioni dell'utente con strategia offline-first
     * Se online, sincronizza con Firebase e aggiorna la cache locale
     * Se offline, utilizza solo i dati cached localmente
     * @param userId ID dell'utente di cui recuperare le transazioni
     * @return Lista delle transazioni dell'utente
     */
    suspend fun getTransazioni(userId: String): List<Transazione> {
        val isConnected = NetworkUtils.isNetworkAvailable(context)
        
        return if (isConnected) {
            try {
                val remoteTransazioni = originalRepo.getTransazioni(userId)
                transazioneDao.insertAll(remoteTransazioni.map { it.toEntity() })
                remoteTransazioni
            } catch (e: Exception) {
                transazioneDao.getAllByProfileId(userId).map { entities ->
                    entities.map { it.toTransazione() }
                }.let { flow ->
                    val result = mutableListOf<Transazione>()
                    flow.collect { result.addAll(it) }
                    result
                }
            }
        } else {
            transazioneDao.getAllByProfileId(userId).map { entities ->
                entities.map { it.toTransazione() }
            }.let { flow ->
                val result = mutableListOf<Transazione>()
                flow.collect { result.addAll(it) }
                result
            }
        }
    }

    /**
     * Aggiunge una nuova transazione con sincronizzazione automatica
     * Salva immediatamente la transazione nel database locale e tenta
     * la sincronizzazione con Firebase se online
     * @param userId ID dell'utente proprietario della transazione
     * @param transazione Transazione da aggiungere
     */
    suspend fun aggiungiTransazione(userId: String, transazione: Transazione) {
        val transazioneConId = if (transazione.id.isEmpty()) {
            transazione.copy(id = UUID.randomUUID().toString())
        } else transazione

        val entity = transazioneConId.toEntity().copy(isSynced = false)
        transazioneDao.insert(entity)

        if (NetworkUtils.isNetworkAvailable(context)) {
            try {
                originalRepo.aggiungiTransazione(userId, transazioneConId)
                transazioneDao.markAsSynced(transazioneConId.id)
            } catch (e: Exception) {
                // Operazione salvata offline, sarà sincronizzata più tardi
            }
        }
    }

    /**
     * Aggiorna una transazione esistente con sincronizzazione automatica
     * Aggiorna immediatamente nel database locale e tenta la sincronizzazione
     * con Firebase se online
     * @param userId ID dell'utente proprietario della transazione
     * @param transazione Transazione con i dati aggiornati
     */
    suspend fun aggiornaTransazione(userId: String, transazione: Transazione) {
        val entity = transazione.toEntity().copy(isSynced = false, lastModified = System.currentTimeMillis())
        transazioneDao.update(entity)

        if (NetworkUtils.isNetworkAvailable(context)) {
            try {
                originalRepo.aggiornaTransazione(userId, transazione)
                transazioneDao.markAsSynced(transazione.id)
            } catch (e: Exception) {
                // Aggiornamento salvato offline, sarà sincronizzato più tardi
            }
        }
    }

    /**
     * Elimina una transazione con sincronizzazione automatica
     * Rimuove immediatamente dal database locale e tenta l'eliminazione
     * da Firebase se online
     * @param userId ID dell'utente proprietario della transazione
     * @param transazione Transazione da eliminare
     */
    suspend fun eliminaTransazione(userId: String, transazione: Transazione) {
        transazioneDao.deleteById(transazione.id)

        if (NetworkUtils.isNetworkAvailable(context)) {
            try {
                originalRepo.eliminaTransazione(userId, transazione)
            } catch (e: Exception) {
                // Marcato per eliminazione, sarà sincronizzato più tardi
                // Per ora eliminiamo localmente, ma potremmo implementare un flag di eliminazione
            }
        }
    }

    /**
     * Sincronizza tutte le modifiche non sincronizzate con Firebase
     * Processa tutte le transazioni marcate come non sincronizzate
     * e le invia a Firebase se la connessione è disponibile
     * @param userId ID dell'utente di cui sincronizzare le transazioni
     */
    suspend fun syncPendingChanges(userId: String) {
        if (!NetworkUtils.isNetworkAvailable(context)) return

        val unsyncedTransazioni = transazioneDao.getUnsyncedByProfileId(userId)
        
        for (entity in unsyncedTransazioni) {
            try {
                val transazione = entity.toTransazione()
                if (entity.lastModified > 0) {
                    originalRepo.aggiornaTransazione(userId, transazione)
                } else {
                    originalRepo.aggiungiTransazione(userId, transazione)
                }
                transazioneDao.markAsSynced(entity.id)
            } catch (e: Exception) {
                // Continua con le altre transazioni
            }
        }
    }
}