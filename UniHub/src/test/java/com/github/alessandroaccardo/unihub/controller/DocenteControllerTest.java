/**
 * @file DocenteControllerTest.java
 *
 * @brief Suite di unit test Black-Box per il controller JavaFX DocenteController.
 *
 * @details Verifica il comportamento pubblico di DocenteController
 * caricando il layout Docente.fxml tramite FXMLLoader (senza aprire alcuno Stage visibile)
 * e isolando DocenteService e PrenotazioneService tramite stub in memoria dell'interfaccia Dao:
 * - setServices(DocenteService, PrenotazioneService): popolamento iniziale ordinato della
 *   TableView (cognome e nome), gestione sicura di servizi nulli e archivio vuoto.
 * - initialize(URL, ResourceBundle): configurazione delle CellValueFactory delle colonne,
 *   placeholder iniziale vuoto, listener di ricerca reattiva su searchField (corrispondenza
 *   parziale case-insensitive su cognome/e-mail, messaggio su nessun riscontro e ripristino
 *   allo svuotamento) e verifica su istanza non iniettata (NullPointerException).
 * - refreshTable(): sincronizzazione della tabella dopo nuovi inserimenti in archivio,
 *   mantenimento del filtro attivo in searchField durante il refresh e comportamento
 *   null-safe quando docenteService non è stato iniettato.
 *
 * @see com.github.alessandroaccardo.unihub.controller.DocenteController
 * @see com.github.alessandroaccardo.unihub.service.DocenteService
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.controller;

import com.github.alessandroaccardo.unihub.exception.EntitaNonTrovataException;
import com.github.alessandroaccardo.unihub.model.Aula;
import com.github.alessandroaccardo.unihub.model.Docente;
import com.github.alessandroaccardo.unihub.model.Operatore;
import com.github.alessandroaccardo.unihub.model.Prenotazione;
import com.github.alessandroaccardo.unihub.persistence.Dao;
import com.github.alessandroaccardo.unihub.service.DocenteService;
import com.github.alessandroaccardo.unihub.service.OperatoreService;
import com.github.alessandroaccardo.unihub.service.PrenotazioneService;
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
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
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
 * @class DocenteControllerTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box) per DocenteController.
 */
public class DocenteControllerTest {

    private static final String FXML_PATH = "/com/github/alessandroaccardo/unihub/view/Docente.fxml";
    private static boolean toolkitInizializzato = false;

    private InMemoryDocenteDao docenteDaoStub;
    private DocenteService docenteService;
    private PrenotazioneService prenotazioneService;
    private DocenteController controller;
    private Map<String, Object> fxmlNamespace;

    public DocenteControllerTest() {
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
     * @brief Prepara la sessione operatore, i servizi con stub DAO in memoria e carica Docente.fxml.
     */
    @BeforeEach
    public void setUp() throws Exception {
        OperatoreService opService = OperatoreService.getInstance();
        opService.logout();
        String hash = opService.hashPassword("password123");
        opService.init(new InMemoryOperatoreDao(new Operatore("segreteria", hash)));
        opService.login("segreteria", "password123");

        docenteDaoStub = new InMemoryDocenteDao();
        // Inserimento intenzionalmente non ordinato per verificare l'ordinamento alfabetico in tabella
        docenteDaoStub.save(new Docente("Mario", "Rossi", "m.rossi@unisa.it"));
        docenteDaoStub.save(new Docente("Anna", "Bianchi", "a.bianchi@unisa.it"));
        docenteDaoStub.save(new Docente("Luigi", "Bianchi", "l.bianchi@unisa.it"));

        InMemoryPrenotazioneDao prenotazioneDaoStub = new InMemoryPrenotazioneDao();
        InMemoryAulaDao aulaDaoStub = new InMemoryAulaDao();

        docenteService = new DocenteService(docenteDaoStub, prenotazioneDaoStub);
        prenotazioneService = new PrenotazioneService(prenotazioneDaoStub, aulaDaoStub, docenteDaoStub);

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
        OperatoreService.getInstance().logout();
        fxmlNamespace = null;
        controller = null;
        prenotazioneService = null;
        docenteService = null;
        docenteDaoStub = null;
    }

    /**
     * @brief Verifica setServices() sul caricamento ordinato della tabella, archivio vuoto e servizi nulli.
     *
     * @details
     * - Tecniche: Equivalence Testing (servizi validi con archivio popolato vs archivio vuoto)
     *   + Boundary Testing (passaggio di riferimenti null al setter).
     * - Partizioni/Confini:
     *   1) setServices(docenteService, prenotazioneService) -> popola docentiTable in ordine
     *      alfabetico per cognome e poi per nome: [Bianchi Anna, Bianchi Luigi, Rossi Mario].
     *   2) setServices(serviceVuoto, null) -> docentiTable vuota senza errori.
     *   3) setServices(null, null) -> nessuna eccezione (comportamento null-safe).
     * - Oracolo: La TableView riflette esattamente i dati ordinati dell'archivio e non solleva eccezioni per null.
     */
    @Test
    @SuppressWarnings("unchecked")
    public void testSetServices() throws Exception {
        Assumptions.assumeTrue(toolkitInizializzato, "Toolkit JavaFX non disponibile in ambiente headless.");

        runOnFxThreadAndWait(() -> {
            TableView<Docente> docentiTable = (TableView<Docente>) fxmlNamespace.get("docentiTable");

            // 1. Classe valida: popolamento ordinato per cognome e nome
            controller.setServices(docenteService, prenotazioneService);
            assertEquals(3, docentiTable.getItems().size());
            assertEquals("a.bianchi@unisa.it", docentiTable.getItems().get(0).getEmail());
            assertEquals("l.bianchi@unisa.it", docentiTable.getItems().get(1).getEmail());
            assertEquals("m.rossi@unisa.it", docentiTable.getItems().get(2).getEmail());

            // 2. Boundary: archivio vuoto
            DocenteService serviceVuoto = new DocenteService(new InMemoryDocenteDao());
            assertDoesNotThrow(() -> controller.setServices(serviceVuoto, null));
            assertTrue(docentiTable.getItems().isEmpty());

            // 3. Boundary: servizi nulli
            assertDoesNotThrow(() -> controller.setServices(null, null));
        });
    }

    /**
     * @brief Verifica initialize() su colonne, placeholder, ricerca reattiva e istanza non iniettata.
     *
     * @details
     * - Tecniche: Equivalence Testing (ricerca con riscontri su cognome/e-mail vs nessun riscontro)
     *   + Boundary Testing (placeholder iniziale vuoto, svuotamento filtro, soli spazi "   ",
     *   invocazione su new DocenteController() privo di injection FXML).
     * - Partizioni/Confini:
     *   1) Stato iniziale post-load: CellValueFactory configurate su cognome, nome ed email;
     *      placeholder impostato con Label vuota ("").
     *   2) Ricerca parziale case-insensitive ("  ROS  " -> Rossi Mario; "l.bianchi" -> Bianchi Luigi).
     *   3) Nessun riscontro ("inesistente") -> tabella vuota e placeholder con testo
     *      "Nessun docente corrispondente ai criteri di ricerca".
     *   4) Svuotamento searchField ("") e soli spazi ("   ") -> ripristino elenco completo (3 docenti)
     *      e placeholder vuoto.
     *   5) new DocenteController().initialize(null, null) -> NullPointerException.
     * - Oracolo: Le colonne espongono i valori attesi del modello, la ricerca filtra in tempo reale
     *   e l'istanza non iniettata solleva NullPointerException.
     */
    @Test
    @SuppressWarnings("unchecked")
    public void testInitialize() throws Exception {
        Assumptions.assumeTrue(toolkitInizializzato, "Toolkit JavaFX non disponibile in ambiente headless.");

        runOnFxThreadAndWait(() -> {
            TextField searchField = (TextField) fxmlNamespace.get("searchField");
            TableView<Docente> docentiTable = (TableView<Docente>) fxmlNamespace.get("docentiTable");
            TableColumn<Docente, String> cognomeColumn = (TableColumn<Docente, String>) fxmlNamespace.get("cognomeColumn");
            TableColumn<Docente, String> nomeColumn = (TableColumn<Docente, String>) fxmlNamespace.get("nomeColumn");
            TableColumn<Docente, String> emailColumn = (TableColumn<Docente, String>) fxmlNamespace.get("emailColumn");

            // 1. Verifica configurazione iniziale colonne e placeholder
            assertNotNull(cognomeColumn.getCellValueFactory());
            assertNotNull(nomeColumn.getCellValueFactory());
            assertNotNull(emailColumn.getCellValueFactory());
            assertTrue(docentiTable.getPlaceholder() instanceof Label);
            assertEquals("", ((Label) docentiTable.getPlaceholder()).getText());

            controller.setServices(docenteService, prenotazioneService);
            Docente primo = docentiTable.getItems().get(0);
            assertEquals("Bianchi", cognomeColumn.getCellData(primo));
            assertEquals("Anna", nomeColumn.getCellData(primo));
            assertEquals("a.bianchi@unisa.it", emailColumn.getCellData(primo));

            // 2. Ricerca reattiva per cognome ed e-mail (case-insensitive con spazi)
            searchField.setText("  ROS  ");
            assertEquals(1, docentiTable.getItems().size());
            assertEquals("m.rossi@unisa.it", docentiTable.getItems().get(0).getEmail());

            searchField.setText("l.bianchi");
            assertEquals(1, docentiTable.getItems().size());
            assertEquals("l.bianchi@unisa.it", docentiTable.getItems().get(0).getEmail());

            // 3. Nessun riscontro -> messaggio dedicato nel placeholder
            searchField.setText("inesistente");
            assertTrue(docentiTable.getItems().isEmpty());
            assertTrue(docentiTable.getPlaceholder() instanceof Label);
            assertEquals("Nessun docente corrispondente ai criteri di ricerca",
                    ((Label) docentiTable.getPlaceholder()).getText());

            // 4. Svuotamento filtro e soli spazi -> ripristino elenco completo
            searchField.setText("");
            assertEquals(3, docentiTable.getItems().size());
            assertEquals("", ((Label) docentiTable.getPlaceholder()).getText());

            searchField.setText("   ");
            assertEquals(3, docentiTable.getItems().size());

            // Re-invocazione diretta su controller iniettato
            assertDoesNotThrow(() -> controller.initialize(null, null));

            // 5. Boundary: istanza priva di injection FXML
            DocenteController nonIniettato = new DocenteController();
            assertThrows(NullPointerException.class, () -> nonIniettato.initialize(null, null));
        });
    }

    /**
     * @brief Verifica refreshTable() su sincronizzazione dopo inserimento, filtro attivo e servizio nullo.
     *
     * @details
     * - Tecniche: Equivalence Testing (refresh senza filtro vs refresh con filtro attivo)
     *   + Boundary Testing (refreshTable() con docenteService == null).
     * - Partizioni/Confini:
     *   1) Chiamata su new DocenteController().refreshTable() (docenteService == null) -> nessuna eccezione.
     *   2) Inserimento di un nuovo docente ("Giulia", "Verdi", "g.verdi@unisa.it") tramite DocenteService
     *      e chiamata a refreshTable() con searchField vuoto -> tabella aggiornata a 4 elementi ordinati.
     *   3) Impostazione del filtro "bianchi" su searchField + nuovo inserimento ("Paolo", "Bianchi")
     *      e chiamata a refreshTable() -> mantiene il filtro mostrando i 3 docenti "Bianchi" ordinati.
     * - Oracolo: La TableView si sincronizza con l'archivio rispettando l'ordinamento e l'eventuale filtro attivo.
     */
    @Test
    @SuppressWarnings("unchecked")
    public void testRefreshTable() throws Exception {
        Assumptions.assumeTrue(toolkitInizializzato, "Toolkit JavaFX non disponibile in ambiente headless.");

        runOnFxThreadAndWait(() -> {
            // 1. Boundary: docenteService non impostato
            DocenteController nonInizializzato = new DocenteController();
            assertDoesNotThrow(nonInizializzato::refreshTable);

            TextField searchField = (TextField) fxmlNamespace.get("searchField");
            TableView<Docente> docentiTable = (TableView<Docente>) fxmlNamespace.get("docentiTable");

            controller.setServices(docenteService, prenotazioneService);
            assertEquals(3, docentiTable.getItems().size());

            // 2. Aggiornamento tabella dopo inserimento senza filtro attivo
            docenteService.addDocente(new Docente("Giulia", "Verdi", "g.verdi@unisa.it"));
            controller.refreshTable();
            assertEquals(4, docentiTable.getItems().size());
            assertEquals("g.verdi@unisa.it", docentiTable.getItems().get(3).getEmail());

            // 3. Aggiornamento tabella con filtro attivo in searchField
            searchField.setText("bianchi");
            assertEquals(2, docentiTable.getItems().size());

            docenteService.addDocente(new Docente("Paolo", "Bianchi", "p.bianchi@unisa.it"));
            controller.refreshTable();
            assertEquals(3, docentiTable.getItems().size());
            assertEquals("a.bianchi@unisa.it", docentiTable.getItems().get(0).getEmail());
            assertEquals("l.bianchi@unisa.it", docentiTable.getItems().get(1).getEmail());
            assertEquals("p.bianchi@unisa.it", docentiTable.getItems().get(2).getEmail());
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

    private static class InMemoryDocenteDao implements Dao<Docente, String> {
        private final List<Docente> store = new ArrayList<>();

        @Override
        public void save(Docente entita) {
            store.add(entita);
        }

        @Override
        public void update(Docente entita) {
            for (int i = 0; i < store.size(); i++) {
                if (store.get(i).getEmail().equalsIgnoreCase(entita.getEmail())) {
                    store.set(i, entita);
                    return;
                }
            }
            throw new EntitaNonTrovataException("Docente non trovato: " + entita.getEmail());
        }

        @Override
        public void delete(String email) {
            for (int i = 0; i < store.size(); i++) {
                if (store.get(i).getEmail().equalsIgnoreCase(email)) {
                    store.remove(i);
                    return;
                }
            }
            throw new EntitaNonTrovataException("Docente non trovato: " + email);
        }

        @Override
        public Optional<Docente> findById(String email) {
            for (Docente d : store) {
                if (d.getEmail().equalsIgnoreCase(email)) {
                    return Optional.of(d);
                }
            }
            return Optional.empty();
        }

        @Override
        public List<Docente> findAll() {
            return new ArrayList<>(store);
        }
    }

    private static class InMemoryAulaDao implements Dao<Aula, String> {
        private final List<Aula> store = new ArrayList<>();

        @Override
        public void save(Aula entita) {
            store.add(entita);
        }

        @Override
        public void update(Aula entita) {
            throw new EntitaNonTrovataException("Aggiornamento non previsto nello stub.");
        }

        @Override
        public void delete(String id) {
            throw new EntitaNonTrovataException("Eliminazione non prevista nello stub.");
        }

        @Override
        public Optional<Aula> findById(String id) {
            return Optional.empty();
        }

        @Override
        public List<Aula> findAll() {
            return new ArrayList<>(store);
        }
    }

    private static class InMemoryPrenotazioneDao implements Dao<Prenotazione, String> {
        private final List<Prenotazione> store = new ArrayList<>();

        @Override
        public void save(Prenotazione entita) {
            store.add(entita);
        }

        @Override
        public void update(Prenotazione entita) {
            throw new EntitaNonTrovataException("Aggiornamento non previsto nello stub.");
        }

        @Override
        public void delete(String id) {
            throw new EntitaNonTrovataException("Eliminazione non prevista nello stub.");
        }

        @Override
        public Optional<Prenotazione> findById(String id) {
            return Optional.empty();
        }

        @Override
        public List<Prenotazione> findAll() {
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