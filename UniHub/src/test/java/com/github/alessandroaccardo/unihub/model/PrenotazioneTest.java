/**
 * @file PrenotazioneTest.java
 *
 * @brief Suite di unit test Black-Box per la classe di dominio Prenotazione.
 *
 * @details Verifica il comportamento pubblico di Prenotazione esclusivamente tramite tecniche
 * di Black-Box Testing (Equivalence Testing e Boundary Testing) basate sulla specifica:
 * - Validazione dei riferimenti obbligatori (Aula, Docente, TipoAttivita, LocalDate, LocalTime).
 * - Normalizzazione tramite trim su nomeAttivita e id e rifiuto di null, "" o soli spazi.
 * - Boundary Testing sugli intervalli orari (oraFine uguale o precedente a oraInizio)
 *   e sulla ricorrenza (dataFineRicorrenza uguale, precedente o nulla con ricorrente=true).
 * - Contratto di equals() (case-sensitive su id), hashCode() e formato di toString().
 *
 * @see com.github.alessandroaccardo.unihub.model.Prenotazione
 * @see com.github.alessandroaccardo.unihub.model.TipoAttivita
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.model;

import com.github.alessandroaccardo.unihub.exception.DatiNonValidiException;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @class PrenotazioneTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box) per l'entità Prenotazione.
 */
public class PrenotazioneTest {

    private Campus campusDefault;
    private Edificio edificioDefault;
    private Piano pianoDefault;
    private Aula aulaDefault;
    private Docente docenteDefault;
    private LocalDate dataDefault;
    private LocalTime oraInizioDefault;
    private LocalTime oraFineDefault;
    private Prenotazione prenotazioneSingola;
    private Prenotazione prenotazioneRicorrente;

    public PrenotazioneTest() {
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
        aulaDefault = new Aula(campusDefault, edificioDefault, pianoDefault, "Aula F1", "F1-01", 120);
        docenteDefault = new Docente("Mario", "Rossi", "m.rossi@unisa.it");
        dataDefault = LocalDate.of(2026, 12, 14);
        oraInizioDefault = LocalTime.of(9, 0);
        oraFineDefault = LocalTime.of(11, 0);

        prenotazioneSingola = new Prenotazione(
                aulaDefault,
                docenteDefault,
                TipoAttivita.LEZIONE,
                "Ingegneria del Software",
                "PREN-01",
                dataDefault,
                oraInizioDefault,
                oraFineDefault
        );

        prenotazioneRicorrente = new Prenotazione(
                aulaDefault,
                docenteDefault,
                TipoAttivita.ESAME,
                "Appello Ingegneria del Software",
                "SERIE_01",
                dataDefault,
                oraInizioDefault,
                oraFineDefault,
                true,
                dataDefault.plusWeeks(4)
        );
    }

    /**
     * @brief Ripristina i riferimenti della fixture al termine di ogni test.
     */
    @AfterEach
    public void tearDown() {
        prenotazioneRicorrente = null;
        prenotazioneSingola = null;
        oraFineDefault = null;
        oraInizioDefault = null;
        dataDefault = null;
        docenteDefault = null;
        aulaDefault = null;
        pianoDefault = null;
        edificioDefault = null;
        campusDefault = null;
    }

    /**
     * @brief Verifica il metodo getAula() su istanza valida e il rifiuto di aula nulla in costruzione.
     *
     * @details
     * - Tecniche: Equivalence Testing (aula valida vs non valida) + Boundary Testing (null).
     * - Partizioni/Confini: Aula valida (aulaDefault) e riferimento null nel costruttore.
     * - Oracolo: Restituisce aulaDefault nel caso valido; lancia DatiNonValidiException per null.
     */
    @Test
    public void testGetAula() {
        assertEquals(aulaDefault, prenotazioneSingola.getAula());

        assertThrows(DatiNonValidiException.class, () -> new Prenotazione(
                null, docenteDefault, TipoAttivita.LEZIONE, "Corso", "P-1",
                dataDefault, oraInizioDefault, oraFineDefault
        ));
    }

    /**
     * @brief Verifica il metodo getDocente() su istanza valida e il rifiuto di docente nullo in costruzione.
     *
     * @details
     * - Tecniche: Equivalence Testing (docente valido vs non valido) + Boundary Testing (null).
     * - Partizioni/Confini: Docente valido (docenteDefault) e riferimento null nel costruttore.
     * - Oracolo: Restituisce docenteDefault nel caso valido; lancia DatiNonValidiException per null.
     */
    @Test
    public void testGetDocente() {
        assertEquals(docenteDefault, prenotazioneSingola.getDocente());

        assertThrows(DatiNonValidiException.class, () -> new Prenotazione(
                aulaDefault, null, TipoAttivita.LEZIONE, "Corso", "P-1",
                dataDefault, oraInizioDefault, oraFineDefault
        ));
    }

    /**
     * @brief Verifica il metodo getTipoAttivita() su tipologie valide e rifiuto di valore nullo.
     *
     * @details
     * - Tecniche: Equivalence Testing (costanti TipoAttivita valide vs null) + Boundary Testing (null).
     * - Partizioni/Confini: TipoAttivita.LEZIONE, TipoAttivita.ESAME e riferimento null nel costruttore.
     * - Oracolo: Restituisce la costante TipoAttivita attesa nei casi validi; lancia DatiNonValidiException per null.
     */
    @Test
    public void testGetTipoAttivita() {
        assertEquals(TipoAttivita.LEZIONE, prenotazioneSingola.getTipoAttivita());
        assertEquals(TipoAttivita.ESAME, prenotazioneRicorrente.getTipoAttivita());

        assertThrows(DatiNonValidiException.class, () -> new Prenotazione(
                aulaDefault, docenteDefault, null, "Corso", "P-1",
                dataDefault, oraInizioDefault, oraFineDefault
        ));
    }

    /**
     * @brief Verifica il metodo getNomeAttivita() su caso tipico, normalizzazione e valori non validi.
     *
     * @details
     * - Tecniche: Equivalence Testing (valido vs non valido) + Boundary Testing (trim spazi ai margini,
     *   null, stringa vuota, soli spazi).
     * - Partizioni/Confini: "Ingegneria del Software", "  Programmazione II  ", null, "", "   ".
     * - Oracolo: Restituisce il nome trimmato nei casi validi; lancia DatiNonValidiException per null/vuoto/spazi.
     */
    @Test
    public void testGetNomeAttivita() {
        Prenotazione conSpazi = new Prenotazione(
                aulaDefault, docenteDefault, TipoAttivita.LEZIONE,
                "  Programmazione II  ", "P-2", dataDefault, oraInizioDefault, oraFineDefault
        );

        assertEquals("Ingegneria del Software", prenotazioneSingola.getNomeAttivita());
        assertEquals("Programmazione II", conSpazi.getNomeAttivita());

        assertThrows(DatiNonValidiException.class, () -> new Prenotazione(
                aulaDefault, docenteDefault, TipoAttivita.LEZIONE, null, "P-3",
                dataDefault, oraInizioDefault, oraFineDefault
        ));
        assertThrows(DatiNonValidiException.class, () -> new Prenotazione(
                aulaDefault, docenteDefault, TipoAttivita.LEZIONE, "", "P-3",
                dataDefault, oraInizioDefault, oraFineDefault
        ));
        assertThrows(DatiNonValidiException.class, () -> new Prenotazione(
                aulaDefault, docenteDefault, TipoAttivita.LEZIONE, "   ", "P-3",
                dataDefault, oraInizioDefault, oraFineDefault
        ));
    }

    /**
     * @brief Verifica il metodo getId() su caso tipico, normalizzazione e valori non validi.
     *
     * @details
     * - Tecniche: Equivalence Testing (valido vs non valido) + Boundary Testing (trim spazi ai margini,
     *   null, stringa vuota, soli spazi).
     * - Partizioni/Confini: "PREN-01", "  PREN-99  ", null, "", "   ".
     * - Oracolo: Restituisce l'ID trimmato nei casi validi; lancia DatiNonValidiException per null/vuoto/spazi.
     */
    @Test
    public void testGetId() {
        Prenotazione conSpazi = new Prenotazione(
                aulaDefault, docenteDefault, TipoAttivita.LEZIONE,
                "Corso", "  PREN-99  ", dataDefault, oraInizioDefault, oraFineDefault
        );

        assertEquals("PREN-01", prenotazioneSingola.getId());
        assertEquals("PREN-99", conSpazi.getId());

        assertThrows(DatiNonValidiException.class, () -> new Prenotazione(
                aulaDefault, docenteDefault, TipoAttivita.LEZIONE, "Corso", null,
                dataDefault, oraInizioDefault, oraFineDefault
        ));
        assertThrows(DatiNonValidiException.class, () -> new Prenotazione(
                aulaDefault, docenteDefault, TipoAttivita.LEZIONE, "Corso", "",
                dataDefault, oraInizioDefault, oraFineDefault
        ));
        assertThrows(DatiNonValidiException.class, () -> new Prenotazione(
                aulaDefault, docenteDefault, TipoAttivita.LEZIONE, "Corso", "   ",
                dataDefault, oraInizioDefault, oraFineDefault
        ));
    }

    /**
     * @brief Verifica il metodo getData() su data valida e rifiuto di data nulla in costruzione.
     *
     * @details
     * - Tecniche: Equivalence Testing (data valida vs non valida) + Boundary Testing (null).
     * - Partizioni/Confini: Data valida (2026-12-14) e riferimento null nel costruttore.
     * - Oracolo: Restituisce dataDefault nel caso valido; lancia DatiNonValidiException per null.
     */
    @Test
    public void testGetData() {
        assertEquals(dataDefault, prenotazioneSingola.getData());

        assertThrows(DatiNonValidiException.class, () -> new Prenotazione(
                aulaDefault, docenteDefault, TipoAttivita.LEZIONE, "Corso", "P-1",
                null, oraInizioDefault, oraFineDefault
        ));
    }

    /**
     * @brief Verifica il metodo getOraInizio() su orario valido e rifiuto di orario nullo in costruzione.
     *
     * @details
     * - Tecniche: Equivalence Testing (oraInizio valida vs non valida) + Boundary Testing (null).
     * - Partizioni/Confini: Orario 09:00 e riferimento null nel costruttore.
     * - Oracolo: Restituisce oraInizioDefault nel caso valido; lancia DatiNonValidiException per null.
     */
    @Test
    public void testGetOraInizio() {
        assertEquals(oraInizioDefault, prenotazioneSingola.getOraInizio());

        assertThrows(DatiNonValidiException.class, () -> new Prenotazione(
                aulaDefault, docenteDefault, TipoAttivita.LEZIONE, "Corso", "P-1",
                dataDefault, null, oraFineDefault
        ));
    }

    /**
     * @brief Verifica il metodo getOraFine() su orario valido, nullo e confini di coerenza temporale.
     *
     * @details
     * - Tecniche: Equivalence Testing (oraFine > oraInizio vs <= oraInizio) + Boundary Testing
     *   (oraFine == oraInizio, oraFine < oraInizio, oraFine == null).
     * - Partizioni/Confini: 11:00 (> 09:00); null; 09:00 (uguale a oraInizio); 08:30 (precedente a oraInizio).
     * - Oracolo: Restituisce oraFineDefault nel caso valido; lancia DatiNonValidiException in tutti gli altri.
     */
    @Test
    public void testGetOraFine() {
        assertEquals(oraFineDefault, prenotazioneSingola.getOraFine());

        assertThrows(DatiNonValidiException.class, () -> new Prenotazione(
                aulaDefault, docenteDefault, TipoAttivita.LEZIONE, "Corso", "P-1",
                dataDefault, oraInizioDefault, null
        ));
        assertThrows(DatiNonValidiException.class, () -> new Prenotazione(
                aulaDefault, docenteDefault, TipoAttivita.LEZIONE, "Corso", "P-1",
                dataDefault, oraInizioDefault, oraInizioDefault
        ));
        assertThrows(DatiNonValidiException.class, () -> new Prenotazione(
                aulaDefault, docenteDefault, TipoAttivita.LEZIONE, "Corso", "P-1",
                dataDefault, oraInizioDefault, oraInizioDefault.minusMinutes(30)
        ));
    }

    /**
     * @brief Verifica il metodo isRicorrente() su entrambe le partizioni booleane.
     *
     * @details
     * - Tecnica: Equivalence Testing (prenotazione singola false vs prenotazione ricorrente true).
     * - Partizioni: Costruttore singolo a 8 parametri (false) e costruttore completo con ricorrente=true.
     * - Oracolo: Restituisce false per prenotazioneSingola e true per prenotazioneRicorrente.
     */
    @Test
    public void testIsRicorrente() {
        assertFalse(prenotazioneSingola.isRicorrente());
        assertTrue(prenotazioneRicorrente.isRicorrente());
    }

    /**
     * @brief Verifica getDataFineRicorrenza() su singola, ricorrente valida, confine uguale e casi non validi.
     *
     * @details
     * - Tecniche: Equivalence Testing (singola vs ricorrente valida vs ricorrente incoerente)
     *   + Boundary Testing (dataFineRicorrenza == data, dataFineRicorrenza < data, null con ricorrente=true).
     * - Partizioni/Confini: Singola (null); ricorrente con dataFine = data + 4 settimane;
     *   ricorrente con dataFine == data; ricorrente con dataFine == null; ricorrente con dataFine < data.
     * - Oracolo: Restituisce null per singola, la data attesa per ricorrente valida (incluso il confine uguale),
     *   e lancia DatiNonValidiException se ricorrente=true con dataFine nulla o precedente a data.
     */
    @Test
    public void testGetDataFineRicorrenza() {
        assertNull(prenotazioneSingola.getDataFineRicorrenza());
        assertEquals(dataDefault.plusWeeks(4), prenotazioneRicorrente.getDataFineRicorrenza());

        // Boundary valido: dataFineRicorrenza coincide con data di inizio
        Prenotazione ricorrenteUnGiorno = new Prenotazione(
                aulaDefault, docenteDefault, TipoAttivita.SEMINARIO, "Seminario", "SERIE_SINGLE",
                dataDefault, oraInizioDefault, oraFineDefault, true, dataDefault
        );
        assertEquals(dataDefault, ricorrenteUnGiorno.getDataFineRicorrenza());

        // Classi non valide con ricorrente = true
        assertThrows(DatiNonValidiException.class, () -> new Prenotazione(
                aulaDefault, docenteDefault, TipoAttivita.LEZIONE, "Corso", "SERIE_NULL",
                dataDefault, oraInizioDefault, oraFineDefault, true, null
        ));
        assertThrows(DatiNonValidiException.class, () -> new Prenotazione(
                aulaDefault, docenteDefault, TipoAttivita.LEZIONE, "Corso", "SERIE_PAST",
                dataDefault, oraInizioDefault, oraFineDefault, true, dataDefault.minusDays(1)
        ));
    }

    /**
     * @brief Verifica il contratto di uguaglianza logica del metodo equals().
     *
     * @details
     * - Tecniche: Equivalence Testing + Boundary Testing (riflessività, simmetria su stesso ID,
     *   distinzione case-sensitive su ID, riferimento null e tipo incompatibile).
     * - Partizioni/Confini: Stessa istanza; altra istanza con stesso ID "PREN-01" e attributi diversi;
     *   istanza con ID in minuscolo "pren-01"; istanza con ID diverso "PREN-02"; null; oggetto String.
     * - Oracolo: Restituisce true per stessa istanza e medesimo ID esatto;
     *   false per case diverso, ID diverso, null e tipi incompatibili.
     */
    @Test
    public void testEquals() {
        Prenotazione stessoIdAltriDati = new Prenotazione(
                aulaDefault, docenteDefault, TipoAttivita.SEMINARIO, "Altro Nome",
                "PREN-01", dataDefault.plusDays(1), oraInizioDefault, oraFineDefault
        );
        Prenotazione idCaseDiverso = new Prenotazione(
                aulaDefault, docenteDefault, TipoAttivita.LEZIONE, "Ingegneria del Software",
                "pren-01", dataDefault, oraInizioDefault, oraFineDefault
        );
        Prenotazione idDiverso = new Prenotazione(
                aulaDefault, docenteDefault, TipoAttivita.LEZIONE, "Ingegneria del Software",
                "PREN-02", dataDefault, oraInizioDefault, oraFineDefault
        );

        assertTrue(prenotazioneSingola.equals(prenotazioneSingola));
        assertTrue(prenotazioneSingola.equals(stessoIdAltriDati));
        assertTrue(stessoIdAltriDati.equals(prenotazioneSingola));
        assertFalse(prenotazioneSingola.equals(idCaseDiverso));
        assertFalse(prenotazioneSingola.equals(idDiverso));
        assertFalse(prenotazioneSingola.equals(null));
        assertFalse(prenotazioneSingola.equals("PREN-01"));
    }

    /**
     * @brief Verifica il contratto di coerenza e consistenza del metodo hashCode().
     *
     * @details
     * - Tecnica: Equivalence Testing (due istanze uguali secondo equals()).
     * - Partizione: Due istanze Prenotazione con lo stesso ID ("PREN-01") ma attributi diversi.
     * - Oracolo: Producono lo stesso hashCode() e invocazioni ripetute restituiscono lo stesso intero.
     */
    @Test
    public void testHashCode() {
        Prenotazione stessoIdAltriDati = new Prenotazione(
                aulaDefault, docenteDefault, TipoAttivita.SEMINARIO, "Altro Nome",
                "PREN-01", dataDefault.plusDays(1), oraInizioDefault, oraFineDefault
        );

        int hash1 = prenotazioneSingola.hashCode();
        int hash2 = stessoIdAltriDati.hashCode();

        assertEquals(hash1, hash2);
        assertEquals(hash1, prenotazioneSingola.hashCode());
    }

    /**
     * @brief Verifica il formato della rappresentazione testuale restituita da toString().
     *
     * @details
     * - Tecnica: Equivalence Testing (prenotazione singola vs prenotazione ricorrente).
     * - Partizioni: Prenotazione singola (senza riga di fine ricorrenza) e prenotazione ricorrente
     *   (con riga finale "[Ricorrente fino al ...]").
     * - Oracolo: Le stringhe prodotte corrispondono esattamente al formato atteso.
     */
    @Test
    public void testToString() {
        String attesoSingola = "[PREN-01] 2026-12-14 09:00-11:00\n"
                + "Aula: Aula F1 (F1-01)\n"
                + "Docente: Rossi Mario\n"
                + "Lezione: Ingegneria del Software";

        String attesoRicorrente = "[SERIE_01] 2026-12-14 09:00-11:00\n"
                + "Aula: Aula F1 (F1-01)\n"
                + "Docente: Rossi Mario\n"
                + "Esame: Appello Ingegneria del Software\n"
                + "[Ricorrente fino al 2027-01-11]";

        assertEquals(attesoSingola, prenotazioneSingola.toString());
        assertEquals(attesoRicorrente, prenotazioneRicorrente.toString());
    }
}