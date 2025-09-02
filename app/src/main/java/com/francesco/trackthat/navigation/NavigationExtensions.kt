package com.francesco.trackthat.navigation

import androidx.navigation.NavHostController

/**
 * Estensioni di navigazione type-safe per l'app TrackThat
 * Fornisce sicurezza a tempo di compilazione per le rotte di navigazione
 */

/**
 * Naviga a una schermata specifica usando la rotta della sealed class
 * @param route La rotta di destinazione dalla sealed class Schermate
 */
fun NavHostController.navigateToRoute(route: Schermate) {
    navigate(route.route)
}

/**
 * Naviga a una schermata con comportamento pop-up
 * @param route La rotta di destinazione
 * @param popUpToRoute Rotta opzionale a cui fare pop
 * @param inclusive Se includere la popUpToRoute nel pop
 */
fun NavHostController.navigateToRoute(
    route: Schermate,
    popUpToRoute: Schermate? = null,
    inclusive: Boolean = false
) {
    navigate(route.route) {
        popUpToRoute?.let { popRoute ->
            popUpTo(popRoute.route) {
                this.inclusive = inclusive
            }
        }
    }
}

/**
 * Naviga a un elemento della navigazione bottom con gestione corretta dello stato
 * @param item La destinazione della navigazione bottom
 */
fun NavHostController.navigateToBottomNav(item: BottomNavItem) {
    navigate(item.route) {
        popUpTo(graph.startDestinationId) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

/**
 * Naviga indietro alla schermata precedente in modo sicuro
 */
fun NavHostController.navigateBack(): Boolean {
    return navigateUp()
}