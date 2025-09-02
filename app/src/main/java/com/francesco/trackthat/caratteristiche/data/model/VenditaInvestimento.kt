package com.francesco.trackthat.caratteristiche.data.model

/**
 * Rappresenta la vendita di un investimento effettuata dall'utente.
 */
data class VenditaInvestimento(
    val id: String = "",
    val investimentoId: String = "",
    val nome: String = "",
    val quantita: Int = 0,
    val importoVendita: Double = 0.0,
    val dataVendita: String = "",
    val contoId: String = "",
    val profileId: String = "",
)
