package com.francesco.trackthat.caratteristiche.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.francesco.trackthat.caratteristiche.data.model.Investimento

/**
 * Entità Room per la tabella degli investimenti
 * @param id Identificativo univoco dell'investimento
 * @param nome Nome/ticker dell'investimento
 * @param importoInvestito Capitale inizialmente investito
 * @param quantita Numero di azioni acquistate
 * @param valoreAttuale Valore attuale dell'investimento
 * @param dataAcquisto Data di acquisto nel formato dd/MM/yyyy
 * @param contoId ID del conto di riferimento
 * @param profileId ID del profilo proprietario
 * @param isSynced Indica se l'investimento è sincronizzato con il server
 * @param lastModified Timestamp dell'ultima modifica
 */
@Entity(tableName = "investimenti")
data class InvestimentoEntity(
    @PrimaryKey
    val id: String,
    val nome: String,
    val importoInvestito: Double,
    val quantita: Int,
    val valoreAttuale: Double,
    val dataAcquisto: String,
    val contoId: String,
    val profileId: String,
    val isSynced: Boolean = false,
    val lastModified: Long = System.currentTimeMillis()
)

/**
 * Converte un InvestimentoEntity in un oggetto Investimento
 * @return Oggetto Investimento corrispondente
 */
fun InvestimentoEntity.toInvestimento(): Investimento {
    return Investimento(
        id = id,
        nome = nome,
        importoInvestito = importoInvestito,
        quantita = quantita,
        valoreAttuale = valoreAttuale,
        dataAcquisto = dataAcquisto,
        contoId = contoId,
        profileId = profileId
    )
}

/**
 * Converte un oggetto Investimento in un InvestimentoEntity
 * @return InvestimentoEntity corrispondente con isSynced = true
 */
fun Investimento.toEntity(): InvestimentoEntity {
    return InvestimentoEntity(
        id = id,
        nome = nome,
        importoInvestito = importoInvestito,
        quantita = quantita,
        valoreAttuale = valoreAttuale,
        dataAcquisto = dataAcquisto,
        contoId = contoId,
        profileId = profileId,
        isSynced = true
    )
}