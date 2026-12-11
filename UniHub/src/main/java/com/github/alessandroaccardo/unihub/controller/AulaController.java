/**
 * @file AulaController.java
 *
 * @brief Controller JavaFX per la vista principale della gestione aule.
 *
 * @details Mantiene un'interfaccia snella contenente la tabella delle aule filtrata per Campus
 * (TabPane popolata dinamicamente dai Campus presenti in StrutturaService), la barra di ricerca
 * in tempo reale per nome, codice ID o capienza minima, i filtri combinati per dotazioni
 * strumentali e stato di inagibilità (di default sono mostrate solo le aule agibili;
 * spuntando la checkbox dedicata vengono mostrate esclusivamente le aule inagibili) e il pulsante
 * per l'inserimento di una nuova aula.
 * La selezione tramite click su una riga della tabella (gestita con RowFactory per evitare
 * riaperture accidentali durante il refresh) apre il pop-up modale SchedaAulaController.
 *
 * @see com.github.alessandroaccardo.unihub.service.AulaService
 * @see com.github.alessandroaccardo.unihub.service.StrutturaService
 * @see com.github.alessandroaccardo.unihub.service.PrenotazioneService
 * @see com.github.alessandroaccardo.unihub.model.Aula
 * @see com.github.alessandroaccardo.unihub.model.Strumentazione
 * @see com.github.alessandroaccardo.unihub.controller.SchedaAulaController
 * @see com.github.alessandroaccardo.unihub.controller.AggiungiModificaAulaController
 *
 * @author Alessandro Accardo, Francesca Catena, Francesco D'Amora
 */
package com.github.alessandroaccardo.unihub.controller;

import com.github.alessandroaccardo.unihub.exception.UniHubException;
import com.github.alessandroaccardo.unihub.model.Aula;
import com.github.alessandroaccardo.unihub.model.Campus;
import com.github.alessandroaccardo.unihub.model.Strumentazione;
import com.github.alessandroaccardo.unihub.service.AulaService;
import com.github.alessandroaccardo.unihub.service.PrenotazioneService;
import com.github.alessandroaccardo.unihub.service.StrutturaService;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Set;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * @class AulaController
 *
 * @brief Controller della vista principale dell'anagrafica Aule.
 */
public class AulaController implements Initializable {
    private static final String AGGIUNGI_MODIFICA_AULA_FXML = "/com/github/alessandroaccardo/unihub/view/AggiungiModificaAula.fxml"; // Percorso FXML della modale di aggiunta/modifica aula.

    private static final String SCHEDA_AULA_FXML = "/com/github/alessandroaccardo/unihub/view/SchedaAula.fxml"; // Percorso FXML della scheda dettaglio aula.

    @FXML
    private TextField searchField; // Barra di ricerca testuale per nome, codice ID o capienza minima.

    @FXML
    private Button addButton; // Pulsante per avviare la procedura di inserimento di una nuova aula.

    @FXML
    private Label errorLabel; // Banner informativo mostrato quando i filtri o la ricerca non producono risultati.

    @FXML
    private MenuButton strumentazioniMenuButton; // Menu a tendina multi-selezione per filtrare per dotazioni strumentali.

    @FXML
    private CheckBox inagibiliCheckBox; // Spunta per visualizzare esclusivamente le aule contrassegnate come inagibili.

    @FXML
    private TabPane campusTabPane; // Contenitore a schede popolato dinamicamente con i Campus presenti in archivio.

    @FXML
    private TableView<Aula> auleTable; // Tabella principale dell'anagrafica aule.

    @FXML
    private TableColumn<Aula, String> idColumn; // Colonna associata al codice identificativo univoco dell'aula.

    @FXML
    private TableColumn<Aula, String> nomeColumn; // Colonna associata alla denominazione dell'aula.

    @FXML
    private TableColumn<Aula, String> edificioColumn; // Colonna associata al nome dell'edificio.

    @FXML
    private TableColumn<Aula, String> pianoColumn; // Colonna associata al nome del piano.

    @FXML
    private TableColumn<Aula, Integer> capienzaColumn; // Colonna associata alla capienza massima dell'aula.

    private AulaService aulaService;                    // Servizio applicativo per la gestione delle aule.
    private StrutturaService strutturaService;          // Servizio applicativo per la gerarchia delle strutture.
    private PrenotazioneService prenotazioneService;    // Servizio applicativo per la gestione delle prenotazioni.

    /*  -------------------- INIZIALIZZAZIONE --------------------  */

    /**
     * @brief Inietta le istanze dei servizi applicativi condivisi, aggiorna i tab dei Campus e popola la tabella.
     *
     * @param aulaService Servizio applicativo per la gestione delle aule.
     * @param strutturaService Servizio applicativo per l'albero delle strutture.
     * @param prenotazioneService Servizio applicativo per la gestione delle prenotazioni.
     */
    public void setServices(AulaService aulaService, StrutturaService strutturaService, PrenotazioneService prenotazioneService) {
        this.aulaService = aulaService;
        this.strutturaService = strutturaService;
        this.prenotazioneService = prenotazioneService;

        refreshTable();
    }

    /**
     * @brief Inizializza la TableView, il menu delle strumentazioni, i listener dei filtri e la RowFactory.
     *
     * @details Configura le colonne della tabella, popola dinamicamente il MenuButton con le costanti
     * dell'enum Strumentazione, registra il listener sul cambio tab del Campus e imposta la RowFactory
     * sul click primario del mouse per aprire SchedaAulaController evitando aperture involontarie al refresh.
     *
     * @param location Percorso relativo delle risorse FXML.
     * @param resources Bundle di risorse localizzate.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nomeColumn.setCellValueFactory(new PropertyValueFactory<>("nome"));
        edificioColumn.setCellValueFactory(cellData -> {
            Aula aula = cellData.getValue();
            String nomeEdificio = (aula != null && aula.getEdificio() != null)
                    ? aula.getEdificio().getNome()
                    : "";
            return new SimpleStringProperty(nomeEdificio);
        });
        pianoColumn.setCellValueFactory(cellData -> {
            Aula aula = cellData.getValue();
            String nomePiano = (aula != null && aula.getPiano() != null)
                    ? aula.getPiano().getNome()
                    : "";
            return new SimpleStringProperty(nomePiano);
        });
        capienzaColumn.setCellValueFactory(new PropertyValueFactory<>("capienza"));

        auleTable.setPlaceholder(new Label(""));
        nascondiBannerErrore();

        inizializzaMenuStrumentazioni();

        if (campusTabPane != null) {
            campusTabPane.getTabs().clear();
            campusTabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
                if (aulaService != null && newTab != null) {
                    applicaFiltri();
                }
            });
        }

        auleTable.setRowFactory(tv -> {
            TableRow<Aula> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty()
                        && event.getButton() == MouseButton.PRIMARY
                        && event.getClickCount() == 1) {
                    Aula selezionata = row.getItem();
                    openPopUpDettaglioAula(selezionata);
                    auleTable.getSelectionModel().clearSelection();
                }
            });
            return row;
        });
    }

    /**
     * @brief Sincronizza i tab dei Campus con l'archivio strutture e ricarica la tabella delle aule.
     */
    public void refreshTable() {
        if (aulaService == null) {
            return;
        }
        sincronizzaTabCampus();
        applicaFiltri();
    }

    /*  -------------------- HANDLER --------------------  */

    /**
     * @brief Gestisce la digitazione in tempo reale nella barra di ricerca (collegato a onKeyReleased).
     *
     * @param event Evento da tastiera generato su  searchField.
     */
    @FXML
    private void handleSearch(KeyEvent event) {
        applicaFiltri();
    }

    /**
     * @brief Applica i filtri combinati alla variazione dei controlli di filtraggio (collegato a onAction).
     *
     * @param event Evento di azione generato dal controllo (es.  inagibiliCheckBox o  CheckMenuItem).
     */
    @FXML
    private void handleFilter(ActionEvent event) {
        applicaFiltri();
    }

    /**
     * @brief Apre il pop-up modale AggiungiModificaAulaController per l'inserimento di una nuova aula.
     *
     * @details Carica AggiungiModificaAula.fxml in modalità WINDOW_MODAL rispetto alla vista corrente,
     * inizializzando il form in modalità inserimento e intercettando la chiusura tramite 'X' per
     * richiedere la conferma di annullamento.
     *
     * @param event L'evento di azione generato dalla pressione del bottone "Aggiungi +".
     */
    @FXML
    private void handleAddAula(ActionEvent event) {
        if (aulaService == null || strutturaService == null) {
            showErrorAlert("Errore di inizializzazione", "Servizi aule o strutture non disponibili.");
            return;
        }
        try {
            URL fxmlUrl = getClass().getResource(AGGIUNGI_MODIFICA_AULA_FXML);
            if (fxmlUrl == null) {
                throw new IOException("Risorsa FXML non trovata nel classpath: " + AGGIUNGI_MODIFICA_AULA_FXML);
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            AggiungiModificaAulaController controller = loader.getController();
            controller.initData(aulaService, strutturaService, null, this);

            Stage modalStage = new Stage();
            modalStage.setTitle("Aggiungi aula");
            modalStage.initModality(Modality.WINDOW_MODAL);
            modalStage.initOwner(addButton.getScene().getWindow());
            modalStage.setScene(new Scene(root));
            modalStage.setResizable(false);
            modalStage.setOnCloseRequest(e -> {
                e.consume();
                controller.richiediChiusuraConConferma();
            });
            modalStage.showAndWait();
        } catch (IOException e) {
            showErrorAlert("Errore apertura finestra",
                    "Impossibile aprire la finestra di inserimento aula:\n" + e.getMessage());
        }
    }

    /**
     * @brief Apre il pop-up modale SchedaAulaController alla selezione di un'aula dalla tabella.
     *
     * @param aula L'aula selezionata dalla riga della TableView.
     */
    private void openPopUpDettaglioAula(Aula aula) {
        if (aula == null || aulaService == null) {
            return;
        }
        try {
            URL fxmlUrl = getClass().getResource(SCHEDA_AULA_FXML);
            if (fxmlUrl == null) {
                throw new IOException("Risorsa FXML non trovata nel classpath: " + SCHEDA_AULA_FXML);
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            SchedaAulaController controller = loader.getController();
            controller.initData(aula, aulaService, strutturaService, prenotazioneService, this);

            Stage modalStage = new Stage();
            modalStage.setTitle("Scheda aula");
            modalStage.initModality(Modality.WINDOW_MODAL);
            modalStage.initOwner(auleTable.getScene().getWindow());
            modalStage.setScene(new Scene(root));
            modalStage.setResizable(false);
            modalStage.showAndWait();
        } catch (IOException e) {
            showErrorAlert("Errore apertura scheda",
                    "Impossibile aprire la scheda dettaglio dell'aula:\n" + e.getMessage());
        }
    }

    /*  -------------------- METODI PRIVATI DI SUPPORTO --------------------  */

    /**
     * @brief Popola dinamicamente il MenuButton delle strumentazioni con CheckMenuItem reattivi.
     */
    private void inizializzaMenuStrumentazioni() {
        if (strumentazioniMenuButton == null) {
            return;
        }
        strumentazioniMenuButton.getItems().clear();
        for (Strumentazione s : Strumentazione.values()) {
            CheckMenuItem item = new CheckMenuItem(s.getStrumentazione());
            item.setUserData(s);
            item.setOnAction(e -> {
                aggiornaEtichettaStrumentazioni();
                applicaFiltri();
            });
            strumentazioniMenuButton.getItems().add(item);
        }
    }

    /**
     * @brief Aggiorna il testo di riepilogo sul pulsante delle strumentazioni in base alle spunte attive.
     */
    private void aggiornaEtichettaStrumentazioni() {
        Set<Strumentazione> selezionate = getStrumentazioniSelezionate();
        if (selezionate.isEmpty()) {
            strumentazioniMenuButton.setText("Strumentazioni");
        } else {
            strumentazioniMenuButton.setText("Strumentazioni (" + selezionate.size() + ")");
        }
    }

    /**
     * @brief Sincronizza i Tab del TabPane con i Campus effettivamente registrati in StrutturaService.
     *
     * @details Se StrutturaService non contiene alcun Campus, svuota completamente campusTabPane
     * affinché risulti vuoto finché l'operatore non aggiunge almeno un Campus.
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
     * @brief Esegue il filtraggio combinato su Campus, testo/capienza, strumentazioni e stato di agibilità.
     *
     * @details Se non è presente alcun Campus nella TabPane mantiene la tabella vuota.
     * Di default (inagibiliCheckBox non selezionata) mostra esclusivamente le aule agibili;
     * quando inagibiliCheckBox è spuntata mostra esclusivamente le aule inagibili.
     */
    private void applicaFiltri() {
        if (aulaService == null) {
            return;
        }

        String nomeCampus = getCampusSelezionato();
        Set<Strumentazione> strumentazioniRichieste = getStrumentazioniSelezionate();
        boolean soloInagibili = (inagibiliCheckBox != null && inagibiliCheckBox.isSelected());
        String query = (searchField != null && searchField.getText() != null)
                ? searchField.getText().trim()
                : "";

        if (nomeCampus == null || nomeCampus.trim().isEmpty()) {
            auleTable.getSelectionModel().clearSelection();
            auleTable.setItems(FXCollections.observableArrayList());
            auleTable.refresh();
            boolean filtriAttivi = !query.isEmpty() || !strumentazioniRichieste.isEmpty() || soloInagibili;
            if (filtriAttivi) {
                mostraBannerErrore();
            } else {
                nascondiBannerErrore();
            }
            return;
        }

        try {
            auleTable.getSelectionModel().clearSelection();

            // Se soloInagibili è false, passiamo agibile=true così AulaService restituisce solo le aule agibili.
            // Se soloInagibili è true, passiamo agibile=false e filtriamo poi per !a.isAgibile().
            List<Aula> base = aulaService.filterAule(nomeCampus, null, null, 0, strumentazioniRichieste, !soloInagibili);
            List<Aula> filtrate = new ArrayList<>();

            Integer capienzaMinima = parseCapienzaPositiva(query);
            String queryLower = query.toLowerCase();

            for (Aula a : base) {
                if (soloInagibili && a.isAgibile()) {
                    continue;
                }
                if (!soloInagibili && !a.isAgibile()) {
                    continue;
                }
                if (!query.isEmpty()) {
                    boolean matchId = a.getId() != null && a.getId().toLowerCase().contains(queryLower);
                    boolean matchNome = a.getNome() != null && a.getNome().toLowerCase().contains(queryLower);
                    boolean matchCapienza = (capienzaMinima != null && a.getCapienza() >= capienzaMinima.intValue());
                    if (!matchId && !matchNome && !matchCapienza) {
                        continue;
                    }
                }
                filtrate.add(a);
            }

            auleTable.setItems(FXCollections.observableArrayList(filtrate));
            auleTable.refresh();

            boolean filtriAttivi = !query.isEmpty() || !strumentazioniRichieste.isEmpty() || soloInagibili;
            if (filtrate.isEmpty() && filtriAttivi) {
                mostraBannerErrore();
            } else {
                nascondiBannerErrore();
            }
        } catch (UniHubException e) {
            showErrorAlert("Errore durante il filtraggio delle aule", e.getMessage());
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
     * @brief Raccoglie tutte le strumentazioni attualmente selezionate nel MenuButton.
     *
     * @return Insieme delle costanti Strumentazione spuntate dall'operatore.
     */
    private Set<Strumentazione> getStrumentazioniSelezionate() {
        Set<Strumentazione> selezionate = EnumSet.noneOf(Strumentazione.class);
        if (strumentazioniMenuButton == null) {
            return selezionate;
        }
        for (MenuItem mi : strumentazioniMenuButton.getItems()) {
            if (mi instanceof CheckMenuItem) {
                CheckMenuItem cmi = (CheckMenuItem) mi;
                if (cmi.isSelected() && cmi.getUserData() instanceof Strumentazione) {
                    selezionate.add((Strumentazione) cmi.getUserData());
                }
            }
        }
        return selezionate;
    }

    /**
     * @brief Tenta di interpretare la stringa di ricerca come capienza minima intera positiva.
     *
     * @param testo Testo digitato nella barra di ricerca.
     *
     * @return L'intero positivo se testo rappresenta un numero > 0; null altrimenti.
     */
    private Integer parseCapienzaPositiva(String testo) {
        if (testo == null || testo.isEmpty()) {
            return null;
        }
        try {
            int valore = Integer.parseInt(testo);
            return (valore > 0) ? Integer.valueOf(valore) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * @brief Mostra il banner di nessun risultato trovato (FI3.2).
     */
    private void mostraBannerErrore() {
        if (errorLabel != null) {
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
        }
    }

    /**
     * @brief Nasconde il banner di nessun risultato azzerandone l'ingombro nel layout.
     */
    private void nascondiBannerErrore() {
        if (errorLabel != null) {
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
        }
    }

    /**
     * @brief Visualizza una finestra di dialogo bloccante in caso di errore applicativo o I/O.
     *
     * @param header Intestazione sintetica dell'errore.
     * @param message Messaggio descrittivo dell'anomalia.
     */
    private void showErrorAlert(String header, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Gestione Aule");
        alert.setHeaderText(header);
        alert.setContentText(message);
        if (auleTable != null && auleTable.getScene() != null) {
            alert.initOwner(auleTable.getScene().getWindow());
        }
        alert.showAndWait();
    }
}