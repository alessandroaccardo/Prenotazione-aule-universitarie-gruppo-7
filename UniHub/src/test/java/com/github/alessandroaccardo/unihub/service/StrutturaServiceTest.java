/**
 * @file StrutturaServiceTest.java
 *
 * @brief Suite di unit test Black-Box per il servizio applicativo StrutturaService.
 *
 * @details Verifica il comportamento pubblico di StrutturaService esclusivamente tramite tecniche
 * di Black-Box Testing (Equivalence Testing e Boundary Testing) basate sulla specifica,
 * isolando il servizio tramite stub in memoria dei DAO:
 * - addCampus(), removeCampus(), getTuttiCampus(), findCampus(): gestione del livello Campus,
 *   unicità case-insensitive, normalizzazione trim, ordinamento alfabetico, eliminazione a cascata
 *   delle aule collegate e verifica dell'autenticazione operatore.
 * - addEdificio(), removeEdificio(), getEdificiPerCampus(): gestione del livello Edificio
 *   all'interno di un Campus, duplicati, entità parent assenti, cancellazione a cascata e ordinamento.
 * - addPiano(), removePiano(), getPianiPerEdificio(): gestione del livello Piano all'interno
 *   di un Edificio, duplicati, entità parent assenti, cancellazione a cascata e ordinamento.
 *
 * @see com.github.alessandroaccardo.unihub.service.StrutturaService
 * @see com.github.alessandroaccardo.unihub.service.AulaService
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
import com.github.alessandroaccardo.unihub.model.Edificio;
import com.github.alessandroaccardo.unihub.model.Operatore;
import com.github.alessandroaccardo.unihub.model.Piano;
import com.github.alessandroaccardo.unihub.persistence.Dao;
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
 * @class StrutturaServiceTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box con Test Stub) per StrutturaService.
 */
public class StrutturaServiceTest {

    private InMemoryStrutturaDao strutturaDaoStub;
    private InMemoryAulaDao aulaDaoStub;
    private AulaService aulaService;
    private StrutturaService strutturaService;

    private Campus campusFisciano;
    private Campus campusBaronissi;
    private Edificio edificioF;
    private Edificio edificioE;
    private Piano pianoTerra;
    private Piano primoPiano;

    public StrutturaServiceTest() {
    }

    @BeforeAll
    public static void setUpClass() {
    }

    @AfterAll
    public static void tearDownClass() {
    }

    /**
     * @brief Inizializza la sessione operatore, gli stub DAO in memoria e la gerarchia di fixture.
     */
    @BeforeEach
    public void setUp() {
        OperatoreService opService = OperatoreService.getInstance();
        String hash = opService.hashPassword("password123");
        opService.init(new InMemoryOperatoreDao(new Operatore("segreteria", hash)));
        opService.login("segreteria", "password123");

        campusFisciano = new Campus("Fisciano");
        edificioF = new Edificio("Edificio F");
        edificioE = new Edificio("Edificio E");
        pianoTerra = new Piano("Piano Terra");
        primoPiano = new Piano("Primo Piano");

        edificioF.addPiano(primoPiano);
        edificioF.addPiano(pianoTerra);
        campusFisciano.addEdificio(edificioF);
        campusFisciano.addEdificio(edificioE);

        campusBaronissi = new Campus("Baronissi");
        Edificio edificioMed = new Edificio("Edificio A");
        Piano pianoMed = new Piano("Piano 1");
        edificioMed.addPiano(pianoMed);
        campusBaronissi.addEdificio(edificioMed);

        strutturaDaoStub = new InMemoryStrutturaDao();
        strutturaDaoStub.save(campusFisciano);
        strutturaDaoStub.save(campusBaronissi);

        aulaDaoStub = new InMemoryAulaDao();
        aulaDaoStub.save(new Aula(campusFisciano, edificioF, pianoTerra, "Aula F1", "F1-01", 100));
        aulaDaoStub.save(new Aula(campusFisciano, edificioF, primoPiano, "Aula F2", "F2-01", 80));
        aulaDaoStub.save(new Aula(campusFisciano, edificioE, new Piano("Piano 0"), "Aula E1", "E1-01", 60));
        aulaDaoStub.save(new Aula(campusBaronissi, edificioMed, pianoMed, "Aula B1", "B1-01", 90));

        aulaService = new AulaService(aulaDaoStub);
        strutturaService = new StrutturaService(strutturaDaoStub, aulaService);
    }

    /**
     * @brief Termina la sessione dell'operatore e azzera i riferimenti della fixture al termine di ogni test.
     */
    @AfterEach
    public void tearDown() {
        OperatoreService.getInstance().logout();
        strutturaService = null;
        aulaService = null;
        aulaDaoStub = null;
        strutturaDaoStub = null;
    }

    /**
     * @brief Verifica addCampus() su inserimento valido, normalizzazione, duplicato, null/vuoto e autenticazione.
     *
     * @details
     * - Tecniche: Equivalence Testing (nuovo campus vs duplicato vs sessione chiusa)
     *   + Boundary Testing (trim spazi ai margini, duplicato case-insensitive, null, "", "   ").
     * - Partizioni/Confini: "  Salerno Centro  "; "fisciano" (già presente); null, "", "   ";
     *   chiamata dopo logout().
     * - Oracolo: Crea, salva e restituisce il Campus normalizzato nel caso valido;
     *   lancia EntitaGiaEsistenteException per duplicati, DatiNonValidiException per null/vuoto/spazi
     *   e OperatoreNonAutenticatoException a sessione chiusa.
     */
    @Test
    public void testAddCampus() {
        // Classe valida + boundary trim
        Campus creato = strutturaService.addCampus("  Salerno Centro  ");
        assertNotNull(creato);
        assertEquals("Salerno Centro", creato.getNome());
        assertTrue(strutturaService.findCampus("Salerno Centro").isPresent());

        // Classi non valide: duplicato case-insensitive e boundary null/vuoto/spazi
        assertThrows(EntitaGiaEsistenteException.class, () -> strutturaService.addCampus("  FISCIANO  "));
        assertThrows(DatiNonValidiException.class, () -> strutturaService.addCampus(null));
        assertThrows(DatiNonValidiException.class, () -> strutturaService.addCampus(""));
        assertThrows(DatiNonValidiException.class, () -> strutturaService.addCampus("   "));

        // Operatore non autenticato
        OperatoreService.getInstance().logout();
        assertThrows(OperatoreNonAutenticatoException.class, () -> strutturaService.addCampus("Avellino"));
    }

    /**
     * @brief Verifica removeCampus() su rimozione a cascata delle aule, assenza, input nulli/vuoti e auth.
     *
     * @details
     * - Tecniche: Equivalence Testing (campus esistente vs inesistente vs sessione chiusa)
     *   + Boundary Testing (case-insensitivity con spazi esterni, null, "", "   ").
     * - Partizioni/Confini: "  fisciano  "; "Inesistente"; null, "", "   "; chiamata dopo logout().
     * - Oracolo: Elimina il Campus Fisciano e a cascata le aule F1-01, F2-01, E1-01 lasciando intatta B1-01;
     *   lancia EntitaNonTrovataException se assente, DatiNonValidiException per null/vuoto/spazi
     *   e OperatoreNonAutenticatoException se sloggato.
     */
    @Test
    public void testRemoveCampus() {
        // Rimozione valida con verifica cancellazione a cascata delle aule
        strutturaService.removeCampus("  fisciano  ");
        assertFalse(strutturaService.findCampus("Fisciano").isPresent());
        assertFalse(aulaDaoStub.findById("F1-01").isPresent());
        assertFalse(aulaDaoStub.findById("F2-01").isPresent());
        assertFalse(aulaDaoStub.findById("E1-01").isPresent());
        assertTrue(aulaDaoStub.findById("B1-01").isPresent());

        // Classe non valida: inesistente e boundary null/vuoto/spazi
        assertThrows(EntitaNonTrovataException.class, () -> strutturaService.removeCampus("Inesistente"));
        assertThrows(DatiNonValidiException.class, () -> strutturaService.removeCampus(null));
        assertThrows(DatiNonValidiException.class, () -> strutturaService.removeCampus(""));
        assertThrows(DatiNonValidiException.class, () -> strutturaService.removeCampus("   "));

        // Operatore non autenticato
        OperatoreService.getInstance().logout();
        assertThrows(OperatoreNonAutenticatoException.class, () -> strutturaService.removeCampus("Baronissi"));
    }

    /**
     * @brief Verifica getTuttiCampus() sull'ordinamento alfabetico case-insensitive e su archivio vuoto.
     *
     * @details
     * - Tecniche: Equivalence Testing (archivio popolato) + Boundary Testing (archivio vuoto).
     * - Partizioni/Confini: Archivio con [Fisciano, Baronissi]; archivio vuoto.
     * - Oracolo: Restituisce la lista ordinata [Baronissi, Fisciano];
     *   restituisce una lista non nulla e vuota quando l'archivio non contiene campus.
     */
    @Test
    public void testGetTuttiCampus() {
        List<Campus> campusList = strutturaService.getTuttiCampus();
        assertEquals(2, campusList.size());
        assertEquals("Baronissi", campusList.get(0).getNome());
        assertEquals("Fisciano", campusList.get(1).getNome());

        // Boundary: archivio vuoto
        StrutturaService serviceVuoto = new StrutturaService(new InMemoryStrutturaDao());
        List<Campus> emptyResult = serviceVuoto.getTuttiCampus();
        assertNotNull(emptyResult);
        assertTrue(emptyResult.isEmpty());
    }

    /**
     * @brief Verifica findCampus() su corrispondenza esatta, normalizzata, assenza e input nulli/vuoti.
     *
     * @details
     * - Tecniche: Equivalence Testing (presente vs assente) + Boundary Testing
     *   (case-insensitivity con spazi esterni, null, "", "   ").
     * - Partizioni/Confini: "Fisciano", "  BARONISSI  ", "Inesistente", null, "", "   ".
     * - Oracolo: Restituisce Optional valorizzato nei primi due casi; Optional.empty() negli altri.
     */
    @Test
    public void testFindCampus() {
        Optional<Campus> esatto = strutturaService.findCampus("Fisciano");
        assertTrue(esatto.isPresent());
        assertEquals("Fisciano", esatto.get().getNome());

        Optional<Campus> normalizzato = strutturaService.findCampus("  BARONISSI  ");
        assertTrue(normalizzato.isPresent());
        assertEquals("Baronissi", normalizzato.get().getNome());

        assertFalse(strutturaService.findCampus("Inesistente").isPresent());
        assertFalse(strutturaService.findCampus(null).isPresent());
        assertFalse(strutturaService.findCampus("").isPresent());
        assertFalse(strutturaService.findCampus("   ").isPresent());
    }

    /**
     * @brief Verifica addEdificio() su inserimento valido, duplicato, campus assente, null/vuoto e auth.
     *
     * @details
     * - Tecniche: Equivalence Testing (inserimento valido vs duplicato vs campus inesistente vs sessione chiusa)
     *   + Boundary Testing (trim su nomi, null, "", "   ").
     * - Partizioni/Confini: ("  fisciano  ", "  Edificio D  "); ("Fisciano", "edificio f");
     *   ("Inesistente", "Edificio X"); parametri null/vuoti; chiamata dopo logout().
     * - Oracolo: Crea, associa al Campus e restituisce l'Edificio normalizzato; lancia le eccezioni
     *   specifiche per duplicati, campus inesistente, dati invalidi e operatore non autenticato.
     */
    @Test
    public void testAddEdificio() {
        Edificio aggiunto = strutturaService.addEdificio("  fisciano  ", "  Edificio D  ");
        assertNotNull(aggiunto);
        assertEquals("Edificio D", aggiunto.getNome());
        assertTrue(strutturaService.findCampus("Fisciano").get().getEdificio("Edificio D").isPresent());

        assertThrows(EntitaGiaEsistenteException.class, () -> strutturaService.addEdificio("Fisciano", "edificio f"));
        assertThrows(EntitaNonTrovataException.class, () -> strutturaService.addEdificio("Inesistente", "Edificio X"));
        assertThrows(DatiNonValidiException.class, () -> strutturaService.addEdificio(null, "Edificio X"));
        assertThrows(DatiNonValidiException.class, () -> strutturaService.addEdificio("Fisciano", ""));
        assertThrows(DatiNonValidiException.class, () -> strutturaService.addEdificio("Fisciano", "   "));

        OperatoreService.getInstance().logout();
        assertThrows(OperatoreNonAutenticatoException.class, () -> strutturaService.addEdificio("Fisciano", "Edificio G"));
    }

    /**
     * @brief Verifica removeEdificio() su rimozione a cascata, entità assenti, input nulli/vuoti e auth.
     *
     * @details
     * - Tecniche: Equivalence Testing (edificio esistente vs assente vs campus assente vs sessione chiusa)
     *   + Boundary Testing (case-insensitivity con spazi esterni, null, "", "   ").
     * - Partizioni/Confini: ("  fisciano  ", "  edificio f  "); ("Fisciano", "Edificio Z");
     *   ("Inesistente", "Edificio E"); parametri null/vuoti; chiamata dopo logout().
     * - Oracolo: Rimuove l'Edificio F e a cascata F1-01 e F2-01 preservando E1-01 e B1-01;
     *   lancia le eccezioni previste nei casi non validi.
     */
    @Test
    public void testRemoveEdificio() {
        strutturaService.removeEdificio("  fisciano  ", "  edificio f  ");
        assertFalse(strutturaService.findCampus("Fisciano").get().getEdificio("Edificio F").isPresent());
        assertFalse(aulaDaoStub.findById("F1-01").isPresent());
        assertFalse(aulaDaoStub.findById("F2-01").isPresent());
        assertTrue(aulaDaoStub.findById("E1-01").isPresent());
        assertTrue(aulaDaoStub.findById("B1-01").isPresent());

        assertThrows(EntitaNonTrovataException.class, () -> strutturaService.removeEdificio("Fisciano", "Edificio Z"));
        assertThrows(EntitaNonTrovataException.class, () -> strutturaService.removeEdificio("Inesistente", "Edificio E"));
        assertThrows(DatiNonValidiException.class, () -> strutturaService.removeEdificio(null, "Edificio E"));
        assertThrows(DatiNonValidiException.class, () -> strutturaService.removeEdificio("Fisciano", "   "));

        OperatoreService.getInstance().logout();
        assertThrows(OperatoreNonAutenticatoException.class, () -> strutturaService.removeEdificio("Fisciano", "Edificio E"));
    }

    /**
     * @brief Verifica getEdificiPerCampus() su ordinamento alfabetico, campus senza edifici, assente e null/vuoto.
     *
     * @details
     * - Tecniche: Equivalence Testing (campus con edifici vs campus inesistente)
     *   + Boundary Testing (campus senza edifici, case-insensitivity, null, "", "   ").
     * - Partizioni/Confini: "  fisciano  " (contiene Edificio F, Edificio E); campus "Salerno" vuoto;
     *   "Inesistente"; null, "", "   ".
     * - Oracolo: Restituisce [Edificio E, Edificio F] ordinati alfabeticamente per Fisciano;
     *   lista vuota per campus senza edifici; lancia EntitaNonTrovataException/DatiNonValidiException nei casi errati.
     */
    @Test
    public void testGetEdificiPerCampus() {
        List<Edificio> edifici = strutturaService.getEdificiPerCampus("  fisciano  ");
        assertEquals(2, edifici.size());
        assertEquals("Edificio E", edifici.get(0).getNome());
        assertEquals("Edificio F", edifici.get(1).getNome());

        // Boundary: campus senza edifici
        strutturaService.addCampus("Salerno");
        assertTrue(strutturaService.getEdificiPerCampus("Salerno").isEmpty());

        assertThrows(EntitaNonTrovataException.class, () -> strutturaService.getEdificiPerCampus("Inesistente"));
        assertThrows(DatiNonValidiException.class, () -> strutturaService.getEdificiPerCampus(null));
        assertThrows(DatiNonValidiException.class, () -> strutturaService.getEdificiPerCampus(""));
        assertThrows(DatiNonValidiException.class, () -> strutturaService.getEdificiPerCampus("   "));
    }

    /**
     * @brief Verifica addPiano() su inserimento valido, duplicato, parent assenti, null/vuoto e auth.
     *
     * @details
     * - Tecniche: Equivalence Testing (inserimento valido vs duplicato vs campus/edificio assenti vs auth)
     *   + Boundary Testing (trim spazi ai margini, duplicato case-insensitive, null, "", "   ").
     * - Partizioni/Confini: ("  fisciano  ", "  edificio f  ", "  Secondo Piano  ");
     *   ("Fisciano", "Edificio F", "piano terra"); ("Fisciano", "Edificio Z", "P1"); ("Inesistente", "Edificio F", "P1");
     *   parametri null/vuoti; chiamata dopo logout().
     * - Oracolo: Crea e associa il Piano normalizzato; lancia le eccezioni attese nei casi non validi.
     */
    @Test
    public void testAddPiano() {
        Piano creato = strutturaService.addPiano("  fisciano  ", "  edificio f  ", "  Secondo Piano  ");
        assertNotNull(creato);
        assertEquals("Secondo Piano", creato.getNome());
        assertTrue(strutturaService.findCampus("Fisciano").get().getEdificio("Edificio F").get()
                .getPiano("Secondo Piano").isPresent());

        assertThrows(EntitaGiaEsistenteException.class, () -> strutturaService.addPiano("Fisciano", "Edificio F", "piano terra"));
        assertThrows(EntitaNonTrovataException.class, () -> strutturaService.addPiano("Fisciano", "Edificio Z", "P1"));
        assertThrows(EntitaNonTrovataException.class, () -> strutturaService.addPiano("Inesistente", "Edificio F", "P1"));
        assertThrows(DatiNonValidiException.class, () -> strutturaService.addPiano(null, "Edificio F", "P1"));
        assertThrows(DatiNonValidiException.class, () -> strutturaService.addPiano("Fisciano", "", "P1"));
        assertThrows(DatiNonValidiException.class, () -> strutturaService.addPiano("Fisciano", "Edificio F", "   "));

        OperatoreService.getInstance().logout();
        assertThrows(OperatoreNonAutenticatoException.class, () -> strutturaService.addPiano("Fisciano", "Edificio F", "Terzo Piano"));
    }

    /**
     * @brief Verifica removePiano() su rimozione a cascata delle aule del piano, entità assenti, null/vuoto e auth.
     *
     * @details
     * - Tecniche: Equivalence Testing (piano esistente vs assente vs parent assenti vs sessione chiusa)
     *   + Boundary Testing (case-insensitivity con spazi esterni, null, "", "   ").
     * - Partizioni/Confini: ("  fisciano  ", "  edificio f  ", "  piano terra  ");
     *   ("Fisciano", "Edificio F", "Piano Fantasma"); ("Fisciano", "Edificio Z", "Piano Terra");
     *   parametri null/vuoti; chiamata dopo logout().
     * - Oracolo: Elimina Piano Terra e la sola aula F1-01 lasciando intatte F2-01 (su Primo Piano), E1-01 e B1-01;
     *   lancia le eccezioni specifiche nei casi non validi.
     */
    @Test
    public void testRemovePiano() {
        strutturaService.removePiano("  fisciano  ", "  edificio f  ", "  piano terra  ");
        assertFalse(strutturaService.findCampus("Fisciano").get().getEdificio("Edificio F").get()
                .getPiano("Piano Terra").isPresent());
        assertFalse(aulaDaoStub.findById("F1-01").isPresent());
        assertTrue(aulaDaoStub.findById("F2-01").isPresent());
        assertTrue(aulaDaoStub.findById("E1-01").isPresent());
        assertTrue(aulaDaoStub.findById("B1-01").isPresent());

        assertThrows(EntitaNonTrovataException.class, () -> strutturaService.removePiano("Fisciano", "Edificio F", "Piano Fantasma"));
        assertThrows(EntitaNonTrovataException.class, () -> strutturaService.removePiano("Fisciano", "Edificio Z", "Piano Terra"));
        assertThrows(DatiNonValidiException.class, () -> strutturaService.removePiano("Fisciano", "Edificio F", null));
        assertThrows(DatiNonValidiException.class, () -> strutturaService.removePiano("Fisciano", "Edificio F", "   "));

        OperatoreService.getInstance().logout();
        assertThrows(OperatoreNonAutenticatoException.class, () -> strutturaService.removePiano("Fisciano", "Edificio F", "Primo Piano"));
    }

    /**
     * @brief Verifica getPianiPerEdificio() su ordinamento alfabetico, edificio senza piani, entità assenti e null/vuoto.
     *
     * @details
     * - Tecniche: Equivalence Testing (edificio con piani vs entità inesistenti)
     *   + Boundary Testing (edificio privo di piani, case-insensitivity, null, "", "   ").
     * - Partizioni/Confini: ("  fisciano  ", "  edificio f  ") -> [Piano Terra, Primo Piano];
     *   ("Fisciano", "Edificio E") -> vuoto; ("Fisciano", "Edificio Z"); ("Inesistente", "Edificio F");
     *   parametri null/vuoti.
     * - Oracolo: Restituisce i piani ordinati alfabeticamente per Edificio F, lista vuota per Edificio E,
     *   e lancia EntitaNonTrovataException/DatiNonValidiException nei casi errati.
     */
    @Test
    public void testGetPianiPerEdificio() {
        List<Piano> piani = strutturaService.getPianiPerEdificio("  fisciano  ", "  edificio f  ");
        assertEquals(2, piani.size());
        assertEquals("Piano Terra", piani.get(0).getNome());
        assertEquals("Primo Piano", piani.get(1).getNome());

        // Boundary: edificio senza piani
        assertTrue(strutturaService.getPianiPerEdificio("Fisciano", "Edificio E").isEmpty());

        assertThrows(EntitaNonTrovataException.class, () -> strutturaService.getPianiPerEdificio("Fisciano", "Edificio Z"));
        assertThrows(EntitaNonTrovataException.class, () -> strutturaService.getPianiPerEdificio("Inesistente", "Edificio F"));
        assertThrows(DatiNonValidiException.class, () -> strutturaService.getPianiPerEdificio(null, "Edificio F"));
        assertThrows(DatiNonValidiException.class, () -> strutturaService.getPianiPerEdificio("Fisciano", ""));
        assertThrows(DatiNonValidiException.class, () -> strutturaService.getPianiPerEdificio("Fisciano", "   "));
    }

    /* -------------------- TEST STUB IN MEMORIA -------------------- */

    private static class InMemoryStrutturaDao implements Dao<Campus, String> {
        private final List<Campus> store = new ArrayList<>();

        @Override
        public void save(Campus entita) {
            store.add(entita);
        }

        @Override
        public void update(Campus entita) {
            for (int i = 0; i < store.size(); i++) {
                if (store.get(i).getNome().equalsIgnoreCase(entita.getNome())) {
                    store.set(i, entita);
                    return;
                }
            }
            throw new EntitaNonTrovataException("Campus non trovato: " + entita.getNome());
        }

        @Override
        public void delete(String nome) {
            for (int i = 0; i < store.size(); i++) {
                if (store.get(i).getNome().equalsIgnoreCase(nome)) {
                    store.remove(i);
                    return;
                }
            }
            throw new EntitaNonTrovataException("Campus non trovato: " + nome);
        }

        @Override
        public Optional<Campus> findById(String nome) {
            for (Campus c : store) {
                if (c.getNome().equalsIgnoreCase(nome)) {
                    return Optional.of(c);
                }
            }
            return Optional.empty();
        }

        @Override
        public List<Campus> findAll() {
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
