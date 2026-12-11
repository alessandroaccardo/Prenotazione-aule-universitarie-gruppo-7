/**
 * @file EdificioTest.java
 *
 * @brief Suite di unit test Black-Box per la classe di dominio Edificio.
 *
 * @details Verifica il comportamento pubblico di Edificio esclusivamente tramite tecniche
 * di Black-Box Testing (Equivalence Testing e Boundary Testing) basate sulla specifica
 * e sui contratti ereditati da StrutturaContenitore e Struttura, mantenendo i nomi
 * dei metodi auto-generati da NetBeans:
 * - getPiani(): edificio vuoto, edificio popolato e immutabilità della vista restituita.
 * - getPiano(String): ricerca esatta, case-insensitivity con spazi ai margini, piano assente,
 * parametri null/vuoti/soli spazi.
 * addPiano(Piano): inserimento valido, rifiuto di duplicati (anche case-insensitive) e null.
 * removePiano(Piano): rimozione valida, uguaglianza logica case-insensitive, piano assente e null.
 *
 * @see com.github.alessandroaccardo.unihub.model.Edificio
 * @see com.github.alessandroaccardo.unihub.model.Piano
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
 * @class EdificioTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box) per l'entità Edificio.
 */
public class EdificioTest {

    private Edificio edificioDefault;
    private Piano pianoTerra;
    private Piano pianoPrimo;

    public EdificioTest() {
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
        edificioDefault = new Edificio("Edificio F");
        pianoTerra = new Piano("Piano Terra");
        pianoPrimo = new Piano("Primo Piano");
        edificioDefault.addPiano(pianoTerra);
    }

    /**
     * @brief Ripristina i riferimenti della fixture al termine di ogni test.
     */
    @AfterEach
    public void tearDown() {
        edificioDefault = null;
        pianoTerra = null;
        pianoPrimo = null;
    }

    /**
     * @brief Verifica il metodo getPiani() su edificio vuoto, edificio popolato e immutabilità della lista.
     *
     * @details
     * - - Tecniche: Equivalence Testing (lista popolata vs vuota) + Boundary Testing (edificio appena creato senza piani).
     * - - Partizioni/Confini: Edificio vuoto ("Edificio E"); edificio con un piano ("Edificio F");
     *   tentativo di modifica diretta della List restituita.
     * - - Oracolo: Restituisce una List non nulla e vuota per l'edificio vuoto, contenente pianoTerra
     *   per l'edificio popolato, e lancia UnsupportedOperationException su add() esterna.
     */
    @Test
    public void testGetPiani() {
        // Arrange
        Edificio edificioVuoto = new Edificio("Edificio E");

        // Act
        List<Piano> resultVuoto = edificioVuoto.getPiani();
        List<Piano> resultPopolato = edificioDefault.getPiani();

        // Assert
        assertNotNull(resultVuoto);
        assertTrue(resultVuoto.isEmpty());
        assertEquals(1, resultPopolato.size());
        assertTrue(resultPopolato.contains(pianoTerra));
        assertThrows(UnsupportedOperationException.class, () -> resultPopolato.add(pianoPrimo));
    }

    /**
     * @brief Verifica il metodo getPiano() su ricerca valida, normalizzazione, assenza e input nulli/vuoti.
     *
     * @details
     * - - Tecniche: Equivalence Testing (presente vs assente) + Boundary Testing (case-insensitivity con spazi esterni,
     *   stringa vuota, soli spazi, null).
     * - - Partizioni/Confini: Nome esatto ("Piano Terra"); nome con case diverso e spazi ("  piano terra  ");
     *   nome inesistente ("Secondo Piano"); stringa vuota (""); soli spazi ("   "); riferimento null.
     * - - Oracolo: Restituisce Optional valorizzato con pianoTerra nei primi due casi; Optional vuoto negli altri.
     */
    @Test
    public void testGetPiano() {
        // Act & Assert (classe valida: corrispondenza esatta)
        Optional<Piano> trovatoEsatto = edificioDefault.getPiano("Piano Terra");
        assertTrue(trovatoEsatto.isPresent());
        assertEquals(pianoTerra, trovatoEsatto.get());

        // Act & Assert (boundary: case-insensitive + trim spazi ai margini)
        Optional<Piano> trovatoNormalizzato = edificioDefault.getPiano("  piano terra  ");
        assertTrue(trovatoNormalizzato.isPresent());
        assertEquals(pianoTerra, trovatoNormalizzato.get());

        // Act & Assert (classe non trovata + boundary null/vuoto/spazi)
        assertFalse(edificioDefault.getPiano("Secondo Piano").isPresent());
        assertFalse(edificioDefault.getPiano("").isPresent());
        assertFalse(edificioDefault.getPiano("   ").isPresent());
        assertFalse(edificioDefault.getPiano(null).isPresent());
    }

    /**
     * @brief Verifica il metodo addPiano() su inserimento valido, duplicato e null.
     *
     * @details
     * - Tecniche: Equivalence Testing (nuovo piano valido) + Boundary Testing (duplicato esatto,
     *   duplicato case-insensitive, riferimento null).
     * - Partizioni/Confini: Nuovo Piano ("Primo Piano"); stesso oggetto pianoTerra; nuova istanza con nome
     *   equivalente ("piano terra"); riferimento null.
     * - Oracolo: Restituisce true e incrementa la dimensione solo per l'inserimento valido;
     *   restituisce false senza alterare la collezione per duplicati e null.
     */
    @Test
    public void testAddPiano() {
        // Act & Assert (classe valida: nuovo piano)
        boolean added = edificioDefault.addPiano(pianoPrimo);
        assertTrue(added);
        assertEquals(2, edificioDefault.getPiani().size());
        assertTrue(edificioDefault.getPiani().contains(pianoPrimo));

        // Act & Assert (boundary: duplicato esatto e duplicato case-insensitive)
        assertFalse(edificioDefault.addPiano(pianoTerra));
        assertFalse(edificioDefault.addPiano(new Piano("piano terra")));
        assertEquals(2, edificioDefault.getPiani().size());

        // Act & Assert (boundary: riferimento null)
        assertFalse(edificioDefault.addPiano(null));
        assertEquals(2, edificioDefault.getPiani().size());
    }

    /**
     * @brief Verifica il metodo removePiano() su elemento presente, assente e null.
     *
     * @details
     * - Tecniche: Equivalence Testing (presente vs assente) + Boundary Testing (rimozione tramite istanza
     *   logicamente equivalente con case diverso e riferimento null).
     * - Partizioni/Confini: Rimozione di pianoTerra (presente); rimozione di pianoPrimo (non presente);
     *   rimozione tramite new Piano("piano terra") dopo reinserimento; riferimento null.
     * - Oracolo: Restituisce true e rimuove l'elemento quando presente (anche per uguaglianza logica);
     *   restituisce false senza errori né modifiche per elemento assente e null.
     */
    @Test
    public void testRemovePiano() {
        // Act & Assert (classe valida: elemento presente)
        assertTrue(edificioDefault.removePiano(pianoTerra));
        assertTrue(edificioDefault.getPiani().isEmpty());

        // Act & Assert (classe non trovata: elemento assente)
        assertFalse(edificioDefault.removePiano(pianoPrimo));

        // Act & Assert (boundary: uguaglianza logica case-insensitive)
        edificioDefault.addPiano(pianoTerra);
        assertTrue(edificioDefault.removePiano(new Piano("piano terra")));
        assertTrue(edificioDefault.getPiani().isEmpty());

        // Act & Assert (boundary: riferimento null)
        assertFalse(edificioDefault.removePiano(null));
    }
    
}