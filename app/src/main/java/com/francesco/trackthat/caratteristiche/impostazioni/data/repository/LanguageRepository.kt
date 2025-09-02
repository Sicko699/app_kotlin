package com.francesco.trackthat.caratteristiche.impostazioni.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import android.os.Build
import java.util.*

/**
 * Repository per la gestione delle preferenze linguistiche dell'applicazione
 * @param context Context dell'applicazione per accedere alle SharedPreferences
 */
class LanguageRepository(private val context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("language_prefs", Context.MODE_PRIVATE)
    
    companion object {
        private const val LANGUAGE_KEY = "selected_language"
        const val LANGUAGE_SYSTEM = "system"
        const val LANGUAGE_ITALIAN = "it"
        const val LANGUAGE_ENGLISH = "en"
    }
    
    fun getCurrentLanguage(): String {
        return prefs.getString(LANGUAGE_KEY, LANGUAGE_SYSTEM) ?: LANGUAGE_SYSTEM
    }
    
    fun setLanguage(languageCode: String) {
        prefs.edit().putString(LANGUAGE_KEY, languageCode).apply()
        
        // La lingua viene applicata tramite attachBaseContext() in MainActivity e TrackThatApplication
        // Non è necessario fare altro qui, il cambio avverrà al prossimo riavvio dell'attività
    }
    
    fun getAvailableLanguages(): List<Language> {
        return listOf(
            Language(LANGUAGE_ITALIAN, "Italiano", "🇮🇹"),
            Language(LANGUAGE_ENGLISH, "English", "🇬🇧")
        )
    }
}

data class Language(
    val code: String,
    val name: String,
    val flag: String
)