package com.francesco.trackthat.caratteristiche.categorie.data.datasource

import com.francesco.trackthat.caratteristiche.data.local.dao.CategoriaDao
import com.francesco.trackthat.caratteristiche.data.local.entity.toCategoria
import com.francesco.trackthat.caratteristiche.data.local.entity.toEntity
import com.francesco.trackthat.caratteristiche.data.model.Categoria
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import java.util.UUID

/**
 * DataSource locale per la gestione delle categorie tramite database Room
 * @param categoriaDao DAO per l'accesso ai dati delle categorie
 */
class CategorieLocalDataSource(private val categoriaDao: CategoriaDao) {
    
    fun getCategorieFlow(userId: String): Flow<List<Categoria>> {
        return categoriaDao.getAllByProfileId(userId).map { entities ->
            entities.map { it.toCategoria() }
        }
    }
    
    suspend fun getCategorie(userId: String): List<Categoria> {
        // Converte il Flow in List usando first()
        return categoriaDao.getAllByProfileId(userId).first().map { it.toCategoria() }
    }
    
    suspend fun getById(categoriaId: String): Categoria? {
        return categoriaDao.getById(categoriaId)?.toCategoria()
    }
    
    suspend fun insert(categoria: Categoria): String {
        val categoriaConId = if (categoria.id.isEmpty()) {
            categoria.copy(id = UUID.randomUUID().toString())
        } else categoria
        
        val entity = categoriaConId.toEntity().copy(
            isSynced = false,
            lastModified = System.currentTimeMillis()
        )
        categoriaDao.insert(entity)
        return categoriaConId.id
    }
    
    suspend fun insertAll(categorie: List<Categoria>) {
        val entities = categorie.map { it.toEntity().copy(isSynced = true) }
        categoriaDao.insertAll(entities)
    }
    
    suspend fun update(categoria: Categoria) {
        val entity = categoria.toEntity().copy(
            isSynced = false,
            lastModified = System.currentTimeMillis()
        )
        categoriaDao.update(entity)
    }
    
    suspend fun delete(categoriaId: String) {
        categoriaDao.deleteById(categoriaId)
    }
    
    suspend fun markAsSynced(categoriaId: String) {
        categoriaDao.markAsSynced(categoriaId)
    }
    
    suspend fun getUnsyncedCategorie(userId: String): List<Categoria> {
        return categoriaDao.getUnsyncedByProfileId(userId).map { it.toCategoria() }
    }
    
    suspend fun hasPendingSync(userId: String): Boolean {
        return categoriaDao.getUnsyncedByProfileId(userId).isNotEmpty()
    }
}