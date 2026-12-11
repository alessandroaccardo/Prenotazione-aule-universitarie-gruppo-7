/**
 * @file AulaTest.java
 *
 * @brief Suite di unit test Black-Box per la classe di dominio Aula.
 *
 * @details Verifica il comportamento pubblico di Aula esclusivamente tramite tecniche
 * di Black-Box Testing (Equivalence Testing e Boundary Testing) basate sulla specifica:
 * - Partizioni valide e non valide per i riferimenti strutturali (Campus, Edificio, Piano).
 * - Boundary Testing su stringhe identificative (normalizzazione tramite trim su nome e id),
 *   capienza minima valida (1) e collezioni vuote/null per le strumentazioni.
 * - Verifica del contratto di immutabilità della vista restituita da getStrumentazioni().
 *
 * @see com.github.alessandroaccardo.unihub.model.Aula
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.model;

import com.github.alessandroaccardo.unihub.exception.CapienzaNonValidaException;
import com.github.alessandroaccardo.unihub.exception.DatiNonValidiException;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @class AulaTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box) per l'entità Aula.
 */
public class AulaTest {

    private Campus campusDefault;
    private Edificio edificioDefault;
    private Piano pianoDefault;
    private Set<Strumentazione> strumentazioniDefault;
    private Aula aulaDefault;

    public AulaTest() {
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
        strumentazioniDefault = EnumSet.of(Strumentazione.PROIETTORE, Strumentazione.PRESE_ELETTRICHE);
        aulaDefault = new Aula(
                campusDefault,
                edificioDefault,
                pianoDefault,
                "Aula F1",
                "F1-01",
                120,
                strumentazioniDefault,
                true
        );
    }

    /**
     * @brief Ripristina i riferimenti della fixture al termine di ogni test.
     */
    @AfterEach
    public void tearDown() {
        aulaDefault = null;
        strumentazioniDefault = null;
        pianoDefault = null;
        edificioDefault = null;
        campusDefault = null;
    }

    /**
     * @brief Verifica il metodo getCampus().
     *
     * @details
     * - Tecnica: Equivalence Testing (classe valida).
     * - Partizione: Istanza di Aula inizializzata con un Campus valido ("Fisciano").
     * - Oracolo: getCampus() restituisce l'oggetto Campus atteso.
     */
    @Test
    public void testGetCampus() {
        // Act
        Campus result = aulaDefault.getCampus();

        // Assert
        assertEquals(campusDefault, result);
    }

    /**
     * @brief Verifica il metodo getEdificio().
     *
     * @details
     * - Tecnica: Equivalence Testing (classe valida).
     * - Partizione: Istanza di Aula inizializzata con un Edificio valido ("Edificio F").
     * - Oracolo: getEdificio() restituisce l'oggetto Edificio atteso.
     */
    @Test
    public void testGetEdificio() {
        // Act
        Edificio result = aulaDefault.getEdificio();

        // Assert
        assertEquals(edificioDefault, result);
    }

    /**
     * @brief Verifica il metodo getPiano().
     *
     * @details
     * - Tecnica: Equivalence Testing (classe valida).
     * - Partizione: Istanza di Aula inizializzata con un Piano valido ("Piano Terra").
     * - Oracolo: getPiano() restituisce l'oggetto Piano atteso.
     */
    @Test
    public void testGetPiano() {
        // Act
        Piano result = aulaDefault.getPiano();

        // Assert
        assertEquals(pianoDefault, result);
    }

    /**
     * @brief Verifica il metodo getNome() sul caso tipico e sul confine di formattazione.
     *
     * @details
     * - Tecniche: Equivalence Testing (classe valida) + Boundary Testing (spazi ai margini).
     * - Partizione/Confine: Nome standard ("Aula F1") e nome con spazi bianchi esterni ("  Aula Magna  ").
     * - Oracolo: getNome() restituisce "Aula F1" nel caso tipico e la stringa trimmata "Aula Magna" nel caso limite.
     */
    @Test
    public void testGetNome() {
        // Arrange
        Aula aulaConSpazi = new Aula(campusDefault, edificioDefault, pianoDefault, "  Aula Magna  ", "AM-01", 200);

        // Act
        String resultDefault = aulaDefault.getNome();
        String resultNormalizzato = aulaConSpazi.getNome();

        // Assert
        assertEquals("Aula F1", resultDefault);
        assertEquals("Aula Magna", resultNormalizzato);
    }

    /**
     * @brief Verifica il metodo getId() sul caso tipico e sul confine di formattazione.
     *
     * @details
     * - Tecniche: Equivalence Testing (classe valida) + Boundary Testing (spazi ai margini).
     * - Partizione/Confine: ID standard ("F1-01") e ID con spazi bianchi esterni ("  F1-99  ").
     * - Oracolo: getId() restituisce "F1-01" nel caso tipico e la stringa trimmata "F1-99" nel caso limite.
     */
    @Test
    public void testGetId() {
        // Arrange
        Aula aulaConSpazi = new Aula(campusDefault, edificioDefault, pianoDefault, "Aula Test", "  F1-99  ", 50);

        // Act
        String resultDefault = aulaDefault.getId();
        String resultNormalizzato = aulaConSpazi.getId();

        // Assert
        assertEquals("F1-01", resultDefault);
        assertEquals("F1-99", resultNormalizzato);
    }

    /**
     * @brief Verifica il metodo getCapienza() sul caso tipico e sul valore minimo valido.
     *
     * @details
     * - Tecniche: Equivalence Testing (classe valida > 0) + Boundary Testing (confine inferiore valido = 1).
     * - Partizione/Confine: Capienza positiva tipica (120) e capienza minima ammessa (1).
     * - Oracolo: getCapienza() restituisce 120 nel primo caso e 1 nel secondo.
     */
    @Test
    public void testGetCapienza() {
        // Arrange
        Aula aulaMinima = new Aula(campusDefault, edificioDefault, pianoDefault, "Studiolo", "ST-01", 1);

        // Act
        int resultDefault = aulaDefault.getCapienza();
        int resultMinimo = aulaMinima.getCapienza();

        // Assert
        assertEquals(120, resultDefault);
        assertEquals(1, resultMinimo);
    }

    /**
     * @brief Verifica il metodo getStrumentazioni() su insieme popolato, vuoto/nullo e immutabilità.
     *
     * @details
     * - Tecniche: Equivalence Testing (insieme non vuoto) + Boundary Testing (insieme vuoto e null).
     * - Partizioni/Confini: Set con PROIETTORE e PRESE_ELETTRICHE; parametro null; parametro Collections.emptySet().
     * - Oracolo: getStrumentazioni() restituisce gli elementi attesi, non è mai null (vuoto se null/empty)
     *   e lancia UnsupportedOperationException a fronte di modifiche esterne.
     */
    @Test
    public void testGetStrumentazioni() {
        // Arrange
        Aula aulaNullStrum = new Aula(campusDefault, edificioDefault, pianoDefault, "Aula A", "A-01", 30, null, true);
        Aula aulaEmptyStrum = new Aula(campusDefault, edificioDefault, pianoDefault, "Aula B", "B-01", 30, Collections.emptySet(), true);

        // Act
        Set<Strumentazione> resultDefault = aulaDefault.getStrumentazioni();
        Set<Strumentazione> resultNull = aulaNullStrum.getStrumentazioni();
        Set<Strumentazione> resultEmpty = aulaEmptyStrum.getStrumentazioni();

        // Assert
        assertEquals(strumentazioniDefault, resultDefault);
        assertThrows(UnsupportedOperationException.class, () -> resultDefault.add(Strumentazione.IMPIANTO_AUDIO));
        assertNotNull(resultNull);
        assertTrue(resultNull.isEmpty());
        assertNotNull(resultEmpty);
        assertTrue(resultEmpty.isEmpty());
    }

    /**
     * @brief Verifica il metodo isAgibile() su entrambe le partizioni booleane.
     *
     * @details
     * - Tecnica: Equivalence Testing (partizione true e partizione false).
     * - Partizioni: Aula agibile (true) e aula non agibile (false).
     * - Oracolo: isAgibile() restituisce true per l'aula agibile e false per quella inagibile.
     */
    @Test
    public void testIsAgibile() {
        // Arrange
        Aula aulaInagibile = new Aula(campusDefault, edificioDefault, pianoDefault, "Aula Chiusa", "C-01", 40, null, false);

        // Act & Assert
        assertTrue(aulaDefault.isAgibile());
        assertFalse(aulaInagibile.isAgibile());
    }

    /**
     * @brief Verifica il metodo setCampus() con input valido e non valido (null).
     *
     * @details
     * - Tecniche: Equivalence Testing (classe valida vs classe non valida) + Boundary Testing (null).
     * - Partizioni: Campus valido ("Baronissi") e riferimento null.
     * - Oracolo: Con input valido aggiorna il Campus; con null lancia DatiNonValidiException
     *   lasciando invariato lo stato precedente.
     */
    @Test
    public void testSetCampus() {
        // Arrange
        Campus nuovoCampus = new Campus("Baronissi");

        // Act & Assert (classe valida)
        aulaDefault.setCampus(nuovoCampus);
        assertEquals(nuovoCampus, aulaDefault.getCampus());

        // Act & Assert (classe non valida / boundary null)
        assertThrows(DatiNonValidiException.class, () -> aulaDefault.setCampus(null));
        assertEquals(nuovoCampus, aulaDefault.getCampus());
    }

    /**
     * @brief Verifica il metodo setEdificio() con input valido e non valido (null).
     *
     * @details
     * - Tecniche: Equivalence Testing (classe valida vs classe non valida) + Boundary Testing (null).
     * - Partizioni: Edificio valido ("Edificio E") e riferimento null.
     * - Oracolo: Con input valido aggiorna l'Edificio; con null lancia DatiNonValidiException
     *   lasciando invariato lo stato precedente.
     */
    @Test
    public void testSetEdificio() {
        // Arrange
        Edificio nuovoEdificio = new Edificio("Edificio E");

        // Act & Assert (classe valida)
        aulaDefault.setEdificio(nuovoEdificio);
        assertEquals(nuovoEdificio, aulaDefault.getEdificio());

        // Act & Assert (classe non valida / boundary null)
        assertThrows(DatiNonValidiException.class, () -> aulaDefault.setEdificio(null));
        assertEquals(nuovoEdificio, aulaDefault.getEdificio());
    }

    /**
     * @brief Verifica il metodo setPiano() con input valido e non valido (null).
     *
     * @details
     * - Tecniche: Equivalence Testing (classe valida vs classe non valida) + Boundary Testing (null).
     * - Partizioni: Piano valido ("Primo Piano") e riferimento null.
     * - Oracolo: Con input valido aggiorna il Piano; con null lancia DatiNonValidiException
     *   lasciando invariato lo stato precedente.
     */
    @Test
    public void testSetPiano() {
        // Arrange
        Piano nuovoPiano = new Piano("Primo Piano");

        // Act & Assert (classe valida)
        aulaDefault.setPiano(nuovoPiano);
        assertEquals(nuovoPiano, aulaDefault.getPiano());

        // Act & Assert (classe non valida / boundary null)
        assertThrows(DatiNonValidiException.class, () -> aulaDefault.setPiano(null));
        assertEquals(nuovoPiano, aulaDefault.getPiano());
    }
    
    /**
     * @brief Verifica il metodo setNome() su classi valide, normalizzazione ai margini e valori non validi.
     *
     * @details
     * - Tecniche: Equivalence Testing (classe valida vs non valida) + Boundary Testing (trim, stringa vuota, soli spazi, null).
     * - Partizioni/Confini: Nome valido ("Aula P2"), nome con spazi esterni ("  Aula Magna  "),
     *   stringa vuota (""), stringa di soli spazi ("   ") e riferimento null.
     * - Oracolo: Con input validi aggiorna e normalizza il nome; con input non validi lancia
     *   DatiNonValidiException mantenendo inalterato il nome precedente.
     */
    @Test
    public void testSetNome() {
        // Act & Assert (classe valida tipica)
        aulaDefault.setNome("Aula P2");
        assertEquals("Aula P2", aulaDefault.getNome());

        // Act & Assert (boundary: spazi ai margini)
        aulaDefault.setNome("  Aula Magna  ");
        assertEquals("Aula Magna", aulaDefault.getNome());

        // Act & Assert (classi non valide / boundary: null, vuota, soli spazi)
        assertThrows(DatiNonValidiException.class, () -> aulaDefault.setNome(null));
        assertThrows(DatiNonValidiException.class, () -> aulaDefault.setNome(""));
        assertThrows(DatiNonValidiException.class, () -> aulaDefault.setNome("   "));
        assertEquals("Aula Magna", aulaDefault.getNome());
    }

    /**
     * @brief Verifica il metodo setCapienza() su valore tipico, confine minimo valido e valori non validi.
     *
     * @details
     * - Tecniche: Equivalence Testing (intero > 0 vs <= 0) + Boundary Testing (1, 0, -1).
     * - Partizioni/Confini: Valore tipico (80), confine inferiore valido (1),
     *   confine superiore non valido (0) e valori negativi (-1, -10).
     * - Oracolo: Con valori > 0 aggiorna la capienza; con valori <= 0 lancia
     *   CapienzaNonValidaException lasciando invariato il valore precedente.
     */
    @Test
    public void testSetCapienza() {
        // Act & Assert (classe valida tipica)
        aulaDefault.setCapienza(80);
        assertEquals(80, aulaDefault.getCapienza());

        // Act & Assert (boundary inferiore valido = 1)
        aulaDefault.setCapienza(1);
        assertEquals(1, aulaDefault.getCapienza());

        // Act & Assert (boundary non valido = 0 e negativi)
        assertThrows(CapienzaNonValidaException.class, () -> aulaDefault.setCapienza(0));
        assertThrows(CapienzaNonValidaException.class, () -> aulaDefault.setCapienza(-1));
        assertThrows(CapienzaNonValidaException.class, () -> aulaDefault.setCapienza(-10));
        assertEquals(1, aulaDefault.getCapienza());
    }

    /**
     * @brief Verifica il metodo setStrumentazioni() su sostituzione valida, insieme vuoto, null e incapsulamento.
     *
     * @details
     * - Tecniche: Equivalence Testing (Set popolato) + Boundary Testing (Set vuoto e null).
     * - Partizioni/Confini: Nuovo EnumSet con IMPIANTO_AUDIO; Collections.emptySet(); riferimento null.
     * - Oracolo: Sostituisce integralmente la dotazione precedente, svuota l'insieme con emptySet()/null
     *   senza sollevare eccezioni e non risente di modifiche successive al Set passato in ingresso.
     */
    @Test
    public void testSetStrumentazioni() {
        // Arrange
        Set<Strumentazione> nuove = EnumSet.of(Strumentazione.IMPIANTO_AUDIO);

        // Act (classe valida + verifica copia difensiva)
        aulaDefault.setStrumentazioni(nuove);
        nuove.add(Strumentazione.PROIETTORE);

        // Assert
        assertEquals(1, aulaDefault.getStrumentazioni().size());
        assertTrue(aulaDefault.hasStrumentazione(Strumentazione.IMPIANTO_AUDIO));
        assertFalse(aulaDefault.hasStrumentazione(Strumentazione.PROIETTORE));

        // Act & Assert (boundary: insieme vuoto)
        aulaDefault.setStrumentazioni(Collections.emptySet());
        assertTrue(aulaDefault.getStrumentazioni().isEmpty());

        // Act & Assert (boundary: null)
        aulaDefault.setStrumentazioni(EnumSet.of(Strumentazione.PROIETTORE));
        aulaDefault.setStrumentazioni(null);
        assertTrue(aulaDefault.getStrumentazioni().isEmpty());
    }

    /**
     * @brief Verifica il metodo setAgibile() su entrambe le partizioni booleane.
     *
     * @details
     * - Tecnica: Equivalence Testing (partizione false e partizione true).
     * - Partizioni: Transizione true -> false e successivo ripristino false -> true.
     * - Oracolo: isAgibile() riflette esattamente il valore booleano impostato.
     */
    @Test
    public void testSetAgibile() {
        // Act & Assert (partizione false)
        aulaDefault.setAgibile(false);
        assertFalse(aulaDefault.isAgibile());

        // Act & Assert (partizione true)
        aulaDefault.setAgibile(true);
        assertTrue(aulaDefault.isAgibile());
    }

    /**
     * @brief Verifica il metodo addStrumentazione() su elemento nuovo, elemento già presente e null.
     *
     * @details
     * - Tecniche: Equivalence Testing (elemento non presente) + Boundary Testing (duplicato e null).
     * - Partizioni/Confini: IMPIANTO_AUDIO (nuovo), PROIETTORE (già presente) e null.
     * - Oracolo: Aggiunge il nuovo elemento; ignora duplicati e null senza alterare la cardinalità né lanciare eccezioni.
     */
    @Test
    public void testAddStrumentazione() {
        // Arrange
        int dimensioneIniziale = aulaDefault.getStrumentazioni().size();

        // Act (elemento nuovo)
        aulaDefault.addStrumentazione(Strumentazione.IMPIANTO_AUDIO);

        // Assert
        assertTrue(aulaDefault.hasStrumentazione(Strumentazione.IMPIANTO_AUDIO));
        assertEquals(dimensioneIniziale + 1, aulaDefault.getStrumentazioni().size());

        // Act (boundary: elemento già presente e null)
        aulaDefault.addStrumentazione(Strumentazione.PROIETTORE);
        aulaDefault.addStrumentazione(null);

        // Assert
        assertEquals(dimensioneIniziale + 1, aulaDefault.getStrumentazioni().size());
    }

    /**
     * @brief Verifica il metodo removeStrumentazione() su elemento presente, elemento assente e null.
     *
     * @details
     * - Tecniche: Equivalence Testing (elemento presente) + Boundary Testing (elemento assente e null).
     * - Partizioni/Confini: PROIETTORE (presente), IMPIANTO_AUDIO (assente) e null.
     * - Oracolo: Rimuove l'elemento presente decrementando la dimensione; ignora elemento assente e null senza eccezioni.
     */
    @Test
    public void testRemoveStrumentazione() {
        // Arrange
        int dimensioneIniziale = aulaDefault.getStrumentazioni().size();

        // Act (elemento presente)
        aulaDefault.removeStrumentazione(Strumentazione.PROIETTORE);

        // Assert
        assertFalse(aulaDefault.hasStrumentazione(Strumentazione.PROIETTORE));
        assertEquals(dimensioneIniziale - 1, aulaDefault.getStrumentazioni().size());

        // Act (boundary: elemento assente e null)
        aulaDefault.removeStrumentazione(Strumentazione.IMPIANTO_AUDIO);
        aulaDefault.removeStrumentazione(null);

        // Assert
        assertEquals(dimensioneIniziale - 1, aulaDefault.getStrumentazioni().size());
    }

    /**
     * @brief Verifica il metodo hasStrumentazione() su dotazione presente, assente e null.
     *
     * @details
     * - Tecniche: Equivalence Testing (presente vs assente) + Boundary Testing (null).
     * - Partizioni/Confini: PROIETTORE (presente), IMPIANTO_AUDIO (assente), null.
     * - Oracolo: Restituisce true solo per la strumentazione presente; false per quella assente e per null.
     */
    @Test
    public void testHasStrumentazione() {
        // Act & Assert
        assertTrue(aulaDefault.hasStrumentazione(Strumentazione.PROIETTORE));
        assertFalse(aulaDefault.hasStrumentazione(Strumentazione.IMPIANTO_AUDIO));
        assertFalse(aulaDefault.hasStrumentazione(null));
    }

    /**
     * @brief Verifica il contratto di uguaglianza logica del metodo equals().
     *
     * @details
     * - Tecniche: Equivalence Testing + Boundary Testing (riflessività, null, tipo diverso, case-insensitivity su ID).
     * - Partizioni/Confini: Stessa istanza; aula con stesso ID in minuscolo ("f1-01") ma attributi diversi;
     *   aula con ID diverso ("F2-02"); riferimento null; oggetto di classe diversa (String).
     * - Oracolo: Restituisce true per la stessa istanza e per ID uguali (case-insensitive);
     *   false per ID diversi, null e tipi incompatibili.
     */
    @Test
    public void testEquals() {
        // Arrange
        Aula stessaIdCaseDiverso = new Aula(campusDefault, edificioDefault, pianoDefault, "Altro Nome", "f1-01", 50);
        Aula idDiverso = new Aula(campusDefault, edificioDefault, pianoDefault, "Aula F1", "F2-02", 120);

        // Act & Assert
        assertTrue(aulaDefault.equals(aulaDefault));
        assertTrue(aulaDefault.equals(stessaIdCaseDiverso));
        assertTrue(stessaIdCaseDiverso.equals(aulaDefault));
        assertFalse(aulaDefault.equals(idDiverso));
        assertFalse(aulaDefault.equals(null));
        assertFalse(aulaDefault.equals("F1-01"));
    }

    /**
     * @brief Verifica il contratto di coerenza e consistenza del metodo hashCode().
     *
     * @details
     * - Tecniche: Equivalence Testing + Boundary Testing (case-insensitivity su ID).
     * - Partizione/Confine: Due istanze Aula uguali secondo equals() con ID in case diverso ("F1-01" vs "f1-01").
     * - Oracolo: Le due istanze producono lo stesso hashCode() e invocazioni ripetute restituiscono lo stesso valore.
     */
    @Test
    public void testHashCode() {
        // Arrange
        Aula stessaIdCaseDiverso = new Aula(campusDefault, edificioDefault, pianoDefault, "Altro Nome", "f1-01", 50);

        // Act
        int hash1 = aulaDefault.hashCode();
        int hash2 = stessaIdCaseDiverso.hashCode();

        // Assert
        assertEquals(hash1, hash2);
        assertEquals(hash1, aulaDefault.hashCode());
    }

    /**
     * @brief Verifica il formato della rappresentazione testuale restituita da toString().
     *
     * @details
     * - Tecnica: Equivalence Testing (classe valida).
     * - Partizione: Istanza di Aula con nome "Aula F1" e id "F1-01".
     * - Oracolo: toString() restituisce la stringa formattata "Aula F1 (F1-01)".
     */
    @Test
    public void testToString() {
        // Act
        String result = aulaDefault.toString();

        // Assert
        assertEquals("Aula F1 (F1-01)", result);
    }
    
}