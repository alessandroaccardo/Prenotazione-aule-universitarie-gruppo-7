/**
 * @file OperatoreTest.java
 *
 * @brief Suite di unit test Black-Box per la classe di dominio Operatore.
 *
 * @details Verifica il comportamento pubblico di Operatore esclusivamente tramite tecniche
 * di Black-Box Testing (Equivalence Testing e Boundary Testing) basate sulla specifica:
 * - Username e passwordHash: valori validi, normalizzazione tramite trim ai margini e
 *   rifiuto di null, stringhe vuote o composti da soli spazi (DatiNonValidiException).
 * - equals() e hashCode(): riflessività, simmetria su username uguale (anche con hash diverso),
 *   distinzione case-sensitive su username, riferimento null e classe incompatibile.
 * - toString(): formato atteso e assenza dell'hash della password per ragioni di sicurezza.
 *
 * @see com.github.alessandroaccardo.unihub.model.Operatore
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
 * @class OperatoreTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box) per l'entità Operatore.
 */
public class OperatoreTest {

    private static final String HASH_DEFAULT = "5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d1542d8";
    private Operatore operatoreDefault;

    public OperatoreTest() {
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
        operatoreDefault = new Operatore("segreteria", HASH_DEFAULT);
    }

    /**
     * @brief Ripristina i riferimenti della fixture al termine di ogni test.
     */
    @AfterEach
    public void tearDown() {
        operatoreDefault = null;
    }

    /**
     * @brief Verifica il metodo getUsername() e la validazione dello username in costruzione.
     *
     * @details
     * - Tecniche: Equivalence Testing (valido vs non valido) + Boundary Testing (trim ai margini,
     *   null, stringa vuota, soli spazi).
     * - Partizioni/Confini: Username standard ("segreteria"); username con spazi esterni ("  admin  ");
     *   valori non validi null, "" e "   ".
     * - Oracolo: Restituisce lo username normalizzato nei casi validi; lancia DatiNonValidiException
     *   per i casi non validi.
     */
    @Test
    public void testGetUsername() {
        // Arrange
        Operatore operatoreConSpazi = new Operatore("  admin  ", HASH_DEFAULT);

        // Act & Assert (classi valide / normalizzazione)
        assertEquals("segreteria", operatoreDefault.getUsername());
        assertEquals("admin", operatoreConSpazi.getUsername());

        // Act & Assert (classi non valide / boundary)
        assertThrows(DatiNonValidiException.class, () -> new Operatore(null, HASH_DEFAULT));
        assertThrows(DatiNonValidiException.class, () -> new Operatore("", HASH_DEFAULT));
        assertThrows(DatiNonValidiException.class, () -> new Operatore("   ", HASH_DEFAULT));
    }

    /**
     * @brief Verifica il metodo getPasswordHash() e la validazione dell'hash in costruzione.
     *
     * @details
     * - Tecniche: Equivalence Testing (valido vs non valido) + Boundary Testing (trim ai margini,
     *   null, stringa vuota, soli spazi).
     * - Partizioni/Confini: Hash SHA-256 standard; hash con spazi esterni ("  abc123def  ");
     *   valori non validi null, "" e "   ".
     * - Oracolo: Restituisce l'hash normalizzato nei casi validi; lancia DatiNonValidiException
     *   per i casi non validi.
     */
    @Test
    public void testGetPasswordHash() {
        // Arrange
        Operatore operatoreHashConSpazi = new Operatore("admin", "  abc123def  ");

        // Act & Assert (classi valide / normalizzazione)
        assertEquals(HASH_DEFAULT, operatoreDefault.getPasswordHash());
        assertEquals("abc123def", operatoreHashConSpazi.getPasswordHash());

        // Act & Assert (classi non valide / boundary)
        assertThrows(DatiNonValidiException.class, () -> new Operatore("segreteria", null));
        assertThrows(DatiNonValidiException.class, () -> new Operatore("segreteria", ""));
        assertThrows(DatiNonValidiException.class, () -> new Operatore("segreteria", "   "));
    }

    /**
     * @brief Verifica il contratto di uguaglianza logica del metodo equals().
     *
     * @details
     * - Tecniche: Equivalence Testing + Boundary Testing (riflessività, simmetria, case-sensitivity su username,
     *   null e classe incompatibile).
     * - Partizioni/Confini: Stessa istanza; altro Operatore con stesso username e passwordHash diverso;
     *   Operatore con username in maiuscolo ("Segreteria"); Operatore con username diverso ("admin");
     *   riferimento null; oggetto String.
     * - Oracolo: Restituisce true per stessa istanza e medesimo username esatto;
     *   false per case diverso, username diverso, null e tipi incompatibili.
     */
    @Test
    public void testEquals() {
        // Arrange
        Operatore stessoUsernameAltroHash = new Operatore("segreteria", "altroHashDiverso");
        Operatore usernameCaseDiverso = new Operatore("Segreteria", HASH_DEFAULT);
        Operatore usernameDiverso = new Operatore("admin", HASH_DEFAULT);

        // Act & Assert
        assertTrue(operatoreDefault.equals(operatoreDefault));
        assertTrue(operatoreDefault.equals(stessoUsernameAltroHash));
        assertTrue(stessoUsernameAltroHash.equals(operatoreDefault));
        assertFalse(operatoreDefault.equals(usernameCaseDiverso));
        assertFalse(operatoreDefault.equals(usernameDiverso));
        assertFalse(operatoreDefault.equals(null));
        assertFalse(operatoreDefault.equals("segreteria"));
    }

    /**
     * @brief Verifica il contratto di coerenza e consistenza del metodo hashCode().
     *
     * @details
     * - Tecnica: Equivalence Testing (due istanze uguali secondo equals()).
     * - Partizione: Due oggetti Operatore con lo stesso username ("segreteria") ma diverso passwordHash.
     * - Oracolo: Producono lo stesso hashCode() e chiamate ripetute restituiscono il medesimo intero.
     */
    @Test
    public void testHashCode() {
        // Arrange
        Operatore stessoUsernameAltroHash = new Operatore("segreteria", "altroHashDiverso");

        // Act
        int hash1 = operatoreDefault.hashCode();
        int hash2 = stessoUsernameAltroHash.hashCode();

        // Assert
        assertEquals(hash1, hash2);
        assertEquals(hash1, operatoreDefault.hashCode());
    }

    /**
     * @brief Verifica il formato della rappresentazione testuale restituita da toString() e l'assenza dell'hash.
     *
     * @details
     * - Tecniche: Equivalence Testing (classe valida) + verifica requisito di sicurezza.
     * - Partizione: Operatore con username "segreteria" e passwordHash HASH_DEFAULT.
     * - Oracolo: toString() restituisce esattamente "Operatore{username='segreteria'}" e non contiene l'hash.
     */
    @Test
    public void testToString() {
        // Act
        String result = operatoreDefault.toString();

        // Assert
        assertEquals("Operatore{username='segreteria'}", result);
        assertFalse(result.contains(HASH_DEFAULT));
    }
}