package com.francesco.trackthat.caratteristiche.conti.data.repository

import android.content.Context
import com.francesco.trackthat.caratteristiche.conti.data.datasource.ContiLocalDataSource
import com.francesco.trackthat.caratteristiche.conti.data.datasource.ContiRemoteDataSource
import com.francesco.trackthat.caratteristiche.data.model.Conto
import com.francesco.trackthat.caratteristiche.utils.NetworkUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onStart

/**
 * Repository unificato per Conti che gestisce:
 * - Offline-first architecture con Room come single source of truth
 * - Sincronizzazione automatica con Firebase quando online
 * - Cache locale per funzionalità offline
 */
class ContiRepositoryUnified(
    private val localDataSource: ContiLocalDataSource,
    private val remoteDataSource: ContiRemoteDataSource,
    private val context: Context
) {
    
    /**
     * Flow reattivo per l'UI - legge sempre da Room (single source of truth)
     * Tenta automaticamente il sync da remoto se online
     */
    fun getContiFlow(userId: String): Flow<List<Conto>> {
        return localDataSource.getContiFlow(userId)
            .onStart { 
                if (NetworkUtils.isNetworkAvailable(context)) {
                    syncFromRemote(userId)
                }
            }
    }
    
    /**
     * Caricamento conti con fallback offline
     */
    suspend fun getConti(userId: String): List<Conto> {
        if (NetworkUtils.isNetworkAvailable(context)) {
            try {
                // Prova a caricare da remoto e aggiorna cache
                syncFromRemote(userId)
            } catch (e: Exception) {
                // Fallback su cache locale se il remoto fallisce
            }
        }
        return localDataSource.getConti(userId)
    }
    
    /**
     * Aggiunge un nuovo conto con sync automatico
     */
    suspend fun aggiungiConto(userId: String, conto: Conto) {
        // 1. Salva subito in locale (UI si aggiorna immediatamente)
        val contoId = localDataSource.insert(conto)
        val contoConId = conto.copy(id = contoId)
        
        // 2. Prova sync immediato se online
        if (NetworkUtils.isNetworkAvailable(context)) {
            try {
                remoteDataSource.insert(userId, contoConId)
                localDataSource.markAsSynced(contoId)
            } catch (e: Exception) {
                // Rimane pending per sync successivo
            }
        }
    }
    
    /**
     * Aggiorna un conto esistente con sync automatico
     */
    suspend fun aggiornaConto(userId: String, conto: Conto) {
        // 1. Aggiorna subito in locale
        localDataSource.update(conto)
        
        // 2. Prova sync immediato se online
        if (NetworkUtils.isNetworkAvailable(context)) {
            try {
                remoteDataSource.update(userId, conto)
                localDataSource.markAsSynced(conto.id)
            } catch (e: Exception) {
                // Rimane pending per sync successivo
            }
        }
    }
    
    /**
     * Elimina un conto con sync automatico
     */
    suspend fun eliminaConto(userId: String, contoId: String) {
        // 1. Elimina subito da locale
        localDataSource.delete(contoId)
        
        // 2. Prova eliminazione remota se online
        if (NetworkUtils.isNetworkAvailable(context)) {
            try {
                remoteDataSource.delete(userId, contoId)
            } catch (e: Exception) {
                // L'eliminazione locale è sufficiente
            }
        }
    }
    
    /**
     * Aggiorna il saldo di un conto (per transazioni)
     */
    suspend fun updateSaldo(userId: String, contoId: String, nuovoSaldo: Double) {
        // 1. Aggiorna subito in locale
        localDataSource.updateSaldo(contoId, nuovoSaldo)
        
        // 2. Prova sync immediato se online
        if (NetworkUtils.isNetworkAvailable(context)) {
            try {
                val conto = localDataSource.getById(contoId)
                conto?.let {
                    val contoAggiornato = it.copy(saldo = nuovoSaldo)
                    remoteDataSource.update(userId, contoAggiornato)
                    localDataSource.markAsSynced(contoId)
                }
            } catch (e: Exception) {
                // Rimane pending per sync successivo
            }
        }
    }
    
    /**
     * Sincronizza tutte le modifiche pending con Firebase
     */
    suspend fun syncPendingChanges(userId: String) {
        if (!NetworkUtils.isNetworkAvailable(context)) return
        
        val unsyncedConti = localDataSource.getUnsyncedConti(userId)
        
        for (conto in unsyncedConti) {
            try {
                remoteDataSource.update(userId, conto)
                localDataSource.markAsSynced(conto.id)
            } catch (e: Exception) {
                // Continua con gli altri conti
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
            val remoteConti = remoteDataSource.getConti(userId)
            localDataSource.insertAll(remoteConti)
        } catch (e: Exception) {
            // Silently fail - l'UI mostrerà i dati cached
        }
    }
}