package com.francesco.trackthat.caratteristiche.data.sync

import android.content.Context
import com.francesco.trackthat.caratteristiche.categorie.data.repository.CategorieRepositoryUnified
import com.francesco.trackthat.caratteristiche.data.local.TrackThatDatabase
import com.francesco.trackthat.caratteristiche.transazioni.data.repository.TransazioniRepositoryUnified
import com.francesco.trackthat.caratteristiche.categorie.data.datasource.CategorieLocalDataSource
import com.francesco.trackthat.caratteristiche.categorie.data.datasource.CategorieRemoteDataSource
import com.francesco.trackthat.caratteristiche.transazioni.data.datasource.TransazioniLocalDataSource
import com.francesco.trackthat.caratteristiche.transazioni.data.datasource.TransazioniRemoteDataSource
import com.francesco.trackthat.caratteristiche.conti.data.datasource.ContiLocalDataSource
import com.francesco.trackthat.caratteristiche.utils.NetworkUtils
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.*

/**
 * Servizio per la sincronizzazione dei dati tra database locale e remoto
 * @param context Context dell'applicazione
 * @param firestore Istanza Firebase Firestore per la sincronizzazione
 */
class SyncService(
    private val context: Context,
    private val firestore: FirebaseFirestore
) {
    private val database = TrackThatDatabase.getDatabase(context)
    private var syncJob: Job? = null

    private val transazioniRepo by lazy {
        TransazioniRepositoryUnified(
            TransazioniLocalDataSource(database.transazioneDao()),
            TransazioniRemoteDataSource(firestore),
            ContiLocalDataSource(database.contoDao()),
            context
        )
    }
    
    private val categorieRepo by lazy {
        CategorieRepositoryUnified(
            CategorieLocalDataSource(database.categoriaDao()),
            CategorieRemoteDataSource(firestore),
            context
        )
    }

    fun startAutoSync(userId: String, intervalMillis: Long = 30_000) {
        syncJob?.cancel()
        syncJob = CoroutineScope(Dispatchers.IO).launch {
            while (isActive) {
                if (NetworkUtils.isNetworkAvailable(context)) {
                    try {
                        syncAllData(userId)
                    } catch (e: Exception) {
                        // Log dell'errore se necessario
                    }
                }
                delay(intervalMillis)
            }
        }
    }

    fun stopAutoSync() {
        syncJob?.cancel()
        syncJob = null
    }

    suspend fun syncAllData(userId: String) {
        if (!NetworkUtils.isNetworkAvailable(context)) return

        try {
            // Sincronizza transazioni
            transazioniRepo.syncPendingChanges(userId)
            
            // Sincronizza categorie
            categorieRepo.syncPendingChanges(userId)
            
            // Qui possiamo aggiungere altre entità quando le implementiamo
            
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun forceSyncNow(userId: String): Boolean {
        return try {
            syncAllData(userId)
            true
        } catch (e: Exception) {
            false
        }
    }
}