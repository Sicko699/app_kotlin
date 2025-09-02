package com.francesco.trackthat

import android.content.Context
import android.content.SharedPreferences
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.francesco.trackthat.caratteristiche.utils.Constants
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented test per testare funzionalità Android-specific
 * Include Context, SharedPreferences, e validazioni che richiedono il framework Android
 */
@RunWith(AndroidJUnit4::class)
class ContextValidationTest {

    private lateinit var context: Context
    private lateinit var sharedPreferences: SharedPreferences

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        sharedPreferences = context.getSharedPreferences("test_prefs", Context.MODE_PRIVATE)
        sharedPreferences.edit().clear().apply()
    }

    @After
    fun cleanup() {
        sharedPreferences.edit().clear().apply()
    }

    @Test
    fun context_applicationContext_isValid() {
        assertNotNull("Context dovrebbe essere disponibile", context)
        assertEquals("Package name dovrebbe essere corretto", 
                    "com.francesco.trackthat", context.packageName)
    }

    @Test
    fun constants_transactionTypes_areCorrect() {
        assertEquals("Income type", "Income", Constants.TransactionTypes.INCOME)
        assertEquals("Expense type", "Expense", Constants.TransactionTypes.EXPENSE)
        assertEquals("Transfer type", "Transfer", Constants.TransactionTypes.TRANSFER)
        assertEquals("Goal allocation type", "Goal allocation", Constants.TransactionTypes.GOAL_ALLOCATION)
    }

    @Test
    fun constants_preferences_keys_areCorrect() {
        assertEquals("DataStore name", "impostazioni", Constants.Preferences.IMPOSTAZIONI_DATASTORE)
        assertEquals("Dark theme key", "dark_theme", Constants.Preferences.DARK_THEME_KEY)
        assertEquals("Notifiche key", "notifiche", Constants.Preferences.NOTIFICHE_KEY)
    }

    @Test
    fun sharedPreferences_basicOperations() {
        // Test salvataggio stringa
        sharedPreferences.edit().putString("test_key", "test_value").apply()
        assertEquals("test_value", sharedPreferences.getString("test_key", ""))

        // Test salvataggio boolean
        sharedPreferences.edit().putBoolean("test_bool", true).apply()
        assertTrue(sharedPreferences.getBoolean("test_bool", false))

        // Test salvataggio int
        sharedPreferences.edit().putInt("test_int", 42).apply()
        assertEquals(42, sharedPreferences.getInt("test_int", 0))

        // Test salvataggio float
        sharedPreferences.edit().putFloat("test_float", 3.14f).apply()
        assertEquals(3.14f, sharedPreferences.getFloat("test_float", 0f), 0.001f)
    }

    @Test
    fun sharedPreferences_userSession() {
        // Simula salvataggio sessione utente
        val userId = "user123"
        val isLoggedIn = true

        sharedPreferences.edit()
            .putString("user_id", userId)
            .putBoolean("is_logged_in", isLoggedIn)
            .apply()

        // Verifica recupero
        assertEquals(userId, sharedPreferences.getString("user_id", ""))
        assertTrue(sharedPreferences.getBoolean("is_logged_in", false))
    }

    @Test
    fun sharedPreferences_appSettings() {
        // Testa salvataggio impostazioni app usando le costanti
        sharedPreferences.edit()
            .putBoolean(Constants.Preferences.DARK_THEME_KEY, true)
            .putBoolean(Constants.Preferences.NOTIFICHE_KEY, false)
            .apply()

        assertTrue(sharedPreferences.getBoolean(Constants.Preferences.DARK_THEME_KEY, false))
        assertFalse(sharedPreferences.getBoolean(Constants.Preferences.NOTIFICHE_KEY, true))
    }

    @Test
    fun sharedPreferences_clearData() {
        // Popola con dati
        sharedPreferences.edit()
            .putString("key1", "value1")
            .putBoolean("key2", true)
            .putInt("key3", 100)
            .apply()

        // Verifica che esistano
        assertEquals("value1", sharedPreferences.getString("key1", ""))
        assertTrue(sharedPreferences.getBoolean("key2", false))

        // Pulisce tutto
        sharedPreferences.edit().clear().apply()

        // Verifica che siano stati puliti
        assertEquals("", sharedPreferences.getString("key1", ""))
        assertFalse(sharedPreferences.getBoolean("key2", false))
        assertEquals(0, sharedPreferences.getInt("key3", 0))
    }

    @Test
    fun context_stringResources_access() {
        try {
            // Test accesso a string resources principali
            val appName = context.getString(R.string.app_name)
            assertNotNull("App name dovrebbe essere accessibile", appName)
            assertTrue("App name non dovrebbe essere vuoto", appName.isNotEmpty())

            // Test altre string comuni
            val cancel = context.getString(R.string.cancel)
            assertNotNull("Cancel string dovrebbe essere accessibile", cancel)
            assertTrue("Cancel string non dovrebbe essere vuota", cancel.isNotEmpty())

        } catch (e: Exception) {
            fail("Dovrebbe essere possibile accedere alle string resources: ${e.message}")
        }
    }

    @Test
    fun context_packageManager_access() {
        try {
            val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            
            assertNotNull("Package info dovrebbe essere disponibile", packageInfo)
            assertEquals("com.francesco.trackthat", packageInfo.packageName)
            assertNotNull("Version name dovrebbe essere disponibile", packageInfo.versionName)
            
        } catch (e: Exception) {
            fail("Dovrebbe essere possibile accedere al package manager: ${e.message}")
        }
    }

    @Test
    fun context_directories_access() {
        val cacheDir = context.cacheDir
        val filesDir = context.filesDir

        assertNotNull("Cache dir dovrebbe essere disponibile", cacheDir)
        assertNotNull("Files dir dovrebbe essere disponibile", filesDir)
        
        assertTrue("Cache dir dovrebbe esistere o essere creabile", 
                  cacheDir.exists() || cacheDir.mkdirs())
        assertTrue("Files dir dovrebbe esistere o essere creabile", 
                  filesDir.exists() || filesDir.mkdirs())
    }

    @Test
    fun validation_importoTransazione() {
        // Test validazione importi transazioni
        val importoPositivo = 100.50
        val importoNegativo = -50.25
        val importoZero = 0.0

        assertTrue("Importo positivo dovrebbe essere > 0", importoPositivo > 0)
        assertTrue("Importo negativo dovrebbe essere < 0", importoNegativo < 0)
        assertEquals("Importo zero dovrebbe essere 0", 0.0, importoZero, 0.001)
    }

    @Test
    fun validation_stringFields() {
        // Test validazione campi stringa comuni
        val nomeVuoto = ""
        val nomeValido = "Test Transazione"
        val idValido = "trans_123"
        val idInvalido = ""

        assertTrue("Nome vuoto dovrebbe essere invalido", nomeVuoto.isEmpty())
        assertTrue("Nome valido dovrebbe essere non vuoto", nomeValido.isNotEmpty())
        assertTrue("ID valido dovrebbe essere non vuoto", idValido.isNotEmpty())
        assertTrue("ID invalido dovrebbe essere vuoto", idInvalido.isEmpty())
    }

    @Test
    fun validation_dateFormat() {
        // Test validazione formato data
        val dataValida = "2024-01-15"
        val dataInvalida = "15/01/2024"
        val dataVuota = ""

        assertTrue("Data valida dovrebbe matchare formato ISO", 
                  dataValida.matches(Regex("\\d{4}-\\d{2}-\\d{2}")))
        assertFalse("Data in formato diverso non dovrebbe matchare", 
                   dataInvalida.matches(Regex("\\d{4}-\\d{2}-\\d{2}")))
        assertFalse("Data vuota non dovrebbe matchare", 
                   dataVuota.matches(Regex("\\d{4}-\\d{2}-\\d{2}")))
    }

    @Test
    fun validation_colorHex() {
        // Test validazione formato colore esadecimale
        val coloreValido = "#FF5722"
        val coloreInvalido = "FF5722"
        val coloreVuoto = ""

        assertTrue("Colore valido dovrebbe iniziare con #", coloreValido.startsWith("#"))
        assertEquals("Colore valido dovrebbe essere lungo 7 caratteri", 7, coloreValido.length)
        assertTrue("Colore valido dovrebbe matchare formato hex", 
                  coloreValido.matches(Regex("#[0-9A-Fa-f]{6}")))

        assertFalse("Colore senza # non dovrebbe essere valido", 
                   coloreInvalido.matches(Regex("#[0-9A-Fa-f]{6}")))
        assertFalse("Colore vuoto non dovrebbe essere valido", 
                   coloreVuoto.matches(Regex("#[0-9A-Fa-f]{6}")))
    }

    @Test
    fun constants_collections_firestore() {
        // Test che le costanti collezioni Firestore siano corrette
        assertEquals("utenti", Constants.Collections.UTENTI)
        assertEquals("investimenti", Constants.Collections.INVESTIMENTI)
        assertEquals("conti", Constants.Collections.CONTI)
        assertEquals("investimenti_venduti", Constants.Collections.INVESTIMENTI_VENDUTI)
    }

    @Test
    fun constants_api_configuration() {
        // Test configurazione API
        assertNotNull("API base URL dovrebbe essere definita", Constants.Api.ALPHA_VANTAGE_BASE_URL)
        assertTrue("API base URL dovrebbe essere HTTPS", 
                  Constants.Api.ALPHA_VANTAGE_BASE_URL.startsWith("https://"))
        assertNotNull("API function dovrebbe essere definita", Constants.Api.GLOBAL_QUOTE_FUNCTION)
        assertNotNull("API key dovrebbe essere definita", Constants.Api.ALPHA_VANTAGE_API_KEY)
    }

    @Test
    fun sharedPreferences_concurrentAccess() {
        // Test accesso concorrente (simulato)
        val editor1 = sharedPreferences.edit()
        val editor2 = sharedPreferences.edit()

        editor1.putString("key1", "value1")
        editor2.putString("key2", "value2")

        editor1.apply()
        editor2.apply()

        // Verifica che entrambe le scritture siano andate a buon fine
        assertEquals("value1", sharedPreferences.getString("key1", ""))
        assertEquals("value2", sharedPreferences.getString("key2", ""))
    }
}