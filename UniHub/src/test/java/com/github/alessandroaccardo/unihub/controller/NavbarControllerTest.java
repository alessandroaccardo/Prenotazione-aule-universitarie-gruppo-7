/**
 * @file NavbarControllerTest.java
 *
 * @brief Suite di unit test Black-Box per il controller JavaFX NavbarController.
 *
 * @details Verifica il comportamento pubblico di NavbarController
 * caricando il layout Navbar.fxml tramite FXMLLoader (senza aprire alcuno Stage visibile)
 * e isolando tutti i servizi applicativi tramite stub in memoria dell'interfaccia Dao:
 * - setMainApp(UniHubApp): iniezione di un'istanza valida di UniHubApp e di null senza errori.
 * - initServices(...): iniezione dei 5 servizi condivisi, caricamento automatico della vista
 *   predefinita (Docente.fxml) in contentArea, evidenziazione di docentiButton e verifica
 *   su controller privo di injection FXML (NullPointerException su contentArea).
 * - getStrutturaService(): restituzione di null prima dell'iniezione e dell'istanza attesa
 *   dopo initServices(...).
 * - initialize(URL, ResourceBundle): impostazione dello stato attivo su docentiButton e inattivo
 *   su auleButton e prenotazioniButton, oltre alla sicurezza contro campi nulli su istanza non iniettata.
 * - loadView(String): caricamento delle tre viste principali (Docente.fxml, Aula.fxml, Prenotazione.fxml)
 *   con aggiornamento di contentArea e degli stili dei pulsanti di navigazione, più boundary null.
 * - setView(Parent): sostituzione del contenuto di contentArea con un nodo valido e gestione sicura
 *   di view == null o di contentArea == null.
 *
 * @see com.github.alessandroaccardo.unihub.controller.NavbarController
 * @see com.github.alessandroaccardo.unihub.service.StrutturaService
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.controller;

import com.github.alessandroaccardo.unihub.UniHubApp;
import com.github.alessandroaccardo.unihub.exception.EntitaNonTrovataException;
import com.github.alessandroaccardo.unihub.model.Aula;
import com.github.alessandroaccardo.unihub.model.Campus;
import com.github.alessandroaccardo.unihub.model.Docente;
import com.github.alessandroaccardo.unihub.model.Operatore;
import com.github.alessandroaccardo.unihub.model.Prenotazione;
import com.github.alessandroaccardo.unihub.persistence.Dao;
import com.github.alessandroaccardo.unihub.service.AulaService;
import com.github.alessandroaccardo.unihub.service.DocenteService;
import com.github.alessandroaccardo.unihub.service.OperatoreService;
import com.github.alessandroaccardo.unihub.service.PrenotazioneService;
import com.github.alessandroaccardo.unihub.service.StrutturaService;
import java.awt.GraphicsEnvironment;
import java.net.URL;
import java.util.ArrayList;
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
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @class NavbarControllerTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box) per NavbarController.
 */
public class NavbarControllerTest {

    private static final String NAVBAR_FXML = "/com/github/alessandroaccardo/unihub/view/Navbar.fxml";
    private static final String DOCENTE_FXML = "/com/github/alessandroaccardo/unihub/view/Docente.fxml";
    private static final String AULA_FXML = "/com/github/alessandroaccardo/unihub/view/Aula.fxml";
    private static final String PRENOTAZIONE_FXML = "/com/github/alessandroaccardo/unihub/view/Prenotazione.fxml";

    private static boolean toolkitInizializzato = false;

    private OperatoreService operatoreService;
    private DocenteService docenteService;
    private AulaService aulaService;
    private PrenotazioneService prenotazioneService;
    private StrutturaService strutturaService;

    private NavbarController controller;
    private Map<String, Object> fxmlNamespace;

    public NavbarControllerTest() {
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
     * @brief Prepara i servizi con stub in memoria e carica Navbar.fxml senza aprire alcuno Stage.
     */
    @BeforeEach
    public void setUp() throws Exception {
        operatoreService = OperatoreService.getInstance();
        operatoreService.logout();
        String hash = operatoreService.hashPassword("password123");
        operatoreService.init(new InMemoryOperatoreDao(new Operatore("segreteria", hash)));
        operatoreService.login("segreteria", "password123");

        InMemoryDao<Docente> docenteDao = new InMemoryDao<>();
        InMemoryDao<Aula> aulaDao = new InMemoryDao<>();
        InMemoryDao<Campus> strutturaDao = new InMemoryDao<>();
        InMemoryDao<Prenotazione> prenotazioneDao = new InMemoryDao<>();

        docenteService = new DocenteService(docenteDao, prenotazioneDao);
        aulaService = new AulaService(aulaDao);
        strutturaService = new StrutturaService(strutturaDao, aulaService);
        prenotazioneService = new PrenotazioneService(prenotazioneDao, aulaDao, docenteDao);

        if (toolkitInizializzato) {
            runOnFxThreadAndWait(() -> {
                URL fxmlUrl = getClass().getResource(NAVBAR_FXML);
                assertNotNull(fxmlUrl, "Risorsa FXML non trovata: " + NAVBAR_FXML);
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
        strutturaService = null;
        prenotazioneService = null;
        aulaService = null;
        docenteService = null;
        operatoreService = null;
    }

    /**
     * @brief Verifica setMainApp() con istanza valida di UniHubApp e con riferimento null.
     *
     * @details
     * - Tecnica: Equivalence Testing (istanza valida vs null).
     * - Partizioni/Confini: setMainApp(new UniHubApp()) e setMainApp(null).
     * - Oracolo: Entrambe le invocazioni completano senza lanciare eccezioni.
     */
    @Test
    public void testSetMainApp() throws Exception {
        Assumptions.assumeTrue(toolkitInizializzato, "Toolkit JavaFX non disponibile in ambiente headless.");

        runOnFxThreadAndWait(() -> {
            assertDoesNotThrow(() -> controller.setMainApp(new UniHubApp()));
            assertDoesNotThrow(() -> controller.setMainApp(null));
        });
    }

    /**
     * @brief Verifica initServices() sul caricamento della vista iniziale Docenti e su controller non iniettato.
     *
     * @details
     * - Tecniche: Equivalence Testing (servizi validi su controller FXML) + Boundary Testing
     *   (servizi null su controller FXML; chiamata su new NavbarController() privo di contentArea).
     * - Partizioni/Confini:
     *   1) initServices(...) con tutti i servizi validi -> popola contentArea con la vista Docenti,
     *      imposta lo stile attivo su docentiButton e rende disponibile StrutturaService.
     *   2) initServices(null, null, null, null, null) su controller iniettato -> carica comunque
     *      Docente.fxml senza eccezioni perché DocenteController gestisce servizi nulli in sicurezza.
     *   3) initServices(...) su new NavbarController() non iniettato -> NullPointerException.
     * - Oracolo: contentArea contiene esattamente un nodo figlio, docentiButton risulta attivo
     *   e l'istanza non iniettata solleva NullPointerException.
     */
    @Test
    public void testInitServices() throws Exception {
        Assumptions.assumeTrue(toolkitInizializzato, "Toolkit JavaFX non disponibile in ambiente headless.");

        runOnFxThreadAndWait(() -> {
            StackPane contentArea = (StackPane) fxmlNamespace.get("contentArea");
            Button docentiButton = (Button) fxmlNamespace.get("docentiButton");
            Button auleButton = (Button) fxmlNamespace.get("auleButton");

            assertTrue(contentArea.getChildren().isEmpty());

            // 1. Classe valida: iniezione completa dei servizi
            controller.initServices(operatoreService, docenteService, aulaService, prenotazioneService, strutturaService);
            assertEquals(1, contentArea.getChildren().size());
            assertEquals(strutturaService, controller.getStrutturaService());
            assertTrue(docentiButton.getStyle().contains("#1d4ed8"));
            assertTrue(auleButton.getStyle().contains("transparent"));

            // 2. Boundary: servizi nulli su controller FXML caricato
            assertDoesNotThrow(() -> controller.initServices(null, null, null, null, null));
            assertNull(controller.getStrutturaService());
            assertEquals(1, contentArea.getChildren().size());

            // 3. Boundary: istanza priva di injection FXML (contentArea == null)
            NavbarController nonIniettato = new NavbarController();
            assertThrows(NullPointerException.class,
                    () -> nonIniettato.initServices(operatoreService, docenteService, aulaService, prenotazioneService, strutturaService));
        });
    }

    /**
     * @brief Verifica getStrutturaService() prima e dopo l'iniezione tramite initServices().
     *
     * @details
     * - Tecnica: Equivalence Testing sullo stato del servizio (non inizializzato vs inizializzato).
     * - Partizioni/Confini: Prima di initServices() e dopo initServices(..., strutturaService).
     * - Oracolo: Restituisce null prima dell'inizializzazione e lo stesso riferimento strutturaService dopo.
     */
    @Test
    public void testGetStrutturaService() throws Exception {
        Assumptions.assumeTrue(toolkitInizializzato, "Toolkit JavaFX non disponibile in ambiente headless.");

        runOnFxThreadAndWait(() -> {
            assertNull(controller.getStrutturaService());

            controller.initServices(operatoreService, docenteService, aulaService, prenotazioneService, strutturaService);
            assertSame(strutturaService, controller.getStrutturaService());
        });
    }

    /**
     * @brief Verifica initialize() sugli stili iniziali dei pulsanti e sulla sicurezza su istanza non iniettata.
     *
     * @details
     * - Tecniche: Equivalence Testing (stato iniziale dopo caricamento FXML)
     *   + Boundary Testing (ripristino stato attivo dopo cambio vista, istanza new NavbarController()).
     * - Partizioni/Confini:
     *   1) Stato iniziale post-load: docentiButton attivo (#1d4ed8), auleButton e prenotazioniButton inattivi.
     *   2) Dopo loadView(AULA_FXML), la chiamata diretta a initialize(null, null) ripristina docentiButton attivo.
     *   3) Invocazione su new NavbarController().initialize(null, null) -> nessuna eccezione (null-safe).
     * - Oracolo: Gli stili CSS inline dei pulsanti riflettono la sezione predefinita Docenti senza eccezioni.
     */
    @Test
    public void testInitialize() throws Exception {
        Assumptions.assumeTrue(toolkitInizializzato, "Toolkit JavaFX non disponibile in ambiente headless.");

        runOnFxThreadAndWait(() -> {
            Button docentiButton = (Button) fxmlNamespace.get("docentiButton");
            Button auleButton = (Button) fxmlNamespace.get("auleButton");
            Button prenotazioniButton = (Button) fxmlNamespace.get("prenotazioniButton");

            // 1. Stato iniziale
            assertTrue(docentiButton.getStyle().contains("#1d4ed8"));
            assertTrue(auleButton.getStyle().contains("transparent"));
            assertTrue(prenotazioniButton.getStyle().contains("transparent"));

            // 2. Cambio vista e ripristino stato iniziale tramite initialize()
            controller.initServices(operatoreService, docenteService, aulaService, prenotazioneService, strutturaService);
            controller.loadView(AULA_FXML);
            assertTrue(auleButton.getStyle().contains("#1d4ed8"));

            controller.initialize(null, null);
            assertTrue(docentiButton.getStyle().contains("#1d4ed8"));
            assertTrue(auleButton.getStyle().contains("transparent"));
            assertTrue(prenotazioniButton.getStyle().contains("transparent"));

            // 3. Boundary: istanza non iniettata da FXML
            NavbarController nonIniettato = new NavbarController();
            assertDoesNotThrow(() -> nonIniettato.initialize(null, null));
        });
    }

    /**
     * @brief Verifica loadView() nel cambio tra le tre viste principali e con percorso nullo.
     *
     * @details
     * - Tecniche: Equivalence Testing (caricamento Docente.fxml, Aula.fxml, Prenotazione.fxml)
     *   + Boundary Testing (percorso null -> NullPointerException).
     * - Partizioni/Confini:
     *   1) loadView(DOCENTE_FXML), loadView(AULA_FXML), loadView(PRENOTAZIONE_FXML).
     *   2) loadView(null).
     *   (Nota: percorsi inesistenti o "" aprono un Alert.showAndWait() bloccante e non vengono
     *    invocati nei test automatici per evitare il blocco manuale del runner).
     * - Oracolo: Ogni vista valida sostituisce il contenuto di contentArea con un nuovo nodo radice
     *   e aggiorna correttamente lo stile attivo sul solo pulsante corrispondente; null lancia NullPointerException.
     */
    @Test
    public void testLoadView() throws Exception {
        Assumptions.assumeTrue(toolkitInizializzato, "Toolkit JavaFX non disponibile in ambiente headless.");

        runOnFxThreadAndWait(() -> {
            StackPane contentArea = (StackPane) fxmlNamespace.get("contentArea");
            Button docentiButton = (Button) fxmlNamespace.get("docentiButton");
            Button auleButton = (Button) fxmlNamespace.get("auleButton");
            Button prenotazioniButton = (Button) fxmlNamespace.get("prenotazioniButton");

            controller.initServices(operatoreService, docenteService, aulaService, prenotazioneService, strutturaService);
            Node vistaDocenti = contentArea.getChildren().get(0);

            // Switch su Aula.fxml
            controller.loadView(AULA_FXML);
            assertEquals(1, contentArea.getChildren().size());
            Node vistaAule = contentArea.getChildren().get(0);
            assertNotSame(vistaDocenti, vistaAule);
            assertTrue(auleButton.getStyle().contains("#1d4ed8"));
            assertTrue(docentiButton.getStyle().contains("transparent"));
            assertTrue(prenotazioniButton.getStyle().contains("transparent"));

            // Switch su Prenotazione.fxml
            controller.loadView(PRENOTAZIONE_FXML);
            assertEquals(1, contentArea.getChildren().size());
            Node vistaPrenotazioni = contentArea.getChildren().get(0);
            assertNotSame(vistaAule, vistaPrenotazioni);
            assertTrue(prenotazioniButton.getStyle().contains("#1d4ed8"));
            assertTrue(docentiButton.getStyle().contains("transparent"));
            assertTrue(auleButton.getStyle().contains("transparent"));

            // Ritorno su Docente.fxml
            controller.loadView(DOCENTE_FXML);
            assertEquals(1, contentArea.getChildren().size());
            assertTrue(docentiButton.getStyle().contains("#1d4ed8"));

            // Boundary: percorso null
            assertThrows(NullPointerException.class, () -> controller.loadView(null));
        });
    }

    /**
     * @brief Verifica setView() nella sostituzione della vista centrale e nella gestione di parametri nulli.
     *
     * @details
     * - Tecniche: Equivalence Testing (Parent valido) + Boundary Testing (view null, contentArea null).
     * - Partizioni/Confini:
     *   1) setView(nuovaVista) sostituisce il contenuto precedente in contentArea.
     *   2) setView(null) non altera contentArea e non solleva eccezioni.
     *   3) setView(nuovaVista) su new NavbarController() (contentArea == null) non solleva eccezioni.
     * - Oracolo: contentArea contiene esattamente il nodo passato nei casi validi e rimane inalterata con null.
     */
    @Test
    public void testSetView() throws Exception {
        Assumptions.assumeTrue(toolkitInizializzato, "Toolkit JavaFX non disponibile in ambiente headless.");

        runOnFxThreadAndWait(() -> {
            StackPane contentArea = (StackPane) fxmlNamespace.get("contentArea");
            Parent primaVista = new VBox(new Label("Vista 1"));
            Parent secondaVista = new VBox(new Label("Vista 2"));

            // 1. Classe valida: sostituzione vista
            controller.setView(primaVista);
            assertEquals(1, contentArea.getChildren().size());
            assertSame(primaVista, contentArea.getChildren().get(0));

            controller.setView(secondaVista);
            assertEquals(1, contentArea.getChildren().size());
            assertSame(secondaVista, contentArea.getChildren().get(0));

            // 2. Boundary: view null lascia invariata la vista corrente
            assertDoesNotThrow(() -> controller.setView(null));
            assertEquals(1, contentArea.getChildren().size());
            assertSame(secondaVista, contentArea.getChildren().get(0));

            // 3. Boundary: controller non iniettato (contentArea == null)
            NavbarController nonIniettato = new NavbarController();
            assertDoesNotThrow(() -> nonIniettato.setView(primaVista));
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

    private static class InMemoryDao<T> implements Dao<T, String> {
        private final List<T> store = new ArrayList<>();

        @Override
        public void save(T entita) {
            store.add(entita);
        }

        @Override
        public void update(T entita) {
            throw new EntitaNonTrovataException("Aggiornamento non previsto nello stub.");
        }

        @Override
        public void delete(String id) {
            throw new EntitaNonTrovataException("Eliminazione non prevista nello stub.");
        }

        @Override
        public Optional<T> findById(String id) {
            return Optional.empty();
        }

        @Override
        public List<T> findAll() {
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