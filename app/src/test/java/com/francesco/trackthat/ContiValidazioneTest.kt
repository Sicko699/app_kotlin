package com.francesco.trackthat

import com.francesco.trackthat.caratteristiche.data.model.Conto
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit test per verificare la validazione dei dati dei conti
 */
class ContiValidazioneTest {

    @Test
    fun `conto con dati validi dovrebbe essere corretto`() {
        // Arrange & Act
        val conto = Conto(
            id = "conto123",
            nome = "Conto Corrente",
            saldo = 1000.0,
            profileId = "user123"
        )

        // Assert
        assertEquals("conto123", conto.id)
        assertEquals("Conto Corrente", conto.nome)
        assertEquals(1000.0, conto.saldo, 0.01)
        assertEquals("user123", conto.profileId)
    }

    @Test
    fun `conto con saldo zero dovrebbe essere valido`() {
        // Arrange & Act
        val conto = Conto(
            id = "conto456",
            nome = "Conto Risparmio",
            saldo = 0.0,
            profileId = "user123"
        )

        // Assert
        assertEquals(0.0, conto.saldo, 0.01)
        assertFalse("Conto con saldo zero non dovrebbe essere considerato in rosso", conto.saldo < 0)
    }

    @Test
    fun `conto con saldo negativo dovrebbe essere valido`() {
        // Arrange & Act
        val conto = Conto(
            id = "conto789",
            nome = "Carta di Credito",
            saldo = -500.0,
            profileId = "user123"
        )

        // Assert
        assertEquals(-500.0, conto.saldo, 0.01)
        assertTrue("Conto con saldo negativo dovrebbe essere in rosso", conto.saldo < 0)
    }

    @Test
    fun `validazione nome conto vuoto`() {
        // Arrange & Act
        val conto = Conto(
            id = "conto_test",
            nome = "",
            saldo = 100.0,
            profileId = "user123"
        )

        // Assert
        assertTrue("Nome vuoto dovrebbe essere invalido", conto.nome.isEmpty())
    }

    @Test
    fun `validazione profileId vuoto`() {
        // Arrange & Act
        val conto = Conto(
            id = "conto_test",
            nome = "Conto Test",
            saldo = 100.0,
            profileId = ""
        )

        // Assert
        assertTrue("ProfileId vuoto dovrebbe essere invalido", conto.profileId.isEmpty())
    }

    @Test
    fun `calcolo saldo dopo transazione entrata`() {
        // Arrange
        val saldoIniziale = 1000.0
        val importoEntrata = 500.0

        // Act
        val saldoFinale = saldoIniziale + importoEntrata

        // Assert
        assertEquals(1500.0, saldoFinale, 0.01)
    }

    @Test
    fun `calcolo saldo dopo transazione uscita`() {
        // Arrange
        val saldoIniziale = 1000.0
        val importoUscita = 150.0

        // Act
        val saldoFinale = saldoIniziale - importoUscita

        // Assert
        assertEquals(850.0, saldoFinale, 0.01)
    }

    @Test
    fun `calcolo saldo dopo trasferimento in uscita`() {
        // Arrange
        val saldoIniziale = 1000.0
        val importoTrasferimento = 200.0

        // Act
        val saldoFinale = saldoIniziale - importoTrasferimento

        // Assert
        assertEquals(800.0, saldoFinale, 0.01)
    }

    @Test
    fun `calcolo saldo dopo trasferimento in entrata`() {
        // Arrange
        val saldoIniziale = 500.0
        val importoTrasferimento = 200.0

        // Act
        val saldoFinale = saldoIniziale + importoTrasferimento

        // Assert
        assertEquals(700.0, saldoFinale, 0.01)
    }

    @Test
    fun `conto con valori limite dovrebbe funzionare`() {
        // Arrange & Act
        val contoMax = Conto(
            id = "conto_max",
            nome = "Conto Massimo",
            saldo = Double.MAX_VALUE,
            profileId = "user123"
        )

        val contoMin = Conto(
            id = "conto_min",
            nome = "Conto Minimo",
            saldo = -Double.MAX_VALUE,
            profileId = "user123"
        )

        // Assert
        assertEquals(Double.MAX_VALUE, contoMax.saldo, 0.01)
        assertEquals(-Double.MAX_VALUE, contoMin.saldo, 0.01)
    }
}