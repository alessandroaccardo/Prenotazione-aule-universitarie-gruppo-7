/**
 * @file WizardPrenotazioneController.java
 *
 * @brief Controller JavaFX per la schermata di procedura guidata di prenotazione in due step.
 *
 * @details Coordina la navigazione interna della procedura guidata a tutto schermo:
 * Step 1 (SelezionaAulaPrenotazione.fxml): Selezione Aula disponibile per data, orario, capienza minima e strumentazioni richieste,
 * con TabPane dei Campus popolata dinamicamente tramite StrutturaService.
 * Step 2 (SelezionaDocentePrenotazione.fxml): Selezione Docente libero, tipo attività, denominazione e gestione della ricorrenza periodica.
 *
 * @see com.github.alessandroaccardo.unihub.service.PrenotazioneService
 * @see com.github.alessandroaccardo.unihub.service.AulaService
 * @see com.github.alessandroaccardo.unihub.service.DocenteService
 * @see com.github.alessandroaccardo.unihub.service.StrutturaService
 * @see com.github.alessandroaccardo.unihub.model.Aula
 * @see com.github.alessandroaccardo.unihub.model.Prenotazione
 * @see com.github.alessandroaccardo.unihub.controller.NavbarController
 * @see com.github.alessandroaccardo.unihub.controller.PrenotazioneController
 */
package com.github.alessandroaccardo.unihub.controller;

import com.github.alessandroaccardo.unihub.exception.PrenotazioneScadutaException;
import com.github.alessandroaccardo.unihub.exception.UniHubException;
import com.github.alessandroaccardo.unihub.model.Aula;
import com.github.alessandroaccardo.unihub.model.Campus;
import com.github.alessandroaccardo.unihub.model.Docente;
import com.github.alessandroaccardo.unihub.model.Strumentazione;
import com.github.alessandroaccardo.unihub.model.TipoAttivita;
import com.github.alessandroaccardo.unihub.service.AulaService;
import com.github.alessandroaccardo.unihub.service.DocenteService;
import com.github.alessandroaccardo.unihub.service.PrenotazioneService;
import com.github.alessandroaccardo.unihub.service.StrutturaService;
import java.io.IOException;
import java.net.URL;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.stream.Collectors;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * @class WizardPrenotazioneController
 *
 * @brief Controller della schermata di creazione guidata delle prenotazioni.
 */
public class WizardPrenotazioneController implements Initializable {
    private static final String PRENOTAZIONE_FXML = "/com/github/alessandroaccardo/unihub/view/Prenotazione.fxml";
    private static final String SELEZIONA_AULA_FXML = "/com/github/alessandroaccardo/unihub/view/SelezionaAulaPrenotazione.fxml";
    private static final String SELEZIONA_DOCENTE_FXML = "/com/github/alessandroaccardo/unihub/view/SelezionaDocentePrenotazione.fxml";

    @FXML
    private Button backButton;

    @FXML
    private DatePicker dataPicker;

    @FXML
    private ComboBox<LocalTime> oraInizioComboBox;

    @FXML
    private ComboBox<LocalTime> oraFineComboBox;

    @FXML
    private TextField capienzaMinimaField;

    @FXML
    private MenuButton strumentazioniMenuButton;

    @FXML
    private TabPane campusTabPane;

    @FXML
    private TableView<Aula> auleDisponibiliTable;

    @FXML
    private TableColumn<Aula, String> idColumn;

    @FXML
    private TableColumn<Aula, String> edificioColumn;

    @FXML
    private TableColumn<Aula, String> pianoColumn;

    @FXML
    private TableColumn<Aula, Number> capienzaColumn;

    @FXML
    private TextField docenteSearchField;

    @FXML
    private TableView<Docente> docentiTable;

    @FXML
    private TableColumn<Docente, String> cognomeColumn;

    @FXML
    private TableColumn<Docente, String> emailColumn;

    @FXML
    private ComboBox<TipoAttivita> tipoAttivitaComboBox;

    @FXML
    private TextField nomeAttivitaField;

    @FXML
    private CheckBox ricorrenteCheckBox;

    @FXML
    private DatePicker dataTerminePicker;

    @FXML
    private Label dataTermineErrorLabel;

    @FXML
    private Button confermaButton;

    @FXML
    private TableColumn<Object, String> nomeColumn;

    private PrenotazioneService prenotazioneService;
    private AulaService aulaService;
    private DocenteService docenteService;
    private StrutturaService strutturaService;
    private NavbarController navbarController;
    private Aula aulaSelezionata;
    private Docente docenteSelezionato;
    private LocalDate dataPrenotazione;
    private LocalTime oraInizio;
    private LocalTime oraFine;
    private final Label emptyAuleLabel = new Label("Nessuna aula disponibile corrispondente ai criteri di ricerca");

    /**
     * @brief Inizializza il wizard iniettando i Servizi applicativi di dominio e il controller della shell principale.
     *
     * @details Imposta lo stato iniziale della procedura guidata sullo Step 1 ("Seleziona Aula"),
     * sincronizza dinamicamente i tab dei Campus tramite StrutturaService, applica i vincoli temporali
     * di default ed esegue il filtraggio iniziale delle aule disponibili.
     *
     * @param prenotazioneService Servizio applicativo di dominio per la gestione prenotazioni.
     * @param aulaService Servizio applicativo di dominio per la gestione delle aule.
     * @param docenteService Servizio applicativo di dominio per la gestione dei docenti.
     * @param navbarController Controller guscio per lo switch delle viste a tutto schermo.
     */
    public void initData(PrenotazioneService prenotazioneService, AulaService aulaService, DocenteService docenteService, NavbarController navbarController) {
        this.prenotazioneService = prenotazioneService;
        this.aulaService = aulaService;
        this.docenteService = docenteService;
        this.navbarController = navbarController;
        this.strutturaService = (navbarController != null) ? navbarController.getStrutturaService() : null;

        if (isStep1()) {
            sincronizzaTabCampus();
            inizializzaValoriDefaultStep1();
            handleFilterAvailableAule();
        }
    }

    /**
     * @brief Inizializza i dati e i riferimenti necessari allo Step 2 del wizard.
     *
     * @param prenotazioneService Servizio applicativo per le prenotazioni
     * @param aulaService Servizio applicativo per le aule
     * @param docenteService Servizio applicativo per i docenti
     * @param navbarController Controller della barra di navigazione principale
     * @param aulaSelezionata Aula selezionata nello Step 1
     * @param dataPrenotazione Data selezionata nello Step 1
     * @param oraInizio Orario di inizio selezionato nello Step 1
     * @param oraFine Orario di fine selezionato nello Step 1
     */
    private void initStep2Data(PrenotazioneService prenotazioneService, AulaService aulaService, DocenteService docenteService, NavbarController navbarController, Aula aulaSelezionata, LocalDate dataPrenotazione, LocalTime oraInizio, LocalTime oraFine) {
        this.prenotazioneService = prenotazioneService;
        this.aulaService = aulaService;
        this.docenteService = docenteService;
        this.navbarController = navbarController;
        this.strutturaService = (navbarController != null) ? navbarController.getStrutturaService() : null;
        this.aulaSelezionata = aulaSelezionata;
        this.dataPrenotazione = dataPrenotazione;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;

        configuraDatePickerTermine();
        handleSearchDocentiDisponibili();
        aggiornaStatoBottoneConferma();
    }

    /**
     * @brief Inizializza i componenti grafici dello Step 1 o dello Step 2 in base all'FXML caricato.
     *
     * @param location Percorso relativo delle risorse FXML.
     * @param resources Bundle di risorse localizzate.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        if (isStep1()) {
            configuraColonneTabellaAule();
            configuraFiltriStep1();
            configuraSelezioneRigaAula();
            emptyAuleLabel.setStyle("-fx-text-fill: #b91c1c; -fx-font-weight: bold; -fx-font-size: 13px;");
            auleDisponibiliTable.setPlaceholder(emptyAuleLabel);
        } else if (isStep2()) {
            configuraColonneTabellaDocenti();
            configuraControlliStep2();
        }
    }

    /**
     * @brief Verifica se il controller è associato alla vista dello Step 1.
     *
     * @return true se la tabella delle aule disponibili è presente; false altrimenti.
     */
    private boolean isStep1() {
        return auleDisponibiliTable != null;
    }

    /**
     * @brief Verifica se il controller è associato alla vista dello Step 2.
     *
     * @return true se la tabella dei docenti disponibili è presente; false altrimenti.
     */
    private boolean isStep2() {
        return docentiTable != null;
    }

    /**
     * @brief Gestisce il pulsante indietro in base allo step corrente del wizard.
     *
     * @param event Evento di azione generato dal pulsante indietro.
     */
    @FXML
    private void handleBack(ActionEvent event) {
        if (isStep1()) {
            handleAnnullaPrenotazione(event);
        } else if (isStep2()) {
            handleBackToStep1(event);
        }
    }

    /**
     * @brief Richiama il filtraggio delle aule disponibili al variare dei controlli nello Step 1.
     */
    @FXML
    private void handleFilter() {
        handleFilterAvailableAule();
    }

    /**
     * @brief Filtra reattivamente la tabella delle aule disponibili nello Step 1 del wizard.
     */
    private void handleFilterAvailableAule() {
        if (prenotazioneService == null || !isStep1()) {
            return;
        }

        int capienzaMinima = 0;
        String capienzaText = (capienzaMinimaField.getText() != null) ? capienzaMinimaField.getText().trim() : "";
        if (!capienzaText.isEmpty()) {
            try {
                capienzaMinima = Integer.parseInt(capienzaText);
                if (capienzaMinima <= 0) {
                    segnalaCapienzaNonValida();
                    return;
                }
            } catch (NumberFormatException e) {
                segnalaCapienzaNonValida();
                return;
            }
        }
        ripristinaStileCapienzaValida();

        String campusFiltro = getCampusSelezionato();
        if (campusFiltro == null || campusFiltro.trim().isEmpty()) {
            auleDisponibiliTable.getItems().clear();
            emptyAuleLabel.setText("Nessun Campus presente nel sistema");
            return;
        }

        LocalDate data = dataPicker.getValue();
        LocalTime inizio = oraInizioComboBox.getValue();
        LocalTime fine = oraFineComboBox.getValue();
        if (data == null || inizio == null || fine == null) {
            auleDisponibiliTable.getItems().clear();
            emptyAuleLabel.setText("Seleziona data, ora di inizio e ora di fine per visualizzare le aule libere");
            return;
        }

        Set<Strumentazione> strumentazioniRichieste = getStrumentazioniSelezionate();

        try {
            List<Aula> auleLibere = prenotazioneService.findAuleLibere(
                    data, inizio, fine, capienzaMinima, strumentazioniRichieste
            );

            List<Aula> auleFiltratePerCampus = auleLibere.stream()
                    .filter(a -> a.getCampus() != null && a.getCampus().getNome().equalsIgnoreCase(campusFiltro))
                    .collect(Collectors.toList());

            emptyAuleLabel.setText("Nessuna aula disponibile corrispondente ai criteri di ricerca");
            auleDisponibiliTable.setItems(FXCollections.observableArrayList(auleFiltratePerCampus));
        } catch (UniHubException e) {
            auleDisponibiliTable.getItems().clear();
            emptyAuleLabel.setText(e.getMessage());
        }
    }

    /**
     * @brief Memorizza l'aula selezionata dall'operatore ed effettua il passaggio allo Step 2 del wizard.
     *
     * @param aula L'aula selezionata dalla TableView delle aule disponibili nello Step 1.
     */
    private void handleSelectAula(Aula aula) {
        LocalDate data = dataPicker.getValue();
        LocalTime inizio = oraInizioComboBox.getValue();
        LocalTime fine = oraFineComboBox.getValue();

        if (aula == null || data == null || inizio == null || fine == null) {
            return;
        }

        this.aulaSelezionata = aula;
        this.dataPrenotazione = data;
        this.oraInizio = inizio;
        this.oraFine = fine;

        try {
            URL fxmlUrl = getClass().getResource(SELEZIONA_DOCENTE_FXML);
            if (fxmlUrl == null) {
                throw new IOException("Risorsa FXML non trovata nel classpath: " + SELEZIONA_DOCENTE_FXML);
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent view = loader.load();

            WizardPrenotazioneController step2Controller = loader.getController();
            step2Controller.initStep2Data(prenotazioneService, aulaService, docenteService, navbarController,
                    aulaSelezionata, dataPrenotazione, oraInizio, oraFine);

            if (navbarController != null) {
                navbarController.setView(view);
            }
        } catch (IOException e) {
            showErrorAlert("Errore navigazione", "Impossibile passare alla selezione docente:\n" + e.getMessage());
        }
    }

    /**
     * @brief Annulla la procedura guidata di prenotazione e ritorna all'agenda dipartimentale.
     *
     * @param event L'evento generato dalla pressione del pulsante indietro nello Step 1.
     */
    private void handleAnnullaPrenotazione(ActionEvent event) {
        if (navbarController != null) {
            navbarController.loadView(PRENOTAZIONE_FXML);
        }
    }

    /**
     * @brief Richiama la ricerca dei docenti disponibili alla digitazione nella barra di ricerca.
     */
    @FXML
    private void handleSearch() {
        handleSearchDocentiDisponibili();
    }

    /**
     * @brief Cerca e filtra i docenti non occupati nello Step 2 del wizard.
     */
    private void handleSearchDocentiDisponibili() {
        if (prenotazioneService == null || !isStep2() || dataPrenotazione == null || oraInizio == null || oraFine == null) {
            return;
        }

        try {
            String testoRicerca = (docenteSearchField.getText() != null) ? docenteSearchField.getText().trim() : "";
            List<Docente> disponibili = prenotazioneService.findDocentiDisponibili(
                    dataPrenotazione, oraInizio, oraFine, testoRicerca);
            docentiTable.setItems(FXCollections.observableArrayList(disponibili));
        } catch (UniHubException e) {
            showErrorAlert("Errore caricamento docenti", e.getMessage());
        }
    }

    /**
     * @brief Assegna il docente referente selezionato per la nuova prenotazione.
     *
     * @param docente Il docente selezionato dalla lista dei docenti disponibili.
     */
    private void handleSelectDocente(Docente docente) {
        this.docenteSelezionato = docente;
        aggiornaStatoBottoneConferma();
    }

    /**
     * @brief Handler FXML per la CheckBox di prenotazione ricorrente.
     *
     * @param event Evento generato dalla CheckBox della ricorrenza.
     */
    @FXML
    private void handleRicorrenteToggle(ActionEvent event) {
        handleToggleRicorrenza(event);
    }

    /**
     * @brief Gestisce l'abilitazione della prenotazione ricorrente e notifica l'avviso di gestione delle sovrapposizioni.
     *
     * @param event L'evento generato dall'interazione con la CheckBox della ricorrenza.
     */
    private void handleToggleRicorrenza(ActionEvent event) {
        boolean ricorrente = ricorrenteCheckBox.isSelected();
        dataTerminePicker.setDisable(!ricorrente);

        if (ricorrente) {
            Alert infoAlert = new Alert(Alert.AlertType.INFORMATION);
            infoAlert.setTitle("Prenotazione ricorrente");
            infoAlert.setHeaderText(null);
            infoAlert.setContentText("Nel caso in cui l'aula risultasse già prenotata in uno o più giorni della serie o il docente selezionato risultasse già impegnato nella fascia oraria scelta, i giorni interessati da queste sovrapposizioni verranno saltati e saranno esclusi dalla prenotazione ricorrente.");
            if (ricorrenteCheckBox.getScene() != null) {
                infoAlert.initOwner(ricorrenteCheckBox.getScene().getWindow());
            }
            ButtonType btnOk = new ButtonType("Ok", ButtonBar.ButtonData.OK_DONE);
            infoAlert.getButtonTypes().setAll(btnOk);
            infoAlert.showAndWait();

            validaDataTermine();
        } else {
            dataTerminePicker.setValue(null);
            nascondiErroreDataTermine();
        }

        aggiornaStatoBottoneConferma();
    }

    /**
     * @brief Ritorna allo Step 1 del wizard ("Seleziona Aula") mantenendo invariati i parametri temporali impostati.
     *
     * @param event L'evento generato dalla pressione del pulsante "Indietro".
     */
    private void handleBackToStep1(ActionEvent event) {
        try {
            URL fxmlUrl = getClass().getResource(SELEZIONA_AULA_FXML);
            if (fxmlUrl == null) {
                throw new IOException("Risorsa FXML non trovata nel classpath: " + SELEZIONA_AULA_FXML);
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent view = loader.load();

            WizardPrenotazioneController step1Controller = loader.getController();
            step1Controller.ripristinaStep1(prenotazioneService, aulaService, docenteService, navbarController,
                    dataPrenotazione, oraInizio, oraFine);

            if (navbarController != null) {
                navbarController.setView(view);
            }
        } catch (IOException e) {
            showErrorAlert("Errore navigazione", "Impossibile tornare alla selezione aula:\n" + e.getMessage());
        }
    }

    /**
     * @brief Handler FXML del pulsante di conferma della prenotazione.
     *
     * @param event Evento generato dal click su "CONFERMA".
     */
    @FXML
    private void handleConferma(ActionEvent event) {
        handleConfermaPrenotazione(event);
    }

    /**
     * @brief Effettua la validazione finale dei dati e salva la nuova prenotazione o serie ricorrente.
     *
     * @param event L'evento generato dalla pressione del pulsante "CONFERMA".
     */
    private void handleConfermaPrenotazione(ActionEvent event) {
        Docente docente = (docenteSelezionato != null) ? docenteSelezionato : docentiTable.getSelectionModel().getSelectedItem();
        TipoAttivita tipoAttivita = tipoAttivitaComboBox.getValue();
        String nomeAttivita = (nomeAttivitaField.getText() != null) ? nomeAttivitaField.getText().trim() : "";

        if (docente == null || tipoAttivita == null || nomeAttivita.isEmpty() || aulaSelezionata == null) {
            return;
        }

        try {
            if (ricorrenteCheckBox.isSelected()) {
                LocalDate dataTermine = dataTerminePicker.getValue();
                if (!validaDataTermine()) {
                    return;
                }
                prenotazioneService.addPrenotazioneRicorrente(
                        aulaSelezionata.getId(), docente.getEmail(), dataPrenotazione, dataTermine,
                        oraInizio, oraFine, tipoAttivita.name(), nomeAttivita);
            } else {
                prenotazioneService.addPrenotazioneSingola(
                        aulaSelezionata.getId(), docente.getEmail(), dataPrenotazione,
                        oraInizio, oraFine, tipoAttivita.name(), nomeAttivita);
            }

            if (navbarController != null) {
                navbarController.loadView(PRENOTAZIONE_FXML);
            }
        } catch (PrenotazioneScadutaException e) {
            Alert expiredAlert = new Alert(Alert.AlertType.WARNING);
            expiredAlert.setTitle("Prenotazione scaduta");
            expiredAlert.setHeaderText(null);
            expiredAlert.setContentText("Attenzione! Non è possibile effettuare la prenotazione: orario/giorno superato. Si prega di creare una nuova prenotazione.");
            if (confermaButton.getScene() != null) {
                expiredAlert.initOwner(confermaButton.getScene().getWindow());
            }
            ButtonType btnOk = new ButtonType("Ok", ButtonBar.ButtonData.OK_DONE);
            expiredAlert.getButtonTypes().setAll(btnOk);
            expiredAlert.showAndWait();

            handleBackToStep1(null);
        } catch (UniHubException e) {
            showErrorAlert("Errore salvataggio prenotazione", e.getMessage());
        }
    }

    /**
     * @brief Ripristina lo Step 1 con i parametri temporali selezionati prima del passaggio allo Step 2.
     *
     * @param prenotazioneService Servizio applicativo per le prenotazioni.
     * @param aulaService Servizio applicativo per le aule.
     * @param docenteService Servizio applicativo per i docenti.
     * @param navbarController Controller della barra di navigazione principale.
     * @param dataPrecedente Data impostata nello Step 1.
     * @param inizioPrecedente Orario di inizio impostato nello Step 1.
     * @param finePrecedente Orario di fine impostato nello Step 1.
     */
    private void ripristinaStep1(PrenotazioneService prenotazioneService, AulaService aulaService, DocenteService docenteService, NavbarController navbarController, LocalDate dataPrecedente, LocalTime inizioPrecedente, LocalTime finePrecedente) {
        this.prenotazioneService = prenotazioneService;
        this.aulaService = aulaService;
        this.docenteService = docenteService;
        this.navbarController = navbarController;
        this.strutturaService = (navbarController != null) ? navbarController.getStrutturaService() : null;

        sincronizzaTabCampus();

        if (dataPrecedente != null && !dataPrecedente.isBefore(LocalDate.now())) {
            dataPicker.setValue(dataPrecedente);
            aggiornaOrariInizioDisponibili(dataPrecedente);
            if (inizioPrecedente != null && oraInizioComboBox.getItems().contains(inizioPrecedente)) {
                oraInizioComboBox.setValue(inizioPrecedente);
            }
            if (finePrecedente != null && oraFineComboBox.getItems().contains(finePrecedente)) {
                oraFineComboBox.setValue(finePrecedente);
            }
        } else {
            inizializzaValoriDefaultStep1();
        }
        handleFilterAvailableAule();
    }

    /**
     * @brief Sincronizza i Tab del TabPane con i Campus effettivamente registrati in StrutturaService.
     *
     * @details Se StrutturaService non contiene alcun Campus, svuota completamente campusTabPane.
     */
    private void sincronizzaTabCampus() {
        if (strutturaService == null || campusTabPane == null) {
            return;
        }
        try {
            List<Campus> campusList = strutturaService.getTuttiCampus();
            if (campusList.isEmpty()) {
                campusTabPane.getTabs().clear();
                return;
            }

            Tab tabSelezionato = campusTabPane.getSelectionModel().getSelectedItem();
            String nomeSelezionato = (tabSelezionato != null && tabSelezionato.getUserData() instanceof String)
                    ? (String) tabSelezionato.getUserData()
                    : ((tabSelezionato != null) ? tabSelezionato.getText() : null);

            List<Tab> nuoviTab = new ArrayList<>();
            Tab tabDaSelezionare = null;

            for (Campus c : campusList) {
                Tab tab = new Tab(c.getNome().toUpperCase());
                tab.setUserData(c.getNome());
                nuoviTab.add(tab);
                if (nomeSelezionato != null && c.getNome().equalsIgnoreCase(nomeSelezionato)) {
                    tabDaSelezionare = tab;
                }
            }

            campusTabPane.getTabs().setAll(nuoviTab);
            if (tabDaSelezionare != null) {
                campusTabPane.getSelectionModel().select(tabDaSelezionare);
            } else if (!nuoviTab.isEmpty()) {
                campusTabPane.getSelectionModel().selectFirst();
            }
        } catch (UniHubException e) {
            showErrorAlert("Errore caricamento strutture", e.getMessage());
        }
    }

    /**
     * @brief Restituisce il nome del Campus corrispondente al Tab correntemente selezionato.
     *
     * @return Nome del Campus selezionato, oppure null se la TabPane è vuota o nessun Tab è selezionato.
     */
    private String getCampusSelezionato() {
        if (campusTabPane == null || campusTabPane.getTabs().isEmpty()) {
            return null;
        }
        Tab selected = campusTabPane.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return null;
        }
        if (selected.getUserData() instanceof String) {
            return (String) selected.getUserData();
        }
        return selected.getText();
    }

    /**
     * @brief Configura il binding delle colonne della tabella delle aule disponibili.
     */
    @SuppressWarnings("unchecked")
    private void configuraColonneTabellaAule() {
        idColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getId()));
        TableColumn<Aula, String> nomeAulaCol = (TableColumn<Aula, String>) (TableColumn<?, ?>) nomeColumn;
        nomeAulaCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNome()));
        edificioColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getEdificio() != null ? cell.getValue().getEdificio().getNome() : "-"));
        pianoColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getPiano() != null ? cell.getValue().getPiano().getNome() : "-"));
        capienzaColumn.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getCapienza()));
    }

    /**
     * @brief Configura i filtri temporali, le strumentazioni e il listener sui tab dei Campus dello Step 1.
     */
    private void configuraFiltriStep1() {
        dataPicker.setDayCellFactory(picker -> new DateCell() {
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

        dataPicker.valueProperty().addListener((obs, oldDate, newDate) -> aggiornaOrariInizioDisponibili(newDate));

        oraFineComboBox.setDisable(true);
        oraInizioComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null) {
                oraFineComboBox.getItems().clear();
                oraFineComboBox.setValue(null);
                oraFineComboBox.setDisable(true);
            } else {
                oraFineComboBox.setDisable(false);
                oraFineComboBox.getItems().clear();
                LocalTime t = newVal.plusMinutes(30);
                while (!t.isAfter(LocalTime.of(19, 0))) {
                    oraFineComboBox.getItems().add(t);
                    t = t.plusMinutes(30);
                }
                if (oraFineComboBox.getValue() == null || !oraFineComboBox.getValue().isAfter(newVal)) {
                    if (!oraFineComboBox.getItems().isEmpty()) {
                        oraFineComboBox.setValue(oraFineComboBox.getItems().get(0));
                    }
                }
            }
            handleFilterAvailableAule();
        });

        strumentazioniMenuButton.getItems().clear();
        for (Strumentazione s : Strumentazione.values()) {
            CheckMenuItem item = new CheckMenuItem(s.getStrumentazione());
            item.setUserData(s);
            item.setOnAction(e -> handleFilterAvailableAule());
            strumentazioniMenuButton.getItems().add(item);
        }

        if (campusTabPane != null) {
            campusTabPane.getTabs().clear();
            campusTabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
                if (prenotazioneService != null && newTab != null) {
                    handleFilterAvailableAule();
                }
            });
        }
    }

    /**
     * @brief Imposta i valori temporali predefiniti validi all'avvio dello Step 1.
     */
    private void inizializzaValoriDefaultStep1() {
        LocalDate oggi = LocalDate.now();
        while (oggi.getDayOfWeek() == DayOfWeek.SUNDAY
                || (prenotazioneService != null && prenotazioneService.isGiornoFestivo(oggi))) {
            oggi = oggi.plusDays(1);
        }
        dataPicker.setValue(oggi);
        aggiornaOrariInizioDisponibili(oggi);
        if (!oraInizioComboBox.getItems().isEmpty()) {
            oraInizioComboBox.setValue(oraInizioComboBox.getItems().get(0));
        }
    }

    /**
     * @brief Aggiorna gli orari di inizio selezionabili in funzione della data scelta.
     *
     * @param dataSelezionata Data selezionata nel DatePicker.
     */
    private void aggiornaOrariInizioDisponibili(LocalDate dataSelezionata) {
        LocalTime precedente = oraInizioComboBox.getValue();
        oraInizioComboBox.getItems().clear();

        LocalTime oraMinima = LocalTime.of(8, 0);
        if (dataSelezionata != null && dataSelezionata.equals(LocalDate.now())) {
            LocalTime adesso = LocalTime.now();
            while (oraMinima.isBefore(LocalTime.of(19, 0)) && !oraMinima.isAfter(adesso)) {
                oraMinima = oraMinima.plusMinutes(30);
            }
        }

        LocalTime t = oraMinima;
        while (t.isBefore(LocalTime.of(19, 0))) {
            oraInizioComboBox.getItems().add(t);
            t = t.plusMinutes(30);
        }

        if (precedente != null && oraInizioComboBox.getItems().contains(precedente)) {
            oraInizioComboBox.setValue(precedente);
        } else if (!oraInizioComboBox.getItems().isEmpty()) {
            oraInizioComboBox.setValue(oraInizioComboBox.getItems().get(0));
        } else {
            oraInizioComboBox.setValue(null);
        }
    }

    /**
     * @brief Raccoglie l'insieme delle strumentazioni selezionate nel MenuButton.
     *
     * @return Insieme delle costanti Strumentazione selezionate.
     */
    private Set<Strumentazione> getStrumentazioniSelezionate() {
        Set<Strumentazione> selezionate = EnumSet.noneOf(Strumentazione.class);
        strumentazioniMenuButton.getItems().forEach(menuItem -> {
            if (menuItem instanceof CheckMenuItem) {
                CheckMenuItem checkItem = (CheckMenuItem) menuItem;
                if (checkItem.isSelected() && checkItem.getUserData() instanceof Strumentazione) {
                    selezionate.add((Strumentazione) checkItem.getUserData());
                }
            }
        });
        return selezionate;
    }
    
    /**
     * @brief Configura la RowFactory della tabella aule per avanzare allo Step 2 al click su una riga.
     */
    private void configuraSelezioneRigaAula() {
        auleDisponibiliTable.setRowFactory(tv -> {
            TableRow<Aula> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty() && event.getClickCount() == 1) {
                    handleSelectAula(row.getItem());
                }
            });
            return row;
        });
    }

    /**
     * @brief Evidenzia l'errore di capienza minima non valida e svuota la tabella aule.
     */
    private void segnalaCapienzaNonValida() {
        capienzaMinimaField.setStyle("-fx-background-color: #fef2f2; -fx-background-radius: 10; -fx-border-color: #dc2626; -fx-border-radius: 10; -fx-border-width: 1.5; -fx-padding: 0 12 0 12; -fx-text-fill: #b91c1c; -fx-font-size: 13px;");
        auleDisponibiliTable.getItems().clear();
        emptyAuleLabel.setText("Capienza non valida");
    }

    /**
     * @brief Ripristina lo stile predefinito del campo capienza minima.
     */
    private void ripristinaStileCapienzaValida() {
        capienzaMinimaField.setStyle("-fx-background-color: #f8fafc; -fx-background-radius: 10; -fx-border-color: #cbd5e1; -fx-border-radius: 10; -fx-border-width: 1; -fx-padding: 0 12 0 12; -fx-text-fill: #0f172a; -fx-prompt-text-fill: #94a3b8; -fx-font-size: 13px;");
    }

    /**
     * @brief Configura il binding delle colonne della tabella dei docenti disponibili nello Step 2.
     */
    @SuppressWarnings("unchecked")
    private void configuraColonneTabellaDocenti() {
        cognomeColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCognome()));
        TableColumn<Docente, String> nomeDocenteCol = (TableColumn<Docente, String>) (TableColumn<?, ?>) nomeColumn;
        nomeDocenteCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNome()));
        emailColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEmail()));
    }

    /**
     * @brief Configura i controlli e i listener di validazione dello Step 2.
     */
    private void configuraControlliStep2() {
        Label emptyDocentiLabel = new Label("Nessun docente corrispondente ai criteri di ricerca");
        emptyDocentiLabel.setStyle("-fx-text-fill: #b91c1c; -fx-font-weight: bold; -fx-font-size: 13px;");
        docentiTable.setPlaceholder(emptyDocentiLabel);

        tipoAttivitaComboBox.setItems(FXCollections.observableArrayList(TipoAttivita.values()));

        docentiTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> handleSelectDocente(newVal));
        tipoAttivitaComboBox.valueProperty().addListener((obs, oldVal, newVal) -> aggiornaStatoBottoneConferma());
        nomeAttivitaField.textProperty().addListener((obs, oldVal, newVal) -> aggiornaStatoBottoneConferma());
        dataTerminePicker.valueProperty().addListener((obs, oldVal, newVal) -> {
            validaDataTermine();
            aggiornaStatoBottoneConferma();
        });
    }

    /**
     * @brief Configura i vincoli sulle date selezionabili nel DatePicker di fine ricorrenza.
     */
    private void configuraDatePickerTermine() {
        dataTerminePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setDisable(true);
                    return;
                }
                boolean primaDiInizio = (dataPrenotazione != null && item.isBefore(dataPrenotazione));
                boolean domenica = item.getDayOfWeek() == DayOfWeek.SUNDAY;
                boolean festivo = (prenotazioneService != null && prenotazioneService.isGiornoFestivo(item));
                if (primaDiInizio || domenica || festivo) {
                    setDisable(true);
                    setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #94a3b8;");
                }
            }
        });
    }

    /**
     * @brief Verifica la validità della data di termine per una prenotazione ricorrente.
     *
     * @return true se la data è valida o la ricorrenza non è attiva; false altrimenti.
     */
    private boolean validaDataTermine() {
        if (!ricorrenteCheckBox.isSelected()) {
            nascondiErroreDataTermine();
            return true;
        }
        LocalDate termine = dataTerminePicker.getValue();
        if (termine == null || (dataPrenotazione != null && termine.isBefore(dataPrenotazione))) {
            dataTermineErrorLabel.setVisible(true);
            dataTermineErrorLabel.setManaged(true);
            return false;
        }
        nascondiErroreDataTermine();
        return true;
    }

    /**
     * @brief Nasconde la label di errore della data di termine ricorrenza.
     */
    private void nascondiErroreDataTermine() {
        dataTermineErrorLabel.setVisible(false);
        dataTermineErrorLabel.setManaged(false);
    }

    /**
     * @brief Aggiorna lo stato di abilitazione del pulsante di conferma nello Step 2.
     */
    private void aggiornaStatoBottoneConferma() {
        boolean docenteScelto = docentiTable.getSelectionModel().getSelectedItem() != null;
        boolean tipoScelto = tipoAttivitaComboBox.getValue() != null;
        boolean nomeValido = nomeAttivitaField.getText() != null && !nomeAttivitaField.getText().trim().isEmpty();
        boolean ricorrenzaValida = !ricorrenteCheckBox.isSelected()
                || (dataTerminePicker.getValue() != null
                && (dataPrenotazione == null || !dataTerminePicker.getValue().isBefore(dataPrenotazione)));

        confermaButton.setDisable(!(docenteScelto && tipoScelto && nomeValido && ricorrenzaValida));
    }

    /**
     * @brief Mostra una finestra di dialogo bloccante di errore.
     *
     * @param header Intestazione sintetica dell'errore.
     * @param message Messaggio descrittivo dell'anomalia.
     */
    private void showErrorAlert(String header, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Prenotazione");
        alert.setHeaderText(header);
        alert.setContentText(message);
        if (backButton != null && backButton.getScene() != null) {
            alert.initOwner(backButton.getScene().getWindow());
        }
        alert.showAndWait();
    }
}