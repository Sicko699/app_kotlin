package com.francesco.trackthat.caratteristiche.data.model

/**
 * Modello dati per rappresentare un conto bancario o un account finanziario
 * @param id Identificativo univoco del conto
 * @param nome Nome descrittivo del conto (es. "Conto Corrente", "Carta Prepagata")
 * @param tipo Tipologia del conto (es. "Corrente", "Risparmio", "Investimenti")
 * @param saldo Saldo attuale del conto
 * @param profileId ID del profilo proprietario del conto
 */
data class Conto(
    val id: String = "",
    val nome: String = "",
    val tipo: String = "",
    val saldo: Double = 0.0,
    val profileId: String = ""
)