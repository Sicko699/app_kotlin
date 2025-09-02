package com.francesco.trackthat.caratteristiche.data.model

/**
 * Rappresenta un obiettivo di risparmio impostato dall'utente.
 * @param id id del documento su Firestore
 * @param nome nome descrittivo dell'obiettivo
 * @param importoTarget importo da risparmiare
 * @param importoAttuale importo risparmiato finora
 * @param dataScadenza data di scadenza nel formato dd/MM/yyyy
 * @param icona nome dell'icona associata
 * @param coloreIcona colore dell'icona in formato esadecimale
 * @param profileId id del profilo utente proprietario
 */
data class ObiettivoRisparmio(
    val id: String = "",
    val nome: String = "",
    val importoTarget: Double = 0.0,
    val importoAttuale: Double = 0.0,
    val dataScadenza: String = "",
    val icona: String = "Savings",
    val coloreIcona: String = "#B0BEC5",
    val profileId: String = "",
)
