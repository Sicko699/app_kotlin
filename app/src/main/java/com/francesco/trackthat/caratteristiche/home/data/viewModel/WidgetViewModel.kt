package com.francesco.trackthat.caratteristiche.home.data.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.francesco.trackthat.caratteristiche.home.data.repository.WidgetRepository
import com.francesco.trackthat.caratteristiche.home.ui.WidgetType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * ViewModel per la gestione dei widget personalizzabili nella schermata Home.
 * Permette all'utente di aggiungere, rimuovere e riorganizzare i widget visualizzati.
 */
class WidgetViewModel(
    /** Repository per la persistenza della configurazione dei widget */
    private val repository: WidgetRepository
) : ViewModel() {

    /** Stato privato mutabile dei widget attivi */
    private val _widgets = MutableStateFlow<List<WidgetType>>(emptyList())
    
    /** Lista reattiva dei widget attualmente configurati dall'utente */
    val widgets: StateFlow<List<WidgetType>> = _widgets

    init {
        // Inizializza il ViewModel caricando i widget salvati
        viewModelScope.launch {
            repository.widgets.collectLatest { list ->
                _widgets.value = list
            }
        }
    }

    /**
     * Aggiunge un nuovo widget alla configurazione dell'utente
     * @param type Tipo di widget da aggiungere alla lista
     */
    fun addWidget(type: WidgetType) {
        viewModelScope.launch {
            if (type !in _widgets.value) {
                repository.setWidgets(_widgets.value + type)
            }
        }
    }

    /**
     * Rimuove un widget dalla configurazione dell'utente
     * @param type Tipo di widget da rimuovere dalla lista
     */
    fun removeWidget(type: WidgetType) {
        viewModelScope.launch {
            if (type in _widgets.value) {
                repository.setWidgets(_widgets.value - type)
            }
        }
    }
}
