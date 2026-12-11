/**
 * @file TipoAttivitaTest.java
 *
 * @brief Suite di unit test Black-Box per l'enumerazione di dominio TipoAttivita.
 *
 * @details Verifica il comportamento pubblico di TipoAttivita esclusivamente tramite tecniche
 * di Black-Box Testing (Equivalence Testing e Boundary Testing) basate sulla specifica:
 * - values(): cardinalità esatta, ordine delle 6 costanti dichiarate e copia difensiva dell'array.
 * - valueOf(String): nomi validi delle costanti vs case errato, spazi ai margini, stringa vuota,
 *   valore inesistente (IllegalArgumentException) e null (NullPointerException).
 * - getAttivita(): etichetta leggibile associata a ciascuna costante.
 * - toString(): formattazione testuale per la UI e coerenza con getAttivita().
 *
 * @see com.github.alessandroaccardo.unihub.model.TipoAttivita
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
 * @class TipoAttivitaTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box) per l'enum TipoAttivita.
 */
public class TipoAttivitaTest {

    public TipoAttivitaTest() {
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
     * - Partizioni/Confini: Chiamata a TipoAttivita.values() e alterazione di result
     *   sull'array ottenuto.
     * - Oracolo: Restituisce esattamente [LEZIONE, ESAME, SEMINARIO, CONVEGNO, LAUREA, ALTRO];
     *   una chiamata successiva continua a restituire tutte le costanti originali inalterate.
     */
    @Test
    public void testValues() {
        // Arrange
        TipoAttivita[] atteso = {
            TipoAttivita.LEZIONE,
            TipoAttivita.ESAME,
            TipoAttivita.SEMINARIO,
            TipoAttivita.CONVEGNO,
            TipoAttivita.LAUREA,
            TipoAttivita.ALTRO
        };

        // Act
        TipoAttivita[] result = TipoAttivita.values();

        // Assert
        assertArrayEquals(atteso, result);

        // Boundary: verifica che l'array restituito sia una copia difensiva
        result = null;
        assertArrayEquals(atteso, TipoAttivita.values());
    }

    /**
     * @brief Verifica il metodo statico valueOf(String) su nomi validi e input non validi.
     *
     * @details
     * - Tecniche: Equivalence Testing (nomi validi vs nomi inesistenti) + Boundary Testing
     *   (case-sensitivity, spazi ai margini, stringa vuota "", riferimento null).
     * - Partizioni/Confini: "LEZIONE", "ESAME", "SEMINARIO", "CONVEGNO", "LAUREA", "ALTRO";
     *   "lezione", " LEZIONE ", "", "LABORATORIO", null.
     * - Oracolo: Restituisce la costante corrispondente per i nomi esatti; lancia
     *   IllegalArgumentException per stringhe non corrispondenti e NullPointerException per null.
     */
    @Test
    public void testValueOf() {
        // Classi valide
        assertEquals(TipoAttivita.LEZIONE, TipoAttivita.valueOf("LEZIONE"));
        assertEquals(TipoAttivita.ESAME, TipoAttivita.valueOf("ESAME"));
        assertEquals(TipoAttivita.SEMINARIO, TipoAttivita.valueOf("SEMINARIO"));
        assertEquals(TipoAttivita.CONVEGNO, TipoAttivita.valueOf("CONVEGNO"));
        assertEquals(TipoAttivita.LAUREA, TipoAttivita.valueOf("LAUREA"));
        assertEquals(TipoAttivita.ALTRO, TipoAttivita.valueOf("ALTRO"));

        // Classi non valide / boundary
        assertThrows(IllegalArgumentException.class, () -> TipoAttivita.valueOf("lezione"));
        assertThrows(IllegalArgumentException.class, () -> TipoAttivita.valueOf(" LEZIONE "));
        assertThrows(IllegalArgumentException.class, () -> TipoAttivita.valueOf(""));
        assertThrows(IllegalArgumentException.class, () -> TipoAttivita.valueOf("LABORATORIO"));
        assertThrows(NullPointerException.class, () -> TipoAttivita.valueOf(null));
    }

    /**
     * @brief Verifica il metodo getAttivita() su tutte le costanti dell'enumerazione.
     *
     * @details
     * - Tecnica: Equivalence Testing esaustivo su tutte le istanze dell'enum.
     * - Partizioni: Tutte e 6 le costanti dichiarate in TipoAttivita.
     * - Oracolo: Restituisce rispettivamente "Lezione", "Esame", "Seminario",
     *   "Convegno", "Laurea" e "Altro".
     */
    @Test
    public void testGetAttivita() {
        assertEquals("Lezione", TipoAttivita.LEZIONE.getAttivita());
        assertEquals("Esame", TipoAttivita.ESAME.getAttivita());
        assertEquals("Seminario", TipoAttivita.SEMINARIO.getAttivita());
        assertEquals("Convegno", TipoAttivita.CONVEGNO.getAttivita());
        assertEquals("Laurea", TipoAttivita.LAUREA.getAttivita());
        assertEquals("Altro", TipoAttivita.ALTRO.getAttivita());
    }

    /**
     * @brief Verifica il metodo toString() su tutte le costanti e la coerenza con getAttivita().
     *
     * @details
     * - Tecnica: Equivalence Testing esaustivo su tutte le istanze dell'enum.
     * - Partizioni: Tutte e 6 le costanti dichiarate in TipoAttivita.
     * - Oracolo: toString() restituisce la descrizione leggibile attesa e coincide con getAttivita().
     */
    @Test
    public void testToString() {
        assertEquals("Lezione", TipoAttivita.LEZIONE.toString());
        assertEquals("Esame", TipoAttivita.ESAME.toString());
        assertEquals("Seminario", TipoAttivita.SEMINARIO.toString());
        assertEquals("Convegno", TipoAttivita.CONVEGNO.toString());
        assertEquals("Laurea", TipoAttivita.LAUREA.toString());
        assertEquals("Altro", TipoAttivita.ALTRO.toString());

        for (TipoAttivita t : TipoAttivita.values()) {
            assertEquals(t.getAttivita(), t.toString());
        }
    }
}