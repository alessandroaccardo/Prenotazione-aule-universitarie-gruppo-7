/**
 * @file LoginControllerTest.java
 *
 * @brief Suite di unit test Black-Box per il controller JavaFX LoginController.
 *
 * @details Verifica il comportamento pubblico di LoginController
 * caricando il layout Login.fxml tramite FXMLLoader (senza aprire alcuno Stage visibile)
 * e isolando OperatoreService tramite uno stub in memoria dell'interfaccia Dao:
 * - setOperatoreService(OperatoreService): iniezione di un servizio valido (verificata
 *   anche attraverso il tentativo di accesso fallito con visualizzazione di "Credenziali errate"
 *   su errorLabel e svuotamento di passwordField) e accettazione del riferimento null.
 * - setMainApp(UniHubApp): iniezione di un riferimento valido a UniHubApp e di null senza errori.
 * - initialize(URL, ResourceBundle): stato iniziale di errorLabel (vuota, non visibile,
 *   non gestita dal layout), binding di abilitazione/disabilitazione di loginButton sui campi
 *   usernameField/passwordField (incluso trim su username e spazi) e pulizia automatica
 *   dell'errore alla modifica del testo; verifica anche su istanza non iniettata (NullPointerException).
 *
 * @see com.github.alessandroaccardo.unihub.controller.LoginController
 * @see com.github.alessandroaccardo.unihub.service.OperatoreService
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.controller;

import com.github.alessandroaccardo.unihub.UniHubApp;
import com.github.alessandroaccardo.unihub.model.Operatore;
import com.github.alessandroaccardo.unihub.persistence.Dao;
import com.github.alessandroaccardo.unihub.service.OperatoreService;
import java.awt.GraphicsEnvironment;
import java.net.URL;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @class LoginControllerTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box) per LoginController.
 */
public class LoginControllerTest {

    private static final String FXML_PATH = "/com/github/alessandroaccardo/unihub/view/Login.fxml";
    private static boolean toolkitInizializzato = false;

    private OperatoreService operatoreService;
    private LoginController controller;
    private Map<String, Object> fxmlNamespace;

    public LoginControllerTest() {
    }

    /**
     * @brief Inizializza il JavaFX Toolkit tramite JFXPanel.
     */
    @BeforeAll
    public static void setUpClass() {
        if (!GraphicsEnvironment.isHeadless()) {
            try {
                final CountDownLatch latch = new CountDownLatch(1);
                SwingUtilities.invokeLater(() -> {
                    new JFXPanel();
                    Platform.setImplicitExit(false);
                    toolkitInizializzato = true;
                    latch.countDown();
                });
                latch.await(5, TimeUnit.SECONDS);
            } catch (Exception e) {
                toolkitInizializzato = false;
            }
        }
    }

    @AfterAll
    public static void tearDownClass() {
    }

    /**
     * @brief Carica Login.fxml (senza aprire Stage) e prepara OperatoreService con stub in memoria.
     */
    @BeforeEach
    public void setUp() throws Exception {
        operatoreService = OperatoreService.getInstance();
        operatoreService.logout();
        String hash = operatoreService.hashPassword("password123");
        operatoreService.init(new InMemoryOperatoreDao(new Operatore("segreteria", hash)));

        if (toolkitInizializzato) {
            runOnFxThreadAndWait(() -> {
                URL fxmlUrl = getClass().getResource(FXML_PATH);
                assertNotNull(fxmlUrl, "Risorsa FXML non trovata: " + FXML_PATH);
                FXMLLoader loader = new FXMLLoader(fxmlUrl);
                loader.load();
                controller = loader.getController();
                fxmlNamespace = loader.getNamespace();
            });
        }
    }

    @AfterEach
    public void tearDown() {
        if (operatoreService != null) {
            operatoreService.logout();
        }
        fxmlNamespace = null;
        controller = null;
        operatoreService = null;
    }

    /**
     * @brief Verifica setOperatoreService() con servizio valido (e reazione a credenziali errate) e con null.
     *
     * @details
     * - Tecniche: Equivalence Testing (servizio valido vs null) + Boundary Testing
     *   (verifica delega a OperatoreService tramite credenziali errate senza aprire Alert bloccanti).
     * - Partizioni/Confini:
     *   1) setOperatoreService(operatoreService) seguito da compilazione di username/password errate
     *      e pressione di loginButton -> mostra "Credenziali errate" su errorLabel e svuota passwordField.
     *   2) setOperatoreService(null) -> accettato dal setter senza lanciare eccezioni.
     * - Oracolo: Il servizio iniettato viene usato per l'autenticazione fallita producendo l'errore inline;
     *   l'iniezione di null non solleva eccezioni.
     */
    @Test
    public void testSetOperatoreService() throws Exception {
        Assumptions.assumeTrue(toolkitInizializzato, "Toolkit JavaFX non disponibile in ambiente headless.");

        runOnFxThreadAndWait(() -> {
            TextField usernameField = (TextField) fxmlNamespace.get("usernameField");
            PasswordField passwordField = (PasswordField) fxmlNamespace.get("passwordField");
            Label errorLabel = (Label) fxmlNamespace.get("errorLabel");
            Button loginButton = (Button) fxmlNamespace.get("loginButton");

            // 1. Classe valida: iniezione servizio e verifica delega su credenziali errate
            assertDoesNotThrow(() -> controller.setOperatoreService(operatoreService));
            usernameField.setText("segreteria");
            passwordField.setText("passwordSbagliata");
            assertFalse(loginButton.isDisabled());

            loginButton.fire();

            assertTrue(errorLabel.isVisible());
            assertTrue(errorLabel.isManaged());
            assertEquals("Credenziali errate", errorLabel.getText());
            assertEquals("", passwordField.getText());

            // 2. Boundary: passaggio di riferimento null al setter
            assertDoesNotThrow(() -> controller.setOperatoreService(null));
        });
    }

    /**
     * @brief Verifica setMainApp() con istanza valida di UniHubApp e con riferimento null.
     *
     * @details
     * - Tecniche: Equivalence Testing (istanza valida vs null).
     * - Partizioni/Confini: setMainApp(new UniHubApp()) e setMainApp(null).
     * - Oracolo: Entrambe le invocazioni completano senza lanciare eccezioni.
     */
    @Test
    public void testSetMainApp() throws Exception {
        Assumptions.assumeTrue(toolkitInizializzato, "Toolkit JavaFX non disponibile in ambiente headless.");

        runOnFxThreadAndWait(() -> {
            UniHubApp mainApp = new UniHubApp();
            assertDoesNotThrow(() -> controller.setMainApp(mainApp));
            assertDoesNotThrow(() -> controller.setMainApp(null));
        });
    }

    /**
     * @brief Verifica initialize() su stato iniziale, binding di loginButton, pulizia errori e controller non iniettato.
     *
     * @details
     * - Tecniche: Equivalence Testing (campi compilati vs vuoti) + Boundary Testing
     *   (username di soli spazi, sola password compilata, svuotamento campi, modifica testo dopo errore,
     *   chiamata diretta su new LoginController() senza injection FXML).
     * - Partizioni/Confini:
     *   1) Stato iniziale post-load: errorLabel vuota, invisible e unmanaged; loginButton disabilitato.
     *   2) Username di soli spazi ("   ") con password valorizzata -> loginButton resta disabilitato.
     *   3) Username valido ("  segreteria  ") e password valorizzata -> loginButton abilitato.
     *   4) Dopo errore visibile ("Credenziali errate"), la modifica di usernameField nasconde errorLabel.
     *   5) Re-invocazione esplicita di controller.initialize(null, null) -> nessuna eccezione e stato pulito.
     *   6) Invocazione su new LoginController().initialize(null, null) -> NullPointerException.
     * - Oracolo: Tutti i controlli rispettano i vincoli di abilitazione e visibilità previsti.
     */
    @Test
    public void testInitialize() throws Exception {
        Assumptions.assumeTrue(toolkitInizializzato, "Toolkit JavaFX non disponibile in ambiente headless.");

        runOnFxThreadAndWait(() -> {
            TextField usernameField = (TextField) fxmlNamespace.get("usernameField");
            PasswordField passwordField = (PasswordField) fxmlNamespace.get("passwordField");
            Label errorLabel = (Label) fxmlNamespace.get("errorLabel");
            Button loginButton = (Button) fxmlNamespace.get("loginButton");

            // 1. Stato iniziale dopo il caricamento FXML
            assertEquals("", errorLabel.getText());
            assertFalse(errorLabel.isVisible());
            assertFalse(errorLabel.isManaged());
            assertTrue(loginButton.isDisabled());

            // 2. Boundary: username di soli spazi + password compilata -> ancora disabilitato
            usernameField.setText("   ");
            passwordField.setText("pwd");
            assertTrue(loginButton.isDisabled());

            // 3. Classe valida: username con testo + password -> pulsante abilitato
            usernameField.setText("  segreteria  ");
            assertFalse(loginButton.isDisabled());

            // Svuotamento password -> di nuovo disabilitato
            passwordField.setText("");
            assertTrue(loginButton.isDisabled());

            // 4. Verifica listener di pulizia errore dopo un tentativo fallito
            controller.setOperatoreService(operatoreService);
            passwordField.setText("errata");
            loginButton.fire();
            assertTrue(errorLabel.isVisible());

            usernameField.setText("altro");
            assertFalse(errorLabel.isVisible());
            assertFalse(errorLabel.isManaged());
            assertEquals("", errorLabel.getText());

            // 5. Re-invocazione diretta su controller iniettato da FXML
            assertDoesNotThrow(() -> controller.initialize(null, null));
            assertFalse(errorLabel.isVisible());

            // 6. Boundary: istanza priva di injection FXML
            LoginController nonIniettato = new LoginController();
            assertThrows(NullPointerException.class, () -> nonIniettato.initialize(null, null));
        });
    }

    /* -------------------- HELPER SINCRONIZZAZIONE FX THREAD -------------------- */

    @FunctionalInterface
    private interface FxAction {
        void run() throws Exception;
    }

    private void runOnFxThreadAndWait(FxAction action) throws Exception {
        if (Platform.isFxApplicationThread()) {
            action.run();
            return;
        }
        final CountDownLatch latch = new CountDownLatch(1);
        final AtomicReference<Throwable> thrown = new AtomicReference<>();
        Platform.runLater(() -> {
            try {
                action.run();
            } catch (Throwable t) {
                thrown.set(t);
            } finally {
                latch.countDown();
            }
        });
        assertTrue(latch.await(10, TimeUnit.SECONDS), "Timeout nell'esecuzione sul JavaFX Application Thread.");
        if (thrown.get() != null) {
            Throwable t = thrown.get();
            if (t instanceof AssertionError) {
                throw (AssertionError) t;
            }
            if (t instanceof Exception) {
                throw (Exception) t;
            }
            throw new RuntimeException(t);
        }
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