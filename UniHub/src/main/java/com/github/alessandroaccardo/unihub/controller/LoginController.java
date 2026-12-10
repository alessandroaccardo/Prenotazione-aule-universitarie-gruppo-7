/**
 * @file LoginController.java
 *
 * @brief Controller per la gestione della schermata di autenticazione dell'operatore.
 *
 * @details Intercetta l'evento di login, valida i campi di testo dell'interfaccia grafica,
 * delega l'autenticazione a OperatoreService e gestisce il caricamento della vista principale.
 *
 * @see com.github.alessandroaccardo.unihub.UniHubApp
 * @see com.github.alessandroaccardo.unihub.service.OperatoreService
 * @see com.github.alessandroaccardo.unihub.model.Operatore
 * @see com.github.alessandroaccardo.unihub.controller.NavbarController
 * @see com.github.alessandroaccardo.unihub.exception.CredenzialiNonValideException
 * @see com.github.alessandroaccardo.unihub.exception.PersistenceException
 *
 * @author Alessandro Accardo, Francesca Catena, Francesco D'Amora
 */
package com.github.alessandroaccardo.unihub.controller;

import com.github.alessandroaccardo.unihub.UniHubApp;
import com.github.alessandroaccardo.unihub.exception.CredenzialiNonValideException;
import com.github.alessandroaccardo.unihub.exception.PersistenceException;
import com.github.alessandroaccardo.unihub.service.OperatoreService;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.beans.binding.Bindings;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * @class LoginController
 *
 * @brief Gestore degli eventi della vista di Login.
 *
 * @details Gestisce l'interazione tra l'operatore della segreteria e il sistema durante la fase di accesso.
 * Separa le notifiche di errore utente (credenziali errate) dagli errori critici di sistema (file CSV mancante o corrotto).
 */
public class LoginController implements Initializable {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private Button loginButton;

    private OperatoreService operatoreService;
    private UniHubApp mainApp;

    /*  -------------------- INIZIALIZZAZIONE --------------------  */

    /**
     * @brief Inietta l'istanza del servizio applicativo OperatoreService.
     * 
     * @details Permette al controller di delegare la verifica delle credenziali senza accoppiarsi
     * direttamente allo strato di persistenza.
     *
     * @param operatoreService Istanza del servizio di gestione della sessione utente.
     *
     * @see com.github.alessandroaccardo.unihub.service.OperatoreService
     */
    public void setOperatoreService(OperatoreService operatoreService) {
        this.operatoreService = operatoreService;
    }

    /**
     * @brief Inietta il riferimento all'applicazione principale per la navigazione tra le scene.
     *
     * @param mainApp Istanza di UniHubApp responsabile della transizione alla vista principale.
     */
    public void setMainApp(UniHubApp mainApp) {
        this.mainApp = mainApp;
    }

    /**
     * @brief Inizializza i componenti grafici della schermata di login e la gestione dei binding sugli input.
     *
     * @details Nasconde l'etichetta di errore iniziale, vincola l'abilitazione del pulsante di accesso
     * alla compilazione di entrambi i campi e registra i listener per la pulizia dinamica degli errori.
     * 
     * @param location Percorso relativo delle risorse FXML.
     * @param resources Bundle di risorse localizzate.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Stato iniziale dell'etichetta di errore (nascosta e rimossa dal calcolo del layout)
        errorLabel.setText("");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        // Il pulsante Accedi è abilitato solo se username e password non sono vuoti
        loginButton.disableProperty().bind(Bindings.createBooleanBinding(() -> usernameField.getText() == null || usernameField.getText().trim().isEmpty()
                || passwordField.getText() == null || passwordField.getText().isEmpty(), usernameField.textProperty(), passwordField.textProperty()));

        // Ripulisce l'errore visivo appena l'operatore modifica uno dei due campi
        usernameField.textProperty().addListener((obs, oldVal, newVal) -> hideLoginError());
        passwordField.textProperty().addListener((obs, oldVal, newVal) -> hideLoginError());
    }

    /*  -------------------- HANDLER --------------------  */

    /**
     * @brief Handler del pulsante di Login.
     *
     * @details Raccoglie username e password dall'interfaccia, delega la verifica delle credenziali
     * a OperatoreService.login(username, password) e, in caso di successo, carica la vista principale.
     *
     * @param event L'evento di azione generato dalla pressione del bottone "Accedi".
     */
    @FXML
    private void handleLogin(ActionEvent event) {
        if (operatoreService == null) {
            criticalError("Servizio di autenticazione non inizializzato.");
            return;
        }

        String username = usernameField.getText() != null ? usernameField.getText().trim() : "";
        String password = passwordField.getText() != null ? passwordField.getText() : "";

        try {
            operatoreService.login(username, password);
            loadVistaPrincipale();
        } catch (CredenzialiNonValideException e) {
            // Messaggio generico "Credenziali errate" e svuotamento del campo password
            passwordField.clear();
            passwordField.requestFocus();
            showLoginError("Credenziali errate");
        } catch (PersistenceException e) {
            criticalError("Impossibile accedere all'archivio delle credenziali:\n" + e.getMessage());
        }
    }

    /*  -------------------- GESTIONE ERRORI --------------------  */

    /**
     * @brief Gestisce gli errori di autenticazione imputabili all'operatore (es. password errata o username non trovato).
     *
     * @details Visualizza un messaggio informativo che permette all'operatore di reinserire i dati.
     *
     * @param messaggio Il testo dell'errore di login da mostrare nella GUI.
     */
    private void showLoginError(String messaggio) {
        errorLabel.setText(messaggio);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    /**
     * @brief Nasconde il messaggio di errore utente e ne azzera l'ingombro nel layout.
     */
    private void hideLoginError() {
        if (errorLabel.isVisible()) {
            errorLabel.setText("");
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
        }
    }

    /**
     * @brief Gestisce gli errori critici di infrastruttura non imputabili all'operatore (es. file CSV mancante o corrotto).
     *
     * @details Visualizza un pop-up bloccante di errore critico (Alert ERROR) notificando l'impossibilità di accedere all'archivio.
     *
     * @param messaggio Il testo descrittivo dell'errore I/O o di sistema.
     */
    private void criticalError(String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Errore Critico");
        alert.setHeaderText("Errore di sistema durante l'autenticazione");
        alert.setContentText(messaggio);
        alert.showAndWait();
    }

    /*  -------------------- CARICAMENTO VISTA PRINCIPALE --------------------  */

    /**
     * @brief Effettua la transizione dalla finestra di Login alla schermata principale dell'applicazione.
     */
    private void loadVistaPrincipale() {
        if (mainApp == null) {
            criticalError("Navigatore principale non configurato.");
            return;
        }
        try {
            mainApp.mostraAreaPrincipale();
        } catch (IOException e) {
            criticalError("Impossibile caricare la schermata principale:\n" + e.getMessage());
        }
    }
}