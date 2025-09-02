package com.francesco.trackthat.caratteristiche.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.francesco.trackthat.caratteristiche.data.model.Transazione

/**
 * Entità del database per rappresentare una transazione finanziaria nel database locale Room
 * @param id Identificativo univoco della transazione
 * @param importo Importo della transazione
 * @param data Data della transazione in formato stringa
 * @param timestamp Timestamp della transazione in millisecondi
 * @param contoId ID del conto di origine
 * @param contoDestId ID del conto di destinazione (per i trasferimenti)
 * @param categoriaId ID della categoria associata
 * @param sottocategoriaId ID della sottocategoria associata
 * @param profileId ID del profilo proprietario
 * @param nome Nome/descrizione della transazione
 * @param tipo Tipo di transazione (entrata/uscita/trasferimento)
 * @param obiettivoId ID dell'obiettivo associato (se presente)
 * @param note Note aggiuntive sulla transazione
 * @param isSynced Flag che indica se la transazione è sincronizzata
 * @param lastModified Timestamp dell'ultima modifica
 */
@Entity(tableName = "transazioni")
data class TransazioneEntity(
    @PrimaryKey
    val id: String,
    val importo: Double,
    val data: String,
    val timestamp: Long,
    val contoId: String,
    val contoDestId: String,
    val categoriaId: String,
    val sottocategoriaId: String,
    val profileId: String,
    val nome: String,
    val tipo: String,
    val obiettivoId: String,
    val note: String,
    val isSynced: Boolean = false,
    val lastModified: Long = System.currentTimeMillis()
)

/**
 * Converte un'entità transazione nel modello dati transazione
 * @return Il modello dati Transazione corrispondente
 */
fun TransazioneEntity.toTransazione(): Transazione {
    return Transazione(
        id = id,
        importo = importo,
        data = data,
        timestamp = timestamp,
        contoId = contoId,
        contoDestId = contoDestId,
        categoriaId = categoriaId,
        sottocategoriaId = sottocategoriaId,
        profileId = profileId,
        nome = nome,
        tipo = tipo,
        obiettivoId = obiettivoId,
        note = note
    )
}

/**
 * Converte un modello dati transazione nell'entità del database
 * @return L'entità TransazioneEntity corrispondente
 */
fun Transazione.toEntity(): TransazioneEntity {
    return TransazioneEntity(
        id = id,
        importo = importo,
        data = data,
        timestamp = timestamp,
        contoId = contoId,
        contoDestId = contoDestId,
        categoriaId = categoriaId,
        sottocategoriaId = sottocategoriaId,
        profileId = profileId,
        nome = nome,
        tipo = tipo,
        obiettivoId = obiettivoId,
        note = note,
        isSynced = true
    )
}