package com.francesco.trackthat.caratteristiche.data.local.converter

import androidx.room.TypeConverter
import com.francesco.trackthat.caratteristiche.data.model.Sottocategoria

/**
 * Convertitore Room per serializzare e deserializzare liste di sottocategorie nel database
 */
class SottocategoriaListConverter {
    
    /**
     * Converte una lista di sottocategorie in una stringa per il salvataggio nel database
     * @param sottocategorie La lista di sottocategorie da convertire
     * @return Stringa rappresentante la lista serializzata
     */
    @TypeConverter
    fun fromSottocategoriaList(sottocategorie: List<Sottocategoria>): String {
        return sottocategorie.joinToString("|") { "${it.id}:${it.nome}" }
    }
    
    /**
     * Converte una stringa dal database in una lista di sottocategorie
     * @param sottocategorieString La stringa serializzata dal database
     * @return Lista di sottocategorie deserializzata
     */
    @TypeConverter
    fun toSottocategoriaList(sottocategorieString: String): List<Sottocategoria> {
        return if (sottocategorieString.isEmpty()) {
            emptyList()
        } else {
            try {
                sottocategorieString.split("|").mapNotNull { item ->
                    val parts = item.split(":")
                    if (parts.size >= 2) {
                        Sottocategoria(
                            id = parts[0],
                            nome = parts.drop(1).joinToString(":")
                        )
                    } else null
                }
            } catch (e: Exception) {
                emptyList()
            }
        }
    }
}