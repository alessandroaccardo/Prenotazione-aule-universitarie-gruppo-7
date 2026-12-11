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
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AulaServiceTest {

    private AulaDaoStub aulaDaoStub;
    private AulaService instance;

    private Campus campusFisciano;
    private Campus campusBaronissi;
    private Edificio edificioF2;
    private Edificio edificioF3;
    private Edificio edificioB1;
    private Piano pianoTerra;
    private Piano primoPiano;

    private Aula aula1;
    private Aula aula2;
    private Aula aula3;

    public AulaServiceTest() {
    }

    @BeforeAll
    public static void setUpClass() {
    }

    @AfterAll
    public static void tearDownClass() {
    }

    @BeforeEach
    public void setUp() {
        // Inizializzazione dello stub per l'autenticazione dell'operatore
        OperatoreService operatoreService = OperatoreService.getInstance();
        String hash = operatoreService.hashPassword("password123");
        OperatoreDaoStub operatoreDaoStub = new OperatoreDaoStub(new Operatore("segreteria", hash));
        operatoreService.init(operatoreDaoStub);
        operatoreService.login("segreteria", "password123");

        // Inizializzazione dello stub DAO per le aule e del service sotto test
        aulaDaoStub = new AulaDaoStub();
        instance = new AulaService(aulaDaoStub);

        // Fixture strutturali e di dominio comuni
        campusFisciano = new Campus("Fisciano");
        campusBaronissi = new Campus("Baronissi");
        edificioF2 = new Edificio("F2");
        edificioF3 = new Edificio("F3");
        edificioB1 = new Edificio("B1");
        pianoTerra = new Piano("Piano Terra");
        primoPiano = new Piano("Primo Piano");

        aula1 = new Aula(campusFisciano, edificioF2, pianoTerra, "Aula Magna", "A101", 150,
                EnumSet.of(Strumentazione.PROIETTORE, Strumentazione.IMPIANTO_AUDIO), true);
        aula2 = new Aula(campusFisciano, edificioF3, primoPiano, "Laboratorio Informatica", "L202", 40,
                EnumSet.of(Strumentazione.PRESE_ELETTRICHE, Strumentazione.PROIETTORE), true);
        aula3 = new Aula(campusBaronissi, edificioB1, pianoTerra, "Aula Medica", "B001", 80,
                EnumSet.noneOf(Strumentazione.class), false);
    }

    @AfterEach
    public void tearDown() {
        OperatoreService.getInstance().logout();
    }

    @Test
    public void testExistsId() {
        System.out.println("existsId");

        // --- BOUNDARY TESTING (Archivio vuoto) ---
        // Caso limite: archivio privo di aule -> qualsiasi ID deve restituire false
        assertFalse(instance.existsId("A101"));

        // Arrange: popoliamo l'archivio con un'aula
        aulaDaoStub.save(aula1);

        // --- TEST DI EQUIVALENZA ---
        // Classe valida 1: ID esistente (corrispondenza esatta) -> true
        assertTrue(instance.existsId("A101"));

        // Classe valida 2: ID non presente in archivio -> false
        assertFalse(instance.existsId("Z999"));

        // Classe non valida / degenerata 1: ID nullo -> false
        assertFalse(instance.existsId(null));

        // Classe non valida / degenerata 2: ID vuoto -> false
        assertFalse(instance.existsId(""));

        // Classe non valida / degenerata 3: ID composto da soli spazi -> false
        assertFalse(instance.existsId("   "));

        // --- BOUNDARY TESTING ---
        // Caso limite 1: corrispondenza case-insensitive con spazi ai margini ("  a101  ") -> true
        assertTrue(instance.existsId("  a101  "));
    }

    @Test
    public void testAddAula() {
        System.out.println("addAula");

        // --- TEST DI EQUIVALENZA ---
        // Classe valida 1: inserimento di una nuova aula valida con operatore autenticato
        Aula salvata = instance.addAula(aula1);
        assertNotNull(salvata);
        assertEquals("A101", salvata.getId());
        assertTrue(instance.existsId("A101"));

        // Classe non valida 1: aula nulla -> DatiNonValidiException
        assertThrows(DatiNonValidiException.class, () -> instance.addAula(null));

        // Classe non valida 2: aula con codice ID già esistente -> EntitaGiaEsistenteException
        Aula duplicataEsatta = new Aula(campusFisciano, edificioF2, pianoTerra, "Altro Nome", "A101", 50);
        assertThrows(EntitaGiaEsistenteException.class, () -> instance.addAula(duplicataEsatta));

        // --- BOUNDARY TESTING ---
        // Caso limite 1: capienza minima valida al confine inferiore (capienza = 1, confine con <= 0)
        Aula aulaCapienzaMinima = new Aula(campusFisciano, edificioF2, primoPiano, "Saletta Studio", "S001", 1);
        Aula salvataMinima = instance.addAula(aulaCapienzaMinima);
        assertEquals(1, salvataMinima.getCapienza());
        assertTrue(instance.existsId("S001"));

        // Caso limite 2: duplicato che differisce solo per maiuscole/minuscole ("a101" vs "A101")
        Aula duplicataCase = new Aula(campusFisciano, edificioF2, pianoTerra, "Altro Nome", "a101", 30);
        assertThrows(EntitaGiaEsistenteException.class, () -> instance.addAula(duplicataCase));

        // Classe non valida 3: tentativo di inserimento senza operatore autenticato -> OperatoreNonAutenticatoException
        OperatoreService.getInstance().logout();
        assertThrows(OperatoreNonAutenticatoException.class, () -> instance.addAula(aula2));
    }

    @Test
    public void testUpdateAula() {
        System.out.println("updateAula");

        // Arrange: inseriamo aula1 in archivio
        instance.addAula(aula1);

        // --- TEST DI EQUIVALENZA ---
        // Classe valida 1: aggiornamento dei dati di un'aula esistente (nome, capienza, strumentazioni, agibilità)
        Aula aulaAggiornata = new Aula(campusFisciano, edificioF2, primoPiano, "Aula Magna Rinnovata", "A101", 200,
                EnumSet.of(Strumentazione.PROIETTORE), false);
        Aula result = instance.updateAula(aulaAggiornata);
        assertNotNull(result);
        assertEquals("Aula Magna Rinnovata", result.getNome());
        assertEquals(200, result.getCapienza());
        assertFalse(result.isAgibile());
        assertEquals("Aula Magna Rinnovata", aulaDaoStub.findById("A101").get().getNome());

        // Classe non valida 1: aula modificata nulla -> DatiNonValidiException
        assertThrows(DatiNonValidiException.class, () -> instance.updateAula(null));

        // Classe non valida 2: aula con ID inesistente in archivio -> EntitaNonTrovataException
        assertThrows(EntitaNonTrovataException.class, () -> instance.updateAula(aula2));

        // --- BOUNDARY TESTING ---
        // Caso limite 1: riduzione della capienza al valore minimo ammissibile (capienza = 1)
        Aula aulaCapienzaUno = new Aula(campusFisciano, edificioF2, pianoTerra, "Aula Magna", "A101", 1,
                EnumSet.noneOf(Strumentazione.class), true);
        Aula resMin = instance.updateAula(aulaCapienzaUno);
        assertEquals(1, resMin.getCapienza());
        assertTrue(resMin.isAgibile());

        // Classe non valida 3: operatore non autenticato -> OperatoreNonAutenticatoException
        OperatoreService.getInstance().logout();
        assertThrows(OperatoreNonAutenticatoException.class, () -> instance.updateAula(aulaCapienzaUno));
    }

    @Test
    public void testRemoveAula() {
        System.out.println("removeAula");

        // Arrange
        instance.addAula(aula1);
        instance.addAula(aula2);

        // --- TEST DI EQUIVALENZA ---
        // Classe valida 1: rimozione tramite ID esistente -> l'aula non è più presente
        instance.removeAula("A101");
        assertFalse(instance.existsId("A101"));
        assertTrue(instance.existsId("L202"));

        // Classe non valida 1: ID nullo -> DatiNonValidiException
        assertThrows(DatiNonValidiException.class, () -> instance.removeAula(null));

        // Classe non valida 2: ID vuoto o soli spazi -> DatiNonValidiException
        assertThrows(DatiNonValidiException.class, () -> instance.removeAula("   "));

        // Classe non valida 3: ID non presente in archivio -> EntitaNonTrovataException
        assertThrows(EntitaNonTrovataException.class, () -> instance.removeAula("Z999"));

        // --- BOUNDARY TESTING ---
        // Caso limite 1: rimozione dell'ultima aula rimasta usando ID con spazi e case diverso ("  l202  ")
        instance.removeAula("  l202  ");
        assertFalse(instance.existsId("L202"));
        assertTrue(instance.getTutteAule().isEmpty());

        // Classe non valida 4: operatore non autenticato -> OperatoreNonAutenticatoException
        OperatoreService.getInstance().logout();
        assertThrows(OperatoreNonAutenticatoException.class, () -> instance.removeAula("A101"));
    }

    @Test
    public void testRemoveAulePerStruttura() {
        System.out.println("removeAulePerStruttura");

        // Arrange: aule distribuite su più campus, edifici e piani
        Aula aulaF2Primo = new Aula(campusFisciano, edificioF2, primoPiano, "Aula F2-1", "A102", 60);
        instance.addAula(aula1);      // Fisciano, F2, Piano Terra (A101)
        instance.addAula(aulaF2Primo); // Fisciano, F2, Primo Piano (A102)
        instance.addAula(aula2);      // Fisciano, F3, Primo Piano (L202)
        instance.addAula(aula3);      // Baronissi, B1, Piano Terra (B001)

        // --- TEST DI EQUIVALENZA ---
        // Classe non valida 1: nomeCampus nullo o vuoto -> DatiNonValidiException
        assertThrows(DatiNonValidiException.class, () -> instance.removeAulePerStruttura(null, "F2", "Piano Terra"));
        assertThrows(DatiNonValidiException.class, () -> instance.removeAulePerStruttura("   ", "F2", null));

        // Classe valida 1: rimozione mirata per Campus + Edificio + Piano
        instance.removeAulePerStruttura("Fisciano", "F2", "Piano Terra");
        assertFalse(instance.existsId("A101"));
        assertTrue(instance.existsId("A102"));
        assertTrue(instance.existsId("L202"));

        // Classe valida 2: rimozione di un intero Edificio (nomePiano == null)
        instance.removeAulePerStruttura("Fisciano", "F2", null);
        assertFalse(instance.existsId("A102"));
        assertTrue(instance.existsId("L202"));

        // --- BOUNDARY TESTING ---
        // Caso limite 1: stringhe vuote per edificio/piano trattate come wildcard sull'intero Campus (case-insensitive + trim)
        instance.removeAulePerStruttura("  fisciano  ", "", "   ");
        assertFalse(instance.existsId("L202"));
        assertTrue(instance.existsId("B001"));

        // Caso limite 2: struttura inesistente -> nessuna eccezione e nessuna aula residua eliminata
        instance.removeAulePerStruttura("CampusInesistente", null, null);
        assertTrue(instance.existsId("B001"));

        // Classe non valida 2: operatore non autenticato -> OperatoreNonAutenticatoException
        OperatoreService.getInstance().logout();
        assertThrows(OperatoreNonAutenticatoException.class,
                () -> instance.removeAulePerStruttura("Baronissi", null, null));
    }

    @Test
    public void testGetTutteAule() {
        System.out.println("getTutteAule");

        // --- BOUNDARY TESTING (Archivio vuoto) ---
        // Caso limite 1: archivio vuoto -> restituisce lista vuota non nulla
        List<Aula> vuota = instance.getTutteAule();
        assertNotNull(vuota);
        assertTrue(vuota.isEmpty());

        // --- BOUNDARY TESTING (Singolo elemento) ---
        // Caso limite 2: un solo elemento in archivio -> lista di dimensione 1
        instance.addAula(aula2);
        assertEquals(1, instance.getTutteAule().size());

        // --- TEST DI EQUIVALENZA ---
        // Classe valida 1: più aule -> restituisce tutte le aule ordinate per nome (case-insensitive)
        instance.addAula(aula1); // "Aula Magna"
        instance.addAula(aula3); // "Aula Medica"
        List<Aula> tutte = instance.getTutteAule();
        assertEquals(3, tutte.size());
        assertEquals("A101", tutte.get(0).getId()); // Aula Magna
        assertEquals("B001", tutte.get(1).getId()); // Aula Medica
        assertEquals("L202", tutte.get(2).getId()); // Laboratorio Informatica

        // --- BOUNDARY TESTING (Spareggio a parità di nome) ---
        // Caso limite 3: due aule con lo stesso nome (case-insensitive) -> ordinamento secondario per ID crescente
        Aula omonima = new Aula(campusFisciano, edificioF2, primoPiano, "aula magna", "A050", 90);
        instance.addAula(omonima);
        List<Aula> ordinateConSpareggio = instance.getTutteAule();
        assertEquals("A050", ordinateConSpareggio.get(0).getId());
        assertEquals("A101", ordinateConSpareggio.get(1).getId());
    }

    @Test
    public void testFindAula() {
        System.out.println("findAula");

        // Arrange
        instance.addAula(aula1); // A101 - Aula Magna
        instance.addAula(aula2); // L202 - Laboratorio Informatica
        instance.addAula(aula3); // B001 - Aula Medica

        // --- TEST DI EQUIVALENZA ---
        // Classe valida 1: ricerca parziale su ID (case-insensitive)
        List<Aula> perId = instance.findAula("202");
        assertEquals(1, perId.size());
        assertEquals("L202", perId.get(0).getId());

        // Classe valida 2: ricerca parziale su Nome (case-insensitive)
        List<Aula> perNome = instance.findAula("aula");
        assertEquals(2, perNome.size());
        assertEquals("A101", perNome.get(0).getId());
        assertEquals("B001", perNome.get(1).getId());

        // Classe valida 3: nessun riscontro -> lista vuota
        assertTrue(instance.findAula("INESISTENTE").isEmpty());

        // Classe degenerata: filtro null, vuoto o soli spazi -> restituisce tutte le aule ordinate
        assertEquals(3, instance.findAula(null).size());
        assertEquals(3, instance.findAula("").size());
        assertEquals(3, instance.findAula("   ").size());

        // --- BOUNDARY TESTING ---
        // Caso limite 1: chiave di lunghezza minima (1 carattere: "b" presente in B001 e in "Laboratorio")
        List<Aula> singoloCarattere = instance.findAula("b");
        assertEquals(2, singoloCarattere.size());
        assertEquals("B001", singoloCarattere.get(0).getId());
        assertEquals("L202", singoloCarattere.get(1).getId());

        // Caso limite 2: corrispondenza esatta con spazi ai margini e case diverso
        List<Aula> conSpazi = instance.findAula("  a101  ");
        assertEquals(1, conSpazi.size());
        assertEquals("A101", conSpazi.get(0).getId());
    }

    @Test
    public void testFilterAule() {
        System.out.println("filterAule");

        // Arrange
        instance.addAula(aula1); // Fisciano, F2, Piano Terra, cap=150, [PROIETTORE, IMPIANTO_AUDIO], agibile=true
        instance.addAula(aula2); // Fisciano, F3, Primo Piano, cap=40, [PRESE_ELETTRICHE, PROIETTORE], agibile=true
        instance.addAula(aula3); // Baronissi, B1, Piano Terra, cap=80, [], agibile=false

        // --- TEST DI EQUIVALENZA ---
        // Classe valida 1: nessun filtro attivo (agibile=false include sia agibili che non agibili) -> tutte
        assertEquals(3, instance.filterAule(null, null, null, 0, null, false).size());

        // Classe valida 2: solo filtro agibile=true -> esclude aula3
        List<Aula> soloAgibili = instance.filterAule(null, null, null, 0, null, true);
        assertEquals(2, soloAgibili.size());

        // Classe valida 3: filtro per struttura gerarchica (Campus + Edificio + Piano, case-insensitive)
        List<Aula> perStruttura = instance.filterAule("fisciano", "f3", "primo piano", 0, null, true);
        assertEquals(1, perStruttura.size());
        assertEquals("L202", perStruttura.get(0).getId());

        // Classe valida 4: filtro per dotazioni strumentali (tutte le strumentazioni richieste devono essere presenti)
        List<Aula> conProiettore = instance.filterAule(null, null, null, 0,
                EnumSet.of(Strumentazione.PROIETTORE), true);
        assertEquals(2, conProiettore.size());

        List<Aula> conAudioEProiettore = instance.filterAule(null, null, null, 0,
                EnumSet.of(Strumentazione.PROIETTORE, Strumentazione.IMPIANTO_AUDIO), true);
        assertEquals(1, conAudioEProiettore.size());
        assertEquals("A101", conAudioEProiettore.get(0).getId());

        // Classe valida 5: combinazione di filtri senza alcun riscontro -> lista vuota
        assertTrue(instance.filterAule("Baronissi", null, null, 0, null, true).isEmpty());

        // --- BOUNDARY TESTING ---
        // Caso limite 1: capienzaMinima <= 0 (0 e -1) -> filtro capienza ignorato
        assertEquals(3, instance.filterAule(null, null, null, -1, null, false).size());

        // Caso limite 2: capienzaMinima esattamente uguale alla capienza dell'aula (40 -> inclusa) vs +1 (41 -> esclusa)
        List<Aula> capEsatta = instance.filterAule("Fisciano", null, null, 40, null, true);
        assertEquals(2, capEsatta.size());
        List<Aula> capSuperioreDiUno = instance.filterAule("Fisciano", null, null, 41, null, true);
        assertEquals(1, capSuperioreDiUno.size());
        assertEquals("A101", capSuperioreDiUno.get(0).getId());

        // Caso limite 3: insieme strumentazioni vuoto -> filtro strumentazioni ignorato
        assertEquals(2, instance.filterAule(null, null, null, 0,
                EnumSet.noneOf(Strumentazione.class), true).size());
    }

    // ==================== TEST STUB IN MEMORIA ====================

    private static class AulaDaoStub implements Dao<Aula, String> {
        private final Map<String, Aula> store = new LinkedHashMap<>();

        @Override
        public void save(Aula entita) {
            if (entita == null) {
                throw new DatiNonValidiException("Aula nulla");
            }
            String key = entita.getId().trim().toLowerCase(Locale.ROOT);
            if (store.containsKey(key)) {
                throw new EntitaGiaEsistenteException("Aula già esistente: " + entita.getId());
            }
            store.put(key, entita);
        }

        @Override
        public void update(Aula entita) {
            if (entita == null) {
                throw new DatiNonValidiException("Aula nulla");
            }
            String key = entita.getId().trim().toLowerCase(Locale.ROOT);
            if (!store.containsKey(key)) {
                throw new EntitaNonTrovataException("Aula non trovata: " + entita.getId());
            }
            store.put(key, entita);
        }

        @Override
        public void delete(String id) {
            if (id == null || id.trim().isEmpty()) {
                throw new DatiNonValidiException("ID nullo o vuoto");
            }
            String key = id.trim().toLowerCase(Locale.ROOT);
            if (store.remove(key) == null) {
                throw new EntitaNonTrovataException("Aula non trovata: " + id);
            }
        }

        @Override
        public Optional<Aula> findById(String id) {
            if (id == null || id.trim().isEmpty()) {
                return Optional.empty();
            }
            return Optional.ofNullable(store.get(id.trim().toLowerCase(Locale.ROOT)));
        }

        @Override
        public List<Aula> findAll() {
            return new ArrayList<>(store.values());
        }
    }

    private static class OperatoreDaoStub implements Dao<Operatore, String> {
        private final Operatore operatore;

        OperatoreDaoStub(Operatore operatore) {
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
            if (operatore != null && id != null && operatore.getUsername().equals(id.trim())) {
                return Optional.of(operatore);
            }
            return Optional.empty();
        }

        @Override
        public List<Operatore> findAll() {
            List<Operatore> list = new ArrayList<>();
            if (operatore != null) {
                list.add(operatore);
            }
            return list;
        }
    }
}