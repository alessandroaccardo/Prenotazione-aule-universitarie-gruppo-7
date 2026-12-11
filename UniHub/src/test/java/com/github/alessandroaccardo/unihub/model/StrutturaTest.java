/**
 * @file StrutturaTest.java
 *
 * @brief Suite di unit test Black-Box per la classe astratta di dominio Struttura.
 *
 * @details Verifica il comportamento pubblico di Struttura esclusivamente tramite tecniche
 * di Black-Box Testing (Equivalence Testing e Boundary Testing) basate sulla specifica,
 * utilizzando sottoclassi concrete di supporto (StrutturaImpl, AltraStrutturaImpl):
 * - getNome(): valore valido, normalizzazione tramite trim ai margini e rifiuto di null,
 *   stringhe vuote o composte da soli spazi (DatiNonValidiException).
 * - equals(): riflessività, simmetria, case-insensitivity sul nome, distinzione tra
 *   sottoclassi concrete diverse con stesso nome, nomi diversi, riferimento null e tipi incompatibili.
 * - hashCode(): consistenza e coerenza con equals() su nomi equivalenti con case diverso.
 * - toString(): restituzione della denominazione normalizzata della struttura.
 *
 * @see com.github.alessandroaccardo.unihub.model.Struttura
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.model;

import com.github.alessandroaccardo.unihub.exception.DatiNonValidiException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @class StrutturaTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box) per la classe astratta Struttura.
 */
public class StrutturaTest {

    private StrutturaImpl strutturaDefault;

    public StrutturaTest() {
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
        strutturaDefault = new StrutturaImpl("Edificio F");
    }

    /**
     * @brief Ripristina i riferimenti della fixture al termine di ogni test.
     */
    @AfterEach
    public void tearDown() {
        strutturaDefault = null;
    }

    /**
     * @brief Verifica il metodo getNome() e la validazione del nome in costruzione.
     *
     * @details
     * - Tecniche: Equivalence Testing (nome valido vs non valido) + Boundary Testing
     *   (trim spazi ai margini, null, stringa vuota, soli spazi).
     * - Partizioni/Confini: "Edificio F"; "  Edificio F  "; null; ""; "   ".
     * - Oracolo: Restituisce il nome normalizzato nei casi validi; lancia DatiNonValidiException
     *   per null, stringa vuota e soli spazi.
     */
    @Test
    public void testGetNome() {
        // Arrange
        StrutturaImpl conSpazi = new StrutturaImpl("  Edificio F  ");

        // Act & Assert (classi valide / normalizzazione)
        assertEquals("Edificio F", strutturaDefault.getNome());
        assertEquals("Edificio F", conSpazi.getNome());

        // Act & Assert (classi non valide / boundary)
        assertThrows(DatiNonValidiException.class, () -> new StrutturaImpl(null));
        assertThrows(DatiNonValidiException.class, () -> new StrutturaImpl(""));
        assertThrows(DatiNonValidiException.class, () -> new StrutturaImpl("   "));
    }

    /**
     * @brief Verifica il contratto di uguaglianza logica del metodo equals().
     *
     * @details
     * - Tecniche: Equivalence Testing + Boundary Testing (riflessività, simmetria,
     *   case-insensitivity con trim, sottoclasse diversa con stesso nome, null e tipo incompatibile).
     * - Partizioni/Confini: Stessa istanza; altra StrutturaImpl con nome "edificio f" e "  EDIFICIO F  ";
     *   StrutturaImpl con nome diverso ("Edificio E"); AltraStrutturaImpl("Edificio F");
     *   riferimento null; oggetto String.
     * - Oracolo: Restituisce true per stessa istanza e medesima classe concreta con nome uguale
     *   (case-insensitive); false per nome diverso, classe concreta diversa, null e tipi incompatibili.
     */
    @Test
    public void testEquals() {
        // Arrange
        StrutturaImpl caseDiverso = new StrutturaImpl("edificio f");
        StrutturaImpl maiuscoloConSpazi = new StrutturaImpl("  EDIFICIO F  ");
        StrutturaImpl nomeDiverso = new StrutturaImpl("Edificio E");
        AltraStrutturaImpl classeDiversaStessoNome = new AltraStrutturaImpl("Edificio F");

        // Act & Assert
        assertTrue(strutturaDefault.equals(strutturaDefault));
        assertTrue(strutturaDefault.equals(caseDiverso));
        assertTrue(caseDiverso.equals(strutturaDefault));
        assertTrue(strutturaDefault.equals(maiuscoloConSpazi));
        assertFalse(strutturaDefault.equals(nomeDiverso));
        assertFalse(strutturaDefault.equals(classeDiversaStessoNome));
        assertFalse(strutturaDefault.equals(null));
        assertFalse(strutturaDefault.equals("Edificio F"));
    }

    /**
     * @brief Verifica il contratto di coerenza e consistenza del metodo hashCode().
     *
     * @details
     * - Tecniche: Equivalence Testing (due istanze uguali secondo equals()) + Boundary Testing
     *   (differenze di maiuscole/minuscole e spazi ai margini).
     * - Partizioni/Confini: "Edificio F" e "  edificio f  ".
     * - Oracolo: Producono lo stesso hashCode() e invocazioni ripetute restituiscono lo stesso intero.
     */
    @Test
    public void testHashCode() {
        // Arrange
        StrutturaImpl equivalente = new StrutturaImpl("  edificio f  ");

        // Act
        int hash1 = strutturaDefault.hashCode();
        int hash2 = equivalente.hashCode();

        // Assert
        assertEquals(hash1, hash2);
        assertEquals(hash1, strutturaDefault.hashCode());
    }

    /**
     * @brief Verifica il formato della rappresentazione testuale restituita da toString().
     *
     * @details
     * - Tecniche: Equivalence Testing (classe valida) + Boundary Testing (nome con spazi ai margini).
     * - Partizioni/Confini: "Edificio F" e "  Primo Piano  ".
     * - Oracolo: toString() restituisce esattamente la denominazione normalizzata della struttura.
     */
    @Test
    public void testToString() {
        // Arrange
        StrutturaImpl conSpazi = new StrutturaImpl("  Primo Piano  ");

        // Act & Assert
        assertEquals("Edificio F", strutturaDefault.toString());
        assertEquals("Primo Piano", conSpazi.toString());
    }

    /**
     * @class StrutturaImpl
     *
     * @brief Sottoclasse concreta di supporto per istanziare la classe astratta Struttura nei test.
     */
    public static class StrutturaImpl extends Struttura {

        public StrutturaImpl() {
            super("Struttura Test");
        }

        public StrutturaImpl(String nome) {
            super(nome);
        }
    }

    /**
     * @class AltraStrutturaImpl
     *
     * @brief Seconda sottoclasse concreta per verificare la distinzione di classe in equals().
     */
    private static class AltraStrutturaImpl extends Struttura {

        AltraStrutturaImpl(String nome) {
            super(nome);
        }
    }
}