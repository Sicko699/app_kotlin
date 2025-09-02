package com.francesco.trackthat.caratteristiche.obiettivi.data.repository

import android.content.Context
import com.francesco.trackthat.caratteristiche.data.model.ObiettivoRisparmio
import com.francesco.trackthat.caratteristiche.data.model.Transazione
import com.francesco.trackthat.caratteristiche.data.repository.BaseUnifiedRepository
import com.francesco.trackthat.caratteristiche.obiettivi.data.datasource.ObiettiviLocalDataSource
import com.francesco.trackthat.caratteristiche.obiettivi.data.datasource.ObiettiviRemoteDataSource
import kotlinx.coroutines.flow.Flow

/**
 * Repository unificato per gli obiettivi che implementa offline-first architecture
 * Gestisce obiettivi di risparmio con cache locale e sincronizzazione cloud
 * Include tracking automatico dei progressi e notifiche di completamento
 * 
 * Strategia:
 * - Room: Single source of truth per obiettivi offline
 * - Firebase: Sync automatico quando online
 * - Tracking: Aggiornamento automatico importi con transazioni
 * - Offline-first: Obiettivi sempre visibili e aggiornabili
 */
class ObiettiviRepositoryUnified(
    override val localDataSource: ObiettiviLocalDataSource,
    override val remoteDataSource: ObiettiviRemoteDataSource,
    context: Context
) : BaseUnifiedRepository<ObiettivoRisparmio, ObiettiviLocalDataSource, ObiettiviRemoteDataSource>(
    localDataSource,
    remoteDataSource,
    context
) {
    
    /**
     * Flow reattivo degli obiettivi per UI che si aggiorna automaticamente
     * @param userId ID dell'utente
     * @return Flow che emette lista obiettivi ogni volta che cambiano
     */
    override fun getLocalFlow(userId: String): Flow<List<ObiettivoRisparmio>> {
        return localDataSource.getObiettiviFlow(userId)
    }
    
    /**
     * Ottiene gli obiettivi dalla cache locale
     * @param userId ID dell'utente
     * @return Lista degli obiettivi cached
     */
    override suspend fun getLocal(userId: String): List<ObiettivoRisparmio> {
        return localDataSource.getObiettivi(userId)
    }
    
    /**
     * Carica gli obiettivi da Firebase
     * @param userId ID dell'utente
     * @return Lista degli obiettivi da Firebase
     */
    override suspend fun getRemote(userId: String): List<ObiettivoRisparmio> {
        return remoteDataSource.getObiettivi(userId)
    }
    
    /**
     * Inserisce un obiettivo nella cache locale
     * @param item Obiettivo da inserire
     * @return ID dell'obiettivo inserito
     */
    override suspend fun insertLocal(item: ObiettivoRisparmio): String {
        return localDataSource.insertObiettivo(item)
    }
    
    /**
     * Aggiorna un obiettivo nella cache locale
     * @param item Obiettivo da aggiornare
     */
    override suspend fun updateLocal(item: ObiettivoRisparmio) {
        localDataSource.updateObiettivo(item)
    }
    
    /**
     * Elimina un obiettivo dalla cache locale
     * @param itemId ID dell'obiettivo da eliminare
     */
    override suspend fun deleteLocal(itemId: String) {
        localDataSource.deleteObiettivo(itemId)
    }
    
    /**
     * Marca un obiettivo come sincronizzato
     * @param itemId ID dell'obiettivo
     */
    override suspend fun markAsSyncedLocal(itemId: String) {
        localDataSource.markAsSynced(itemId)
    }
    
    /**
     * Ottiene gli obiettivi non sincronizzati
     * @param userId ID dell'utente
     * @return Lista obiettivi da sincronizzare
     */
    override suspend fun getUnsyncedLocal(userId: String): List<ObiettivoRisparmio> {
        return localDataSource.getUnsyncedObiettivi(userId)
    }
    
    /**
     * Verifica se ci sono obiettivi da sincronizzare
     * @param userId ID dell'utente
     * @return true se ci sono pending sync
     */
    override suspend fun hasPendingSyncLocal(userId: String): Boolean {
        return localDataSource.hasPendingSync(userId)
    }
    
    /**
     * Salva tutti gli obiettivi nella cache locale
     * @param items Lista obiettivi da salvare
     */
    override suspend fun insertAllLocal(items: List<ObiettivoRisparmio>) {
        localDataSource.insertAllObiettivi(items)
    }
    
    /**
     * Inserisce un obiettivo su Firebase
     * @param userId ID dell'utente
     * @param item Obiettivo da inserire
     */
    override suspend fun insertRemote(userId: String, item: ObiettivoRisparmio) {
        remoteDataSource.insertObiettivo(userId, item)
    }
    
    /**
     * Aggiorna un obiettivo su Firebase
     * @param userId ID dell'utente
     * @param item Obiettivo da aggiornare
     */
    override suspend fun updateRemote(userId: String, item: ObiettivoRisparmio) {
        remoteDataSource.updateObiettivo(userId, item)
    }
    
    /**
     * Elimina un obiettivo da Firebase
     * @param userId ID dell'utente
     * @param itemId ID dell'obiettivo da eliminare
     */
    override suspend fun deleteRemote(userId: String, itemId: String) {
        remoteDataSource.deleteObiettivo(userId, itemId)
    }
    
    /**
     * Aggiorna l'ID di un obiettivo
     * @param item Obiettivo originale
     * @param id Nuovo ID
     * @return Obiettivo con ID aggiornato
     */
    override fun updateItemId(item: ObiettivoRisparmio, id: String): ObiettivoRisparmio {
        return item.copy(id = id)
    }
    
    /**
     * Ottiene l'ID di un obiettivo
     * @param item Obiettivo
     * @return ID dell'obiettivo
     */
    override fun getItemId(item: ObiettivoRisparmio): String {
        return item.id
    }
    
    // === METODI SPECIFICI PER OBIETTIVI ===
    
    /**
     * Aggiorna l'importo attuale di un obiettivo
     * @param userId ID dell'utente
     * @param obiettivoId ID dell'obiettivo
     * @param nuovoImporto Nuovo importo raggiunto
     */
    suspend fun aggiornaImportoAttuale(userId: String, obiettivoId: String, nuovoImporto: Double) {
        // 1. Aggiorna subito in locale
        localDataSource.aggiornaImportoAttuale(obiettivoId, nuovoImporto)
        
        // 2. Sync con Firebase se online
        if (isOnline()) {
            try {
                remoteDataSource.aggiornaImportoAttuale(userId, obiettivoId, nuovoImporto)
                markAsSyncedLocal(obiettivoId)
            } catch (e: Exception) {
                // Rimane pending per sync successivo
            }
        }
    }
    
    /**
     * Associa una transazione di risparmio a un obiettivo
     * Aggiorna automaticamente l'importo raggiunto
     * @param userId ID dell'utente
     * @param obiettivoId ID dell'obiettivo
     * @param transazione Transazione di risparmio
     */
    suspend fun associaTransazioneAObiettivo(
        userId: String, 
        obiettivoId: String, 
        transazione: Transazione
    ) {
        val obiettivi = getLocal(userId)
        val obiettivo = obiettivi.find { it.id == obiettivoId }
        
        obiettivo?.let {
            val nuovoImporto = it.importoAttuale + transazione.importo
            aggiornaImportoAttuale(userId, obiettivoId, nuovoImporto)
            
            // Se online, aggiorna anche l'associazione su Firebase
            if (isOnline()) {
                try {
                    remoteDataSource.associaTransazioneAObiettivo(userId, obiettivoId, transazione)
                } catch (e: Exception) {
                    // L'aggiornamento locale è già fatto, sync più tardi
                }
            }
        }
    }
    
    /**
     * Calcola la percentuale di completamento di un obiettivo
     * @param obiettivo Obiettivo da analizzare
     * @return Percentuale completamento (0-100+)
     */
    fun calcolaPercentualeCompletamento(obiettivo: ObiettivoRisparmio): Double {
        return if (obiettivo.importoTarget > 0) {
            (obiettivo.importoAttuale / obiettivo.importoTarget) * 100
        } else {
            0.0
        }
    }
    
    /**
     * Ottiene gli obiettivi completati dell'utente
     * @param userId ID dell'utente
     * @return Lista degli obiettivi completati (importo >= target)
     */
    suspend fun getObiettiviCompletati(userId: String): List<ObiettivoRisparmio> {
        val tuttiObiettivi = getData(userId)
        return tuttiObiettivi.filter { it.importoAttuale >= it.importoTarget }
    }
    
    /**
     * Ottiene gli obiettivi in corso (non ancora completati)
     * @param userId ID dell'utente
     * @return Lista degli obiettivi ancora in corso
     */
    suspend fun getObiettiviInCorso(userId: String): List<ObiettivoRisparmio> {
        val tuttiObiettivi = getData(userId)
        return tuttiObiettivi.filter { it.importoAttuale < it.importoTarget }
    }
    
    /**
     * Calcola l'importo totale risparmiato dall'utente
     * @param userId ID dell'utente
     * @return Somma di tutti gli importi attuali degli obiettivi
     */
    suspend fun calcolaTotaleRisparmiato(userId: String): Double {
        val obiettivi = getData(userId)
        return obiettivi.sumOf { it.importoAttuale }
    }
    
    /**
     * Calcola l'importo totale target dell'utente
     * @param userId ID dell'utente
     * @return Somma di tutti gli importi target degli obiettivi
     */
    suspend fun calcolaTotaleTarget(userId: String): Double {
        val obiettivi = getData(userId)
        return obiettivi.sumOf { it.importoTarget }
    }
    
    /**
     * Verifica se un obiettivo è stato appena completato
     * Utile per mostrare notifiche di completamento
     * @param obiettivo Obiettivo da verificare
     * @return true se l'obiettivo è completato (importo >= target)
     */
    fun isObiettivoCompletato(obiettivo: ObiettivoRisparmio): Boolean {
        return obiettivo.importoAttuale >= obiettivo.importoTarget
    }
    
    /**
     * Calcola quanto manca al completamento di un obiettivo
     * @param obiettivo Obiettivo da analizzare
     * @return Importo rimanente (0 se già completato)
     */
    fun calcolaImportoRimanente(obiettivo: ObiettivoRisparmio): Double {
        val rimanente = obiettivo.importoTarget - obiettivo.importoAttuale
        return maxOf(0.0, rimanente)
    }
}