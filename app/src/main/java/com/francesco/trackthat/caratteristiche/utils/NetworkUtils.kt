package com.francesco.trackthat.caratteristiche.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Utility per la gestione e il monitoraggio dello stato della connessione di rete
 */
object NetworkUtils {
    /**
     * Stato privato della connessione di rete
     */
    private val _isConnected = MutableStateFlow(true)
    
    /**
     * Stato pubblico della connessione di rete come StateFlow
     */
    val isConnected: StateFlow<Boolean> = _isConnected

    /**
     * Verifica se la connessione di rete è disponibile
     * @param context Contesto dell'applicazione per accedere ai servizi di sistema
     * @return true se la rete è disponibile, false altrimenti
     */
    fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = connectivityManager.activeNetwork ?: return false
            val activeNetwork = connectivityManager.getNetworkCapabilities(network) ?: return false
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                    activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
        } else {
            @Suppress("DEPRECATION")
            val networkInfo = connectivityManager.activeNetworkInfo
            networkInfo?.isConnected == true
        }
    }

    /**
     * Aggiorna lo stato della connessione di rete
     * @param isConnected Nuovo stato della connessione
     */
    fun updateConnectionStatus(isConnected: Boolean) {
        _isConnected.value = isConnected
    }
}