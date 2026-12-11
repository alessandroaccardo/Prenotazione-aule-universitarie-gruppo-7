/**
 * @file AulaServiceTest.java
 *
 * @brief Suite di unit test Black-Box per il servizio applicativo AulaService.
 *
 * @details Verifica il comportamento pubblico di AulaService esclusivamente tramite tecniche
 * di Black-Box Testing (Equivalence Testing e Boundary Testing) basate sulla specifica,
 * isolando il servizio tramite stub in memoria dell'interfaccia Dao:
 * - existsId(): ID presente, normalizzazione (trim/case-insensitive), ID assente e null/vuoto.
 * - addAula(): inserimento valido, duplicato (EntitaGiaEsistenteException), null (DatiNonValidiException)
 *   e sessione non autenticata (OperatoreNonAutenticatoException).
 * - updateAula(): aggiornamento valido, aula inesistente (EntitaNonTrovataException), null e sessione scaduta.
 * - removeAula(): rimozione valida (anche case-insensitive), aula inesistente, ID null/vuoto e sessione scaduta.
 * - removeAulePerStruttura(): eliminazione a cascata su Piano, Edificio e Campus, più nomi Campus null/vuoti.
 * - getTutteAule(): ordinamento per nome e ID su archivio popolato e lista vuota su archivio vuoto.
 * - findAula(): ricerca parziale case-insensitive per ID o nome, chiavi vuote/null e nessun riscontro.
 * - filterAule(): filtri combinati su struttura, capienza minima (confini 0/-1 vs > 0), strumentazioni e agibilità.
 *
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
import com.github.alessandroaccardo.unihub.model.Strumentazione;
import com.github.alessandroaccardo.unihub.persistence.Dao;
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
 * @class AulaServiceTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box con Test Stub) per AulaService.
 */
public class AulaServiceTest {

    private InMemoryAulaDao aulaDaoStub;
    private AulaService aulaService;

    private Campus campusFisciano;
    private Campus campusBaronissi;
    private Edificio edificioF;
    private Edificio edificioE;
    private Piano pianoTerra;
    private Piano primoPiano;

    private Aula aulaF1;
    private Aula aulaF2;
    private Aula aulaE1Inagibile;
    private Aula aulaBaronissi;

    public AulaServiceTest() {
    }

    @BeforeAll
    public static void setUpClass() {
    }

    @AfterAll
    public static void tearDownClass() {
    }

    /**
     * @brief Inizializza la sessione operatore, lo stub DAO in memoria e la fixture delle aule prima di ogni test.
     */
    @BeforeEach
    public void setUp() {
        OperatoreService opService = OperatoreService.getInstance();
        String hash = opService.hashPassword("password123");
        opService.init(new InMemoryOperatoreDao(new Operatore("segreteria", hash)));
        opService.login("segreteria", "password123");

        campusFisciano = new Campus("Fisciano");
        campusBaronissi = new Campus("Baronissi");
        edificioF = new Edificio("Edificio F");
        edificioE = new Edificio("Edificio E");
        pianoTerra = new Piano("Piano Terra");
        primoPiano = new Piano("Primo Piano");

        aulaF1 = new Aula(
                campusFisciano, edificioF, pianoTerra,
                "Aula F1", "F1-01", 120,
                EnumSet.of(Strumentazione.PROIETTORE, Strumentazione.PRESE_ELETTRICHE), true
        );
        aulaF2 = new Aula(
                campusFisciano, edificioF, primoPiano,
                "Aula Magna", "F2-01", 250,
                EnumSet.of(Strumentazione.PROIETTORE, Strumentazione.IMPIANTO_AUDIO, Strumentazione.PRESE_ELETTRICHE), true
        );
        aulaE1Inagibile = new Aula(
                campusFisciano, edificioE, pianoTerra,
                "Aula E1", "E1-01", 60,
                EnumSet.of(Strumentazione.PRESE_ELETTRICHE), false
        );
        aulaBaronissi = new Aula(
                campusBaronissi, edificioE, pianoTerra,
                "Aula B1", "B1-01", 90,
                Collections.emptySet(), true
        );

        aulaDaoStub = new InMemoryAulaDao();
        aulaDaoStub.save(aulaF1);
        aulaDaoStub.save(aulaF2);
        aulaDaoStub.save(aulaE1Inagibile);
        aulaDaoStub.save(aulaBaronissi);

        aulaService = new AulaService(aulaDaoStub);
    }

    /**
     * @brief Termina la sessione dell'operatore e azzera la fixture al termine di ogni test.
     */
    @AfterEach
    public void tearDown() {
        OperatoreService.getInstance().logout();
        aulaService = null;
        aulaDaoStub = null;
    }

    /**
     * @brief Verifica il metodo existsId() su ID esistente, normalizzato, assente e input nulli/vuoti.
     *
     * @details
     * - Tecniche: Equivalence Testing (ID presente vs ID assente) + Boundary Testing (trim, case-insensitivity,
     *   null, stringa vuota, soli spazi).
     * - Partizioni/Confini: "F1-01", "  f1-01  ", "Z9-99", null, "", "   ".
     * - Oracolo: Restituisce true per ID esistenti (anche con case/spazi diversi); false negli altri casi.
     */
    @Test
    public void testExistsId() {
        // Act & Assert (classe valida presente e boundary case/spazi)
        assertTrue(aulaService.existsId("F1-01"));
        assertTrue(aulaService.existsId("  f1-01  "));

        // Act & Assert (classe assente e boundary null/vuoto/spazi)
        assertFalse(aulaService.existsId("Z9-99"));
        assertFalse(aulaService.existsId(null));
        assertFalse(aulaService.existsId(""));
        assertFalse(aulaService.existsId("   "));
    }

    /**
     * @brief Verifica il metodo addAula() su inserimento valido, duplicato, null e operatore non autenticato.
     *
     * @details
     * - Tecniche: Equivalence Testing (nuova aula vs duplicato vs sessione non attiva) + Boundary Testing (null).
     * - Partizioni/Confini: Nuova aula ("F3-01"); aula con ID già presente in case diverso ("f1-01");
     *   riferimento null; invocazione dopo logout().
     * - Oracolo: Salva e restituisce l'aula valida; lancia EntitaGiaEsistenteException per ID duplicato,
     *   DatiNonValidiException per null e OperatoreNonAutenticatoException a sessione chiusa.
     */
    @Test
    public void testAddAula() {
        // Arrange
        Aula nuovaAula = new Aula(campusFisciano, edificioF, pianoTerra, "Aula F3", "F3-01", 40);
        Aula duplicataCaseDiverso = new Aula(campusFisciano, edificioF, pianoTerra, "Altra", "f1-01", 50);

        // Act (classe valida)
        Aula salvata = aulaService.addAula(nuovaAula);

        // Assert
        assertEquals(nuovaAula, salvata);
        assertTrue(aulaService.existsId("F3-01"));

        // Act & Assert (classe non valida: ID duplicato e boundary null)
        assertThrows(EntitaGiaEsistenteException.class, () -> aulaService.addAula(duplicataCaseDiverso));
        assertThrows(DatiNonValidiException.class, () -> aulaService.addAula(null));

        // Act & Assert (classe non valida: operatore non autenticato)
        OperatoreService.getInstance().logout();
        Aula aulaSenzaAuth = new Aula(campusFisciano, edificioF, pianoTerra, "Aula F4", "F4-01", 30);
        assertThrows(OperatoreNonAutenticatoException.class, () -> aulaService.addAula(aulaSenzaAuth));
    }

    /**
     * @brief Verifica il metodo updateAula() su aggiornamento valido, aula inesistente, null e sessione non autentica.
     *
     * @details
     * - Tecniche: Equivalence Testing (aula esistente vs inesistente vs non autenticato) + Boundary Testing (null).
     * - Partizioni/Confini: Aula con ID esistente ("F1-01") con nome, capienza e agibilità aggiornati;
     *   aula con ID inesistente ("X9-99"); riferimento null; invocazione dopo logout().
     * - Oracolo: Aggiorna e restituisce l'aula modificata; lancia EntitaNonTrovataException se assente,
     *   DatiNonValidiException per null e OperatoreNonAutenticatoException se non autenticato.
     */
    @Test
    public void testUpdateAula() {
        // Arrange
        Aula modificata = new Aula(
                campusFisciano, edificioF, primoPiano,
                "Aula F1 Rinnovata", "F1-01", 150,
                EnumSet.of(Strumentazione.IMPIANTO_AUDIO), false
        );
        Aula inesistente = new Aula(campusFisciano, edificioF, pianoTerra, "Fantasma", "X9-99", 30);

        // Act (classe valida)
        Aula result = aulaService.updateAula(modificata);

        // Assert
        assertEquals("Aula F1 Rinnovata", result.getNome());
        assertEquals(150, result.getCapienza());
        assertFalse(result.isAgibile());
        assertEquals("Aula F1 Rinnovata", aulaDaoStub.findById("F1-01").get().getNome());

        // Act & Assert (classe non valida: inesistente e boundary null)
        assertThrows(EntitaNonTrovataException.class, () -> aulaService.updateAula(inesistente));
        assertThrows(DatiNonValidiException.class, () -> aulaService.updateAula(null));

        // Act & Assert (classe non valida: operatore non autenticato)
        OperatoreService.getInstance().logout();
        assertThrows(OperatoreNonAutenticatoException.class, () -> aulaService.updateAula(modificata));
    }

    /**
     * @brief Verifica il metodo removeAula() su ID valido, ID inesistente, input null/vuoti e sessione non autentica.
     *
     * @details
     * - Tecniche: Equivalence Testing (presente vs assente vs non autenticato) + Boundary Testing (spazi/case,
     *   null, stringa vuota, soli spazi).
     * - Partizioni/Confini: "  f1-01  ", "X9-99", null, "", "   ", chiamata dopo logout().
     * - Oracolo: Rimuove l'aula esistente; lancia EntitaNonTrovataException se non esiste,
     *   DatiNonValidiException per ID null/vuoto e OperatoreNonAutenticatoException a sessione chiusa.
     */
    @Test
    public void testRemoveAula() {
        // Act (classe valida + boundary normalizzazione)
        aulaService.removeAula("  f1-01  ");

        // Assert
        assertFalse(aulaService.existsId("F1-01"));

        // Act & Assert (classe non valida: inesistente e boundary null/vuoto/spazi)
        assertThrows(EntitaNonTrovataException.class, () -> aulaService.removeAula("X9-99"));
        assertThrows(DatiNonValidiException.class, () -> aulaService.removeAula(null));
        assertThrows(DatiNonValidiException.class, () -> aulaService.removeAula(""));
        assertThrows(DatiNonValidiException.class, () -> aulaService.removeAula("   "));

        // Act & Assert (classe non valida: operatore non autenticato)
        OperatoreService.getInstance().logout();
        assertThrows(OperatoreNonAutenticatoException.class, () -> aulaService.removeAula("F2-01"));
    }

    /**
     * @brief Verifica il metodo removeAulePerStruttura() sui 3 livelli gerarchici, nomi non validi e autenticazione.
     *
     * @details
     * - Tecniche: Equivalence Testing (rimozione per Piano, Edificio, Campus) + Boundary Testing (parametri
     *   opzionali null, campus null/vuoto/spazi).
     * - Partizioni/Confini:
     *   1) Rimozione Piano ("Fisciano", "Edificio F", "Piano Terra") -> rimuove F1-01, mantiene F2-01.
     *   2) Rimozione Edificio ("Fisciano", "Edificio F", null) -> rimuove F2-01, mantiene E1-01 e B1-01.
     *   3) Rimozione Campus ("Fisciano", null, null) -> rimuove E1-01, mantiene B1-01.
     *   4) Campus null/""/"   " e operatore non autenticato.
     * - Oracolo: Elimina esattamente le aule del sotto-albero indicato; lancia DatiNonValidiException
     *   per Campus null/vuoto e OperatoreNonAutenticatoException se sloggato.
     */
    @Test
    public void testRemoveAulePerStruttura() {
        // 1. Rimozione per singolo Piano
        aulaService.removeAulePerStruttura("Fisciano", "Edificio F", "Piano Terra");
        assertFalse(aulaService.existsId("F1-01"));
        assertTrue(aulaService.existsId("F2-01"));

        // 2. Rimozione per Edificio
        aulaService.removeAulePerStruttura("Fisciano", "Edificio F", null);
        assertFalse(aulaService.existsId("F2-01"));
        assertTrue(aulaService.existsId("E1-01"));
        assertTrue(aulaService.existsId("B1-01"));

        // 3. Rimozione per intero Campus
        aulaService.removeAulePerStruttura("Fisciano", null, null);
        assertFalse(aulaService.existsId("E1-01"));
        assertTrue(aulaService.existsId("B1-01"));

        // 4. Boundary campus nullo/vuoto
        assertThrows(DatiNonValidiException.class, () -> aulaService.removeAulePerStruttura(null, null, null));
        assertThrows(DatiNonValidiException.class, () -> aulaService.removeAulePerStruttura("", null, null));
        assertThrows(DatiNonValidiException.class, () -> aulaService.removeAulePerStruttura("   ", null, null));

        // 5. Operatore non autenticato
        OperatoreService.getInstance().logout();
        assertThrows(OperatoreNonAutenticatoException.class,
                () -> aulaService.removeAulePerStruttura("Baronissi", null, null));
    }

    /**
     * @brief Verifica il metodo getTutteAule() su archivio popolato (ordinamento) e archivio vuoto.
     *
     * @details
     * - Tecniche: Equivalence Testing (archivio popolato) + Boundary Testing (archivio vuoto e parità di nome).
     * - Partizioni/Confini: Archivio con 4 aule + ulteriore aula con stesso nome "Aula F1" e ID "A0-01";
     *   archivio completamente vuoto.
     * - Oracolo: Restituisce tutte le aule ordinate alfabeticamente per nome e poi per ID;
     *   restituisce una lista non nulla e vuota quando l'archivio è privo di elementi.
     */
    @Test
    public void testGetTutteAule() {
        // Arrange (aggiunta aula omonima per testare il tie-breaker su ID)
        Aula omonima = new Aula(campusFisciano, edificioF, pianoTerra, "Aula F1", "A0-01", 30);
        aulaService.addAula(omonima);

        // Act
        List<Aula> result = aulaService.getTutteAule();

        // Assert (ordine atteso: Aula B1, Aula E1, Aula F1 (A0-01), Aula F1 (F1-01), Aula Magna)
        assertEquals(5, result.size());
        assertEquals("B1-01", result.get(0).getId());
        assertEquals("E1-01", result.get(1).getId());
        assertEquals("A0-01", result.get(2).getId());
        assertEquals("F1-01", result.get(3).getId());
        assertEquals("F2-01", result.get(4).getId());

        // Boundary: archivio vuoto
        AulaService serviceVuoto = new AulaService(new InMemoryAulaDao());
        List<Aula> emptyResult = serviceVuoto.getTutteAule();
        assertNotNull(emptyResult);
        assertTrue(emptyResult.isEmpty());
    }

    /**
     * @brief Verifica il metodo findAula() su ricerca per ID, nome, chiave nulla/vuota e assenza di riscontri.
     *
     * @details
     * - Tecniche: Equivalence Testing (match parziale su ID/nome vs nessun match) + Boundary Testing (null, "", "   ").
     * - Partizioni/Confini: "f1" (match su ID), "magna" (match su nome), "inesistente", null, "", "   ".
     * - Oracolo: Restituisce le sole aule corrispondenti per le chiavi valorizzate, lista vuota se assenti,
     *   e l'elenco completo ordinato per chiavi nulle o vuote.
     */
    @Test
    public void testFindAula() {
        // Act & Assert (ricerca per ID e per nome, case-insensitive)
        List<Aula> perId = aulaService.findAula("f1");
        assertEquals(1, perId.size());
        assertEquals("F1-01", perId.get(0).getId());

        List<Aula> perNome = aulaService.findAula("magna");
        assertEquals(1, perNome.size());
        assertEquals("F2-01", perNome.get(0).getId());

        // Act & Assert (nessun riscontro)
        assertTrue(aulaService.findAula("inesistente").isEmpty());

        // Act & Assert (boundary: null, vuota, soli spazi -> tutte le aule)
        assertEquals(4, aulaService.findAula(null).size());
        assertEquals(4, aulaService.findAula("").size());
        assertEquals(4, aulaService.findAula("   ").size());
    }

    /**
     * @brief Verifica il metodo filterAule() su combinazioni di struttura, capienza, strumentazioni e agibilità.
     *
     * @details
     * - Tecniche: Equivalence Testing (filtri attivi vs assenti) + Boundary Testing (capienzaMinima = 0/-1 vs 120,
     *   strumentazioni null/emptySet, flag agibile = true vs false).
     * - Partizioni/Confini:
     *   1) Filtro combinato su Campus ("fisciano"), capienza minima (120), strumentazioni (IMPIANTO_AUDIO) e agibile=true.
     *   2) Boundary capienzaMinima <= 0 (0 e -5) e strumentazioni null/vuote con agibile=false (include inagibili).
     *   3) Filtro per Edificio e Piano specifici.
     * - Oracolo: Restituisce esclusivamente le aule che soddisfano tutti i criteri attivi.
     */
    @Test
    public void testFilterAule() {
        // 1. Filtro combinato restrittivo
        List<Aula> filtrate = aulaService.filterAule(
                "fisciano", "Edificio F", null, 120,
                EnumSet.of(Strumentazione.IMPIANTO_AUDIO), true
        );
        assertEquals(1, filtrate.size());
        assertEquals("F2-01", filtrate.get(0).getId());

        // 2. Boundary capienza 0 / negativa e strumentazioni null/vuote con agibile=false (include E1-01 inagibile)
        List<Aula> tutteFisciano = aulaService.filterAule("Fisciano", null, null, 0, null, false);
        assertEquals(3, tutteFisciano.size());

        List<Aula> soloAgibiliFisciano = aulaService.filterAule("Fisciano", null, null, -5, Collections.emptySet(), true);
        assertEquals(2, soloAgibiliFisciano.size());

        // 3. Filtro fino al livello Piano
        List<Aula> soloPianoTerraEdificioF = aulaService.filterAule("Fisciano", "Edificio F", "Piano Terra", 0, null, true);
        assertEquals(1, soloPianoTerraEdificioF.size());
        assertEquals("F1-01", soloPianoTerraEdificioF.get(0).getId());
    }

    /*  -------------------- TEST STUB IN MEMORIA --------------------  */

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
