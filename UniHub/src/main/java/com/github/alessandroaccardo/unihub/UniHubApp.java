/**
 * @file UniHubApp.java
 *
 * @brief Classe di avvio principale dell'applicazione gestionale UniHub.
 *
 * @details Estende javafx.application.Application e agisce come punto di ingresso
 * del software gestionale stand-alone. Inizializza lo strato di persistenza locale (DAO),
 * costruisce lo strato dei servizi applicativi (Service Layer) e gestisce la navigazione
 * tra la finestra compatta di Login e l'area gestionale (Navbar) a tutto schermo.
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
import com.github.alessandroaccardo.unihub.exception.PersistenceException;
import com.github.alessandroaccardo.unihub.persistence.AulaCsvDao;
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
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Screen;
import javafx.stage.Stage;

/**
 * @class UniHubApp
 *
 * @brief Main Entry Point dell'applicazione JavaFX per la prenotazione delle aule universitarie.
 *
 * @details Gestisce il ciclo di vita dell'applicazione JavaFX, coordinando l'inizializzazione dei servizi,
 * il passaggio tra la scena di Login e la scena principale e la gestione delle eccezioni critiche di avvio.
 */
public class UniHubApp extends Application {

    private static final String LOGIN_FXML_PATH = "/com/github/alessandroaccardo/unihub/view/Login.fxml";
    private static final String NAVBAR_FXML_PATH = "/com/github/alessandroaccardo/unihub/view/Navbar.fxml";

    private Stage primaryStage;

    private OperatoreService operatoreService;
    private DocenteService docenteService;
    private AulaService aulaService;
    private PrenotazioneService prenotazioneService;
    private StrutturaService strutturaService;

    /**
     * @brief Metodo di avvio dell'applicazione JavaFX invocato automaticamente dopo l'inizializzazione del runtime.
     *
     * @details Istanzia i componenti DAO e Service dell'architettura nell'ordine delle dipendenze,
     * carica la schermata iniziale di Login e mostra lo Stage principale a schermo.
     *
     * @param primaryStage Lo Stage principale (finestra della GUI) fornito dall'ambiente runtime JavaFX.
     */
    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        try {
            // 1. Inizializzazione dello strato di persistenza (DAO)
            OperatoreCsvDao operatoreDao = new OperatoreCsvDao();
            StrutturaCsvDao strutturaDao = new StrutturaCsvDao();
            DocenteCsvDao docenteDao = new DocenteCsvDao();
            AulaCsvDao aulaDao = new AulaCsvDao(strutturaDao);
            PrenotazioneCsvDao prenotazioneDao = new PrenotazioneCsvDao();

            // 2. Inizializzazione dello strato dei servizi applicativi (Service Layer)
            this.operatoreService = OperatoreService.getInstance();
            this.operatoreService.init(operatoreDao);

            this.docenteService = new DocenteService(docenteDao, prenotazioneDao);
            this.aulaService = new AulaService(aulaDao);
            this.strutturaService = new StrutturaService(strutturaDao, aulaService);
            this.prenotazioneService = new PrenotazioneService(prenotazioneDao, aulaDao, docenteDao);

            // 3. Caricamento della schermata iniziale di Login e visualizzazione Stage
            mostraLogin();
            this.primaryStage.show();

        } catch (PersistenceException | IOException e) {
            showAlertErroreAvvio(
                    "Errore critico di avvio",
                    "Impossibile inizializzare gli archivi locali o caricare l'interfaccia grafica:\n" + e.getMessage()
            );
            Platform.exit();
        } catch (Exception e) {
            showAlertErroreAvvio(
                    "Errore imprevisto di avvio",
                    "Si è verificato un errore inatteso durante l'avvio di UniHub:\n" + e.getMessage()
            );
            Platform.exit();
        }
    }

    /**
     * @brief Carica e imposta nello Stage principale la scena compatta di Login.
     *
     * @throws IOException Se il file Login.fxml non è presente nel classpath o non può essere caricato.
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

        // Ripristina le dimensioni compatte (necessario quando si rientra dal Logout)
        primaryStage.setFullScreen(false);
        primaryStage.setMaximized(false);
        primaryStage.setMinWidth(0);
        primaryStage.setMinHeight(0);

        primaryStage.setTitle("UniHub - Gestione Prenotazioni Aule");
        primaryStage.setScene(new Scene(root));
        primaryStage.setResizable(false);
        primaryStage.sizeToScene();
        primaryStage.centerOnScreen();
    }

    /**
     * @brief Carica e imposta nello Stage principale l'area gestionale (Navbar) a tutto schermo.
     *
     * @throws IOException Se il file Navbar.fxml non è presente nel classpath o non può essere caricato.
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
        navbarController.initServices(
                operatoreService,
                docenteService,
                aulaService,
                prenotazioneService,
                strutturaService
        );

        Rectangle2D visualBounds = Screen.getPrimary().getVisualBounds();

        primaryStage.setTitle("UniHub - Area Gestionale Segreteria Didattica");
        primaryStage.setScene(new Scene(root, visualBounds.getWidth(), visualBounds.getHeight()));
        primaryStage.setX(visualBounds.getMinX());
        primaryStage.setY(visualBounds.getMinY());
        primaryStage.setWidth(visualBounds.getWidth());
        primaryStage.setHeight(visualBounds.getHeight());
        primaryStage.setResizable(false);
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
        alert.setHeaderText("Avvio di UniHub interrotto");
        alert.setContentText(messaggio);
        alert.showAndWait();
    }

    /**
     * @brief Punto d'ingresso standard del programma per la JVM.
     *
     * @param args Eventuali argomenti passati da riga di comando all'avvio.
     */
    public static void main(String[] args) {
        launch(args);
    }
}