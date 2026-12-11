/**
 * @file StrumentazioneTest.java
 *
 * @brief Suite di unit test Black-Box per l'enumerazione di dominio Strumentazione.
 *
 * @details Verifica il comportamento pubblico di Strumentazione esclusivamente tramite tecniche
 * di Black-Box Testing (Equivalence Testing e Boundary Testing) basate sulla specifica:
 * - values(): cardinalità esatta, ordine delle costanti dichiarate e copia difensiva dell'array.
 * - valueOf(String): nomi validi delle costanti vs case errato, spazi ai margini, stringa vuota,
 *   valore inesistente (IllegalArgumentException) e null (NullPointerException).
 * - getStrumentazione(): etichetta leggibile associata a ciascuna costante.
 * - toString(): formattazione testuale per la UI e coerenza con getStrumentazione().
 *
 * @see com.github.alessandroaccardo.unihub.model.Strumentazione
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.model;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @class StrumentazioneTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box) per l'enum Strumentazione.
 */
public class StrumentazioneTest {

    public StrumentazioneTest() {
    }

    @BeforeAll
    public static void setUpClass() {
    }

    @AfterAll
    public static void tearDownClass() {
    }

    @BeforeEach
    public void setUp() {
    }

    @AfterEach
    public void tearDown() {
    }

    /**
     * @brief Verifica il metodo statico values() sull'insieme completo e ordinato delle costanti.
     *
     * @details
     * - Tecniche: Equivalence Testing (insieme completo dei valori) + Boundary Testing
     *   (integrità rispetto a modifiche esterne dell'array restituito).
     * - Partizioni/Confini: Chiamata a Strumentazione.values() e sovrascrittura di un elemento
     *   dell'array ottenuto.
     * - Oracolo: Restituisce esattamente [PROIETTORE, IMPIANTO_AUDIO, PRESE_ELETTRICHE];
     *   una chiamata successiva continua a restituire tutte le costanti originali inalterate.
     */
    @Test
    public void testValues() {
        // Arrange
        Strumentazione[] atteso = {
            Strumentazione.PROIETTORE,
            Strumentazione.IMPIANTO_AUDIO,
            Strumentazione.PRESE_ELETTRICHE
        };

        // Act
        Strumentazione[] result = Strumentazione.values();

        // Assert
        assertArrayEquals(atteso, result);

        // Boundary: verifica che l'array restituito sia una copia difensiva
        result = null;
        assertArrayEquals(atteso, Strumentazione.values());
    }

    /**
     * @brief Verifica il metodo statico valueOf(String) su nomi validi e input non validi.
     *
     * @details
     * - Tecniche: Equivalence Testing (nomi validi vs nomi inesistenti) + Boundary Testing
     *   (case-sensitivity, spazi ai margini, stringa vuota "", riferimento null).
     * - Partizioni/Confini: "PROIETTORE", "IMPIANTO_AUDIO", "PRESE_ELETTRICHE";
     *   "proiettore", " PROIETTORE ", "", "LAVAGNA_LIM", null.
     * - Oracolo: Restituisce la costante corrispondente per i nomi esatti; lancia
     *   IllegalArgumentException per stringhe non corrispondenti e NullPointerException per null.
     */
    @Test
    public void testValueOf() {
        // Classi valide
        assertEquals(Strumentazione.PROIETTORE, Strumentazione.valueOf("PROIETTORE"));
        assertEquals(Strumentazione.IMPIANTO_AUDIO, Strumentazione.valueOf("IMPIANTO_AUDIO"));
        assertEquals(Strumentazione.PRESE_ELETTRICHE, Strumentazione.valueOf("PRESE_ELETTRICHE"));

        // Classi non valide / boundary
        assertThrows(IllegalArgumentException.class, () -> Strumentazione.valueOf("proiettore"));
        assertThrows(IllegalArgumentException.class, () -> Strumentazione.valueOf(" PROIETTORE "));
        assertThrows(IllegalArgumentException.class, () -> Strumentazione.valueOf(""));
        assertThrows(IllegalArgumentException.class, () -> Strumentazione.valueOf("LAVAGNA_LIM"));
        assertThrows(NullPointerException.class, () -> Strumentazione.valueOf(null));
    }

    /**
     * @brief Verifica il metodo getStrumentazione() su tutte le costanti dell'enumerazione.
     *
     * @details
     * - Tecnica: Equivalence Testing esaustivo su tutte le istanze dell'enum.
     * - Partizioni: Strumentazione.PROIETTORE, Strumentazione.IMPIANTO_AUDIO, Strumentazione.PRESE_ELETTRICHE.
     * - Oracolo: Restituisce rispettivamente "Proiettore", "Impianto audio" e "Prese elettriche".
     */
    @Test
    public void testGetStrumentazione() {
        assertEquals("Proiettore", Strumentazione.PROIETTORE.getStrumentazione());
        assertEquals("Impianto audio", Strumentazione.IMPIANTO_AUDIO.getStrumentazione());
        assertEquals("Prese elettriche", Strumentazione.PRESE_ELETTRICHE.getStrumentazione());
    }

    /**
     * @brief Verifica il metodo toString() su tutte le costanti e la coerenza con getStrumentazione().
     *
     * @details
     * - Tecnica: Equivalence Testing esaustivo su tutte le istanze dell'enum.
     * - Partizioni: Strumentazione.PROIETTORE, Strumentazione.IMPIANTO_AUDIO, Strumentazione.PRESE_ELETTRICHE.
     * - Oracolo: toString() restituisce la descrizione leggibile attesa e coincide con getStrumentazione().
     */
    @Test
    public void testToString() {
        assertEquals("Proiettore", Strumentazione.PROIETTORE.toString());
        assertEquals("Impianto audio", Strumentazione.IMPIANTO_AUDIO.toString());
        assertEquals("Prese elettriche", Strumentazione.PRESE_ELETTRICHE.toString());

        for (Strumentazione s : Strumentazione.values()) {
            assertEquals(s.getStrumentazione(), s.toString());
        }
    }
}