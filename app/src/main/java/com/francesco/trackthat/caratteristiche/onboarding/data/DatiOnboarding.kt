package com.francesco.trackthat.caratteristiche.onboarding.data

import com.francesco.trackthat.caratteristiche.data.model.Conto
import com.francesco.trackthat.caratteristiche.data.model.Categoria

/**
 * Data class per contenere tutti i dati raccolti durante il processo di onboarding
 * @param avatarUri URI dell'avatar selezionato dall'utente
 * @param conti Lista dei conti configurati durante l'onboarding
 * @param categorie Lista delle categorie configurate durante l'onboarding
 */
data class DatiOnboarding(
    var avatarUri: String? = null,
    var conti: List<Conto> = emptyList(),
    var categorie: List<Categoria> = emptyList()
)
