package com.francesco.trackthat.caratteristiche.data.model

/**
 * Modello dati per rappresentare una categoria di spesa
 * @param id Identificativo univoco della categoria
 * @param nome Nome della categoria
 * @param icona Nome dell'icona da visualizzare (default: ShoppingCart)
 * @param coloreIcona Colore dell'icona in formato esadecimale
 * @param profileId ID del profilo proprietario della categoria
 * @param sottocategorie Lista delle sottocategorie associate
 */
data class Categoria(
    val id: String = "",
    val nome: String = "",
    val icona: String = "ShoppingCart", // icona di default
    val coloreIcona: String = "#B0BEC5",
    val profileId: String = "",
    val sottocategorie: List<Sottocategoria> = emptyList()
)