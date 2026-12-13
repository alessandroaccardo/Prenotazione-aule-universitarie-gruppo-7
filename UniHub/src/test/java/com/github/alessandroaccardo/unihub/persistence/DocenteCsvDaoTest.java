/**
 * @file DocenteCsvDaoTest.java
 *
 * @brief Suite di unit test Black-Box per il DAO su file CSV DocenteCsvDao.
 *
 * @details Verifica il contratto CRUD dell'interfaccia Dao<Docente, String> e il comportamento
 * di serializzazione/deserializzazione CSV di DocenteCsvDao usando file
 * temporanei isolati (@TempDir):
 * - save(Docente): salvataggio persistente su disco con campi facoltativi vuoti in coda,
 *   escaping di ';', doppi apici '"' e ritorni a capo nei campi descrittivi, rifiuto di
 *   docente null (DatiNonValidiException), rifiuto di e-mail duplicata case-insensitive
 *   (EntitaGiaEsistenteException) e controllo costruttore con filePath nullo/vuoto.
 * - update(Docente): aggiornamento effettivo su CSV mantenendo invariata l'e-mail (anche con
 *   match case-insensitive), rifiuto di docente null (DatiNonValidiException) e di e-mail
 *   assente (EntitaNonTrovataException).
 * - delete(String): rimozione persistente da CSV con trim e confronto case-insensitive,
 *   rifiuto di ID null/vuoto (DatiNonValidiException) e ID assente (EntitaNonTrovataException).
 * - findById(String): ricerca case-insensitive con spazi esterni, Optional.empty() su ID
 *   null/vuoto o inesistente.
 * - findAll(): elenco vuoto su file appena inizializzato, lettura multi-riga completa e
 *   lancio di PersistenceException su righe malformate (colonne != 6, virgolette non chiuse,
 *   dati di dominio corrotti).
 *
 * @see com.github.alessandroaccardo.unihub.persistence.DocenteCsvDao
 * @see com.github.alessandroaccardo.unihub.model.Docente
 * 
 * @author Francesca Catena
 */
package com.github.alessandroaccardo.unihub.persistence;

import com.github.alessandroaccardo.unihub.exception.DatiNonValidiException;
import com.github.alessandroaccardo.unihub.exception.EntitaGiaEsistenteException;
import com.github.alessandroaccardo.unihub.exception.EntitaNonTrovataException;
import com.github.alessandroaccardo.unihub.exception.PersistenceException;
import com.github.alessandroaccardo.unihub.model.Docente;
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
 * @class DocenteCsvDaoTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box) per DocenteCsvDao.
 */
public class DocenteCsvDaoTest {

    @TempDir
    Path tempDir;

    private Path csvFile;
    private DocenteCsvDao dao;

    public DocenteCsvDaoTest() {
    }

    @BeforeAll
    public static void setUpClass() {
    }

    @AfterAll
    public static void tearDownClass() {
    }

    /**
     * @brief Inizializza un'istanza DocenteCsvDao isolata su un file CSV temporaneo.
     */
    @BeforeEach
    public void setUp() {
        csvFile = tempDir.resolve("docenti_test.csv");
        dao = new DocenteCsvDao(csvFile.toString());
    }

    @AfterEach
    public void tearDown() {
        dao = null;
        csvFile = null;
    }

    /**
     * @brief Verifica save() su persistenza CSV, escaping caratteri speciali, campi vuoti in coda e duplicati.
     *
     * @details
     * - Tecniche: Equivalence Testing (docente completo vs docente minimale vs docente null)
     *   + Boundary Testing (costruttore con filePath null/vuoto, caratteri ';' e '"' nei campi
     *   facoltativi, campi facoltativi vuoti in coda, e-mail duplicata case-insensitive).
     * - Partizioni/Confini:
     *   1) Costruttore con filePath null o vuoto -> DatiNonValidiException; file CSV creato su disco.
     *   2) Salvataggio docente con ';', doppi apici '"' in dipartimento/descrizione -> persistito e
     *      riletto fedelmente da una nuova istanza DocenteCsvDao.
     *   3) Salvataggio docente con soli campi obbligatori (3 campi facoltativi vuoti in coda) ->
     *      riletto con 6 colonne integre senza troncamento.
     *   4) Salvataggio di un secondo docente con la stessa e-mail (anche in maiuscolo) ->
     *      EntitaGiaEsistenteException.
     *   5) save(null) -> DatiNonValidiException.
     * - Oracolo: Il file CSV su disco preserva tutti i campi e le violazioni sollevano le eccezioni attese.
     */
    @Test
    public void testSave() {
        // 1. Boundary costruttore e creazione fisica del file CSV
        assertTrue(Files.exists(csvFile));
        assertThrows(DatiNonValidiException.class, () -> new DocenteCsvDao(null));
        assertThrows(DatiNonValidiException.class, () -> new DocenteCsvDao("   "));

        // 2. Classe valida: docente completo con separatore ';' e doppi apici '"' nei campi facoltativi
        Docente d1 = new Docente(
                "Mario",
                "Rossi",
                "m.rossi@unisa.it",
                "DIEM; Area \"Informatica\"",
                "Ricevimento: martedì 10:00; giovedì \"su appuntamento\"",
                "/tmp/foto_rossi.png"
        );
        dao.save(d1);

        // 3. Boundary: docente minimale con campi facoltativi vuoti in coda
        Docente d2 = new Docente("Anna", "Bianchi", "a.bianchi@unisa.it");
        dao.save(d2);

        // Verifica persistenza reale riaprendo una nuova istanza DAO sullo stesso file
        DocenteCsvDao daoRiaperta = new DocenteCsvDao(csvFile.toString());
        List<Docente> letti = daoRiaperta.findAll();
        assertEquals(2, letti.size());

        Docente primo = letti.get(0);
        assertEquals("Mario", primo.getNome());
        assertEquals("Rossi", primo.getCognome());
        assertEquals("m.rossi@unisa.it", primo.getEmail());
        assertEquals("DIEM; Area \"Informatica\"", primo.getDipartimento());
        assertEquals("Ricevimento: martedì 10:00; giovedì \"su appuntamento\"", primo.getDescrizione());
        assertEquals("/tmp/foto_rossi.png", primo.getFotoPath());

        Docente secondo = letti.get(1);
        assertEquals("a.bianchi@unisa.it", secondo.getEmail());
        assertEquals("", secondo.getDipartimento());
        assertEquals("", secondo.getDescrizione());
        assertEquals("", secondo.getFotoPath());

        // 4. Boundary: e-mail duplicata (case-insensitive)
        Docente duplicato = new Docente("Marco", "Rossi", "M.ROSSI@UNISA.IT");
        assertThrows(EntitaGiaEsistenteException.class, () -> dao.save(duplicato));

        // 5. Boundary: docente nullo
        assertThrows(DatiNonValidiException.class, () -> dao.save(null));
    }

    /**
     * @brief Verifica update() su modifica persistente, confronto case-insensitive e casi d'errore.
     *
     * @details
     * - Tecniche: Equivalence Testing (docente esistente vs docente assente vs docente null)
     *   + Boundary Testing (aggiornamento di tutti i campi modificabili con e-mail in maiuscolo).
     * - Partizioni/Confini:
     *   1) Aggiornamento di un docente registrato ("M.ROSSI@UNISA.IT") -> sovrascrive nome, cognome,
     *      dipartimento, descrizione e fotoPath mantenendo 1 solo record su CSV.
     *   2) Aggiornamento di un docente con e-mail non presente in archivio -> EntitaNonTrovataException.
     *   3) update(null) -> DatiNonValidiException.
     * - Oracolo: Riaprendo il DAO da disco i dati risultano aggiornati.
     */
    @Test
    public void testUpdate() {
        Docente originale = new Docente("Mario", "Rossi", "m.rossi@unisa.it", "DIEM", "Vecchia nota", "");
        dao.save(originale);

        // 1. Classe valida: aggiornamento campi con match case-insensitive sull'e-mail
        Docente modificato = new Docente(
                "Mariano",
                "De Rossi",
                "M.ROSSI@UNISA.IT",
                "DIIN",
                "Nuova descrizione; aggiornata",
                "/img/derossi.jpg"
        );
        dao.update(modificato);

        DocenteCsvDao daoRiaperta = new DocenteCsvDao(csvFile.toString());
        List<Docente> tutti = daoRiaperta.findAll();
        assertEquals(1, tutti.size());

        Docente letto = tutti.get(0);
        assertEquals("Mariano", letto.getNome());
        assertEquals("De Rossi", letto.getCognome());
        assertEquals("m.rossi@unisa.it", letto.getEmail());
        assertEquals("DIIN", letto.getDipartimento());
        assertEquals("Nuova descrizione; aggiornata", letto.getDescrizione());
        assertEquals("/img/derossi.jpg", letto.getFotoPath());

        // 2. Boundary: docente non presente in archivio
        Docente inesistente = new Docente("Luigi", "Verdi", "l.verdi@unisa.it");
        assertThrows(EntitaNonTrovataException.class, () -> dao.update(inesistente));

        // 3. Boundary: docente nullo
        assertThrows(DatiNonValidiException.class, () -> dao.update(null));
    }

    /**
     * @brief Verifica delete() su rimozione da CSV, normalizzazione e-mail ed eccezioni su input non validi.
     *
     * @details
     * - Tecniche: Equivalence Testing (e-mail presente vs e-mail assente vs null/vuoto)
     *   + Boundary Testing (e-mail con spazi esterni e caratteri maiuscoli).
     * - Partizioni/Confini:
     *   1) Rimozione di " M.ROSSI@UNISA.IT " con 2 docenti in archivio -> elimina Rossi e conserva Bianchi.
     *   2) Rimozione di e-mail già eliminata -> EntitaNonTrovataException.
     *   3) delete(null) e delete("   ") -> DatiNonValidiException.
     * - Oracolo: Dopo la riapertura del DAO resta solo il docente non eliminato.
     */
    @Test
    public void testDelete() {
        dao.save(new Docente("Mario", "Rossi", "m.rossi@unisa.it"));
        dao.save(new Docente("Anna", "Bianchi", "a.bianchi@unisa.it"));

        // 1. Classe valida + Boundary (trim + case-insensitive)
        dao.delete(" M.ROSSI@UNISA.IT ");

        DocenteCsvDao daoRiaperta = new DocenteCsvDao(csvFile.toString());
        assertFalse(daoRiaperta.findById("m.rossi@unisa.it").isPresent());
        assertTrue(daoRiaperta.findById("a.bianchi@unisa.it").isPresent());
        assertEquals(1, daoRiaperta.findAll().size());

        // 2. Boundary: docente non trovato
        assertThrows(EntitaNonTrovataException.class, () -> dao.delete("m.rossi@unisa.it"));

        // 3. Boundary: e-mail nulla o vuota
        assertThrows(DatiNonValidiException.class, () -> dao.delete(null));
        assertThrows(DatiNonValidiException.class, () -> dao.delete("   "));
    }

    /**
     * @brief Verifica findById() su chiave presente (case-insensitive e trim) e chiavi assenti/nulle.
     *
     * @details
     * - Tecniche: Equivalence Testing (e-mail presente vs e-mail assente vs null/vuoto)
     *   + Boundary Testing (spazi esterni e maiuscole).
     * - Partizioni/Confini:
     *   1) Ricerca con " M.ROSSI@UNISA.IT " -> Optional presente con il Docente atteso.
     *   2) Ricerca di e-mail assente, null e stringa vuota -> Optional.empty().
     * - Oracolo: Optional presente/vuoto coerente con i record salvati su file.
     */
    @Test
    public void testFindById() {
        dao.save(new Docente("Mario", "Rossi", "m.rossi@unisa.it", "DIEM", "", ""));

        // 1. Ricerca valida con trim e case-insensitive
        Optional<Docente> trovato = dao.findById(" M.ROSSI@UNISA.IT ");
        assertTrue(trovato.isPresent());
        assertEquals("Mario", trovato.get().getNome());
        assertEquals("Rossi", trovato.get().getCognome());
        assertEquals("DIEM", trovato.get().getDipartimento());

        // 2. Boundary: e-mail assente, nulla o vuota
        assertFalse(dao.findById("inesistente@unisa.it").isPresent());
        assertFalse(dao.findById(null).isPresent());
        assertFalse(dao.findById("   ").isPresent());
    }

    /**
     * @brief Verifica findAll() su archivio vuoto, archivio multi-riga e file CSV corrotti.
     *
     * @details
     * - Tecniche: Equivalence Testing (archivio vuoto vs archivio popolato)
     *   + Boundary Testing (numero colonne != 6, virgolette non chiuse, dati di dominio invalidi).
     * - Partizioni/Confini:
     *   1) File CSV appena creato -> findAll() restituisce lista vuota.
     *   2) Dopo il salvataggio di 2 docenti -> findAll() restituisce entrambi nell'ordine di inserimento.
     *   3) File CSV con 4 colonne invece di 6, con virgolette aperte e non chiuse, oppure con
     *      e-mail/nome non validi -> solleva PersistenceException.
     * - Oracolo: Lista vuota/popolata conforme al file; errori di formato o dominio intercettati.
     */
    @Test
    public void testFindAll() throws Exception {
        // 1. Archivio iniziale vuoto
        assertTrue(dao.findAll().isEmpty());

        // 2. Archivio popolato
        dao.save(new Docente("Mario", "Rossi", "m.rossi@unisa.it"));
        dao.save(new Docente("Anna", "Bianchi", "a.bianchi@unisa.it"));

        List<Docente> risultato = dao.findAll();
        assertEquals(2, risultato.size());
        assertEquals("m.rossi@unisa.it", risultato.get(0).getEmail());
        assertEquals("a.bianchi@unisa.it", risultato.get(1).getEmail());

        // 3. Boundary: riga con numero di colonne errato (!= 6)
        Path fileColonneErrate = tempDir.resolve("docenti_colonne_errate.csv");
        Files.write(fileColonneErrate, Arrays.asList(
                "nome;cognome;email;dipartimento;descrizione;fotoPath",
                "Mario;Rossi;m.rossi@unisa.it;DIEM"
        ), StandardCharsets.UTF_8);
        DocenteCsvDao daoColonneErrate = new DocenteCsvDao(fileColonneErrate.toString());
        assertThrows(PersistenceException.class, daoColonneErrate::findAll);

        // Boundary: virgolette di apertura non chiuse
        Path fileVirgolette = tempDir.resolve("docenti_virgolette.csv");
        Files.write(fileVirgolette, Arrays.asList(
                "nome;cognome;email;dipartimento;descrizione;fotoPath",
                "Mario;Rossi;m.rossi@unisa.it;\"DIEM;nota;"
        ), StandardCharsets.UTF_8);
        DocenteCsvDao daoVirgolette = new DocenteCsvDao(fileVirgolette.toString());
        assertThrows(PersistenceException.class, daoVirgolette::findAll);

        // Boundary: dati di dominio corrotti (e-mail non @unisa.it)
        Path fileCorrotto = tempDir.resolve("docenti_corrotto.csv");
        Files.write(fileCorrotto, Arrays.asList(
                "nome;cognome;email;dipartimento;descrizione;fotoPath",
                "Mario;Rossi;m.rossi@gmail.com;;;"
        ), StandardCharsets.UTF_8);
        DocenteCsvDao daoCorrotto = new DocenteCsvDao(fileCorrotto.toString());
        assertThrows(PersistenceException.class, daoCorrotto::findAll);
    }
}
