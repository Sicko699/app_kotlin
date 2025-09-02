package com.francesco.trackthat.caratteristiche.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.francesco.trackthat.caratteristiche.data.model.Conto

/**
 * Entità Room per la tabella dei conti
 * @param id Identificativo univoco del conto
 * @param nome Nome del conto
 * @param tipo Tipo di conto (es. "contanti", "carta")
 * @param saldo Saldo attuale del conto
 * @param profileId ID del profilo proprietario
 * @param isSynced Indica se il conto è sincronizzato con il server
 * @param lastModified Timestamp dell'ultima modifica
 */
@Entity(tableName = "conti")
data class ContoEntity(
    @PrimaryKey
    val id: String,
    val nome: String,
    val tipo: String,
    val saldo: Double,
    val profileId: String,
    val isSynced: Boolean = false,
    val lastModified: Long = System.currentTimeMillis()
)

/**
 * Converte un ContoEntity in un oggetto Conto
 * @return Oggetto Conto corrispondente
 */
fun ContoEntity.toConto(): Conto {
    return Conto(
        id = id,
        nome = nome,
        tipo = tipo,
        saldo = saldo,
        profileId = profileId
    )
}

/**
 * Converte un oggetto Conto in un ContoEntity
 * @return ContoEntity corrispondente con isSynced = true
 */
fun Conto.toEntity(): ContoEntity {
    return ContoEntity(
        id = id,
        nome = nome,
        tipo = tipo,
        saldo = saldo,
        profileId = profileId,
        isSynced = true
    )
}