package com.francesco.trackthat.caratteristiche.conti.data.datasource

import com.francesco.trackthat.caratteristiche.data.local.dao.ContoDao
import com.francesco.trackthat.caratteristiche.data.local.entity.ContoEntity
import com.francesco.trackthat.caratteristiche.data.local.entity.toConto
import com.francesco.trackthat.caratteristiche.data.local.entity.toEntity
import com.francesco.trackthat.caratteristiche.data.model.Conto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import java.util.UUID

/**
 * DataSource locale per la gestione dei conti tramite database Room
 * @param contoDao DAO per l'accesso ai dati dei conti
 */
class ContiLocalDataSource(private val contoDao: ContoDao) {
    
    fun getContiFlow(userId: String): Flow<List<Conto>> {
        return contoDao.getAllByProfileId(userId).map { entities ->
            entities.map { it.toConto() }
        }
    }
    
    suspend fun getConti(userId: String): List<Conto> {
        return contoDao.getAllByProfileId(userId).first().map { it.toConto() }
    }
    
    suspend fun getById(contoId: String): Conto? {
        return contoDao.getById(contoId)?.toConto()
    }
    
    suspend fun insert(conto: Conto): String {
        val contoConId = if (conto.id.isEmpty()) {
            conto.copy(id = UUID.randomUUID().toString())
        } else conto
        
        val entity = contoConId.toEntity().copy(
            isSynced = false,
            lastModified = System.currentTimeMillis()
        )
        contoDao.insert(entity)
        return contoConId.id
    }
    
    suspend fun insertAll(conti: List<Conto>) {
        val entities = conti.map { it.toEntity().copy(isSynced = true) }
        contoDao.insertAll(entities)
    }
    
    suspend fun update(conto: Conto) {
        val entity = conto.toEntity().copy(
            isSynced = false,
            lastModified = System.currentTimeMillis()
        )
        contoDao.update(entity)
    }
    
    suspend fun delete(contoId: String) {
        contoDao.deleteById(contoId)
    }
    
    suspend fun updateSaldo(contoId: String, nuovoSaldo: Double) {
        contoDao.updateSaldo(contoId, nuovoSaldo, System.currentTimeMillis())
        contoDao.markAsUnsynced(contoId)
    }
    
    suspend fun markAsSynced(contoId: String) {
        contoDao.markAsSynced(contoId)
    }
    
    suspend fun getUnsyncedConti(userId: String): List<Conto> {
        return contoDao.getUnsyncedByProfileId(userId).map { it.toConto() }
    }
    
    suspend fun hasPendingSync(userId: String): Boolean {
        return contoDao.getUnsyncedByProfileId(userId).isNotEmpty()
    }
}