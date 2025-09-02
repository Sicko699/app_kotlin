package com.francesco.trackthat.caratteristiche.home.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.francesco.trackthat.caratteristiche.home.ui.WidgetType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.widgetDataStore: DataStore<Preferences> by preferencesDataStore(name = "home_widgets")

/**
 * Repository per la gestione dei widget della schermata home
 * @param context Context dell'applicazione per l'accesso a DataStore
 */
class WidgetRepository(private val context: Context) {

    companion object {
        private val WIDGETS_KEY = stringSetPreferencesKey("widgets")
    }

    val widgets: Flow<List<WidgetType>> = context.widgetDataStore.data.map { prefs ->
        val names = prefs[WIDGETS_KEY] ?: emptySet()
        names.mapNotNull { runCatching { WidgetType.valueOf(it) }.getOrNull() }
    }

    suspend fun setWidgets(list: List<WidgetType>) {
        context.widgetDataStore.edit { prefs ->
            prefs[WIDGETS_KEY] = list.map { it.name }.toSet()
        }
    }
}
