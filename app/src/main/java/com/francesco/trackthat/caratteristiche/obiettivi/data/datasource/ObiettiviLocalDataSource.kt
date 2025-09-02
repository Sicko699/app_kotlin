package com.francesco.trackthat.caratteristiche.obiettivi.data.datasource

import android.content.Context
import com.francesco.trackthat.caratteristiche.data.DatabaseManager
import com.francesco.trackthat.caratteristiche.data.local.entity.toEntity
import com.francesco.trackthat.caratteristiche.data.local.entity.toObiettivoRisparmio
import com.francesco.trackthat.caratteristiche.data.model.ObiettivoRisparmio
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

/**
 * DataSource locale per gli obiettivi che accede ai dati di Room
 * Fornisce obiettivi dalla cache locale per funzionalità offline
 * 
 * Nota: Utilizza ObiettivoRisparmio dal database esistente
 * ObiettivoSpesa potrebbe essere un modello legacy non più utilizzato
 */
class ObiettiviLocalDataSource(private val context: Context) {
    
    private val database = DatabaseManager.getDatabase(context)
    private val obiettivoRisparmioDao = database.obiettivoRisparmioDao()
    
    /**
     * Ottiene un Flow degli obiettivi per l'UI reattiva
     * @param userId ID dell'utente
     * @return Flow che emette lista obiettivi ogni volta che cambiano
     */
    fun getObiettiviFlow(userId: String): Flow<List<ObiettivoRisparmio>> {
        return obiettivoRisparmioDao.getAllByProfileId(userId).map { entities ->
            entities.map { it.toObiettivoRisparmio() }
        }
    }
    
    /**
     * Ottiene tutti gli obiettivi dell'utente dalla cache locale
     * @param userId ID dell'utente
     * @return Lista degli obiettivi cached
     */
    suspend fun getObiettivi(userId: String): List<ObiettivoRisparmio> {
        return obiettivoRisparmioDao.getAllByProfileIdSuspend(userId).map { it.toObiettivoRisparmio() }
    }
    
    /**
     * Inserisce un nuovo obiettivo nella cache locale
     * @param obiettivo Obiettivo da inserire
     * @return ID dell'obiettivo inserito
     */
    suspend fun insertObiettivo(obiettivo: ObiettivoRisparmio): String {
        val id = if (obiettivo.id.isEmpty()) UUID.randomUUID().toString() else obiettivo.id
        val entity = obiettivo.toEntity().copy(id = id, isSynced = false)
        obiettivoRisparmioDao.insert(entity)
        return id
    }
    
    /**
     * Aggiorna un obiettivo esistente nella cache locale
     * @param obiettivo Obiettivo da aggiornare
     */
    suspend fun updateObiettivo(obiettivo: ObiettivoRisparmio) {
        val entity = obiettivo.toEntity().copy(isSynced = false)
        obiettivoRisparmioDao.update(entity)
    }
    
    /**
     * Elimina un obiettivo dalla cache locale
     * @param obiettivoId ID dell'obiettivo da eliminare
     */
    suspend fun deleteObiettivo(obiettivoId: String) {
        obiettivoRisparmioDao.deleteById(obiettivoId)
    }
    
    /**
     * Salva tutti gli obiettivi nella cache locale
     * @param obiettivi Lista degli obiettivi da salvare
     */
    suspend fun insertAllObiettivi(obiettivi: List<ObiettivoRisparmio>) {
        val entities = obiettivi.map { it.toEntity().copy(isSynced = true) }
        obiettivoRisparmioDao.insertAll(entities)
    }
    
    /**
     * Marca un obiettivo come sincronizzato
     * @param obiettivoId ID dell'obiettivo da marcare
     */
    suspend fun markAsSynced(obiettivoId: String) {
        obiettivoRisparmioDao.markAsSynced(obiettivoId)
    }
    
    /**
     * Ottiene gli obiettivi non sincronizzati
     * @param userId ID dell'utente
     * @return Lista degli obiettivi da sincronizzare
     */
    suspend fun getUnsyncedObiettivi(userId: String): List<ObiettivoRisparmio> {
        return obiettivoRisparmioDao.getUnsyncedByProfileId(userId).map { it.toObiettivoRisparmio() }
    }
    
    /**
     * Verifica se ci sono obiettivi non sincronizzati
     * @param userId ID dell'utente
     * @return true se ci sono dati da sincronizzare
     */
    suspend fun hasPendingSync(userId: String): Boolean {
        return obiettivoRisparmioDao.getUnsyncedByProfileId(userId).isNotEmpty()
    }
    
    /**
     * Conta il numero di obiettivi dell'utente
     * @param userId ID dell'utente
     * @return Numero di obiettivi cached
     */
    suspend fun getCountByProfileId(userId: String): Int {
        return obiettivoRisparmioDao.getCountByProfileId(userId)
    }
    
    /**
     * Aggiorna l'importo attuale di un obiettivo (per tracking automatico)
     * @param obiettivoId ID dell'obiettivo
     * @param nuovoImporto Nuovo importo raggiunto
     */
    suspend fun aggiornaImportoAttuale(obiettivoId: String, nuovoImporto: Double) {
        obiettivoRisparmioDao.updateImportoAttuale(obiettivoId, nuovoImporto)
        // Marca come non sincronizzato per aggiornare Firebase
        obiettivoRisparmioDao.markAsUnsynced(obiettivoId)
    }
}