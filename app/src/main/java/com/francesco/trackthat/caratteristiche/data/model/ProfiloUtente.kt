package com.francesco.trackthat.caratteristiche.data.model

/**
 * Modello dati per rappresentare il profilo di un utente
 * @param id Identificativo univoco del profilo utente
 * @param nome Nome dell'utente
 * @param cognome Cognome dell'utente
 * @param dataDiNascita Data di nascita nel formato stringa
 * @param email Indirizzo email dell'utente
 * @param avatarUri URI dell'immagine avatar dell'utente (opzionale)
 * @param primoAccesso Indica se è il primo accesso dell'utente all'app
 */
data class ProfiloUtente(
    var id: String = "",
    var nome: String = "",
    var cognome: String = "",
    var dataDiNascita: String = "",
    var email: String = "",
    var avatarUri: String? = null,
    var primoAccesso: Boolean = true,
)
