package com.francesco.trackthat.caratteristiche.investimenti.data.api

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Servizio API per recuperare i prezzi degli investimenti tramite Alpha Vantage
 * @param apiKey Chiave API per l'accesso ai servizi Alpha Vantage
 */
class StockApiService(
    private val apiKey: String = "BJGWDLRT7007MSJO" // la tua API key
) {
    suspend fun getCurrentPrice(symbol: String): Double = withContext(Dispatchers.IO) {
        val uppercaseSymbol = symbol.trim().uppercase()
        val url = URL("https://www.alphavantage.co/query?function=GLOBAL_QUOTE&symbol=$uppercaseSymbol&apikey=$apiKey")
        val connection = url.openConnection() as HttpURLConnection
        connection.setRequestProperty("User-Agent", "Mozilla/5.0")
        try {
            connection.inputStream.bufferedReader().use { reader ->
                val response = reader.readText()
                println("DEBUG RAW RESPONSE for $uppercaseSymbol: $response")
                val json = JSONObject(response)
                val quote = json.optJSONObject("Global Quote")
                if (quote == null) throw IllegalArgumentException("Ticker $uppercaseSymbol non trovato su Alpha Vantage")
                val prezzoStr = quote.optString("05. price", "-1")
                val prezzo = prezzoStr.replace(",", ".").toDoubleOrNull()
                if (prezzo == null || prezzo < 0) throw IllegalArgumentException("Prezzo non disponibile per $uppercaseSymbol")
                println("DEBUG PARSED PREZZO for $uppercaseSymbol: $prezzo")
                prezzo
            }
        } finally {
            connection.disconnect()
        }
    }

    suspend fun searchSymbols(query: String): List<String> = withContext(Dispatchers.IO) {
        // Alpha Vantage non offre un search "free", per ora puoi restituire solo quello che scrive l'utente
        if (query.isBlank()) emptyList() else listOf(query.trim().uppercase())
    }
}
