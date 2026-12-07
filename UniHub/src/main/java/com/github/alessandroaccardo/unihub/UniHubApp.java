/**
 * @file UniHubApp.java
 *
 * @brief Classe di avvio principale (Composition Root) dell'applicazione gestionale UniHub.
 *
 * @details Estende javafx.application.Application ed agisce come punto di ingresso (Main Entry Point)
 * del software gestionale stand-alone. Inizializza lo strato di persistenza locale (DAO),
 * costruisce lo strato dei servizi applicativi (Service Layer), carica il layout FXML iniziale
 * della schermata di Login e configura lo Stage principale della finestra desktop.
 *
 * @see javafx.application.Application
 * @see com.github.alessandroaccardo.unihub.controller.LoginController
 * @see com.github.alessandroaccardo.unihub.service.SessioneService
 * @see com.github.alessandroaccardo.unihub.service.DocenteService
 * @see com.github.alessandroaccardo.unihub.service.AulaService
 * @see com.github.alessandroaccardo.unihub.service.PrenotazioneService
 * @see com.github.alessandroaccardo.unihub.service.StrutturaService
 * @see com.github.alessandroaccardo.unihub.exception.PersistenceException
 *
 * @author Alessandro Accardo, Francesca Catena, Francesco D'Amora
 */

package com.github.alessandroaccardo.unihub;

import com.github.alessandroaccardo.unihub.service.AulaService;
import com.github.alessandroaccardo.unihub.service.DocenteService;
import com.github.alessandroaccardo.unihub.service.PrenotazioneService;
import com.github.alessandroaccardo.unihub.service.OperatoreService;
import com.github.alessandroaccardo.unihub.service.StrutturaService;
import javafx.application.Application;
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
    private OperatoreService sessioneService;
    private DocenteService docenteService;
    private AulaService aulaService;
    private PrenotazioneService prenotazioneService;
    private StrutturaService strutturaService;

    /**
     * @brief Metodo di avvio dell'applicazione JavaFX invocato automaticamente dopo l'inizializzazione del runtime.
     *
     * @details Istanzia i componenti DAO e Service dell'architettura, carica il file FXML della schermata
     * di Login, inietta le dipendenze nel LoginController e mostra lo Stage principale a schermo.
     * In caso di eccezioni fatali di I/O o persisitenza, mostra un Alert nativo di errore e termina l'esecuzione.
     *
     * @param primaryStage Lo Stage principale (finestra della GUI) fornito dall'ambiente runtime JavaFX.
     */
    @Override
    public void start(Stage primaryStage) {
        // DA IMPLEMENTARE
    }

    /**
     * @brief Visualizza una finestra di dialogo di errore bloccante in caso di fallimento dell'inizializzazione.
     *
     * @param titolo Il titolo della finestra di avviso.
     * @param messaggio Il dettaglio dell'errore riscontrato durante la fase di start.
     */
    private void mostraAlertErroreAvvio(String titolo, String messaggio) {
        // DA IMPLEMENTARE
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
