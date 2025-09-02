package com.francesco.trackthat

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.francesco.trackthat.ui.theme.TrackThatTheme
import com.francesco.trackthat.navigation.NavGraph
import com.francesco.trackthat.caratteristiche.impostazioni.data.repository.RepositoryImpostazioni
import com.francesco.trackthat.caratteristiche.impostazioni.data.viewModel.ViewModelImpostazioni
import com.francesco.trackthat.caratteristiche.impostazioni.data.repository.LanguageRepository
import java.util.*

/**
 * Activity principale dell'applicazione TrackThat che gestisce la localizzazione e il tema
 */
class MainActivity : ComponentActivity() {
    
    /**
     * Aggiorna il contesto base con la localizzazione scelta dall'utente
     * @param newBase Il contesto base da aggiornare
     */
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(updateBaseContextLocale(newBase))
    }
    
    /**
     * Aggiorna il contesto con la localizzazione salvata dall'utente
     * @param context Il contesto da aggiornare
     * @return Il contesto aggiornato con la localizzazione corretta
     */
    private fun updateBaseContextLocale(context: Context): Context {
        val languageRepository = LanguageRepository(context)
        val selectedLanguage = languageRepository.getCurrentLanguage()
        
        return if (selectedLanguage != LanguageRepository.LANGUAGE_SYSTEM) {
            updateContextLocale(context, selectedLanguage)
        } else {
            context
        }
    }
    
    /**
     * Applica una specifica localizzazione al contesto
     * @param context Il contesto da localizzare
     * @param languageCode Il codice della lingua da applicare
     * @return Il contesto localizzato
     */
    private fun updateContextLocale(context: Context, languageCode: String): Context {
        val locale = Locale(languageCode)
        Locale.setDefault(locale)
        
        val resources = context.resources
        val config = Configuration(resources.configuration)
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            config.setLocale(locale)
        } else {
            @Suppress("DEPRECATION")
            config.locale = locale
        }
        
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            context.createConfigurationContext(config)
        } else {
            @Suppress("DEPRECATION")
            resources.updateConfiguration(config, resources.displayMetrics)
            context
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val viewModelImpostazioni = remember {
                ViewModelImpostazioni(RepositoryImpostazioni(context))
            }
            val uiState = viewModelImpostazioni.uiState.collectAsState().value

            TrackThatTheme(darkTheme = uiState.darkTheme) {
                NavGraph(viewModelImpostazioni = viewModelImpostazioni)
            }
        }
    }
}