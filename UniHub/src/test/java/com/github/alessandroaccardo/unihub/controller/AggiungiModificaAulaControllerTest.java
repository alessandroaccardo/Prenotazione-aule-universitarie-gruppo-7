/**
 * @file AggiungiModificaAulaControllerTest.java
 *
 * @brief Suite di unit test Black-Box per il controller JavaFX AggiungiModificaAulaController.
 *
 * @details Verifica il comportamento pubblico di AggiungiModificaAulaController
 * caricando il layout AggiungiModificaAula.fxml tramite FXMLLoader (senza aprire alcuno Stage visibile)
 * e isolando AulaService, StrutturaService e PrenotazioneService tramite stub in memoria di Dao:
 * - initData(4 args): modalità inserimento (titolo "Aggiungi aula", pulsante "CONFERMA", idField
 *   abilitato), sblocco a cascata Campus -> Edificio -> Piano con abilitazione/disabilitazione dei
 *   pulsanti '+'/'-', validazione live su ID duplicato ("Codice aula già esistente") e capienza
 *   non valida ("Capienza non valida"), abilitazione di confermaButton a form valido e boundary
 *   con aulaService == null.
 * - initData(5 args): modalità modifica (titolo "Modifica aula", pulsante "SALVA", idField disabilitato,
 *   precompilazione di strutture, campi, strumentazioni e checkBox inagibile), oltre al boundary su
 *   istanza priva di injection FXML (NullPointerException).
 * - richiediChiusuraConConferma(): annotato con @Disabled perché invoca Alert.showAndWait() bloccante
 *   che richiede interazione manuale dell'operatore (verificato nei test di sistema).
 * - isChiusaPerRimozioneStruttura(): verifica del valore booleano iniziale (false) su nuova istanza
 *   e dopo inizializzazione in modalità inserimento e modifica.
 *
 * @see com.github.alessandroaccardo.unihub.controller.AggiungiModificaAulaController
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
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @class AggiungiModificaAulaControllerTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box) per AggiungiModificaAulaController.
 */
public class AggiungiModificaAulaControllerTest {

    private static final String FXML_PATH = "/com/github/alessandroaccardo/unihub/view/AggiungiModificaAula.fxml";
    private static boolean toolkitInizializzato = false;

    private Campus campusFisciano;
    private Edificio edificioF;
    private Piano pianoTerra;
    private Aula aulaEsistente;

    private AulaService aulaService;
    private StrutturaService strutturaService;
    private PrenotazioneService prenotazioneService;

    private AggiungiModificaAulaController controller;
    private Map<String, Object> fxmlNamespace;

    public AggiungiModificaAulaControllerTest() {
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
     * @brief Prepara la gerarchia strutture, i servizi con stub DAO in memoria e carica AggiungiModificaAula.fxml.
     */
    @BeforeEach
    public void setUp() throws Exception {
        campusFisciano = new Campus("Fisciano");
        edificioF = new Edificio("Edificio F");
        pianoTerra = new Piano("Piano Terra");
        edificioF.addPiano(pianoTerra);
        campusFisciano.addEdificio(edificioF);

        Set<Strumentazione> dotazioni = EnumSet.of(Strumentazione.PROIETTORE, Strumentazione.IMPIANTO_AUDIO);
        aulaEsistente = new Aula(campusFisciano, edificioF, pianoTerra, "Aula F1", "F1-01", 120, dotazioni, false);

        InMemoryStrutturaDao strutturaDaoStub = new InMemoryStrutturaDao();
        strutturaDaoStub.save(campusFisciano);

        InMemoryAulaDao aulaDaoStub = new InMemoryAulaDao();
        aulaDaoStub.save(aulaEsistente);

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
        fxmlNamespace = null;
        controller = null;
        prenotazioneService = null;
        strutturaService = null;
        aulaService = null;
        aulaEsistente = null;
        pianoTerra = null;
        edificioF = null;
        campusFisciano = null;
    }

    /**
     * @brief Verifica initData(4 args) in modalità inserimento, sblocco a cascata e validazione live.
     *
     * @details
     * - Tecniche: Equivalence Testing (form incompleto vs form valido vs aulaService nullo)
     *   + Boundary Testing (sblocco a cascata Campus -> Edificio -> Piano, ID duplicato case-insensitive,
     *   capienza "0", "-5", "abc" vs "80").
     * - Partizioni/Confini:
     *   1) Stato iniziale inserimento: titolo "Aggiungi aula", pulsante "CONFERMA" disabilitato,
     *      idField abilitato, edificioComboBox/pianoComboBox e relativi pulsanti '+'/'-' disabilitati.
     *   2) Selezione a cascata di campusFisciano -> edificioF -> pianoTerra: sblocca progressivamente
     *      ComboBox e pulsanti '+'/'-'.
     *   3) ID già presente ("f1-01") -> idErrorLabel visibile ("Codice aula già esistente") e conferma disabilitato.
     *   4) Capienza invalida ("0", "abc") -> capienzaErrorLabel visibile ("Capienza non valida") e conferma disabilitato.
     *   5) Tutti i campi validi -> nessun errore visibile e confermaButton abilitato.
     *   6) Boundary: initData(null, strutturaService, null, null) -> confermaButton disabilitato senza eccezioni.
     * - Oracolo: Tutti i controlli grafici rispettano esattamente lo stato di abilitazione e i messaggi attesi.
     */
    @Test
    @SuppressWarnings("unchecked")
    public void testInitData_4args() throws Exception {
        Assumptions.assumeTrue(toolkitInizializzato, "Toolkit JavaFX non disponibile in ambiente headless.");

        runOnFxThreadAndWait(() -> {
            Label titoloLabel = (Label) fxmlNamespace.get("titoloLabel");
            ComboBox<Campus> campusComboBox = (ComboBox<Campus>) fxmlNamespace.get("campusComboBox");
            Button removeCampusButton = (Button) fxmlNamespace.get("removeCampusButton");
            ComboBox<Edificio> edificioComboBox = (ComboBox<Edificio>) fxmlNamespace.get("edificioComboBox");
            Button addEdificioButton = (Button) fxmlNamespace.get("addEdificioButton");
            Button removeEdificioButton = (Button) fxmlNamespace.get("removeEdificioButton");
            ComboBox<Piano> pianoComboBox = (ComboBox<Piano>) fxmlNamespace.get("pianoComboBox");
            Button addPianoButton = (Button) fxmlNamespace.get("addPianoButton");
            Button removePianoButton = (Button) fxmlNamespace.get("removePianoButton");
            TextField nomeField = (TextField) fxmlNamespace.get("nomeField");
            TextField idField = (TextField) fxmlNamespace.get("idField");
            Label idErrorLabel = (Label) fxmlNamespace.get("idErrorLabel");
            TextField capienzaField = (TextField) fxmlNamespace.get("capienzaField");
            Label capienzaErrorLabel = (Label) fxmlNamespace.get("capienzaErrorLabel");
            Button confermaButton = (Button) fxmlNamespace.get("confermaButton");

            // 1. Modalità inserimento (4 argomenti, aulaDaModificare == null)
            controller.initData(aulaService, strutturaService, null, null);
            assertEquals("Aggiungi aula", titoloLabel.getText());
            assertEquals("CONFERMA", confermaButton.getText());
            assertFalse(idField.isDisabled());
            assertTrue(confermaButton.isDisabled());

            // Verifica blocco iniziale a cascata delle strutture
            assertTrue(removeCampusButton.isDisabled());
            assertTrue(edificioComboBox.isDisabled());
            assertTrue(addEdificioButton.isDisabled());
            assertTrue(removeEdificioButton.isDisabled());
            assertTrue(pianoComboBox.isDisabled());
            assertTrue(addPianoButton.isDisabled());
            assertTrue(removePianoButton.isDisabled());
            assertEquals(1, campusComboBox.getItems().size());

            // 2. Sblocco a cascata Campus -> Edificio -> Piano
            campusComboBox.setValue(campusFisciano);
            assertFalse(removeCampusButton.isDisabled());
            assertFalse(edificioComboBox.isDisabled());
            assertFalse(addEdificioButton.isDisabled());
            assertTrue(pianoComboBox.isDisabled());

            edificioComboBox.setValue(edificioF);
            assertFalse(removeEdificioButton.isDisabled());
            assertFalse(pianoComboBox.isDisabled());
            assertFalse(addPianoButton.isDisabled());
            assertTrue(removePianoButton.isDisabled());

            pianoComboBox.setValue(pianoTerra);
            assertFalse(removePianoButton.isDisabled());

            // 3. Validazione live: ID duplicato (case-insensitive) e capienza non valida
            nomeField.setText("Aula Nuova");
            idField.setText("f1-01");
            capienzaField.setText("0");
            assertTrue(confermaButton.isDisabled());
            assertTrue(idErrorLabel.isVisible());
            assertEquals("Codice aula già esistente", idErrorLabel.getText());
            assertTrue(capienzaErrorLabel.isVisible());
            assertEquals("Capienza non valida", capienzaErrorLabel.getText());

            capienzaField.setText("abc");
            assertTrue(capienzaErrorLabel.isVisible());

            // 4. Classe valida: dati corretti abilitano confermaButton e nascondono gli errori
            idField.setText("F1-02");
            capienzaField.setText("80");
            assertFalse(idErrorLabel.isVisible());
            assertFalse(capienzaErrorLabel.isVisible());
            assertFalse(confermaButton.isDisabled());

            // 5. Boundary: aulaService nullo -> pulsante conferma disabilitato in sicurezza
            controller.initData(null, strutturaService, null, null);
            assertTrue(confermaButton.isDisabled());
        });
    }

    /**
     * @brief Verifica initData(5 args) in modalità modifica e su istanza priva di injection FXML.
     *
     * @details
     * - Tecniche: Equivalence Testing (modalità modifica con PrenotazioneService)
     *   + Boundary Testing (precompilazione strumentazioni e stato inagibile, istanza non iniettata).
     * - Partizioni/Confini:
     *   1) initData(aulaService, strutturaService, prenotazioneService, aulaEsistente, null):
     *      titolo "Modifica aula", pulsante "SALVA" abilitato, idField disabilitato,
     *      ComboBox e campi testuali precompilati, proiettore e impianto audio selezionati,
     *      prese elettriche deselezionate, inagibileCheckBox selezionato (agibile == false).
     *   2) Riduzione capienza a valore non valido ("-5") in modifica -> disabilita "SALVA".
     *   3) Istanza non iniettata (new AggiungiModificaAulaController()) -> NullPointerException.
     * - Oracolo: Tutti i controlli riflettono esattamente lo stato dell'aula da modificare e i vincoli live.
     */
    @Test
    @SuppressWarnings("unchecked")
    public void testInitData_5args() throws Exception {
        Assumptions.assumeTrue(toolkitInizializzato, "Toolkit JavaFX non disponibile in ambiente headless.");

        runOnFxThreadAndWait(() -> {
            Label titoloLabel = (Label) fxmlNamespace.get("titoloLabel");
            ComboBox<Campus> campusComboBox = (ComboBox<Campus>) fxmlNamespace.get("campusComboBox");
            ComboBox<Edificio> edificioComboBox = (ComboBox<Edificio>) fxmlNamespace.get("edificioComboBox");
            ComboBox<Piano> pianoComboBox = (ComboBox<Piano>) fxmlNamespace.get("pianoComboBox");
            TextField nomeField = (TextField) fxmlNamespace.get("nomeField");
            TextField idField = (TextField) fxmlNamespace.get("idField");
            TextField capienzaField = (TextField) fxmlNamespace.get("capienzaField");
            CheckBox proiettoreCheckBox = (CheckBox) fxmlNamespace.get("proiettoreCheckBox");
            CheckBox preseElettricheCheckBox = (CheckBox) fxmlNamespace.get("preseElettricheCheckBox");
            CheckBox impiantoAudioCheckBox = (CheckBox) fxmlNamespace.get("impiantoAudioCheckBox");
            CheckBox inagibileCheckBox = (CheckBox) fxmlNamespace.get("inagibileCheckBox");
            Button confermaButton = (Button) fxmlNamespace.get("confermaButton");

            // 1. Modalità modifica con 5 argomenti
            controller.initData(aulaService, strutturaService, prenotazioneService, aulaEsistente, null);

            assertEquals("Modifica aula", titoloLabel.getText());
            assertEquals("SALVA", confermaButton.getText());
            assertTrue(idField.isDisabled());
            assertEquals(campusFisciano, campusComboBox.getValue());
            assertEquals(edificioF, edificioComboBox.getValue());
            assertEquals(pianoTerra, pianoComboBox.getValue());
            assertEquals("Aula F1", nomeField.getText());
            assertEquals("F1-01", idField.getText());
            assertEquals("120", capienzaField.getText());
            assertTrue(proiettoreCheckBox.isSelected());
            assertFalse(preseElettricheCheckBox.isSelected());
            assertTrue(impiantoAudioCheckBox.isSelected());
            assertTrue(inagibileCheckBox.isSelected());
            assertFalse(confermaButton.isDisabled());

            // 2. Boundary in modifica: capienza negativa disabilita SALVA
            capienzaField.setText("-5");
            assertTrue(confermaButton.isDisabled());

            // 3. Boundary: controller privo di injection FXML
            AggiungiModificaAulaController nonIniettato = new AggiungiModificaAulaController();
            assertThrows(NullPointerException.class,
                    () -> nonIniettato.initData(aulaService, strutturaService, prenotazioneService, aulaEsistente, null));
        });
    }

    /**
     * @brief Verifica di richiediChiusuraConConferma() (disabilitato nei test automatici).
     *
     * @details Il metodo crea direttamente un Alert JavaFX bloccante tramite showAndWait() che richiede
     * interazione manuale dell'operatore e su JDK 8 non è intercettato senza API interne o refactoring.
     * Il comportamento è verificato manualmente nei test di sistema (UC6 / UC7).
     */
    @Disabled("Mostra un Alert.showAndWait() bloccante che richiede interazione utente manuale.")
    @Test
    public void testRichiediChiusuraConConferma() {
        // Verificato manualmente nei test di sistema (UC6 / UC7 - annullamento inserimento/modifica aula).
    }

    /**
     * @brief Verifica isChiusaPerRimozioneStruttura() su nuova istanza e dopo initData().
     *
     * @details
     * - Tecnica: Equivalence Testing sullo stato del flag di chiusura per rimozione struttura.
     * Partizioni/Confini:
     *   1) Nuova istanza non inizializzata (new AggiungiModificaAulaController()).
     *   2) Controller FXML dopo initData(...) in modalità inserimento e in modalità modifica.
     * - Oracolo: Restituisce false in tutti i casi in cui non è avvenuta una rimozione struttura in modifica.
     */
    @Test
    public void testIsChiusaPerRimozioneStruttura() throws Exception {
        AggiungiModificaAulaController nuovaIstanza = new AggiungiModificaAulaController();
        assertFalse(nuovaIstanza.isChiusaPerRimozioneStruttura());

        Assumptions.assumeTrue(toolkitInizializzato, "Toolkit JavaFX non disponibile in ambiente headless.");

        runOnFxThreadAndWait(() -> {
            controller.initData(aulaService, strutturaService, null, null);
            assertFalse(controller.isChiusaPerRimozioneStruttura());

            controller.initData(aulaService, strutturaService, prenotazioneService, aulaEsistente, null);
            assertFalse(controller.isChiusaPerRimozioneStruttura());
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
            throw new UnsupportedOperationException();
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
}
