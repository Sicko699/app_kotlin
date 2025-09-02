package com.francesco.trackthat.caratteristiche.home.data.repository

import android.content.Context
import com.francesco.trackthat.caratteristiche.data.local.entity.toEntity
import com.francesco.trackthat.caratteristiche.data.model.Categoria
import com.francesco.trackthat.caratteristiche.data.model.Conto
import com.francesco.trackthat.caratteristiche.data.repository.BaseUnifiedRepository
import com.francesco.trackthat.caratteristiche.home.data.datasource.HomeLocalDataSource
import com.francesco.trackthat.caratteristiche.home.data.datasource.HomeRemoteDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Dati combinati per la schermata Home
 * @param conti Lista dei conti dell'utente
 * @param categorie Lista delle categorie dell'utente
 */
data class HomeData(
    val conti: List<Conto> = emptyList(),
    val categorie: List<Categoria> = emptyList()
)

/**
 * Repository unificato per la schermata Home che implementa offline-first architecture
 * Gestisce conti e categorie necessari per la dashboard principale
 * 
 * Strategia:
 * - Room: Single source of truth per UI reattiva
 * - Firebase: Sync automatico quando online
 * - Offline-first: UI sempre funzionante anche senza rete
 */
class HomeRepositoryUnified(
    override val localDataSource: HomeLocalDataSource,
    override val remoteDataSource: HomeRemoteDataSource,
    context: Context
) : BaseUnifiedRepository<HomeData, HomeLocalDataSource, HomeRemoteDataSource>(
    localDataSource,
    remoteDataSource, 
    context
) {
    
    /**
     * Flow reattivo per la UI Home - combina conti e categorie
     * Si aggiorna automaticamente quando cambiano i dati locali
     * @param userId ID dell'utente
     * @return Flow di HomeData che si aggiorna in tempo reale
     */
    override fun getLocalFlow(userId: String): Flow<List<HomeData>> {
        return localDataSource.getHomeDataFlow(userId).map { (conti, categorie) ->
            listOf(HomeData(conti = conti, categorie = categorie))
        }
    }
    
    /**
     * Ottiene i dati Home con fallback offline
     * Prima tenta sync da Firebase, poi restituisce dati cached
     * @param userId ID dell'utente
     * @return HomeData con conti e categorie
     */
    override suspend fun getLocal(userId: String): List<HomeData> {
        val conti = localDataSource.getConti(userId)
        val categorie = localDataSource.getCategorie(userId)
        return listOf(HomeData(conti = conti, categorie = categorie))
    }
    
    /**
     * Carica dati da Firebase e li salva in cache locale
     * @param userId ID dell'utente
     * @return Dati remoti convertiti in HomeData
     */
    override suspend fun getRemote(userId: String): List<HomeData> {
        val remoteConti = remoteDataSource.getConti(userId)
        val remoteCategorie = remoteDataSource.getCategorie(userId)
        return listOf(HomeData(conti = remoteConti, categorie = remoteCategorie))
    }
    
    /**
     * Salva i dati nella cache locale per uso offline
     * @param items Lista di HomeData da salvare (tipicamente 1 elemento)
     */
    override suspend fun insertAllLocal(items: List<HomeData>) {
        items.firstOrNull()?.let { homeData ->
            // Salva conti
            val contiEntities = homeData.conti.map { it.toEntity() }
            localDataSource.insertAllConti(contiEntities)
            
            // Salva categorie
            val categorieEntities = homeData.categorie.map { it.toEntity() }
            localDataSource.insertAllCategorie(categorieEntities)
        }
    }
    
    // Metodi non utilizzati per HomeRepository (è read-only per la dashboard)
    override suspend fun insertLocal(item: HomeData): String = ""
    override suspend fun updateLocal(item: HomeData) {}
    override suspend fun deleteLocal(itemId: String) {}
    override suspend fun markAsSyncedLocal(itemId: String) {}
    override suspend fun getUnsyncedLocal(userId: String): List<HomeData> = emptyList()
    override suspend fun hasPendingSyncLocal(userId: String): Boolean = false
    override suspend fun insertRemote(userId: String, item: HomeData) {}
    override suspend fun updateRemote(userId: String, item: HomeData) {}
    override suspend fun deleteRemote(userId: String, itemId: String) {}
    override fun updateItemId(item: HomeData, id: String): HomeData = item
    override fun getItemId(item: HomeData): String = ""
    
    /**
     * Metodo di convenienza per ottenere solo i conti
     * @param userId ID dell'utente
     * @return Lista dei conti dell'utente
     */
    suspend fun getConti(userId: String): List<Conto> {
        return getData(userId).firstOrNull()?.conti ?: emptyList()
    }
    
    /**
     * Metodo di convenienza per ottenere solo le categorie
     * @param userId ID dell'utente
     * @return Lista delle categorie dell'utente
     */
    suspend fun getCategorie(userId: String): List<Categoria> {
        return getData(userId).firstOrNull()?.categorie ?: emptyList()
    }
    
    /**
     * Flow di convenienza per ottenere solo i conti
     * @param userId ID dell'utente
     * @return Flow dei conti che si aggiorna in tempo reale
     */
    fun getContiFlow(userId: String): Flow<List<Conto>> {
        return getDataFlow(userId).map { homeDataList ->
            homeDataList.firstOrNull()?.conti ?: emptyList()
        }
    }
    
    /**
     * Flow di convenienza per ottenere solo le categorie
     * @param userId ID dell'utente
     * @return Flow delle categorie che si aggiorna in tempo reale
     */
    fun getCategorieFlow(userId: String): Flow<List<Categoria>> {
        return getDataFlow(userId).map { homeDataList ->
            homeDataList.firstOrNull()?.categorie ?: emptyList()
        }
    }
    
    /**
     * Verifica se ci sono dati cached per evitare chiamate remote inutili
     * @param userId ID dell'utente
     * @return true se esistono dati cached, false altrimenti
     */
    suspend fun hasCachedData(userId: String): Boolean {
        return localDataSource.hasCachedData(userId)
    }
}