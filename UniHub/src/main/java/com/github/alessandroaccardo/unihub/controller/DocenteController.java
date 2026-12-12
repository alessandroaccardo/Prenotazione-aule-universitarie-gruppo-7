/**
 * @file DocenteController.java
 *
 * @brief Controller JavaFX per la vista principale della gestione docenti.
 *
 * @details Mantiene un'interfaccia contenente la tabella dei docenti ordinata alfabeticamente
 * per cognome e nome, la barra di ricerca in tempo reale per cognome o e-mail
 * e il pulsante per l'aggiunta di un nuovo docente.
 * La selezione tramite click su una riga della tabella (gestita con RowFactory per evitare
 * riaperture accidentali durante il refresh) apre il pop-up modale SchedaDocenteController.
 *
 * @see com.github.alessandroaccardo.unihub.service.DocenteService
 * @see com.github.alessandroaccardo.unihub.service.PrenotazioneService
 * @see com.github.alessandroaccardo.unihub.model.Docente
 * @see com.github.alessandroaccardo.unihub.controller.SchedaDocenteController
 * @see com.github.alessandroaccardo.unihub.controller.AggiungiModificaDocenteController
 *
 * @author Alessandro Accardo, Francesca Catena, Francesco D'Amora
 */
package com.github.alessandroaccardo.unihub.controller;

import com.github.alessandroaccardo.unihub.exception.UniHubException;
import com.github.alessandroaccardo.unihub.model.Docente;
import com.github.alessandroaccardo.unihub.service.DocenteService;
import com.github.alessandroaccardo.unihub.service.PrenotazioneService;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseButton;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * @class DocenteController
 *
 * @brief Controller della vista principale dell'anagrafica Docenti.
 */
public class DocenteController implements Initializable {

    private static final String AGGIUNGI_MODIFICA_DOCENTE_FXML = "/com/github/alessandroaccardo/unihub/view/AggiungiModificaDocente.fxml"; // Percorso FXML della modale di aggiunta/modifica docente.

    private static final String SCHEDA_DOCENTE_FXML = "/com/github/alessandroaccardo/unihub/view/SchedaDocente.fxml"; // Percorso FXML della scheda dettaglio docente.

    @FXML
    private TextField searchField; // Barra di ricerca testuale per filtrare i docenti per cognome o e-mail.

    @FXML
    private Button addDocenteButton; // Pulsante per avviare la procedura di inserimento di un nuovo docente.

    @FXML
    private TableView<Docente> docentiTable; // Tabella principale dell'anagrafica docenti.

    @FXML
    private TableColumn<Docente, String> cognomeColumn; // Colonna della tabella associata al cognome del docente.

    @FXML
    private TableColumn<Docente, String> nomeColumn; // Colonna della tabella associata al nome del docente.

    @FXML
    private TableColumn<Docente, String> emailColumn; // Colonna della tabella associata all'e-mail istituzionale.

    private DocenteService docenteService;              // Servizio applicativo di dominio per la gestione dei docenti.
    private PrenotazioneService prenotazioneService;    // Servizio applicativo di dominio per la gestione delle prenotazioni.

    /*  -------------------- INIZIALIZZAZIONE --------------------  */

    /**
     * @brief Inietta le istanze dei servizi applicativi condivisi e carica la tabella dei docenti.
     *
     * @param docenteService Servizio applicativo per la gestione dei docenti.
     * @param prenotazioneService Servizio applicativo per la gestione delle prenotazioni.
     */
    public void setServices(DocenteService docenteService, PrenotazioneService prenotazioneService) {
        this.docenteService = docenteService;
        this.prenotazioneService = prenotazioneService;

        refreshTable();
    }

    /**
     * @brief Inizializza la TableView, la barra di ricerca in tempo reale e la RowFactory per il click sulle righe.
     *
     * @details Configura il binding delle colonne con le proprietà di Docente, collega il listener
     * di ricerca reattiva sul testo digitato e imposta una RowFactory sul click primario del mouse
     * per aprire la scheda di dettaglio evitando aperture involontarie durante il refresh della tabella.
     *
     * @param location Percorso relativo delle risorse FXML.
     * @param resources Bundle di risorse localizzate.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        cognomeColumn.setCellValueFactory(new PropertyValueFactory<>("cognome"));
        nomeColumn.setCellValueFactory(new PropertyValueFactory<>("nome"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));

        // Placeholder vuoto di default quando l'archivio non contiene docenti (FI2.1)
        docentiTable.setPlaceholder(new Label(""));

        // Ricerca reattiva ad ogni variazione del testo (FI2.2)
        searchField.textProperty().addListener((obs, oldVal, newVal) -> handleSearch());

        // RowFactory: apre SchedaDocente solo su esplicito click dell'operatore su una riga popolata
        docentiTable.setRowFactory(tv -> {
            TableRow<Docente> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty() && event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 1) {
                    Docente selezionato = row.getItem();
                    openPopUpDettaglioDocente(selezionato);
                    docentiTable.getSelectionModel().clearSelection();
                }
            });
            return row;
        });
    }

    /**
     * @brief Ricarica la tabella dei docenti mantenendo l'ordinamento alfabetico per cognome e nome.
     *
     * @details Se è attivo un filtro nella barra di ricerca, riapplica la ricerca corrente;
     * altrimenti carica l'intero elenco ordinato tramite DocenteService.sortDocente() e forza
     * il ridisegno della TableView tramite refresh().
     */
    public void refreshTable() {
        if (docenteService == null) {
            return;
        }
        String filtroCorrente = (searchField != null && searchField.getText() != null)
                ? searchField.getText().trim()
                : "";
        if (!filtroCorrente.isEmpty()) {
            handleSearch();
            return;
        }

        try {
            docentiTable.getSelectionModel().clearSelection();
            docentiTable.setPlaceholder(new Label(""));
            List<Docente> docenti = docenteService.sortDocente();
            docentiTable.setItems(FXCollections.observableArrayList(docenti));
            docentiTable.refresh();
        } catch (UniHubException e) {
            showErrorAlert("Errore caricamento docenti", e.getMessage());
        }
    }

    /*  -------------------- HANDLER --------------------  */

    /**
     * @brief Filtra reattivamente la tabella dei docenti per cognome o e-mail.
     *
     * @details Se la barra di ricerca è vuota ripristina l'elenco completo ordinato;
     * se la ricerca non produce risultati mostra il messaggio dedicato nel placeholder della tabella.
     */
    @FXML
    private void handleSearch() {
        if (docenteService == null) {
            return;
        }
        String query = (searchField.getText() != null) ? searchField.getText().trim() : "";

        try {
            docentiTable.getSelectionModel().clearSelection();
            if (query.isEmpty()) {
                docentiTable.setPlaceholder(new Label(""));
                docentiTable.setItems(FXCollections.observableArrayList(docenteService.sortDocente()));
                docentiTable.refresh();
            } else {
                List<Docente> risultati = docenteService.findDocente(query);
                if (risultati.isEmpty()) {
                    docentiTable.setPlaceholder(new Label("Nessun docente corrispondente ai criteri di ricerca"));
                } else {
                    docentiTable.setPlaceholder(new Label(""));
                }
                docentiTable.setItems(FXCollections.observableArrayList(risultati));
                docentiTable.refresh();
            }
        } catch (UniHubException e) {
            showErrorAlert("Errore durante la ricerca", e.getMessage());
        }
    }

    /**
     * @brief Apre il pop-up modale AggiungiModificaDocenteController per la creazione di un nuovo docente.
     *
     * @details Carica AggiungiModificaDocente.fxml in modalità WINDOW_MODAL rispetto alla vista corrente,
     * inizializzando il form in modalità inserimento (docenteDaModificare = null) e intercettando la
     * chiusura tramite 'X' per mostrare lo stesso pop-up di conferma del pulsante "ANNULLA".
     *
     * @param event L'evento di azione generato dalla pressione del bottone "Aggiungi".
     */
    @FXML
    private void handleAddDocente(ActionEvent event) {
        if (docenteService == null) {
            showErrorAlert("Errore di inizializzazione", "Servizio docenti non disponibile.");
            return;
        }
        try {
            URL fxmlUrl = getClass().getResource(AGGIUNGI_MODIFICA_DOCENTE_FXML);
            if (fxmlUrl == null) {
                throw new IOException("Risorsa FXML non trovata nel classpath: " + AGGIUNGI_MODIFICA_DOCENTE_FXML);
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            AggiungiModificaDocenteController controller = loader.getController();
            controller.initData(docenteService, null, this);

            Stage modalStage = new Stage();
            modalStage.setTitle("Aggiungi docente");
            modalStage.initModality(Modality.WINDOW_MODAL);
            modalStage.initOwner(addDocenteButton.getScene().getWindow());
            modalStage.setScene(new Scene(root));
            modalStage.setResizable(false);
            modalStage.setOnCloseRequest(e -> {
                e.consume();
                controller.richiediChiusuraConConferma();
            });
            modalStage.showAndWait();
        } catch (IOException e) {
            showErrorAlert("Errore apertura finestra",
                    "Impossibile aprire la finestra di inserimento docente:\n" + e.getMessage());
        }
    }

    /**
     * @brief Apre il pop-up modale SchedaDocenteController alla selezione di un docente dalla tabella.
     *
     * @details Carica SchedaDocente.fxml in modalità WINDOW_MODAL e inietta il docente selezionato,
     * i servizi applicativi e il riferimento a questo controller per consentire l'aggiornamento
     * della tabella a seguito di modifica o eliminazione.
     *
     * @param docente Il docente selezionato dalla riga della TableView.
     */
    private void openPopUpDettaglioDocente(Docente docente) {
        if (docente == null || docenteService == null) {
            return;
        }
        try {
            URL fxmlUrl = getClass().getResource(SCHEDA_DOCENTE_FXML);
            if (fxmlUrl == null) {
                throw new IOException("Risorsa FXML non trovata nel classpath: " + SCHEDA_DOCENTE_FXML);
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            SchedaDocenteController controller = loader.getController();
            controller.initData(docente, docenteService, prenotazioneService, this);

            Stage modalStage = new Stage();
            modalStage.setTitle("Scheda docente");
            modalStage.initModality(Modality.WINDOW_MODAL);
            modalStage.initOwner(docentiTable.getScene().getWindow());
            modalStage.setScene(new Scene(root));
            modalStage.setResizable(false);
            modalStage.showAndWait();
        } catch (IOException e) {
            showErrorAlert("Errore apertura scheda", "Impossibile aprire la scheda dettaglio del docente:\n" + e.getMessage());
        }
    }

    /*  -------------------- METODI PRIVATI DI SUPPORTO --------------------  */

    /**
     * @brief Visualizza una finestra di dialogo bloccante in caso di errore applicativo o I/O.
     *
     * @param header Intestazione sintetica dell'errore.
     * @param message Messaggio descrittivo dell'anomalia.
     */
    private void showErrorAlert(String header, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Gestione Docenti");
        alert.setHeaderText(header);
        alert.setContentText(message);
        if (docentiTable != null && docentiTable.getScene() != null) {
            alert.initOwner(docentiTable.getScene().getWindow());
        }
        alert.showAndWait();
    }
}