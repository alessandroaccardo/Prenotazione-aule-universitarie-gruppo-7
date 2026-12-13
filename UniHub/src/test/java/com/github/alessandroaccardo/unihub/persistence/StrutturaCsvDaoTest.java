/**
 * @file StrutturaCsvDaoTest.java
 *
 * @brief Suite di unit test Black-Box per il DAO su file CSV StrutturaCsvDao.
 *
 * @details Verifica il contratto CRUD dell'interfaccia Dao<Campus, String> e il comportamento
 * di serializzazione/deserializzazione gerarchica (Campus -> Edificio -> Piano) di StrutturaCsvDao
 * usando file temporanei isolati (@TempDir):
 * - save(Campus): salvataggio persistente su disco di Campus con gerarchia completa (più edifici
 *   e piani), Campus vuoto senza edifici, Edificio senza piani, escaping di ';' e doppi apici '"',
 *   rifiuto di Campus null (DatiNonValidiException), rifiuto di Campus duplicato case-insensitive
 *   (EntitaGiaEsistenteException) e controllo costruttore con filePath nullo/vuoto.
 * - update(Campus): aggiornamento effettivo su CSV (aggiunta/rimozione di edifici e piani) con
 *   match case-insensitive sul nome Campus, rifiuto di Campus null (DatiNonValidiException) e di
 *   Campus inesistente (EntitaNonTrovataException).
 * - delete(String): rimozione persistente da CSV del Campus e dell'intera gerarchia associata con
 *   trim e confronto case-insensitive, rifiuto di ID null/vuoto (DatiNonValidiException) e di
 *   Campus assente (EntitaNonTrovataException).
 * - findById(String): ricerca case-insensitive con spazi esterni, ricostruzione completa della
 *   gerarchia annidata, Optional.empty() su ID null/vuoto o inesistente.
 * - findAll(): elenco vuoto su file appena inizializzato, lettura multi-riga con fusione di righe
 *   appartenenti allo stesso Campus e lancio di PersistenceException su righe malformate (colonne != 3,
 *   virgolette non chiuse, nome Campus mancante, Piano senza Edificio).
 *
 * @see com.github.alessandroaccardo.unihub.persistence.StrutturaCsvDao
 * @see com.github.alessandroaccardo.unihub.model.Campus
 * 
 * @author Francesca Catena
 */
package com.github.alessandroaccardo.unihub.persistence;

import com.github.alessandroaccardo.unihub.exception.DatiNonValidiException;
import com.github.alessandroaccardo.unihub.exception.EntitaGiaEsistenteException;
import com.github.alessandroaccardo.unihub.exception.EntitaNonTrovataException;
import com.github.alessandroaccardo.unihub.exception.PersistenceException;
import com.github.alessandroaccardo.unihub.model.Campus;
import com.github.alessandroaccardo.unihub.model.Edificio;
import com.github.alessandroaccardo.unihub.model.Piano;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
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
 * @class StrutturaCsvDaoTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box) per StrutturaCsvDao.
 */
public class StrutturaCsvDaoTest {

    private static final String CSV_HEADER = "campus;edificio;piano";

    @TempDir
    Path tempDir;

    private Path csvFile;
    private StrutturaCsvDao dao;

    public StrutturaCsvDaoTest() {
    }

    @BeforeAll
    public static void setUpClass() {
    }

    @AfterAll
    public static void tearDownClass() {
    }

    /**
     * @brief Inizializza un'istanza StrutturaCsvDao isolata su un file CSV temporaneo.
     */
    @BeforeEach
    public void setUp() {
        csvFile = tempDir.resolve("strutture_test.csv");
        dao = new StrutturaCsvDao(csvFile.toString());
    }

    @AfterEach
    public void tearDown() {
        dao = null;
        csvFile = null;
    }

    /**
     * @brief Verifica save() su gerarchie complete/parziali, escaping CSV, duplicati e input nulli.
     *
     * @details
     * - Tecniche: Equivalence Testing (Campus completo vs Campus senza edifici vs Campus null)
     *   + Boundary Testing (costruttore con filePath null/vuoto, Edificio senza piani, nomi con ';'
     *   e doppi apici '"', Campus duplicato case-insensitive).
     * - Partizioni/Confini:
     *   1) Costruttore con filePath null o vuoto -> DatiNonValidiException; file CSV creato su disco.
     *   2) Salvataggio Campus con edificio con 2 piani (di cui uno con ';' e '"') ed edificio senza piani ->
     *      persistiti e riletti fedelmente da una nuova istanza StrutturaCsvDao.
     *   3) Salvataggio Campus senza edifici -> persistito con riga "Baronissi;;" e lista edifici vuota.
     *   4) Salvataggio di un Campus già presente ("fisciano") -> EntitaGiaEsistenteException.
     *   5) save(null) -> DatiNonValidiException.
     * - Oracolo: Il file CSV su disco preserva l'intera gerarchia e le violazioni sollevano le eccezioni attese.
     */
    @Test
    public void testSave() {
        // 1. Boundary costruttore e creazione fisica del file CSV
        assertTrue(Files.exists(csvFile));
        assertThrows(DatiNonValidiException.class, () -> new StrutturaCsvDao(null));
        assertThrows(DatiNonValidiException.class, () -> new StrutturaCsvDao("   "));

        // 2. Classe valida: Campus con più edifici, piani con caratteri speciali CSV e un edificio vuoto
        Campus fisciano = new Campus("Fisciano");
        Edificio edificioF = new Edificio("Edificio F; \"Ingegneria\"");
        edificioF.addPiano(new Piano("Piano Terra"));
        edificioF.addPiano(new Piano("Piano 1; Ala \"Nord\""));
        Edificio edificioE = new Edificio("Edificio E"); // senza piani
        fisciano.addEdificio(edificioF);
        fisciano.addEdificio(edificioE);
        dao.save(fisciano);

        // 3. Boundary: Campus senza edifici
        Campus baronissi = new Campus("Baronissi");
        dao.save(baronissi);

        // Verifica persistenza reale riaprendo una nuova istanza DAO sullo stesso file
        StrutturaCsvDao daoRiaperta = new StrutturaCsvDao(csvFile.toString());
        List<Campus> letti = daoRiaperta.findAll();
        assertEquals(2, letti.size());

        Campus primo = letti.get(0);
        assertEquals("Fisciano", primo.getNome());
        assertEquals(2, primo.getEdifici().size());
        Edificio edFLetto = primo.getEdificio("Edificio F; \"Ingegneria\"").orElseThrow(AssertionError::new);
        assertEquals(2, edFLetto.getPiani().size());
        assertTrue(edFLetto.getPiano("Piano Terra").isPresent());
        assertTrue(edFLetto.getPiano("Piano 1; Ala \"Nord\"").isPresent());
        Edificio edELetto = primo.getEdificio("Edificio E").orElseThrow(AssertionError::new);
        assertTrue(edELetto.getPiani().isEmpty());

        Campus secondo = letti.get(1);
        assertEquals("Baronissi", secondo.getNome());
        assertTrue(secondo.getEdifici().isEmpty());

        // 4. Boundary: Campus duplicato (case-insensitive)
        Campus duplicato = new Campus("fisciano");
        assertThrows(EntitaGiaEsistenteException.class, () -> dao.save(duplicato));

        // 5. Boundary: Campus nullo
        assertThrows(DatiNonValidiException.class, () -> dao.save(null));
    }

    /**
     * @brief Verifica update() su modifica persistente della gerarchia e casi d'errore.
     *
     * @details
     * - Tecniche: Equivalence Testing (Campus esistente vs Campus inesistente vs null)
     *   + Boundary Testing (match case-insensitive sul nome Campus, aggiunta/rimozione di edifici e piani).
     * - Partizioni/Confini:
     *   1) Aggiornamento Campus esistente ("fisciano") con nuovo edificio e nuovo piano ->
     *      sovrascrive la gerarchia mantenendo 1 solo Campus su CSV.
     *   2) Aggiornamento Campus con nome non presente in archivio -> EntitaNonTrovataException.
     *   3) update(null) -> DatiNonValidiException.
     * - Oracolo: Riaprendo il DAO da disco la gerarchia risulta aggiornata.
     */
    @Test
    public void testUpdate() {
        Campus originale = new Campus("Fisciano");
        Edificio edOld = new Edificio("Edificio F");
        edOld.addPiano(new Piano("Piano Terra"));
        originale.addEdificio(edOld);
        dao.save(originale);

        // 1. Classe valida: aggiornamento gerarchia con match case-insensitive
        Campus modificato = new Campus("fisciano");
        Edificio edNew = new Edificio("Edificio F3");
        edNew.addPiano(new Piano("Piano 1"));
        edNew.addPiano(new Piano("Piano 2"));
        modificato.addEdificio(edNew);
        dao.update(modificato);

        StrutturaCsvDao daoRiaperta = new StrutturaCsvDao(csvFile.toString());
        List<Campus> tutti = daoRiaperta.findAll();
        assertEquals(1, tutti.size());

        Campus letto = tutti.get(0);
        assertEquals(1, letto.getEdifici().size());
        assertFalse(letto.getEdificio("Edificio F").isPresent());
        Edificio edF3 = letto.getEdificio("Edificio F3").orElseThrow(AssertionError::new);
        assertEquals(2, edF3.getPiani().size());
        assertTrue(edF3.getPiano("Piano 2").isPresent());

        // 2. Boundary: Campus non presente in archivio
        Campus inesistente = new Campus("Salerno Centro");
        assertThrows(EntitaNonTrovataException.class, () -> dao.update(inesistente));

        // 3. Boundary: Campus nullo
        assertThrows(DatiNonValidiException.class, () -> dao.update(null));
    }

    /**
     * @brief Verifica delete() su rimozione da CSV, normalizzazione nome ed eccezioni su input non validi.
     *
     * @details
     * - Tecniche: Equivalence Testing (nome presente vs assente vs null/vuoto)
     *   + Boundary Testing (spazi esterni e maiuscole/minuscole differenti).
     * - Partizioni/Confini:
     *   1) Rimozione di " fisciano " con 2 Campus in archivio -> elimina Fisciano (e i suoi edifici/piani)
     *      conservando Baronissi.
     *   2) Rimozione di Campus non più presente -> EntitaNonTrovataException.
     *   3) delete(null) e delete("   ") -> DatiNonValidiException.
     * - Oracolo: Dopo la riapertura del DAO resta solo il Campus non eliminato.
     */
    @Test
    public void testDelete() {
        Campus fisciano = new Campus("Fisciano");
        Edificio edF = new Edificio("Edificio F");
        edF.addPiano(new Piano("Piano Terra"));
        fisciano.addEdificio(edF);

        dao.save(fisciano);
        dao.save(new Campus("Baronissi"));

        // 1. Classe valida + Boundary (trim + case-insensitive)
        dao.delete(" fisciano ");

        StrutturaCsvDao daoRiaperta = new StrutturaCsvDao(csvFile.toString());
        assertFalse(daoRiaperta.findById("Fisciano").isPresent());
        assertTrue(daoRiaperta.findById("Baronissi").isPresent());
        assertEquals(1, daoRiaperta.findAll().size());

        // 2. Boundary: Campus non trovato
        assertThrows(EntitaNonTrovataException.class, () -> dao.delete("Fisciano"));

        // 3. Boundary: ID nullo o vuoto
        assertThrows(DatiNonValidiException.class, () -> dao.delete(null));
        assertThrows(DatiNonValidiException.class, () -> dao.delete("   "));
    }

    /**
     * @brief Verifica findById() su chiave presente (case-insensitive e trim) e chiavi assenti/nulle.
     *
     * @details
     * - Tecniche: Equivalence Testing (Campus presente vs assente vs null/vuoto)
     *   + Boundary Testing (spazi esterni e maiuscole).
     * - Partizioni/Confini:
     *   1) Ricerca di " FISCIANO " -> Optional presente con gerarchia Edificio/Piano ricostruita.
     *   2) Ricerca di Campus assente, null e stringa vuota -> Optional.empty().
     * - Oracolo: Optional presente/vuoto coerente con i record salvati su file.
     */
    @Test
    public void testFindById() {
        Campus fisciano = new Campus("Fisciano");
        Edificio edF = new Edificio("Edificio F");
        edF.addPiano(new Piano("Piano Primo"));
        fisciano.addEdificio(edF);
        dao.save(fisciano);

        // 1. Ricerca valida con trim e case-insensitive
        Optional<Campus> trovato = dao.findById(" FISCIANO ");
        assertTrue(trovato.isPresent());
        assertEquals("Fisciano", trovato.get().getNome());
        assertTrue(trovato.get().getEdificio("Edificio F").isPresent());
        assertTrue(trovato.get().getEdificio("Edificio F").get().getPiano("Piano Primo").isPresent());

        // 2. Boundary: Campus assente, nullo o vuoto
        assertFalse(dao.findById("Baronissi").isPresent());
        assertFalse(dao.findById(null).isPresent());
        assertFalse(dao.findById("   ").isPresent());
    }

    /**
     * @brief Verifica findAll() su archivio vuoto, archivio multi-riga e file CSV corrotti.
     *
     * @details
     * - Tecniche: Equivalence Testing (archivio vuoto vs archivio popolato)
     *   + Boundary Testing (colonne != 3, virgolette non chiuse, nome Campus vuoto, Piano senza Edificio).
     * - Partizioni/Confini:
     *   1) File CSV appena creato -> findAll() restituisce lista vuota.
     *   2) Dopo il salvataggio di 2 Campus -> findAll() restituisce entrambi nell'ordine.
     *   3) File CSV con 2 colonne, virgolette non chiuse, Campus vuoto o Piano senza Edificio ->
     *      solleva PersistenceException.
     * - Oracolo: Lista vuota/popolata conforme al file; errori di formato o gerarchia intercettati.
     */
    @Test
    public void testFindAll() throws Exception {
        // 1. Archivio iniziale vuoto
        assertTrue(dao.findAll().isEmpty());

        // 2. Archivio popolato
        dao.save(new Campus("Fisciano"));
        dao.save(new Campus("Baronissi"));

        List<Campus> risultato = dao.findAll();
        assertEquals(2, risultato.size());
        assertEquals("Fisciano", risultato.get(0).getNome());
        assertEquals("Baronissi", risultato.get(1).getNome());

        // 3. Boundary: riga con numero di colonne errato (!= 3)
        Path fileColonneErrate = tempDir.resolve("strutture_colonne_errate.csv");
        Files.write(fileColonneErrate, Arrays.asList(
                CSV_HEADER,
                "Fisciano;Edificio F"
        ), StandardCharsets.UTF_8);
        StrutturaCsvDao daoColonneErrate = new StrutturaCsvDao(fileColonneErrate.toString());
        assertThrows(PersistenceException.class, daoColonneErrate::findAll);

        // Boundary: virgolette non chiuse
        Path fileVirgolette = tempDir.resolve("strutture_virgolette.csv");
        Files.write(fileVirgolette, Arrays.asList(
                CSV_HEADER,
                "Fisciano;\"Edificio F;Piano Terra"
        ), StandardCharsets.UTF_8);
        StrutturaCsvDao daoVirgolette = new StrutturaCsvDao(fileVirgolette.toString());
        assertThrows(PersistenceException.class, daoVirgolette::findAll);

        // Boundary: nome Campus mancante
        Path fileCampusVuoto = tempDir.resolve("strutture_campus_vuoto.csv");
        Files.write(fileCampusVuoto, Arrays.asList(
                CSV_HEADER,
                ";Edificio F;Piano Terra"
        ), StandardCharsets.UTF_8);
        StrutturaCsvDao daoCampusVuoto = new StrutturaCsvDao(fileCampusVuoto.toString());
        assertThrows(PersistenceException.class, daoCampusVuoto::findAll);

        // Boundary: Piano senza Edificio
        Path filePianoOrfano = tempDir.resolve("strutture_piano_orfano.csv");
        Files.write(filePianoOrfano, Arrays.asList(
                CSV_HEADER,
                "Fisciano;;Piano Terra"
        ), StandardCharsets.UTF_8);
        StrutturaCsvDao daoPianoOrfano = new StrutturaCsvDao(filePianoOrfano.toString());
        assertThrows(PersistenceException.class, daoPianoOrfano::findAll);
    }
}
