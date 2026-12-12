/**
 * @file AulaControllerTest.java
 *
 * @brief Suite di unit test Black-Box per il controller JavaFX AulaController.
 *
 * @details Verifica il comportamento pubblico di AulaController
 * caricando il layout Aula.fxml tramite FXMLLoader (senza aprire alcuno Stage visibile)
 * e isolando AulaService, StrutturaService e PrenotazioneService tramite stub in memoria di Dao:
 * - setServices(AulaService, StrutturaService, PrenotazioneService): sincronizzazione
 *   dei tab dei Campus in campusTabPane, visualizzazione iniziale delle sole aule agibili
 *   del primo Campus selezionato, gestione dell'archivio strutture vuoto e dei servizi nulli.
 * - initialize(URL, ResourceBundle): configurazione delle cinque CellValueFactory, stato
 *   iniziale di placeholder, errorLabel e strumentazioniMenuButton, filtraggio combinato
 *   (cambio tab Campus, ricerca testuale/capienza minima con attivazione di errorLabel su
 *   nessun riscontro, filtro strumentazioni con aggiornamento etichetta e spunta inagibili),
 *   oltre al boundary su istanza non iniettata (NullPointerException).
 * - refreshTable(): sincronizzazione della tabella dopo l'aggiunta di nuove aule,
 *   aggiornamento dei tab dopo l'aggiunta di un Campus con mantenimento della selezione
 *   corrente e comportamento null-safe quando aulaService è nullo.
 *
 * @see com.github.alessandroaccardo.unihub.controller.AulaController
 * @see com.github.alessandroaccardo.unihub.service.AulaService
 * @see com.github.alessandroaccardo.unihub.service.StrutturaService
 * 
 * @author Francesca Catena
 */
package com.github.alessandroaccardo.unihub.controller;

import com.github.alessandroaccardo.unihub.exception.EntitaNonTrovataException;
import com.github.alessandroaccardo.unihub.model.Aula;
import com.github.alessandroaccardo.unihub.model.Campus;
import com.github.alessandroaccardo.unihub.model.Docente;
import com.github.alessandroaccardo.unihub.model.Edificio;
import com.github.alessandroaccardo.unihub.model.Operatore;
import com.github.alessandroaccardo.unihub.model.Piano;
import com.github.alessandroaccardo.unihub.model.Prenotazione;
import com.github.alessandroaccardo.unihub.model.Strumentazione;
import com.github.alessandroaccardo.unihub.persistence.Dao;
import com.github.alessandroaccardo.unihub.service.AulaService;
import com.github.alessandroaccardo.unihub.service.OperatoreService;
import com.github.alessandroaccardo.unihub.service.PrenotazioneService;
import com.github.alessandroaccardo.unihub.service.StrutturaService;
import java.awt.GraphicsEnvironment;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.CheckBox;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @class AulaControllerTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box) per AulaController.
 */
public class AulaControllerTest {

    private static final String FXML_PATH = "/com/github/alessandroaccardo/unihub/view/Aula.fxml";
    private static boolean toolkitInizializzato = false;

    private Campus campusBaronissi;
    private Campus campusFisciano;
    private Edificio edificioF;
    private Piano pianoTerra;

    private AulaService aulaService;
    private StrutturaService strutturaService;
    private PrenotazioneService prenotazioneService;

    private AulaController controller;
    private Map<String, Object> fxmlNamespace;

    public AulaControllerTest() {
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
     * @brief Prepara la sessione operatore, i servizi con stub DAO in memoria e carica Aula.fxml.
     */
    @BeforeEach
    public void setUp() throws Exception {
        OperatoreService opService = OperatoreService.getInstance();
        opService.logout();
        String hash = opService.hashPassword("password123");
        opService.init(new InMemoryOperatoreDao(new Operatore("segreteria", hash)));
        opService.login("segreteria", "password123");

        campusBaronissi = new Campus("Baronissi");
        Edificio edificioB = new Edificio("Edificio B");
        Piano pianoPrimo = new Piano("Piano 1");
        edificioB.addPiano(pianoPrimo);
        campusBaronissi.addEdificio(edificioB);

        campusFisciano = new Campus("Fisciano");
        edificioF = new Edificio("Edificio F");
        pianoTerra = new Piano("Piano Terra");
        edificioF.addPiano(pianoTerra);
        campusFisciano.addEdificio(edificioF);

        InMemoryStrutturaDao strutturaDaoStub = new InMemoryStrutturaDao();
        strutturaDaoStub.save(campusFisciano);
        strutturaDaoStub.save(campusBaronissi);

        InMemoryAulaDao aulaDaoStub = new InMemoryAulaDao();
        aulaDaoStub.save(new Aula(
                campusBaronissi, edificioB, pianoPrimo, "Aula B1", "B1-01", 60,
                EnumSet.of(Strumentazione.PROIETTORE), true
        ));
        aulaDaoStub.save(new Aula(
                campusBaronissi, edificioB, pianoPrimo, "Aula B2", "B2-01", 120,
                EnumSet.of(Strumentazione.PROIETTORE, Strumentazione.IMPIANTO_AUDIO), true
        ));
        aulaDaoStub.save(new Aula(
                campusBaronissi, edificioB, pianoPrimo, "Aula B3", "B3-01", 40,
                EnumSet.noneOf(Strumentazione.class), false
        ));
        aulaDaoStub.save(new Aula(
                campusFisciano, edificioF, pianoTerra, "Aula F1", "F1-01", 150,
                EnumSet.of(Strumentazione.PRESE_ELETTRICHE), true
        ));

        InMemoryPrenotazioneDao prenotazioneDaoStub = new InMemoryPrenotazioneDao();
        InMemoryDocenteDao docenteDaoStub = new InMemoryDocenteDao();

        aulaService = new AulaService(aulaDaoStub);
        strutturaService = new StrutturaService(strutturaDaoStub, aulaService);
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
        strutturaService = null;
        aulaService = null;
        pianoTerra = null;
        edificioF = null;
        campusFisciano = null;
        campusBaronissi = null;
    }

    /**
     * @brief Verifica setServices() su caricamento tab Campus, popolamento iniziale aule agibili,
     *        archivio strutture vuoto e riferimenti nulli.
     *
     * @details
     * - Tecniche: Equivalence Testing (servizi validi con Campus popolati vs senza Campus)
     *   + Boundary Testing (passaggio di riferimenti null).
     * - Partizioni/Confini:
     *   1) setServices(aulaService, strutturaService, prenotazioneService) -> popola campusTabPane
     *      in ordine alfabetico ("BARONISSI", "FISCIANO"), seleziona il primo tab e mostra
     *      le sole 2 aule agibili di Baronissi (escludendo B3-01 inagibile).
     *   2) setServices con StrutturaService privo di Campus -> svuota campusTabPane e auleTable.
     *   3) setServices(null, null, null) -> nessuna eccezione (comportamento null-safe).
     * - Oracolo: I tab dei Campus e le righe in TableView corrispondono ai dati attesi senza eccezioni.
     */
    @Test
    @SuppressWarnings("unchecked")
    public void testSetServices() throws Exception {
        Assumptions.assumeTrue(toolkitInizializzato, "Toolkit JavaFX non disponibile in ambiente headless.");

        runOnFxThreadAndWait(() -> {
            TabPane campusTabPane = (TabPane) fxmlNamespace.get("campusTabPane");
            TableView<Aula> auleTable = (TableView<Aula>) fxmlNamespace.get("auleTable");

            // 1. Classe valida: popolamento tab e filtro iniziale sul primo Campus (Baronissi)
            controller.setServices(aulaService, strutturaService, prenotazioneService);
            assertEquals(2, campusTabPane.getTabs().size());
            assertEquals("BARONISSI", campusTabPane.getTabs().get(0).getText());
            assertEquals("FISCIANO", campusTabPane.getTabs().get(1).getText());
            assertEquals(0, campusTabPane.getSelectionModel().getSelectedIndex());

            assertEquals(2, auleTable.getItems().size());
            assertEquals("B1-01", auleTable.getItems().get(0).getId());
            assertEquals("B2-01", auleTable.getItems().get(1).getId());

            // 2. Boundary: archivio strutture vuoto -> nessun Tab e tabella vuota
            StrutturaService strutturaVuota = new StrutturaService(new InMemoryStrutturaDao(), aulaService);
            controller.setServices(aulaService, strutturaVuota, null);
            assertTrue(campusTabPane.getTabs().isEmpty());
            assertTrue(auleTable.getItems().isEmpty());

            // 3. Boundary: servizi nulli
            assertDoesNotThrow(() -> controller.setServices(null, null, null));
        });
    }

    /**
     * @brief Verifica initialize() su colonne, controlli iniziali, filtri combinati e istanza non iniettata.
     *
     * @details
     * - Tecniche: Equivalence Testing (filtri con riscontri vs nessun riscontro, switch Campus,
     *   strumentazioni, solo inagibili) + Boundary Testing (capienza minima numerica,
     *   re-invocazione diretta di initialize(), istanza new AulaController() priva di injection FXML).
     * - Partizioni/Confini:
     *   1) Stato iniziale post-load: CellValueFactory sulle 5 colonne, placeholder vuoto,
     *      errorLabel nascosta, menu strumentazioni popolato con tutte le costanti dell'enum.
     *   2) Ricerca per capienza minima ("100") -> mostra B2-01 (120 posti); query senza riscontri
     *      ("inesistente") -> tabella vuota e errorLabel visibile.
     *   3) Filtro strumentazioni (IMPIANTO_AUDIO) -> aggiorna testo menu in "Strumentazioni (1)" e filtra B2-01.
     *   4) Spunta inagibiliCheckBox -> mostra solo B3-01 (inagibile).
     *   5) Cambio tab su FISCIANO -> mostra F1-01.
     *   6) new AulaController().initialize(null, null) -> NullPointerException.
     * - Oracolo: Tutti i controlli, l'etichetta errore e la TableView reagiscono secondo specifica.
     */
    @Test
    @SuppressWarnings("unchecked")
    public void testInitialize() throws Exception {
        Assumptions.assumeTrue(toolkitInizializzato, "Toolkit JavaFX non disponibile in ambiente headless.");

        runOnFxThreadAndWait(() -> {
            TextField searchField = (TextField) fxmlNamespace.get("searchField");
            Label errorLabel = (Label) fxmlNamespace.get("errorLabel");
            MenuButton strumentazioniMenuButton = (MenuButton) fxmlNamespace.get("strumentazioniMenuButton");
            CheckBox inagibiliCheckBox = (CheckBox) fxmlNamespace.get("inagibiliCheckBox");
            TabPane campusTabPane = (TabPane) fxmlNamespace.get("campusTabPane");
            TableView<Aula> auleTable = (TableView<Aula>) fxmlNamespace.get("auleTable");

            TableColumn<Aula, String> idColumn = (TableColumn<Aula, String>) fxmlNamespace.get("idColumn");
            TableColumn<Aula, String> nomeColumn = (TableColumn<Aula, String>) fxmlNamespace.get("nomeColumn");
            TableColumn<Aula, String> edificioColumn = (TableColumn<Aula, String>) fxmlNamespace.get("edificioColumn");
            TableColumn<Aula, String> pianoColumn = (TableColumn<Aula, String>) fxmlNamespace.get("pianoColumn");
            TableColumn<Aula, Integer> capienzaColumn = (TableColumn<Aula, Integer>) fxmlNamespace.get("capienzaColumn");

            // 1. Verifica configurazione iniziale post-load
            assertNotNull(idColumn.getCellValueFactory());
            assertNotNull(nomeColumn.getCellValueFactory());
            assertNotNull(edificioColumn.getCellValueFactory());
            assertNotNull(pianoColumn.getCellValueFactory());
            assertNotNull(capienzaColumn.getCellValueFactory());
            assertTrue(auleTable.getPlaceholder() instanceof Label);
            assertEquals("", ((Label) auleTable.getPlaceholder()).getText());
            assertFalse(errorLabel.isVisible());
            assertFalse(errorLabel.isManaged());
            assertEquals("Strumentazioni", strumentazioniMenuButton.getText());
            assertEquals(Strumentazione.values().length, strumentazioniMenuButton.getItems().size());

            controller.setServices(aulaService, strutturaService, prenotazioneService);
            Aula prima = auleTable.getItems().get(0);
            assertEquals("B1-01", idColumn.getCellData(prima));
            assertEquals("Aula B1", nomeColumn.getCellData(prima));
            assertEquals("Edificio B", edificioColumn.getCellData(prima));
            assertEquals("Piano 1", pianoColumn.getCellData(prima));
            assertEquals(Integer.valueOf(60), capienzaColumn.getCellData(prima));

            // 2. Ricerca testuale / capienza minima via evento tastiera
            searchField.setText("100");
            searchField.fireEvent(new KeyEvent(KeyEvent.KEY_RELEASED, "", "", KeyCode.ENTER, false, false, false, false));
            assertEquals(1, auleTable.getItems().size());
            assertEquals("B2-01", auleTable.getItems().get(0).getId());
            assertFalse(errorLabel.isVisible());

            // Nessun riscontro -> tabella vuota + banner errorLabel visibile
            searchField.setText("inesistente");
            searchField.fireEvent(new KeyEvent(KeyEvent.KEY_RELEASED, "", "", KeyCode.ENTER, false, false, false, false));
            assertTrue(auleTable.getItems().isEmpty());
            assertTrue(errorLabel.isVisible());
            assertTrue(errorLabel.isManaged());

            // Ripristino barra di ricerca
            searchField.setText("");
            searchField.fireEvent(new KeyEvent(KeyEvent.KEY_RELEASED, "", "", KeyCode.ENTER, false, false, false, false));
            assertEquals(2, auleTable.getItems().size());
            assertFalse(errorLabel.isVisible());

            // 3. Filtro per strumentazione (IMPIANTO_AUDIO)
            CheckMenuItem audioItem = (CheckMenuItem) strumentazioniMenuButton.getItems().stream()
                    .filter(mi -> mi.getUserData() == Strumentazione.IMPIANTO_AUDIO)
                    .findFirst()
                    .orElseThrow(AssertionError::new);
            audioItem.setSelected(true);
            audioItem.fire();
            assertEquals("Strumentazioni (1)", strumentazioniMenuButton.getText());
            assertEquals(1, auleTable.getItems().size());
            assertEquals("B2-01", auleTable.getItems().get(0).getId());

            // Rimozione filtro strumentazione
            audioItem.setSelected(false);
            audioItem.fire();
            assertEquals("Strumentazioni", strumentazioniMenuButton.getText());
            assertEquals(2, auleTable.getItems().size());

            // 4. Filtro solo inagibili
            inagibiliCheckBox.fire();
            assertTrue(inagibiliCheckBox.isSelected());
            assertEquals(1, auleTable.getItems().size());
            assertEquals("B3-01", auleTable.getItems().get(0).getId());
            inagibiliCheckBox.fire();

            // 5. Cambio tab su FISCIANO
            campusTabPane.getSelectionModel().select(1);
            assertEquals(1, auleTable.getItems().size());
            assertEquals("F1-01", auleTable.getItems().get(0).getId());

            // Re-invocazione diretta su controller iniettato
            assertDoesNotThrow(() -> controller.initialize(null, null));

            // 6. Boundary: istanza priva di injection FXML
            AulaController nonIniettato = new AulaController();
            assertThrows(NullPointerException.class, () -> nonIniettato.initialize(null, null));
        });
    }

    /**
     * @brief Verifica refreshTable() su sincronizzazione aule/Campus e comportamento null-safe.
     *
     * @details
     * - Tecniche: Equivalence Testing (nuova aula nel Campus attivo + nuovo Campus)
     *   + Boundary Testing (refreshTable() con aulaService == null).
     * - Partizioni/Confini:
     *   1) Chiamata su new AulaController().refreshTable() (aulaService == null) -> nessuna eccezione.
     *   2) Selezione del tab FISCIANO, aggiunta di una seconda aula agibile in Fisciano ("F2-01")
     *      e chiamata a refreshTable() -> la tabella mostra 2 aule e mantiene selezionato FISCIANO.
     *   3) Aggiunta di un nuovo Campus ("Salerno") via StrutturaService e chiamata a refreshTable()
     *      -> campusTabPane si aggiorna a 3 tab preservando la selezione su FISCIANO.
     * - Oracolo: Tabella e TabPane si riallineano all'archivio senza perdere la selezione corrente.
     */
    @Test
    @SuppressWarnings("unchecked")
    public void testRefreshTable() throws Exception {
        Assumptions.assumeTrue(toolkitInizializzato, "Toolkit JavaFX non disponibile in ambiente headless.");

        runOnFxThreadAndWait(() -> {
            // 1. Boundary: aulaService non impostato
            AulaController nonInizializzato = new AulaController();
            assertDoesNotThrow(nonInizializzato::refreshTable);

            TabPane campusTabPane = (TabPane) fxmlNamespace.get("campusTabPane");
            TableView<Aula> auleTable = (TableView<Aula>) fxmlNamespace.get("auleTable");

            controller.setServices(aulaService, strutturaService, prenotazioneService);
            campusTabPane.getSelectionModel().select(1); // Seleziona FISCIANO
            assertEquals("FISCIANO", campusTabPane.getSelectionModel().getSelectedItem().getText());
            assertEquals(1, auleTable.getItems().size());

            // 2. Aggiunta nuova aula in Fisciano e refresh
            aulaService.addAula(new Aula(
                    campusFisciano, edificioF, pianoTerra, "Aula F2", "F2-01", 90,
                    EnumSet.noneOf(Strumentazione.class), true
            ));
            controller.refreshTable();

            assertEquals("FISCIANO", campusTabPane.getSelectionModel().getSelectedItem().getText());
            assertEquals(2, auleTable.getItems().size());
            assertEquals("F1-01", auleTable.getItems().get(0).getId());
            assertEquals("F2-01", auleTable.getItems().get(1).getId());

            // 3. Aggiunta nuovo Campus e refresh preservando il tab attivo
            strutturaService.addCampus("Salerno");
            controller.refreshTable();

            assertEquals(3, campusTabPane.getTabs().size());
            assertEquals("FISCIANO", campusTabPane.getSelectionModel().getSelectedItem().getText());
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

    private static class InMemoryStrutturaDao implements Dao<Campus, String> {
        private final List<Campus> store = new ArrayList<>();

        @Override
        public void save(Campus entita) {
            store.add(entita);
        }

        @Override
        public void update(Campus entita) {
            for (int i = 0; i < store.size(); i++) {
                if (store.get(i).getNome().equalsIgnoreCase(entita.getNome())) {
                    store.set(i, entita);
                    return;
                }
            }
            throw new EntitaNonTrovataException("Campus non trovato: " + entita.getNome());
        }

        @Override
        public void delete(String nome) {
            for (int i = 0; i < store.size(); i++) {
                if (store.get(i).getNome().equalsIgnoreCase(nome)) {
                    store.remove(i);
                    return;
                }
            }
            throw new EntitaNonTrovataException("Campus non trovato: " + nome);
        }

        @Override
        public Optional<Campus> findById(String nome) {
            for (Campus c : store) {
                if (c.getNome().equalsIgnoreCase(nome)) {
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

    private static class InMemoryAulaDao implements Dao<Aula, String> {
        private final List<Aula> store = new ArrayList<>();

        @Override
        public void save(Aula entita) {
            store.add(entita);
        }

        @Override
        public void update(Aula entita) {
            for (int i = 0; i < store.size(); i++) {
                if (store.get(i).getId().equalsIgnoreCase(entita.getId())) {
                    store.set(i, entita);
                    return;
                }
            }
            throw new EntitaNonTrovataException("Aula non trovata: " + entita.getId());
        }

        @Override
        public void delete(String id) {
            for (int i = 0; i < store.size(); i++) {
                if (store.get(i).getId().equalsIgnoreCase(id)) {
                    store.remove(i);
                    return;
                }
            }
            throw new EntitaNonTrovataException("Aula non trovata: " + id);
        }

        @Override
        public Optional<Aula> findById(String id) {
            for (Aula a : store) {
                if (a.getId().equalsIgnoreCase(id)) {
                    return Optional.of(a);
                }
            }
            return Optional.empty();
        }

        @Override
        public List<Aula> findAll() {
            return new ArrayList<>(store);
        }
    }

    private static class InMemoryDocenteDao implements Dao<Docente, String> {
        private final List<Docente> store = new ArrayList<>();

        @Override
        public void save(Docente entita) {
            store.add(entita);
        }

        @Override
        public void update(Docente entita) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void delete(String id) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<Docente> findById(String id) {
            return Optional.empty();
        }

        @Override
        public List<Docente> findAll() {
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
            throw new UnsupportedOperationException();
        }

        @Override
        public void delete(String id) {
            throw new UnsupportedOperationException();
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
