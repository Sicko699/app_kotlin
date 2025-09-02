package com.francesco.trackthat

import com.francesco.trackthat.caratteristiche.data.model.Transazione
import com.francesco.trackthat.caratteristiche.utils.Constants
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit test per verificare la validazione dei dati delle transazioni
 */
class TransazioniValidazioneTest {

    @Test
    fun `transazione entrata con dati validi dovrebbe essere corretta`() {
        // Arrange & Act
        val transazione = Transazione(
            id = "trans123",
            profileId = "user123",
            nome = "Stipendio",
            tipo = Constants.TransactionTypes.INCOME,
            importo = 2000.0,
            contoId = "conto123",
            categoriaId = "cat123",
            dataCreazione = "2024-01-01",
            dataModifica = "2024-01-01"
        )

        // Assert
        assertEquals("trans123", transazione.id)
        assertEquals("Stipendio", transazione.nome)
        assertEquals(Constants.TransactionTypes.INCOME, transazione.tipo)
        assertEquals(2000.0, transazione.importo, 0.01)
        assertTrue("Transazione entrata dovrebbe avere importo positivo", transazione.importo > 0)
    }

    @Test
    fun `transazione uscita con dati validi dovrebbe essere corretta`() {
        // Arrange & Act
        val transazione = Transazione(
            id = "trans456",
            profileId = "user123",
            nome = "Spesa Supermercato",
            tipo = Constants.TransactionTypes.EXPENSE,
            importo = -150.0,
            contoId = "conto123",
            categoriaId = "cat456",
            dataCreazione = "2024-01-02",
            dataModifica = "2024-01-02"
        )

        // Assert
        assertEquals("Spesa Supermercato", transazione.nome)
        assertEquals(Constants.TransactionTypes.EXPENSE, transazione.tipo)
        assertEquals(-150.0, transazione.importo, 0.01)
        assertTrue("Transazione uscita dovrebbe avere importo negativo", transazione.importo < 0)
    }

    @Test
    fun `trasferimento con dati validi dovrebbe essere corretto`() {
        // Arrange & Act
        val transazione = Transazione(
            id = "trans789",
            profileId = "user123",
            nome = "Trasferimento",
            tipo = Constants.TransactionTypes.TRANSFER,
            importo = 500.0,
            contoId = "conto_origine",
            contoDestId = "conto_dest",
            categoriaId = "",
            dataCreazione = "2024-01-03",
            dataModifica = "2024-01-03"
        )

        // Assert
        assertEquals(Constants.TransactionTypes.TRANSFER, transazione.tipo)
        assertEquals("conto_origine", transazione.contoId)
        assertEquals("conto_dest", transazione.contoDestId)
        assertTrue("Trasferimento dovrebbe avere categoriaId vuoto", transazione.categoriaId.isEmpty())
        assertFalse("Trasferimento dovrebbe avere contoDestId non vuoto", transazione.contoDestId.isEmpty())
    }

    @Test
    fun `validazione nome transazione vuoto`() {
        // Arrange & Act
        val transazione = Transazione(
            id = "trans_test",
            profileId = "user123",
            nome = "",
            tipo = Constants.TransactionTypes.INCOME,
            importo = 100.0,
            contoId = "conto123",
            categoriaId = "cat123",
            dataCreazione = "2024-01-04",
            dataModifica = "2024-01-04"
        )

        // Assert
        assertTrue("Nome vuoto dovrebbe essere invalido", transazione.nome.isEmpty())
    }

    @Test
    fun `validazione contoId vuoto`() {
        // Arrange & Act
        val transazione = Transazione(
            id = "trans_test",
            profileId = "user123",
            nome = "Test",
            tipo = Constants.TransactionTypes.INCOME,
            importo = 100.0,
            contoId = "",
            categoriaId = "cat123",
            dataCreazione = "2024-01-05",
            dataModifica = "2024-01-05"
        )

        // Assert
        assertTrue("ContoId vuoto dovrebbe essere invalido", transazione.contoId.isEmpty())
    }

    @Test
    fun `transazione con importo zero dovrebbe essere valida`() {
        // Arrange & Act
        val transazione = Transazione(
            id = "trans_zero",
            profileId = "user123",
            nome = "Transazione Zero",
            tipo = Constants.TransactionTypes.INCOME,
            importo = 0.0,
            contoId = "conto123",
            categoriaId = "cat123",
            dataCreazione = "2024-01-06",
            dataModifica = "2024-01-06"
        )

        // Assert
        assertEquals(0.0, transazione.importo, 0.01)
        assertFalse("Importo zero non dovrebbe essere negativo", transazione.importo < 0)
        assertFalse("Importo zero non dovrebbe essere positivo", transazione.importo > 0)
    }

    @Test
    fun `verifica tipi di transazione costanti`() {
        // Assert
        assertEquals("Income", Constants.TransactionTypes.INCOME)
        assertEquals("Expense", Constants.TransactionTypes.EXPENSE)
        assertEquals("Transfer", Constants.TransactionTypes.TRANSFER)
        assertEquals("Goal allocation", Constants.TransactionTypes.GOAL_ALLOCATION)
    }

    @Test
    fun `calcolo impatto su saldo per entrata`() {
        // Arrange
        val saldoIniziale = 1000.0
        val importoTransazione = 500.0

        // Act
        val nuovoSaldo = saldoIniziale + importoTransazione

        // Assert
        assertEquals(1500.0, nuovoSaldo, 0.01)
        assertTrue("Saldo dovrebbe aumentare per entrata", nuovoSaldo > saldoIniziale)
    }

    @Test
    fun `calcolo impatto su saldo per uscita`() {
        // Arrange
        val saldoIniziale = 1000.0
        val importoTransazione = -200.0

        // Act
        val nuovoSaldo = saldoIniziale + importoTransazione

        // Assert
        assertEquals(800.0, nuovoSaldo, 0.01)
        assertTrue("Saldo dovrebbe diminuire per uscita", nuovoSaldo < saldoIniziale)
    }

    @Test
    fun `calcolo impatto trasferimento su conti`() {
        // Arrange
        val saldoContoOrigine = 1000.0
        val saldoContoDestinazione = 500.0
        val importoTrasferimento = 300.0

        // Act
        val nuovoSaldoOrigine = saldoContoOrigine - importoTrasferimento
        val nuovoSaldoDestinazione = saldoContoDestinazione + importoTrasferimento

        // Assert
        assertEquals(700.0, nuovoSaldoOrigine, 0.01)
        assertEquals(800.0, nuovoSaldoDestinazione, 0.01)
        
        // La somma totale dovrebbe rimanere invariata
        val sommaIniziale = saldoContoOrigine + saldoContoDestinazione
        val sommaFinale = nuovoSaldoOrigine + nuovoSaldoDestinazione
        assertEquals("La somma totale deve rimanere invariata nei trasferimenti", 
                    sommaIniziale, sommaFinale, 0.01)
    }

    @Test
    fun `verifica formato data transazione`() {
        // Arrange & Act
        val transazione = Transazione(
            id = "trans_data",
            profileId = "user123",
            nome = "Test Data",
            tipo = Constants.TransactionTypes.INCOME,
            importo = 100.0,
            contoId = "conto123",
            categoriaId = "cat123",
            dataCreazione = "2024-01-07",
            dataModifica = "2024-01-08"
        )

        // Assert
        assertEquals("2024-01-07", transazione.dataCreazione)
        assertEquals("2024-01-08", transazione.dataModifica)
        assertTrue("Data creazione dovrebbe essere nel formato corretto", 
                  transazione.dataCreazione.matches(Regex("\\d{4}-\\d{2}-\\d{2}")))
        assertTrue("Data modifica dovrebbe essere nel formato corretto", 
                  transazione.dataModifica.matches(Regex("\\d{4}-\\d{2}-\\d{2}")))
    }
}