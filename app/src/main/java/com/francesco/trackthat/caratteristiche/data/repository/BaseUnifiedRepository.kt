package com.francesco.trackthat.caratteristiche.data.repository

import android.content.Context
import com.francesco.trackthat.caratteristiche.utils.NetworkUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onStart

/**
 * Repository base astratto che implementa il pattern comune per tutti i repository unified:
 * - Offline-first architecture con Room come single source of truth
 * - Sincronizzazione automatica con Firebase quando online
 * - Cache locale per funzionalità offline
 */
abstract class BaseUnifiedRepository<T, L, R>(
    protected open val localDataSource: L,
    protected open val remoteDataSource: R,
    protected val context: Context
) {
    
    /**
     * Flow reattivo per l'UI - legge sempre da Room (single source of truth)
     * Tenta automaticamente il sync da remoto se online
     */
    fun getDataFlow(userId: String): Flow<List<T>> {
        return getLocalFlow(userId)
            .onStart { 
                if (NetworkUtils.isNetworkAvailable(context)) {
                    syncFromRemote(userId)
                }
            }
    }
    
    /**
     * Caricamento dati con fallback offline
     */
    suspend fun getData(userId: String): List<T> {
        if (NetworkUtils.isNetworkAvailable(context)) {
            try {
                syncFromRemote(userId)
            } catch (e: Exception) {
                // Fallback su cache locale
            }
        }
        return getLocal(userId)
    }
    
    /**
     * Aggiunge un nuovo elemento con sync automatico
     */
    suspend fun aggiungiItem(userId: String, item: T) {
        // 1. Salva subito in locale (UI si aggiorna immediatamente)
        val itemId = insertLocal(item)
        val itemConId = updateItemId(item, itemId)
        
        // 2. Prova sync immediato se online
        if (NetworkUtils.isNetworkAvailable(context)) {
            try {
                insertRemote(userId, itemConId)
                markAsSyncedLocal(itemId)
            } catch (e: Exception) {
                // Rimane pending per sync successivo
            }
        }
    }
    
    /**
     * Aggiorna un elemento esistente con sync automatico
     */
    suspend fun aggiornaItem(userId: String, item: T) {
        // 1. Aggiorna subito in locale
        updateLocal(item)
        
        // 2. Prova sync immediato se online
        if (NetworkUtils.isNetworkAvailable(context)) {
            try {
                updateRemote(userId, item)
                markAsSyncedLocal(getItemId(item))
            } catch (e: Exception) {
                // Rimane pending per sync successivo
            }
        }
    }
    
    /**
     * Elimina un elemento con sync automatico
     */
    suspend fun eliminaItem(userId: String, itemId: String) {
        // 1. Elimina subito da locale
        deleteLocal(itemId)
        
        // 2. Prova eliminazione remota se online
        if (NetworkUtils.isNetworkAvailable(context)) {
            try {
                deleteRemote(userId, itemId)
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
        
        val unsyncedItems = getUnsyncedLocal(userId)
        
        for (item in unsyncedItems) {
            try {
                updateRemote(userId, item)
                markAsSyncedLocal(getItemId(item))
            } catch (e: Exception) {
                // Continua con gli altri elementi
            }
        }
    }
    
    /**
     * Verifica se ci sono modifiche da sincronizzare
     */
    suspend fun hasPendingSync(userId: String): Boolean {
        return hasPendingSyncLocal(userId)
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
            val remoteData = getRemote(userId)
            insertAllLocal(remoteData)
        } catch (e: Exception) {
            // Silently fail - l'UI mostrerà i dati cached
        }
    }
    
    // Abstract methods che ogni repository deve implementare
    protected abstract fun getLocalFlow(userId: String): Flow<List<T>>
    protected abstract suspend fun getLocal(userId: String): List<T>
    protected abstract suspend fun insertLocal(item: T): String
    protected abstract suspend fun updateLocal(item: T)
    protected abstract suspend fun deleteLocal(itemId: String)
    protected abstract suspend fun markAsSyncedLocal(itemId: String)
    protected abstract suspend fun getUnsyncedLocal(userId: String): List<T>
    protected abstract suspend fun hasPendingSyncLocal(userId: String): Boolean
    protected abstract suspend fun insertAllLocal(items: List<T>)
    
    protected abstract suspend fun getRemote(userId: String): List<T>
    protected abstract suspend fun insertRemote(userId: String, item: T)
    protected abstract suspend fun updateRemote(userId: String, item: T)
    protected abstract suspend fun deleteRemote(userId: String, itemId: String)
    
    protected abstract fun updateItemId(item: T, id: String): T
    protected abstract fun getItemId(item: T): String
}