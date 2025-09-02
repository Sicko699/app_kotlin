package com.francesco.trackthat.caratteristiche.transazioni.data.datasource

import com.francesco.trackthat.caratteristiche.data.local.dao.TransazioneDao
import com.francesco.trackthat.caratteristiche.data.local.entity.toEntity
import com.francesco.trackthat.caratteristiche.data.local.entity.toTransazione
import com.francesco.trackthat.caratteristiche.data.model.Transazione
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import java.util.UUID

/**
 * DataSource locale per la gestione delle transazioni tramite database Room
 * @param transazioneDao DAO per l'accesso ai dati delle transazioni
 */
class TransazioniLocalDataSource(private val transazioneDao: TransazioneDao) {
    
    fun getTransazioniFlow(userId: String): Flow<List<Transazione>> {
        return transazioneDao.getAllByProfileId(userId).map { entities ->
            entities.map { it.toTransazione() }
        }
    }
    
    suspend fun getTransazioni(userId: String): List<Transazione> {
        return transazioneDao.getAllByProfileIdSuspend(userId).map { it.toTransazione() }
    }
    
    suspend fun getById(transazioneId: String): Transazione? {
        return transazioneDao.getById(transazioneId)?.toTransazione()
    }
    
    suspend fun insert(transazione: Transazione): String {
        val transazioneConId = if (transazione.id.isEmpty()) {
            transazione.copy(id = UUID.randomUUID().toString())
        } else transazione
        
        val entity = transazioneConId.toEntity().copy(
            isSynced = false,
            lastModified = System.currentTimeMillis()
        )
        transazioneDao.insert(entity)
        return transazioneConId.id
    }
    
    suspend fun insertAll(transazioni: List<Transazione>) {
        // Inserisci solo le transazioni che non esistono già localmente
        val entities = transazioni.mapNotNull { transazione ->
            val esistente = transazioneDao.getById(transazione.id)
            if (esistente == null) {
                // Nuova transazione da remoto - inseriscila
                transazione.toEntity().copy(isSynced = true)
            } else {
                // Transazione già esistente - non inserire duplicati
                null
            }
        }
        
        if (entities.isNotEmpty()) {
            transazioneDao.insertAll(entities)
        }
    }
    
    suspend fun update(transazione: Transazione) {
        val entity = transazione.toEntity().copy(
            isSynced = false,
            lastModified = System.currentTimeMillis()
        )
        transazioneDao.update(entity)
    }
    
    suspend fun delete(transazioneId: String) {
        transazioneDao.deleteById(transazioneId)
    }
    
    suspend fun markAsSynced(transazioneId: String) {
        transazioneDao.markAsSynced(transazioneId)
    }
    
    suspend fun getUnsyncedTransazioni(userId: String): List<Transazione> {
        return transazioneDao.getUnsyncedByProfileId(userId).map { it.toTransazione() }
    }
    
    suspend fun hasPendingSync(userId: String): Boolean {
        return transazioneDao.getUnsyncedByProfileId(userId).isNotEmpty()
    }
    
    suspend fun getTransazioniByContoId(userId: String, contoId: String): List<Transazione> {
        return transazioneDao.getByContoId(userId, contoId).first().map { it.toTransazione() }
    }
    
    suspend fun getTransazioniByCategoriaId(userId: String, categoriaId: String): List<Transazione> {
        return transazioneDao.getByCategoriaId(userId, categoriaId).first().map { it.toTransazione() }
    }
}