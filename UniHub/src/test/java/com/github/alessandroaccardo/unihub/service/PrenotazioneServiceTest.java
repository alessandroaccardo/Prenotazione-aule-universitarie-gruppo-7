/**
 * @file PrenotazioneServiceTest.java
 *
 * @brief Suite di unit test Black-Box per il servizio applicativo PrenotazioneService.
 *
 * @details Verifica il comportamento pubblico di PrenotazioneService esclusivamente tramite tecniche
 * di Black-Box Testing (Equivalence Testing e Boundary Testing) basate sulla specifica,
 * isolando il servizio tramite stub in memoria dei DAO:
 * - addPrenotazioneSingola(): inserimento valido, fasce adiacenti ammesse, conflitti orari su aula
 *   o docente (SovrapposizioneOrariaException), aula inagibile (AulaInagibileException),
 *   data nel passato (PrenotazioneScadutaException), domenica/festivo (DatiNonValidiException),
 *   entità inesistenti (EntitaNonTrovataException) e sessione non autenticata.
 * - addPrenotazioneRicorrente(): generazione serie settimanale, salto automatico di settimane
 *   occupate o festive, intervallo interamente occupato/festivo (SovrapposizioneOrariaException),
 *   dataTermine precedente a dataInizio/nulla e sessione non autenticata.
 * - removePrenotazioneSingola() e removePrenotazioneRicorrente(): rimozione singola, rimozione
 *   intera serie tramite ID occorrenza o prefisso serie, ID inesistente/nullo/vuoto e auth.
 * - removePrenotazioniPerAula() e removePrenotazioniPerDocente(): cancellazione a cascata
 *   senza intaccare le prenotazioni di altre aule o altri docenti, più parametri null/vuoti.
 * - getTuttePrenotazioniOrdinate() e findAndFilterPrenotazioni(): ordinamento cronologico e
 *   filtri combinati (aula, docente, data, fascia oraria).
 * - findAuleLibere() e findDocentiDisponibili(): esclusione di aule inagibili/occupate e docenti
 *   impegnati nella fascia oraria, più filtri per capienza, strumentazioni e testo.
 * - isGiornoFestivo(): festività fisse, Pasqua, Pasquetta, giorno feriale e riferimento null.
 *
 * @see com.github.alessandroaccardo.unihub.service.PrenotazioneService
 * @see com.github.alessandroaccardo.unihub.persistence.Dao
 * 
 * @author Francesco D'Amora
 */
package com.github.alessandroaccardo.unihub.service;

import com.github.alessandroaccardo.unihub.exception.AulaInagibileException;
import com.github.alessandroaccardo.unihub.exception.DatiNonValidiException;
import com.github.alessandroaccardo.unihub.exception.EntitaNonTrovataException;
import com.github.alessandroaccardo.unihub.exception.OperatoreNonAutenticatoException;
import com.github.alessandroaccardo.unihub.exception.PrenotazioneScadutaException;
import com.github.alessandroaccardo.unihub.exception.SovrapposizioneOrariaException;
import com.github.alessandroaccardo.unihub.model.Aula;
import com.github.alessandroaccardo.unihub.model.Campus;
import com.github.alessandroaccardo.unihub.model.Docente;
import com.github.alessandroaccardo.unihub.model.Edificio;
import com.github.alessandroaccardo.unihub.model.Operatore;
import com.github.alessandroaccardo.unihub.model.Piano;
import com.github.alessandroaccardo.unihub.model.Prenotazione;
import com.github.alessandroaccardo.unihub.model.Strumentazione;
import com.github.alessandroaccardo.unihub.model.TipoAttivita;
import com.github.alessandroaccardo.unihub.persistence.Dao;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @class PrenotazioneServiceTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box con Test Stub) per PrenotazioneService.
 */
public class PrenotazioneServiceTest {

    private InMemoryPrenotazioneDao prenotazioneDaoStub;
    private InMemoryAulaDao aulaDaoStub;
    private InMemoryDocenteDao docenteDaoStub;
    private PrenotazioneService prenotazioneService;

    private Aula aulaF1;
    private Aula aulaF2;
    private Aula aulaInagibile;
    private Docente docenteRossi;
    private Docente docenteBianchi;

    public PrenotazioneServiceTest() {
    }

    @BeforeAll
    public static void setUpClass() {
    }

    @AfterAll
    public static void tearDownClass() {
    }

    /**
     * @brief Inizializza la sessione operatore, gli stub DAO in memoria e la fixture di aule/docenti.
     */
    @BeforeEach
    public void setUp() {
        OperatoreService opService = OperatoreService.getInstance();
        String hash = opService.hashPassword("password123");
        opService.init(new InMemoryOperatoreDao(new Operatore("segreteria", hash)));
        opService.login("segreteria", "password123");

        Campus campus = new Campus("Fisciano");
        Edificio edificio = new Edificio("Edificio F");
        Piano piano = new Piano("Piano Terra");

        aulaF1 = new Aula(
                campus, edificio, piano, "Aula F1", "F1-01", 120,
                EnumSet.of(Strumentazione.PROIETTORE, Strumentazione.PRESE_ELETTRICHE), true
        );
        aulaF2 = new Aula(
                campus, edificio, piano, "Aula F2", "F2-01", 60,
                EnumSet.of(Strumentazione.IMPIANTO_AUDIO), true
        );
        aulaInagibile = new Aula(
                campus, edificio, piano, "Aula F3", "F3-01", 150,
                EnumSet.of(Strumentazione.PROIETTORE), false
        );

        docenteRossi = new Docente("Mario", "Rossi", "m.rossi@unisa.it");
        docenteBianchi = new Docente("Luigi", "Bianchi", "l.bianchi@unisa.it");

        prenotazioneDaoStub = new InMemoryPrenotazioneDao();
        aulaDaoStub = new InMemoryAulaDao();
        aulaDaoStub.save(aulaF1);
        aulaDaoStub.save(aulaF2);
        aulaDaoStub.save(aulaInagibile);

        docenteDaoStub = new InMemoryDocenteDao();
        docenteDaoStub.save(docenteRossi);
        docenteDaoStub.save(docenteBianchi);

        prenotazioneService = new PrenotazioneService(prenotazioneDaoStub, aulaDaoStub, docenteDaoStub);
    }

    /**
     * @brief Termina la sessione dell'operatore e azzera i riferimenti della fixture al termine di ogni test.
     */
    @AfterEach
    public void tearDown() {
        OperatoreService.getInstance().logout();
        prenotazioneService = null;
        docenteDaoStub = null;
        aulaDaoStub = null;
        prenotazioneDaoStub = null;
    }

    /**
     * @brief Verifica addPrenotazioneSingola() su inserimento valido, fasce adiacenti, conflitti, agibilità, date vietate e auth.
     *
     * @details
     * - Tecniche: Equivalence Testing (prenotazione valida vs conflitti/errori di dominio)
     *   + Boundary Testing (fasce orarie adiacenti 09:00-11:00 e 11:00-13:00, oraFine <= oraInizio,
     *   data nel passato, domenica/festivo, aula inagibile, entità inesistenti, sessione chiusa).
     * - Partizioni/Confini:
     *   1) Prenotazione valida in giorno lavorativo futuro (09:00-11:00) e fascia adiacente (11:00-13:00).
     *   2) Sovrapposizione stessa aula (10:00-12:00 con altro docente) e stesso docente (10:00-12:00 in altra aula).
     *   3) Aula inagibile ("F3-01"); aula/docente inesistenti; oraFine == oraInizio; data passata; domenica; 25 dicembre.
     *   4) Invocazione dopo logout().
     * - Oracolo: Salva e restituisce la prenotazione nei casi validi (inclusa la fascia adiacente);
     *   lancia l'eccezione specifica attesa per ciascuna classe di errore.
     */
    @Test
    public void testAddPrenotazioneSingola() {
        LocalDate giornoValido = prossimoGiornoLavorativo(DayOfWeek.MONDAY, LocalDate.now().plusDays(1));
        LocalTime dalle9 = LocalTime.of(9, 0);
        LocalTime alle11 = LocalTime.of(11, 0);
        LocalTime alle13 = LocalTime.of(13, 0);

        // 1. Inserimento valido + boundary fascia adiacente (11:00-13:00)
        Prenotazione creata = prenotazioneService.addPrenotazioneSingola(
                "F1-01", "m.rossi@unisa.it", giornoValido, dalle9, alle11, "Lezione", "Ingegneria del Software"
        );
        assertNotNull(creata);
        assertTrue(creata.getId().startsWith("PREN_"));
        assertFalse(creata.isRicorrente());

        Prenotazione adiacente = prenotazioneService.addPrenotazioneSingola(
                "F1-01", "l.bianchi@unisa.it", giornoValido, alle11, alle13, "ESAME", "Basi di Dati"
        );
        assertNotNull(adiacente);

        // 2. Sovrapposizioni (stessa aula con altro docente; stesso docente in altra aula)
        assertThrows(SovrapposizioneOrariaException.class, () -> prenotazioneService.addPrenotazioneSingola(
                "F1-01", "l.bianchi@unisa.it", giornoValido, LocalTime.of(10, 0), LocalTime.of(12, 0), "Lezione", "Conflitto Aula"
        ));
        assertThrows(SovrapposizioneOrariaException.class, () -> prenotazioneService.addPrenotazioneSingola(
                "F2-01", "m.rossi@unisa.it", giornoValido, LocalTime.of(10, 0), LocalTime.of(12, 0), "Lezione", "Conflitto Docente"
        ));

        // 3. Aula inagibile, entità inesistenti, orari incoerenti, passato, domenica e festivo
        assertThrows(AulaInagibileException.class, () -> prenotazioneService.addPrenotazioneSingola(
                "F3-01", "m.rossi@unisa.it", giornoValido, LocalTime.of(14, 0), LocalTime.of(16, 0), "Lezione", "Inagibile"
        ));
        assertThrows(EntitaNonTrovataException.class, () -> prenotazioneService.addPrenotazioneSingola(
                "Z9-99", "m.rossi@unisa.it", giornoValido, LocalTime.of(14, 0), LocalTime.of(16, 0), "Lezione", "Aula Assente"
        ));
        assertThrows(EntitaNonTrovataException.class, () -> prenotazioneService.addPrenotazioneSingola(
                "F1-01", "x.assente@unisa.it", giornoValido, LocalTime.of(14, 0), LocalTime.of(16, 0), "Lezione", "Doc Assente"
        ));
        assertThrows(DatiNonValidiException.class, () -> prenotazioneService.addPrenotazioneSingola(
                "F1-01", "m.rossi@unisa.it", giornoValido, dalle9, dalle9, "Lezione", "Orario Uguale"
        ));
        assertThrows(PrenotazioneScadutaException.class, () -> prenotazioneService.addPrenotazioneSingola(
                "F1-01", "m.rossi@unisa.it", LocalDate.now().minusDays(1), dalle9, alle11, "Lezione", "Passata"
        ));

        LocalDate domenicaFutura = prossimoGiorno(DayOfWeek.SUNDAY, LocalDate.now().plusDays(1));
        assertThrows(DatiNonValidiException.class, () -> prenotazioneService.addPrenotazioneSingola(
                "F1-01", "m.rossi@unisa.it", domenicaFutura, dalle9, alle11, "Lezione", "Domenica"
        ));

        LocalDate nataleFuturo = LocalDate.of(LocalDate.now().getYear() + 1, 12, 25);
        assertThrows(DatiNonValidiException.class, () -> prenotazioneService.addPrenotazioneSingola(
                "F1-01", "m.rossi@unisa.it", nataleFuturo, dalle9, alle11, "Lezione", "Festivo"
        ));

        // 4. Operatore non autenticato
        OperatoreService.getInstance().logout();
        assertThrows(OperatoreNonAutenticatoException.class, () -> prenotazioneService.addPrenotazioneSingola(
                "F1-01", "m.rossi@unisa.it", giornoValido, LocalTime.of(14, 0), LocalTime.of(16, 0), "Lezione", "No Auth"
        ));
    }

    /**
     * @brief Verifica addPrenotazioneRicorrente() su serie valida, salto conflitti, intervallo saturo, date errate e auth.
     *
     * @details
     * - Tecniche: Equivalence Testing (serie con conflitti parziali vs intervallo completamente occupato)
     *   + Boundary Testing (dataTermine == dataInizio, dataTermine < dataInizio, dataTermine == null).
     * - Partizioni/Confini:
     *   1) Serie su 3 settimane consecutive con la seconda settimana già occupata -> crea 2 occorrenze saltando la 2a.
     *   2) Serie su intervallo di un solo giorno già occupato -> lancia SovrapposizioneOrariaException.
     *   3) dataTermine null oppure precedente a dataInizio -> DatiNonValidiException.
     *   4) Invocazione dopo logout() -> OperatoreNonAutenticatoException.
     * - Oracolo: Crea le sole occorrenze libere e non festive marcate come ricorrenti; lancia le eccezioni previste nei casi non validi.
     */
    @Test
    public void testAddPrenotazioneRicorrente() {
        // Prepara 3 martedì futuri consecutivi garantendo che siano tutti giorni lavorativi
        LocalDate t1 = prossimoGiornoLavorativo(DayOfWeek.TUESDAY, LocalDate.now().plusDays(1));
        while (prenotazioneService.isGiornoFestivo(t1.plusWeeks(1)) || prenotazioneService.isGiornoFestivo(t1.plusWeeks(2))) {
            t1 = t1.plusWeeks(1);
        }
        LocalDate t2 = t1.plusWeeks(1);
        LocalDate t3 = t1.plusWeeks(2);

        // Occupa il secondo martedì (t2) per verificare lo skip automatico della sovrapposizione
        prenotazioneService.addPrenotazioneSingola(
                "F1-01", "l.bianchi@unisa.it", t2, LocalTime.of(9, 0), LocalTime.of(11, 0), "Seminario", "Occupato"
        );

        // 1. Serie ricorrente su [t1, t3] -> attese 2 occorrenze (t1 e t3)
        List<Prenotazione> serie = prenotazioneService.addPrenotazioneRicorrente(
                "F1-01", "m.rossi@unisa.it", t1, t3, LocalTime.of(9, 0), LocalTime.of(11, 0), "Lezione", "Corso Ricorrente"
        );
        assertEquals(2, serie.size());
        assertEquals(t1, serie.get(0).getData());
        assertEquals(t3, serie.get(1).getData());
        assertTrue(serie.get(0).isRicorrente());
        assertEquals(t3, serie.get(0).getDataFineRicorrenza());

        // 2. Boundary: intervallo [t2, t2] interamente occupato
        assertThrows(SovrapposizioneOrariaException.class, () -> prenotazioneService.addPrenotazioneRicorrente(
                "F1-01", "m.rossi@unisa.it", t2, t2, LocalTime.of(9, 0), LocalTime.of(11, 0), "Lezione", "Tutto Occupato"
        ));

        // 3. Boundary: dataTermine nulla o precedente a dataInizio
        final LocalDate inizioFinal = t1;
        assertThrows(DatiNonValidiException.class, () -> prenotazioneService.addPrenotazioneRicorrente(
                "F1-01", "m.rossi@unisa.it", inizioFinal, null, LocalTime.of(14, 0), LocalTime.of(16, 0), "Lezione", "Null"
        ));
        assertThrows(DatiNonValidiException.class, () -> prenotazioneService.addPrenotazioneRicorrente(
                "F1-01", "m.rossi@unisa.it", inizioFinal, inizioFinal.minusDays(1), LocalTime.of(14, 0), LocalTime.of(16, 0), "Lezione", "Incoerente"
        ));

        // 4. Operatore non autenticato
        OperatoreService.getInstance().logout();
        assertThrows(OperatoreNonAutenticatoException.class, () -> prenotazioneService.addPrenotazioneRicorrente(
                "F1-01", "m.rossi@unisa.it", inizioFinal, inizioFinal.plusWeeks(1), LocalTime.of(14, 0), LocalTime.of(16, 0), "Lezione", "No Auth"
        ));
    }

    /**
     * @brief Verifica removePrenotazioneSingola() su ID valido, inesistente, null/vuoto e sessione non autenticata.
     *
     * @details
     * - Tecniche: Equivalence Testing (presente vs assente vs non autenticato) + Boundary Testing (trim, null, "", "   ").
     * - Partizioni/Confini: ID esistente con spazi ai margini; ID inesistente ("PREN_INESISTENTE");
     *   null, "", "   "; invocazione dopo logout().
     * - Oracolo: Elimina la sola prenotazione indicata; lancia EntitaNonTrovataException se assente,
     *   DatiNonValidiException per ID nullo/vuoto e OperatoreNonAutenticatoException se sloggato.
     */
    @Test
    public void testRemovePrenotazioneSingola() {
        LocalDate giorno = prossimoGiornoLavorativo(DayOfWeek.WEDNESDAY, LocalDate.now().plusDays(1));
        Prenotazione p1 = prenotazioneService.addPrenotazioneSingola(
                "F1-01", "m.rossi@unisa.it", giorno, LocalTime.of(9, 0), LocalTime.of(11, 0), "Lezione", "Corso 1"
        );
        Prenotazione p2 = prenotazioneService.addPrenotazioneSingola(
                "F2-01", "l.bianchi@unisa.it", giorno, LocalTime.of(9, 0), LocalTime.of(11, 0), "Lezione", "Corso 2"
        );

        // Rimozione valida con spazi ai margini
        prenotazioneService.removePrenotazioneSingola("  " + p1.getId() + "  ");
        assertFalse(prenotazioneDaoStub.findById(p1.getId()).isPresent());
        assertTrue(prenotazioneDaoStub.findById(p2.getId()).isPresent());

        // Classe non valida: ID inesistente e boundary null/vuoto/spazi
        assertThrows(EntitaNonTrovataException.class, () -> prenotazioneService.removePrenotazioneSingola("PREN_INESISTENTE"));
        assertThrows(DatiNonValidiException.class, () -> prenotazioneService.removePrenotazioneSingola(null));
        assertThrows(DatiNonValidiException.class, () -> prenotazioneService.removePrenotazioneSingola(""));
        assertThrows(DatiNonValidiException.class, () -> prenotazioneService.removePrenotazioneSingola("   "));

        // Operatore non autenticato
        OperatoreService.getInstance().logout();
        assertThrows(OperatoreNonAutenticatoException.class, () -> prenotazioneService.removePrenotazioneSingola(p2.getId()));
    }

    /**
     * @brief Verifica removePrenotazioneRicorrente() su rimozione intera serie, ID inesistente, null/vuoto e auth.
     *
     * @details
     * - Tecniche: Equivalence Testing (serie presente vs assente vs non autenticato)
     *   + Boundary Testing (rimozione passata tramite ID di una singola occorrenza della serie, null, "", "   ").
     * - Partizioni/Confini: Serie ricorrente con 2 occorrenze + 1 prenotazione singola separata;
     *   ID serie inesistente ("SERIE_INESISTENTE"); null, "", "   "; invocazione dopo logout().
     * - Oracolo: Elimina tutte le occorrenze della serie senza intaccare la prenotazione singola;
     *   lancia EntitaNonTrovataException se non trovata, DatiNonValidiException per null/vuoto e
     *   OperatoreNonAutenticatoException se sloggato.
     */
    @Test
    public void testRemovePrenotazioneRicorrente() {
        LocalDate g1 = prossimoGiornoLavorativo(DayOfWeek.THURSDAY, LocalDate.now().plusDays(1));
        while (prenotazioneService.isGiornoFestivo(g1.plusWeeks(1))) {
            g1 = g1.plusWeeks(1);
        }
        LocalDate g2 = g1.plusWeeks(1);

        List<Prenotazione> serie = prenotazioneService.addPrenotazioneRicorrente(
                "F1-01", "m.rossi@unisa.it", g1, g2, LocalTime.of(9, 0), LocalTime.of(11, 0), "Lezione", "Serie"
        );
        Prenotazione singola = prenotazioneService.addPrenotazioneSingola(
                "F2-01", "l.bianchi@unisa.it", g1, LocalTime.of(14, 0), LocalTime.of(16, 0), "Esame", "Singola"
        );
        assertEquals(2, serie.size());

        // Rimozione dell'intera serie passando l'ID della prima occorrenza
        prenotazioneService.removePrenotazioneRicorrente(serie.get(0).getId());
        assertEquals(1, prenotazioneDaoStub.findAll().size());
        assertTrue(prenotazioneDaoStub.findById(singola.getId()).isPresent());

        // Classe non valida: serie inesistente e boundary null/vuoto/spazi
        assertThrows(EntitaNonTrovataException.class, () -> prenotazioneService.removePrenotazioneRicorrente("SERIE_INESISTENTE"));
        assertThrows(DatiNonValidiException.class, () -> prenotazioneService.removePrenotazioneRicorrente(null));
        assertThrows(DatiNonValidiException.class, () -> prenotazioneService.removePrenotazioneRicorrente(""));
        assertThrows(DatiNonValidiException.class, () -> prenotazioneService.removePrenotazioneRicorrente("   "));

        // Operatore non autenticato
        OperatoreService.getInstance().logout();
        assertThrows(OperatoreNonAutenticatoException.class, () -> prenotazioneService.removePrenotazioneRicorrente("SERIE_QUALSIASI"));
    }

    /**
     * @brief Verifica removePrenotazioniPerAula() sulla cancellazione a cascata e su input nulli/vuoti.
     *
     * @details
     * - Tecniche: Equivalence Testing (aula con prenotazioni vs aula senza riscontri)
     *   + Boundary Testing (trim/case-insensitivity su idAula, null, "", "   ").
     * - Partizioni/Confini: Prenotazioni su F1-01 e F2-01; chiamata con "  f1-01  ";
     *   chiamate con "Z9-99", null, "", "   ".
     * - Oracolo: Elimina tutte le prenotazioni dell'aula F1-01 lasciando intatte quelle di F2-01;
     *   non lancia eccezioni per aula assente o parametri nulli/vuoti.
     */
    @Test
    public void testRemovePrenotazioniPerAula() {
        LocalDate giorno = prossimoGiornoLavorativo(DayOfWeek.FRIDAY, LocalDate.now().plusDays(1));
        prenotazioneService.addPrenotazioneSingola(
                "F1-01", "m.rossi@unisa.it", giorno, LocalTime.of(9, 0), LocalTime.of(11, 0), "Lezione", "A1"
        );
        prenotazioneService.addPrenotazioneSingola(
                "F1-01", "l.bianchi@unisa.it", giorno, LocalTime.of(11, 0), LocalTime.of(13, 0), "Lezione", "A2"
        );
        Prenotazione prenF2 = prenotazioneService.addPrenotazioneSingola(
                "F2-01", "m.rossi@unisa.it", giorno, LocalTime.of(14, 0), LocalTime.of(16, 0), "Lezione", "B1"
        );

        prenotazioneService.removePrenotazioniPerAula("  f1-01  ");
        assertEquals(1, prenotazioneDaoStub.findAll().size());
        assertTrue(prenotazioneDaoStub.findById(prenF2.getId()).isPresent());

        assertDoesNotThrow(() -> prenotazioneService.removePrenotazioniPerAula("Z9-99"));
        assertDoesNotThrow(() -> prenotazioneService.removePrenotazioniPerAula(null));
        assertDoesNotThrow(() -> prenotazioneService.removePrenotazioniPerAula(""));
        assertDoesNotThrow(() -> prenotazioneService.removePrenotazioniPerAula("   "));
        assertEquals(1, prenotazioneDaoStub.findAll().size());
    }

    /**
     * @brief Verifica removePrenotazioniPerDocente() sulla cancellazione a cascata e su input nulli/vuoti.
     *
     * @details
     * - Tecniche: Equivalence Testing (docente con prenotazioni vs docente senza riscontri)
     *   + Boundary Testing (trim/case-insensitivity su emailDocente, null, "", "   ").
     * - Partizioni/Confini: Prenotazioni intestate a m.rossi@unisa.it e l.bianchi@unisa.it;
     *   chiamata con "  M.ROSSI@UNISA.IT  "; chiamate con "altro@unisa.it", null, "", "   ".
     * - Oracolo: Elimina tutte le prenotazioni di Mario Rossi lasciando intatte quelle di Luigi Bianchi;
     *   non lancia eccezioni per docente assente o parametri nulli/vuoti.
     */
    @Test
    public void testRemovePrenotazioniPerDocente() {
        LocalDate giorno = prossimoGiornoLavorativo(DayOfWeek.MONDAY, LocalDate.now().plusDays(1));
        prenotazioneService.addPrenotazioneSingola(
                "F1-01", "m.rossi@unisa.it", giorno, LocalTime.of(9, 0), LocalTime.of(11, 0), "Lezione", "R1"
        );
        Prenotazione prenBianchi = prenotazioneService.addPrenotazioneSingola(
                "F2-01", "l.bianchi@unisa.it", giorno, LocalTime.of(9, 0), LocalTime.of(11, 0), "Lezione", "B1"
        );

        prenotazioneService.removePrenotazioniPerDocente("  M.ROSSI@UNISA.IT  ");
        assertEquals(1, prenotazioneDaoStub.findAll().size());
        assertTrue(prenotazioneDaoStub.findById(prenBianchi.getId()).isPresent());

        assertDoesNotThrow(() -> prenotazioneService.removePrenotazioniPerDocente("altro@unisa.it"));
        assertDoesNotThrow(() -> prenotazioneService.removePrenotazioniPerDocente(null));
        assertDoesNotThrow(() -> prenotazioneService.removePrenotazioniPerDocente(""));
        assertDoesNotThrow(() -> prenotazioneService.removePrenotazioniPerDocente("   "));
        assertEquals(1, prenotazioneDaoStub.findAll().size());
    }

    /**
     * @brief Verifica getTuttePrenotazioniOrdinate() sull'ordinamento cronologico e su archivio vuoto.
     *
     * @details
     * - Tecniche: Equivalence Testing (archivio popolato in ordine sparso) + Boundary Testing (archivio vuoto).
     * - Partizioni/Confini: Archivio vuoto; 3 prenotazioni inserite in ordine inverso per data e oraInizio.
     * - Oracolo: Restituisce lista non nulla e vuota se non ci sono prenotazioni; altrimenti ordina
     *   in modo crescente per data, poi per oraInizio e poi per oraFine.
     */
    @Test
    public void testGetTuttePrenotazioniOrdinate() {
        // Boundary: archivio vuoto
        assertTrue(prenotazioneService.getTuttePrenotazioniOrdinate().isEmpty());

        LocalDate g1 = prossimoGiornoLavorativo(DayOfWeek.MONDAY, LocalDate.now().plusDays(1));
        LocalDate g2 = prossimoGiornoLavorativo(DayOfWeek.TUESDAY, g1.plusDays(1));

        Prenotazione pTardiG2 = prenotazioneService.addPrenotazioneSingola(
                "F1-01", "m.rossi@unisa.it", g2, LocalTime.of(15, 0), LocalTime.of(17, 0), "Lezione", "Terza"
        );
        Prenotazione pPomeriggioG1 = prenotazioneService.addPrenotazioneSingola(
                "F1-01", "m.rossi@unisa.it", g1, LocalTime.of(14, 0), LocalTime.of(16, 0), "Lezione", "Seconda"
        );
        Prenotazione pMattinaG1 = prenotazioneService.addPrenotazioneSingola(
                "F2-01", "l.bianchi@unisa.it", g1, LocalTime.of(9, 0), LocalTime.of(11, 0), "Lezione", "Prima"
        );

        List<Prenotazione> ordinate = prenotazioneService.getTuttePrenotazioniOrdinate();
        assertEquals(3, ordinate.size());
        assertEquals(pMattinaG1, ordinate.get(0));
        assertEquals(pPomeriggioG1, ordinate.get(1));
        assertEquals(pTardiG2, ordinate.get(2));
    }

    /**
     * @brief Verifica findAndFilterPrenotazioni() su filtri combinati, parziali e assenti.
     *
     * @details
     * - Tecniche: Equivalence Testing (filtri per aula, docente, data, fascia oraria)
     *   + Boundary Testing (tutti i filtri nulli, solo oraInizio, solo oraFine, fascia adiacente esclusa).
     * - Partizioni/Confini:
     *   1) Tutti i filtri null -> restituisce tutte le prenotazioni ordinate.
     *   2) Filtro per nome aula parziale ("aula f1"), per cognome docente ("bianchi"), per data e fascia oraria.
     *   3) Fascia oraria adiacente (11:00-13:00 rispetto a 09:00-11:00) -> nessun riscontro.
     * - Oracolo: Restituisce le sole prenotazioni che soddisfano simultaneamente tutti i filtri impostati.
     */
    @Test
    public void testFindAndFilterPrenotazioni() {
        LocalDate g1 = prossimoGiornoLavorativo(DayOfWeek.WEDNESDAY, LocalDate.now().plusDays(1));
        LocalDate g2 = prossimoGiornoLavorativo(DayOfWeek.THURSDAY, g1.plusDays(1));

        Prenotazione p1 = prenotazioneService.addPrenotazioneSingola(
                "F1-01", "m.rossi@unisa.it", g1, LocalTime.of(9, 0), LocalTime.of(11, 0), "Lezione", "P1"
        );
        Prenotazione p2 = prenotazioneService.addPrenotazioneSingola(
                "F2-01", "l.bianchi@unisa.it", g2, LocalTime.of(14, 0), LocalTime.of(16, 0), "Esame", "P2"
        );

        assertEquals(2, prenotazioneService.findAndFilterPrenotazioni(null, null, null, null, null).size());
        assertEquals(Collections.singletonList(p1),
                prenotazioneService.findAndFilterPrenotazioni("aula f1", null, null, null, null));
        assertEquals(Collections.singletonList(p2),
                prenotazioneService.findAndFilterPrenotazioni(null, "bianchi", g2, LocalTime.of(15, 0), LocalTime.of(17, 0)));

        // Boundary: fascia adiacente non sovrapposta
        assertTrue(prenotazioneService.findAndFilterPrenotazioni(
                "F1-01", null, g1, LocalTime.of(11, 0), LocalTime.of(13, 0)).isEmpty());

        // Boundary: solo oraInizio o solo oraFine
        assertEquals(Collections.singletonList(p2),
                prenotazioneService.findAndFilterPrenotazioni(null, null, null, LocalTime.of(12, 0), null));
        assertEquals(Collections.singletonList(p1),
                prenotazioneService.findAndFilterPrenotazioni(null, null, null, null, LocalTime.of(12, 0)));
    }

    /**
     * @brief Verifica findAuleLibere() su agibilità, occupazione oraria, capienza, strumentazioni e input non validi.
     *
     * @details
     * - Tecniche: Equivalence Testing (aule libere vs occupate vs inagibili) + Boundary Testing
     *   (fascia adiacente ammessa, capienzaMinima esatta, strumentazioni null/vuote, oraFine <= oraInizio, data null).
     * - Partizioni/Confini:
     *   1) Fascia 09:00-11:00 con F1-01 già occupata -> esclude F1-01 (occupata) e F3-01 (inagibile), restituisce F2-01.
     *   2) Fascia adiacente 11:00-13:00 con capienzaMinima=120 e PROIETTORE -> restituisce F1-01.
     *   3) Parametri temporali nulli o oraFine <= oraInizio -> DatiNonValidiException.
     * - Oracolo: Restituisce le sole aule agibili, libere e conformi ai requisiti; lancia DatiNonValidiException per orari non validi.
     */
    @Test
    public void testFindAuleLibere() {
        LocalDate giorno = prossimoGiornoLavorativo(DayOfWeek.FRIDAY, LocalDate.now().plusDays(1));
        prenotazioneService.addPrenotazioneSingola(
                "F1-01", "m.rossi@unisa.it", giorno, LocalTime.of(9, 0), LocalTime.of(11, 0), "Lezione", "Occupazione"
        );

        // 1. Fascia 09:00-11:00 -> F1-01 occupata, F3-01 inagibile -> solo F2-01 libera
        List<Aula> libere9_11 = prenotazioneService.findAuleLibere(
                giorno, LocalTime.of(9, 0), LocalTime.of(11, 0), 0, null
        );
        assertEquals(Collections.singletonList(aulaF2), libere9_11);

        // 2. Boundary: fascia adiacente 11:00-13:00 con capienzaMinima esatta (120) e PROIETTORE -> F1-01
        List<Aula> libere11_13 = prenotazioneService.findAuleLibere(
                giorno, LocalTime.of(11, 0), LocalTime.of(13, 0), 120, EnumSet.of(Strumentazione.PROIETTORE)
        );
        assertEquals(Collections.singletonList(aulaF1), libere11_13);

        // 3. Parametri non validi
        assertThrows(DatiNonValidiException.class, () -> prenotazioneService.findAuleLibere(
                null, LocalTime.of(9, 0), LocalTime.of(11, 0), 0, null
        ));
        assertThrows(DatiNonValidiException.class, () -> prenotazioneService.findAuleLibere(
                giorno, LocalTime.of(11, 0), LocalTime.of(11, 0), 0, null
        ));
    }

    /**
     * @brief Verifica findDocentiDisponibili() su esclusione docenti impegnati, filtro testuale e input non validi.
     *
     * @details
     * - Tecniche: Equivalence Testing (docente libero vs impegnato) + Boundary Testing
     *   (fascia adiacente, filtro testuale null/vuoto/case-insensitive, data o orari non validi).
     * - Partizioni/Confini:
     *   1) Fascia 09:00-11:00 con Mario Rossi già impegnato -> restituisce solo Luigi Bianchi.
     *   2) Fascia adiacente 11:00-13:00 con testo "rossi" -> restituisce Mario Rossi.
     *   3) Parametri temporali nulli o oraFine <= oraInizio -> DatiNonValidiException.
     * - Oracolo: Esclude i docenti impegnati nella fascia richiesta e applica il filtro testuale;
     *   lancia DatiNonValidiException se data o orari sono nulli/incoerenti.
     */
    @Test
    public void testFindDocentiDisponibili() {
        LocalDate giorno = prossimoGiornoLavorativo(DayOfWeek.MONDAY, LocalDate.now().plusDays(1));
        prenotazioneService.addPrenotazioneSingola(
                "F1-01", "m.rossi@unisa.it", giorno, LocalTime.of(9, 0), LocalTime.of(11, 0), "Lezione", "Impegno"
        );

        // 1. Fascia 09:00-11:00 senza filtro -> solo Luigi Bianchi
        List<Docente> disponibili9_11 = prenotazioneService.findDocentiDisponibili(
                giorno, LocalTime.of(9, 0), LocalTime.of(11, 0), null
        );
        assertEquals(Collections.singletonList(docenteBianchi), disponibili9_11);

        // 2. Fascia adiacente 11:00-13:00 con filtro parziale su cognome
        List<Docente> disponibili11_13 = prenotazioneService.findDocentiDisponibili(
                giorno, LocalTime.of(11, 0), LocalTime.of(13, 0), "  ROS  "
        );
        assertEquals(Collections.singletonList(docenteRossi), disponibili11_13);

        // 3. Parametri non validi
        assertThrows(DatiNonValidiException.class, () -> prenotazioneService.findDocentiDisponibili(
                null, LocalTime.of(9, 0), LocalTime.of(11, 0), ""
        ));
        assertThrows(DatiNonValidiException.class, () -> prenotazioneService.findDocentiDisponibili(
                giorno, LocalTime.of(12, 0), LocalTime.of(10, 0), ""
        ));
    }

    /**
     * @brief Verifica isGiornoFestivo() su festività fisse, Pasqua, Pasquetta, feriale e null.
     *
     * @details
     * - Tecniche: Equivalence Testing (festivi nazionali fissi e mobili vs giorno feriale)
     *   + Boundary Testing (riferimento null).
     * - Partizioni/Confini: 1° gennaio, 25 aprile, 15 agosto, 25 dicembre;
     *   Pasqua 2026 (2026-04-05) e Pasquetta 2026 (2026-04-06); martedì feriale (2026-03-10); null.
     * - Oracolo: Restituisce true per tutte le festività fisse e mobili; false per giorni non festivi e null.
     */
    @Test
    public void testIsGiornoFestivo() {
        // Festività fisse
        assertTrue(prenotazioneService.isGiornoFestivo(LocalDate.of(2026, 1, 1)));
        assertTrue(prenotazioneService.isGiornoFestivo(LocalDate.of(2026, 4, 25)));
        assertTrue(prenotazioneService.isGiornoFestivo(LocalDate.of(2026, 8, 15)));
        assertTrue(prenotazioneService.isGiornoFestivo(LocalDate.of(2026, 12, 25)));

        // Festività mobili (Pasqua e Pasquetta 2026)
        assertTrue(prenotazioneService.isGiornoFestivo(LocalDate.of(2026, 4, 5)));
        assertTrue(prenotazioneService.isGiornoFestivo(LocalDate.of(2026, 4, 6)));

        // Giorno feriale e boundary null
        assertFalse(prenotazioneService.isGiornoFestivo(LocalDate.of(2026, 3, 10)));
        assertFalse(prenotazioneService.isGiornoFestivo(null));
    }

    /*  -------------------- HELPER PER DATE FUTURE DETERMINISTICHE --------------------  */

    private LocalDate prossimoGiorno(DayOfWeek targetDay, LocalDate daData) {
        LocalDate d = daData;
        while (d.getDayOfWeek() != targetDay) {
            d = d.plusDays(1);
        }
        return d;
    }

    private LocalDate prossimoGiornoLavorativo(DayOfWeek targetDay, LocalDate daData) {
        LocalDate d = prossimoGiorno(targetDay, daData);
        while (prenotazioneService.isGiornoFestivo(d)) {
            d = d.plusWeeks(1);
        }
        return d;
    }

    /*  -------------------- TEST STUB IN MEMORIA --------------------  */

    private static class InMemoryPrenotazioneDao implements Dao<Prenotazione, String> {
        private final List<Prenotazione> store = new ArrayList<>();

        @Override
        public void save(Prenotazione entita) {
            store.add(entita);
        }

        @Override
        public void update(Prenotazione entita) {
            for (int i = 0; i < store.size(); i++) {
                if (store.get(i).getId().equals(entita.getId())) {
                    store.set(i, entita);
                    return;
                }
            }
            throw new EntitaNonTrovataException("Prenotazione non trovata: " + entita.getId());
        }

        @Override
        public void delete(String id) {
            for (int i = 0; i < store.size(); i++) {
                if (store.get(i).getId().equals(id)) {
                    store.remove(i);
                    return;
                }
            }
            throw new EntitaNonTrovataException("Prenotazione non trovata: " + id);
        }

        @Override
        public Optional<Prenotazione> findById(String id) {
            for (Prenotazione p : store) {
                if (p.getId().equals(id)) {
                    return Optional.of(p);
                }
            }
            return Optional.empty();
        }

        @Override
        public List<Prenotazione> findAll() {
            return new ArrayList<>(store);
        }
    }

    private static class InMemoryAulaDao implements Dao<Aula, String> {
        private final List<Aula> store = new ArrayList<>();

        @Override
        public void save(Aula entita) {
            store.add(entita);
        }

        @Override
        public void update(Aula entita) {
            for (int i = 0; i < store.size(); i++) {
                if (store.get(i).getId().equalsIgnoreCase(entita.getId())) {
                    store.set(i, entita);
                    return;
                }
            }
            throw new EntitaNonTrovataException("Aula non trovata: " + entita.getId());
        }

        @Override
        public void delete(String id) {
            for (int i = 0; i < store.size(); i++) {
                if (store.get(i).getId().equalsIgnoreCase(id)) {
                    store.remove(i);
                    return;
                }
            }
            throw new EntitaNonTrovataException("Aula non trovata: " + id);
        }

        @Override
        public Optional<Aula> findById(String id) {
            for (Aula a : store) {
                if (a.getId().equalsIgnoreCase(id)) {
                    return Optional.of(a);
                }
            }
            return Optional.empty();
        }

        @Override
        public List<Aula> findAll() {
            return new ArrayList<>(store);
        }
    }

    private static class InMemoryDocenteDao implements Dao<Docente, String> {
        private final List<Docente> store = new ArrayList<>();

        @Override
        public void save(Docente entita) {
            store.add(entita);
        }

        @Override
        public void update(Docente entita) {
            for (int i = 0; i < store.size(); i++) {
                if (store.get(i).getEmail().equalsIgnoreCase(entita.getEmail())) {
                    store.set(i, entita);
                    return;
                }
            }
            throw new EntitaNonTrovataException("Docente non trovato: " + entita.getEmail());
        }

        @Override
        public void delete(String email) {
            for (int i = 0; i < store.size(); i++) {
                if (store.get(i).getEmail().equalsIgnoreCase(email)) {
                    store.remove(i);
                    return;
                }
            }
            throw new EntitaNonTrovataException("Docente non trovato: " + email);
        }

        @Override
        public Optional<Docente> findById(String email) {
            for (Docente d : store) {
                if (d.getEmail().equalsIgnoreCase(email)) {
                    return Optional.of(d);
                }
            }
            return Optional.empty();
        }

        @Override
        public List<Docente> findAll() {
            return new ArrayList<>(store);
        }
    }

    private static class InMemoryOperatoreDao implements Dao<Operatore, String> {
        private final Operatore operatore;

        InMemoryOperatoreDao(Operatore operatore) {
            this.operatore = operatore;
        }

        @Override
        public void save(Operatore entita) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void update(Operatore entita) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void delete(String id) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<Operatore> findById(String id) {
            if (operatore != null && operatore.getUsername().equals(id)) {
                return Optional.of(operatore);
            }
            return Optional.empty();
        }

        @Override
        public List<Operatore> findAll() {
            return operatore != null ? Collections.singletonList(operatore) : Collections.emptyList();
        }
    }
}