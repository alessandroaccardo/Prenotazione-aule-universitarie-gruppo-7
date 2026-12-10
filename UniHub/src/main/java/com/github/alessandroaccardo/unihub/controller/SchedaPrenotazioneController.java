/**
 * @file SchedaPrenotazioneController.java
 *
 * @brief Controller JavaFX per la schermata di dettaglio della prenotazione.
 *
 * @details Schermata di consultazione dei dettagli di un impegno in agenda a tutto schermo.
 * Visualizza le informazioni complete della prenotazione (aula, docente, data, fascia oraria, causale ed eventuale periodicità).
 * Contiene il pulsante "Elimina" (che attiva l'Alert a 3 pulsanti per la gestione delle cancellazioni singole o della serie ricorrente).
 *
 *
 * @see com.github.alessandroaccardo.unihub.model.Prenotazione
 * @see com.github.alessandroaccardo.unihub.service.PrenotazioneService
 * @see com.github.alessandroaccardo.unihub.controller.NavbarController
 * @see com.github.alessandroaccardo.unihub.controller.PrenotazioneController
 *
 * @author Alessandro Accardo, Francesca Catena, Francesco D'Amora
 */

package com.github.alessandroaccardo.unihub.controller;

import com.github.alessandroaccardo.unihub.exception.UniHubException;
import com.github.alessandroaccardo.unihub.model.Aula;
import com.github.alessandroaccardo.unihub.model.Docente;
import com.github.alessandroaccardo.unihub.model.Prenotazione;
import com.github.alessandroaccardo.unihub.service.PrenotazioneService;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;

/**
 * @class SchedaPrenotazioneController
 *
 * @brief Controller della schermata di dettaglio della Scheda Prenotazione.
 *
 * @details Gestisce la visualizzazione delle informazioni dettagliate relative a una prenotazione
 * selezionata dall'agenda dipartimentale e ne coordina l'eliminazione singola o per l'intera serie periodica.
 */
public class SchedaPrenotazioneController {

    private static final String PRENOTAZIONE_FXML = "/com/github/alessandroaccardo/unihub/view/Prenotazione.fxml";

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    private Button btnIndietro;

    @FXML
    private Label lblTipoAttivita;

    @FXML
    private Label lblNomeAttivita;

    @FXML
    private Label lblData;

    @FXML
    private Label lblOraInizio;

    @FXML
    private Label lblOraFine;

    @FXML
    private Label lblRicorrenza;

    @FXML
    private Label lblTitleDataFineRicorrenza;

    @FXML
    private Label lblDataFineRicorrenza;

    @FXML
    private Label lblNomeAula;

    @FXML
    private Label lblIdAula;

    @FXML
    private Label lblCampusAula;

    @FXML
    private Label lblEdificioAula;

    @FXML
    private Label lblPianoAula;

    @FXML
    private Label lblCapienzaAula;

    @FXML
    private Label lblNomeCognomeDocente;

    @FXML
    private Label lblEmailDocente;

    @FXML
    private Label lblDipartimentoDocente;

    @FXML
    private Button btnElimina;

    private Prenotazione prenotazioneSelezionata;
    private PrenotazioneService prenotazioneService;
    private NavbarController navbarController;

    /*  -------------------- INIZIALIZZAZIONE --------------------  */

    /**
     * @brief Inizializza i dati della scheda dettaglio ed inietta i riferimenti ai servizi e alla shell principale.
     *
     * @details Riceve la prenotazione selezionata dalla TableView dell'agenda, assegna le dipendenze dei servizi
     * e scatena il popolamento delle etichette dell'interfaccia grafica.
     *
     * @param prenotazione La prenotazione da visualizzare nel dettaglio.
     * @param prenotazioneService Servizio applicativo di dominio per la gestione delle prenotazioni.
     * @param navbarController Riferimento al controller del guscio principale per la navigazione.
     */
    public void initData(Prenotazione prenotazione, PrenotazioneService prenotazioneService, NavbarController navbarController) {
        this.prenotazioneSelezionata = prenotazione;
        this.prenotazioneService = prenotazioneService;
        this.navbarController = navbarController;

        showInformazioniPrenotazione();
    }

    /*  -------------------- GESTIONE VISUALIZZAZIONE DATI --------------------  */

    /**
     * @brief Popola i componenti grafici della schermata con le informazioni dettagliate della prenotazione.
     *
     * @details Imposta il testo dei campi di visualizzazione (nome aula, docente referente, data evento,
     * orario di inizio/fine, motivazione/insegnamento e lo stato dell'eventuale ricorrenza).
     */
    private void showInformazioniPrenotazione() {
        if (prenotazioneSelezionata == null) {
            return;
        }

        // 1. Dati Attività
        lblTipoAttivita.setText(prenotazioneSelezionata.getTipoAttivita() != null
                ? prenotazioneSelezionata.getTipoAttivita().getAttivita()
                : "-");
        lblNomeAttivita.setText(safeString(prenotazioneSelezionata.getNomeAttivita(), "-"));

        // 2. Dettaglio Orario e Ricorrenza
        lblData.setText(prenotazioneSelezionata.getData() != null
                ? prenotazioneSelezionata.getData().format(DATE_FORMATTER)
                : "-");
        lblOraInizio.setText(prenotazioneSelezionata.getOraInizio() != null
                ? prenotazioneSelezionata.getOraInizio().format(TIME_FORMATTER)
                : "--:--");
        lblOraFine.setText(prenotazioneSelezionata.getOraFine() != null
                ? prenotazioneSelezionata.getOraFine().format(TIME_FORMATTER)
                : "--:--");

        if (prenotazioneSelezionata.isRicorrente()) {
            lblRicorrenza.setText("Settimanale (ricorrente)");
            lblTitleDataFineRicorrenza.setVisible(true);
            lblTitleDataFineRicorrenza.setManaged(true);
            lblDataFineRicorrenza.setVisible(true);
            lblDataFineRicorrenza.setManaged(true);
            lblDataFineRicorrenza.setText(prenotazioneSelezionata.getDataFineRicorrenza() != null
                    ? prenotazioneSelezionata.getDataFineRicorrenza().format(DATE_FORMATTER)
                    : "-");
        } else {
            lblRicorrenza.setText("Singola (non ricorrente)");
            lblTitleDataFineRicorrenza.setVisible(false);
            lblTitleDataFineRicorrenza.setManaged(false);
            lblDataFineRicorrenza.setVisible(false);
            lblDataFineRicorrenza.setManaged(false);
        }

        // 3. Dati Aula
        Aula aula = prenotazioneSelezionata.getAula();
        if (aula != null) {
            lblNomeAula.setText(safeString(aula.getNome(), "-"));
            lblIdAula.setText("(ID: " + safeString(aula.getId(), "-") + ")");
            lblCampusAula.setText(aula.getCampus() != null ? aula.getCampus().getNome() : "-");
            lblEdificioAula.setText(aula.getEdificio() != null ? aula.getEdificio().getNome() : "-");
            lblPianoAula.setText(aula.getPiano() != null ? aula.getPiano().getNome() : "-");
            lblCapienzaAula.setText(aula.getCapienza() + " posti");
        }

        // 4. Dati Docente
        Docente docente = prenotazioneSelezionata.getDocente();
        if (docente != null) {
            lblNomeCognomeDocente.setText(safeString(docente.getNome(), "") + " " + safeString(docente.getCognome(), ""));
            lblEmailDocente.setText(safeString(docente.getEmail(), "-"));
            lblDipartimentoDocente.setText(safeString(docente.getDipartimento(), "Non specificato"));
        }
    }

    /*  -------------------- HANDLER --------------------  */

    /**
     * @brief Torna alla schermata principale dell'agenda prenotazioni.
     *
     * @param event L'evento generato dal click sul pulsante freccia indietro.
     */
    @FXML
    private void handleIndietro(ActionEvent event) {
        tornaAdAgenda();
    }

    /**
     * @brief Richiede conferma tramite Alert a 3 pulsanti ed elimina la singola occorrenza o l'intera serie.
     *
     * @details Visualizza una finestra di dialogo di tipo Alert.AlertType.CONFIRMATION contenente i pulsanti:
     * "Solo questa prenotazione", "Prenotazione ricorrente" e "Annulla". In base alla scelta dell'operatore,
     * delega la cancellazione a PrenotazioneService e naviga nuovamente verso la vista principale dell'agenda.
     *
     * @param event L'evento di azione scatenato dal pulsante "ELIMINA".
     */
    @FXML
    private void handleEliminaPrenotazioneAction(ActionEvent event) {
        handleDeletePrenotazione(event);
    }

    /**
     * @brief Esegue la logica di conferma ed eliminazione singola o ricorrente della prenotazione.
     *
     * @param event L'evento di azione scatenato dal pulsante di eliminazione.
     */
    private void handleDeletePrenotazione(ActionEvent event) {
        if (prenotazioneSelezionata == null || prenotazioneService == null) {
            showErrorAlert("Errore di inizializzazione", "Impossibile eliminare la prenotazione selezionata.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Elimina prenotazione");
        alert.setHeaderText(null);
        alert.setContentText("Selezionare il tipo di prenotazione da eliminare. In caso di eliminazione della prenotazione ricorrente, essa comporterà la rimozione a cascata di tutte le prenotazioni della serie. L'azione sarà irreversibile.");
        if (btnElimina != null && btnElimina.getScene() != null) {
            alert.initOwner(btnElimina.getScene().getWindow());
        }

        ButtonType btnSoloQuesta = new ButtonType("Solo questa prenotazione", ButtonBar.ButtonData.OTHER);
        ButtonType btnAnnulla = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
        ButtonType btnRicorrente = new ButtonType("Prenotazione ricorrente", ButtonBar.ButtonData.OTHER);
        alert.getButtonTypes().setAll(btnSoloQuesta, btnAnnulla, btnRicorrente);

        // Forza ordine esplicito e centramento della ButtonBar
        ButtonBar buttonBar = (ButtonBar) alert.getDialogPane().lookup(".button-bar");
        if (buttonBar != null) {
            buttonBar.setButtonOrder(ButtonBar.BUTTON_ORDER_NONE);
            buttonBar.setStyle("-fx-alignment: center;");
        }

        // Disabilita "Prenotazione ricorrente" se la prenotazione non è ricorrente
        Node nodeRicorrente = alert.getDialogPane().lookupButton(btnRicorrente);
        if (nodeRicorrente != null) {
            nodeRicorrente.setDisable(!prenotazioneSelezionata.isRicorrente());
        }

        Optional<ButtonType> result = alert.showAndWait();
        if (!result.isPresent() || result.get() == btnAnnulla) {
            return;
        }

        try {
            if (result.get() == btnSoloQuesta) {
                prenotazioneService.removePrenotazioneSingola(prenotazioneSelezionata.getId());
            } else if (result.get() == btnRicorrente) {
                prenotazioneService.removePrenotazioneRicorrente(prenotazioneSelezionata.getId());
            }
            tornaAdAgenda();
        } catch (UniHubException e) {
            showErrorAlert("Errore durante l'eliminazione", e.getMessage());
        }
    }

    /*  -------------------- METODI PRIVATI DI SUPPORTO --------------------  */

    private void tornaAdAgenda() {
        if (navbarController != null) {
            navbarController.loadView(PRENOTAZIONE_FXML);
        }
    }

    private String safeString(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }

    private void showErrorAlert(String header, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Scheda Prenotazione");
        alert.setHeaderText(header);
        alert.setContentText(message);
        if (btnElimina != null && btnElimina.getScene() != null) {
            alert.initOwner(btnElimina.getScene().getWindow());
        }
        alert.showAndWait();
    }
}