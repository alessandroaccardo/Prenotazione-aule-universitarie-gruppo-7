/**
 * @file PrenotazioneControllerTest.java
 *
 * @brief Suite di unit test Black-Box per il controller JavaFX PrenotazioneController.
 *
 * @details Verifica il comportamento pubblico di PrenotazioneController
 * caricando il layout Prenotazione.fxml tramite FXMLLoader (senza aprire alcuno Stage visibile)
 * e isolando PrenotazioneService, AulaService e DocenteService tramite stub in memoria di Dao:
 * - setServices(...): ordinamento cronologico iniziale della TableView, abilitazione di
 *   addButton solo in presenza di almeno un docente e un'aula agibile, disabilitazione con
 *   servizi nulli o assenza di aule agibili.
 * - initialize(URL, ResourceBundle): configurazione delle 7 CellValueFactory e relativa
 *   formattazione, placeholder dedicato, popolamento fasce orarie (08:00 - 18:30), sblocco
 *   dinamico di oraFineFilterComboBox, filtraggio combinato (aula, docente, data, fascia oraria)
 *   e verifica su istanza non iniettata (NullPointerException).
 * - refreshTable(): aggiornamento cronologico dell'agenda dopo l'inserimento di una nuova
 *   prenotazione e comportamento null-safe quando prenotazioneService è nullo.
 *
 * @see com.github.alessandroaccardo.unihub.controller.PrenotazioneController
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
import com.github.alessandroaccardo.unihub.model.Operatore;
import com.github.alessandroaccardo.unihub.model.Piano;
import com.github.alessandroaccardo.unihub.model.Prenotazione;
import com.github.alessandroaccardo.unihub.model.Strumentazione;
import com.github.alessandroaccardo.unihub.model.TipoAttivita;
import com.github.alessandroaccardo.unihub.persistence.Dao;
import com.github.alessandroaccardo.unihub.service.AulaService;
import com.github.alessandroaccardo.unihub.service.DocenteService;
import com.github.alessandroaccardo.unihub.service.OperatoreService;
import com.github.alessandroaccardo.unihub.service.PrenotazioneService;
import java.awt.GraphicsEnvironment;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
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
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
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
 * @class PrenotazioneControllerTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box) per PrenotazioneController.
 */
public class PrenotazioneControllerTest {

    private static final String FXML_PATH = "/com/github/alessandroaccardo/unihub/view/Prenotazione.fxml";
    private static boolean toolkitInizializzato = false;

    private Aula aulaF1;
    private Aula aulaB2;
    private Docente docenteRossi;
    private Docente docenteBianchi;

    private PrenotazioneService prenotazioneService;
    private AulaService aulaService;
    private DocenteService docenteService;

    private PrenotazioneController controller;
    private Map<String, Object> fxmlNamespace;

    public PrenotazioneControllerTest() {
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
     * @brief Prepara la sessione operatore, gli stub DAO in memoria e carica Prenotazione.fxml.
     */
    @BeforeEach
    public void setUp() throws Exception {
        OperatoreService opService = OperatoreService.getInstance();
        opService.logout();
        String hash = opService.hashPassword("password123");
        opService.init(new InMemoryOperatoreDao(new Operatore("segreteria", hash)));
        opService.login("segreteria", "password123");

        Campus campusFisciano = new Campus("Fisciano");
        Edificio edificioF = new Edificio("Edificio F");
        Piano pianoTerra = new Piano("Piano Terra");
        edificioF.addPiano(pianoTerra);
        campusFisciano.addEdificio(edificioF);

        aulaF1 = new Aula(campusFisciano, edificioF, pianoTerra, "Aula F1", "F1-01", 120,
                EnumSet.of(Strumentazione.PROIETTORE), true);
        aulaB2 = new Aula(campusFisciano, edificioF, pianoTerra, "Aula B2", "B2-01", 80,
                EnumSet.noneOf(Strumentazione.class), true);

        docenteRossi = new Docente("Mario", "Rossi", "m.rossi@unisa.it");
        docenteBianchi = new Docente("Anna", "Bianchi", "a.bianchi@unisa.it");

        InMemoryAulaDao aulaDaoStub = new InMemoryAulaDao();
        aulaDaoStub.save(aulaF1);
        aulaDaoStub.save(aulaB2);

        InMemoryDocenteDao docenteDaoStub = new InMemoryDocenteDao();
        docenteDaoStub.save(docenteRossi);
        docenteDaoStub.save(docenteBianchi);

        // Inserimento intenzionalmente non ordinato per verificare l'ordinamento cronologico in agenda
        InMemoryPrenotazioneDao prenotazioneDaoStub = new InMemoryPrenotazioneDao();
        prenotazioneDaoStub.save(new Prenotazione(
                aulaB2, docenteBianchi, TipoAttivita.ESAME, "Analisi I", "PREN_2",
                LocalDate.of(2027, 5, 11), LocalTime.of(14, 0), LocalTime.of(16, 0)
        ));
        prenotazioneDaoStub.save(new Prenotazione(
                aulaF1, docenteRossi, TipoAttivita.LEZIONE, "Ingegneria del Software", "PREN_1",
                LocalDate.of(2027, 5, 10), LocalTime.of(9, 0), LocalTime.of(11, 0)
        ));

        aulaService = new AulaService(aulaDaoStub);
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
        aulaService = null;
        docenteBianchi = null;
        docenteRossi = null;
        aulaB2 = null;
        aulaF1 = null;
    }

    /**
     * @brief Verifica setServices() su ordinamento agenda, abilitazione addButton e casi limite.
     *
     * @details
     * - Tecniche: Equivalence Testing (servizi validi con docenti e aule agibili vs solo aule inagibili)
     *   + Boundary Testing (passaggio di riferimenti null al setter).
     * - Partizioni/Confini:
     *   1) setServices(prenotazioneService, aulaService, docenteService, null) -> carica le 2 prenotazioni
     *      ordinate cronologicamente (PREN_1 prima di PREN_2) e abilita addButton.
     *   2) AulaService contenente solo un'aula inagibile -> addButton disabilitato.
     *   3) setServices(null, null, null, null) -> addButton disabilitato senza eccezioni.
     * - Oracolo: La TableView rispetta l'ordine cronologico e addButton riflette le precondizioni UC10.
     */
    @Test
    @SuppressWarnings("unchecked")
    public void testSetServices() throws Exception {
        Assumptions.assumeTrue(toolkitInizializzato, "Toolkit JavaFX non disponibile in ambiente headless.");

        runOnFxThreadAndWait(() -> {
            Button addButton = (Button) fxmlNamespace.get("addButton");
            TableView<Prenotazione> prenotazioniTable = (TableView<Prenotazione>) fxmlNamespace.get("prenotazioniTable");

            // 1. Classe valida: agenda ordinata cronologicamente e bottone Aggiungi abilitato
            controller.setServices(prenotazioneService, aulaService, docenteService, null);
            assertFalse(addButton.isDisabled());
            assertEquals(2, prenotazioniTable.getItems().size());
            assertEquals("PREN_1", prenotazioniTable.getItems().get(0).getId());
            assertEquals("PREN_2", prenotazioniTable.getItems().get(1).getId());

            // 2. Boundary: nessuna aula agibile -> bottone Aggiungi disabilitato
            InMemoryAulaDao soloInagibiliDao = new InMemoryAulaDao();
            soloInagibiliDao.save(new Aula(
                    aulaF1.getCampus(), aulaF1.getEdificio(), aulaF1.getPiano(),
                    "Aula Inagibile", "INAG-01", 30, EnumSet.noneOf(Strumentazione.class), false
            ));
            AulaService aulaInagibileService = new AulaService(soloInagibiliDao);
            controller.setServices(prenotazioneService, aulaInagibileService, docenteService, null);
            assertTrue(addButton.isDisabled());

            // 3. Boundary: servizi nulli -> bottone Aggiungi disabilitato senza eccezioni
            assertDoesNotThrow(() -> controller.setServices(null, null, null, null));
            assertTrue(addButton.isDisabled());
        });
    }

    /**
     * @brief Verifica initialize() su colonne, fasce orarie, filtri combinati e istanza non iniettata.
     *
     * @details
     * - Tecniche: Equivalence Testing (filtri per aula, docente, data, ora con e senza riscontri)
     *   + Boundary Testing (stato iniziale oraFineFilterComboBox disabilitata, intervallo 08:00-18:30,
     *   azzeramento ora inizio, istanza new PrenotazioneController() priva di injection FXML).
     * - Partizioni/Confini:
     *   1) Stato iniziale post-load: 7 CellValueFactory configurate e formattazione attesa,
     *      placeholder impostato, oraInizioFilterComboBox popolata (22 slot: 08:00..18:30),
     *      oraFineFilterComboBox disabilitata.
     *   2) Selezione oraInizio = 10:00 -> abilita oraFineFilterComboBox da 10:30 a 19:00;
     *      selezione null -> svuota e disabilita oraFineFilterComboBox.
     *   3) Filtro testuale per aula ("F1-01"), per docente ("Bianchi") e per data (2027-05-11).
     *   4) Filtro senza riscontri ("aula_assente") -> tabella vuota.
     *   5) new PrenotazioneController().initialize(null, null) -> NullPointerException.
     * - Oracolo: Colonne, ComboBox orarie e TableView filtrata rispettano i requisiti UC11.
     */
    @Test
    @SuppressWarnings("unchecked")
    public void testInitialize() throws Exception {
        Assumptions.assumeTrue(toolkitInizializzato, "Toolkit JavaFX non disponibile in ambiente headless.");

        runOnFxThreadAndWait(() -> {
            TextField aulaSearchField = (TextField) fxmlNamespace.get("aulaSearchField");
            TextField docenteSearchField = (TextField) fxmlNamespace.get("docenteSearchField");
            DatePicker dataFilterPicker = (DatePicker) fxmlNamespace.get("dataFilterPicker");
            ComboBox<LocalTime> oraInizioFilterComboBox = (ComboBox<LocalTime>) fxmlNamespace.get("oraInizioFilterComboBox");
            ComboBox<LocalTime> oraFineFilterComboBox = (ComboBox<LocalTime>) fxmlNamespace.get("oraFineFilterComboBox");
            TableView<Prenotazione> prenotazioniTable = (TableView<Prenotazione>) fxmlNamespace.get("prenotazioniTable");

            TableColumn<Prenotazione, String> dataColumn = (TableColumn<Prenotazione, String>) fxmlNamespace.get("dataColumn");
            TableColumn<Prenotazione, String> oraInizioColumn = (TableColumn<Prenotazione, String>) fxmlNamespace.get("oraInizioColumn");
            TableColumn<Prenotazione, String> oraFineColumn = (TableColumn<Prenotazione, String>) fxmlNamespace.get("oraFineColumn");
            TableColumn<Prenotazione, String> nomeAulaColumn = (TableColumn<Prenotazione, String>) fxmlNamespace.get("nomeAulaColumn");
            TableColumn<Prenotazione, String> idAulaColumn = (TableColumn<Prenotazione, String>) fxmlNamespace.get("idAulaColumn");
            TableColumn<Prenotazione, String> docenteColumn = (TableColumn<Prenotazione, String>) fxmlNamespace.get("docenteColumn");
            TableColumn<Prenotazione, String> attivitaColumn = (TableColumn<Prenotazione, String>) fxmlNamespace.get("attivitaColumn");

            // 1. Verifica configurazione iniziale colonne, placeholder e fasce orarie
            assertTrue(prenotazioniTable.getPlaceholder() instanceof Label);
            assertEquals("Nessuna prenotazione corrispondente ai criteri di ricerca",
                    ((Label) prenotazioniTable.getPlaceholder()).getText());
            assertTrue(oraFineFilterComboBox.isDisabled());
            assertEquals(22, oraInizioFilterComboBox.getItems().size());
            assertEquals(LocalTime.of(8, 0), oraInizioFilterComboBox.getItems().get(0));
            assertEquals(LocalTime.of(18, 30), oraInizioFilterComboBox.getItems().get(21));

            controller.setServices(prenotazioneService, aulaService, docenteService, null);
            Prenotazione prima = prenotazioniTable.getItems().get(0);
            assertEquals("10/05/2027", dataColumn.getCellData(prima));
            assertEquals("09:00", oraInizioColumn.getCellData(prima));
            assertEquals("11:00", oraFineColumn.getCellData(prima));
            assertEquals("Aula F1", nomeAulaColumn.getCellData(prima));
            assertEquals("F1-01", idAulaColumn.getCellData(prima));
            assertEquals("Rossi Mario", docenteColumn.getCellData(prima));
            assertEquals("Lezione - Ingegneria del Software", attivitaColumn.getCellData(prima));

            // 2. Sblocco dinamico oraFineFilterComboBox al variare di oraInizioFilterComboBox
            oraInizioFilterComboBox.setValue(LocalTime.of(10, 0));
            assertFalse(oraFineFilterComboBox.isDisabled());
            assertEquals(LocalTime.of(10, 30), oraFineFilterComboBox.getItems().get(0));
            assertEquals(LocalTime.of(19, 0), oraFineFilterComboBox.getItems().get(oraFineFilterComboBox.getItems().size() - 1));

            oraInizioFilterComboBox.setValue(null);
            assertTrue(oraFineFilterComboBox.isDisabled());
            assertTrue(oraFineFilterComboBox.getItems().isEmpty());

            // 3. Filtraggio per aula via evento tastiera
            aulaSearchField.setText("F1-01");
            aulaSearchField.fireEvent(new KeyEvent(KeyEvent.KEY_RELEASED, "", "", KeyCode.ENTER, false, false, false, false));
            assertEquals(1, prenotazioniTable.getItems().size());
            assertEquals("PREN_1", prenotazioniTable.getItems().get(0).getId());

            aulaSearchField.setText("");
            aulaSearchField.fireEvent(new KeyEvent(KeyEvent.KEY_RELEASED, "", "", KeyCode.ENTER, false, false, false, false));
            assertEquals(2, prenotazioniTable.getItems().size());

            // Filtraggio per docente
            docenteSearchField.setText("Bianchi");
            docenteSearchField.fireEvent(new KeyEvent(KeyEvent.KEY_RELEASED, "", "", KeyCode.ENTER, false, false, false, false));
            assertEquals(1, prenotazioniTable.getItems().size());
            assertEquals("PREN_2", prenotazioniTable.getItems().get(0).getId());

            docenteSearchField.setText("");
            docenteSearchField.fireEvent(new KeyEvent(KeyEvent.KEY_RELEASED, "", "", KeyCode.ENTER, false, false, false, false));

            // Filtraggio per data
            dataFilterPicker.setValue(LocalDate.of(2027, 5, 11));
            dataFilterPicker.fireEvent(new ActionEvent());
            assertEquals(1, prenotazioniTable.getItems().size());
            assertEquals("PREN_2", prenotazioniTable.getItems().get(0).getId());
            dataFilterPicker.setValue(null);
            dataFilterPicker.fireEvent(new ActionEvent());

            // 4. Nessun riscontro -> tabella vuota
            aulaSearchField.setText("aula_inesistente");
            aulaSearchField.fireEvent(new KeyEvent(KeyEvent.KEY_RELEASED, "", "", KeyCode.ENTER, false, false, false, false));
            assertTrue(prenotazioniTable.getItems().isEmpty());

            // Re-invocazione diretta su controller iniettato
            assertDoesNotThrow(() -> controller.initialize(null, null));

            // 5. Boundary: istanza priva di injection FXML
            PrenotazioneController nonIniettato = new PrenotazioneController();
            assertThrows(NullPointerException.class, () -> nonIniettato.initialize(null, null));
        });
    }

    /**
     * @brief Verifica refreshTable() su sincronizzazione dopo inserimento e comportamento null-safe.
     *
     * @details
     * - Tecniche: Equivalence Testing (refresh dopo nuovo inserimento in agenda)
     *   + Boundary Testing (refreshTable() con prenotazioneService == null).
     * - Partizioni/Confini:
     *   1) Chiamata su new PrenotazioneController().refreshTable() (prenotazioneService == null) -> nessuna eccezione.
     *   2) Inserimento tramite PrenotazioneService di una prenotazione intermedia cronologicamente
     *      (2027-05-10, 15:00-17:00) e chiamata a refreshTable() -> tabella aggiornata a 3 elementi
     *      nell'ordine cronologico corretto.
     * - Oracolo: La TableView si sincronizza con l'archivio ordinando la nuova prenotazione nella posizione attesa.
     */
    @Test
    @SuppressWarnings("unchecked")
    public void testRefreshTable() throws Exception {
        Assumptions.assumeTrue(toolkitInizializzato, "Toolkit JavaFX non disponibile in ambiente headless.");

        runOnFxThreadAndWait(() -> {
            // 1. Boundary: prenotazioneService non impostato
            PrenotazioneController nonInizializzato = new PrenotazioneController();
            assertDoesNotThrow(nonInizializzato::refreshTable);

            TableView<Prenotazione> prenotazioniTable = (TableView<Prenotazione>) fxmlNamespace.get("prenotazioniTable");
            controller.setServices(prenotazioneService, aulaService, docenteService, null);
            assertEquals(2, prenotazioniTable.getItems().size());

            // 2. Inserimento prenotazione intermedia (10/05/2027 15:00-17:00) e refresh
            Prenotazione inserita = prenotazioneService.addPrenotazioneSingola(
                    "F1-01",
                    "m.rossi@unisa.it",
                    LocalDate.of(2027, 5, 10),
                    LocalTime.of(15, 0),
                    LocalTime.of(17, 0),
                    TipoAttivita.SEMINARIO.name(),
                    "Seminario Architetture"
            );

            controller.refreshTable();
            assertEquals(3, prenotazioniTable.getItems().size());
            assertEquals("PREN_1", prenotazioniTable.getItems().get(0).getId());
            assertEquals(inserita.getId(), prenotazioniTable.getItems().get(1).getId());
            assertEquals("PREN_2", prenotazioniTable.getItems().get(2).getId());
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
            for (Docente d : store) {
                if (d.getEmail().equalsIgnoreCase(id)) {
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
            for (int i = 0; i < store.size(); i++) {
                if (store.get(i).getId().equals(id)) {
                    store.remove(i);
                    return;
                }
            }
            throw new EntitaNonTrovataException("Prenotazione non trovata: " + id);
        }

        @Override
        public Optional<Prenotazione> findById(String id) {
            for (Prenotazione p : store) {
                if (p.getId().equals(id)) {
                    return Optional.of(p);
                }
            }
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
