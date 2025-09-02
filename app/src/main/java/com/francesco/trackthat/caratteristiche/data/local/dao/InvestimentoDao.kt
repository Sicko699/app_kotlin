package com.francesco.trackthat.caratteristiche.data.local.dao

import androidx.room.*
import com.francesco.trackthat.caratteristiche.data.local.entity.InvestimentoEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO (Data Access Object) per la gestione degli investimenti nel database locale
 * Fornisce metodi per operazioni CRUD e sincronizzazione
 */
@Dao
interface InvestimentoDao {
    
    /**
     * Ottiene tutti gli investimenti di un profilo utente ordinati per data di acquisto
     * @param profileId ID del profilo utente
     * @return Flow con la lista degli investimenti
     */
    @Query("SELECT * FROM investimenti WHERE profileId = :profileId ORDER BY dataAcquisto DESC")
    fun getAllByProfileId(profileId: String): Flow<List<InvestimentoEntity>>
    
    /**
     * Ottiene tutti gli investimenti non sincronizzati di un profilo
     * @param profileId ID del profilo utente
     * @return Lista degli investimenti non sincronizzati
     */
    @Query("SELECT * FROM investimenti WHERE profileId = :profileId AND isSynced = 0")
    suspend fun getUnsyncedByProfileId(profileId: String): List<InvestimentoEntity>
    
    /**
     * Ottiene un investimento specifico per ID
     * @param id ID dell'investimento
     * @return InvestimentoEntity o null se non trovato
     */
    @Query("SELECT * FROM investimenti WHERE id = :id")
    suspend fun getById(id: String): InvestimentoEntity?
    
    /**
     * Inserisce un nuovo investimento nel database
     * @param investimento InvestimentoEntity da inserire
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(investimento: InvestimentoEntity)
    
    /**
     * Inserisce più investimenti contemporaneamente
     * @param investimenti Lista di investimenti da inserire
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(investimenti: List<InvestimentoEntity>)
    
    /**
     * Aggiorna un investimento esistente
     * @param investimento InvestimentoEntity da aggiornare
     */
    @Update
    suspend fun update(investimento: InvestimentoEntity)
    
    /**
     * Elimina un investimento
     * @param investimento InvestimentoEntity da eliminare
     */
    @Delete
    suspend fun delete(investimento: InvestimentoEntity)
    
    /**
     * Elimina un investimento per ID
     * @param id ID dell'investimento da eliminare
     */
    @Query("DELETE FROM investimenti WHERE id = :id")
    suspend fun deleteById(id: String)
    
    /**
     * Elimina tutti gli investimenti di un profilo
     * @param profileId ID del profilo utente
     */
    @Query("DELETE FROM investimenti WHERE profileId = :profileId")
    suspend fun deleteAllByProfileId(profileId: String)
    
    /**
     * Marca un investimento come sincronizzato
     * @param id ID dell'investimento
     */
    @Query("UPDATE investimenti SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)
    
    /**
     * Marca un investimento come non sincronizzato
     * @param id ID dell'investimento
     */
    @Query("UPDATE investimenti SET isSynced = 0 WHERE id = :id")
    suspend fun markAsUnsynced(id: String)
    
    /**
     * Aggiorna il valore attuale di un investimento
     * @param id ID dell'investimento
     * @param valoreAttuale Nuovo valore attuale
     * @param timestamp Timestamp di modifica (default: ora attuale)
     */
    @Query("UPDATE investimenti SET valoreAttuale = :valoreAttuale, lastModified = :timestamp WHERE id = :id")
    suspend fun updateValoreAttuale(id: String, valoreAttuale: Double, timestamp: Long = System.currentTimeMillis())
    
    /**
     * Ottiene tutti gli investimenti di un profilo con metodo suspend (per uso in repository)
     * @param profileId ID del profilo utente
     * @return Lista degli investimenti
     */
    @Query("SELECT * FROM investimenti WHERE profileId = :profileId ORDER BY dataAcquisto DESC")
    suspend fun getAllByProfileIdSuspend(profileId: String): List<InvestimentoEntity>
    
    /**
     * Conta il numero di investimenti per un profilo
     * @param profileId ID del profilo utente
     * @return Numero di investimenti
     */
    @Query("SELECT COUNT(*) FROM investimenti WHERE profileId = :profileId")
    suspend fun getCountByProfileId(profileId: String): Int
    
    /**
     * Verifica se ci sono investimenti non sincronizzati per un profilo
     * @param profileId ID del profilo utente
     * @return True se ci sono investimenti da sincronizzare
     */
    @Query("SELECT COUNT(*) > 0 FROM investimenti WHERE profileId = :profileId AND isSynced = 0")
    suspend fun hasPendingSync(profileId: String): Boolean
    
    /**
     * Ottiene tutti gli investimenti associati a un conto specifico
     * @param contoId ID del conto
     * @return Lista degli investimenti del conto
     */
    @Query("SELECT * FROM investimenti WHERE contoId = :contoId ORDER BY dataAcquisto DESC")
    suspend fun getByContoId(contoId: String): List<InvestimentoEntity>
}