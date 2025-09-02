package com.francesco.trackthat.caratteristiche.investimenti.data.repository

import android.content.Context
import com.francesco.trackthat.caratteristiche.data.model.Investimento
import com.francesco.trackthat.caratteristiche.data.repository.BaseUnifiedRepository
import com.francesco.trackthat.caratteristiche.investimenti.data.api.StockApiService
import com.francesco.trackthat.caratteristiche.investimenti.data.cache.StockPriceCache
import com.francesco.trackthat.caratteristiche.investimenti.data.datasource.InvestimentiLocalDataSource
import com.francesco.trackthat.caratteristiche.investimenti.data.datasource.InvestimentiRemoteDataSource
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Repository unificato per gli investimenti - VERSIONE TEMPORANEA SEMPLIFICATA
 * Implementa offline-first architecture per portfolio investimenti
 * 
 * NOTA: Questa è una versione semplificata per permettere la compilazione
 * durante la migrazione. Alcune funzionalità avanzate sono implementate come mock.
 */
class InvestimentiRepositoryUnified(
    override val localDataSource: InvestimentiLocalDataSource,
    override val remoteDataSource: InvestimentiRemoteDataSource,
    private val stockApiService: StockApiService,
    context: Context
) : BaseUnifiedRepository<Investimento, InvestimentiLocalDataSource, InvestimentiRemoteDataSource>(
    localDataSource,
    remoteDataSource,
    context
) {
    
    /**
     * Flow reattivo degli investimenti per UI che si aggiorna automaticamente
     */
    override fun getLocalFlow(userId: String): Flow<List<Investimento>> {
        return localDataSource.getInvestimentiFlow(userId)
    }
    
    /**
     * Ottiene gli investimenti dalla cache locale
     */
    override suspend fun getLocal(userId: String): List<Investimento> {
        return localDataSource.getInvestimenti(userId)
    }
    
    /**
     * Carica gli investimenti da Firebase
     */
    override suspend fun getRemote(userId: String): List<Investimento> {
        return remoteDataSource.getInvestimenti(userId)
    }
    
    /**
     * Inserisce un investimento nella cache locale
     */
    override suspend fun insertLocal(item: Investimento): String {
        return localDataSource.insertInvestimento(item)
    }
    
    /**
     * Aggiorna un investimento nella cache locale
     */
    override suspend fun updateLocal(item: Investimento) {
        localDataSource.updateInvestimento(item)
    }
    
    /**
     * Elimina un investimento dalla cache locale
     */
    override suspend fun deleteLocal(itemId: String) {
        localDataSource.deleteInvestimento(itemId)
    }
    
    /**
     * Marca un investimento come sincronizzato
     */
    override suspend fun markAsSyncedLocal(itemId: String) {
        localDataSource.markAsSynced(itemId)
    }
    
    /**
     * Ottiene gli investimenti non sincronizzati
     */
    override suspend fun getUnsyncedLocal(userId: String): List<Investimento> {
        return localDataSource.getUnsyncedInvestimenti(userId)
    }
    
    /**
     * Verifica se ci sono investimenti da sincronizzare
     */
    override suspend fun hasPendingSyncLocal(userId: String): Boolean {
        return localDataSource.hasPendingSync(userId)
    }
    
    /**
     * Salva tutti gli investimenti nella cache locale
     */
    override suspend fun insertAllLocal(items: List<Investimento>) {
        localDataSource.insertAllInvestimenti(items)
    }
    
    /**
     * Inserisce un investimento su Firebase
     */
    override suspend fun insertRemote(userId: String, item: Investimento) {
        remoteDataSource.insertInvestimento(userId, item)
    }
    
    /**
     * Aggiorna un investimento su Firebase
     */
    override suspend fun updateRemote(userId: String, item: Investimento) {
        remoteDataSource.updateInvestimento(userId, item)
    }
    
    /**
     * Elimina un investimento da Firebase
     */
    override suspend fun deleteRemote(userId: String, itemId: String) {
        val investimento = getLocal(userId).find { it.id == itemId }
        investimento?.let {
            remoteDataSource.deleteInvestimento(userId, it)
        }
    }
    
    /**
     * Aggiorna l'ID di un investimento
     */
    override fun updateItemId(item: Investimento, id: String): Investimento {
        return item.copy(id = id)
    }
    
    /**
     * Ottiene l'ID di un investimento
     */
    override fun getItemId(item: Investimento): String {
        return item.id
    }
    
    // === METODI SPECIFICI PER INVESTIMENTI (TEMPORANEI MOCK) ===
    
    /**
     * Calcola i profitti/perdite per tutti gli investimenti dell'utente
     * @param userId ID dell'utente
     * @return Mappa con ID investimento -> profitto/perdita in euro
     */
    suspend fun calcolaProfitti(userId: String): Map<String, Double> {
        val investimenti = getData(userId)
        val profittiMap = mutableMapOf<String, Double>()
        
        for (investimento in investimenti) {
            try {
                val prezzoAttuale = StockPriceCache.getCurrentPrice(
                    context = context,
                    ticker = investimento.nome,
                    api = stockApiService
                )
                
                // Formula: (prezzo_attuale * quantità) - importo_investito
                val valoreAttuale = prezzoAttuale * investimento.quantita
                val profitto = valoreAttuale - investimento.importoInvestito
                
                profittiMap[investimento.id] = profitto
                
                android.util.Log.d("InvestimentiProfitti", 
                    "Investimento: ${investimento.nome} | " +
                    "Prezzo attuale: €$prezzoAttuale | " +
                    "Quantità: ${investimento.quantita} | " +
                    "Investito: €${investimento.importoInvestito} | " +
                    "Valore attuale: €$valoreAttuale | " +
                    "Profitto: €$profitto"
                )
                
            } catch (e: Exception) {
                // Se non riusciamo a ottenere il prezzo, profitto = 0
                profittiMap[investimento.id] = 0.0
                android.util.Log.w("InvestimentiProfitti", 
                    "Errore nel calcolare profitto per ${investimento.nome}: ${e.message}"
                )
            }
        }
        
        return profittiMap
    }
    
    /**
     * TEMPORANEO: Vendi investimento semplificato
     */
    suspend fun vendiInvestimento(
        userId: String,
        investimentoId: String,
        prezzoVendita: Double? = null,
        dataVendita: String = LocalDate.now().toString()
    ) {
        eliminaItem(userId, investimentoId)
    }
    
    /**
     * TEMPORANEO: Suggerimenti ticker mock
     */
    suspend fun getSuggerimentiTicker(query: String): List<String> {
        return if (query.isNotEmpty()) {
            listOf("AAPL", "GOOGL", "MSFT", "TSLA").filter { 
                it.contains(query.uppercase()) 
            }
        } else emptyList()
    }
    
    /**
     * Ottiene il prezzo attuale di un ticker tramite API
     * @param ticker Simbolo dell'investimento (es. AAPL, GOOGL)
     * @return Prezzo attuale in USD, null se offline o errore
     */
    suspend fun getPrezzoAttuale(ticker: String): Double? {
        return if (isOnline()) {
            try {
                StockPriceCache.getCurrentPrice(
                    context = context,
                    ticker = ticker,
                    api = stockApiService
                )
            } catch (e: Exception) {
                android.util.Log.w("InvestimentiPrezzo", "Errore nel recuperare prezzo per $ticker: ${e.message}")
                null
            }
        } else {
            android.util.Log.d("InvestimentiPrezzo", "Offline - nessun prezzo disponibile per $ticker")
            null
        }
    }
    
    /**
     * TEMPORANEO: Investimenti venduti mock
     */
    suspend fun getInvestimentiVenduti(userId: String): List<Investimento> {
        return if (isOnline()) {
            try {
                remoteDataSource.getInvestimentiVenduti(userId)
            } catch (e: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }
    }
}