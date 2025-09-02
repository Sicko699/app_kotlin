package com.francesco.trackthat.caratteristiche.data.local.dao

import androidx.room.*
import com.francesco.trackthat.caratteristiche.data.local.entity.CategoriaEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO (Data Access Object) per la gestione delle operazioni CRUD sulle categorie nel database locale
 */
@Dao
interface CategoriaDao {
    
    /**
     * Recupera tutte le categorie di un profilo specifico ordinate per nome
     * @param profileId ID del profilo utente
     * @return Flow di lista delle categorie
     */
    @Query("SELECT * FROM categorie WHERE profileId = :profileId ORDER BY nome ASC")
    fun getAllByProfileId(profileId: String): Flow<List<CategoriaEntity>>
    
    /**
     * Recupera le categorie non sincronizzate di un profilo specifico
     * @param profileId ID del profilo utente
     * @return Lista delle categorie non sincronizzate
     */
    @Query("SELECT * FROM categorie WHERE profileId = :profileId AND isSynced = 0")
    suspend fun getUnsyncedByProfileId(profileId: String): List<CategoriaEntity>
    
    /**
     * Recupera una categoria per ID
     * @param id ID della categoria
     * @return La categoria trovata o null
     */
    @Query("SELECT * FROM categorie WHERE id = :id")
    suspend fun getById(id: String): CategoriaEntity?
    
    /**
     * Inserisce una nuova categoria o la sostituisce se esiste già
     * @param categoria La categoria da inserire
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(categoria: CategoriaEntity)
    
    /**
     * Inserisce una lista di categorie o le sostituisce se esistono già
     * @param categorie La lista di categorie da inserire
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categorie: List<CategoriaEntity>)
    
    /**
     * Aggiorna una categoria esistente
     * @param categoria La categoria con i dati aggiornati
     */
    @Update
    suspend fun update(categoria: CategoriaEntity)
    
    /**
     * Elimina una categoria dal database
     * @param categoria La categoria da eliminare
     */
    @Delete
    suspend fun delete(categoria: CategoriaEntity)
    
    /**
     * Elimina una categoria per ID
     * @param id ID della categoria da eliminare
     */
    @Query("DELETE FROM categorie WHERE id = :id")
    suspend fun deleteById(id: String)
    
    /**
     * Elimina tutte le categorie di un profilo specifico
     * @param profileId ID del profilo utente
     */
    @Query("DELETE FROM categorie WHERE profileId = :profileId")
    suspend fun deleteAllByProfileId(profileId: String)
    
    /**
     * Marca una categoria come sincronizzata
     * @param id ID della categoria
     */
    @Query("UPDATE categorie SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)
    
    /**
     * Marca una categoria come non sincronizzata
     * @param id ID della categoria
     */
    @Query("UPDATE categorie SET isSynced = 0 WHERE id = :id")
    suspend fun markAsUnsynced(id: String)
    
    /**
     * Ottiene tutte le categorie di un profilo con metodo suspend (per uso in repository)
     * @param profileId ID del profilo utente
     * @return Lista delle categorie
     */
    @Query("SELECT * FROM categorie WHERE profileId = :profileId ORDER BY nome ASC")
    suspend fun getAllByProfileIdSuspend(profileId: String): List<CategoriaEntity>
    
    /**
     * Conta il numero di categorie per un profilo
     * @param profileId ID del profilo utente
     * @return Numero di categorie
     */
    @Query("SELECT COUNT(*) FROM categorie WHERE profileId = :profileId")
    suspend fun getCountByProfileId(profileId: String): Int
}