/**
 * @file NavbarController.java
 *
 * @brief Controller per la barra di navigazione fissa e il cambio delle viste principali.
 *
 * @details Gestisce il passaggio tra le schermate Docenti, Aule e Prenotazioni, l'evidenziazione
 * della sezione attiva e la terminazione della sessione tramite Logout.
 *
 * @see com.github.alessandroaccardo.unihub.UniHubApp
 * @see com.github.alessandroaccardo.unihub.service.OperatoreService
 * @see com.github.alessandroaccardo.unihub.controller.DocenteController
 * @see com.github.alessandroaccardo.unihub.controller.AulaController
 * @see com.github.alessandroaccardo.unihub.controller.PrenotazioneController
 * @see com.github.alessandroaccardo.unihub.controller.LoginController
 *
 * @author Alessandro Accardo, Francesca Catena, Francesco D'Amora
 */
package com.github.alessandroaccardo.unihub.controller;

import com.github.alessandroaccardo.unihub.UniHubApp;
import com.github.alessandroaccardo.unihub.service.AulaService;
import com.github.alessandroaccardo.unihub.service.DocenteService;
import com.github.alessandroaccardo.unihub.service.OperatoreService;
import com.github.alessandroaccardo.unihub.service.PrenotazioneService;
import com.github.alessandroaccardo.unihub.service.StrutturaService;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

/**
 * @class NavbarController
 *
 * @brief Gestore della barra di navigazione laterale post-login.
 */
public class NavbarController implements Initializable {
    private static final String DOCENTE_FXML = "/com/github/alessandroaccardo/unihub/view/Docente.fxml";
    private static final String AULA_FXML = "/com/github/alessandroaccardo/unihub/view/Aula.fxml";
    private static final String PRENOTAZIONE_FXML = "/com/github/alessandroaccardo/unihub/view/Prenotazione.fxml";

    private static final String ACTIVE_BUTTON_STYLE = "-fx-background-color: #eff6ff; -fx-background-radius: 10; -fx-border-color: #bfdbfe; -fx-border-radius: 10; -fx-text-fill: #1d4ed8; -fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 0 14 0 14; -fx-cursor: hand;";
    private static final String INACTIVE_BUTTON_STYLE = "-fx-background-color: transparent; -fx-background-radius: 10; -fx-text-fill: #334155; -fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 0 14 0 14; -fx-cursor: hand;";

    @FXML
    private Button docentiButton;

    @FXML
    private Button auleButton;

    @FXML
    private Button prenotazioniButton;

    @FXML
    private StackPane contentArea;

    private OperatoreService operatoreService;
    private DocenteService docenteService;
    private AulaService aulaService;
    private PrenotazioneService prenotazioneService;
    private StrutturaService strutturaService;
    private UniHubApp mainApp;

    /*  -------------------- INIZIALIZZAZIONE --------------------  */

    /**
     * @brief Inietta il riferimento all'applicazione principale per gestire il ritorno al Login al Logout.
     *
     * @param mainApp Istanza di UniHubApp responsabile del cambio scena sullo Stage principale.
     */
    public void setMainApp(UniHubApp mainApp) {
        this.mainApp = mainApp;
    }

    /**
     * @brief Inietta le istanze condivise dei Servizi applicativi nel controller principale della navigazione
     *        e carica la vista predefinita (Docenti).
     *
     * @param operatoreService Servizio di gestione sessione e autenticazione.
     * @param docenteService Servizio di gestione anagrafica docenti.
     * @param aulaService Servizio di gestione anagrafica e agibilità aule.
     * @param prenotazioneService Servizio di gestione agenda e prenotazioni.
     * @param strutturaService Servizio di gestione albero gerarchico delle strutture.
     */
    public void initServices(OperatoreService operatoreService, DocenteService docenteService, AulaService aulaService,
            PrenotazioneService prenotazioneService, StrutturaService strutturaService) {
        this.operatoreService = operatoreService;
        this.docenteService = docenteService;
        this.aulaService = aulaService;
        this.prenotazioneService = prenotazioneService;
        this.strutturaService = strutturaService;

        // Dopo il login l'operatore viene indirizzato alla schermata Docenti
        loadView(DOCENTE_FXML);
    }

    /**
     * @brief Inizializza la barra di navigazione.
     *
     * @details Il caricamento della vista predefinita (Docenti) viene delegato a initServices(...)
     * in quanto durante initialize() le dipendenze dei servizi non sono ancora state iniettate.
     *
     * @param location Percorso relativo delle risorse FXML.
     * @param resources Bundle di risorse localizzate.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Nessuna operazione dipendente dai servizi qui: i servizi arrivano subito dopo in initServices(...)
        aggiornaStatoPulsanti(DOCENTE_FXML);
    }

    /*  -------------------- HANDLER --------------------  */

    /**
     * @brief Mostra la schermata di gestione dell'anagrafica Docenti.
     *
     * @param event L'evento di azione generato dalla pressione del bottone nella vista FXML.
     *
     * @see com.github.alessandroaccardo.unihub.controller.DocenteController
     */
    @FXML
    private void handleDocenti(ActionEvent event) {
        loadView(DOCENTE_FXML);
    }

    /**
     * @brief Mostra la schermata di gestione dell'anagrafica e struttura Aule.
     *
     * @param event L'evento di azione generato dalla pressione del bottone nella vista FXML.
     */
    @FXML
    private void handleAule(ActionEvent event) {
        loadView(AULA_FXML);
    }

    /**
     * @brief Mostra la schermata di gestione dell'agenda delle Prenotazioni.
     *
     * @param event L'evento di azione generato dalla pressione del bottone nella vista FXML.
     */
    @FXML
    private void handlePrenotazioni(ActionEvent event) {
        loadView(PRENOTAZIONE_FXML);
    }

    /**
     * @brief Termina la sessione dell'operatore tramite OperatoreService e torna al Login.
     *
     * @param event L'evento di azione generato dalla pressione del tasto di Logout.
     */
    @FXML
    private void handleLogout(ActionEvent event) {
        if (operatoreService != null) {
            operatoreService.logout();
        }
        if (mainApp == null) {
            mostraErroreNavigazione("Navigatore principale non configurato per il ritorno al Login.");
            return;
        }
        try {
            mainApp.mostraLogin();
        } catch (IOException e) {
            mostraErroreNavigazione("Impossibile ripristinare la schermata di Login:\n" + e.getMessage());
        }
    }

    /*  -------------------- CARICAMENTO VISTA SELEZIONATA --------------------  */

    /**
     * @brief Carica dinamicamente la vista FXML selezionata nell'area centrale e inietta i servizi di dominio al controller figlio.
     *
     * @param fxmlPath Percorso del file FXML da caricare.
     */
    public void loadView(String fxmlPath) {
        try {
            URL fxmlUrl = getClass().getResource(fxmlPath);
            if (fxmlUrl == null) {
                throw new IOException("Risorsa FXML non trovata nel classpath: " + fxmlPath);
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent view = loader.load();
            Object controller = loader.getController();

            if (controller instanceof DocenteController) {
                ((DocenteController) controller).setServices(docenteService, prenotazioneService);
            } else if (controller instanceof AulaController) {
                ((AulaController) controller).setServices(aulaService, strutturaService, prenotazioneService);
            } else if (controller instanceof PrenotazioneController) {
                ((PrenotazioneController) controller).setServices(prenotazioneService, aulaService, docenteService, this);
            }

            contentArea.getChildren().setAll(view);
            aggiornaStatoPulsanti(fxmlPath);
        } catch (IOException e) {
            mostraErroreNavigazione("Impossibile caricare la vista richiesta (" + fxmlPath + "):\n" + e.getMessage());
        }
    }
    
    /**
     * @brief Sostituisce direttamente la vista corrente nell'area centrale della shell.
     *
     * @param view Il nodo radice della nuova schermata da visualizzare.
     */
    public void setView(Parent view) {
        if (contentArea != null && view != null) {
            contentArea.getChildren().setAll(view);
        }
    }

    /**
     * @brief Evidenzia il pulsante corrispondente alla sezione attiva e riporta gli altri allo stato inattivo.
     *
     * @param fxmlPath Percorso della vista attualmente caricata.
     */
    private void aggiornaStatoPulsanti(String fxmlPath) {
        if (docentiButton != null) {
            docentiButton.setStyle(DOCENTE_FXML.equals(fxmlPath) ? ACTIVE_BUTTON_STYLE : INACTIVE_BUTTON_STYLE);
        }
        if (auleButton != null) {
            auleButton.setStyle(AULA_FXML.equals(fxmlPath) ? ACTIVE_BUTTON_STYLE : INACTIVE_BUTTON_STYLE);
        }
        if (prenotazioniButton != null) {
            prenotazioniButton.setStyle(PRENOTAZIONE_FXML.equals(fxmlPath) ? ACTIVE_BUTTON_STYLE : INACTIVE_BUTTON_STYLE);
        }
    }

    /**
     * @brief Visualizza una finestra di errore in caso di fallimento nel caricamento di una vista FXML.
     *
     * @param messaggio Dettaglio dell'errore riscontrato.
     */
    private void mostraErroreNavigazione(String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Errore di Navigazione");
        alert.setHeaderText("Caricamento vista non riuscito");
        alert.setContentText(messaggio);
        alert.showAndWait();
    }
}