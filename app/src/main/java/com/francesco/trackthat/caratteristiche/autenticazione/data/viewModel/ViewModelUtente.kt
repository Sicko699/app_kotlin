package com.francesco.trackthat.caratteristiche.autenticazione.data.viewModel

import android.content.Context
import android.util.Log
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.francesco.trackthat.R
import com.francesco.trackthat.caratteristiche.data.model.ProfiloUtente
import com.francesco.trackthat.caratteristiche.autenticazione.data.repository.EmailAlreadyInUseException
import com.francesco.trackthat.caratteristiche.autenticazione.data.repository.RepositoryUtente
import com.google.firebase.auth.FirebaseUser
import com.francesco.trackthat.caratteristiche.data.model.Conto
import com.francesco.trackthat.caratteristiche.data.model.Categoria
import kotlinx.coroutines.launch

/**
 * ViewModel per la gestione dell'autenticazione e del profilo utente
 * @param repository Repository per le operazioni di autenticazione
 * @param context Context dell'applicazione per accedere alle stringhe di risorsa
 */
class ViewModelUtente(
    private val repository: RepositoryUtente,
    private val context: Context
) : ViewModel() {

    // Stati
    var utenteCorrente by mutableStateOf<FirebaseUser?>(null)
        private set

    var profiloUtente by mutableStateOf<ProfiloUtente?>(null)
        private set

    var loginRiuscito = mutableStateOf(false)
        private set

    var mostraOnboarding = mutableStateOf(false)
        private set

    var registrazioneRiuscita = mutableStateOf(false)
        private set

    var isLoading = mutableStateOf(false)
        private set

    var erroreLogin = mutableStateOf<String?>(null)
        private set

    var erroreRegistrazione = mutableStateOf<String?>(null)
        private set

    var erroreResetPassword = mutableStateOf<String?>(null)
        private set

    var erroreAggiornaProfilo = mutableStateOf<String?>(null)
        private set

    var erroreGenerico = mutableStateOf<String?>(null)
        private set

    /**
     * Esegue il login dell'utente con email e password
     * @param email L'indirizzo email dell'utente
     * @param password La password dell'utente
     */
    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            erroreLogin.value = context.getString(R.string.errore_credenziali)
            return
        }

        viewModelScope.launch {
            isLoading.value = true
            try {
                val user = repository.login(email, password)

                if (user != null) {
                    utenteCorrente = user
                    val first = repository.isFirstLogin(user.uid)
                    if (first) {
                        mostraOnboarding.value = true
                    } else {
                        loginRiuscito.value = true
                    }
                    caricaProfiloUtente()
                    erroreLogin.value = null
                } else {
                    erroreLogin.value = context.getString(R.string.errore_login_fallito)
                }
            } catch (e: Exception) {
                erroreLogin.value = context.getString(R.string.errore_login_fallito)
            } finally {
                isLoading.value = false
            }
        }
    }

    /**
     * Registra un nuovo utente con i dati forniti
     * @param nome Nome dell'utente
     * @param cognome Cognome dell'utente
     * @param dataNascita Data di nascita dell'utente nel formato stringa
     * @param email Indirizzo email per la registrazione
     * @param password Password per l'account (minimo 6 caratteri)
     */
    fun signUp(nome: String, cognome: String, dataNascita: String, email: String, password: String) {
        if (nome.isBlank() || cognome.isBlank() || dataNascita.isBlank() || email.isBlank() || password.length < 6) {
            erroreRegistrazione.value = context.getString(R.string.errore_campi_registrazione)
            return
        }

        viewModelScope.launch {
            isLoading.value = true
            try {
                val profilo = repository.signUp(nome, cognome, dataNascita, email, password)
                utenteCorrente = repository.getUtenteAttuale()
                profiloUtente = profilo
                registrazioneRiuscita.value = true
                erroreRegistrazione.value = null
            } catch (e: EmailAlreadyInUseException) {
                erroreRegistrazione.value = e.message
            } catch (e: Exception) {
                erroreRegistrazione.value = context.getString(R.string.errore_registrazione_fallita)
            } finally {
                isLoading.value = false
            }
        }
    }

    /**
     * Invia un'email per il reset della password
     * @param email L'indirizzo email per cui resettare la password
     */
    fun resetPassword(email: String) {
        if (email.isBlank()) {
            erroreResetPassword.value = context.getString(R.string.errore_email_vuota)
            return
        }

        viewModelScope.launch {
            try {
                repository.resetPassword(email)
                erroreResetPassword.value = null
            } catch (e: Exception) {
                erroreResetPassword.value = context.getString(R.string.errore_reset_password_fallito)
            }
        }
    }

    /**
     * Carica il profilo dell'utente corrente dal repository
     */
    fun caricaProfiloUtente() {
        viewModelScope.launch {
            try {
                val user = repository.getUtenteAttuale()
                utenteCorrente = user
                if (user != null) {
                    profiloUtente = repository.getUserProfile(user.uid)
                }
            } catch (e: Exception) {
                erroreGenerico.value = context.getString(R.string.errore_caricamento_profilo_utente)
            }
        }
    }

    /**
     * Aggiorna i dati del profilo utente
     * @param profilo Il nuovo profilo utente con i dati aggiornati
     */
    fun updateUserProfile(profilo: ProfiloUtente) {
        viewModelScope.launch {
            try {
                repository.updateUserProfile(profilo)
                profiloUtente = profilo
                erroreAggiornaProfilo.value = null
            } catch (e: Exception) {
                erroreAggiornaProfilo.value = context.getString(R.string.errore_aggiornamento_profilo)
            }
        }
    }


    /**
     * Elimina l'account dell'utente corrente
     */
    fun eliminaAccount() {
        viewModelScope.launch {
            try {
                utenteCorrente?.uid?.let {
                    val risultato = repository.eliminaAccount(it)
                    if (risultato == null) {
                        signOut()
                    } else {
                        erroreGenerico.value = risultato
                    }
                }
            } catch (e: Exception) {
                erroreGenerico.value = context.getString(R.string.errore_eliminazione_account)
            }
        }
    }

    /**
     * Aggiorna la password dell'utente corrente
     * @param nuovaPassword La nuova password da impostare
     */
    fun updatePassword(nuovaPassword: String) {
        viewModelScope.launch {
            try {
                val user = repository.getUtenteAttuale()
                user?.updatePassword(nuovaPassword)
                // Notifica riuscita: puoi aggiungere uno stato o Toast
            } catch (e: Exception) {
                erroreAggiornaProfilo.value = context.getString(R.string.errore_aggiornamento_profilo)
            }
        }
    }

    /**
     * Effettua il logout dell'utente e resetta tutti gli stati
     */
    fun signOut() {
        repository.signOut()
        utenteCorrente = null
        profiloUtente = null
        loginRiuscito.value = false
    }

    /**
     * Resetta tutti gli stati di errore e i flag di successo
     */
    fun resetStati() {
        erroreLogin.value = null
        erroreRegistrazione.value = null
        erroreResetPassword.value = null
        erroreAggiornaProfilo.value = null
        erroreGenerico.value = null
        loginRiuscito.value = false
        mostraOnboarding.value = false
        registrazioneRiuscita.value = false
    }
}
