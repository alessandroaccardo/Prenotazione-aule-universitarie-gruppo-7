/**
 * @file SchedaAulaControllerTest.java
 *
 * @brief Suite di unit test Black-Box per il controller JavaFX SchedaAulaController.
 *
 * @details Verifica il comportamento pubblico di SchedaAulaController
 * caricando il layout SchedaAula.fxml tramite FXMLLoader (senza aprire alcuno Stage visibile)
 * e isolando AulaService, StrutturaService e PrenotazioneService tramite stub in memoria di Dao:
 * - initData(Aula, AulaService, StrutturaService, PrenotazioneService, AulaController):
 *   1) Boundary: aula == null su controller FXML (lascia invariati i valori iniziali vuoti
 *      dei TextField e le CheckBox deselezionate).
 *   2) Classe valida (aula agibile con dotazioni parziali): verifica il popolamento di
 *      campusField, edificioField, pianoField, nomeField, idField, capienzaField e la
 *      selezione coerente di proiettoreCheckBox, preseElettricheCheckBox, impiantoAudioCheckBox
 *      e inagibileCheckBox (false).
 *   3) Classe valida / Boundary (aula inagibile senza dotazioni): verifica l'aggiornamento
 *      dei campi, la deselezione di tutte le strumentazioni e l'attivazione di inagibileCheckBox (true).
 *   4) Boundary: istanza priva di injection FXML (new SchedaAulaController()): con aula == null
 *      termina senza errori; con aula != null solleva NullPointerException.
 *
 * @see com.github.alessandroaccardo.unihub.controller.SchedaAulaController
 * @see com.github.alessandroaccardo.unihub.model.Aula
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
import com.github.alessandroaccardo.unihub.service.PrenotazioneService;
import com.github.alessandroaccardo.unihub.service.StrutturaService;
import java.awt.GraphicsEnvironment;
import java.net.URL;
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
import javafx.scene.control.CheckBox;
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
 * @class SchedaAulaControllerTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box) per SchedaAulaController.
 */
public class SchedaAulaControllerTest {

    private static final String FXML_PATH = "/com/github/alessandroaccardo/unihub/view/SchedaAula.fxml";
    private static boolean toolkitInizializzato = false;

    private Campus campusFisciano;
    private Edificio edificioF;
    private Piano pianoTerra;

    private AulaService aulaService;
    private StrutturaService strutturaService;
    private PrenotazioneService prenotazioneService;

    private SchedaAulaController controller;
    private Map<String, Object> fxmlNamespace;

    public SchedaAulaControllerTest() {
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
     * @brief Prepara i servizi con stub DAO in memoria e carica SchedaAula.fxml senza aprire alcuno Stage.
     */
    @BeforeEach
    public void setUp() throws Exception {
        campusFisciano = new Campus("Fisciano");
        edificioF = new Edificio("Edificio F");
        pianoTerra = new Piano("Piano Terra");
        edificioF.addPiano(pianoTerra);
        campusFisciano.addEdificio(edificioF);

        InMemoryDao<Aula> aulaDaoStub = new InMemoryDao<>();
        InMemoryDao<Campus> strutturaDaoStub = new InMemoryDao<>();
        InMemoryDao<Docente> docenteDaoStub = new InMemoryDao<>();
        InMemoryDao<Prenotazione> prenotazioneDaoStub = new InMemoryDao<>();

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
        fxmlNamespace = null;
        controller = null;
        prenotazioneService = null;
        strutturaService = null;
        aulaService = null;
        pianoTerra = null;
        edificioF = null;
        campusFisciano = null;
    }

    /**
     * @brief Verifica initData() su aula nulla, aula agibile con dotazioni, aula inagibile e istanza non iniettata.
     *
     * @details
     * - Tecniche: Equivalence Testing (aula agibile con dotazioni vs aula inagibile senza dotazioni
     *   vs aula null) + Boundary Testing (istanza non iniettata da FXML).
     * - Partizioni/Confini:
     *   1) initData(null, ...) su controller FXML -> i campi testuali restano vuoti ("") e tutte
     *      le checkbox restano deselezionate.
     *   2) Aula agibile con PROIETTORE e PRESE_ELETTRICHE -> TextField compilati, checkbox
     *      corrispondenti selezionate, impiantoAudioCheckBox e inagibileCheckBox a false.
     *   3) Aula inagibile senza strumentazioni -> campi aggiornati, strumentazioni a false
     *      e inagibileCheckBox a true.
     *   4) Istanza non iniettata (new SchedaAulaController()): con aula == null non lancia eccezioni;
     *      con aula != null solleva NullPointerException.
     * - Oracolo: Ogni TextField e CheckBox rispecchia esattamente lo stato dell'istanza Aula passata.
     */
    @Test
    public void testInitData() throws Exception {
        Assumptions.assumeTrue(toolkitInizializzato, "Toolkit JavaFX non disponibile in ambiente headless.");

        runOnFxThreadAndWait(() -> {
            TextField campusField = (TextField) fxmlNamespace.get("campusField");
            TextField edificioField = (TextField) fxmlNamespace.get("edificioField");
            TextField pianoField = (TextField) fxmlNamespace.get("pianoField");
            TextField nomeField = (TextField) fxmlNamespace.get("nomeField");
            TextField idField = (TextField) fxmlNamespace.get("idField");
            TextField capienzaField = (TextField) fxmlNamespace.get("capienzaField");
            CheckBox proiettoreCheckBox = (CheckBox) fxmlNamespace.get("proiettoreCheckBox");
            CheckBox preseElettricheCheckBox = (CheckBox) fxmlNamespace.get("preseElettricheCheckBox");
            CheckBox impiantoAudioCheckBox = (CheckBox) fxmlNamespace.get("impiantoAudioCheckBox");
            CheckBox inagibileCheckBox = (CheckBox) fxmlNamespace.get("inagibileCheckBox");

            // 1. Boundary: aula == null lascia invariati i valori iniziali dell'FXML
            assertDoesNotThrow(() -> controller.initData(null, aulaService, strutturaService, prenotazioneService, null));
            assertEquals("", campusField.getText());
            assertEquals("", nomeField.getText());
            assertEquals("", idField.getText());
            assertFalse(proiettoreCheckBox.isSelected());
            assertFalse(inagibileCheckBox.isSelected());

            // 2. Classe valida: aula agibile con due strumentazioni
            Aula aulaAgibile = new Aula(
                    campusFisciano,
                    edificioF,
                    pianoTerra,
                    "Aula P1",
                    "F3-P1-A01",
                    120,
                    EnumSet.of(Strumentazione.PROIETTORE, Strumentazione.PRESE_ELETTRICHE),
                    true
            );
            controller.initData(aulaAgibile, aulaService, strutturaService, prenotazioneService, null);

            assertEquals("Fisciano", campusField.getText());
            assertEquals("Edificio F", edificioField.getText());
            assertEquals("Piano Terra", pianoField.getText());
            assertEquals("Aula P1", nomeField.getText());
            assertEquals("F3-P1-A01", idField.getText());
            assertEquals("120", capienzaField.getText());
            assertTrue(proiettoreCheckBox.isSelected());
            assertTrue(preseElettricheCheckBox.isSelected());
            assertFalse(impiantoAudioCheckBox.isSelected());
            assertFalse(inagibileCheckBox.isSelected());

            // 3. Classe valida / Boundary: aula inagibile e senza dotazioni strumentali
            Aula aulaInagibile = new Aula(
                    campusFisciano,
                    edificioF,
                    pianoTerra,
                    "Aula S1",
                    "F3-S1-A02",
                    45,
                    EnumSet.noneOf(Strumentazione.class),
                    false
            );
            controller.initData(aulaInagibile, aulaService, strutturaService, prenotazioneService, null);

            assertEquals("Aula S1", nomeField.getText());
            assertEquals("F3-S1-A02", idField.getText());
            assertEquals("45", capienzaField.getText());
            assertFalse(proiettoreCheckBox.isSelected());
            assertFalse(preseElettricheCheckBox.isSelected());
            assertFalse(impiantoAudioCheckBox.isSelected());
            assertTrue(inagibileCheckBox.isSelected());

            // 4. Boundary: controller privo di injection FXML
            SchedaAulaController nonIniettato = new SchedaAulaController();
            assertDoesNotThrow(() -> nonIniettato.initData(null, null, null, null, null));
            assertThrows(NullPointerException.class,
                    () -> nonIniettato.initData(aulaAgibile, aulaService, strutturaService, prenotazioneService, null));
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
}
