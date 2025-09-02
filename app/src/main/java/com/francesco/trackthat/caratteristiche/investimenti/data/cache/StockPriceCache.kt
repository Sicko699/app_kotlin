package com.francesco.trackthat.caratteristiche.investimenti.data.cache

import android.content.Context
import com.francesco.trackthat.caratteristiche.investimenti.data.api.StockApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Cache semplice per i prezzi delle azioni utilizzando un file JSON locale.
 */
object StockPriceCache {
    private const val FILE_NAME = "prices.json"
    private val mutex = Mutex()

    /**
     * Restituisce il prezzo attuale per [ticker]. Se il prezzo di oggi è in cache
     * viene restituito, altrimenti viene chiamata l'API e la cache viene aggiornata.
     */
    suspend fun getCurrentPrice(
        context: Context,
        ticker: String,
        api: StockApiService
    ): Double = withContext(Dispatchers.IO) {
        mutex.withLock {
            val file = File(context.filesDir, FILE_NAME)
            val data = if (file.exists()) {
                runCatching { JSONObject(file.readText()) }.getOrElse { JSONObject() }
            } else {
                JSONObject()
            }

            val key = ticker.trim().uppercase(Locale.ROOT)
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val cached = data.optJSONObject(key)
            if (cached != null && cached.optString("date") == today) {
                cached.optDouble("price")
            } else {
                val price = api.getCurrentPrice(key)
                val entry = JSONObject().apply {
                    put("price", price)
                    put("date", today)
                }
                data.put(key, entry)
                runCatching { file.writeText(data.toString()) }
                price
            }
        }
    }
}
