/**
 * @file SchedaPrenotazioneControllerTest.java
 *
 * @brief Suite di unit test Black-Box per il controller JavaFX SchedaPrenotazioneController.
 *
 * @details Verifica il comportamento pubblico di SchedaPrenotazioneController
 * caricando il layout SchedaPrenotazione.fxml tramite FXMLLoader (senza aprire alcuno Stage visibile)
 * e isolando PrenotazioneService tramite stub in memoria dell'interfaccia Dao:
 * - initData(Prenotazione, PrenotazioneService, NavbarController):
 *   1) Boundary: prenotazione == null su controller FXML (lascia invariati i valori di default
 *      dell'FXML).
 *   2) Classe valida (prenotazione ricorrente con dati completi): verifica la formattazione di
 *      attività, data (dd/MM/yyyy), orari (HH:mm), testo ricorrenza ("Settimanale (ricorrente)"),
 *      visibilità e gestione layout di lblTitleDataFineRicorrenza / lblDataFineRicorrenza,
 *      dati aula (con "(ID: ...)" e "... posti") e dati docente ("Nome Cognome", e-mail, dipartimento).
 *   3) Classe valida / Boundary (prenotazione singola con dipartimento docente assente): verifica
 *      "Singola (non ricorrente)", occultamento (visible=false, managed=false) della data termine
 *      ricorrenza e fallback "Non specificato" su lblDipartimentoDocente.
 *   4) Boundary: istanza priva di injection FXML (new SchedaPrenotazioneController()): con
 *      prenotazione == null termina senza errori; con prenotazione != null solleva NullPointerException.
 *
 * @see com.github.alessandroaccardo.unihub.controller.SchedaPrenotazioneController
 * @see com.github.alessandroaccardo.unihub.model.Prenotazione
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
import com.github.alessandroaccardo.unihub.model.TipoAttivita;
import com.github.alessandroaccardo.unihub.persistence.Dao;
import com.github.alessandroaccardo.unihub.service.PrenotazioneService;
import java.awt.GraphicsEnvironment;
import java.net.URL;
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
import javafx.scene.control.Label;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @class SchedaPrenotazioneControllerTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box) per SchedaPrenotazioneController.
 */
public class SchedaPrenotazioneControllerTest {

    private static final String FXML_PATH = "/com/github/alessandroaccardo/unihub/view/SchedaPrenotazione.fxml";
    private static boolean toolkitInizializzato = false;

    private Aula aulaF1;
    private PrenotazioneService prenotazioneService;
    private SchedaPrenotazioneController controller;
    private Map<String, Object> fxmlNamespace;

    public SchedaPrenotazioneControllerTest() {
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
     * @brief Prepara le entità di dominio, il servizio con stub DAO in memoria e carica SchedaPrenotazione.fxml.
     */
    @BeforeEach
    public void setUp() throws Exception {
        Campus campusFisciano = new Campus("Fisciano");
        Edificio edificioF = new Edificio("Edificio F");
        Piano pianoTerra = new Piano("Piano Terra");
        edificioF.addPiano(pianoTerra);
        campusFisciano.addEdificio(edificioF);

        aulaF1 = new Aula(
                campusFisciano,
                edificioF,
                pianoTerra,
                "Aula F1",
                "F1-01",
                120,
                EnumSet.of(Strumentazione.PROIETTORE),
                true
        );

        InMemoryDao<Prenotazione> prenotazioneDaoStub = new InMemoryDao<>();
        InMemoryDao<Aula> aulaDaoStub = new InMemoryDao<>();
        InMemoryDao<Docente> docenteDaoStub = new InMemoryDao<>();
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
        aulaF1 = null;
    }

    /**
     * @brief Verifica initData() su prenotazione nulla, ricorrente, singola con fallback e istanza non iniettata.
     *
     * @details
     * - Tecniche: Equivalence Testing (prenotazione ricorrente completa vs prenotazione singola con
     *   dipartimento docente assente vs prenotazione null) + Boundary Testing (visibilità/gestione
     *   dei controlli di termine ricorrenza, istanza priva di injection FXML).
     * - Partizioni/Confini:
     *   1) initData(null, prenotazioneService, null) su controller FXML -> mantiene i valori di default
     *      dell'FXML ("-", "--:--", "(ID: -)", "Singola (non ricorrente)").
     *   2) Prenotazione ricorrente completa -> popola tutte le etichette e rende visibile e gestita
     *      la data di termine serie formattata dd/MM/yyyy.
     *   3) Prenotazione singola con docente privo di dipartimento -> nasconde la riga data termine
     *      ricorrenza (visible=false, managed=false) e mostra "Non specificato" come dipartimento.
     *   4) Controller non iniettato (new SchedaPrenotazioneController()): con null non solleva eccezioni;
     *      con prenotazione valorizzata solleva NullPointerException.
     * - Oracolo: Tutti i controlli grafici rispecchiano esattamente stato, formattazione e visibilità attesi.
     */
    @Test
    public void testInitData() throws Exception {
        Assumptions.assumeTrue(toolkitInizializzato, "Toolkit JavaFX non disponibile in ambiente headless.");

        runOnFxThreadAndWait(() -> {
            Label lblTipoAttivita = (Label) fxmlNamespace.get("lblTipoAttivita");
            Label lblNomeAttivita = (Label) fxmlNamespace.get("lblNomeAttivita");
            Label lblData = (Label) fxmlNamespace.get("lblData");
            Label lblOraInizio = (Label) fxmlNamespace.get("lblOraInizio");
            Label lblOraFine = (Label) fxmlNamespace.get("lblOraFine");
            Label lblRicorrenza = (Label) fxmlNamespace.get("lblRicorrenza");
            Label lblTitleDataFineRicorrenza = (Label) fxmlNamespace.get("lblTitleDataFineRicorrenza");
            Label lblDataFineRicorrenza = (Label) fxmlNamespace.get("lblDataFineRicorrenza");
            Label lblNomeAula = (Label) fxmlNamespace.get("lblNomeAula");
            Label lblIdAula = (Label) fxmlNamespace.get("lblIdAula");
            Label lblCampusAula = (Label) fxmlNamespace.get("lblCampusAula");
            Label lblEdificioAula = (Label) fxmlNamespace.get("lblEdificioAula");
            Label lblPianoAula = (Label) fxmlNamespace.get("lblPianoAula");
            Label lblCapienzaAula = (Label) fxmlNamespace.get("lblCapienzaAula");
            Label lblNomeCognomeDocente = (Label) fxmlNamespace.get("lblNomeCognomeDocente");
            Label lblEmailDocente = (Label) fxmlNamespace.get("lblEmailDocente");
            Label lblDipartimentoDocente = (Label) fxmlNamespace.get("lblDipartimentoDocente");

            // 1. Boundary: prenotazione == null lascia invariati i valori di default dell'FXML
            assertDoesNotThrow(() -> controller.initData(null, prenotazioneService, null));
            assertEquals("-", lblTipoAttivita.getText());
            assertEquals("--:--", lblOraInizio.getText());
            assertEquals("(ID: -)", lblIdAula.getText());
            assertEquals("Singola (non ricorrente)", lblRicorrenza.getText());

            // 2. Classe valida: prenotazione ricorrente con dati completi
            Docente docenteCompleto = new Docente(
                    "Mario", "Rossi", "m.rossi@unisa.it", "DIEM", "Descrizione", ""
            );
            Prenotazione ricorrente = new Prenotazione(
                    aulaF1,
                    docenteCompleto,
                    TipoAttivita.LEZIONE,
                    "Ingegneria del Software",
                    "SERIE_1_1",
                    LocalDate.of(2027, 5, 10),
                    LocalTime.of(9, 0),
                    LocalTime.of(11, 30),
                    true,
                    LocalDate.of(2027, 6, 14)
            );
            controller.initData(ricorrente, prenotazioneService, null);

            assertEquals("Lezione", lblTipoAttivita.getText());
            assertEquals("Ingegneria del Software", lblNomeAttivita.getText());
            assertEquals("10/05/2027", lblData.getText());
            assertEquals("09:00", lblOraInizio.getText());
            assertEquals("11:30", lblOraFine.getText());
            assertEquals("Settimanale (ricorrente)", lblRicorrenza.getText());
            assertTrue(lblTitleDataFineRicorrenza.isVisible());
            assertTrue(lblTitleDataFineRicorrenza.isManaged());
            assertTrue(lblDataFineRicorrenza.isVisible());
            assertTrue(lblDataFineRicorrenza.isManaged());
            assertEquals("14/06/2027", lblDataFineRicorrenza.getText());

            assertEquals("Aula F1", lblNomeAula.getText());
            assertEquals("(ID: F1-01)", lblIdAula.getText());
            assertEquals("Fisciano", lblCampusAula.getText());
            assertEquals("Edificio F", lblEdificioAula.getText());
            assertEquals("Piano Terra", lblPianoAula.getText());
            assertEquals("120 posti", lblCapienzaAula.getText());

            assertEquals("Mario Rossi", lblNomeCognomeDocente.getText());
            assertEquals("m.rossi@unisa.it", lblEmailDocente.getText());
            assertEquals("DIEM", lblDipartimentoDocente.getText());

            // 3. Classe valida / Boundary: prenotazione singola con dipartimento docente vuoto
            Docente docenteSenzaDip = new Docente("Anna", "Bianchi", "a.bianchi@unisa.it");
            Prenotazione singola = new Prenotazione(
                    aulaF1,
                    docenteSenzaDip,
                    TipoAttivita.ESAME,
                    "Appello Analisi I",
                    "PREN_10",
                    LocalDate.of(2027, 7, 2),
                    LocalTime.of(14, 0),
                    LocalTime.of(16, 0)
            );
            controller.initData(singola, prenotazioneService, null);

            assertEquals("Esame", lblTipoAttivita.getText());
            assertEquals("Appello Analisi I", lblNomeAttivita.getText());
            assertEquals("02/07/2027", lblData.getText());
            assertEquals("14:00", lblOraInizio.getText());
            assertEquals("16:00", lblOraFine.getText());
            assertEquals("Singola (non ricorrente)", lblRicorrenza.getText());
            assertFalse(lblTitleDataFineRicorrenza.isVisible());
            assertFalse(lblTitleDataFineRicorrenza.isManaged());
            assertFalse(lblDataFineRicorrenza.isVisible());
            assertFalse(lblDataFineRicorrenza.isManaged());
            assertEquals("Anna Bianchi", lblNomeCognomeDocente.getText());
            assertEquals("a.bianchi@unisa.it", lblEmailDocente.getText());
            assertEquals("Non specificato", lblDipartimentoDocente.getText());

            // 4. Boundary: controller privo di injection FXML
            SchedaPrenotazioneController nonIniettato = new SchedaPrenotazioneController();
            assertDoesNotThrow(() -> nonIniettato.initData(null, null, null));
            assertThrows(NullPointerException.class,
                    () -> nonIniettato.initData(singola, prenotazioneService, null));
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
