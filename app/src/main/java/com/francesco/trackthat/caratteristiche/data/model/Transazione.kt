package com.francesco.trackthat.caratteristiche.data.model

/**
 * Modello dati per rappresentare una transazione finanziaria
 * @param id Identificatore univoco della transazione
 * @param importo Importo della transazione (positivo per entrate, negativo per uscite)
 * @param data Data della transazione in formato stringa
 * @param timestamp Timestamp Unix della transazione
 * @param contoId ID del conto di origine
 * @param contoDestId ID del conto di destinazione (per trasferimenti)
 * @param categoriaId ID della categoria associata
 * @param sottocategoriaId ID della sottocategoria associata
 * @param profileId ID del profilo utente proprietario
 * @param nome Nome/descrizione breve della transazione
 * @param tipo Tipo di transazione (entrata, uscita, trasferimento)
 * @param obiettivoId ID dell'obiettivo associato (se presente)
 * @param note Note aggiuntive sulla transazione
 * @param isRicorrente Indica se la transazione è ricorrente
 * @param frequenzaRicorrenza Frequenza di ricorrenza (giornaliera, settimanale, mensile)
 * @param dataFineRicorrenza Data di fine della ricorrenza
 * @param transazionePadreId ID della transazione padre per transazioni ricorrenti
 * @param dataCreazione Data di creazione della transazione
 * @param dataModifica Data di ultima modifica
 * @param descrizione Descrizione dettagliata della transazione
 * @param titolo Titolo della transazione
 * @param contoDestinazioneId ID alternativo del conto di destinazione
 */
data class Transazione(
    val id: String = "",
    val importo: Double = 0.0,
    val data: String = "",
    val timestamp: Long = 0L,
    val contoId: String = "",
    val contoDestId: String = "",
    val categoriaId: String = "",
    val sottocategoriaId: String = "",
    val profileId: String = "",
    val nome: String = "",
    val tipo: String = "",
    val obiettivoId: String = "",
    val note: String = "",
    // Campi per transazioni ricorrenti
    val isRicorrente: Boolean = false,
    val frequenzaRicorrenza: String? = null,
    val dataFineRicorrenza: String? = null,
    val transazionePadreId: String? = null,
    val dataCreazione: String = "",
    val dataModifica: String = "",
    val descrizione: String = "",
    val titolo: String = "",
    val contoDestinazioneId: String? = null
)