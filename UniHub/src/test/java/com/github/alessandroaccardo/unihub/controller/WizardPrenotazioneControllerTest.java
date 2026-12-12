/**
 * @file WizardPrenotazioneControllerTest.java
 *
 * @brief Suite di unit test Black-Box per il controller JavaFX WizardPrenotazioneController.
 *
 * @details Verifica il comportamento pubblico di WizardPrenotazioneController
 * caricando il layout dello Step 1 (SelezionaAulaPrenotazione.fxml) tramite FXMLLoader (senza aprire
 * alcuno Stage visibile) e isolando PrenotazioneService, AulaService, DocenteService e StrutturaService
 * tramite stub in memoria di Dao:
 * - initData(PrenotazioneService, AulaService, DocenteService, NavbarController):
 *   1) Boundary: navbarController == null -> strutturaService assente, campusTabPane vuoto e
 *      placeholder impostato su "Nessun Campus presente nel sistema".
 *   2) Classe valida con stub di NavbarController: sincronizzazione alfabetica dei tab Campus
 *      in campusTabPane, inizializzazione data/orari di default e filtraggio delle sole aule agibili
 *      del Campus selezionato (escludendo le aule inagibili).
 *   3) Boundary: prenotazioneService == null e istanza non iniettata (new WizardPrenotazioneController())
 *      terminano senza eccezioni.
 * - initialize(URL, ResourceBundle):
 *   1) Stato iniziale post-load: 5 CellValueFactory configurate, placeholder "Nessuna aula
 *      disponibile corrispondente ai criteri di ricerca", oraFineComboBox disabilitata e menu
 *      strumentazioni popolato con tutte le costanti dell'enum Strumentazione.
 *   2) Filtraggio dinamico Step 1 dopo initData: cambio tab Campus, capienza minima valida ("100"),
 *      capienza non valida ("0", "abc" -> placeholder "Capienza non valida") e filtro strumentazioni.
 *   3) Boundary: new WizardPrenotazioneController().initialize(null, null) termina senza errori
 *      poiché né Step 1 né Step 2 risultano iniettati.
 *
 * @see com.github.alessandroaccardo.unihub.controller.WizardPrenotazioneController
 * @see com.github.alessandroaccardo.unihub.service.PrenotazioneService
 * 
 * @author Francesca Catena
 */
package com.github.alessandroaccardo.unihub.controller;

import com.github.alessandroaccardo.unihub.exception.EntitaNonTrovataException;
import com.github.alessandroaccardo.unihub.model.Aula;
import com.github.alessandroaccardo.unihub.model.Campus;
import com.github.alessandroaccardo.unihub.model.Docente;
import com.github.alessandroaccardo.unihub.model.Edificio;
import com.github.alessandroaccardo.unihub.model.Piano;
import com.github.alessandroaccardo.unihub.model.Prenotazione;
import com.github.alessandroaccardo.unihub.model.Strumentazione;
import com.github.alessandroaccardo.unihub.persistence.Dao;
import com.github.alessandroaccardo.unihub.service.AulaService;
import com.github.alessandroaccardo.unihub.service.DocenteService;
import com.github.alessandroaccardo.unihub.service.PrenotazioneService;
import com.github.alessandroaccardo.unihub.service.StrutturaService;
import java.awt.GraphicsEnvironment;
import java.net.URL;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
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
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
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
 * @class WizardPrenotazioneControllerTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box) per WizardPrenotazioneController.
 */
public class WizardPrenotazioneControllerTest {

    private static final String STEP1_FXML_PATH = "/com/github/alessandroaccardo/unihub/view/SelezionaAulaPrenotazione.fxml";
    private static boolean toolkitInizializzato = false;

    private PrenotazioneService prenotazioneService;
    private AulaService aulaService;
    private DocenteService docenteService;
    private StrutturaService strutturaService;
    private NavbarController navbarStub;

    private WizardPrenotazioneController controller;
    private Map<String, Object> fxmlNamespace;

    public WizardPrenotazioneControllerTest() {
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
     * @brief Prepara strutture, aule agibili/inagibili, servizi con stub DAO e carica SelezionaAulaPrenotazione.fxml.
     */
    @BeforeEach
    public void setUp() throws Exception {
        Campus campusBaronissi = new Campus("Baronissi");
        Edificio edificioB = new Edificio("Edificio B");
        Piano pianoPrimo = new Piano("Piano 1");
        edificioB.addPiano(pianoPrimo);
        campusBaronissi.addEdificio(edificioB);

        Campus campusFisciano = new Campus("Fisciano");
        Edificio edificioF = new Edificio("Edificio F");
        Piano pianoTerra = new Piano("Piano Terra");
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

        InMemoryDocenteDao docenteDaoStub = new InMemoryDocenteDao();
        docenteDaoStub.save(new Docente("Mario", "Rossi", "m.rossi@unisa.it"));

        InMemoryPrenotazioneDao prenotazioneDaoStub = new InMemoryPrenotazioneDao();

        aulaService = new AulaService(aulaDaoStub);
        strutturaService = new StrutturaService(strutturaDaoStub, aulaService);
        docenteService = new DocenteService(docenteDaoStub, prenotazioneDaoStub);
        prenotazioneService = new PrenotazioneService(prenotazioneDaoStub, aulaDaoStub, docenteDaoStub);

        navbarStub = new NavbarController() {
            @Override
            public StrutturaService getStrutturaService() {
                return strutturaService;
            }
        };

        if (toolkitInizializzato) {
            runOnFxThreadAndWait(() -> {
                URL fxmlUrl = getClass().getResource(STEP1_FXML_PATH);
                assertNotNull(fxmlUrl, "Risorsa FXML non trovata: " + STEP1_FXML_PATH);
                FXMLLoader loader = new FXMLLoader(fxmlUrl);
                loader.load();
                controller = loader.getController();
                fxmlNamespace = loader.getNamespace();
            });
        }
    }

    @AfterEach
    public void tearDown() {
        fxmlNamespace = null;
        controller = null;
        navbarStub = null;
        prenotazioneService = null;
        docenteService = null;
        strutturaService = null;
        aulaService = null;
    }

    /**
     * @brief Verifica initData() su assenza di NavbarController, inizializzazione Step 1 completa e servizi nulli.
     *
     * @details
     * - Tecniche: Equivalence Testing (navbarController nullo vs navbarController valido con StrutturaService)
     *   + Boundary Testing (prenotazioneService == null, istanza non iniettata da FXML).
     * - Partizioni/Confini:
     *   1) initData(prenotazioneService, aulaService, docenteService, null): campusTabPane vuoto,
     *      auleDisponibiliTable vuota e placeholder "Nessun Campus presente nel sistema".
     *   2) initData(..., navbarStub): popola campusTabPane in ordine alfabetico ("BARONISSI", "FISCIANO"),
     *      imposta data valida (non domenica e non festiva) e fascia oraria valida (oraFine > oraInizio),
     *      e mostra le sole 2 aule agibili di Baronissi (escludendo B3-01 inagibile).
     *   3) initData(null, null, null, navbarStub) e new WizardPrenotazioneController().initData(...)
     *      terminano senza eccezioni.
     * - Oracolo: Tab, controlli temporali e TableView dello Step 1 rispecchiano lo stato atteso.
     */
    @Test
    @SuppressWarnings("unchecked")
    public void testInitData() throws Exception {
        Assumptions.assumeTrue(toolkitInizializzato, "Toolkit JavaFX non disponibile in ambiente headless.");

        runOnFxThreadAndWait(() -> {
            TabPane campusTabPane = (TabPane) fxmlNamespace.get("campusTabPane");
            DatePicker dataPicker = (DatePicker) fxmlNamespace.get("dataPicker");
            ComboBox<LocalTime> oraInizioComboBox = (ComboBox<LocalTime>) fxmlNamespace.get("oraInizioComboBox");
            ComboBox<LocalTime> oraFineComboBox = (ComboBox<LocalTime>) fxmlNamespace.get("oraFineComboBox");
            TableView<Aula> auleDisponibiliTable = (TableView<Aula>) fxmlNamespace.get("auleDisponibiliTable");

            // 1. Boundary: navbarController == null -> nessun StrutturaService disponibile
            controller.initData(prenotazioneService, aulaService, docenteService, null);
            assertTrue(campusTabPane.getTabs().isEmpty());
            assertTrue(auleDisponibiliTable.getItems().isEmpty());
            assertTrue(auleDisponibiliTable.getPlaceholder() instanceof Label);
            assertEquals("Nessun Campus presente nel sistema",
                    ((Label) auleDisponibiliTable.getPlaceholder()).getText());

            // 2. Classe valida: initData con StrutturaService fornito da NavbarController
            controller.initData(prenotazioneService, aulaService, docenteService, navbarStub);
            assertEquals(2, campusTabPane.getTabs().size());
            assertEquals("BARONISSI", campusTabPane.getTabs().get(0).getText());
            assertEquals("FISCIANO", campusTabPane.getTabs().get(1).getText());
            assertEquals(0, campusTabPane.getSelectionModel().getSelectedIndex());

            assertNotNull(dataPicker.getValue());
            assertFalse(dataPicker.getValue().isBefore(LocalDate.now()));
            assertNotEquals(DayOfWeek.SUNDAY, dataPicker.getValue().getDayOfWeek());
            assertFalse(prenotazioneService.isGiornoFestivo(dataPicker.getValue()));

            assertNotNull(oraInizioComboBox.getValue());
            assertFalse(oraFineComboBox.isDisabled());
            assertNotNull(oraFineComboBox.getValue());
            assertTrue(oraFineComboBox.getValue().isAfter(oraInizioComboBox.getValue()));

            assertEquals(2, auleDisponibiliTable.getItems().size());
            assertEquals("B1-01", auleDisponibiliTable.getItems().get(0).getId());
            assertEquals("B2-01", auleDisponibiliTable.getItems().get(1).getId());

            // 3. Boundary: prenotazioneService nullo e istanza non iniettata
            assertDoesNotThrow(() -> controller.initData(null, null, null, navbarStub));
            WizardPrenotazioneController nonIniettato = new WizardPrenotazioneController();
            assertDoesNotThrow(() -> nonIniettato.initData(null, null, null, null));
        });
    }

    /**
     * @brief Verifica initialize() su colonne, controlli Step 1, filtri dinamici e istanza non iniettata.
     *
     * @details
     * - Tecniche: Equivalence Testing (cambio tab Campus, filtro capienza valida, filtro strumentazioni)
     *   + Boundary Testing (capienza "0" e "abc" -> "Capienza non valida", istanza non iniettata).
     * - Partizioni/Confini:
     *   1) Stato iniziale post-load: 5 CellValueFactory configurate e formattazione attesa,
     *      placeholder iniziale, oraFineComboBox disabilitata, menu strumentazioni completo.
     *   2) Cambio tab su FISCIANO -> mostra F1-01; ritorno su BARONISSI -> mostra B1-01 e B2-01.
     *   3) Capienza minima "100" -> filtra B2-01; capienza "0" e "abc" -> svuota la tabella e
     *      mostra "Capienza non valida".
     *   4) Filtro strumentazione IMPIANTO_AUDIO -> mostra B2-01.
     *   5) new WizardPrenotazioneController().initialize(null, null) -> nessuna eccezione.
     * - Oracolo: Colonne, filtri e messaggi placeholder rispondono come previsto dai requisiti UC10.
     */
    @Test
    @SuppressWarnings("unchecked")
    public void testInitialize() throws Exception {
        Assumptions.assumeTrue(toolkitInizializzato, "Toolkit JavaFX non disponibile in ambiente headless.");

        runOnFxThreadAndWait(() -> {
            TextField capienzaMinimaField = (TextField) fxmlNamespace.get("capienzaMinimaField");
            MenuButton strumentazioniMenuButton = (MenuButton) fxmlNamespace.get("strumentazioniMenuButton");
            TabPane campusTabPane = (TabPane) fxmlNamespace.get("campusTabPane");
            ComboBox<LocalTime> oraFineComboBox = (ComboBox<LocalTime>) fxmlNamespace.get("oraFineComboBox");
            TableView<Aula> auleDisponibiliTable = (TableView<Aula>) fxmlNamespace.get("auleDisponibiliTable");

            TableColumn<Aula, String> idColumn = (TableColumn<Aula, String>) fxmlNamespace.get("idColumn");
            TableColumn<Aula, String> nomeColumn = (TableColumn<Aula, String>) fxmlNamespace.get("nomeColumn");
            TableColumn<Aula, String> edificioColumn = (TableColumn<Aula, String>) fxmlNamespace.get("edificioColumn");
            TableColumn<Aula, String> pianoColumn = (TableColumn<Aula, String>) fxmlNamespace.get("pianoColumn");
            TableColumn<Aula, Number> capienzaColumn = (TableColumn<Aula, Number>) fxmlNamespace.get("capienzaColumn");

            // 1. Verifica configurazione iniziale post-load
            assertNotNull(idColumn.getCellValueFactory());
            assertNotNull(nomeColumn.getCellValueFactory());
            assertNotNull(edificioColumn.getCellValueFactory());
            assertNotNull(pianoColumn.getCellValueFactory());
            assertNotNull(capienzaColumn.getCellValueFactory());
            assertTrue(auleDisponibiliTable.getPlaceholder() instanceof Label);
            assertEquals("Nessuna aula disponibile corrispondente ai criteri di ricerca",
                    ((Label) auleDisponibiliTable.getPlaceholder()).getText());
            assertTrue(oraFineComboBox.isDisabled());
            assertEquals(Strumentazione.values().length, strumentazioniMenuButton.getItems().size());

            controller.initData(prenotazioneService, aulaService, docenteService, navbarStub);
            Aula prima = auleDisponibiliTable.getItems().get(0);
            assertEquals("B1-01", idColumn.getCellData(prima));
            assertEquals("Aula B1", nomeColumn.getCellData(prima));
            assertEquals("Edificio B", edificioColumn.getCellData(prima));
            assertEquals("Piano 1", pianoColumn.getCellData(prima));
            assertEquals(Integer.valueOf(60), capienzaColumn.getCellData(prima));

            // 2. Cambio tab Campus
            campusTabPane.getSelectionModel().select(1); // FISCIANO
            assertEquals(1, auleDisponibiliTable.getItems().size());
            assertEquals("F1-01", auleDisponibiliTable.getItems().get(0).getId());
            campusTabPane.getSelectionModel().select(0); // BARONISSI
            assertEquals(2, auleDisponibiliTable.getItems().size());

            // 3. Filtro capienza minima valida e non valida
            capienzaMinimaField.setText("100");
            capienzaMinimaField.fireEvent(new KeyEvent(KeyEvent.KEY_RELEASED, "", "", KeyCode.ENTER, false, false, false, false));
            assertEquals(1, auleDisponibiliTable.getItems().size());
            assertEquals("B2-01", auleDisponibiliTable.getItems().get(0).getId());

            capienzaMinimaField.setText("0");
            capienzaMinimaField.fireEvent(new KeyEvent(KeyEvent.KEY_RELEASED, "", "", KeyCode.ENTER, false, false, false, false));
            assertTrue(auleDisponibiliTable.getItems().isEmpty());
            assertEquals("Capienza non valida", ((Label) auleDisponibiliTable.getPlaceholder()).getText());

            capienzaMinimaField.setText("abc");
            capienzaMinimaField.fireEvent(new KeyEvent(KeyEvent.KEY_RELEASED, "", "", KeyCode.ENTER, false, false, false, false));
            assertTrue(auleDisponibiliTable.getItems().isEmpty());
            assertEquals("Capienza non valida", ((Label) auleDisponibiliTable.getPlaceholder()).getText());

            capienzaMinimaField.setText("");
            capienzaMinimaField.fireEvent(new KeyEvent(KeyEvent.KEY_RELEASED, "", "", KeyCode.ENTER, false, false, false, false));
            assertEquals(2, auleDisponibiliTable.getItems().size());

            // 4. Filtro strumentazioni (IMPIANTO_AUDIO)
            CheckMenuItem audioItem = (CheckMenuItem) strumentazioniMenuButton.getItems().stream()
                    .filter(mi -> mi.getUserData() == Strumentazione.IMPIANTO_AUDIO)
                    .findFirst()
                    .orElseThrow(AssertionError::new);
            audioItem.setSelected(true);
            audioItem.fire();
            assertEquals(1, auleDisponibiliTable.getItems().size());
            assertEquals("B2-01", auleDisponibiliTable.getItems().get(0).getId());

            // 5. Boundary: istanza non iniettata (isStep1() == false && isStep2() == false)
            WizardPrenotazioneController nonIniettato = new WizardPrenotazioneController();
            assertDoesNotThrow(() -> nonIniettato.initialize(null, null));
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

    private static class InMemoryAulaDao implements Dao<Aula, String> {
        private final List<Aula> store = new ArrayList<>();

        @Override
        public void save(Aula entita) {
            store.add(entita);
        }

        @Override
        public void update(Aula entita) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void delete(String id) {
            throw new UnsupportedOperationException();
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
            throw new EntitaNonTrovataException("Prenotazione non trovata: " + id);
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
}

