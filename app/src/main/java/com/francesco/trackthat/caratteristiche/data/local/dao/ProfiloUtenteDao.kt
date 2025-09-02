package com.francesco.trackthat.caratteristiche.data.local.dao

import androidx.room.*
import com.francesco.trackthat.caratteristiche.data.local.entity.ProfiloUtenteEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO per la gestione del profilo utente nel database locale
 */
@Dao
interface ProfiloUtenteDao {
    
    @Query("SELECT * FROM profili_utente WHERE id = :id")
    fun getById(id: String): Flow<ProfiloUtenteEntity?>
    
    @Query("SELECT * FROM profili_utente WHERE id = :id")
    suspend fun getByIdSync(id: String): ProfiloUtenteEntity?
    
    @Query("SELECT * FROM profili_utente WHERE email = :email")
    suspend fun getByEmail(email: String): ProfiloUtenteEntity?
    
    @Query("SELECT * FROM profili_utente WHERE isSynced = 0")
    suspend fun getUnsynced(): List<ProfiloUtenteEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profilo: ProfiloUtenteEntity)
    
    @Update
    suspend fun update(profilo: ProfiloUtenteEntity)
    
    @Delete
    suspend fun delete(profilo: ProfiloUtenteEntity)
    
    @Query("DELETE FROM profili_utente WHERE id = :id")
    suspend fun deleteById(id: String)
    
    @Query("UPDATE profili_utente SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)
    
    @Query("UPDATE profili_utente SET isSynced = 0 WHERE id = :id")
    suspend fun markAsUnsynced(id: String)
}