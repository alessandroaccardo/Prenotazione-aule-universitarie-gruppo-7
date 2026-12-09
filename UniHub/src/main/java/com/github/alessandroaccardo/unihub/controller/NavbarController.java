/**
 * @file NavbarController.java
 *
 * @brief Controller per la barra di navigazione fissa e il cambio delle viste principali.
 *
 * @details Gestisce il passaggio tra le schermate Docenti, Aule e Prenotazioni e la terminazione
 * della sessione tramite Logout.
 *
 * @see com.github.alessandroaccardo.unihub.UniHubApp
 * @see com.github.alessandroaccardo.unihub.service.OperatoreService
 * @see com.github.alessandroaccardo.unihub.controller.DocentiController
 * @see com.github.alessandroaccardo.unihub.controller.AuleController
 * @see com.github.alessandroaccardo.unihub.controller.PrenotazioniController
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
import javafx.scene.layout.StackPane;

/**
 * @class NavbarController
 *
 * @brief Gestore della barra di navigazione laterale post-login.
 */
public class NavbarController implements Initializable {
    private static final String DOCENTI_FXML = "/com/github/alessandroaccardo/unihub/view/Docenti.fxml";
    private static final String AULE_FXML = "/com/github/alessandroaccardo/unihub/view/Aule.fxml";
    private static final String PRENOTAZIONI_FXML = "/com/github/alessandroaccardo/unihub/view/Prenotazioni.fxml";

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

        // UC1 / FI1.2: dopo il login l'operatore viene indirizzato alla schermata Docenti
        loadView(DOCENTI_FXML);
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
    }

    /*  -------------------- HANDLER --------------------  */

    /**
     * @brief Mostra la schermata di gestione dell'anagrafica Docenti.
     *
     * @param event L'evento di azione generato dalla pressione del bottone nella vista FXML.
     *
     * @see com.github.alessandroaccardo.unihub.controller.DocentiController
     */
    @FXML
    private void handleDocenti(ActionEvent event) {
        loadView(DOCENTI_FXML);
    }

    /**
     * @brief Mostra la schermata di gestione dell'anagrafica e struttura Aule.
     *
     * @param event L'evento di azione generato dalla pressione del bottone nella vista FXML.
     */
    @FXML
    private void handleAule(ActionEvent event) {
        loadView(AULE_FXML);
    }

    /**
     * @brief Mostra la schermata di gestione dell'agenda delle Prenotazioni.
     *
     * @param event L'evento di azione generato dalla pressione del bottone nella vista FXML.
     */
    @FXML
    private void handlePrenotazioni(ActionEvent event) {
        loadView(PRENOTAZIONI_FXML);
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

            if (controller instanceof DocentiController) {
                ((DocentiController) controller).setServices(docenteService, prenotazioneService);
            } else if (controller instanceof AuleController) {
                ((AuleController) controller).setServices(aulaService, strutturaService, prenotazioneService);
            } else if (controller instanceof PrenotazioniController) {
                ((PrenotazioniController) controller).setServices(prenotazioneService, aulaService, docenteService, this);
            }

            contentArea.getChildren().setAll(view);
        } catch (IOException e) {
            mostraErroreNavigazione("Impossibile caricare la vista richiesta (" + fxmlPath + "):\n" + e.getMessage());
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