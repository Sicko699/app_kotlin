package com.francesco.trackthat.navigation

/**
 * Sealed class che definisce tutte le rotte di navigazione nell'app
 * Fornisce navigazione type-safe con validazione delle rotte a tempo di compilazione
 * @param route La stringa della rotta usata per la navigazione
 */
sealed class Schermate(val route: String) {
    // Authentication flow
    object Login : Schermate("login")
    object Registrazione : Schermate("registrazione")
    object PasswordDimenticata : Schermate("password_dimenticata")
    object VerificaEmail : Schermate("verifica_email")
    object Onboarding : Schermate("onboarding")
    object Home : Schermate("home")
    
    // Main app screens
    object ListaTransazioni : Schermate("lista_transazioni")
    object ListaObiettivi : Schermate("lista_obiettivi")
    
    // Settings and profile screens
    object ModificaProfilo : Schermate("modifica_profilo")
    object ModificaPassword : Schermate("modifica_password")
    object GestioneCategorie : Schermate("gestione_categorie")
    object Lingua : Schermate("lingua")
    object Supporto : Schermate("supporto")
    object InfoApp : Schermate("info_app")
    object EliminaAccount : Schermate("elimina_account")
}