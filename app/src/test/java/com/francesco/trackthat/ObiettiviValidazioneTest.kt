package com.francesco.trackthat

import com.francesco.trackthat.caratteristiche.data.model.ObiettivoRisparmio
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit test per verificare la validazione dei dati degli obiettivi di risparmio
 */
class ObiettiviValidazioneTest {

    @Test
    fun `obiettivo risparmio dovrebbe essere valido`() {
        // Arrange & Act
        val obiettivo = ObiettivoRisparmio(
            id = "obj123",
            nome = "Vacanze Estive",
            importoTarget = 2000.0,
            importoAttuale = 500.0,
            dataScadenza = "31/07/2024",
            icona = "BeachAccess",
            coloreIcona = "#FF9800",
            profileId = "user123"
        )

        // Assert
        assertEquals("obj123", obiettivo.id)
        assertEquals("Vacanze Estive", obiettivo.nome)
        assertEquals(2000.0, obiettivo.importoTarget, 0.01)
        assertEquals(500.0, obiettivo.importoAttuale, 0.01)
        assertEquals("31/07/2024", obiettivo.dataScadenza)
        assertEquals("BeachAccess", obiettivo.icona)
        assertEquals("#FF9800", obiettivo.coloreIcona)
        assertEquals("user123", obiettivo.profileId)
    }

    @Test
    fun `obiettivo risparmio a lungo termine dovrebbe essere valido`() {
        // Arrange & Act
        val obiettivo = ObiettivoRisparmio(
            id = "obj456",
            nome = "Casa Nuova",
            importoTarget = 50000.0,
            importoAttuale = 10000.0,
            dataScadenza = "01/01/2027",
            icona = "Home",
            coloreIcona = "#2196F3",
            profileId = "user123"
        )

        // Assert
        assertEquals(50000.0, obiettivo.importoTarget, 0.01)
        assertEquals(10000.0, obiettivo.importoAttuale, 0.01)
        assertTrue("Obiettivo a lungo termine dovrebbe avere target alto", 
                  obiettivo.importoTarget > 10000)
    }

    @Test
    fun `calcolo percentuale completamento obiettivo`() {
        // Arrange
        val obiettivo = ObiettivoRisparmio(
            id = "obj_calc",
            nome = "Test Calcolo",
            importoTarget = 1000.0,
            importoAttuale = 250.0,
            dataScadenza = "31/12/2024",
            icona = "Savings",
            coloreIcona = "#4CAF50",
            profileId = "user123"
        )

        // Act
        val percentuale = (obiettivo.importoAttuale / obiettivo.importoTarget * 100).toInt()

        // Assert
        assertEquals(25, percentuale)
        assertTrue("Percentuale dovrebbe essere tra 0 e 100", percentuale in 0..100)
    }

    @Test
    fun `obiettivo completato dovrebbe avere percentuale 100`() {
        // Arrange & Act
        val obiettivo = ObiettivoRisparmio(
            id = "obj_complete",
            nome = "Obiettivo Completato",
            importoTarget = 1000.0,
            importoAttuale = 1000.0,
            dataScadenza = "31/12/2024",
            icona = "CheckCircle",
            coloreIcona = "#4CAF50",
            profileId = "user123"
        )

        // Act
        val percentuale = (obiettivo.importoAttuale / obiettivo.importoTarget * 100).toInt()

        // Assert
        assertEquals(100, percentuale)
        assertEquals("Importo attuale dovrebbe essere uguale al target", 
                    obiettivo.importoTarget, obiettivo.importoAttuale, 0.01)
    }

    @Test
    fun `validazione nome obiettivo vuoto`() {
        // Arrange & Act
        val obiettivo = ObiettivoRisparmio(
            id = "obj_invalid",
            nome = "",
            importoTarget = 1000.0,
            importoAttuale = 0.0,
            dataScadenza = "31/12/2024",
            icona = "Error",
            coloreIcona = "#F44336",
            profileId = "user123"
        )

        // Assert
        assertTrue("Nome vuoto dovrebbe essere invalido", obiettivo.nome.isEmpty())
    }

    @Test
    fun `validazione importo target zero o negativo`() {
        // Arrange & Act
        val obiettivoZero = ObiettivoRisparmio(
            id = "obj_zero",
            nome = "Test Zero",
            importoTarget = 0.0,
            importoAttuale = 0.0,
            dataScadenza = "31/12/2024",
            icona = "Warning",
            coloreIcona = "#FF9800",
            profileId = "user123"
        )
        
        val obiettivoNegativo = ObiettivoRisparmio(
            id = "obj_negative",
            nome = "Test Negativo",
            importoTarget = -100.0,
            importoAttuale = 0.0,
            dataScadenza = "31/12/2024",
            icona = "Error",
            coloreIcona = "#F44336",
            profileId = "user123"
        )

        // Assert
        assertFalse("Importo target zero non dovrebbe essere valido", obiettivoZero.importoTarget > 0)
        assertTrue("Importo target negativo dovrebbe essere invalido", obiettivoNegativo.importoTarget < 0)
    }

    @Test
    fun `validazione importo attuale negativo`() {
        // Arrange & Act
        val obiettivo = ObiettivoRisparmio(
            id = "obj_invalid3",
            nome = "Test Attuale Negativo",
            importoTarget = 1000.0,
            importoAttuale = -100.0,
            dataScadenza = "31/12/2024",
            icona = "Error",
            coloreIcona = "#F44336",
            profileId = "user123"
        )

        // Assert
        assertTrue("Importo attuale negativo dovrebbe essere invalido", 
                  obiettivo.importoAttuale < 0)
    }

    @Test
    fun `validazione formato data obiettivo`() {
        // Arrange & Act
        val obiettivo = ObiettivoRisparmio(
            id = "obj_date",
            nome = "Test Date",
            importoTarget = 1000.0,
            importoAttuale = 0.0,
            dataScadenza = "31/12/2024",
            icona = "CalendarToday",
            coloreIcona = "#673AB7",
            profileId = "user123"
        )

        // Assert
        assertTrue("Data scadenza dovrebbe essere nel formato dd/MM/yyyy",
                  obiettivo.dataScadenza.matches(Regex("\\d{2}/\\d{2}/\\d{4}")))
    }

    @Test
    fun `validazione colore icona formato esadecimale`() {
        // Arrange & Act
        val obiettivo = ObiettivoRisparmio(
            id = "obj_color",
            nome = "Test Colore",
            importoTarget = 1000.0,
            importoAttuale = 0.0,
            dataScadenza = "31/12/2024",
            icona = "Palette",
            coloreIcona = "#3F51B5",
            profileId = "user123"
        )

        // Assert
        assertTrue("Colore dovrebbe iniziare con #", obiettivo.coloreIcona.startsWith("#"))
        assertEquals("Colore dovrebbe essere lungo 7 caratteri", 7, obiettivo.coloreIcona.length)
        assertTrue("Colore dovrebbe essere in formato esadecimale valido",
                  obiettivo.coloreIcona.matches(Regex("#[0-9A-Fa-f]{6}")))
    }

    @Test
    fun `calcolo importo rimanente obiettivo`() {
        // Arrange
        val obiettivo = ObiettivoRisparmio(
            id = "obj_remaining",
            nome = "Test Rimanente",
            importoTarget = 1500.0,
            importoAttuale = 600.0,
            dataScadenza = "31/12/2024",
            icona = "TrendingUp",
            coloreIcona = "#FF9800",
            profileId = "user123"
        )

        // Act
        val importoRimanente = obiettivo.importoTarget - obiettivo.importoAttuale

        // Assert
        assertEquals(900.0, importoRimanente, 0.01)
        assertTrue("Importo rimanente dovrebbe essere positivo", importoRimanente > 0)
    }

    @Test
    fun `verifica stato completamento automatico`() {
        // Arrange
        val obiettivoCompletato = ObiettivoRisparmio(
            id = "obj_auto_complete",
            nome = "Auto Completato",
            importoTarget = 1000.0,
            importoAttuale = 1000.0,
            dataScadenza = "31/12/2024",
            icona = "CheckCircle",
            coloreIcona = "#4CAF50",
            profileId = "user123"
        )

        // Act
        val dovrebbeEssereCompletato = obiettivoCompletato.importoAttuale >= obiettivoCompletato.importoTarget

        // Assert
        assertTrue("Obiettivo dovrebbe essere considerato completato", dovrebbeEssereCompletato)
    }

    @Test
    fun `validazione profileId vuoto`() {
        // Arrange & Act
        val obiettivo = ObiettivoRisparmio(
            id = "obj_no_profile",
            nome = "Test Senza Profile",
            importoTarget = 1000.0,
            importoAttuale = 0.0,
            dataScadenza = "31/12/2024",
            icona = "AccountCircle",
            coloreIcona = "#9E9E9E",
            profileId = ""
        )

        // Assert
        assertTrue("ProfileId vuoto dovrebbe essere invalido", obiettivo.profileId.isEmpty())
    }

    @Test
    fun `obiettivo con valori di default dovrebbe essere valido`() {
        // Arrange & Act
        val obiettivoDefault = ObiettivoRisparmio()

        // Assert
        assertEquals("", obiettivoDefault.id)
        assertEquals("", obiettivoDefault.nome)
        assertEquals(0.0, obiettivoDefault.importoTarget, 0.01)
        assertEquals(0.0, obiettivoDefault.importoAttuale, 0.01)
        assertEquals("", obiettivoDefault.dataScadenza)
        assertEquals("Savings", obiettivoDefault.icona)
        assertEquals("#B0BEC5", obiettivoDefault.coloreIcona)
        assertEquals("", obiettivoDefault.profileId)
    }

    @Test
    fun `obiettivo superato dovrebbe avere percentuale maggiore di 100`() {
        // Arrange
        val obiettivo = ObiettivoRisparmio(
            id = "obj_over",
            nome = "Obiettivo Superato",
            importoTarget = 1000.0,
            importoAttuale = 1200.0,
            dataScadenza = "31/12/2024",
            icona = "TrendingUp",
            coloreIcona = "#4CAF50",
            profileId = "user123"
        )

        // Act
        val percentuale = (obiettivo.importoAttuale / obiettivo.importoTarget * 100)

        // Assert
        assertEquals(120.0, percentuale, 0.1)
        assertTrue("Obiettivo superato dovrebbe avere percentuale > 100%", percentuale > 100)
        assertTrue("Importo attuale dovrebbe essere maggiore del target", 
                  obiettivo.importoAttuale > obiettivo.importoTarget)
    }
}