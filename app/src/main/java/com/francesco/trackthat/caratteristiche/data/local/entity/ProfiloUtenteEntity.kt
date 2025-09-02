package com.francesco.trackthat.caratteristiche.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.francesco.trackthat.caratteristiche.data.model.ProfiloUtente

/**
 * Entità del database per il profilo utente
 */
@Entity(tableName = "profili_utente")
data class ProfiloUtenteEntity(
    @PrimaryKey
    val id: String,
    val nome: String,
    val cognome: String,
    val dataDiNascita: String,
    val email: String,
    val avatarUri: String?,
    val primoAccesso: Boolean,
    val isSynced: Boolean = false,
    val lastModified: Long = System.currentTimeMillis()
)

fun ProfiloUtenteEntity.toProfiloUtente(): ProfiloUtente {
    return ProfiloUtente(
        id = id,
        nome = nome,
        cognome = cognome,
        dataDiNascita = dataDiNascita,
        email = email,
        avatarUri = avatarUri,
        primoAccesso = primoAccesso
    )
}

fun ProfiloUtente.toEntity(): ProfiloUtenteEntity {
    return ProfiloUtenteEntity(
        id = id,
        nome = nome,
        cognome = cognome,
        dataDiNascita = dataDiNascita,
        email = email,
        avatarUri = avatarUri,
        primoAccesso = primoAccesso,
        isSynced = true
    )
}