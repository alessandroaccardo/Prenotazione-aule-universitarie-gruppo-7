/**
 * @file UniHubApp.java
 *
 * @brief Classe di avvio principale dell'applicazione gestionale UniHub.
 *
 * @details Estende javafx.application.Application e agisce come punto di ingresso
 * del software gestionale stand-alone. Inizializza lo strato di persistenza locale (DAO),
 * costruisce lo strato dei servizi applicativi (Service Layer), carica il layout FXML iniziale
 * della schermata di Login e configura lo Stage principale della finestra desktop.
 *
 * @see javafx.application.Application
 * @see com.github.alessandroaccardo.unihub.controller.LoginController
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
 * l'iniezione delle dipendenze nei controller e la gestione delle eccezioni critiche di avvio.
 */
public class UniHubApp extends Application {
    private static final String LOGIN_FXML_PATH = "/com/github/alessandroaccardo/unihub/view/Login.fxml";

    private OperatoreService operatoreService;
    private DocenteService docenteService;
    private AulaService aulaService;
    private PrenotazioneService prenotazioneService;
    private StrutturaService strutturaService;

    /**
     * @brief Metodo di avvio dell'applicazione JavaFX invocato automaticamente dopo l'inizializzazione del runtime.
     *
     * @details Istanzia i componenti DAO e Service dell'architettura, carica il file FXML della schermata
     * di Login, inietta le dipendenze nel LoginController e mostra lo Stage principale a schermo.
     * In caso di eccezioni fatali di I/O o persistenza, mostra un Alert di errore e termina l'esecuzione.
     *
     * @param primaryStage Lo Stage principale (finestra della GUI) fornito dall'ambiente runtime JavaFX.
     */
    @Override
    public void start(Stage primaryStage) {
        try {
            // Inizializzazione dello strato di persistenza (DAO)
            OperatoreCsvDao operatoreDao = new OperatoreCsvDao();
            StrutturaCsvDao strutturaDao = new StrutturaCsvDao();
            DocenteCsvDao docenteDao = new DocenteCsvDao();
            AulaCsvDao aulaDao = new AulaCsvDao(strutturaDao);
            PrenotazioneCsvDao prenotazioneDao = new PrenotazioneCsvDao();

            // Inizializzazione dello strato dei servizi applicativi (Service Layer)
            this.operatoreService = OperatoreService.getInstance();
            this.operatoreService.init(operatoreDao);
            this.docenteService = new DocenteService(docenteDao, prenotazioneDao);
            this.aulaService = new AulaService(aulaDao);
            this.strutturaService = new StrutturaService(strutturaDao, aulaService);
            this.prenotazioneService = new PrenotazioneService(prenotazioneDao, aulaDao, docenteDao);

            // Caricamento della vista iniziale FXML (Login)
            URL fxmlUrl = getClass().getResource(LOGIN_FXML_PATH);
            if (fxmlUrl == null) {  // Controlla che Login.fxml sia nella cartella
                throw new IOException("Risorsa FXML non trovata nel classpath: " + LOGIN_FXML_PATH);
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            // Iniezione delle dipendenze nel Controller
            LoginController loginController = loader.getController();
            loginController.setOperatoreService(operatoreService);

            // Configurazione e visualizzazione dello Stage principale
            Scene scene = new Scene(root);
            primaryStage.setTitle("UniHub - Gestione Prenotazioni Aule");
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
            primaryStage.show();

        } catch (PersistenceException | IOException e) {
            showAlertErroreAvvio("Errore critico di avvio", "Impossibile inizializzare gli archivi locali o caricare l'interfaccia grafica:\n" + e.getMessage());
            Platform.exit();
        } catch (Exception e) {
            showAlertErroreAvvio("Errore imprevisto di avvio", "Si è verificato un errore inatteso durante l'avvio di UniHub:\n" + e.getMessage());
            Platform.exit();
        }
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
     * @details Invoca il metodo statico Application.launch() fornito dal framework JavaFX.
     *
     * @param args Eventuali argomenti passati da riga di comando all'avvio.
     */
    public static void main(String[] args) {
        launch(args);
    }
}