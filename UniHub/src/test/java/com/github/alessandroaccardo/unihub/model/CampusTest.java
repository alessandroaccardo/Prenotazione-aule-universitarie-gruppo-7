/**
 * @file CampusTest.java
 *
 * @brief Suite di unit test Black-Box per la classe di dominio Campus.
 *
 * @details Verifica il comportamento pubblico di Campus esclusivamente tramite tecniche
 * di Black-Box Testing (Equivalence Testing e Boundary Testing) basate sulla specifica
 * e sui contratti ereditati da StrutturaContenitore e Struttura:
 * - getEdifici(): campus vuoto, campus popolato e immutabilità della vista restituita.
 * - getEdificio(String): ricerca esatta, case-insensitivity con spazi ai margini, edificio assente,
 *   parametri null/vuoti/soli spazi.
 * - addEdificio(Edificio): inserimento valido, rifiuto di duplicati (anche case-insensitive) e null.
 * - removeEdificio(Edificio): rimozione valida, edificio assente e null.
 *
 * @see com.github.alessandroaccardo.unihub.model.Campus
 * @see com.github.alessandroaccardo.unihub.model.Edificio
 * 
 * @author Alessandro Accardo
 */ 
package com.github.alessandroaccardo.unihub.model;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @class CampusTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box) per l'entità Campus.
 */
public class CampusTest {

    private Campus campusDefault;
    private Edificio edificioF;
    private Edificio edificioE;

    public CampusTest() {
    }

    @BeforeAll
    public static void setUpClass() {
    }

    @AfterAll
    public static void tearDownClass() {
    }

    /**
     * @brief Inizializza la test fixture prima di ogni singolo caso di test.
     */
    @BeforeEach
    public void setUp() {
        campusDefault = new Campus("Fisciano");
        edificioF = new Edificio("Edificio F");
        edificioE = new Edificio("Edificio E");
        campusDefault.addEdificio(edificioF);
    }

    /**
     * @brief Ripristina i riferimenti della fixture al termine di ogni test.
     */
    @AfterEach
    public void tearDown() {
        campusDefault = null;
        edificioF = null;
        edificioE = null;
    }

    /**
     * @brief Verifica il metodo getEdifici() su campus vuoto, campus popolato e immutabilità della lista.
     *
     * @details
     * - Tecniche: Equivalence Testing (lista popolata vs vuota) + Boundary Testing (campus appena creato senza edifici).
     * - Partizioni/Confini: Campus vuoto ("Baronissi"); campus con un edificio ("Fisciano");
     *   tentativo di modifica diretta della List restituita.
     * - Oracolo: Restituisce una List non nulla e vuota per il campus vuoto, contenente gli edifici attesi
     *   per il campus popolato, e lancia UnsupportedOperationException su add() esterna.
     */
    @Test
    public void testGetEdifici() {
        // Arrange
        Campus campusVuoto = new Campus("Baronissi");

        // Act
        List<Edificio> resultVuoto = campusVuoto.getEdifici();
        List<Edificio> resultPopolato = campusDefault.getEdifici();

        // Assert
        assertNotNull(resultVuoto);
        assertTrue(resultVuoto.isEmpty());
        assertEquals(1, resultPopolato.size());
        assertTrue(resultPopolato.contains(edificioF));
        assertThrows(UnsupportedOperationException.class, () -> resultPopolato.add(edificioE));
    }

    /**
     * @brief Verifica il metodo getEdificio() su ricerca valida, normalizzazione, assenza e input nulli/vuoti.
     *
     * @details
     * - Tecniche: Equivalence Testing (presente vs assente) + Boundary Testing (case-insensitivity con spazi esterni,
     *   stringa vuota, soli spazi, null).
     * - Partizioni/Confini: Nome esatto ("Edificio F"); nome con case diverso e spazi ("  edificio f  ");
     *   nome inesistente ("Edificio Z"); stringa vuota (""); soli spazi ("   "); riferimento null.
     * - Oracolo: Restituisce Optional valorizzato con edificioF nei primi due casi; Optional vuoto negli altri.
     */
    @Test
    public void testGetEdificio() {
        // Act & Assert (classe valida: corrispondenza esatta)
        Optional<Edificio> trovatoEsatto = campusDefault.getEdificio("Edificio F");
        assertTrue(trovatoEsatto.isPresent());
        assertEquals(edificioF, trovatoEsatto.get());

        // Act & Assert (boundary: case-insensitive + trim spazi ai margini)
        Optional<Edificio> trovatoNormalizzato = campusDefault.getEdificio("  edificio f  ");
        assertTrue(trovatoNormalizzato.isPresent());
        assertEquals(edificioF, trovatoNormalizzato.get());

        // Act & Assert (classe valida non trovata + boundary null/vuoto/spazi)
        assertFalse(campusDefault.getEdificio("Edificio Z").isPresent());
        assertFalse(campusDefault.getEdificio("").isPresent());
        assertFalse(campusDefault.getEdificio("   ").isPresent());
        assertFalse(campusDefault.getEdificio(null).isPresent());
    }

    /**
     * @brief Verifica il metodo addEdificio() su inserimento valido, duplicato e null.
     *
     * @details
     * - Tecniche: Equivalence Testing (nuovo edificio valido) + Boundary Testing (duplicato esatto,
     *   duplicato case-insensitive, riferimento null).
     * - Partizioni/Confini: Nuovo Edificio ("Edificio E"); stesso oggetto edificioF; nuova istanza con nome
     *   equivalente ("edificio f"); riferimento null.
     * - Oracolo: Restituisce true e incrementa la dimensione solo per l'inserimento valido;
     *   restituisce false senza alterare la collezione per duplicati e null.
     */
    @Test
    public void testAddEdificio() {
        // Act & Assert (classe valida: nuovo edificio)
        boolean added = campusDefault.addEdificio(edificioE);
        assertTrue(added);
        assertEquals(2, campusDefault.getEdifici().size());
        assertTrue(campusDefault.getEdifici().contains(edificioE));

        // Act & Assert (boundary: duplicato esatto e duplicato case-insensitive)
        assertFalse(campusDefault.addEdificio(edificioF));
        assertFalse(campusDefault.addEdificio(new Edificio("edificio f")));
        assertEquals(2, campusDefault.getEdifici().size());

        // Act & Assert (boundary: riferimento null)
        assertFalse(campusDefault.addEdificio(null));
        assertEquals(2, campusDefault.getEdifici().size());
    }

    /**
     * @brief Verifica il metodo removeEdificio() su elemento presente, assente e null.
     *
     * @details
     * - Tecniche: Equivalence Testing (presente vs assente) + Boundary Testing (rimozione tramite istanza
     *   logicamente equivalente con case diverso e riferimento null).
     * - Partizioni/Confini: Rimozione di edificioF (presente); rimozione di edificioE (non presente);
     *   rimozione tramite new Edificio("edificio f") dopo reinserimento; riferimento null.
     * - Oracolo: Restituisce true e rimuove l'elemento quando presente (anche per uguaglianza logica);
     *   restituisce false senza errori né modifiche per elemento assente e null.
     */
    @Test
    public void testRemoveEdificio() {
        // Act & Assert (classe valida: elemento presente)
        assertTrue(campusDefault.removeEdificio(edificioF));
        assertTrue(campusDefault.getEdifici().isEmpty());

        // Act & Assert (classe non trovata: elemento assente)
        assertFalse(campusDefault.removeEdificio(edificioE));

        // Act & Assert (boundary: uguaglianza logica case-insensitive)
        campusDefault.addEdificio(edificioF);
        assertTrue(campusDefault.removeEdificio(new Edificio("edificio f")));
        assertTrue(campusDefault.getEdifici().isEmpty());

        // Act & Assert (boundary: riferimento null)
        assertFalse(campusDefault.removeEdificio(null));
    }
}