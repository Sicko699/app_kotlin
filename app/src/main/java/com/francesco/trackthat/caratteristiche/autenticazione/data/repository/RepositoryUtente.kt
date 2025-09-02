package com.francesco.trackthat.caratteristiche.autenticazione.data.repository

import android.content.Context
import android.util.Log
import com.francesco.trackthat.R
import com.francesco.trackthat.caratteristiche.data.model.ProfiloUtente
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Repository per la gestione dell'autenticazione e del profilo utente
 * @param contesto Context dell'applicazione per accedere alle risorse stringa
 */
class RepositoryUtente(private val contesto: Context) {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    /**
     * Esegue il login dell'utente con Firebase Authentication
     * @param email L'indirizzo email dell'utente
     * @param password La password dell'utente
     * @return FirebaseUser se il login è riuscito, null altrimenti
     */
    suspend fun login(email: String, password: String): FirebaseUser? {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            result.user
        } catch (e: Exception) {
            throw e
        }
    }

    /**
     * Registra un nuovo utente e crea il suo profilo
     * @param nome Nome dell'utente
     * @param cognome Cognome dell'utente
     * @param dataDiNascita Data di nascita dell'utente
     * @param email Indirizzo email per la registrazione
     * @param password Password per l'account
     * @return ProfiloUtente creato
     * @throws EmailAlreadyInUseException se l'email è già registrata
     */
    suspend fun signUp(
        nome: String,
        cognome: String,
        dataDiNascita: String,
        email: String,
        password: String
    ): ProfiloUtente {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val utente = result.user ?: throw Exception("Utente nullo dopo registrazione")

            val profiloUtente = ProfiloUtente(utente.uid, nome, cognome, dataDiNascita, email)
            firestore.collection("utenti").document(utente.uid).set(profiloUtente).await()
            profiloUtente
        } catch (e: FirebaseAuthUserCollisionException) {
            throw EmailAlreadyInUseException(contesto)
        } catch (e: Exception) {
            throw e
        }
    }

    /**
     * Invia un'email per il reset della password
     * @param email L'indirizzo email per cui resettare la password
     */
    suspend fun resetPassword(email: String) {
        auth.useAppLanguage()
        try {
            auth.sendPasswordResetEmail(email).await()
        } catch (e: Exception) {
            throw e
        }
    }

    /**
     * Controlla se è il primo accesso dell'utente
     * @param userId ID dell'utente da verificare
     * @return true se è il primo accesso, false altrimenti
     */
    suspend fun isFirstLogin(userId: String): Boolean {
        val documento = firestore.collection("utenti").document(userId).get().await()
        val profiloUtente = documento.toObject(ProfiloUtente::class.java)
        return profiloUtente?.primoAccesso ?: true
    }


    /**
     * Ottiene l'utente attualmente autenticato
     * @return FirebaseUser se presente, null altrimenti
     */
    fun getUtenteAttuale(): FirebaseUser? {
        return auth.currentUser
    }

    /**
     * Ottiene l'ID dell'utente attualmente autenticato
     * @return ID utente se presente, null altrimenti
     */
    fun getUtenteAttualeID(): String? {
        return getUtenteAttuale()?.uid
    }

    // Rimossi i metodi di verifica email (non più necessari)

    /**
     * Carica il profilo utente dal database Firestore
     * @param userId ID dell'utente di cui caricare il profilo
     * @return ProfiloUtente se trovato, null altrimenti
     */
    suspend fun getUserProfile(userId: String): ProfiloUtente? {
        val document = firestore.collection("utenti").document(userId).get().await()
        return document.toObject(ProfiloUtente::class.java)
    }

    /**
     * Aggiorna il profilo utente nel database Firestore
     * @param profiloUtente Il profilo utente aggiornato da salvare
     */
    suspend fun updateUserProfile(profiloUtente: ProfiloUtente) {
        firestore.collection("utenti").document(profiloUtente.id).set(profiloUtente).await()
    }


    /**
     * Ottiene la lista di tutti gli ID utenti registrati
     * @return Lista degli ID utenti
     */
    suspend fun getAllUtenti(): List<String> {
        return try {
            val querySnapshot = firestore.collection("utenti").get().await()
            querySnapshot.documents.map { it.id }
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Elimina completamente l'account utente e tutti i dati associati
     * @param userId ID dell'utente da eliminare
     * @return null se l'eliminazione è riuscita, messaggio di errore altrimenti
     */
    suspend fun eliminaAccount(userId: String): String? {
        return try {
            // Elimina profilo Firestore
            firestore.collection("utenti").document(userId).delete().await()

            // Rimuovi da tutte le task in cui era presente
            val taskQuery = firestore.collection("Todo")
                .whereArrayContains("utenti", userId)
                .get().await()

            for (taskDoc in taskQuery.documents) {
                val utentiAggiornati = (taskDoc.get("utenti") as? List<*>)?.filter { it != userId } ?: emptyList()

                if (utentiAggiornati.isEmpty()) {
                    firestore.collection("Todo").document(taskDoc.id).delete().await()
                    Log.d("Firestore", "Task ${taskDoc.id} eliminata perché senza partecipanti")
                } else {
                    firestore.collection("Todo").document(taskDoc.id)
                        .update("utenti", utentiAggiornati).await()
                    Log.d("Firestore", "Task ${taskDoc.id} aggiornata con nuovi partecipanti")
                }
            }

            // Elimina l’utente da Firebase Auth
            val utente = auth.currentUser
            if (utente != null && utente.uid == userId) {
                utente.delete().await()
                null
            } else {
                contesto.getString(R.string.errore_id_utente)
            }

        } catch (e: Exception) {
            Log.e("Firestore", "Errore eliminazione account: ${e.message}")
            contesto.getString(R.string.errore_generico)
        }
    }

    /**
     * Effettua il logout dell'utente corrente
     */
    fun signOut() {
        auth.signOut()
    }
}

/**
 * Eccezione lanciata quando si tenta di registrare un utente con un'email già in uso
 * @param contesto Context dell'applicazione per accedere alle stringhe localizzate
 */
class EmailAlreadyInUseException(contesto: Context) :
    Exception(contesto.getString(R.string.errore_email_in_uso))