package com.francesco.trackthat.caratteristiche.data.local.dao

import androidx.room.*
import com.francesco.trackthat.caratteristiche.data.local.entity.TransazioneEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO per la gestione delle operazioni CRUD sulle transazioni nel database locale
 */
@Dao
interface TransazioneDao {
    
    /**
     * Recupera tutte le transazioni di un profilo ordinate per data decrescente
     * @param profileId ID del profilo utente
     * @return Flow di lista delle transazioni
     */
    @Query("SELECT * FROM transazioni WHERE profileId = :profileId ORDER BY timestamp DESC")
    fun getAllByProfileId(profileId: String): Flow<List<TransazioneEntity>>
    
    @Query("SELECT * FROM transazioni WHERE profileId = :profileId ORDER BY timestamp DESC")
    suspend fun getAllByProfileIdSuspend(profileId: String): List<TransazioneEntity>
    
    /**
     * Recupera le transazioni non sincronizzate di un profilo
     * @param profileId ID del profilo utente
     * @return Lista delle transazioni non sincronizzate
     */
    @Query("SELECT * FROM transazioni WHERE profileId = :profileId AND isSynced = 0")
    suspend fun getUnsyncedByProfileId(profileId: String): List<TransazioneEntity>
    
    /**
     * Recupera una transazione per ID
     * @param id ID della transazione
     * @return La transazione trovata o null
     */
    @Query("SELECT * FROM transazioni WHERE id = :id")
    suspend fun getById(id: String): TransazioneEntity?
    
    /**
     * Recupera le transazioni di un conto specifico
     * @param profileId ID del profilo utente
     * @param contoId ID del conto
     * @return Flow di lista delle transazioni del conto
     */
    @Query("SELECT * FROM transazioni WHERE profileId = :profileId AND contoId = :contoId ORDER BY timestamp DESC")
    fun getByContoId(profileId: String, contoId: String): Flow<List<TransazioneEntity>>
    
    @Query("SELECT * FROM transazioni WHERE profileId = :profileId AND categoriaId = :categoriaId ORDER BY timestamp DESC")
    fun getByCategoriaId(profileId: String, categoriaId: String): Flow<List<TransazioneEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transazione: TransazioneEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(transazioni: List<TransazioneEntity>)
    
    @Update
    suspend fun update(transazione: TransazioneEntity)
    
    @Delete
    suspend fun delete(transazione: TransazioneEntity)
    
    @Query("DELETE FROM transazioni WHERE id = :id")
    suspend fun deleteById(id: String)
    
    @Query("DELETE FROM transazioni WHERE profileId = :profileId")
    suspend fun deleteAllByProfileId(profileId: String)
    
    @Query("UPDATE transazioni SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)
    
    @Query("UPDATE transazioni SET isSynced = 0 WHERE id = :id")
    suspend fun markAsUnsynced(id: String)
}