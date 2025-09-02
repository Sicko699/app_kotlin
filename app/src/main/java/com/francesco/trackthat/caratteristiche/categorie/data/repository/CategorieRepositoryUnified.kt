package com.francesco.trackthat.caratteristiche.categorie.data.repository

import android.content.Context
import com.francesco.trackthat.caratteristiche.categorie.data.datasource.CategorieLocalDataSource
import com.francesco.trackthat.caratteristiche.categorie.data.datasource.CategorieRemoteDataSource
import com.francesco.trackthat.caratteristiche.data.model.Categoria
import com.francesco.trackthat.caratteristiche.utils.NetworkUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onStart

/**
 * Repository unificato per Categorie che gestisce:
 * - Offline-first architecture con Room come single source of truth
 * - Sincronizzazione automatica con Firebase quando online
 * - Cache locale per funzionalità offline
 */
class CategorieRepositoryUnified(
    private val localDataSource: CategorieLocalDataSource,
    private val remoteDataSource: CategorieRemoteDataSource,
    private val context: Context
) {
    
    /**
     * Flow reattivo per l'UI - legge sempre da Room (single source of truth)
     * Tenta automaticamente il sync da remoto se online
     */
    fun getCategorieFlow(userId: String): Flow<List<Categoria>> {
        return localDataSource.getCategorieFlow(userId)
            .onStart { 
                if (NetworkUtils.isNetworkAvailable(context)) {
                    syncFromRemote(userId)
                }
            }
    }
    
    /**
     * Caricamento categorie con fallback offline
     */
    suspend fun getCategorie(userId: String): List<Categoria> {
        if (NetworkUtils.isNetworkAvailable(context)) {
            try {
                syncFromRemote(userId)
            } catch (e: Exception) {
                // Fallback su cache locale
            }
        }
        return localDataSource.getCategorie(userId)
    }
    
    /**
     * Aggiunge una nuova categoria con sync automatico
     */
    suspend fun aggiungiCategoria(userId: String, categoria: Categoria) {
        // 1. Salva subito in locale (UI si aggiorna immediatamente)
        val categoriaId = localDataSource.insert(categoria)
        val categoriaConId = categoria.copy(id = categoriaId)
        
        // 2. Prova sync immediato se online
        if (NetworkUtils.isNetworkAvailable(context)) {
            try {
                remoteDataSource.insert(userId, categoriaConId)
                localDataSource.markAsSynced(categoriaId)
            } catch (e: Exception) {
                // Rimane pending per sync successivo
            }
        }
    }
    
    /**
     * Aggiorna una categoria esistente con sync automatico
     */
    suspend fun aggiornaCategoria(userId: String, categoria: Categoria) {
        // 1. Aggiorna subito in locale
        localDataSource.update(categoria)
        
        // 2. Prova sync immediato se online
        if (NetworkUtils.isNetworkAvailable(context)) {
            try {
                remoteDataSource.update(userId, categoria)
                localDataSource.markAsSynced(categoria.id)
            } catch (e: Exception) {
                // Rimane pending per sync successivo
            }
        }
    }
    
    /**
     * Elimina una categoria con sync automatico
     */
    suspend fun eliminaCategoria(userId: String, categoriaId: String) {
        // 1. Elimina subito da locale
        localDataSource.delete(categoriaId)
        
        // 2. Prova eliminazione remota se online
        if (NetworkUtils.isNetworkAvailable(context)) {
            try {
                remoteDataSource.delete(userId, categoriaId)
            } catch (e: Exception) {
                // L'eliminazione locale è sufficiente
            }
        }
    }
    
    /**
     * Sincronizza tutte le modifiche pending con Firebase
     */
    suspend fun syncPendingChanges(userId: String) {
        if (!NetworkUtils.isNetworkAvailable(context)) return
        
        val unsyncedCategorie = localDataSource.getUnsyncedCategorie(userId)
        
        for (categoria in unsyncedCategorie) {
            try {
                remoteDataSource.update(userId, categoria)
                localDataSource.markAsSynced(categoria.id)
            } catch (e: Exception) {
                // Continua con le altre categorie
            }
        }
    }
    
    /**
     * Verifica se ci sono modifiche da sincronizzare
     */
    suspend fun hasPendingSync(userId: String): Boolean {
        return localDataSource.hasPendingSync(userId)
    }
    
    /**
     * Verifica stato connessione
     */
    fun isOnline(): Boolean {
        return NetworkUtils.isNetworkAvailable(context)
    }
    
    /**
     * Sincronizza i dati da remoto a locale
     */
    private suspend fun syncFromRemote(userId: String) {
        try {
            val remoteCategorie = remoteDataSource.getCategorie(userId)
            localDataSource.insertAll(remoteCategorie)
        } catch (e: Exception) {
            // Silently fail - l'UI mostrerà i dati cached
        }
    }
}