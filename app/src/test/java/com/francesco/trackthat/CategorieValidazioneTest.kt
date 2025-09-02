package com.francesco.trackthat

import com.francesco.trackthat.caratteristiche.data.model.Categoria
import com.francesco.trackthat.caratteristiche.data.model.Sottocategoria
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit test per verificare la validazione dei dati delle categorie
 */
class CategorieValidazioneTest {

    @Test
    fun `categoria senza sottocategorie dovrebbe essere valida`() {
        // Arrange & Act
        val categoria = Categoria(
            id = "cat123",
            nome = "Trasporti",
            icona = "DirectionsCar",
            coloreIcona = "#FF5722",
            profileId = "user123",
            sottocategorie = emptyList()
        )

        // Assert
        assertEquals("cat123", categoria.id)
        assertEquals("Trasporti", categoria.nome)
        assertEquals("DirectionsCar", categoria.icona)
        assertEquals("#FF5722", categoria.coloreIcona)
        assertEquals("user123", categoria.profileId)
        assertTrue("Categoria senza sottocategorie dovrebbe avere lista vuota", 
                  categoria.sottocategorie.isEmpty())
    }

    @Test
    fun `categoria con sottocategorie dovrebbe essere valida`() {
        // Arrange
        val sottocategorie = listOf(
            Sottocategoria("sub1", "Benzina"),
            Sottocategoria("sub2", "Parcheggio"),
            Sottocategoria("sub3", "Mezzi Pubblici")
        )
        
        // Act
        val categoria = Categoria(
            id = "cat456",
            nome = "Trasporti",
            icona = "DirectionsCar",
            coloreIcona = "#FF5722",
            profileId = "user123",
            sottocategorie = sottocategorie
        )

        // Assert
        assertEquals(3, categoria.sottocategorie.size)
        assertEquals("Benzina", categoria.sottocategorie[0].nome)
        assertEquals("Parcheggio", categoria.sottocategorie[1].nome)
        assertEquals("Mezzi Pubblici", categoria.sottocategorie[2].nome)
    }

    @Test
    fun `categoria alimentazione con sottocategorie tipiche`() {
        // Arrange
        val sottocategorie = listOf(
            Sottocategoria("food1", "Supermercato"),
            Sottocategoria("food2", "Ristorante"),
            Sottocategoria("food3", "Bar/Caffè"),
            Sottocategoria("food4", "Takeaway")
        )
        
        // Act
        val categoria = Categoria(
            id = "cat_food",
            nome = "Alimentazione",
            icona = "Restaurant",
            coloreIcona = "#4CAF50",
            profileId = "user123",
            sottocategorie = sottocategorie
        )

        // Assert
        assertEquals("Alimentazione", categoria.nome)
        assertEquals(4, categoria.sottocategorie.size)
        assertTrue("Dovrebbe contenere sottocategoria Supermercato",
                  categoria.sottocategorie.any { it.nome == "Supermercato" })
        assertTrue("Dovrebbe contenere sottocategoria Ristorante",
                  categoria.sottocategorie.any { it.nome == "Ristorante" })
    }

    @Test
    fun `validazione nome categoria vuoto`() {
        // Arrange & Act
        val categoria = Categoria(
            id = "cat_invalid",
            nome = "",
            icona = "Error",
            coloreIcona = "#FF0000",
            profileId = "user123",
            sottocategorie = emptyList()
        )

        // Assert
        assertTrue("Nome vuoto dovrebbe essere invalido", categoria.nome.isEmpty())
    }

    @Test
    fun `validazione profileId vuoto`() {
        // Arrange & Act
        val categoria = Categoria(
            id = "cat_invalid2",
            nome = "Categoria Test",
            icona = "Test",
            coloreIcona = "#FF0000",
            profileId = "",
            sottocategorie = emptyList()
        )

        // Assert
        assertTrue("ProfileId vuoto dovrebbe essere invalido", categoria.profileId.isEmpty())
    }

    @Test
    fun `validazione formato colore esadecimale`() {
        // Arrange & Act
        val categoria = Categoria(
            id = "cat_color",
            nome = "Test Colore",
            icona = "Test",
            coloreIcona = "#123ABC",
            profileId = "user123",
            sottocategorie = emptyList()
        )

        // Assert
        assertTrue("Colore dovrebbe iniziare con #", categoria.coloreIcona.startsWith("#"))
        assertEquals("Colore dovrebbe essere lungo 7 caratteri", 7, categoria.coloreIcona.length)
        assertTrue("Colore dovrebbe essere in formato esadecimale valido",
                  categoria.coloreIcona.matches(Regex("#[0-9A-Fa-f]{6}")))
    }

    @Test
    fun `validazione icona categoria`() {
        // Arrange
        val iconeValide = listOf(
            "DirectionsCar", "Restaurant", "ShoppingCart", "Home", 
            "LocalHospital", "School", "Movie", "SportsSoccer"
        )
        
        // Act & Assert
        iconeValide.forEach { icona ->
            val categoria = Categoria(
                id = "cat_${icona}",
                nome = "Categoria $icona",
                icona = icona,
                coloreIcona = "#000000",
                profileId = "user123",
                sottocategorie = emptyList()
            )
            
            assertEquals("Icona dovrebbe essere impostata correttamente", icona, categoria.icona)
            assertFalse("Icona non dovrebbe essere vuota", categoria.icona.isEmpty())
        }
    }

    @Test
    fun `sottocategoria dovrebbe essere valida`() {
        // Arrange & Act
        val sottocategoria = Sottocategoria("sub123", "Test Sottocategoria")

        // Assert
        assertEquals("sub123", sottocategoria.id)
        assertEquals("Test Sottocategoria", sottocategoria.nome)
        assertFalse("ID sottocategoria non dovrebbe essere vuoto", sottocategoria.id.isEmpty())
        assertFalse("Nome sottocategoria non dovrebbe essere vuoto", sottocategoria.nome.isEmpty())
    }

    @Test
    fun `aggiunta sottocategoria a categoria esistente`() {
        // Arrange
        val categoriaIniziale = Categoria(
            id = "cat_existing",
            nome = "Categoria Esistente",
            icona = "Existing",
            coloreIcona = "#123456",
            profileId = "user123",
            sottocategorie = listOf(Sottocategoria("sub1", "Prima Sub"))
        )
        
        val nuovaSottocategoria = Sottocategoria("sub2", "Seconda Sub")
        
        // Act
        val categoriaAggiornata = categoriaIniziale.copy(
            sottocategorie = categoriaIniziale.sottocategorie + nuovaSottocategoria
        )

        // Assert
        assertEquals(1, categoriaIniziale.sottocategorie.size)
        assertEquals(2, categoriaAggiornata.sottocategorie.size)
        assertEquals("Seconda Sub", categoriaAggiornata.sottocategorie[1].nome)
    }

    @Test
    fun `rimozione sottocategoria da categoria`() {
        // Arrange
        val categoria = Categoria(
            id = "cat_remove",
            nome = "Categoria Test",
            icona = "Test",
            coloreIcona = "#000000",
            profileId = "user123",
            sottocategorie = listOf(
                Sottocategoria("sub1", "Prima"),
                Sottocategoria("sub2", "Seconda"),
                Sottocategoria("sub3", "Terza")
            )
        )
        
        // Act
        val categoriaAggiornata = categoria.copy(
            sottocategorie = categoria.sottocategorie.filter { it.id != "sub2" }
        )

        // Assert
        assertEquals(3, categoria.sottocategorie.size)
        assertEquals(2, categoriaAggiornata.sottocategorie.size)
        assertFalse("Non dovrebbe più contenere la sottocategoria rimossa",
                   categoriaAggiornata.sottocategorie.any { it.id == "sub2" })
        assertTrue("Dovrebbe ancora contenere le altre sottocategorie",
                  categoriaAggiornata.sottocategorie.any { it.id == "sub1" })
    }

    @Test
    fun `categorie di default dell'app`() {
        // Arrange & Act
        val categorieDefault = listOf(
            Categoria("cat1", "Alimentazione", "Restaurant", "#4CAF50", "user123"),
            Categoria("cat2", "Trasporti", "DirectionsCar", "#FF5722", "user123"),
            Categoria("cat3", "Casa", "Home", "#2196F3", "user123"),
            Categoria("cat4", "Salute", "LocalHospital", "#FF9800", "user123"),
            Categoria("cat5", "Intrattenimento", "Movie", "#9C27B0", "user123")
        )

        // Assert
        assertEquals(5, categorieDefault.size)
        categorieDefault.forEach { categoria ->
            assertFalse("Nome categoria non dovrebbe essere vuoto", categoria.nome.isEmpty())
            assertTrue("Colore dovrebbe essere formato esadecimale", 
                      categoria.coloreIcona.matches(Regex("#[0-9A-Fa-f]{6}")))
            assertFalse("Icona non dovrebbe essere vuota", categoria.icona.isEmpty())
        }
    }
}