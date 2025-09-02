package com.francesco.trackthat.caratteristiche.data.local.dao

import androidx.room.*
import com.francesco.trackthat.caratteristiche.data.local.entity.ContoEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO (Data Access Object) per la gestione dei conti nel database locale
 * Fornisce metodi per operazioni CRUD e sincronizzazione
 */
@Dao
interface ContoDao {
    
    /**
     * Ottiene tutti i conti di un profilo utente ordinati per nome
     * @param profileId ID del profilo utente
     * @return Flow con la lista dei conti
     */
    @Query("SELECT * FROM conti WHERE profileId = :profileId ORDER BY nome ASC")
    fun getAllByProfileId(profileId: String): Flow<List<ContoEntity>>
    
    /**
     * Ottiene tutti i conti non sincronizzati di un profilo
     * @param profileId ID del profilo utente
     * @return Lista dei conti non sincronizzati
     */
    @Query("SELECT * FROM conti WHERE profileId = :profileId AND isSynced = 0")
    suspend fun getUnsyncedByProfileId(profileId: String): List<ContoEntity>
    
    @Query("SELECT * FROM conti WHERE id = :id")
    suspend fun getById(id: String): ContoEntity?
    
    /**
     * Inserisce un nuovo conto nel database
     * @param conto ContoEntity da inserire
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(conto: ContoEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(conti: List<ContoEntity>)
    
    @Update
    suspend fun update(conto: ContoEntity)
    
    @Delete
    suspend fun delete(conto: ContoEntity)
    
    @Query("DELETE FROM conti WHERE id = :id")
    suspend fun deleteById(id: String)
    
    @Query("DELETE FROM conti WHERE profileId = :profileId")
    suspend fun deleteAllByProfileId(profileId: String)
    
    @Query("UPDATE conti SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)
    
    @Query("UPDATE conti SET isSynced = 0 WHERE id = :id")
    suspend fun markAsUnsynced(id: String)
    
    /**
     * Aggiorna il saldo di un conto specifico
     * @param id ID del conto
     * @param saldo Nuovo saldo
     * @param timestamp Timestamp di modifica (default: ora attuale)
     */
    @Query("UPDATE conti SET saldo = :saldo, lastModified = :timestamp WHERE id = :id")
    suspend fun updateSaldo(id: String, saldo: Double, timestamp: Long = System.currentTimeMillis())
    
    /**
     * Ottiene tutti i conti di un profilo con metodo suspend (per uso in repository)
     * @param profileId ID del profilo utente
     * @return Lista dei conti
     */
    @Query("SELECT * FROM conti WHERE profileId = :profileId ORDER BY nome ASC")
    suspend fun getAllByProfileIdSuspend(profileId: String): List<ContoEntity>
    
    /**
     * Conta il numero di conti per un profilo
     * @param profileId ID del profilo utente
     * @return Numero di conti
     */
    @Query("SELECT COUNT(*) FROM conti WHERE profileId = :profileId")
    suspend fun getCountByProfileId(profileId: String): Int
}