package com.francesco.trackthat.caratteristiche.categorie.data.repository

import android.content.Context
import com.francesco.trackthat.caratteristiche.data.local.TrackThatDatabase
import com.francesco.trackthat.caratteristiche.data.local.entity.toCategoria
import com.francesco.trackthat.caratteristiche.data.local.entity.toEntity
import com.francesco.trackthat.caratteristiche.data.model.Categoria
import com.francesco.trackthat.caratteristiche.utils.NetworkUtils
import com.francesco.trackthat.caratteristiche.categorie.data.datasource.CategorieRemoteDataSource
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import java.util.UUID

/**
 * Repository offline per la gestione delle categorie con sincronizzazione opzionale
 * @param firestore Istanza Firestore per la sincronizzazione remota
 * @param database Database locale Room
 * @param context Context dell'applicazione
 */
class RepositoryCategorieOffline(
    private val firestore: FirebaseFirestore,
    private val database: TrackThatDatabase,
    private val context: Context
) {
    private val categoriaDao = database.categoriaDao()
    private val remoteDataSource = CategorieRemoteDataSource(firestore)

    fun getCategorieFlow(userId: String): Flow<List<Categoria>> {
        return categoriaDao.getAllByProfileId(userId).map { entities ->
            entities.map { it.toCategoria() }
        }
    }

    suspend fun getCategorie(userId: String): List<Categoria> {
        val isConnected = NetworkUtils.isNetworkAvailable(context)
        
        return if (isConnected) {
            try {
                val remoteCategorie = remoteDataSource.getCategorie(userId)
                categoriaDao.insertAll(remoteCategorie.map { it.toEntity() })
                remoteCategorie
            } catch (e: Exception) {
                getCachedCategorie(userId)
            }
        } else {
            getCachedCategorie(userId)
        }
    }

    private suspend fun getCachedCategorie(userId: String): List<Categoria> {
        return categoriaDao.getAllByProfileId(userId).first().map { it.toCategoria() }
    }

    suspend fun aggiungiCategoria(userId: String, categoria: Categoria) {
        val categoriaConId = if (categoria.id.isEmpty()) {
            categoria.copy(id = UUID.randomUUID().toString())
        } else categoria

        val entity = categoriaConId.toEntity().copy(isSynced = false)
        categoriaDao.insert(entity)

        if (NetworkUtils.isNetworkAvailable(context)) {
            try {
                remoteDataSource.insert(userId, categoriaConId)
                categoriaDao.markAsSynced(categoriaConId.id)
            } catch (e: Exception) {
                // Operazione salvata offline
            }
        }
    }

    suspend fun aggiornaCategoria(userId: String, categoria: Categoria) {
        val entity = categoria.toEntity().copy(isSynced = false, lastModified = System.currentTimeMillis())
        categoriaDao.update(entity)

        if (NetworkUtils.isNetworkAvailable(context)) {
            try {
                remoteDataSource.update(userId, categoria)
                categoriaDao.markAsSynced(categoria.id)
            } catch (e: Exception) {
                // Aggiornamento salvato offline
            }
        }
    }

    suspend fun eliminaCategoria(userId: String, categoriaId: String) {
        categoriaDao.deleteById(categoriaId)

        if (NetworkUtils.isNetworkAvailable(context)) {
            try {
                remoteDataSource.delete(userId, categoriaId)
            } catch (e: Exception) {
                // Eliminazione salvata offline
            }
        }
    }

    suspend fun syncPendingChanges(userId: String) {
        if (!NetworkUtils.isNetworkAvailable(context)) return

        val unsyncedCategorie = categoriaDao.getUnsyncedByProfileId(userId)
        
        for (entity in unsyncedCategorie) {
            try {
                val categoria = entity.toCategoria()
                remoteDataSource.update(userId, categoria)
                categoriaDao.markAsSynced(entity.id)
            } catch (e: Exception) {
                // Continua con le altre categorie
            }
        }
    }
}