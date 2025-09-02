package com.francesco.trackthat.caratteristiche.data.model

/**
 * Modello dati per rappresentare un investimento dell'utente.
 * @param id id del documento su Firestore
 * @param nome nome dell'investimento
 * @param importoInvestito capitale inizialmente investito
 * @param quantita numero di azioni acquistate
 * @param valoreAttuale valore attuale dell'investimento
 * @param dataAcquisto data di acquisto nel formato dd/MM/yyyy
    val contoId: String = "",
 * @param profileId id del profilo proprietario
 */
data class Investimento(
    val id: String = "",
    val nome: String = "",
    val importoInvestito: Double = 0.0,
    val quantita: Int = 1,
    val valoreAttuale: Double = 0.0,
    val dataAcquisto: String = "",
    val contoId: String = "",
    val profileId: String = "",
)
