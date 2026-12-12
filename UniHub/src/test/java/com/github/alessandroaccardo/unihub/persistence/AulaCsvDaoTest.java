/**
 * @file AulaCsvDaoTest.java
 *
 * @brief Suite di unit test Black-Box per il DAO su file CSV AulaCsvDao.
 *
 * @details Verifica il contratto CRUD dell'interfaccia Dao<Aula, String> e il comportamento
 * di serializzazione/deserializzazione CSV di AulaCsvDao usando file
 * temporanei isolati (@TempDir) e uno stub in memoria per Dao<Campus, String>:
 * - save(Aula): salvataggio persistente su disco (con strumentazioni, stato agibile=false,
 *   sanitizzazione del separatore ';'), rifiuto di aula null (DatiNonValidiException),
 *   rifiuto di ID duplicato case-insensitive (EntitaGiaEsistenteException) e controllo del
 *   costruttore con filePath nullo/vuoto.
 * - update(Aula): aggiornamento effettivo su CSV dei campi modificati, rifiuto di aula null
 *   (DatiNonValidiException) e di aula inesistente (EntitaNonTrovataException).
 * - delete(String): rimozione persistente da CSV con confronto case-insensitive e trim,
 *   rifiuto di ID null/vuoto (DatiNonValidiException) e ID assente (EntitaNonTrovataException).
 * - findById(String): ricerca case-insensitive con spazi esterni, risoluzione gerarchica
 *   tramite strutturaDao, Optional.empty() su ID null/vuoto o non presente.
 * - findAll(): elenco vuoto su file appena inizializzato, lettura completa multi-riga con
 *   ricostruzione corretta dei campi e lancio di PersistenceException su righe CSV malformate.
 *
 * @see com.github.alessandroaccardo.unihub.persistence.AulaCsvDao
 * @see com.github.alessandroaccardo.unihub.model.Aula
 * 
 * @author Francesca Catena
 */
package com.github.alessandroaccardo.unihub.persistence;

import com.github.alessandroaccardo.unihub.exception.DatiNonValidiException;
import com.github.alessandroaccardo.unihub.exception.EntitaGiaEsistenteException;
import com.github.alessandroaccardo.unihub.exception.EntitaNonTrovataException;
import com.github.alessandroaccardo.unihub.exception.PersistenceException;
import com.github.alessandroaccardo.unihub.model.Aula;
import com.github.alessandroaccardo.unihub.model.Campus;
import com.github.alessandroaccardo.unihub.model.Edificio;
import com.github.alessandroaccardo.unihub.model.Piano;
import com.github.alessandroaccardo.unihub.model.Strumentazione;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @class AulaCsvDaoTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box) per AulaCsvDao.
 */
public class AulaCsvDaoTest {

    @TempDir
    Path tempDir;

    private Path csvFile;
    private Campus campusFisciano;
    private Edificio edificioF;
    private Piano pianoTerra;
    private InMemoryStrutturaDao strutturaDaoStub;
    private AulaCsvDao dao;

    public AulaCsvDaoTest() {
    }

    @BeforeAll
    public static void setUpClass() {
    }

    @AfterAll
    public static void tearDownClass() {
    }

    /**
     * @brief Inizializza la gerarchia strutture stub e un'istanza AulaCsvDao su file CSV temporaneo.
     */
    @BeforeEach
    public void setUp() {
        csvFile = tempDir.resolve("aule_test.csv");

        campusFisciano = new Campus("Fisciano");
        edificioF = new Edificio("Edificio F");
        pianoTerra = new Piano("Piano Terra");
        edificioF.addPiano(pianoTerra);
        campusFisciano.addEdificio(edificioF);

        strutturaDaoStub = new InMemoryStrutturaDao();
        strutturaDaoStub.save(campusFisciano);

        dao = new AulaCsvDao(csvFile.toString(), strutturaDaoStub);
    }

    @AfterEach
    public void tearDown() {
        dao = null;
        strutturaDaoStub = null;
        pianoTerra = null;
        edificioF = null;
        campusFisciano = null;
        csvFile = null;
    }

    /**
     * @brief Verifica save() su persistenza CSV, sanitizzazione separatore, duplicati e input nulli.
     *
     * @details
     * - Tecniche: Equivalence Testing (aula valida completa vs aula null vs filePath non valido)
     *   + Boundary Testing (ID duplicato case-insensitive, presenza di ';' nel nome, nessuna strumentazione).
     * - Partizioni/Confini:
     *   1) Costruttore con filePath null o vuoto -> DatiNonValidiException; creazione automatica del file CSV.
     *   2) Salvataggio di un'aula con dotazioni multiple e nome contenente ';' -> persistita e riletta
     *      da una nuova istanza AulaCsvDao con ';' convertito in spazio.
     *   3) Salvataggio di un'aula inagibile senza strumentazioni -> persistita con agibile=false e set vuoto.
     *   4) Salvataggio con ID già esistente ("f1-01") -> EntitaGiaEsistenteException.
     *   5) save(null) -> DatiNonValidiException.
     * - Oracolo: Il file CSV contiene i record attesi e le violazioni sollevano le eccezioni previste.
     */
    @Test
    public void testSave() {
        // 1. Boundary costruttore e creazione fisica del file CSV con header
        assertTrue(Files.exists(csvFile));
        assertThrows(DatiNonValidiException.class, () -> new AulaCsvDao(null, strutturaDaoStub));
        assertThrows(DatiNonValidiException.class, () -> new AulaCsvDao("   ", strutturaDaoStub));

        // 2. Classe valida: aula completa con separatore ';' nel nome
        Aula aula1 = new Aula(
                campusFisciano,
                edificioF,
                pianoTerra,
                "Aula;Magna",
                "F1-01",
                120,
                EnumSet.of(Strumentazione.PROIETTORE, Strumentazione.IMPIANTO_AUDIO),
                true
        );
        dao.save(aula1);

        // 3. Classe valida / Boundary: aula inagibile e senza dotazioni
        Aula aula2 = new Aula(
                campusFisciano,
                edificioF,
                pianoTerra,
                "Aula S1",
                "S1-02",
                45,
                EnumSet.noneOf(Strumentazione.class),
                false
        );
        dao.save(aula2);

        // Verifica persistenza reale riaprendo una nuova istanza DAO sullo stesso file
        AulaCsvDao daoRiaperta = new AulaCsvDao(csvFile.toString(), strutturaDaoStub);
        List<Aula> lette = daoRiaperta.findAll();
        assertEquals(2, lette.size());

        Aula prima = lette.get(0);
        assertEquals("F1-01", prima.getId());
        assertEquals("Aula Magna", prima.getNome());
        assertEquals(120, prima.getCapienza());
        assertTrue(prima.isAgibile());
        assertEquals(EnumSet.of(Strumentazione.PROIETTORE, Strumentazione.IMPIANTO_AUDIO), prima.getStrumentazioni());

        Aula seconda = lette.get(1);
        assertEquals("S1-02", seconda.getId());
        assertFalse(seconda.isAgibile());
        assertTrue(seconda.getStrumentazioni().isEmpty());

        // 4. Boundary: ID duplicato case-insensitive
        Aula duplicata = new Aula(campusFisciano, edificioF, pianoTerra, "Altra Aula", "f1-01", 50);
        assertThrows(EntitaGiaEsistenteException.class, () -> dao.save(duplicata));

        // 5. Boundary: aula nulla
        assertThrows(DatiNonValidiException.class, () -> dao.save(null));
    }

    /**
     * @brief Verifica update() su modifica persistente, ricerca case-insensitive dell'ID e casi d'errore.
     *
     * @details
     * - Tecniche: Equivalence Testing (aula esistente vs aula assente vs aula null)
     *   + Boundary Testing (aggiornamento di capienza, strumentazioni e stato agibilità con ID lowercase).
     * - Partizioni/Confini:
     *   1) Aggiornamento aula esistente ("f1-01") -> sovrascrive nome, capienza, strumentazioni e agibilità.
     *   2) Aggiornamento aula con ID non registrato -> EntitaNonTrovataException.
     *   3) update(null) -> DatiNonValidiException.
     * - Oracolo: La rilettura da file riflette i nuovi valori lasciando invariato il numero di record.
     */
    @Test
    public void testUpdate() {
        Aula originale = new Aula(
                campusFisciano, edificioF, pianoTerra, "Aula F1", "F1-01", 100,
                EnumSet.of(Strumentazione.PROIETTORE), true
        );
        dao.save(originale);

        // 1. Classe valida: modifica di tutti gli attributi con match case-insensitive sull'ID
        Aula modificata = new Aula(
                campusFisciano, edificioF, pianoTerra, "Aula F1 Rinnovata", "f1-01", 150,
                EnumSet.of(Strumentazione.PRESE_ELETTRICHE, Strumentazione.IMPIANTO_AUDIO), false
        );
        dao.update(modificata);

        AulaCsvDao daoRiaperta = new AulaCsvDao(csvFile.toString(), strutturaDaoStub);
        List<Aula> tutte = daoRiaperta.findAll();
        assertEquals(1, tutte.size());
        Aula letta = tutte.get(0);
        assertEquals("Aula F1 Rinnovata", letta.getNome());
        assertEquals(150, letta.getCapienza());
        assertFalse(letta.isAgibile());
        assertEquals(EnumSet.of(Strumentazione.PRESE_ELETTRICHE, Strumentazione.IMPIANTO_AUDIO), letta.getStrumentazioni());

        // 2. Boundary: aula non presente in archivio
        Aula inesistente = new Aula(campusFisciano, edificioF, pianoTerra, "Aula X", "X-99", 40);
        assertThrows(EntitaNonTrovataException.class, () -> dao.update(inesistente));

        // 3. Boundary: aula nulla
        assertThrows(DatiNonValidiException.class, () -> dao.update(null));
    }

    /**
     * @brief Verifica delete() su rimozione da CSV, normalizzazione ID ed eccezioni su input non validi.
     *
     * @details
     * - Tecniche: Equivalence Testing (ID presente vs ID assente vs ID null/vuoto)
     *   + Boundary Testing (ID con spazi esterni e maiuscole/minuscole differenti).
     * - Partizioni/Confini:
     *   1) Rimozione di " f1-01 " con due aule salvate -> rimuove F1-01 e conserva F2-01.
     *   2) Rimozione di ID non più presente -> EntitaNonTrovataException.
     *   3) delete(null) e delete("   ") -> DatiNonValidiException.
     * - Oracolo: Dopo la riapertura del DAO resta solo l'aula non eliminata.
     */
    @Test
    public void testDelete() {
        Aula aula1 = new Aula(campusFisciano, edificioF, pianoTerra, "Aula F1", "F1-01", 100);
        Aula aula2 = new Aula(campusFisciano, edificioF, pianoTerra, "Aula F2", "F2-01", 80);
        dao.save(aula1);
        dao.save(aula2);

        // 1. Classe valida + Boundary (trim + case-insensitive)
        dao.delete(" f1-01 ");

        AulaCsvDao daoRiaperta = new AulaCsvDao(csvFile.toString(), strutturaDaoStub);
        assertFalse(daoRiaperta.findById("F1-01").isPresent());
        assertTrue(daoRiaperta.findById("F2-01").isPresent());
        assertEquals(1, daoRiaperta.findAll().size());

        // 2. Boundary: ID non trovato
        assertThrows(EntitaNonTrovataException.class, () -> dao.delete("F1-01"));

        // 3. Boundary: ID nullo o vuoto
        assertThrows(DatiNonValidiException.class, () -> dao.delete(null));
        assertThrows(DatiNonValidiException.class, () -> dao.delete("   "));
    }

    /**
     * @brief Verifica findById() su chiave presente, risoluzione strutture e chiavi assenti/nulle.
     *
     * @details
     * - Tecniche: Equivalence Testing (ID presente vs ID inesistente vs ID null/vuoto)
     *   + Boundary Testing (riutilizzo dell'istanza Campus/Edificio/Piano da strutturaDao).
     * - Partizioni/Confini:
     *   1) Ricerca con " f1-01 " (spazi e lowercase) -> Optional presente con oggetti gerarchici
     *      risolti dallo stub strutturaDao.
     *   2) Ricerca senza strutturaDao (strutturaDao == null) -> risolve comunque istanziando nuove strutture.
     *   3) Ricerca di ID assente ("NON-ESISTE"), null e vuoto -> Optional.empty().
     * - Oracolo: Optional presente/vuoto coerente con i dati salvati su file.
     */
    @Test
    public void testFindById() {
        Aula aula1 = new Aula(
                campusFisciano, edificioF, pianoTerra, "Aula F1", "F1-01", 110,
                EnumSet.of(Strumentazione.PROIETTORE), true
        );
        dao.save(aula1);

        // 1. Ricerca valida con risoluzione tramite strutturaDao
        Optional<Aula> trovata = dao.findById(" f1-01 ");
        assertTrue(trovata.isPresent());
        assertEquals("F1-01", trovata.get().getId());
        assertSame(campusFisciano, trovata.get().getCampus());
        assertSame(edificioF, trovata.get().getEdificio());
        assertSame(pianoTerra, trovata.get().getPiano());

        // 2. Ricerca con DAO privo di strutturaDao (fallback su nuove istanze)
        AulaCsvDao daoSenzaStrutture = new AulaCsvDao(csvFile.toString(), null);
        Optional<Aula> trovataFallback = daoSenzaStrutture.findById("F1-01");
        assertTrue(trovataFallback.isPresent());
        assertEquals("Fisciano", trovataFallback.get().getCampus().getNome());

        // 3. Boundary: ID inesistente, nullo o vuoto
        assertFalse(dao.findById("NON-ESISTE").isPresent());
        assertFalse(dao.findById(null).isPresent());
        assertFalse(dao.findById("   ").isPresent());
    }

    /**
     * @brief Verifica findAll() su archivio vuoto, archivio multi-riga e file CSV corrotto.
     *
     * @details
     * - Tecniche: Equivalence Testing (archivio vuoto vs archivio popolato)
     *   + Boundary Testing (riga con meno di 8 colonne, capienza non numerica, strumentazione sconosciuta).
     * - Partizioni/Confini:
     *   1) File CSV appena creato -> findAll() restituisce lista vuota.
     *   2) Dopo il salvataggio di 2 aule -> findAll() restituisce entrambe nell'ordine di salvataggio.
     *   3) File CSV con riga malformata (meno di 8 campi), capienza non numerica o strumentazione
     *      inesistente -> solleva PersistenceException.
     * - Oracolo: Lista vuota/popolata conforme ai record su disco; anomalie di formato intercettate.
     */
    @Test
    public void testFindAll() throws Exception {
        // 1. Archivio iniziale vuoto
        assertTrue(dao.findAll().isEmpty());

        // 2. Archivio popolato con 2 aule
        dao.save(new Aula(campusFisciano, edificioF, pianoTerra, "Aula F1", "F1-01", 100));
        dao.save(new Aula(campusFisciano, edificioF, pianoTerra, "Aula F2", "F2-01", 60));

        List<Aula> risultato = dao.findAll();
        assertEquals(2, risultato.size());
        assertEquals("F1-01", risultato.get(0).getId());
        assertEquals("F2-01", risultato.get(1).getId());

        // 3. Boundary: file CSV con riga incompleta (< 8 colonne)
        Path fileMalformato = tempDir.resolve("aule_malformato.csv");
        Files.write(fileMalformato, Arrays.asList(
                "id;nome;campus;edificio;piano;capienza;strumentazioni;agibile",
                "F1-01;Aula F1;Fisciano"
        ), StandardCharsets.UTF_8);
        AulaCsvDao daoMalformato = new AulaCsvDao(fileMalformato.toString(), strutturaDaoStub);
        assertThrows(PersistenceException.class, daoMalformato::findAll);

        // Boundary: capienza non numerica
        Path fileCapienzaErrata = tempDir.resolve("aule_capienza_errata.csv");
        Files.write(fileCapienzaErrata, Arrays.asList(
                "id;nome;campus;edificio;piano;capienza;strumentazioni;agibile",
                "F1-01;Aula F1;Fisciano;Edificio F;Piano Terra;cento;;true"
        ), StandardCharsets.UTF_8);
        AulaCsvDao daoCapienzaErrata = new AulaCsvDao(fileCapienzaErrata.toString(), strutturaDaoStub);
        assertThrows(PersistenceException.class, daoCapienzaErrata::findAll);

        // Boundary: strumentazione sconosciuta
        Path fileStrumentazioneErrata = tempDir.resolve("aule_strumentazione_errata.csv");
        Files.write(fileStrumentazioneErrata, Arrays.asList(
                "id;nome;campus;edificio;piano;capienza;strumentazioni;agibile",
                "F1-01;Aula F1;Fisciano;Edificio F;Piano Terra;100;LAVAGNA_MAGICA;true"
        ), StandardCharsets.UTF_8);
        AulaCsvDao daoStrumentazioneErrata = new AulaCsvDao(fileStrumentazioneErrata.toString(), strutturaDaoStub);
        assertThrows(PersistenceException.class, daoStrumentazioneErrata::findAll);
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
            throw new UnsupportedOperationException();
        }

        @Override
        public void delete(String id) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<Campus> findById(String id) {
            for (Campus c : store) {
                if (c.getNome().equalsIgnoreCase(id)) {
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
}
