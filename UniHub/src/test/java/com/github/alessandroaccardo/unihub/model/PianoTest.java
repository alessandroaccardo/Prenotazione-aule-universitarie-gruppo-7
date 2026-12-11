/**
 * @file PianoTest.java
 *
 * @brief Suite di unit test Black-Box per la classe di dominio Piano.
 *
 * @details Verifica il comportamento pubblico di Piano esclusivamente tramite tecniche
 * di Black-Box Testing (Equivalence Testing e Boundary Testing) basate sulla specifica:
 * - getAule(): piano vuoto, piano popolato e immutabilità della collezione restituita.
 * - getAulaById(String): ricerca esatta, case-insensitivity con spazi ai margini, ID assente,
 *   parametri null/vuoti/soli spazi.
 * - hasAula(String): verifica presenza esatta, case-insensitivity con trim, ID assente e null/vuoto.
 * - addAula(Aula): inserimento valido, rifiuto di duplicati (anche case-insensitive) e null.
 * - removeAula(Aula): rimozione valida, uguaglianza logica su ID case-insensitive, assente e null.
 *
 * @see com.github.alessandroaccardo.unihub.model.Piano
 * @see com.github.alessandroaccardo.unihub.model.Aula
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.model;

import java.util.Collection;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @class PianoTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box) per l'entità Piano.
 */
public class PianoTest {

    private Campus campusDefault;
    private Edificio edificioDefault;
    private Piano pianoDefault;
    private Aula aulaF1;
    private Aula aulaF2;

    public PianoTest() {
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
        edificioDefault = new Edificio("Edificio F");
        pianoDefault = new Piano("Piano Terra");
        aulaF1 = new Aula(campusDefault, edificioDefault, pianoDefault, "Aula F1", "F1-01", 120);
        aulaF2 = new Aula(campusDefault, edificioDefault, pianoDefault, "Aula F2", "F1-02", 80);
        pianoDefault.addAula(aulaF1);
    }

    /**
     * @brief Ripristina i riferimenti della fixture al termine di ogni test.
     */
    @AfterEach
    public void tearDown() {
        pianoDefault = null;
        aulaF2 = null;
        aulaF1 = null;
        edificioDefault = null;
        campusDefault = null;
    }

    /**
     * @brief Verifica il metodo getAule() su piano vuoto, piano popolato e immutabilità della collezione.
     *
     * @details
     * - Tecniche: Equivalence Testing (collezione popolata vs vuota) + Boundary Testing (piano appena creato).
     * - Partizioni/Confini: Piano vuoto ("Primo Piano"); piano con un'aula ("Piano Terra");
     *   tentativo di modifica diretta della Collection restituita.
     * - Oracolo: Restituisce una Collection non nulla e vuota per il piano vuoto, contenente aulaF1
     *   per il piano popolato, e lancia UnsupportedOperationException su add() esterna.
     */
    @Test
    public void testGetAule() {
        // Arrange
        Piano pianoVuoto = new Piano("Primo Piano");

        // Act
        Collection<Aula> resultVuoto = pianoVuoto.getAule();
        Collection<Aula> resultPopolato = pianoDefault.getAule();

        // Assert
        assertNotNull(resultVuoto);
        assertTrue(resultVuoto.isEmpty());
        assertEquals(1, resultPopolato.size());
        assertTrue(resultPopolato.contains(aulaF1));
        assertThrows(UnsupportedOperationException.class, () -> resultPopolato.add(aulaF2));
    }

    /**
     * @brief Verifica il metodo getAulaById() su ID valido, normalizzazione, assenza e input nulli/vuoti.
     *
     * @details
     * - Tecniche: Equivalence Testing (presente vs assente) + Boundary Testing (case-insensitivity con spazi esterni,
     *   stringa vuota, soli spazi, null).
     * - Partizioni/Confini: ID esatto ("F1-01"); ID con case diverso e spazi ("  f1-01  ");
     *   ID inesistente ("Z9-99"); stringa vuota (""); soli spazi ("   "); riferimento null.
     * - Oracolo: Restituisce Optional valorizzato con aulaF1 nei primi due casi; Optional vuoto negli altri.
     */
    @Test
    public void testGetAulaById() {
        // Act & Assert (classe valida: corrispondenza esatta)
        Optional<Aula> trovataEsatta = pianoDefault.getAulaById("F1-01");
        assertTrue(trovataEsatta.isPresent());
        assertEquals(aulaF1, trovataEsatta.get());

        // Act & Assert (boundary: case-insensitive + trim spazi ai margini)
        Optional<Aula> trovataNormalizzata = pianoDefault.getAulaById("  f1-01  ");
        assertTrue(trovataNormalizzata.isPresent());
        assertEquals(aulaF1, trovataNormalizzata.get());

        // Act & Assert (classe non trovata + boundary null/vuoto/spazi)
        assertFalse(pianoDefault.getAulaById("Z9-99").isPresent());
        assertFalse(pianoDefault.getAulaById("").isPresent());
        assertFalse(pianoDefault.getAulaById("   ").isPresent());
        assertFalse(pianoDefault.getAulaById(null).isPresent());
    }

    /**
     * @brief Verifica il metodo hasAula() su ID presente, normalizzato, assente e input nulli/vuoti.
     *
     * @details
     * - Tecniche: Equivalence Testing (presente vs assente) + Boundary Testing (case-insensitivity con trim,
     *   stringa vuota, soli spazi, null).
     * - Partizioni/Confini: "F1-01", "  f1-01  ", "Z9-99", "", "   ", null.
     * - Oracolo: Restituisce true per "F1-01" e "  f1-01  "; false per tutti gli altri casi.
     */
    @Test
    public void testHasAula() {
        // Act & Assert (presente + boundary case/spazi)
        assertTrue(pianoDefault.hasAula("F1-01"));
        assertTrue(pianoDefault.hasAula("  f1-01  "));

        // Act & Assert (assente + boundary null/vuoto/spazi)
        assertFalse(pianoDefault.hasAula("Z9-99"));
        assertFalse(pianoDefault.hasAula(""));
        assertFalse(pianoDefault.hasAula("   "));
        assertFalse(pianoDefault.hasAula(null));
    }

    /**
     * @brief Verifica il metodo addAula() su inserimento valido, duplicato e null.
     *
     * @details
     * - Tecniche: Equivalence Testing (nuova aula valida) + Boundary Testing (duplicato esatto,
     *   duplicato case-insensitive sull'ID, riferimento null).
     * - Partizioni/Confini: Nuova aula (aulaF2); stesso oggetto aulaF1; nuova istanza con ID equivalente
     *   in minuscolo ("f1-01"); riferimento null.
     * - Oracolo: Restituisce true e incrementa la dimensione solo per l'inserimento valido;
     *   restituisce false senza alterare la collezione per duplicati e null.
     */
    @Test
    public void testAddAula() {
        // Act & Assert (classe valida: nuova aula)
        boolean added = pianoDefault.addAula(aulaF2);
        assertTrue(added);
        assertEquals(2, pianoDefault.getAule().size());
        assertTrue(pianoDefault.hasAula("F1-02"));

        // Act & Assert (boundary: duplicato esatto e duplicato case-insensitive sull'ID)
        Aula duplicataIdCaseDiverso = new Aula(campusDefault, edificioDefault, pianoDefault, "Altra Aula", "f1-01", 50);
        assertFalse(pianoDefault.addAula(aulaF1));
        assertFalse(pianoDefault.addAula(duplicataIdCaseDiverso));
        assertEquals(2, pianoDefault.getAule().size());

        // Act & Assert (boundary: riferimento null)
        assertFalse(pianoDefault.addAula(null));
        assertEquals(2, pianoDefault.getAule().size());
    }

    /**
     * @brief Verifica il metodo removeAula() su elemento presente, assente e null.
     *
     * @details
     * - Tecniche: Equivalence Testing (presente vs assente) + Boundary Testing (rimozione tramite istanza
     *   con ID logicamente equivalente in case diverso e riferimento null).
     * - Partizioni/Confini: Rimozione di aulaF1 (presente); rimozione di aulaF2 (non presente);
     *   rimozione tramite nuova istanza con ID "f1-01" dopo reinserimento; riferimento null.
     * - Oracolo: Restituisce true e rimuove l'aula quando presente (anche per ID case-insensitive);
     *   restituisce false senza errori né modifiche per elemento assente e null.
     */
    @Test
    public void testRemoveAula() {
        // Act & Assert (classe valida: elemento presente)
        assertTrue(pianoDefault.removeAula(aulaF1));
        assertTrue(pianoDefault.getAule().isEmpty());

        // Act & Assert (classe non trovata: elemento assente)
        assertFalse(pianoDefault.removeAula(aulaF2));

        // Act & Assert (boundary: uguaglianza logica case-insensitive su ID)
        pianoDefault.addAula(aulaF1);
        Aula equivalenteCaseDiverso = new Aula(campusDefault, edificioDefault, pianoDefault, "Altra", "f1-01", 50);
        assertTrue(pianoDefault.removeAula(equivalenteCaseDiverso));
        assertTrue(pianoDefault.getAule().isEmpty());

        // Act & Assert (boundary: riferimento null)
        assertFalse(pianoDefault.removeAula(null));
    }
}