/**
 * @file UniHubApp.java
 *
 * @brief Classe di avvio principale dell'applicazione gestionale UniHub.
 *
 * @details Estende javafx.application.Application e agisce come punto di ingresso
 * dell'applicazione desktop stand-alone. Istanzia lo strato di persistenza (DAO CSV),
 * costruisce lo strato dei servizi applicativi (Service Layer), carica il layout FXML iniziale
 * della schermata di Login, coordina la transizione verso l'area gestionale principale
 * (NavbarController) e gestisce eventuali errori fatali di avvio tramite Alert bloccante.
 *
 * @see javafx.application.Application
 * @see com.github.alessandroaccardo.unihub.controller.LoginController
 * @see com.github.alessandroaccardo.unihub.controller.NavbarController
 * @see com.github.alessandroaccardo.unihub.service.OperatoreService
 * @see com.github.alessandroaccardo.unihub.service.DocenteService
 * @see com.github.alessandroaccardo.unihub.service.AulaService
 * @see com.github.alessandroaccardo.unihub.service.PrenotazioneService
 * @see com.github.alessandroaccardo.unihub.service.StrutturaService
 * @see com.github.alessandroaccardo.unihub.exception.PersistenceException
 *
 * @author Alessandro Accardo, Francesca Catena, Francesco D'Amora
 */
package com.github.alessandroaccardo.unihub;

import com.github.alessandroaccardo.unihub.controller.LoginController;
import com.github.alessandroaccardo.unihub.controller.NavbarController;
import com.github.alessandroaccardo.unihub.exception.UniHubException;
import com.github.alessandroaccardo.unihub.model.Aula;
import com.github.alessandroaccardo.unihub.model.Campus;
import com.github.alessandroaccardo.unihub.model.Docente;
import com.github.alessandroaccardo.unihub.model.Operatore;
import com.github.alessandroaccardo.unihub.model.Prenotazione;
import com.github.alessandroaccardo.unihub.persistence.AulaCsvDao;
import com.github.alessandroaccardo.unihub.persistence.Dao;
import com.github.alessandroaccardo.unihub.persistence.DocenteCsvDao;
import com.github.alessandroaccardo.unihub.persistence.OperatoreCsvDao;
import com.github.alessandroaccardo.unihub.persistence.PrenotazioneCsvDao;
import com.github.alessandroaccardo.unihub.persistence.StrutturaCsvDao;
import com.github.alessandroaccardo.unihub.service.AulaService;
import com.github.alessandroaccardo.unihub.service.DocenteService;
import com.github.alessandroaccardo.unihub.service.OperatoreService;
import com.github.alessandroaccardo.unihub.service.PrenotazioneService;
import com.github.alessandroaccardo.unihub.service.StrutturaService;
import java.io.IOException;
import java.net.URL;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

/**
 * @class UniHubApp
 *
 * @brief Main Entry Point dell'applicazione JavaFX per la prenotazione delle aule universitarie.
 *
 * @details Gestisce il ciclo di vita dell'applicazione JavaFX, coordinando l'inizializzazione dei servizi,
 * l'iniezione delle dipendenze nei controller principali, il cambio scena tra Login e Area Gestionale
 * e la gestione delle eccezioni critiche di avvio.
 */
public class UniHubApp extends Application {

    private static final String LOGIN_FXML_PATH = "/com/github/alessandroaccardo/unihub/view/Login.fxml"; // Percorso della risorsa FXML per la schermata di Login.

    private static final String NAVBAR_FXML_PATH = "/com/github/alessandroaccardo/unihub/view/Navbar.fxml"; // Percorso della risorsa FXML per la shell principale con Navbar.

    private Stage primaryStage; // Riferimento allo Stage principale dell'applicazione JavaFX.

    private OperatoreService operatoreService;          // Servizio Singleton per autenticazione e gestione sessione operatore.
    private DocenteService docenteService;              // Servizio applicativo di dominio per l'anagrafica docenti.
    private AulaService aulaService;                    // Servizio applicativo di dominio per l'anagrafica aule.
    private PrenotazioneService prenotazioneService;    // Servizio applicativo di dominio per le prenotazioni.
    private StrutturaService strutturaService;          // Servizio applicativo di dominio per la gerarchia delle strutture.

    /**
     * @brief Metodo di avvio dell'applicazione JavaFX invocato automaticamente dopo l'inizializzazione del runtime.
     *
     * @details Memorizza lo Stage principale, istanzia i componenti DAO e Service dell'architettura,
     * carica la schermata iniziale di Login e mostra la finestra desktop.
     * In caso di eccezioni fatali di I/O o persistenza, mostra un Alert bloccante e termina l'esecuzione.
     *
     * @param primaryStage Lo Stage principale (finestra della GUI) fornito dall'ambiente runtime JavaFX.
     */
    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;

        try {
            inizializzaServizi();
            mostraLogin();
            this.primaryStage.show();
        } catch (UniHubException | IOException e) {
            showAlertErroreAvvio("Errore critico di avvio", "Impossibile avviare l'applicazione UniHub:\n" + e.getMessage());
            Platform.exit();
        }
    }

    /**
     * @brief Istanzia i DAO CSV e inizializza tutti i servizi applicativi dell'architettura.
     *
     * @throws UniHubException Se si verifica un errore durante l'inizializzazione dei repository o dei servizi.
     */
    private void inizializzaServizi() throws UniHubException {
        Dao<Operatore, String> operatoreDao = new OperatoreCsvDao();
        Dao<Docente, String> docenteDao = new DocenteCsvDao();
        Dao<Campus, String> strutturaDao = new StrutturaCsvDao();
        Dao<Aula, String> aulaDao = new AulaCsvDao(strutturaDao);
        Dao<Prenotazione, String> prenotazioneDao = new PrenotazioneCsvDao();

        this.operatoreService = OperatoreService.getInstance();
        this.operatoreService.init(operatoreDao);

        this.docenteService = new DocenteService(docenteDao, prenotazioneDao);
        this.aulaService = new AulaService(aulaDao);
        this.strutturaService = new StrutturaService(strutturaDao, this.aulaService);
        this.prenotazioneService = new PrenotazioneService(prenotazioneDao, aulaDao, docenteDao);
    }

    /**
     * @brief Carica e visualizza la schermata iniziale di autenticazione sullo Stage principale.
     *
     * @details Ripristina le dimensioni non ridimensionabili adatte al form di login e inietta
     * OperatoreService e il riferimento a UniHubApp nel LoginController.
     *
     * @throws IOException Se il file FXML di Login non viene trovato nel classpath o non è caricabile.
     */
    public void mostraLogin() throws IOException {
        URL fxmlUrl = getClass().getResource(LOGIN_FXML_PATH);
        if (fxmlUrl == null) {
            throw new IOException("Risorsa FXML non trovata nel classpath: " + LOGIN_FXML_PATH);
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();

        LoginController loginController = loader.getController();
        loginController.setOperatoreService(operatoreService);
        loginController.setMainApp(this);

        primaryStage.setMaximized(false);
        primaryStage.setTitle("UniHub - Accesso Segreteria Didattica");
        primaryStage.setScene(new Scene(root));
        primaryStage.setResizable(false);
        primaryStage.centerOnScreen();
    }

    /**
     * @brief Carica e visualizza l'area gestionale principale (Navbar) sullo Stage principale.
     *
     * @details Invocato al termine dell'autenticazione riuscita. Inietta il riferimento a UniHubApp
     * e tutti i servizi applicativi in NavbarController, abilitando il ridimensionamento e la
     * visualizzazione massimizzata della finestra principale.
     *
     * @throws IOException Se il file FXML della Navbar non viene trovato nel classpath o non è caricabile.
     */
    public void mostraAreaPrincipale() throws IOException {
        URL fxmlUrl = getClass().getResource(NAVBAR_FXML_PATH);
        if (fxmlUrl == null) {
            throw new IOException("Risorsa FXML non trovata nel classpath: " + NAVBAR_FXML_PATH);
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();

        NavbarController navbarController = loader.getController();
        navbarController.setMainApp(this);
        navbarController.initServices(operatoreService, docenteService, aulaService, prenotazioneService, strutturaService);

        primaryStage.setTitle("UniHub - Area Gestionale Segreteria Didattica");
        primaryStage.setScene(new Scene(root));
        primaryStage.setResizable(true);
        primaryStage.setMaximized(true);
    }

    /**
     * @brief Visualizza una finestra di dialogo di errore bloccante in caso di fallimento dell'inizializzazione.
     *
     * @param titolo Il titolo della finestra di avviso.
     * @param messaggio Il dettaglio dell'errore riscontrato durante la fase di start.
     */
    private void showAlertErroreAvvio(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titolo);
        alert.setHeaderText("Inizializzazione non riuscita");
        alert.setContentText(messaggio);
        alert.showAndWait();
    }

    /**
     * @brief Punto d'ingresso standard del programma per la JVM.
     *
     * @details Invoca il metodo statico Application.launch() fornito dal framework JavaFX.
     *
     * @param args Eventuali argomenti passati da riga di comando all'avvio.
     */
    public static void main(String[] args) {
        launch(args);
    }
}