/**
 * @file StrutturaContenitoreTest.java
 *
 * @brief Suite di unit test Black-Box per la classe astratta generica StrutturaContenitore.
 *
 * @details Verifica il comportamento pubblico di StrutturaContenitore esclusivamente tramite tecniche
 * di Black-Box Testing (Equivalence Testing e Boundary Testing) basate sulla specifica
 * e sul contratto ereditato da Struttura, utilizzando una sottoclasse concreta di supporto
 * (StrutturaContenitoreImpl):
 * - getStrutture(): contenitore vuoto, contenitore popolato e immutabilità della vista restituita.
 * - getStruttura(String): ricerca esatta, case-insensitivity con spazi ai margini, elemento assente,
 *   parametri null/vuoti/soli spazi.
 * - addStruttura(T): inserimento valido, rifiuto di duplicati (anche case-insensitive) e null.
 * - removeStruttura(T): rimozione valida, uguaglianza logica case-insensitive, elemento assente e null.
 *
 * @see com.github.alessandroaccardo.unihub.model.StrutturaContenitore
 * @see com.github.alessandroaccardo.unihub.model.Struttura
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
 * @class StrutturaContenitoreTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box) per StrutturaContenitore.
 */
public class StrutturaContenitoreTest {

    private StrutturaContenitoreImpl contenitoreDefault;
    private Edificio edificioF;
    private Edificio edificioE;

    public StrutturaContenitoreTest() {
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
        contenitoreDefault = new StrutturaContenitoreImpl("Fisciano");
        edificioF = new Edificio("Edificio F");
        edificioE = new Edificio("Edificio E");
        contenitoreDefault.addStruttura(edificioF);
    }

    /**
     * @brief Ripristina i riferimenti della fixture al termine di ogni test.
     */
    @AfterEach
    public void tearDown() {
        contenitoreDefault = null;
        edificioF = null;
        edificioE = null;
    }

    /**
     * @brief Verifica il metodo getStrutture() su contenitore vuoto, popolato e immutabilità della lista.
     *
     * @details
     * - Tecniche: Equivalence Testing (lista popolata vs vuota) + Boundary Testing (contenitore appena creato).
     * - Partizioni/Confini: Contenitore vuoto ("Baronissi"); contenitore con un elemento ("Fisciano");
     *   tentativo di modifica diretta della List restituita.
     * - Oracolo: Restituisce una List non nulla e vuota per il contenitore vuoto, contenente edificioF
     *   per il contenitore popolato, e lancia UnsupportedOperationException su add() esterna.
     */
    @Test
    public void testGetStrutture() {
        // Arrange
        StrutturaContenitore<Edificio> contenitoreVuoto = new StrutturaContenitoreImpl("Baronissi");

        // Act
        List<Edificio> resultVuoto = contenitoreVuoto.getStrutture();
        List<Edificio> resultPopolato = contenitoreDefault.getStrutture();

        // Assert
        assertNotNull(resultVuoto);
        assertTrue(resultVuoto.isEmpty());
        assertEquals(1, resultPopolato.size());
        assertTrue(resultPopolato.contains(edificioF));
        assertThrows(UnsupportedOperationException.class, () -> resultPopolato.add(edificioE));
    }

    /**
     * @brief Verifica il metodo getStruttura() su ricerca valida, normalizzazione, assenza e input nulli/vuoti.
     *
     * @details
     * - Tecniche: Equivalence Testing (presente vs assente) + Boundary Testing (case-insensitivity con spazi esterni,
     *   stringa vuota, soli spazi, null).
     * - Partizioni/Confini: Nome esatto ("Edificio F"); nome con case diverso e spazi ("  edificio f  ");
     *   nome inesistente ("Edificio Z"); stringa vuota (""); soli spazi ("   "); riferimento null.
     * - Oracolo: Restituisce Optional valorizzato con edificioF nei primi due casi; Optional vuoto negli altri.
     */
    @Test
    public void testGetStruttura() {
        // Act & Assert (classe valida: corrispondenza esatta)
        Optional<Edificio> trovataEsatta = contenitoreDefault.getStruttura("Edificio F");
        assertTrue(trovataEsatta.isPresent());
        assertEquals(edificioF, trovataEsatta.get());

        // Act & Assert (boundary: case-insensitive + trim spazi ai margini)
        Optional<Edificio> trovataNormalizzata = contenitoreDefault.getStruttura("  edificio f  ");
        assertTrue(trovataNormalizzata.isPresent());
        assertEquals(edificioF, trovataNormalizzata.get());

        // Act & Assert (classe non trovata + boundary null/vuoto/spazi)
        assertFalse(contenitoreDefault.getStruttura("Edificio Z").isPresent());
        assertFalse(contenitoreDefault.getStruttura("").isPresent());
        assertFalse(contenitoreDefault.getStruttura("   ").isPresent());
        assertFalse(contenitoreDefault.getStruttura(null).isPresent());
    }

    /**
     * @brief Verifica il metodo addStruttura() su inserimento valido, duplicato e null.
     *
     * @details
     * - Tecniche: Equivalence Testing (nuova struttura valida) + Boundary Testing (duplicato esatto,
     *   duplicato case-insensitive, riferimento null).
     * - Partizioni/Confini: Nuovo Edificio ("Edificio E"); stesso oggetto edificioF; nuova istanza con nome
     *   equivalente ("edificio f"); riferimento null.
     * - Oracolo: Restituisce true e incrementa la dimensione solo per l'inserimento valido;
     *   restituisce false senza alterare la collezione per duplicati e null.
     */
    @Test
    public void testAddStruttura() {
        // Act & Assert (classe valida: nuova struttura)
        boolean added = contenitoreDefault.addStruttura(edificioE);
        assertTrue(added);
        assertEquals(2, contenitoreDefault.getStrutture().size());
        assertTrue(contenitoreDefault.getStrutture().contains(edificioE));

        // Act & Assert (boundary: duplicato esatto e duplicato case-insensitive)
        assertFalse(contenitoreDefault.addStruttura(edificioF));
        assertFalse(contenitoreDefault.addStruttura(new Edificio("edificio f")));
        assertEquals(2, contenitoreDefault.getStrutture().size());

        // Act & Assert (boundary: riferimento null)
        assertFalse(contenitoreDefault.addStruttura(null));
        assertEquals(2, contenitoreDefault.getStrutture().size());
    }

    /**
     * @brief Verifica il metodo removeStruttura() su elemento presente, assente e null.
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
    public void testRemoveStruttura() {
        // Act & Assert (classe valida: elemento presente)
        assertTrue(contenitoreDefault.removeStruttura(edificioF));
        assertTrue(contenitoreDefault.getStrutture().isEmpty());

        // Act & Assert (classe non trovata: elemento assente)
        assertFalse(contenitoreDefault.removeStruttura(edificioE));

        // Act & Assert (boundary: uguaglianza logica case-insensitive)
        contenitoreDefault.addStruttura(edificioF);
        assertTrue(contenitoreDefault.removeStruttura(new Edificio("edificio f")));
        assertTrue(contenitoreDefault.getStrutture().isEmpty());

        // Act & Assert (boundary: riferimento null)
        assertFalse(contenitoreDefault.removeStruttura(null));
    }

    /**
     * @class StrutturaContenitoreImpl
     *
     * @brief Sottoclasse concreta di supporto per istanziare la classe astratta StrutturaContenitore nei test.
     */
    public static class StrutturaContenitoreImpl extends StrutturaContenitore<Edificio> {

        public StrutturaContenitoreImpl() {
            super("Contenitore Test");
        }

        public StrutturaContenitoreImpl(String nome) {
            super(nome);
        }
    }
}