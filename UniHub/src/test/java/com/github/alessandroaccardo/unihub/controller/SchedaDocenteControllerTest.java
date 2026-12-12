/**
 * @file SchedaDocenteControllerTest.java
 *
 * @brief Suite di unit test Black-Box per il controller JavaFX SchedaDocenteController.
 *
 * @details Verifica il comportamento pubblico di SchedaDocenteController
 * caricando il layout SchedaDocente.fxml tramite FXMLLoader (senza aprire alcuno Stage visibile)
 * e isolando DocenteService e PrenotazioneService tramite stub in memoria dell'interfaccia Dao:
 * - initData(Docente, DocenteService, PrenotazioneService, DocenteController):
 *   1) Docente con tutti i campi valorizzati e foto profilo valida su file temporaneo:
 *      verifica la corretta visualizzazione di nome, cognome, e-mail, dipartimento, descrizione
 *      e il caricamento visibile dell'immagine in fotoProfiloImageView.
 *   2) Docente con campi facoltativi vuoti (dipartimento, descrizione, fotoPath) e con percorso
 *      foto inesistente: verifica i testi di fallback ("Non specificato", "Nessuna descrizione
 *      disponibile.") e l'occultamento di fotoProfiloImageView.
 *   3) Boundary: docente == null su controller FXML (lascia invariati i valori di default "-")
 *      e su istanza non iniettata (nessuna eccezione), oltre a docente != null su istanza
 *      priva di injection FXML (NullPointerException).
 *
 * @see com.github.alessandroaccardo.unihub.controller.SchedaDocenteController
 * @see com.github.alessandroaccardo.unihub.model.Docente
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.controller;

import com.github.alessandroaccardo.unihub.exception.EntitaNonTrovataException;
import com.github.alessandroaccardo.unihub.model.Aula;
import com.github.alessandroaccardo.unihub.model.Docente;
import com.github.alessandroaccardo.unihub.model.Prenotazione;
import com.github.alessandroaccardo.unihub.persistence.Dao;
import com.github.alessandroaccardo.unihub.service.DocenteService;
import com.github.alessandroaccardo.unihub.service.PrenotazioneService;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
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
import javafx.scene.control.TextArea;
import javafx.scene.image.ImageView;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @class SchedaDocenteControllerTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box) per SchedaDocenteController.
 */
public class SchedaDocenteControllerTest {

    private static final String FXML_PATH = "/com/github/alessandroaccardo/unihub/view/SchedaDocente.fxml";
    
    // Immagine PNG 1x1 valida codificata in Base64 per testare il caricamento foto senza dipendenze esterne
    private static final String PNG_1X1_BASE64 = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNk+A8AAQUBAScY42YAAAAASUVORK5CYII=";

    private static boolean toolkitInizializzato = false;

    @TempDir
    Path tempDir;

    private DocenteService docenteService;
    private PrenotazioneService prenotazioneService;
    private SchedaDocenteController controller;
    private Map<String, Object> fxmlNamespace;

    public SchedaDocenteControllerTest() {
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
     * @brief Prepara i servizi con stub DAO in memoria e carica SchedaDocente.fxml senza aprire alcuno Stage.
     */
    @BeforeEach
    public void setUp() throws Exception {
        InMemoryDao<Docente> docenteDaoStub = new InMemoryDao<>();
        InMemoryDao<Aula> aulaDaoStub = new InMemoryDao<>();
        InMemoryDao<Prenotazione> prenotazioneDaoStub = new InMemoryDao<>();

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
        fxmlNamespace = null;
        controller = null;
        prenotazioneService = null;
        docenteService = null;
    }

    /**
     * @brief Verifica initData() su docente completo con foto, campi facoltativi vuoti, foto inesistente e null.
     *
     * @details
     * - Tecniche: Equivalence Testing (docente completo con foto valida vs docente con soli campi obbligatori
     *   vs docente nullo) + Boundary Testing (percorso foto inesistente, istanza non iniettata da FXML).
     * - Partizioni/Confini:
     *   1) Docente == null su controller FXML -> mantiene i valori di default dell'FXML ("-").
     *   2) Docente completo con foto PNG temporanea valida -> popola tutte le etichette, la TextArea
     *      e rende visibile fotoProfiloImageView con l'immagine caricata.
     *   3) Docente con campi facoltativi vuoti e poi con fotoPath inesistente -> mostra i fallback
     *      "Non specificato" e "Nessuna descrizione disponibile." e nasconde fotoProfiloImageView.
     *   4) Istanza non iniettata (new SchedaDocenteController()): con docente == null termina senza errori;
     *      con docente != null lancia NullPointerException.
     * - Oracolo: Ogni controllo grafico riflette esattamente i dati o i fallback previsti dalla specifica.
     */
    @Test
    public void testInitData() throws Exception {
        Assumptions.assumeTrue(toolkitInizializzato, "Toolkit JavaFX non disponibile in ambiente headless.");

        final Path fotoValida = creaImmagineTempValida("docente_test.png");
        final Path fotoInesistente = tempDir.resolve("immagine_assente.png");

        runOnFxThreadAndWait(() -> {
            Label nomeValueLabel = (Label) fxmlNamespace.get("nomeValueLabel");
            Label cognomeValueLabel = (Label) fxmlNamespace.get("cognomeValueLabel");
            Label emailValueLabel = (Label) fxmlNamespace.get("emailValueLabel");
            Label dipartimentoValueLabel = (Label) fxmlNamespace.get("dipartimentoValueLabel");
            TextArea descrizioneArea = (TextArea) fxmlNamespace.get("descrizioneArea");
            ImageView fotoProfiloImageView = (ImageView) fxmlNamespace.get("fotoProfiloImageView");

            // 1. Boundary: docente == null lascia invariati i valori di default FXML
            assertDoesNotThrow(() -> controller.initData(null, docenteService, prenotazioneService, null));
            assertEquals("-", nomeValueLabel.getText());
            assertEquals("-", cognomeValueLabel.getText());
            assertEquals("-", emailValueLabel.getText());

            // 2. Classe valida: docente completo con immagine profilo valida
            Docente completo = new Docente(
                    "Mario",
                    "Rossi",
                    "m.rossi@unisa.it",
                    "DIEM",
                    "Docente di Ingegneria del Software",
                    fotoValida.toAbsolutePath().toString()
            );
            controller.initData(completo, docenteService, prenotazioneService, null);

            assertEquals("Mario", nomeValueLabel.getText());
            assertEquals("Rossi", cognomeValueLabel.getText());
            assertEquals("m.rossi@unisa.it", emailValueLabel.getText());
            assertEquals("DIEM", dipartimentoValueLabel.getText());
            assertEquals("Docente di Ingegneria del Software", descrizioneArea.getText());
            assertTrue(fotoProfiloImageView.isVisible());
            assertNotNull(fotoProfiloImageView.getImage());
            assertFalse(fotoProfiloImageView.getImage().isError());

            // 3. Classe valida / Boundary: campi facoltativi vuoti -> fallback e foto nascosta
            Docente soloObbligatori = new Docente("Anna", "Bianchi", "a.bianchi@unisa.it");
            controller.initData(soloObbligatori, docenteService, prenotazioneService, null);

            assertEquals("Anna", nomeValueLabel.getText());
            assertEquals("Bianchi", cognomeValueLabel.getText());
            assertEquals("a.bianchi@unisa.it", emailValueLabel.getText());
            assertEquals("Non specificato", dipartimentoValueLabel.getText());
            assertEquals("Nessuna descrizione disponibile.", descrizioneArea.getText());
            assertFalse(fotoProfiloImageView.isVisible());
            assertNull(fotoProfiloImageView.getImage());

            // Boundary: percorso foto non esistente su disco -> foto nascosta in sicurezza
            Docente conFotoAssente = new Docente(
                    "Luigi", "Verdi", "l.verdi@unisa.it", "DI", "", fotoInesistente.toAbsolutePath().toString()
            );
            controller.initData(conFotoAssente, docenteService, prenotazioneService, null);
            assertEquals("DI", dipartimentoValueLabel.getText());
            assertEquals("Nessuna descrizione disponibile.", descrizioneArea.getText());
            assertFalse(fotoProfiloImageView.isVisible());
            assertNull(fotoProfiloImageView.getImage());

            // 4. Boundary: controller privo di injection FXML
            SchedaDocenteController nonIniettato = new SchedaDocenteController();
            assertDoesNotThrow(() -> nonIniettato.initData(null, null, null, null));
            assertThrows(NullPointerException.class,
                    () -> nonIniettato.initData(completo, docenteService, prenotazioneService, null));
        });
    }

    /* -------------------- HELPER IMMAGINE E FX THREAD -------------------- */

    private Path creaImmagineTempValida(String nomeFile) throws IOException {
        Path file = tempDir.resolve(nomeFile);
        byte[] pngBytes = Base64.getDecoder().decode(PNG_1X1_BASE64);
        Files.write(file, pngBytes);
        return file;
    }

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