/**
 * @file DocenteServiceTest.java
 *
 * @brief Suite di unit test Black-Box per il servizio applicativo DocenteService.
 *
 * @details Verifica il comportamento pubblico di DocenteService esclusivamente tramite tecniche
 * di Black-Box Testing (Equivalence Testing e Boundary Testing) basate sulla specifica,
 * isolando il servizio tramite stub in memoria dei DAO:
 * - isNomeCognomeValido(): stringhe alfabetiche (inclusi accenti, spazi, apostrofi) vs null,
 *   stringhe vuote, soli spazi, cifre e simboli speciali.
 * - isEmailValida(): formato @unisa.it valido (con trim e case-insensitivity) vs null, vuota,
 *   domini esterni o sintassi non valida.
 * - existsEmail(): e-mail presente (esatta e normalizzata) vs assente, null o vuota.
 * - addDocente(): inserimento valido, duplicato (EntitaGiaEsistenteException), null
 *   (DatiNonValidiException) e sessione non autenticata (OperatoreNonAutenticatoException).
 * - updateDocente(): aggiornamento valido con sincronizzazione delle prenotazioni associate,
 *   docente inesistente (EntitaNonTrovataException), null e sessione non autenticata.
 * - removeDocente(): rimozione valida con cancellazione a cascata delle prenotazioni del docente,
 *   docente inesistente, e-mail nulla/vuota e sessione non autenticata.
 * - findDocente(): ricerca parziale case-insensitive per cognome o e-mail, nessun riscontro e
 *   chiavi nulle/vuote.
 * - sortDocente(): ordinamento alfabetico crescente per cognome e, a parità, per nome,
 *   oltre al caso limite di archivio vuoto.
 *
 * @see com.github.alessandroaccardo.unihub.service.DocenteService
 * @see com.github.alessandroaccardo.unihub.persistence.Dao
 * 
 * @author Francesco D'Amora
 */
package com.github.alessandroaccardo.unihub.service;

import com.github.alessandroaccardo.unihub.exception.DatiNonValidiException;
import com.github.alessandroaccardo.unihub.exception.EntitaGiaEsistenteException;
import com.github.alessandroaccardo.unihub.exception.EntitaNonTrovataException;
import com.github.alessandroaccardo.unihub.exception.OperatoreNonAutenticatoException;
import com.github.alessandroaccardo.unihub.model.Aula;
import com.github.alessandroaccardo.unihub.model.Campus;
import com.github.alessandroaccardo.unihub.model.Docente;
import com.github.alessandroaccardo.unihub.model.Edificio;
import com.github.alessandroaccardo.unihub.model.Operatore;
import com.github.alessandroaccardo.unihub.model.Piano;
import com.github.alessandroaccardo.unihub.model.Prenotazione;
import com.github.alessandroaccardo.unihub.model.TipoAttivita;
import com.github.alessandroaccardo.unihub.persistence.Dao;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @class DocenteServiceTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box con Test Stub) per DocenteService.
 */
public class DocenteServiceTest {

    private InMemoryDocenteDao docenteDaoStub;
    private InMemoryPrenotazioneDao prenotazioneDaoStub;
    private DocenteService docenteService;

    private Docente docenteRossiMario;
    private Docente docenteRossiAnna;
    private Docente docenteBianchiLuigi;
    private Aula aulaDefault;

    public DocenteServiceTest() {
    }

    @BeforeAll
    public static void setUpClass() {
    }

    @AfterAll
    public static void tearDownClass() {
    }

    /**
     * @brief Inizializza la sessione operatore, gli stub DAO in memoria e la fixture dei docenti prima di ogni test.
     */
    @BeforeEach
    public void setUp() {
        OperatoreService opService = OperatoreService.getInstance();
        String hash = opService.hashPassword("password123");
        opService.init(new InMemoryOperatoreDao(new Operatore("segreteria", hash)));
        opService.login("segreteria", "password123");

        docenteRossiMario = new Docente("Mario", "Rossi", "m.rossi@unisa.it", "DIEM", "Ingegneria del Software", "");
        docenteRossiAnna = new Docente("Anna", "Rossi", "a.rossi@unisa.it", "DI", "Algoritmi", "");
        docenteBianchiLuigi = new Docente("Luigi", "Bianchi", "l.bianchi@unisa.it", "DIEM", "Basi di Dati", "");

        docenteDaoStub = new InMemoryDocenteDao();
        docenteDaoStub.save(docenteRossiMario);
        docenteDaoStub.save(docenteRossiAnna);
        docenteDaoStub.save(docenteBianchiLuigi);

        aulaDefault = new Aula(
                new Campus("Fisciano"),
                new Edificio("Edificio F"),
                new Piano("Piano Terra"),
                "Aula F1",
                "F1-01",
                120
        );

        prenotazioneDaoStub = new InMemoryPrenotazioneDao();
        prenotazioneDaoStub.save(new Prenotazione(
                aulaDefault,
                docenteRossiMario,
                TipoAttivita.LEZIONE,
                "Ingegneria del Software",
                "PREN-01",
                LocalDate.of(2026, 12, 20),
                LocalTime.of(9, 0),
                LocalTime.of(11, 0)
        ));
        prenotazioneDaoStub.save(new Prenotazione(
                aulaDefault,
                docenteBianchiLuigi,
                TipoAttivita.LEZIONE,
                "Basi di Dati",
                "PREN-02",
                LocalDate.of(2026, 12, 21),
                LocalTime.of(11, 0),
                LocalTime.of(13, 0)
        ));

        docenteService = new DocenteService(docenteDaoStub, prenotazioneDaoStub);
    }

    /**
     * @brief Termina la sessione dell'operatore e azzera i riferimenti della fixture al termine di ogni test.
     */
    @AfterEach
    public void tearDown() {
        OperatoreService.getInstance().logout();
        docenteService = null;
        prenotazioneDaoStub = null;
        docenteDaoStub = null;
    }

    /**
     * @brief Verifica il metodo isNomeCognomeValido() su input validi, normalizzabili e non validi.
     *
     * @details
     * - Tecniche: Equivalence Testing (valido vs non valido) + Boundary Testing (accenti, apostrofi,
     *   spazi esterni, null, stringa vuota, soli spazi, cifre e simboli speciali).
     * - Partizioni/Confini: "Mario", "  Niccolò  ", "D'Angelo", "De Luca";
     *   null, "", "   ", "Mario2", "Rossi!", "Mario@unisa".
     * - Oracolo: Restituisce true per le stringhe alfabetiche valide (anche con accenti, apostrofi e spazi);
     *   false per tutti gli input nulli, vuoti o contenenti cifre/simboli non ammessi.
     */
    @Test
    public void testIsNomeCognomeValido() {
        // Classi valide e boundary ammessi
        assertTrue(docenteService.isNomeCognomeValido("Mario"));
        assertTrue(docenteService.isNomeCognomeValido("  Niccolò  "));
        assertTrue(docenteService.isNomeCognomeValido("D'Angelo"));
        assertTrue(docenteService.isNomeCognomeValido("De Luca"));

        // Classi non valide e boundary vietati
        assertFalse(docenteService.isNomeCognomeValido(null));
        assertFalse(docenteService.isNomeCognomeValido(""));
        assertFalse(docenteService.isNomeCognomeValido("   "));
        assertFalse(docenteService.isNomeCognomeValido("Mario2"));
        assertFalse(docenteService.isNomeCognomeValido("Rossi!"));
        assertFalse(docenteService.isNomeCognomeValido("Mario@unisa"));
    }

    /**
     * @brief Verifica il metodo isEmailValida() su formati istituzionali validi e non validi.
     *
     * @details
     * - Tecniche: Equivalence Testing (e-mail istituzionale valida vs non valida) + Boundary Testing
     *   (trim spazi esterni, maiuscole, caratteri '.', '_', '-', prefisso mancante, dominio esterno, spazi interni, null).
     * - Partizioni/Confini: "m.rossi@unisa.it", "  M.Rossi_1-2@UNISA.IT  ";
     *   null, "", "   ", "@unisa.it", "m.rossi@gmail.com", "mario rossi@unisa.it".
     * - Oracolo: Restituisce true per le e-mail conformi al formato @unisa.it; false negli altri casi.
     */
    @Test
    public void testIsEmailValida() {
        // Classi valide e boundary normalizzazione
        assertTrue(docenteService.isEmailValida("m.rossi@unisa.it"));
        assertTrue(docenteService.isEmailValida("  M.Rossi_1-2@UNISA.IT  "));

        // Classi non valide e boundary
        assertFalse(docenteService.isEmailValida(null));
        assertFalse(docenteService.isEmailValida(""));
        assertFalse(docenteService.isEmailValida("   "));
        assertFalse(docenteService.isEmailValida("@unisa.it"));
        assertFalse(docenteService.isEmailValida("m.rossi@gmail.com"));
        assertFalse(docenteService.isEmailValida("mario rossi@unisa.it"));
    }

    /**
     * @brief Verifica il metodo existsEmail() su e-mail presente, normalizzata, assente e input nulli/vuoti.
     *
     * @details
     * - Tecniche: Equivalence Testing (presente vs assente) + Boundary Testing (spazi esterni,
     *   case-insensitivity, null, stringa vuota, soli spazi).
     * - Partizioni/Confini: "m.rossi@unisa.it", "  M.ROSSI@UNISA.IT  ", "inesistente@unisa.it", null, "", "   ".
     * - Oracolo: Restituisce true per le e-mail già presenti (anche con spazi/maiuscole); false altrimenti.
     */
    @Test
    public void testExistsEmail() {
        // Classe valida presente + boundary case/spazi
        assertTrue(docenteService.existsEmail("m.rossi@unisa.it"));
        assertTrue(docenteService.existsEmail("  M.ROSSI@UNISA.IT  "));

        // Classe assente + boundary null/vuoto/spazi
        assertFalse(docenteService.existsEmail("inesistente@unisa.it"));
        assertFalse(docenteService.existsEmail(null));
        assertFalse(docenteService.existsEmail(""));
        assertFalse(docenteService.existsEmail("   "));
    }

    /**
     * @brief Verifica il metodo addDocente() su inserimento valido, duplicato, null e sessione non autenticata.
     *
     * @details
     * - Tecniche: Equivalence Testing (nuovo docente vs duplicato vs sessione chiusa) + Boundary Testing (null).
     * - Partizioni/Confini: Nuovo docente ("g.verdi@unisa.it"); docente con e-mail già esistente
     *   in maiuscolo ("M.ROSSI@UNISA.IT"); riferimento null; invocazione dopo logout().
     * - Oracolo: Salva e restituisce il nuovo docente; lancia EntitaGiaEsistenteException per duplicato,
     *   DatiNonValidiException per null e OperatoreNonAutenticatoException a sessione chiusa.
     */
    @Test
    public void testAddDocente() {
        // Arrange
        Docente nuovoDocente = new Docente("Giuseppe", "Verdi", "g.verdi@unisa.it");
        Docente duplicatoCaseDiverso = new Docente("Mario", "Rossi", "M.ROSSI@UNISA.IT");

        // Act (classe valida)
        Docente salvato = docenteService.addDocente(nuovoDocente);

        // Assert
        assertEquals(nuovoDocente, salvato);
        assertTrue(docenteService.existsEmail("g.verdi@unisa.it"));

        // Act & Assert (classe non valida: duplicato e boundary null)
        assertThrows(EntitaGiaEsistenteException.class, () -> docenteService.addDocente(duplicatoCaseDiverso));
        assertThrows(DatiNonValidiException.class, () -> docenteService.addDocente(null));

        // Act & Assert (classe non valida: operatore non autenticato)
        OperatoreService.getInstance().logout();
        Docente docenteSenzaAuth = new Docente("Paolo", "Neri", "p.neri@unisa.it");
        assertThrows(OperatoreNonAutenticatoException.class, () -> docenteService.addDocente(docenteSenzaAuth));
    }

    /**
     * @brief Verifica il metodo updateDocente() su aggiornamento valido, sincronizzazione prenotazioni, assente, null e auth.
     *
     * @details
     * - Tecniche: Equivalence Testing (docente esistente vs inesistente vs sessione chiusa) + Boundary Testing (null).
     * - Partizioni/Confini: Docente esistente ("m.rossi@unisa.it") con nome, cognome e dipartimento aggiornati;
     *   docente inesistente ("x.fantasma@unisa.it"); riferimento null; invocazione dopo logout().
     * - Oracolo: Aggiorna il docente in anagrafica e sincronizza i suoi dati nelle prenotazioni associate;
     *   lancia EntitaNonTrovataException se inesistente, DatiNonValidiException per null e
     *   OperatoreNonAutenticatoException se non autenticato.
     */
    @Test
    public void testUpdateDocente() {
        // Arrange
        Docente modificato = new Docente("Mariano", "Rossi", "m.rossi@unisa.it", "DI", "Nuova bio", "/img/new.png");
        Docente inesistente = new Docente("Luca", "Fantasma", "x.fantasma@unisa.it");

        // Act (classe valida)
        Docente result = docenteService.updateDocente(modificato);

        // Assert (anagrafica e sincronizzazione prenotazioni associate)
        assertEquals("Mariano", result.getNome());
        assertEquals("DI", docenteDaoStub.findById("m.rossi@unisa.it").get().getDipartimento());
        Prenotazione prenAggiornata = prenotazioneDaoStub.findById("PREN-01").get();
        assertEquals("Mariano", prenAggiornata.getDocente().getNome());
        assertEquals("DI", prenAggiornata.getDocente().getDipartimento());

        // Act & Assert (classe non valida: inesistente e boundary null)
        assertThrows(EntitaNonTrovataException.class, () -> docenteService.updateDocente(inesistente));
        assertThrows(DatiNonValidiException.class, () -> docenteService.updateDocente(null));

        // Act & Assert (classe non valida: operatore non autenticato)
        OperatoreService.getInstance().logout();
        assertThrows(OperatoreNonAutenticatoException.class, () -> docenteService.updateDocente(modificato));
    }

    /**
     * @brief Verifica il metodo removeDocente() su rimozione a cascata, assenza, input nulli/vuoti e autenticazione.
     *
     * @details
     * - Tecniche: Equivalence Testing (presente vs assente vs sessione chiusa) + Boundary Testing
     *   (normalizzazione trim/maiuscole, null, stringa vuota, soli spazi).
     * - Partizioni/Confini: "  M.ROSSI@UNISA.IT  ", "inesistente@unisa.it", null, "", "   ", chiamata dopo logout().
     * - Oracolo: Elimina il docente e a cascata la sua prenotazione PREN-01 mantenendo intatta PREN-02;
     *   lancia EntitaNonTrovataException se assente, DatiNonValidiException per e-mail nulla/vuota
     *   e OperatoreNonAutenticatoException se l'operatore non è autenticato.
     */
    @Test
    public void testRemoveDocente() {
        // Act (classe valida + boundary normalizzazione)
        docenteService.removeDocente("  M.ROSSI@UNISA.IT  ");

        // Assert (rimosso docente + rimozione a cascata delle sue prenotazioni)
        assertFalse(docenteService.existsEmail("m.rossi@unisa.it"));
        assertFalse(prenotazioneDaoStub.findById("PREN-01").isPresent());
        assertTrue(prenotazioneDaoStub.findById("PREN-02").isPresent());

        // Act & Assert (classe non valida: inesistente e boundary null/vuoto/spazi)
        assertThrows(EntitaNonTrovataException.class, () -> docenteService.removeDocente("inesistente@unisa.it"));
        assertThrows(DatiNonValidiException.class, () -> docenteService.removeDocente(null));
        assertThrows(DatiNonValidiException.class, () -> docenteService.removeDocente(""));
        assertThrows(DatiNonValidiException.class, () -> docenteService.removeDocente("   "));

        // Act & Assert (classe non valida: operatore non autenticato)
        OperatoreService.getInstance().logout();
        assertThrows(OperatoreNonAutenticatoException.class, () -> docenteService.removeDocente("l.bianchi@unisa.it"));
    }

    /**
     * @brief Verifica il metodo findDocente() su ricerca parziale per cognome o e-mail, assenza e input nulli/vuoti.
     *
     * @details
     * - Tecniche: Equivalence Testing (match parziale su cognome/e-mail vs nessun match)
     *   + Boundary Testing (case-insensitivity, null, stringa vuota, soli spazi).
     * - Partizioni/Confini: "ros" (match su cognome Rossi -> 2 docenti ordinati),
     *   "l.bianchi@" (match su e-mail), "inesistente", null, "", "   ".
     * - Oracolo: Restituisce i docenti corrispondenti ordinati alfabeticamente, lista vuota se assenti,
     *   e l'elenco completo ordinato per chiavi nulle o vuote.
     */
    @Test
    public void testFindDocente() {
        // Match parziale su cognome (case-insensitive) con verifica ordinamento Anna -> Mario
        List<Docente> perCognome = docenteService.findDocente("  ROS  ");
        assertEquals(2, perCognome.size());
        assertEquals("a.rossi@unisa.it", perCognome.get(0).getEmail());
        assertEquals("m.rossi@unisa.it", perCognome.get(1).getEmail());

        // Match parziale su e-mail
        List<Docente> perEmail = docenteService.findDocente("l.bianchi@");
        assertEquals(1, perEmail.size());
        assertEquals("l.bianchi@unisa.it", perEmail.get(0).getEmail());

        // Nessun riscontro
        assertTrue(docenteService.findDocente("inesistente").isEmpty());

        // Boundary null/vuota/soli spazi -> elenco completo ordinato
        assertEquals(3, docenteService.findDocente(null).size());
        assertEquals(3, docenteService.findDocente("").size());
        assertEquals(3, docenteService.findDocente("   ").size());
    }

    /**
     * @brief Verifica il metodo sortDocente() sull'ordinamento per cognome/nome e su archivio vuoto.
     *
     * @details
     * - Tecniche: Equivalence Testing (archivio popolato con tie-breaker sul nome)
     *   + Boundary Testing (archivio completamente vuoto).
     * - Partizioni/Confini: 3 docenti (Luigi Bianchi, Anna Rossi, Mario Rossi); archivio vuoto.
     * - Oracolo: Restituisce la lista ordinata Bianchi Luigi -> Rossi Anna -> Rossi Mario;
     *   restituisce una lista non nulla e vuota quando l'archivio non contiene docenti.
     */
    @Test
    public void testSortDocente() {
        // Act (archivio popolato)
        List<Docente> ordinati = docenteService.sortDocente();

        // Assert
        assertEquals(3, ordinati.size());
        assertEquals("l.bianchi@unisa.it", ordinati.get(0).getEmail());
        assertEquals("a.rossi@unisa.it", ordinati.get(1).getEmail());
        assertEquals("m.rossi@unisa.it", ordinati.get(2).getEmail());

        // Boundary: archivio vuoto
        DocenteService serviceVuoto = new DocenteService(new InMemoryDocenteDao());
        List<Docente> emptyResult = serviceVuoto.sortDocente();
        assertNotNull(emptyResult);
        assertTrue(emptyResult.isEmpty());
    }

    /*  -------------------- TEST STUB IN MEMORIA --------------------  */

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