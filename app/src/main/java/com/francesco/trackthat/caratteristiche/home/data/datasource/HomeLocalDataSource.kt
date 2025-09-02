package com.francesco.trackthat.caratteristiche.home.data.datasource

import android.content.Context
import com.francesco.trackthat.caratteristiche.data.DatabaseManager
import com.francesco.trackthat.caratteristiche.data.local.entity.CategoriaEntity
import com.francesco.trackthat.caratteristiche.data.local.entity.ContoEntity
import com.francesco.trackthat.caratteristiche.data.local.entity.toCategoria
import com.francesco.trackthat.caratteristiche.data.local.entity.toConto
import com.francesco.trackthat.caratteristiche.data.model.Categoria
import com.francesco.trackthat.caratteristiche.data.model.Conto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

/**
 * DataSource locale per la schermata Home che accede ai dati di Room
 * Fornisce conti e categorie dalla cache locale per funzionalità offline
 */
class HomeLocalDataSource(private val context: Context) {
    
    private val database = DatabaseManager.getDatabase(context)
    private val contoDao = database.contoDao()
    private val categoriaDao = database.categoriaDao()
    
    /**
     * Ottiene un Flow combinato di conti e categorie per l'UI reattiva
     * @param userId ID dell'utente
     * @return Flow che emette Pair(conti, categorie) ogni volta che cambiano i dati
     */
    fun getHomeDataFlow(userId: String): Flow<Pair<List<Conto>, List<Categoria>>> {
        return combine(
            contoDao.getAllByProfileId(userId).map { entities ->
                entities.map { it.toConto() }
            },
            categoriaDao.getAllByProfileId(userId).map { entities ->
                entities.map { it.toCategoria() }
            }
        ) { conti, categorie ->
            Pair(conti, categorie)
        }
    }
    
    /**
     * Ottiene tutti i conti dell'utente dalla cache locale
     * @param userId ID dell'utente
     * @return Lista dei conti cached
     */
    suspend fun getConti(userId: String): List<Conto> {
        return contoDao.getAllByProfileIdSuspend(userId).map { it.toConto() }
    }
    
    /**
     * Ottiene tutte le categorie dell'utente dalla cache locale
     * @param userId ID dell'utente
     * @return Lista delle categorie cached
     */
    suspend fun getCategorie(userId: String): List<Categoria> {
        return categoriaDao.getAllByProfileIdSuspend(userId).map { it.toCategoria() }
    }
    
    /**
     * Salva tutti i conti nella cache locale
     * @param conti Lista dei conti da salvare
     */
    suspend fun insertAllConti(conti: List<ContoEntity>) {
        contoDao.insertAll(conti)
    }
    
    /**
     * Salva tutte le categorie nella cache locale
     * @param categorie Lista delle categorie da salvare
     */
    suspend fun insertAllCategorie(categorie: List<CategoriaEntity>) {
        categoriaDao.insertAll(categorie)
    }
    
    /**
     * Verifica se ci sono dati cached per l'utente
     * @param userId ID dell'utente
     * @return true se esistono dati cached, false altrimenti
     */
    suspend fun hasCachedData(userId: String): Boolean {
        val contiCount = contoDao.getCountByProfileId(userId)
        val categorieCount = categoriaDao.getCountByProfileId(userId)
        return contiCount > 0 || categorieCount > 0
    }
}