package com.francesco.trackthat.caratteristiche.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.francesco.trackthat.caratteristiche.data.model.ObiettivoRisparmio

@Entity(tableName = "obiettivi_risparmio")
data class ObiettivoRisparmioEntity(
    @PrimaryKey
    val id: String,
    val nome: String,
    val importoTarget: Double,
    val importoAttuale: Double,
    val dataScadenza: String,
    val icona: String,
    val coloreIcona: String,
    val profileId: String,
    val isSynced: Boolean = false,
    val lastModified: Long = System.currentTimeMillis()
)

fun ObiettivoRisparmioEntity.toObiettivoRisparmio(): ObiettivoRisparmio {
    return ObiettivoRisparmio(
        id = id,
        nome = nome,
        importoTarget = importoTarget,
        importoAttuale = importoAttuale,
        dataScadenza = dataScadenza,
        icona = icona,
        coloreIcona = coloreIcona,
        profileId = profileId
    )
}

fun ObiettivoRisparmio.toEntity(): ObiettivoRisparmioEntity {
    return ObiettivoRisparmioEntity(
        id = id,
        nome = nome,
        importoTarget = importoTarget,
        importoAttuale = importoAttuale,
        dataScadenza = dataScadenza,
        icona = icona,
        coloreIcona = coloreIcona,
        profileId = profileId,
        isSynced = true
    )
}