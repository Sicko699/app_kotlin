package com.francesco.trackthat.caratteristiche.data

import android.content.Context
import com.francesco.trackthat.caratteristiche.data.local.TrackThatDatabase
import com.francesco.trackthat.caratteristiche.utils.NetworkUtils

/**
 * Manager centralizato per gestire il database Room
 * Singleton thread-safe che gestisce l'accesso al database locale
 */
object DatabaseManager {
    @Volatile
    private var INSTANCE: TrackThatDatabase? = null
    
    fun getDatabase(context: Context): TrackThatDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = TrackThatDatabase.getDatabase(context.applicationContext)
            INSTANCE = instance
            instance
        }
    }
    
    /**
     * Verifica se l'app è in modalità offline
     */
    fun isOfflineMode(context: Context): Boolean {
        return !NetworkUtils.isNetworkAvailable(context)
    }
    
    /**
     * Inizializza il monitoraggio della connettività
     */
    fun initializeNetworkMonitoring(context: Context) {
        val isConnected = NetworkUtils.isNetworkAvailable(context)
        NetworkUtils.updateConnectionStatus(isConnected)
    }
}