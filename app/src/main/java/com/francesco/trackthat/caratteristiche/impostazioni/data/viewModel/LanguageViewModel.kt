package com.francesco.trackthat.caratteristiche.impostazioni.data.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.francesco.trackthat.caratteristiche.impostazioni.data.repository.Language
import com.francesco.trackthat.caratteristiche.impostazioni.data.repository.LanguageRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LanguageViewModel(
    private val languageRepository: LanguageRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(LanguageUiState())
    val uiState: StateFlow<LanguageUiState> = _uiState.asStateFlow()
    
    init {
        loadLanguages()
    }
    
    private fun loadLanguages() {
        viewModelScope.launch {
            val availableLanguages = languageRepository.getAvailableLanguages()
            val currentLanguage = languageRepository.getCurrentLanguage()
            
            _uiState.value = LanguageUiState(
                languages = availableLanguages,
                selectedLanguage = currentLanguage,
                isLoading = false
            )
        }
    }
    
    fun selectLanguage(languageCode: String) {
        viewModelScope.launch {
            languageRepository.setLanguage(languageCode)
            _uiState.value = _uiState.value.copy(
                selectedLanguage = languageCode,
                showRestartDialog = true
            )
        }
    }
    
    fun dismissRestartDialog() {
        _uiState.value = _uiState.value.copy(showRestartDialog = false)
    }
}

data class LanguageUiState(
    val languages: List<Language> = emptyList(),
    val selectedLanguage: String = LanguageRepository.LANGUAGE_SYSTEM,
    val isLoading: Boolean = true,
    val showRestartDialog: Boolean = false
)