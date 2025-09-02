package com.francesco.trackthat.caratteristiche.utils

/**
 * File che contiene tutte le costanti tecniche del progetto
 * per centralizzare le stringhe non localizzabili come nomi di collezioni,
 * campi database, URL API, chiavi JSON, ecc.
 */
object Constants {
    
    // Collezioni Firestore
    object Collections {
        const val UTENTI = "utenti"
        const val INVESTIMENTI = "investimenti"
        const val CONTI = "conti"
        const val INVESTIMENTI_VENDUTI = "investimenti_venduti"
    }
    
    // Campi Database
    object Fields {
        const val SALDO = "saldo"
        const val PRICE = "price"
        const val DATE = "date"
        const val INVESTMENT_ID = "investimentoId"
        const val NOME = "nome"
        const val QUANTITA = "quantita"
        const val IMPORTO_VENDITA = "importoVendita"
        const val DATA_VENDITA = "dataVendita"
        const val CONTO_ID = "contoId"
        const val PROFILE_ID = "profileId"
    }
    
    // API URLs e Keys
    object Api {
        const val ALPHA_VANTAGE_BASE_URL = "https://www.alphavantage.co/query"
        const val GLOBAL_QUOTE_FUNCTION = "GLOBAL_QUOTE"
        // NOTA: La API key dovrebbe essere spostata in BuildConfig o variabili d'ambiente
        const val ALPHA_VANTAGE_API_KEY = "BJGWDLRT7007MSJO"
    }
    
    // Chiavi JSON per API responses
    object JsonKeys {
        const val GLOBAL_QUOTE = "Global Quote"
        const val PRICE_FIELD = "05. price"
    }
    
    // File e formati
    object Files {
        const val PRICES_JSON = "prices.json"
        const val DATE_FORMAT = "yyyy-MM-dd"
    }
    
    // DataStore preferences
    object Preferences {
        const val IMPOSTAZIONI_DATASTORE = "impostazioni"
        const val DARK_THEME_KEY = "dark_theme"
        const val NOTIFICHE_KEY = "notifiche"
    }
    
    // User Agent per richieste HTTP
    object Http {
        const val USER_AGENT = "Mozilla/5.0"
    }
    
    // Debug messages (potrebbero essere rimosse in produzione)
    object Debug {
        const val RAW_RESPONSE_PREFIX = "DEBUG RAW RESPONSE for"
        const val PARSED_PRICE_PREFIX = "DEBUG PARSED PREZZO for"
        const val PROFITTO_DEBUG_PREFIX = "DEBUG PROFITTO"
    }
    
    // Valori di default
    object Defaults {
        const val INVALID_PRICE = -1.0
        const val COMMA_REPLACEMENT = "."
        const val NEGATIVE_ONE_STRING = "-1"
    }
    
    // Tipi di transazione (valori interni non localizzabili)
    object TransactionTypes {
        const val INCOME = "Income"
        const val EXPENSE = "Expense" 
        const val TRANSFER = "Transfer"
        const val GOAL_ALLOCATION = "Goal allocation"
    }
    
    // Messaggi di errore tecnici (non localizzabili)
    object TechnicalErrors {
        const val TICKER_NOT_FOUND_TEMPLATE = "Ticker %s non trovato su Alpha Vantage"
        const val PRICE_NOT_AVAILABLE_TEMPLATE = "Prezzo non disponibile per %s"
        const val SEARCH_NOT_FREE_COMMENT = "Alpha Vantage non offre un search \"free\", per ora puoi restituire solo quello che scrive l'utente"
    }
}