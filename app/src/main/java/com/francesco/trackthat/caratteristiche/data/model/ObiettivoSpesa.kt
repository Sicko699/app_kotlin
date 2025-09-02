package com.francesco.trackthat.caratteristiche.data.model

/**
 * Rappresenta un obiettivo di spesa impostato dall'utente.
 * @param id id del documento su Firestore
 * @param nome nome descrittivo dell'obiettivo
 * @param importoTarget importo massimo che si vuole spendere
 * @param importoAttuale somma delle spese registrate su questo obiettivo
 * @param dataScadenza data di fine validità dell'obiettivo nel formato dd/MM/yyyy
 * @param categoriaId categoria alla quale è associato l'obiettivo
 * @param profileId id del profilo utente proprietario
 */
data class ObiettivoSpesa(
    val id: String = "",
    val nome: String = "",
    val importoTarget: Double = 0.0,
    val importoAttuale: Double = 0.0,
    val dataScadenza: String = "",
    val categoriaId: String = "",
    val profileId: String = ""
)
