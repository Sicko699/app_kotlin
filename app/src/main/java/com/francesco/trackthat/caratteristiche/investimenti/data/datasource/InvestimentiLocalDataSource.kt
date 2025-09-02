package com.francesco.trackthat.caratteristiche.investimenti.data.datasource

import android.content.Context
import com.francesco.trackthat.caratteristiche.data.local.TrackThatDatabase
import com.francesco.trackthat.caratteristiche.data.local.dao.InvestimentoDao
import com.francesco.trackthat.caratteristiche.data.local.entity.InvestimentoEntity
import com.francesco.trackthat.caratteristiche.data.local.entity.toEntity
import com.francesco.trackthat.caratteristiche.data.local.entity.toInvestimento
import com.francesco.trackthat.caratteristiche.data.model.Investimento
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

/**
 * DataSource locale per gli investimenti
 * Gestisce la persistenza degli investimenti nel database Room locale
 */
class InvestimentiLocalDataSource(private val context: Context) {
    
    private val database = TrackThatDatabase.getDatabase(context)
    private val investimentoDao: InvestimentoDao = database.investimentoDao()
    
    /**
     * Ottiene gli investimenti come Flow reattivo per aggiornamenti UI automatici
     * @param userId ID dell'utente proprietario
     * @return Flow con lista degli investimenti
     */
    fun getInvestimentiFlow(userId: String): Flow<List<Investimento>> {
        return investimentoDao.getAllByProfileId(userId).map { entities ->
            entities.map { it.toInvestimento() }
        }
    }
    
    /**
     * Ottiene tutti gli investimenti di un utente
     * @param userId ID dell'utente
     * @return Lista degli investimenti
     */
    suspend fun getInvestimenti(userId: String): List<Investimento> {
        val investimenti = investimentoDao.getAllByProfileIdSuspend(userId).map { it.toInvestimento() }
        android.util.Log.d("InvestimentiLocal", "Recuperati ${investimenti.size} investimenti dal database locale per userId: $userId")
        return investimenti
    }
    
    /**
     * Inserisce un nuovo investimento nel database locale
     * @param investimento Investimento da inserire
     * @return ID dell'investimento inserito
     */
    suspend fun insertInvestimento(investimento: Investimento): String {
        val id = if (investimento.id.isEmpty()) UUID.randomUUID().toString() else investimento.id
        val investimentoConId = investimento.copy(id = id)
        val entity = investimentoConId.toEntity().copy(isSynced = false)
        investimentoDao.insert(entity)
        return id
    }
    
    /**
     * Aggiorna un investimento esistente
     * @param investimento Investimento da aggiornare
     */
    suspend fun updateInvestimento(investimento: Investimento) {
        val entity = investimento.toEntity().copy(isSynced = false, lastModified = System.currentTimeMillis())
        investimentoDao.update(entity)
    }
    
    /**
     * Elimina un investimento dal database locale
     * @param investimentoId ID dell'investimento da eliminare
     */
    suspend fun deleteInvestimento(investimentoId: String) {
        investimentoDao.deleteById(investimentoId)
    }
    
    /**
     * Inserisce tutti gli investimenti (usato per sincronizzazione)
     * @param investimenti Lista degli investimenti da inserire
     */
    suspend fun insertAllInvestimenti(investimenti: List<Investimento>) {
        android.util.Log.d("InvestimentiLocal", "Inserendo ${investimenti.size} investimenti nel database locale")
        investimenti.forEach { inv ->
            android.util.Log.d("InvestimentiLocal", "Inserendo: ${inv.nome}, ID: ${inv.id}, ProfileId: ${inv.profileId}")
        }
        
        val entities = investimenti.map { it.toEntity() }
        investimentoDao.insertAll(entities)
        
        android.util.Log.d("InvestimentiLocal", "Inserimento completato")
    }
    
    /**
     * Marca un investimento come sincronizzato
     * @param investimentoId ID dell'investimento
     */
    suspend fun markAsSynced(investimentoId: String) {
        investimentoDao.markAsSynced(investimentoId)
    }
    
    /**
     * Ottiene gli investimenti non ancora sincronizzati
     * @param userId ID dell'utente
     * @return Lista degli investimenti non sincronizzati
     */
    suspend fun getUnsyncedInvestimenti(userId: String): List<Investimento> {
        return investimentoDao.getUnsyncedByProfileId(userId).map { it.toInvestimento() }
    }
    
    /**
     * Verifica se ci sono investimenti da sincronizzare
     * @param userId ID dell'utente
     * @return True se ci sono investimenti non sincronizzati
     */
    suspend fun hasPendingSync(userId: String): Boolean {
        return investimentoDao.hasPendingSync(userId)
    }
    
    /**
     * Conta il numero di investimenti di un utente
     * @param userId ID dell'utente
     * @return Numero di investimenti
     */
    suspend fun getCountByProfileId(userId: String): Int {
        return investimentoDao.getCountByProfileId(userId)
    }
}