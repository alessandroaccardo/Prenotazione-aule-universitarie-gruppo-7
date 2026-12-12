/**
 * @file AggiungiModificaDocenteController.java
 *
 * @brief Controller JavaFX per la finestra modale di inserimento o modifica dell'anagrafica docente.
 *
 * @details Gestisce in modalità duale l'inserimento e la modifica di un docente,
 * occupandosi della validazione sintattica e di unicità tramite DocenteService, della selezione
 * opzionale della foto profilo e della conferma bloccante in caso di annullamento (sia da pulsante
 * ANNULLA sia da click sulla 'X' di chiusura della finestra).
 *
 * @see com.github.alessandroaccardo.unihub.model.Docente
 * @see com.github.alessandroaccardo.unihub.service.DocenteService
 * @see com.github.alessandroaccardo.unihub.controller.DocenteController
 * @see com.github.alessandroaccardo.unihub.exception.CaratteriNonValidiException
 * @see com.github.alessandroaccardo.unihub.exception.EntitaGiaEsistenteException
 *
 * @author Alessandro Accardo, Francesca Catena, Francesco D'Amora
 */
package com.github.alessandroaccardo.unihub.controller;

import com.github.alessandroaccardo.unihub.exception.UniHubException;
import com.github.alessandroaccardo.unihub.model.Docente;
import com.github.alessandroaccardo.unihub.service.DocenteService;
import java.io.File;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

/**
 * @class AggiungiModificaDocenteController
 *
 * @brief Gestore degli eventi del form modale per l'inserimento o la modifica di un docente.
 */
public class AggiungiModificaDocenteController {
    private static final String DOMINIO_EMAIL = "@unisa.it"; // Dominio istituzionale concatenato automaticamente al prefisso e-mail.

    @FXML
    private Label titoloLabel; // Etichetta opzionale del titolo finestra ("Aggiungi docente" / "Modifica docente").

    @FXML
    private TextField nomeField; // Campo di input per il nome del docente.

    @FXML
    private Label nomeErrorLabel; // Etichetta inline di errore per il campo nome.

    @FXML
    private TextField cognomeField; // Campo di input per il cognome del docente.

    @FXML
    private Label cognomeErrorLabel; // Etichetta inline di errore per il campo cognome.

    @FXML
    private TextField emailPrefixField; // Campo di input per la parte locale dell'e-mail istituzionale.

    @FXML
    private Label emailErrorLabel; // Etichetta inline di errore per sintassi o duplicazione dell'e-mail.

    @FXML
    private TextField dipartimentoField; // Campo opzionale per il dipartimento di afferenza.

    @FXML
    private Button scegliFileButton; // Pulsante per l'apertura del FileChooser dell'immagine profilo.

    @FXML
    private Label nomeFileLabel; // Etichetta che mostra il nome del file immagine selezionato.

    @FXML
    private TextArea descrizioneArea; // Area di testo opzionale per note descrittive sul docente.

    @FXML
    private Button confermaButton; // Pulsante per la conferma dell'inserimento ("CONFERMA") o della modifica ("SALVA").

    private Docente docenteDaModificare;            // Riferimento al docente esistente in modalità modifica; null in inserimento.
    private DocenteService docenteService;          // Servizio applicativo di dominio per validazione e persistenza docenti.
    private DocenteController docenteController;    // Controller della vista principale per il refresh della tabella.
    private boolean isEditMode;                     // Flag di stato: true in modalità modifica, false in modalità inserimento.
    private String selectedFotoPath = "";           // Percorso assoluto dell'immagine profilo selezionata o preesistente.

    /*  -------------------- INIZIALIZZAZIONE --------------------  */

    /**
     * @brief Inizializza i controlli grafici e registra i listener di validazione in tempo reale.
     *
     * @details Nasconde inizialmente i badge di errore inline e collega i listener sulle proprietà
     * di testo dei campi obbligatori (nome, cognome, prefisso e-mail) per rieseguire validateForm()
     * a ogni variazione dell'input.
     */
    @FXML
    private void initialize() {
        hideError(nomeErrorLabel);
        hideError(cognomeErrorLabel);
        hideError(emailErrorLabel);

        nomeField.textProperty().addListener((obs, oldVal, newVal) -> validateForm());
        cognomeField.textProperty().addListener((obs, oldVal, newVal) -> validateForm());
        emailPrefixField.textProperty().addListener((obs, oldVal, newVal) -> validateForm());
    }

    /**
     * @brief Inizializza il form impostando la modalità operativa (inserimento o modifica).
     *
     * @details Se @p docenteDaModificare è nullo predispone la schermata per la creazione di un nuovo
     * docente con i campi puliti e il pulsante "CONFERMA"; altrimenti attiva la modalità modifica,
     * precompila tutti i campi con i dati correnti, disabilita la modifica dell'e-mail e imposta
     * il testo del pulsante su "SALVA".
     *
     * @param docenteService Servizio applicativo per la gestione dei docenti.
     * @param docenteDaModificare L'istanza di Docente da modificare, oppure null per un nuovo inserimento.
     * @param docenteController Riferimento al controller principale per aggiornare la tabella al termine.
     */
    public void initData(DocenteService docenteService, Docente docenteDaModificare, DocenteController docenteController) {
        this.docenteService = docenteService;
        this.docenteDaModificare = docenteDaModificare;
        this.docenteController = docenteController;
        this.isEditMode = (docenteDaModificare != null);

        if (isEditMode) {
            if (titoloLabel != null) {
                titoloLabel.setText("Modifica docente");
            }
            confermaButton.setText("SALVA");
            popolaCampiModifica(docenteDaModificare);
            emailPrefixField.setDisable(true);
        } else {
            if (titoloLabel != null) {
                titoloLabel.setText("Aggiungi docente");
            }
            confermaButton.setText("CONFERMA");
            emailPrefixField.setDisable(false);
            selectedFotoPath = "";
            nomeFileLabel.setText("Nessun file selezionato");
        }

        validateForm();
    }

    /*  -------------------- HANDLER --------------------  */

    /**
     * @brief Apre il FileChooser di sistema per la selezione della foto profilo del docente.
     *
     * @details Applica un filtro sulle estensioni immagine supportate (*.png, *.jpg, *.jpeg, *.gif).
     * Se l'operatore seleziona un file valido, memorizza il percorso assoluto in @c selectedFotoPath
     * e aggiorna @c nomeFileLabel con il nome del file scelto.
     *
     * @param event L'evento di azione generato dal click sul pulsante "Scegli file...".
     */
    @FXML
    private void handleScegliFile(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleziona foto profilo docente");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Immagini (*.png, *.jpg, *.jpeg, *.gif)", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        File selectedFile = fileChooser.showOpenDialog(scegliFileButton.getScene().getWindow());
        if (selectedFile != null) {
            selectedFotoPath = selectedFile.getAbsolutePath();
            nomeFileLabel.setText(selectedFile.getName());
        }
    }

    /**
     * @brief Costruisce l'entità Docente dai campi del form e ne richiede la persistenza al servizio.
     *
     * @details Invoca DocenteService.updateDocente() in modalità modifica oppure DocenteService.addDocente()
     * in modalità inserimento. In caso di esito positivo aggiorna la tabella principale tramite
     * DocenteController.refreshTable() e chiude la finestra modale; in caso di eccezione di dominio o I/O
     * mostra un avviso bloccante.
     *
     * @param event L'evento di azione generato dal click sul pulsante di conferma/salvataggio.
     */
    @FXML
    private void handleConferma(ActionEvent event) {
        if (docenteService == null) {
            showErrorAlert("Errore di inizializzazione", "Servizio docenti non disponibile.");
            return;
        }

        String nome = safeTrim(nomeField.getText());
        String cognome = safeTrim(cognomeField.getText());
        String email = isEditMode ? docenteDaModificare.getEmail() : safeTrim(emailPrefixField.getText()).toLowerCase() + DOMINIO_EMAIL;
        String dipartimento = safeTrim(dipartimentoField.getText());
        String descrizione = safeTrim(descrizioneArea.getText());
        String fotoPath = (selectedFotoPath != null) ? selectedFotoPath : "";

        try {
            Docente docente = new Docente(nome, cognome, email, dipartimento, descrizione, fotoPath);
            if (isEditMode) {
                docenteService.updateDocente(docente);
            } else {
                docenteService.addDocente(docente);
            }

            if (docenteController != null) {
                docenteController.refreshTable();
            }
            chiudiFinestra();
        } catch (UniHubException e) {
            showErrorAlert("Errore di salvataggio", e.getMessage());
        }
    }

    /**
     * @brief Gestisce la richiesta di annullamento dal pulsante "ANNULLA".
     *
     * @param event L'evento di azione generato dal click sul pulsante "ANNULLA".
     */
    @FXML
    private void handleAnnulla(ActionEvent event) {
        richiediChiusuraConConferma();
    }

    /**
     * @brief Mostra il dialogo bloccante di conferma annullamento (usato sia da "ANNULLA" sia dalla 'X' della finestra).
     *
     * @details Adatta il titolo e il testo dell'avviso alla modalità corrente (inserimento o modifica).
     * Chiude la finestra solo se l'operatore conferma esplicitamente tramite il pulsante "Sì, annulla l’operazione".
     */
    public void richiediChiusuraConConferma() {
        String titolo = isEditMode ? "Annulla modifica docente" : "Annulla inserimento docente";
        String messaggio = isEditMode
                ? "Vuoi annullare la modifica del docente? Le modifiche effettuate verranno perse in modo irreversibile"
                : "Vuoi annullare l’inserimento? I dati compilati verranno eliminati in modo irreversibile";

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        if (confermaButton != null && confermaButton.getScene() != null) {
            alert.initOwner(confermaButton.getScene().getWindow());
        }

        ButtonType btnConfermaAnnulla = new ButtonType("Sì, annulla l’operazione", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnTornaIndietro = new ButtonType("No, torna indietro", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(btnConfermaAnnulla, btnTornaIndietro);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == btnConfermaAnnulla) {
            chiudiFinestra();
        }
    }

    /*  -------------------- METODI PRIVATI DI SUPPORTO --------------------  */

    /**
     * @brief Popola i campi del form con i dati attuali del docente da modificare.
     *
     * @details Estrae la parte locale dell'e-mail rimuovendo il suffisso "@unisa.it" se presente
     * e imposta il nome del file immagine nella label dedicata qualora esista un percorso salvato.
     *
     * @param docente L'entità Docente i cui dati devono essere caricati nei controlli grafici.
     */
    private void popolaCampiModifica(Docente docente) {
        nomeField.setText(docente.getNome() != null ? docente.getNome() : "");
        cognomeField.setText(docente.getCognome() != null ? docente.getCognome() : "");

        String email = (docente.getEmail() != null) ? docente.getEmail() : "";
        if (email.toLowerCase().endsWith(DOMINIO_EMAIL)) {
            emailPrefixField.setText(email.substring(0, email.length() - DOMINIO_EMAIL.length()));
        } else {
            emailPrefixField.setText(email);
        }

        dipartimentoField.setText(docente.getDipartimento() != null ? docente.getDipartimento() : "");
        descrizioneArea.setText(docente.getDescrizione() != null ? docente.getDescrizione() : "");

        selectedFotoPath = (docente.getFotoPath() != null) ? docente.getFotoPath().trim() : "";
        if (selectedFotoPath.isEmpty()) {
            nomeFileLabel.setText("Nessun file selezionato");
        } else {
            File file = new File(selectedFotoPath);
            nomeFileLabel.setText(file.getName());
        }
    }

    /**
     * @brief Valida in tempo reale i campi obbligatori e aggiorna lo stato del pulsante di conferma.
     *
     * @details Verifica tramite DocenteService la correttezza sintattica di nome e cognome e,
     * in modalità inserimento, la validità sintattica e l'unicità dell'e-mail istituzionale.
     * Mostra o nasconde le rispettive etichette di errore inline e disabilita confermaButton
     * finché tutti i vincoli non risultano soddisfatti.
     */
    private void validateForm() {
        if (docenteService == null) {
            confermaButton.setDisable(true);
            return;
        }

        String nome = safeTrim(nomeField.getText());
        String cognome = safeTrim(cognomeField.getText());

        boolean nomeValido = docenteService.isNomeCognomeValido(nome);
        if (!nome.isEmpty() && !nomeValido) {
            showError(nomeErrorLabel, "Caratteri non validi");
        } else {
            hideError(nomeErrorLabel);
        }

        boolean cognomeValido = docenteService.isNomeCognomeValido(cognome);
        if (!cognome.isEmpty() && !cognomeValido) {
            showError(cognomeErrorLabel, "Caratteri non validi");
        } else {
            hideError(cognomeErrorLabel);
        }

        boolean emailValida = true;
        if (!isEditMode) {
            String prefix = safeTrim(emailPrefixField.getText());
            if (prefix.isEmpty()) {
                emailValida = false;
                hideError(emailErrorLabel);
            } else {
                String emailCompleta = prefix.toLowerCase() + DOMINIO_EMAIL;
                if (!docenteService.isEmailValida(emailCompleta)) {
                    emailValida = false;
                    showError(emailErrorLabel, "Formato e-mail non valido");
                } else if (docenteService.existsEmail(emailCompleta)) {
                    emailValida = false;
                    showError(emailErrorLabel, "Docente già presente nel sistema");
                } else {
                    hideError(emailErrorLabel);
                }
            }
        } else {
            hideError(emailErrorLabel);
        }

        confermaButton.setDisable(!(nomeValido && cognomeValido && emailValida));
    }

    /**
     * @brief Esegue il trim sicuro di una stringa gestendo eventuali valori nulli.
     *
     * @param value La stringa da normalizzare.
     *
     * @return La stringa priva di spazi iniziali e finali, oppure stringa vuota se @p value è null.
     */
    private String safeTrim(String value) {
        return (value != null) ? value.trim() : "";
    }

    /**
     * @brief Rende visibile una label di errore inline impostandone il testo e l'ingombro nel layout.
     *
     * @param label L'etichetta FXML da mostrare.
     * @param messaggio Il testo dell'errore da visualizzare.
     */
    private void showError(Label label, String messaggio) {
        label.setText(messaggio);
        label.setVisible(true);
        label.setManaged(true);
    }

    /**
     * @brief Nasconde una label di errore inline azzerandone l'ingombro nel layout.
     *
     * @param label L'etichetta FXML da nascondere.
     */
    private void hideError(Label label) {
        label.setVisible(false);
        label.setManaged(false);
    }

    /**
     * @brief Visualizza una finestra di dialogo bloccante di errore per anomalie di dominio o di persistenza.
     *
     * @param header Intestazione sintetica dell'errore.
     * @param message Descrizione dettagliata dell'errore verificatosi.
     */
    private void showErrorAlert(String header, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Gestione Docenti");
        alert.setHeaderText(header);
        alert.setContentText(message);
        if (confermaButton != null && confermaButton.getScene() != null) {
            alert.initOwner(confermaButton.getScene().getWindow());
        }
        alert.showAndWait();
    }

    /**
     * @brief Chiude la finestra modale corrente recuperando lo Stage dal pulsante di conferma.
     */
    private void chiudiFinestra() {
        Stage stage = (Stage) confermaButton.getScene().getWindow();
        stage.close();
    }
}