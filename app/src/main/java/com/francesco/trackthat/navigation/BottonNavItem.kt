package com.francesco.trackthat.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Classe sealed che definisce gli elementi della barra di navigazione inferiore
 * @param route Percorso di navigazione associato all'elemento
 * @param icon Icona da visualizzare per l'elemento
 */
sealed class BottomNavItem(
    val route: String,
    val icon: ImageVector
) {
    /**
     * Elemento di navigazione per la schermata Home
     */
    object Home : BottomNavItem("home", Icons.Default.Home)
    
    /**
     * Elemento di navigazione per la schermata Conti
     */
    object Conti : BottomNavItem("conti", Icons.Default.AccountBalance)
    
    /**
     * Elemento di navigazione per la schermata Transazioni
     */
    object Transazioni : BottomNavItem("transazioni", Icons.Default.List)
    
    /**
     * Elemento di navigazione per la schermata Investimenti
     */
    object Investimenti : BottomNavItem("investimenti", Icons.Default.ShowChart)
    
    /**
     * Elemento di navigazione per la schermata Impostazioni
     */
    object Impostazioni : BottomNavItem("impostazioni", Icons.Default.Settings)
}

