package com.francesco.trackthat.caratteristiche.transazioni.data.repository

import android.content.Context
import com.francesco.trackthat.caratteristiche.conti.data.datasource.ContiLocalDataSource
import com.francesco.trackthat.caratteristiche.data.model.Transazione
import com.francesco.trackthat.caratteristiche.transazioni.data.datasource.TransazioniLocalDataSource
import com.francesco.trackthat.caratteristiche.transazioni.data.datasource.TransazioniRemoteDataSource
import com.francesco.trackthat.caratteristiche.utils.NetworkUtils
import com.francesco.trackthat.caratteristiche.utils.Constants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onStart

/**
 * Repository unificato per Transazioni che gestisce:
 * - Offline-first architecture con Room come single source of truth
 * - Sincronizzazione automatica con Firebase quando online
 * - Cache locale per funzionalità offline
 * - Aggiornamenti automatici dei saldi dei conti
 */
class TransazioniRepositoryUnified(
    private val localDataSource: TransazioniLocalDataSource,
    private val remoteDataSource: TransazioniRemoteDataSource,
    private val contiLocalDataSource: ContiLocalDataSource,
    private val context: Context
) {
    
    /**
     * Flow reattivo per l'UI - legge sempre da Room (single source of truth)
     * Effettua sync iniziale solo se necessario
     */
    fun getTransazioniFlow(userId: String): Flow<List<Transazione>> {
        return localDataSource.getTransazioniFlow(userId)
            .onStart { 
                // Sync solo se cache locale è vuota e siamo online
                if (NetworkUtils.isNetworkAvailable(context)) {
                    val localCount = localDataSource.getTransazioni(userId).size
                    if (localCount == 0) {
                        syncFromRemote(userId)
                    }
                }
            }
    }
    
    /**
     * Caricamento transazioni con fallback offline
     */
    suspend fun getTransazioni(userId: String): List<Transazione> {
        return localDataSource.getTransazioni(userId)
    }
    
    /**
     * Forza la sincronizzazione da remoto (per refresh manuali)
     */
    suspend fun forceSync(userId: String) {
        if (NetworkUtils.isNetworkAvailable(context)) {
            syncFromRemote(userId)
        }
    }
    
    /**
     * Aggiunge una nuova transazione con sync automatico
     */
    suspend fun aggiungiTransazione(userId: String, transazione: Transazione) {
        // 1. Salva subito in locale (UI si aggiorna immediatamente)
        val transazioneId = localDataSource.insert(transazione)
        val transazioneConId = transazione.copy(id = transazioneId)
        
        // 2. Aggiorna il saldo del conto localmente
        updateSaldiLocali(transazioneConId, true)
        
        // 3. Prova sync immediato se online
        if (NetworkUtils.isNetworkAvailable(context)) {
            try {
                remoteDataSource.insert(userId, transazioneConId)
                localDataSource.markAsSynced(transazioneId)
            } catch (e: Exception) {
                // Rimane pending per sync successivo
            }
        }
    }
    
    /**
     * Aggiorna una transazione esistente con sync automatico
     */
    suspend fun aggiornaTransazione(userId: String, nuovaTransazione: Transazione) {
        // 1. Ottieni la transazione precedente per revertire i saldi
        val vecchiaTransazione = localDataSource.getById(nuovaTransazione.id)
        
        // 2. Reverta i saldi della vecchia transazione
        vecchiaTransazione?.let { updateSaldiLocali(it, false) }
        
        // 3. Aggiorna la transazione in locale
        localDataSource.update(nuovaTransazione)
        
        // 4. Applica i saldi della nuova transazione
        updateSaldiLocali(nuovaTransazione, true)
        
        // 5. Prova sync immediato se online
        if (NetworkUtils.isNetworkAvailable(context)) {
            try {
                remoteDataSource.update(userId, nuovaTransazione)
                localDataSource.markAsSynced(nuovaTransazione.id)
            } catch (e: Exception) {
                // Rimane pending per sync successivo
            }
        }
    }
    
    /**
     * Elimina una transazione con sync automatico
     */
    suspend fun eliminaTransazione(userId: String, transazione: Transazione) {
        // 1. Reverta i saldi localmente
        updateSaldiLocali(transazione, false)
        
        // 2. Elimina da locale
        localDataSource.delete(transazione.id)
        
        // 3. Prova eliminazione remota se online
        if (NetworkUtils.isNetworkAvailable(context)) {
            try {
                remoteDataSource.delete(userId, transazione)
            } catch (e: Exception) {
                // L'eliminazione locale è sufficiente
            }
        }
    }
    
    /**
     * Ottieni transazioni per conto specifico
     */
    suspend fun getTransazioniByContoId(userId: String, contoId: String): List<Transazione> {
        return localDataSource.getTransazioniByContoId(userId, contoId)
    }
    
    /**
     * Ottieni transazioni per categoria specifica
     */
    suspend fun getTransazioniByCategoriaId(userId: String, categoriaId: String): List<Transazione> {
        return localDataSource.getTransazioniByCategoriaId(userId, categoriaId)
    }
    
    /**
     * Sincronizza tutte le modifiche pending con Firebase
     */
    suspend fun syncPendingChanges(userId: String) {
        if (!NetworkUtils.isNetworkAvailable(context)) return
        
        val unsyncedTransazioni = localDataSource.getUnsyncedTransazioni(userId)
        
        for (transazione in unsyncedTransazioni) {
            try {
                remoteDataSource.update(userId, transazione)
                localDataSource.markAsSynced(transazione.id)
            } catch (e: Exception) {
                // Continua con le altre transazioni
            }
        }
    }
    
    /**
     * Verifica se ci sono modifiche da sincronizzare
     */
    suspend fun hasPendingSync(userId: String): Boolean {
        return localDataSource.hasPendingSync(userId)
    }
    
    /**
     * Verifica stato connessione
     */
    fun isOnline(): Boolean {
        return NetworkUtils.isNetworkAvailable(context)
    }
    
    /**
     * Sincronizza i dati da remoto a locale
     */
    private suspend fun syncFromRemote(userId: String) {
        try {
            val remoteTransazioni = remoteDataSource.getTransazioni(userId)
            localDataSource.insertAll(remoteTransazioni)
        } catch (e: Exception) {
            // Silently fail - l'UI mostrerà i dati cached
        }
    }
    
    /**
     * Aggiorna i saldi dei conti localmente
     * @param transazione La transazione da applicare
     * @param applica true per applicare, false per revertire
     */
    private suspend fun updateSaldiLocali(transazione: Transazione, applica: Boolean) {
        val multiplier = if (applica) 1.0 else -1.0
        
        try {
            // Aggiorna il saldo del conto principale
            val contoCorrente = contiLocalDataSource.getById(transazione.contoId)
            contoCorrente?.let { conto ->
                val nuovoSaldo = conto.saldo + (transazione.importo * multiplier)
                contiLocalDataSource.updateSaldo(transazione.contoId, nuovoSaldo)
            }
            
            // Se è un trasferimento, aggiorna anche il conto destinazione
            if (transazione.tipo == Constants.TransactionTypes.TRANSFER && transazione.contoDestId.isNotBlank()) {
                val contoDestinazione = contiLocalDataSource.getById(transazione.contoDestId)
                contoDestinazione?.let { conto ->
                    val nuovoSaldo = conto.saldo + (-transazione.importo * multiplier)
                    contiLocalDataSource.updateSaldo(transazione.contoDestId, nuovoSaldo)
                }
            }
        } catch (e: Exception) {
            // Log dell'errore ma non bloccare l'operazione
        }
    }
}