package com.francesco.trackthat.caratteristiche.investimenti.data.datasource

import com.francesco.trackthat.caratteristiche.data.model.Investimento
import com.francesco.trackthat.caratteristiche.utils.Constants
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.time.LocalDate

/**
 * DataSource remoto per gli investimenti che accede ai dati di Firebase Firestore
 * Gestisce le operazioni CRUD remote per sincronizzazione quando online
 */
class InvestimentiRemoteDataSource(
    private val firestore: FirebaseFirestore
) {
    
    /**
     * Recupera tutti gli investimenti dell'utente da Firebase Firestore
     * @param userId ID dell'utente di cui recuperare gli investimenti
     * @return Lista degli investimenti dell'utente
     * @throws Exception se ci sono errori di rete o Firebase
     */
    suspend fun getInvestimenti(userId: String): List<Investimento> {
        try {
            val snapshot = firestore
                .collection(Constants.Collections.UTENTI)
                .document(userId)
                .collection(Constants.Collections.INVESTIMENTI)
                .get()
                .await()

            val investimenti = snapshot.documents.mapNotNull { document ->
                document.toObject(Investimento::class.java)?.copy(id = document.id, profileId = userId)
            }
            
            android.util.Log.d("InvestimentiRemote", "Trovati ${investimenti.size} investimenti per userId: $userId")
            investimenti.forEach { inv ->
                android.util.Log.d("InvestimentiRemote", "Investimento: ${inv.nome}, ID: ${inv.id}, ProfileId: ${inv.profileId}")
            }
            
            return investimenti
        } catch (e: Exception) {
            android.util.Log.e("InvestimentiRemote", "Errore nel recupero investimenti: ${e.message}", e)
            throw e
        }
    }
    
    /**
     * Aggiunge un nuovo investimento su Firebase Firestore e aggiorna il saldo del conto
     * @param userId ID dell'utente proprietario dell'investimento
     * @param investimento Investimento da aggiungere
     * @throws Exception se ci sono errori di rete o Firebase
     */
    suspend fun insertInvestimento(userId: String, investimento: Investimento) {
        val batch = firestore.batch()
        
        // 1. Aggiungi l'investimento
        val investimentoRef = firestore
            .collection(Constants.Collections.UTENTI)
            .document(userId)
            .collection(Constants.Collections.INVESTIMENTI)
            .document(investimento.id)
            
        batch.set(investimentoRef, investimento)
        
        // 2. Aggiorna il saldo del conto (sottrai l'importo investito)
        val contoRef = firestore
            .collection(Constants.Collections.UTENTI)
            .document(userId)
            .collection(Constants.Collections.CONTI)
            .document(investimento.contoId)
            
        batch.update(contoRef, "saldo", FieldValue.increment(-investimento.importoInvestito))
        
        // 3. Esegui la transazione batch
        batch.commit().await()
    }
    
    /**
     * Aggiorna un investimento esistente su Firebase Firestore
     * @param userId ID dell'utente proprietario dell'investimento
     * @param investimento Investimento da aggiornare
     * @throws Exception se ci sono errori di rete o Firebase
     */
    suspend fun updateInvestimento(userId: String, investimento: Investimento) {
        firestore
            .collection(Constants.Collections.UTENTI)
            .document(userId)
            .collection(Constants.Collections.INVESTIMENTI)
            .document(investimento.id)
            .set(investimento)
            .await()
    }
    
    /**
     * Elimina un investimento da Firebase Firestore e ripristina il saldo del conto
     * @param userId ID dell'utente proprietario dell'investimento
     * @param investimento Investimento da eliminare
     * @throws Exception se ci sono errori di rete o Firebase
     */
    suspend fun deleteInvestimento(userId: String, investimento: Investimento) {
        val batch = firestore.batch()
        
        // 1. Elimina l'investimento
        val investimentoRef = firestore
            .collection(Constants.Collections.UTENTI)
            .document(userId)
            .collection(Constants.Collections.INVESTIMENTI)
            .document(investimento.id)
            
        batch.delete(investimentoRef)
        
        // 2. Ripristina il saldo del conto (aggiungi l'importo investito)
        val contoRef = firestore
            .collection(Constants.Collections.UTENTI)
            .document(userId)
            .collection(Constants.Collections.CONTI)
            .document(investimento.contoId)
            
        batch.update(contoRef, "saldo", FieldValue.increment(investimento.importoInvestito))
        
        // 3. Esegui la transazione batch
        batch.commit().await()
    }
    
    /**
     * Vende un investimento aggiungendolo alla collezione investimenti_venduti
     * e rimuovendolo da quella degli investimenti attivi
     * @param userId ID dell'utente proprietario dell'investimento
     * @param investimento Investimento da vendere
     * @param prezzoVendita Prezzo di vendita per azione
     * @param dataVendita Data della vendita
     * @throws Exception se ci sono errori di rete o Firebase
     */
    suspend fun vendiInvestimento(
        userId: String, 
        investimento: Investimento, 
        prezzoVendita: Double, 
        dataVendita: String = LocalDate.now().toString()
    ) {
        val batch = firestore.batch()
        
        // 1. Sposta l'investimento nella collezione venduti
        val investimentoVendutoRef = firestore
            .collection(Constants.Collections.UTENTI)
            .document(userId)
            .collection(Constants.Collections.INVESTIMENTI_VENDUTI)
            .document(investimento.id)
            
        val investimentoVenduto = investimento.copy(
            // TODO: Aggiungere prezzoVenditaPerAzione e dataVendita al modello Investimento
            nome = investimento.nome + " (VENDUTO)"
        )
        
        batch.set(investimentoVendutoRef, investimentoVenduto)
        
        // 2. Elimina dalla collezione investimenti attivi
        val investimentoAttivoRef = firestore
            .collection(Constants.Collections.UTENTI)
            .document(userId)
            .collection(Constants.Collections.INVESTIMENTI)
            .document(investimento.id)
            
        batch.delete(investimentoAttivoRef)
        
        // 3. Aggiorna il saldo del conto con l'importo della vendita
        val contoRef = firestore
            .collection(Constants.Collections.UTENTI)
            .document(userId)
            .collection(Constants.Collections.CONTI)
            .document(investimento.contoId)
            
        val importoVendita = investimento.quantita * prezzoVendita
        batch.update(contoRef, "saldo", FieldValue.increment(importoVendita))
        
        // 4. Esegui la transazione batch
        batch.commit().await()
    }
    
    /**
     * Recupera gli investimenti venduti dell'utente
     * @param userId ID dell'utente
     * @return Lista degli investimenti venduti
     * @throws Exception se ci sono errori di rete o Firebase
     */
    suspend fun getInvestimentiVenduti(userId: String): List<Investimento> {
        val snapshot = firestore
            .collection(Constants.Collections.UTENTI)
            .document(userId)
            .collection(Constants.Collections.INVESTIMENTI_VENDUTI)
            .get()
            .await()

        return snapshot.documents.mapNotNull { document ->
            document.toObject(Investimento::class.java)?.copy(id = document.id)
        }
    }
}