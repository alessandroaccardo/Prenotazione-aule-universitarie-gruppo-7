/**
 * @file AggiungiModificaDocenteControllerTest.java
 *
 * @brief Suite di unit test Black-Box per il controller JavaFX AggiungiModificaDocenteController.
 *
 * @details Verifica il comportamento pubblico di AggiungiModificaDocenteController su JDK 8 / JavaFX 8
 * caricando il layout FXML reale tramite FXMLLoader (senza aprire alcuno Stage visibile) e isolando
 * DocenteService tramite uno stub in memoria dell'interfaccia Dao:
 * - initData(DocenteService, Docente, DocenteController):
 *   1) Modalità inserimento (docenteDaModificare == null): testo pulsante "CONFERMA", campo e-mail
 *      abilitato, etichetta file impostata a "Nessun file selezionato", pulsante conferma disabilitato
 *      a campi vuoti e abilitato solo quando nome, cognome e prefisso e-mail validi e non duplicati.
 *   2) Modalità modifica (docenteDaModificare != null): testo pulsante "SALVA", precompilazione
 *      dei campi (incluso stripping di "@unisa.it" dal prefisso e-mail ed estrazione del nome file
 *      dal percorso foto), campo e-mail disabilitato e pulsante salvataggio abilitato.
 *   3) Boundary: docenteService == null -> pulsante conferma disabilitato in sicurezza.
 * - richiediChiusuraConConferma(): annotato con @Disabled in quanto mostra un Alert.showAndWait()
 *   bloccante che richiederebbe interazione manuale dell'utente (verificato nei test di sistema).
 *
 * @see com.github.alessandroaccardo.unihub.controller.AggiungiModificaDocenteController
 * @see com.github.alessandroaccardo.unihub.service.DocenteService
 */
package com.github.alessandroaccardo.unihub.controller;

import com.github.alessandroaccardo.unihub.exception.EntitaNonTrovataException;
import com.github.alessandroaccardo.unihub.model.Docente;
import com.github.alessandroaccardo.unihub.persistence.Dao;
import com.github.alessandroaccardo.unihub.service.DocenteService;
import java.awt.GraphicsEnvironment;
import java.net.URL;
import java.util.ArrayList;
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
import javafx.scene.control.TextArea;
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
 * @class AggiungiModificaDocenteControllerTest
 *
 * @brief Classe di test JUnit 5 per AggiungiModificaDocenteController (JDK 8 / JavaFX 8).
 */
public class AggiungiModificaDocenteControllerTest {

    private static final String FXML_PATH = "/com/github/alessandroaccardo/unihub/view/AggiungiModificaDocente.fxml";
    private static boolean toolkitInizializzato = false;

    private InMemoryDocenteDao docenteDaoStub;
    private DocenteService docenteService;
    private AggiungiModificaDocenteController controller;
    private Map<String, Object> fxmlNamespace;

    public AggiungiModificaDocenteControllerTest() {
    }

    /**
     * @brief Inizializza il JavaFX Toolkit in modo compatibile con JDK 8 tramite JFXPanel.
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
     * @brief Carica AggiungiModificaDocente.fxml (senza aprire Stage) e prepara DocenteService con stub DAO.
     */
    @BeforeEach
    public void setUp() throws Exception {
        docenteDaoStub = new InMemoryDocenteDao();
        docenteDaoStub.save(new Docente("Mario", "Rossi", "m.rossi@unisa.it", "DIEM", "Docente di ruolo", ""));
        docenteService = new DocenteService(docenteDaoStub);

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
        docenteService = null;
        docenteDaoStub = null;
    }

    /**
     * @brief Verifica initData() in modalità inserimento, modalità modifica e con servizio nullo.
     *
     * @details
     * - Tecniche: Equivalence Testing (inserimento vs modifica vs servizio nullo)
     *   + Boundary Testing (validazione live campi obbligatori, e-mail duplicata, stripping @unisa.it).
     * - Partizioni/Confini:
     *   1) Modalità inserimento (docenteDaModificare == null): pulsante "CONFERMA" inizialmente disabilitato,
     *      emailPrefixField abilitato; inserendo dati validi si abilita, con e-mail già esistente ("m.rossi")
     *      si disabilita mostrando l'errore inline.
     *   2) Modalità modifica (docenteDaModificare != null): pulsante "SALVA" abilitato, campi precompilati,
     *      emailPrefixField valorizzato senza "@unisa.it" e disabilitato, nome file foto estratto dal path.
     *   3) Boundary: initData(null, null, null) -> pulsante disabilitato senza eccezioni.
     * - Oracolo: Tutti i controlli FXML assumono lo stato e il testo attesi in ciascuna modalità.
     */
    @Test
    public void testInitData() throws Exception {
        Assumptions.assumeTrue(toolkitInizializzato, "Toolkit JavaFX non disponibile in ambiente headless.");

        runOnFxThreadAndWait(() -> {
            TextField nomeField = (TextField) fxmlNamespace.get("nomeField");
            TextField cognomeField = (TextField) fxmlNamespace.get("cognomeField");
            TextField emailPrefixField = (TextField) fxmlNamespace.get("emailPrefixField");
            TextField dipartimentoField = (TextField) fxmlNamespace.get("dipartimentoField");
            TextArea descrizioneArea = (TextArea) fxmlNamespace.get("descrizioneArea");
            Label nomeFileLabel = (Label) fxmlNamespace.get("nomeFileLabel");
            Label emailErrorLabel = (Label) fxmlNamespace.get("emailErrorLabel");
            Button confermaButton = (Button) fxmlNamespace.get("confermaButton");

            // 1. Modalità inserimento (docenteDaModificare == null)
            controller.initData(docenteService, null, null);
            assertEquals("CONFERMA", confermaButton.getText());
            assertFalse(emailPrefixField.isDisabled());
            assertEquals("Nessun file selezionato", nomeFileLabel.getText());
            assertTrue(confermaButton.isDisabled());

            // Validazione live: input validi abilitano il pulsante
            nomeField.setText("Luigi");
            cognomeField.setText("Bianchi");
            emailPrefixField.setText("l.bianchi");
            assertFalse(confermaButton.isDisabled());
            assertFalse(emailErrorLabel.isVisible());

            // Boundary: e-mail già presente in archivio disabilita conferma e mostra errore inline
            emailPrefixField.setText("m.rossi");
            assertTrue(confermaButton.isDisabled());
            assertTrue(emailErrorLabel.isVisible());
            assertEquals("Docente già presente nel sistema", emailErrorLabel.getText());

            // 2. Modalità modifica (docenteDaModificare != null)
            Docente daModificare = new Docente(
                    "Mario", "Rossi", "m.rossi@unisa.it", "DIEM", "Descrizione prova", "/tmp/foto_rossi.png"
            );
            controller.initData(docenteService, daModificare, null);
            assertEquals("SALVA", confermaButton.getText());
            assertTrue(emailPrefixField.isDisabled());
            assertEquals("Mario", nomeField.getText());
            assertEquals("Rossi", cognomeField.getText());
            assertEquals("m.rossi", emailPrefixField.getText());
            assertEquals("DIEM", dipartimentoField.getText());
            assertEquals("Descrizione prova", descrizioneArea.getText());
            assertEquals("foto_rossi.png", nomeFileLabel.getText());
            assertFalse(confermaButton.isDisabled());

            // 3. Boundary: docenteService nullo
            controller.initData(null, null, null);
            assertTrue(confermaButton.isDisabled());
        });
    }

    /**
     * @brief Verifica di richiediChiusuraConConferma() (disabilitato nei test automatici).
     *
     * @details Il metodo crea direttamente un Alert JavaFX bloccante tramite showAndWait() che richiede
     * interazione manuale dell'utente e su JDK 8 non è intercettato senza API interne o refactoring.
     * Il comportamento è verificato manualmente nei test di sistema.
     */
    @Disabled("Mostra un Alert.showAndWait() bloccante che richiede interazione utente manuale.")
    @Test
    public void testRichiediChiusuraConConferma() {
        // Verificato manualmente nei test di sistema (UC2 / UC3 - annullamento operazione).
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
}