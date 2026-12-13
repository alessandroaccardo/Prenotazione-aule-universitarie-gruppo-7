/**
 * @file PrenotazioneCsvDaoTest.java
 *
 * @brief Suite di unit test Black-Box per il DAO su file CSV PrenotazioneCsvDao.
 *
 * @details Verifica il contratto CRUD dell'interfaccia Dao<Prenotazione, String>
 * e il comportamento di serializzazione/deserializzazione CSV di
 * PrenotazioneCsvDao usando file temporanei isolati (@TempDir): -
 * save(Prenotazione): salvataggio persistente su disco di prenotazione singola
 * (dataFineRicorrenza vuota in coda) e ricorrente, escaping di ';' e doppi
 * apici '"' in nomeAttivita, rifiuto di prenotazione null
 * (DatiNonValidiException), rifiuto di ID duplicato
 * (EntitaGiaEsistenteException) e controllo del costruttore con filePath
 * nullo/vuoto. - update(Prenotazione): aggiornamento effettivo su CSV dei campi
 * modificati a parità di ID, rifiuto di prenotazione null
 * (DatiNonValidiException) e di ID assente (EntitaNonTrovataException). -
 * delete(String): rimozione persistente da CSV con trim sull'ID, rifiuto di ID
 * null/vuoto (DatiNonValidiException) e ID assente o con case diverso
 * (EntitaNonTrovataException). - findById(String): ricerca con trim sull'ID,
 * Optional.empty() su ID null/vuoto, inesistente o con case diverso. -
 * findAll(): elenco vuoto su file appena inizializzato, lettura multi-riga
 * completa e lancio di PersistenceException su righe malformate (colonne != 19,
 * virgolette non chiuse, tipo attività o data/ora corrotti).
 *
 * @see com.github.alessandroaccardo.unihub.persistence.PrenotazioneCsvDao
 * @see com.github.alessandroaccardo.unihub.model.Prenotazione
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
import com.github.alessandroaccardo.unihub.model.Docente;
import com.github.alessandroaccardo.unihub.model.Edificio;
import com.github.alessandroaccardo.unihub.model.Piano;
import com.github.alessandroaccardo.unihub.model.Prenotazione;
import com.github.alessandroaccardo.unihub.model.Strumentazione;
import com.github.alessandroaccardo.unihub.model.TipoAttivita;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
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
 * @class PrenotazioneCsvDaoTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box) per PrenotazioneCsvDao.
 */
public class PrenotazioneCsvDaoTest {

    private static final String CSV_HEADER
            = "id;idAula;nomeAula;campus;edificio;piano;capienza;agibile;"
            + "emailDocente;nomeDocente;cognomeDocente;dipartimentoDocente;"
            + "tipoAttivita;nomeAttivita;data;oraInizio;oraFine;ricorrente;dataFineRicorrenza";

    @TempDir
    Path tempDir;

    private Path csvFile;
    private PrenotazioneCsvDao dao;
    private Aula aulaF1;
    private Docente docenteRossi;

    public PrenotazioneCsvDaoTest() {
    }

    @BeforeAll
    public static void setUpClass() {
    }

    @AfterAll
    public static void tearDownClass() {
    }

    /**
     * @brief Inizializza le entità di supporto e un'istanza PrenotazioneCsvDao
     * su file temporaneo.
     */
    @BeforeEach
    public void setUp() {
        csvFile = tempDir.resolve("prenotazioni_test.csv");
        dao = new PrenotazioneCsvDao(csvFile.toString());

        Campus campus = new Campus("Fisciano");
        Edificio edificio = new Edificio("Edificio F");
        Piano piano = new Piano("Piano Terra");
        edificio.addPiano(piano);
        campus.addEdificio(edificio);

        aulaF1 = new Aula(campus, edificio, piano, "Aula F1", "F1-01", 120,
                EnumSet.of(Strumentazione.PROIETTORE), true);
        docenteRossi = new Docente("Mario", "Rossi", "m.rossi@unisa.it", "DI", "", "");
    }

    @AfterEach
    public void tearDown() {
        docenteRossi = null;
        aulaF1 = null;
        dao = null;
        csvFile = null;
    }

    /**
     * @brief Verifica save() su prenotazione singola, ricorrente, escaping CSV,
     * duplicati e input nulli.
     *
     * @details - Tecniche: Equivalence Testing (prenotazione singola vs
     * ricorrente vs null) + Boundary Testing (costruttore con filePath
     * null/vuoto, caratteri ';' e '"' in nomeAttivita, campo dataFineRicorrenza
     * vuoto in coda, ID duplicato). - Partizioni/Confini: 1) Costruttore con
     * filePath null o vuoto -> DatiNonValidiException; creazione fisica file
     * CSV. 2) Salvataggio prenotazione singola con ';' e '"' in nomeAttivita ->
     * persistita e riletta da una nuova istanza PrenotazioneCsvDao con
     * ricorrente=false e dataFineRicorrenza=null. 3) Salvataggio prenotazione
     * ricorrente -> persistita con ricorrente=true e dataFineRicorrenza. 4)
     * Salvataggio con ID già esistente -> EntitaGiaEsistenteException. 5)
     * save(null) -> DatiNonValidiException. - Oracolo: Il file CSV preserva
     * tutti i 19 campi e le violazioni sollevano le eccezioni attese.
     */
    @Test
    public void testSave() {
        // 1. Boundary costruttore e creazione fisica del file CSV
        assertTrue(Files.exists(csvFile));
        assertThrows(DatiNonValidiException.class, () -> new PrenotazioneCsvDao(null));
        assertThrows(DatiNonValidiException.class, () -> new PrenotazioneCsvDao("   "));

        // 2. Classe valida: prenotazione singola con caratteri speciali CSV nel nome attività
        Prenotazione singola = new Prenotazione(
                aulaF1,
                docenteRossi,
                TipoAttivita.SEMINARIO,
                "Seminario; \"Architetture\" Java",
                "PREN_1",
                LocalDate.of(2027, 5, 10),
                LocalTime.of(9, 0),
                LocalTime.of(11, 0)
        );
        dao.save(singola);

        // 3. Classe valida: prenotazione ricorrente con data di termine
        Prenotazione ricorrente = new Prenotazione(
                aulaF1,
                docenteRossi,
                TipoAttivita.LEZIONE,
                "Ingegneria del Software",
                "SERIE_1_1",
                LocalDate.of(2027, 5, 12),
                LocalTime.of(14, 0),
                LocalTime.of(16, 30),
                true,
                LocalDate.of(2027, 6, 16)
        );
        dao.save(ricorrente);

        // Verifica persistenza reale riaprendo una nuova istanza DAO sullo stesso file
        PrenotazioneCsvDao daoRiaperta = new PrenotazioneCsvDao(csvFile.toString());
        List<Prenotazione> lette = daoRiaperta.findAll();
        assertEquals(2, lette.size());

        Prenotazione prima = lette.get(0);
        assertEquals("PREN_1", prima.getId());
        assertEquals("DI", prima.getDocente().getDipartimento());
        assertEquals(TipoAttivita.SEMINARIO, prima.getTipoAttivita());
        assertEquals("Seminario; \"Architetture\" Java", prima.getNomeAttivita());
        assertEquals(LocalDate.of(2027, 5, 10), prima.getData());
        assertEquals(LocalTime.of(9, 0), prima.getOraInizio());
        assertEquals(LocalTime.of(11, 0), prima.getOraFine());
        assertFalse(prima.isRicorrente());
        assertNull(prima.getDataFineRicorrenza());

        Prenotazione seconda = lette.get(1);
        assertEquals("SERIE_1_1", seconda.getId());
        assertTrue(seconda.isRicorrente());
        assertEquals(LocalDate.of(2027, 6, 16), seconda.getDataFineRicorrenza());

        // 4. Boundary: ID duplicato
        Prenotazione duplicata = new Prenotazione(
                aulaF1,
                docenteRossi,
                TipoAttivita.ESAME,
                "Esame",
                "PREN_1",
                LocalDate.of(2027, 5, 20),
                LocalTime.of(10, 0),
                LocalTime.of(12, 0)
        );
        assertThrows(EntitaGiaEsistenteException.class, () -> dao.save(duplicata));

        // 5. Boundary: prenotazione nulla
        assertThrows(DatiNonValidiException.class, () -> dao.save(null));
    }

    /**
     * @brief Verifica update() su aggiornamento persistente e casi d'errore.
     *
     * @details - Tecniche: Equivalence Testing (prenotazione esistente vs
     * inesistente vs null) + Boundary Testing (cambio tipologia, orario,
     * docente e conversione da singola a ricorrente). - Partizioni/Confini: 1)
     * Aggiornamento prenotazione esistente ("PREN_1") -> sovrascrive i campi
     * mantenendo 1 record. 2) Aggiornamento prenotazione con ID non registrato
     * -> EntitaNonTrovataException. 3) update(null) -> DatiNonValidiException.
     * - Oracolo: Riaprendo il DAO da disco i dati risultano aggiornati.
     */
    @Test
    public void testUpdate() {
        Prenotazione originale = new Prenotazione(
                aulaF1,
                docenteRossi,
                TipoAttivita.LEZIONE,
                "Corso Base",
                "PREN_1",
                LocalDate.of(2027, 5, 10),
                LocalTime.of(9, 0),
                LocalTime.of(11, 0)
        );
        dao.save(originale);

        // 1. Classe valida: aggiornamento completo mantenendo l'ID
        Docente nuovoDocente = new Docente("Anna", "Bianchi", "a.bianchi@unisa.it", "DIEM", "", "");
        Prenotazione modificata = new Prenotazione(
                aulaF1,
                nuovoDocente,
                TipoAttivita.ESAME,
                "Esame Finale",
                "PREN_1",
                LocalDate.of(2027, 6, 1),
                LocalTime.of(15, 0),
                LocalTime.of(18, 0),
                true,
                LocalDate.of(2027, 6, 15)
        );
        dao.update(modificata);
        PrenotazioneCsvDao daoRiaperta = new PrenotazioneCsvDao(csvFile.toString());
        List<Prenotazione> tutte = daoRiaperta.findAll();
        assertEquals(1, tutte.size());
        Prenotazione letta = tutte.get(0);
        assertEquals(TipoAttivita.ESAME, letta.getTipoAttivita());
        assertEquals("Esame Finale", letta.getNomeAttivita());
        assertEquals("a.bianchi@unisa.it", letta.getDocente().getEmail());
        assertEquals("DIEM", letta.getDocente().getDipartimento());
        assertEquals(LocalDate.of(2027, 6, 1), letta.getData());
        assertTrue(letta.isRicorrente());
        assertEquals(LocalDate.of(2027, 6, 15), letta.getDataFineRicorrenza());
// 2. Boundary: prenotazione inesistente
        Prenotazione inesistente = new Prenotazione(
                aulaF1,
                docenteRossi,
                TipoAttivita.LEZIONE,
                "Altra",
                "PREN_99",
                LocalDate.of(2027, 6, 2),
                LocalTime.of(9, 0),
                LocalTime.of(10, 0)
        );
        assertThrows(EntitaNonTrovataException.class, () -> dao.update(inesistente));
// 3. Boundary: prenotazione nulla
        assertThrows(DatiNonValidiException.class, () -> dao.update(null));
    }

    /**
     * @brief Verifica delete() su rimozione da CSV, trim sull'ID ed eccezioni
     * su input non validi.
     *
     * @details - Tecniche: Equivalence Testing (ID presente vs ID assente vs ID
     * null/vuoto) + Boundary Testing (ID con spazi esterni, confronto
     * case-sensitive). - Partizioni/Confini: 1) Rimozione di " PREN_1 " con 2
     * prenotazioni in archivio -> rimuove PREN_1 e conserva PREN_2. 2)
     * Rimozione con case errato ("pren_2") o ID non presente ->
     * EntitaNonTrovataException. 3) delete(null) e delete(" ") ->
     * DatiNonValidiException. - Oracolo: Dopo la riapertura del DAO resta solo
     * la prenotazione non eliminata.
     */
    @Test
    public void testDelete() {
        dao.save(new Prenotazione(
                aulaF1, docenteRossi, TipoAttivita.LEZIONE, "Corso 1",
                "PREN_1", LocalDate.of(2027, 5, 10), LocalTime.of(9, 0), LocalTime.of(11, 0)
        ));
        dao.save(new Prenotazione(
                aulaF1, docenteRossi, TipoAttivita.ESAME, "Esame 2",
                "PREN_2", LocalDate.of(2027, 5, 11), LocalTime.of(14, 0), LocalTime.of(16, 0)
        ));
// 1. Classe valida + Boundary trim
        dao.delete("  PREN_1  ");
        PrenotazioneCsvDao daoRiaperta = new PrenotazioneCsvDao(csvFile.toString());
        assertFalse(daoRiaperta.findById("PREN_1").isPresent());
        assertTrue(daoRiaperta.findById("PREN_2").isPresent());
        assertEquals(1, daoRiaperta.findAll().size());
// 2. Boundary: ID con case diverso o non trovato
        assertThrows(EntitaNonTrovataException.class, () -> dao.delete("pren_2"));
        assertThrows(EntitaNonTrovataException.class, () -> dao.delete("PREN_1"));
// 3. Boundary: ID nullo o vuoto
        assertThrows(DatiNonValidiException.class, () -> dao.delete(null));
        assertThrows(DatiNonValidiException.class, () -> dao.delete("   "));
    }

    /**
     * @brief Verifica findById() su chiave presente (con trim) e chiavi
     * assenti/nulle.
     *
     * @details - Tecniche: Equivalence Testing (ID presente vs ID inesistente
     * vs null/vuoto) + Boundary Testing (spazi esterni e confronto
     * case-sensitive). - Partizioni/Confini: 1) Ricerca di " PREN_1 " ->
     * Optional presente con la Prenotazione attesa. 2) Ricerca di "pren_1"
     * (case diverso), ID assente, null e stringa vuota -> Optional.empty(). -
     * Oracolo: Optional presente/vuoto coerente con i record salvati su file.
     */
    @Test
    public void testFindById() {
        dao.save(new Prenotazione(
                aulaF1, docenteRossi, TipoAttivita.LEZIONE, "Ingegneria del Software",
                "PREN_1", LocalDate.of(2027, 5, 10), LocalTime.of(9, 0), LocalTime.of(11, 0)
        ));
// 1. Ricerca valida con trim
        Optional<Prenotazione> trovata = dao.findById("  PREN_1 ");
        assertTrue(trovata.isPresent());
        assertEquals("PREN_1", trovata.get().getId());
        assertEquals("Ingegneria del Software", trovata.get().getNomeAttivita());
        assertEquals("F1-01", trovata.get().getAula().getId());
        assertEquals("m.rossi@unisa.it", trovata.get().getDocente().getEmail());
        assertEquals("DI", trovata.get().getDocente().getDipartimento());
// 2. Boundary: case-sensitivity, ID inesistente, nullo o vuoto
        assertFalse(dao.findById("pren_1").isPresent());
        assertFalse(dao.findById("PREN_999").isPresent());
        assertFalse(dao.findById(null).isPresent());
        assertFalse(dao.findById("  ").isPresent());
    }

    /**
     * @brief Verifica findAll() su archivio vuoto, archivio multi-riga e file
     * CSV corrotti.
     *
     * @details - Tecniche: Equivalence Testing (archivio vuoto vs archivio
     * popolato) + Boundary Testing (numero colonne != 19, virgolette non
     * chiuse, TipoAttivita o data corrotti). - Partizioni/Confini: 1) File CSV
     * appena creato -> findAll() restituisce lista vuota. 2) Dopo il
     * salvataggio di 2 prenotazioni -> findAll() restituisce entrambe
     * nell'ordine. 3) File CSV con colonne != 19, virgolette aperte e non
     * chiuse, TipoAttivita sconosciuta o data malformata -> solleva
     * PersistenceException. - Oracolo: Lista vuota/popolata conforme al file;
     * errori di formato o dominio intercettati.
     */
    @Test
    public void testFindAll() throws Exception {
// 1. Archivio iniziale vuoto
        assertTrue(dao.findAll().isEmpty());
// 2. Archivio popolato
        dao.save(new Prenotazione(
                aulaF1, docenteRossi, TipoAttivita.LEZIONE, "Corso 1",
                "PREN_1", LocalDate.of(2027, 5, 10), LocalTime.of(9, 0), LocalTime.of(11, 0)
        ));
        dao.save(new Prenotazione(
                aulaF1, docenteRossi, TipoAttivita.CONVEGNO, "Convegno AI",
                "PREN_2", LocalDate.of(2027, 5, 11), LocalTime.of(15, 0), LocalTime.of(17, 0)
        ));
        List<Prenotazione> risultato = dao.findAll();
        assertEquals(2, risultato.size());
        assertEquals("PREN_1", risultato.get(0).getId());
        assertEquals("PREN_2", risultato.get(1).getId());
// 3. Boundary: riga con numero di colonne errato (!= 19)
        Path fileColonneErrate = tempDir.resolve("prenotazioni_colonne_errate.csv");
        Files.write(fileColonneErrate, Arrays.asList(
                CSV_HEADER,
                "PREN_1;F1-01;Aula F1;Fisciano"
        ), StandardCharsets.UTF_8);
        PrenotazioneCsvDao daoColonneErrate = new PrenotazioneCsvDao(fileColonneErrate.toString());
        assertThrows(PersistenceException.class, daoColonneErrate::findAll);
// Boundary: virgolette non chiuse
        Path fileVirgolette = tempDir.resolve("prenotazioni_virgolette.csv");
        Files.write(fileVirgolette, Arrays.asList(
                CSV_HEADER,
                "PREN_1;F1-01;Aula F1;Fisciano;Edificio F;Piano Terra;120;true;m.rossi@unisa.it;"
                 + "Mario;Rossi;DI;LEZIONE;\"Corso;2027 - 05 - 10;09:00;11:00;false;"
                ),StandardCharsets.UTF_8
        );
PrenotazioneCsvDao daoVirgolette = new PrenotazioneCsvDao(fileVirgolette.toString());
        assertThrows(PersistenceException.class, daoVirgolette::findAll);
// Boundary: TipoAttivita sconosciuta
        Path fileTipoErrato = tempDir.resolve("prenotazioni_tipo_errato.csv");
        Files.write(fileTipoErrato, Arrays.asList(
                CSV_HEADER,
                "PREN_1;F1-01;Aula F1;Fisciano;Edificio F;Piano Terra;120;true;m.rossi@unisa.it;Mario;Rossi;DI;FESTA;Corso;2027-05-10;09:00;11:00;false;"
        ), StandardCharsets.UTF_8);
        PrenotazioneCsvDao daoTipoErrato = new PrenotazioneCsvDao(fileTipoErrato.toString());
        assertThrows(PersistenceException.class, daoTipoErrato::findAll);
// Boundary: data non valida
        Path fileDataErrata = tempDir.resolve("prenotazioni_data_errata.csv");
        Files.write(fileDataErrata, Arrays.asList(
                CSV_HEADER,
                "PREN_1;F1-01;Aula F1;Fisciano;Edificio F;Piano Terra;120;true;m.rossi@unisa.it;Mario;Rossi;DI;LEZIONE;Corso;10-05-2027;09:00;11:00;false;"
        ), StandardCharsets.UTF_8);
        PrenotazioneCsvDao daoDataErrata = new PrenotazioneCsvDao(fileDataErrata.toString());
        assertThrows(PersistenceException.class, daoDataErrata::findAll);
    }
}
