package com.francesco.trackthat.caratteristiche.data.local.dao

import androidx.room.*
import com.francesco.trackthat.caratteristiche.data.local.entity.ObiettivoRisparmioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ObiettivoRisparmioDao {
    
    @Query("SELECT * FROM obiettivi_risparmio WHERE profileId = :profileId ORDER BY dataScadenza ASC")
    fun getAllByProfileId(profileId: String): Flow<List<ObiettivoRisparmioEntity>>
    
    @Query("SELECT * FROM obiettivi_risparmio WHERE profileId = :profileId AND isSynced = 0")
    suspend fun getUnsyncedByProfileId(profileId: String): List<ObiettivoRisparmioEntity>
    
    @Query("SELECT * FROM obiettivi_risparmio WHERE id = :id")
    suspend fun getById(id: String): ObiettivoRisparmioEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(obiettivo: ObiettivoRisparmioEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(obiettivi: List<ObiettivoRisparmioEntity>)
    
    @Update
    suspend fun update(obiettivo: ObiettivoRisparmioEntity)
    
    @Delete
    suspend fun delete(obiettivo: ObiettivoRisparmioEntity)
    
    @Query("DELETE FROM obiettivi_risparmio WHERE id = :id")
    suspend fun deleteById(id: String)
    
    @Query("DELETE FROM obiettivi_risparmio WHERE profileId = :profileId")
    suspend fun deleteAllByProfileId(profileId: String)
    
    @Query("UPDATE obiettivi_risparmio SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)
    
    @Query("UPDATE obiettivi_risparmio SET isSynced = 0 WHERE id = :id")
    suspend fun markAsUnsynced(id: String)
    
    @Query("UPDATE obiettivi_risparmio SET importoAttuale = :importoAttuale, lastModified = :timestamp WHERE id = :id")
    suspend fun updateImportoAttuale(id: String, importoAttuale: Double, timestamp: Long = System.currentTimeMillis())
    
    /**
     * Ottiene tutti gli obiettivi di un profilo con metodo suspend (per uso in repository)
     * @param profileId ID del profilo utente
     * @return Lista degli obiettivi
     */
    @Query("SELECT * FROM obiettivi_risparmio WHERE profileId = :profileId ORDER BY dataScadenza ASC")
    suspend fun getAllByProfileIdSuspend(profileId: String): List<ObiettivoRisparmioEntity>
    
    /**
     * Conta il numero di obiettivi per un profilo
     * @param profileId ID del profilo utente
     * @return Numero di obiettivi
     */
    @Query("SELECT COUNT(*) FROM obiettivi_risparmio WHERE profileId = :profileId")
    suspend fun getCountByProfileId(profileId: String): Int
}