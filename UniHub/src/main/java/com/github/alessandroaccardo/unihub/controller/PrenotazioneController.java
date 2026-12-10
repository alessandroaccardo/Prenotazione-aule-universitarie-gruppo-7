/**
 * @file PrenotazioneController.java
 *
 * @brief Controller JavaFX per la schermata principale dell'agenda prenotazioni.
 *
 * @details Mostra l'agenda delle prenotazioni attive con filtri temporali e di ricerca.
 * Il pulsante "Aggiungi +" naviga alla schermata della procedura guidata (WizardPrenotazioneController).
 * La selezione di una riga passa alla schermata di dettaglio SchedaPrenotazioneController.
 *
 * @see com.github.alessandroaccardo.unihub.service.PrenotazioneService
 * @see com.github.alessandroaccardo.unihub.service.AulaService
 * @see com.github.alessandroaccardo.unihub.service.DocenteService
 * @see com.github.alessandroaccardo.unihub.model.Prenotazione
 * @see com.github.alessandroaccardo.unihub.controller.NavbarController
 * @see com.github.alessandroaccardo.unihub.controller.WizardPrenotazioneController
 * @see com.github.alessandroaccardo.unihub.controller.SchedaPrenotazioneController
 *
 * @author Alessandro Accardo, Francesca Catena, Francesco D'Amora
 */

package com.github.alessandroaccardo.unihub.controller;

import com.github.alessandroaccardo.unihub.exception.UniHubException;
import com.github.alessandroaccardo.unihub.model.Aula;
import com.github.alessandroaccardo.unihub.model.Prenotazione;
import com.github.alessandroaccardo.unihub.service.AulaService;
import com.github.alessandroaccardo.unihub.service.DocenteService;
import com.github.alessandroaccardo.unihub.service.PrenotazioneService;
import java.io.IOException;
import java.net.URL;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * @class PrenotazioneController
 *
 * @brief Controller della schermata principale dell'agenda dipartimentale.
 *
 * @details Coordina l'interfaccia grafica dell'agenda dipartimentale, consentendo la consultazione
 * cronologica delle prenotazioni attive, il filtraggio avanzato in tempo reale e l'accesso alla procedura guidata
 * di nuova prenotazione e alla scheda di dettaglio della singola prenotazione.
 */
public class PrenotazioneController implements Initializable {

    private static final String SELEZIONA_AULA_FXML = "/com/github/alessandroaccardo/unihub/view/SelezionaAulaPrenotazione.fxml";
    private static final String SCHEDA_PRENOTAZIONE_FXML = "/com/github/alessandroaccardo/unihub/view/SchedaPrenotazione.fxml";

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    private Button addButton;

    @FXML
    private TextField aulaSearchField;

    @FXML
    private TextField docenteSearchField;

    @FXML
    private DatePicker dataFilterPicker;

    @FXML
    private ComboBox<LocalTime> oraInizioFilterComboBox;

    @FXML
    private ComboBox<LocalTime> oraFineFilterComboBox;

    @FXML
    private TableView<Prenotazione> prenotazioniTable;

    @FXML
    private TableColumn<Prenotazione, String> dataColumn;

    @FXML
    private TableColumn<Prenotazione, String> oraInizioColumn;

    @FXML
    private TableColumn<Prenotazione, String> oraFineColumn;

    @FXML
    private TableColumn<Prenotazione, String> nomeAulaColumn;

    @FXML
    private TableColumn<Prenotazione, String> idAulaColumn;

    @FXML
    private TableColumn<Prenotazione, String> docenteColumn;

    @FXML
    private TableColumn<Prenotazione, String> attivitaColumn;

    private PrenotazioneService prenotazioneService;
    private AulaService aulaService;
    private DocenteService docenteService;
    private NavbarController navbarController;

    /*  -------------------- INIZIALIZZAZIONE --------------------  */

    /**
     * @brief Inietta le istanze dei servizi applicativi di dominio e il controller della shell principale.
     *
     * @details Configura le dipendenze necessarie per il funzionamento dell'agenda e la navigazione a tutto schermo,
     * verificando che vi sia almeno un'aula e un docente registrati prima di abilitare le azioni di nuova prenotazione.
     *
     * @param prenotazioneService Servizio di dominio per le prenotazioni.
     * @param aulaService Servizio di dominio per le aule.
     * @param docenteService Servizio di dominio per i docenti.
     * @param navbarController Riferimento al controller guscio per lo switch delle viste.
     */
    public void setServices(PrenotazioneService prenotazioneService, AulaService aulaService, DocenteService docenteService, NavbarController navbarController) {
        this.prenotazioneService = prenotazioneService;
        this.aulaService = aulaService;
        this.docenteService = docenteService;
        this.navbarController = navbarController;

        aggiornaStatoBottoneAggiungi();
        refreshTable();
    }

    /**
     * @brief Inizializza la tabella dell'agenda, le colonne, i controlli di data/ora e i listener di selezione.
     *
     * @details Imposta il binding delle colonne della TableView con le proprietà dell'entità Prenotazione,
     * applica i vincoli di fasce orarie ammesse (8:00 - 19:00) e ascolta la selezione delle righe per mostrare i dettagli.
     *
     * @param location Percorso relativo per la localizzazione delle risorse FXML.
     * @param resources Bundle per le risorse di internazionalizzazione.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        configuraColonneTabella();
        configuraFiltriDataEOra();
        configuraSelezioneRiga();

        Label emptyLabel = new Label("Nessuna prenotazione corrispondente ai criteri di ricerca");
        emptyLabel.setStyle("-fx-text-fill: #b91c1c; -fx-font-weight: bold; -fx-font-size: 13px;");
        prenotazioniTable.setPlaceholder(emptyLabel);
    }

    /**
     * @brief Ricarica e ordina cronologicamente le prenotazioni presenti nell'agenda dipartimentale.
     */
    public void refreshTable() {
        if (prenotazioneService == null) {
            return;
        }
        try {
            List<Prenotazione> lista = prenotazioneService.getTuttePrenotazioniOrdinate();
            prenotazioniTable.setItems(FXCollections.observableArrayList(lista));
        } catch (UniHubException e) {
            showErrorAlert("Errore caricamento prenotazioni", e.getMessage());
        }
    }

    /*  -------------------- HANDLER --------------------  */

    @FXML
    private void handleFilter() {
        if (prenotazioneService == null) {
            return;
        }
        try {
            String aulaQuery = (aulaSearchField.getText() != null) ? aulaSearchField.getText().trim() : "";
            String docenteQuery = (docenteSearchField.getText() != null) ? docenteSearchField.getText().trim() : "";
            LocalDate data = dataFilterPicker.getValue();
            LocalTime oraInizio = oraInizioFilterComboBox.getValue();
            LocalTime oraFine = oraFineFilterComboBox.getValue();

            List<Prenotazione> filtrate = prenotazioneService.findAndFilterPrenotazioni(
                    aulaQuery.isEmpty() ? null : aulaQuery,
                    docenteQuery.isEmpty() ? null : docenteQuery,
                    data,
                    oraInizio,
                    oraFine
            );
            prenotazioniTable.setItems(FXCollections.observableArrayList(filtrate));
        } catch (UniHubException e) {
            showErrorAlert("Errore durante il filtraggio", e.getMessage());
        }
    }

    @FXML
    private void handleResetFiltriAgenda() {
        aulaSearchField.clear();
        docenteSearchField.clear();
        dataFilterPicker.setValue(null);
        oraInizioFilterComboBox.setValue(null);
        oraFineFilterComboBox.setValue(null);
        refreshTable();
    }

    @FXML
    private void handleAddPrenotazione(ActionEvent event) {
        try {
            URL fxmlUrl = getClass().getResource(SELEZIONA_AULA_FXML);
            if (fxmlUrl == null) {
                throw new IOException("Risorsa FXML non trovata nel classpath: " + SELEZIONA_AULA_FXML);
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent view = loader.load();

            WizardPrenotazioneController controller = loader.getController();
            controller.initData(prenotazioneService, aulaService, docenteService, navbarController);

            if (navbarController != null) {
                navbarController.setView(view);
            }
        } catch (IOException e) {
            showErrorAlert("Errore apertura procedura",
                    "Impossibile aprire la schermata di selezione aula:\n" + e.getMessage());
        }
    }

    /*  -------------------- GESTIONE PASSAGGIO SCHERMATA --------------------  */

    /**
     * @brief Passa alla schermata di dettaglio della prenotazione selezionata.
     *
     * @details Invoca la navigazione verso SchedaPrenotazioneController per mostrare a tutto schermo i dettagli completi
     * della prenotazione e offrire le opzioni di eliminazione singola o di serie ricorrente.
     *
     * @param prenotazione La prenotazione selezionata dalla tabella dell'agenda.
     */
    private void openDettaglioPrenotazione(Prenotazione prenotazione) {
        if (prenotazione == null) {
            return;
        }
        try {
            URL fxmlUrl = getClass().getResource(SCHEDA_PRENOTAZIONE_FXML);
            if (fxmlUrl == null) {
                throw new IOException("Risorsa FXML non trovata nel classpath: " + SCHEDA_PRENOTAZIONE_FXML);
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent view = loader.load();

            SchedaPrenotazioneController controller = loader.getController();
            controller.initData(prenotazione, prenotazioneService, navbarController);

            if (navbarController != null) {
                navbarController.setView(view);
            }
        } catch (IOException e) {
            showErrorAlert("Errore apertura dettaglio",
                    "Impossibile aprire la scheda prenotazione:\n" + e.getMessage());
        }
    }

    /*  -------------------- METODI PRIVATI DI SUPPORTO --------------------  */

    private void configuraColonneTabella() {
        dataColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getData().format(DATE_FORMATTER)));
        oraInizioColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getOraInizio().format(TIME_FORMATTER)));
        oraFineColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getOraFine().format(TIME_FORMATTER)));
        nomeAulaColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getAula().getNome()));
        idAulaColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getAula().getId()));
        docenteColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDocente().getCognome() + " " + cell.getValue().getDocente().getNome()));
        attivitaColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getTipoAttivita().getAttivita() + " - " + cell.getValue().getNomeAttivita()));
    }

    private void configuraFiltriDataEOra() {
        dataFilterPicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setDisable(true);
                    return;
                }
                boolean passato = item.isBefore(LocalDate.now());
                boolean domenica = item.getDayOfWeek() == DayOfWeek.SUNDAY;
                boolean festivo = (prenotazioneService != null && prenotazioneService.isGiornoFestivo(item));
                if (passato || domenica || festivo) {
                    setDisable(true);
                    setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #94a3b8;");
                }
            }
        });

        oraFineFilterComboBox.setDisable(true);
        popolaOrariInizio();

        oraInizioFilterComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null) {
                oraFineFilterComboBox.getItems().clear();
                oraFineFilterComboBox.setValue(null);
                oraFineFilterComboBox.setDisable(true);
            } else {
                oraFineFilterComboBox.setDisable(false);
                oraFineFilterComboBox.getItems().clear();
                LocalTime t = newVal.plusMinutes(30);
                while (!t.isAfter(LocalTime.of(19, 0))) {
                    oraFineFilterComboBox.getItems().add(t);
                    t = t.plusMinutes(30);
                }
                if (oraFineFilterComboBox.getValue() != null && !oraFineFilterComboBox.getValue().isAfter(newVal)) {
                    oraFineFilterComboBox.setValue(null);
                }
            }
        });
    }

    private void popolaOrariInizio() {
        oraInizioFilterComboBox.getItems().clear();
        LocalTime t = LocalTime.of(8, 0);
        while (t.isBefore(LocalTime.of(19, 0))) {
            oraInizioFilterComboBox.getItems().add(t);
            t = t.plusMinutes(30);
        }
    }

    private void configuraSelezioneRiga() {
        prenotazioniTable.setRowFactory(tv -> {
            TableRow<Prenotazione> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty() && event.getClickCount() == 1) {
                    openDettaglioPrenotazione(row.getItem());
                }
            });
            return row;
        });
    }

    private void aggiornaStatoBottoneAggiungi() {
        if (docenteService == null || aulaService == null) {
            addButton.setDisable(true);
            return;
        }
        try {
            boolean esisteDocente = !docenteService.sortDocente().isEmpty();
            boolean esisteAulaAgibile = aulaService.getTutteAule().stream().anyMatch(Aula::isAgibile);
            addButton.setDisable(!(esisteDocente && esisteAulaAgibile));
        } catch (UniHubException e) {
            addButton.setDisable(true);
        }
    }

    private void showErrorAlert(String header, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Prenotazioni");
        alert.setHeaderText(header);
        alert.setContentText(message);
        if (prenotazioniTable != null && prenotazioniTable.getScene() != null) {
            alert.initOwner(prenotazioniTable.getScene().getWindow());
        }
        alert.showAndWait();
    }
}