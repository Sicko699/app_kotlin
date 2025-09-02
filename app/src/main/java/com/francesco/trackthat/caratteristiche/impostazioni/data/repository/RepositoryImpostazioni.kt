package com.francesco.trackthat.caratteristiche.impostazioni.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "impostazioni")

/**
 * Repository per la gestione delle impostazioni dell'applicazione
 * Utilizza DataStore per memorizzare persistentemente le preferenze utente
 * @param context Context dell'applicazione per accedere al DataStore
 */
class RepositoryImpostazioni(private val context: Context) {

    companion object {
        /** Chiave per la preferenza del tema scuro */
        private val DARK_THEME_KEY = booleanPreferencesKey("dark_theme")
        /** Chiave per la preferenza delle notifiche */
        private val NOTIFICHE_KEY = booleanPreferencesKey("notifiche")
    }

    /**
     * Flow reattivo per osservare lo stato del tema scuro
     * @return Flow<Boolean> true se il tema scuro è attivo, false altrimenti
     */
    val darkTheme: Flow<Boolean> = context.settingsDataStore.data.map { prefs ->
        prefs[DARK_THEME_KEY] ?: false
    }

    /**
     * Flow reattivo per osservare lo stato delle notifiche
     * @return Flow<Boolean> true se le notifiche sono attive, false altrimenti
     */
    val notifiche: Flow<Boolean> = context.settingsDataStore.data.map { prefs ->
        prefs[NOTIFICHE_KEY] ?: true
    }

    /**
     * Imposta l'abilitazione del tema scuro
     * @param enabled true per attivare il tema scuro, false per disattivarlo
     */
    suspend fun setDarkTheme(enabled: Boolean) {
        context.settingsDataStore.edit { it[DARK_THEME_KEY] = enabled }
    }

    /**
     * Imposta l'abilitazione delle notifiche
     * @param enabled true per attivare le notifiche, false per disattivarle
     */
    suspend fun setNotifiche(enabled: Boolean) {
        context.settingsDataStore.edit { it[NOTIFICHE_KEY] = enabled }
    }
}
