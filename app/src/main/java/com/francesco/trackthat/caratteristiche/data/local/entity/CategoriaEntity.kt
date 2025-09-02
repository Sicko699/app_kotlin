package com.francesco.trackthat.caratteristiche.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.francesco.trackthat.caratteristiche.data.local.converter.SottocategoriaListConverter
import com.francesco.trackthat.caratteristiche.data.model.Categoria
import com.francesco.trackthat.caratteristiche.data.model.Sottocategoria

/**
 * Entità del database per rappresentare una categoria nel database locale Room
 * @param id Identificativo univoco della categoria
 * @param nome Nome della categoria
 * @param icona Nome dell'icona da visualizzare
 * @param coloreIcona Colore dell'icona in formato esadecimale
 * @param profileId ID del profilo proprietario della categoria
 * @param sottocategorie Lista delle sottocategorie associate
 * @param isSynced Flag che indica se la categoria è sincronizzata con il server
 * @param lastModified Timestamp dell'ultima modifica
 */
@Entity(tableName = "categorie")
@TypeConverters(SottocategoriaListConverter::class)
data class CategoriaEntity(
    @PrimaryKey
    val id: String,
    val nome: String,
    val icona: String,
    val coloreIcona: String,
    val profileId: String,
    val sottocategorie: List<Sottocategoria>,
    val isSynced: Boolean = false,
    val lastModified: Long = System.currentTimeMillis()
)

/**
 * Converte un'entità categoria nel modello dati categoria
 * @return Il modello dati Categoria corrispondente
 */
fun CategoriaEntity.toCategoria(): Categoria {
    return Categoria(
        id = id,
        nome = nome,
        icona = icona,
        coloreIcona = coloreIcona,
        profileId = profileId,
        sottocategorie = sottocategorie
    )
}

/**
 * Converte un modello dati categoria nell'entità del database
 * @return L'entità CategoriaEntity corrispondente
 */
fun Categoria.toEntity(): CategoriaEntity {
    return CategoriaEntity(
        id = id,
        nome = nome,
        icona = icona,
        coloreIcona = coloreIcona,
        profileId = profileId,
        sottocategorie = sottocategorie,
        isSynced = true
    )
}