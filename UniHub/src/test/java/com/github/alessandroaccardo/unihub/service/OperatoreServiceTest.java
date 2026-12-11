/**
 * @file OperatoreServiceTest.java
 *
 * @brief Suite di unit test Black-Box per il servizio Singleton OperatoreService.
 *
 * @details Verifica il comportamento pubblico di OperatoreService esclusivamente tramite tecniche
 * di Black-Box Testing (Equivalence Testing e Boundary Testing) basate sulla specifica,
 * isolando il servizio tramite stub in memoria dell'interfaccia Dao:
 * - getInstance(): unicità e non nullità dell'istanza Singleton.
 * - init(Dao): inizializzazione valida vs riferimento DAO nullo (DatiNonValidiException).
 * - login(String, String): credenziali valide (anche con spazi ai margini dello username),
 *   username/password nulli o vuoti, username inesistente, case mismatch e password errata
 *   (CredenzialiNonValideException).
 * - logout(): chiusura sessione attiva e idempotenza quando nessuna sessione è aperta.
 * - isAutenticato() e getOperatoreAutenticato(): stato non autenticato vs autenticato.
 * - verificaAutenticazione(): passaggio silenzioso se autenticato vs OperatoreNonAutenticatoException.
 * - hashPassword(String): determinismo, formato esadecimale SHA-256 a 64 caratteri, stringa vuota
 *   e rifiuto di input null (DatiNonValidiException).
 *
 * @see com.github.alessandroaccardo.unihub.service.OperatoreService
 * @see com.github.alessandroaccardo.unihub.model.Operatore
 * @see com.github.alessandroaccardo.unihub.persistence.Dao
 * 
 * @author Francesco D'Amora
 */
package com.github.alessandroaccardo.unihub.service;

import com.github.alessandroaccardo.unihub.exception.CredenzialiNonValideException;
import com.github.alessandroaccardo.unihub.exception.DatiNonValidiException;
import com.github.alessandroaccardo.unihub.exception.OperatoreNonAutenticatoException;
import com.github.alessandroaccardo.unihub.model.Operatore;
import com.github.alessandroaccardo.unihub.persistence.Dao;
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
 * @class OperatoreServiceTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box con Test Stub) per OperatoreService.
 */
public class OperatoreServiceTest {

    private static final String USERNAME_VALIDO = "segreteria";
    private static final String PASSWORD_VALIDA = "password123";

    private OperatoreService operatoreService;
    private Operatore operatoreAtteso;
    private InMemoryOperatoreDao operatoreDaoStub;

    public OperatoreServiceTest() {
    }

    @BeforeAll
    public static void setUpClass() {
    }

    @AfterAll
    public static void tearDownClass() {
    }

    /**
     * @brief Inizializza lo stub DAO in memoria, configura il Singleton e azzera la sessione prima di ogni test.
     */
    @BeforeEach
    public void setUp() {
        operatoreService = OperatoreService.getInstance();
        String hashValido = operatoreService.hashPassword(PASSWORD_VALIDA);
        operatoreAtteso = new Operatore(USERNAME_VALIDO, hashValido);
        operatoreDaoStub = new InMemoryOperatoreDao(operatoreAtteso);
        operatoreService.init(operatoreDaoStub);
        operatoreService.logout();
    }

    /**
     * @brief Ripristina lo stato non autenticato al termine di ogni caso di test.
     */
    @AfterEach
    public void tearDown() {
        if (operatoreService != null) {
            operatoreService.logout();
        }
        operatoreDaoStub = null;
        operatoreAtteso = null;
        operatoreService = null;
    }

    /**
     * @brief Verifica il metodo getInstance() per il contratto del pattern Singleton.
     *
     * @details
     * - Tecnica: Equivalence Testing (richiesta dell'istanza globale).
     * - Partizione: Chiamate ripetute a OperatoreService.getInstance().
     * - Oracolo: Restituisce un'istanza non nulla e sempre identica per riferimento (assertSame).
     */
    @Test
    public void testGetInstance() {
        // Act
        OperatoreService primaIstanza = OperatoreService.getInstance();
        OperatoreService secondaIstanza = OperatoreService.getInstance();

        // Assert
        assertNotNull(primaIstanza);
        assertSame(primaIstanza, secondaIstanza);
    }

    /**
     * @brief Verifica il metodo init() su DAO valido e riferimento nullo.
     *
     * @details
     * - Tecniche: Equivalence Testing (DAO valido vs non valido) + Boundary Testing (null).
     * - Partizioni/Confini: Stub DAO valido (operatoreDaoStub) e riferimento null.
     * - Oracolo: Con DAO valido l'inizializzazione riesce e permette il login;
     *   con null viene lanciata DatiNonValidiException.
     */
    @Test
    public void testInit() {
        // Act & Assert (classe valida)
        assertDoesNotThrow(() -> operatoreService.init(operatoreDaoStub));
        assertEquals(operatoreAtteso, operatoreService.login(USERNAME_VALIDO, PASSWORD_VALIDA));

        // Act & Assert (boundary: DAO nullo)
        assertThrows(DatiNonValidiException.class, () -> operatoreService.init(null));
    }

    /**
     * @brief Verifica il metodo login() su credenziali valide, normalizzazione username e casi non validi.
     *
     * @details
     * - Tecniche: Equivalence Testing (credenziali corrette vs errate vs incomplete)
     *   + Boundary Testing (spazi ai margini dello username, case mismatch sullo username,
     *   null, stringhe vuote, soli spazi).
     * - Partizioni/Confini:
     *   1) Credenziali valide ("segreteria", "password123") e con spazi esterni ("  segreteria  ").
     *   2) Username inesistente ("altroUtente") o con case diverso ("Segreteria").
     *   3) Password errata ("passwordErrata") o di soli spazi ("   ").
     *   4) Username/password null o vuoti ("").
     * - Oracolo: Restituisce operatoreAtteso e attiva la sessione nei casi validi;
     *   lancia CredenzialiNonValideException e mantiene la sessione chiusa nei casi non validi.
     */
    @Test
    public void testLogin() {
        // 1. Classe valida: credenziali esatte
        Operatore loggato = operatoreService.login(USERNAME_VALIDO, PASSWORD_VALIDA);
        assertEquals(operatoreAtteso, loggato);
        assertTrue(operatoreService.isAutenticato());

        // Boundary: trim degli spazi ai margini dello username
        operatoreService.logout();
        Operatore loggatoConSpazi = operatoreService.login("  " + USERNAME_VALIDO + "  ", PASSWORD_VALIDA);
        assertEquals(operatoreAtteso, loggatoConSpazi);
        assertTrue(operatoreService.isAutenticato());

        // 2 e 3. Classi non valide: username inesistente, case diverso, password errata/spazi
        operatoreService.logout();
        assertThrows(CredenzialiNonValideException.class, () -> operatoreService.login("altroUtente", PASSWORD_VALIDA));
        assertThrows(CredenzialiNonValideException.class, () -> operatoreService.login("Segreteria", PASSWORD_VALIDA));
        assertThrows(CredenzialiNonValideException.class, () -> operatoreService.login(USERNAME_VALIDO, "passwordErrata"));
        assertThrows(CredenzialiNonValideException.class, () -> operatoreService.login(USERNAME_VALIDO, "   "));

        // 4. Boundary: parametri nulli o vuoti
        assertThrows(CredenzialiNonValideException.class, () -> operatoreService.login(null, PASSWORD_VALIDA));
        assertThrows(CredenzialiNonValideException.class, () -> operatoreService.login("", PASSWORD_VALIDA));
        assertThrows(CredenzialiNonValideException.class, () -> operatoreService.login("   ", PASSWORD_VALIDA));
        assertThrows(CredenzialiNonValideException.class, () -> operatoreService.login(USERNAME_VALIDO, null));
        assertThrows(CredenzialiNonValideException.class, () -> operatoreService.login(USERNAME_VALIDO, ""));

        assertFalse(operatoreService.isAutenticato());
    }

    /**
     * @brief Verifica il metodo logout() su sessione attiva e la sua idempotenza su sessione già chiusa.
     *
     * @details
     * - Tecniche: Equivalence Testing (chiusura sessione attiva) + Boundary Testing (logout ripetuto senza sessione).
     * - Partizioni/Confini: Sessione aperta dopo login valido; invocazione successiva a sessione già nulla.
     * - Oracolo: Azzera lo stato di autenticazione (isAutenticato() == false, getOperatoreAutenticato() == null)
     *   e non solleva eccezioni se invocato nuovamente.
     */
    @Test
    public void testLogout() {
        // Arrange (attiva sessione)
        operatoreService.login(USERNAME_VALIDO, PASSWORD_VALIDA);
        assertTrue(operatoreService.isAutenticato());

        // Act (chiusura sessione)
        operatoreService.logout();

        // Assert
        assertFalse(operatoreService.isAutenticato());
        assertNull(operatoreService.getOperatoreAutenticato());

        // Boundary: logout ripetuto a sessione già chiusa
        assertDoesNotThrow(() -> operatoreService.logout());
        assertFalse(operatoreService.isAutenticato());
    }

    /**
     * @brief Verifica il metodo isAutenticato() prima del login, durante la sessione e dopo il logout.
     *
     * @details
     * - Tecnica: Equivalence Testing (stato non autenticato vs stato autenticato).
     * - Partizioni: Sessione assente, sessione attiva dopo login, sessione terminata dopo logout.
     * - Oracolo: Restituisce false in assenza di sessione e dopo logout; true a sessione attiva.
     */
    @Test
    public void testIsAutenticato() {
        assertFalse(operatoreService.isAutenticato());

        operatoreService.login(USERNAME_VALIDO, PASSWORD_VALIDA);
        assertTrue(operatoreService.isAutenticato());

        operatoreService.logout();
        assertFalse(operatoreService.isAutenticato());
    }

    /**
     * @brief Verifica il metodo getOperatoreAutenticato() in assenza e in presenza di sessione attiva.
     *
     * @details
     * - Tecnica: Equivalence Testing (nessun operatore loggato vs operatore autenticato).
     * - Partizioni: Prima del login; dopo login valido; dopo logout.
     * - Oracolo: Restituisce null quando non autenticato; restituisce operatoreAtteso quando autenticato.
     */
    @Test
    public void testGetOperatoreAutenticato() {
        assertNull(operatoreService.getOperatoreAutenticato());

        operatoreService.login(USERNAME_VALIDO, PASSWORD_VALIDA);
        assertEquals(operatoreAtteso, operatoreService.getOperatoreAutenticato());

        operatoreService.logout();
        assertNull(operatoreService.getOperatoreAutenticato());
    }

    /**
     * @brief Verifica il metodo verificaAutenticazione() a sessione attiva e a sessione chiusa.
     *
     * @details
     * - Tecnica: Equivalence Testing (accesso consentito vs accesso negato).
     * - Partizioni: Sessione assente; sessione attiva dopo login; sessione chiusa dopo logout.
     * - Oracolo: Lancia OperatoreNonAutenticatoException quando non autenticato; completa senza eccezioni
     *   quando autenticato.
     */
    @Test
    public void testVerificaAutenticazione() {
        assertThrows(OperatoreNonAutenticatoException.class, () -> operatoreService.verificaAutenticazione());

        operatoreService.login(USERNAME_VALIDO, PASSWORD_VALIDA);
        assertDoesNotThrow(() -> operatoreService.verificaAutenticazione());

        operatoreService.logout();
        assertThrows(OperatoreNonAutenticatoException.class, () -> operatoreService.verificaAutenticazione());
    }

    /**
     * @brief Verifica il metodo hashPassword() su stringa valida, determinismo, stringa vuota e null.
     *
     * @details
     * - Tecniche: Equivalence Testing (stringa valida vs null) + Boundary Testing (stringa vuota "",
     *   sensibilità al case/spazi, determinismo del digest).
     * - Partizioni/Confini: "password123", "Password123", "", null.
     * - Oracolo: Restituisce un digest esadecimale a 64 caratteri deterministico per input non nulli
     *   (inclusa la stringa vuota), distinto per input diversi; lancia DatiNonValidiException per null.
     */
    @Test
    public void testHashPassword() {
        // Classe valida + determinismo
        String hash1 = operatoreService.hashPassword(PASSWORD_VALIDA);
        String hash2 = operatoreService.hashPassword(PASSWORD_VALIDA);
        assertNotNull(hash1);
        assertEquals(64, hash1.length());
        assertTrue(hash1.matches("^[0-9a-f]{64}$"));
        assertEquals(hash1, hash2);

        // Sensibilità a variazioni di input
        String hashCaseDiverso = operatoreService.hashPassword("Password123");
        assertNotEquals(hash1, hashCaseDiverso);

        // Boundary: stringa vuota ammessa
        String hashVuota = operatoreService.hashPassword("");
        assertNotNull(hashVuota);
        assertEquals(64, hashVuota.length());
        assertTrue(hashVuota.matches("^[0-9a-f]{64}$"));

        // Boundary: riferimento null
        assertThrows(DatiNonValidiException.class, () -> operatoreService.hashPassword(null));
    }

    /* -------------------- TEST STUB IN MEMORIA -------------------- */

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