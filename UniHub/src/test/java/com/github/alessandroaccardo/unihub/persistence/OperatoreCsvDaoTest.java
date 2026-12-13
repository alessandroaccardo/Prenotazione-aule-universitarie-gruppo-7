/**
 * @file OperatoreCsvDaoTest.java
 *
 * @brief Suite di unit test Black-Box per il DAO in sola lettura OperatoreCsvDao.
 *
 * @details Verifica il comportamento pubblico di OperatoreCsvDao
 * gestendo in sicurezza il backup e il ripristino di "operatore.csv" tra un test e l'altro:
 * - findById(String): ricerca con trim su username valido, verifica case-sensitivity,
 *   Optional.empty() su username inesistente e ritorno immediato Optional.empty() su
 *   input null o composto da soli spazi (anche a file assente).
 * - findAll(): lettura corretta con intestazione CSV e righe vuote ignorate; lancio di
 *   PersistenceException su file mancante, file vuoto/solo header, riga con colonne != 2
 *   e credenziali vuote/corrotte.
 * - save(Operatore), update(Operatore), delete(String): verifica che le operazioni di
 *   scrittura siano disabilitate e sollevino UnsupportedOperationException.
 *
 * @see com.github.alessandroaccardo.unihub.persistence.OperatoreCsvDao
 * @see com.github.alessandroaccardo.unihub.model.Operatore
 * 
 * @author Francesca Catena
 */
package com.github.alessandroaccardo.unihub.persistence;

import com.github.alessandroaccardo.unihub.exception.PersistenceException;
import com.github.alessandroaccardo.unihub.model.Operatore;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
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
 * @class OperatoreCsvDaoTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box) per OperatoreCsvDao.
 */
public class OperatoreCsvDaoTest {

    private static final Path OPERATORE_PATH = Paths.get("operatore.csv");
    private static final String HASH_ESEMPIO = "ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f";

    private boolean esistevaOriginale;
    private byte[] contenutoOriginale;
    private OperatoreCsvDao instance;

    public OperatoreCsvDaoTest() {
    }

    @BeforeAll
    public static void setUpClass() {
    }

    @AfterAll
    public static void tearDownClass() {
    }

    /**
     * @brief Esegue il backup dell'eventuale "operatore.csv" reale e predispone un file di test valido.
     */
    @BeforeEach
    public void setUp() throws IOException {
        esistevaOriginale = Files.exists(OPERATORE_PATH);
        if (esistevaOriginale) {
            contenutoOriginale = Files.readAllBytes(OPERATORE_PATH);
        } else {
            contenutoOriginale = null;
        }
        Files.write(OPERATORE_PATH, Arrays.asList(
                "username;passwordHash",
                "segreteria;" + HASH_ESEMPIO
        ), StandardCharsets.UTF_8);
        instance = new OperatoreCsvDao();
    }

    /**
     * @brief Ripristina lo stato iniziale di "operatore.csv" sul file system.
     */
    @AfterEach
    public void tearDown() throws IOException {
        instance = null;
        if (esistevaOriginale) {
            Files.write(OPERATORE_PATH, contenutoOriginale);
        } else {
            Files.deleteIfExists(OPERATORE_PATH);
        }
    }

    /**
     * @brief Verifica findById() su username valido, trim, case-sensitivity e input assenti/nulli.
     *
     * @details
     * - Tecniche: Equivalence Testing (username registrato vs username inesistente vs null/vuoto)
     *   + Boundary Testing (spazi esterni, maiuscole differenti, assenza file con input vuoto).
     * - Partizioni/Confini:
     *   1) " segreteria " -> Optional presente con username "segreteria" e passwordHash atteso.
     *   2) "SEGRETERIA" (maiuscolo) e "altro_utente" -> Optional.empty().
     *   3) null, "" e "   " -> Optional.empty() anche dopo aver eliminato operatore.csv.
     * - Oracolo: Optional presente/vuoto coerente con le credenziali su file.
     */
    @Test
    public void testFindById() throws IOException {
        // 1. Classe valida + Boundary trim
        Optional<Operatore> trovato = instance.findById(" segreteria ");
        assertTrue(trovato.isPresent());
        assertEquals("segreteria", trovato.get().getUsername());
        assertEquals(HASH_ESEMPIO, trovato.get().getPasswordHash());

        // 2. Boundary: match case-sensitive e username non presente
        assertFalse(instance.findById("SEGRETERIA").isPresent());
        assertFalse(instance.findById("altro_utente").isPresent());

        // 3. Boundary: input nullo o vuoto non accede al file
        Files.deleteIfExists(OPERATORE_PATH);
        assertFalse(instance.findById(null).isPresent());
        assertFalse(instance.findById("").isPresent());
        assertFalse(instance.findById("   ").isPresent());
    }

    /**
     * @brief Verifica findAll() su file valido e sulle condizioni d'errore di lettura/parsing.
     *
     * @details
     * - Tecniche: Equivalence Testing (file valido con header e righe vuote vs file mancante/corrotto)
     *   + Boundary Testing (solo intestazione, colonne != 2, campi vuoti).
     * - Partizioni/Confini:
     *   1) File valido (anche con riga vuota intermedia) -> lista di 1 Operatore.
     *   2) File con sola intestazione -> PersistenceException.
     *   3) File con riga a 1 colonna -> PersistenceException.
     *   4) File con username vuoto -> PersistenceException.
     *   5) File assente su disco -> PersistenceException.
     * - Oracolo: Lista popolata correttamente nel caso valido; PersistenceException negli altri.
     */
    @Test
    public void testFindAll() throws IOException {
        // 1. File valido con riga vuota ignorata
        Files.write(OPERATORE_PATH, Arrays.asList(
                "username;passwordHash",
                "",
                "segreteria;" + HASH_ESEMPIO
        ), StandardCharsets.UTF_8);
        List<Operatore> result = instance.findAll();
        assertEquals(1, result.size());
        assertEquals("segreteria", result.get(0).getUsername());
        assertEquals(HASH_ESEMPIO, result.get(0).getPasswordHash());

        // 2. Boundary: file con sola intestazione (nessuna credenziale)
        Files.write(OPERATORE_PATH, Collections.singletonList("username;passwordHash"), StandardCharsets.UTF_8);
        assertThrows(PersistenceException.class, () -> instance.findAll());

        // 3. Boundary: formato colonna errato
        Files.write(OPERATORE_PATH, Arrays.asList("username;passwordHash", "solo_username"), StandardCharsets.UTF_8);
        assertThrows(PersistenceException.class, () -> instance.findAll());

        // 4. Boundary: dati corrotti (username vuoto)
        Files.write(OPERATORE_PATH, Arrays.asList("username;passwordHash", "   ;" + HASH_ESEMPIO), StandardCharsets.UTF_8);
        assertThrows(PersistenceException.class, () -> instance.findAll());

        // 5. Boundary: file non esistente
        Files.deleteIfExists(OPERATORE_PATH);
        assertThrows(PersistenceException.class, () -> instance.findAll());
    }

    /**
     * @brief Verifica che save() sia disabilitato e sollevi UnsupportedOperationException.
     */
    @Test
    public void testSave() {
        Operatore op = new Operatore("segreteria", HASH_ESEMPIO);
        assertThrows(UnsupportedOperationException.class, () -> instance.save(op));
        assertThrows(UnsupportedOperationException.class, () -> instance.save(null));
    }

    /**
     * @brief Verifica che update() sia disabilitato e sollevi UnsupportedOperationException.
     */
    @Test
    public void testUpdate() {
        Operatore op = new Operatore("segreteria", HASH_ESEMPIO);
        assertThrows(UnsupportedOperationException.class, () -> instance.update(op));
        assertThrows(UnsupportedOperationException.class, () -> instance.update(null));
    }

    /**
     * @brief Verifica che delete() sia disabilitato e sollevi UnsupportedOperationException.
     */
    @Test
    public void testDelete() {
        assertThrows(UnsupportedOperationException.class, () -> instance.delete("segreteria"));
        assertThrows(UnsupportedOperationException.class, () -> instance.delete(null));
    }
}
