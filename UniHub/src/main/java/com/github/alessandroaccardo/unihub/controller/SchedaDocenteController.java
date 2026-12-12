/**
 * @file SchedaDocenteController.java
 *
 * @brief Controller JavaFX per il pop-up di consultazione della scheda dettaglio del docente.
 *
 * @details Mostra le informazioni anagrafiche complete del docente selezionato.
 * Offre i pulsanti "Elimina" (con conferma bloccante e cancellazione a cascata delle prenotazioni,
 * e "Modifica" (apertura in modalità esclusiva del form di aggiornamento dati.
 *
 * @see com.github.alessandroaccardo.unihub.model.Docente
 * @see com.github.alessandroaccardo.unihub.service.DocenteService
 * @see com.github.alessandroaccardo.unihub.service.PrenotazioneService
 * @see com.github.alessandroaccardo.unihub.controller.AggiungiModificaDocenteController
 * @see com.github.alessandroaccardo.unihub.controller.DocenteController
 *
 * @author Alessandro Accardo, Francesca Catena, Francesco D'Amora
 */
package com.github.alessandroaccardo.unihub.controller;

import com.github.alessandroaccardo.unihub.exception.UniHubException;
import com.github.alessandroaccardo.unihub.model.Docente;
import com.github.alessandroaccardo.unihub.service.DocenteService;
import com.github.alessandroaccardo.unihub.service.PrenotazioneService;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * @class SchedaDocenteController
 *
 * @brief Gestore degli eventi del pop-up di dettaglio della Scheda Docente.
 */
public class SchedaDocenteController {
    private static final String AGGIUNGI_MODIFICA_DOCENTE_FXML = "/com/github/alessandroaccardo/unihub/view/AggiungiModificaDocente.fxml"; // Percorso FXML della finestra di modifica.

    @FXML
    private ImageView fotoProfiloImageView; // Riquadro per la foto profilo del docente (sovrapposto all'SVGPath segnaposto).

    @FXML
    private Label nomeValueLabel; // Etichetta di sola lettura per il nome del docente.

    @FXML
    private Label cognomeValueLabel; // Etichetta di sola lettura per il cognome del docente.

    @FXML
    private Label emailValueLabel; // Etichetta di sola lettura per l'e-mail istituzionale.

    @FXML
    private Label dipartimentoValueLabel; // Etichetta di sola lettura per il dipartimento di appartenenza.

    @FXML
    private TextArea descrizioneArea; // Area di testo in sola lettura per la descrizione del docente.

    @FXML
    private Button eliminaButton; // Pulsante per avviare l'eliminazione del docente.

    @FXML
    private Button modificaButton; // Pulsante per aprire il form di modifica anagrafica.

    private Docente docenteSelezionato;                 // Riferimento al docente attualmente visualizzato nella scheda.
    private DocenteService docenteService;              // Servizio applicativo per la gestione dell'anagrafica docenti.
    private PrenotazioneService prenotazioneService;    // Servizio applicativo per la gestione delle prenotazioni.
    private DocenteController docentiController;        // Controller della vista principale per il refresh della tabella.

    /*  -------------------- INIZIALIZZAZIONE --------------------  */

    /**
     * @brief Inizializza i dati del docente da visualizzare e i riferimenti ai servizi applicativi.
     *
     * @param docente Il docente selezionato dalla tabella principale.
     * @param docenteService Servizio applicativo per la gestione docenti.
     * @param prenotazioneService Servizio applicativo per la gestione delle prenotazioni.
     * @param docentiController Riferimento al controller della vista principale per l'aggiornamento della tabella.
     */
    public void initData(Docente docente, DocenteService docenteService, PrenotazioneService prenotazioneService, DocenteController docentiController) {
        this.docenteSelezionato = docente;
        this.docenteService = docenteService;
        this.prenotazioneService = prenotazioneService;
        this.docentiController = docentiController;

        showInformazioniDocente();
    }

    /*  -------------------- GESTIONE VISUALIZZAZIONE DATI --------------------  */

    /**
     * @brief Popola le etichette della GUI e imposta l'immagine del profilo del docente.
     *
     * @details Gestisce in sicurezza eventuali campi facoltativi vuoti (dipartimento, descrizione,
     * percorso foto). Se la foto è assente o non leggibile, nasconde l'ImageView lasciando visibile
     * l'icona SVG segnaposto sottostante.
     */
    private void showInformazioniDocente() {
        if (docenteSelezionato == null) {
            return;
        }

        String nome = safeString(docenteSelezionato.getNome());
        String cognome = safeString(docenteSelezionato.getCognome());
        String email = safeString(docenteSelezionato.getEmail());
        String dipartimento = safeString(docenteSelezionato.getDipartimento());
        String descrizione = safeString(docenteSelezionato.getDescrizione());

        nomeValueLabel.setText(nome.isEmpty() ? "-" : nome);
        cognomeValueLabel.setText(cognome.isEmpty() ? "-" : cognome);
        emailValueLabel.setText(email.isEmpty() ? "-" : email);
        dipartimentoValueLabel.setText(dipartimento.isEmpty() ? "Non specificato" : dipartimento);
        descrizioneArea.setText(descrizione.isEmpty() ? "Nessuna descrizione disponibile." : descrizione);

        caricaFotoProfilo(docenteSelezionato.getFotoPath());
    }

    /*  -------------------- HANDLER --------------------  */

    /**
     * @brief Apre la finestra modale di modifica dati pre-compilata con l'anagrafica del docente.
     *
     * @details Carica AggiungiModificaDocente.fxml in modalità WINDOW_MODAL rispetto alla scheda corrente,
     * intercettando la chiusura tramite 'X' per mostrare il pop-up di conferma annullamento.
     * Alla chiusura della finestra di modifica, riallinea sia i dati mostrati nella scheda sia la tabella principale.
     *
     * @param event L'evento di azione generato dal click sul pulsante "Modifica".
     */
    @FXML
    private void handleModificaDocente(ActionEvent event) {
        if (docenteSelezionato == null || docenteService == null) {
            showErrorAlert("Errore di inizializzazione", "Impossibile avviare la modifica del docente.");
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
            controller.initData(docenteService, docenteSelezionato, docentiController);

            Stage modalStage = new Stage();
            modalStage.setTitle("Modifica docente");
            modalStage.initModality(Modality.WINDOW_MODAL);
            modalStage.initOwner(modificaButton.getScene().getWindow());
            modalStage.setScene(new Scene(root));
            modalStage.setResizable(false);
            modalStage.setOnCloseRequest(e -> {
                e.consume();
                controller.richiediChiusuraConConferma();
            });
            modalStage.showAndWait();

            aggiornaSchedaDopoModifica();
            if (docentiController != null) {
                docentiController.refreshTable();
            }
        } catch (IOException e) {
            showErrorAlert("Errore apertura finestra",
                    "Impossibile aprire la finestra di modifica docente:\n" + e.getMessage());
        }
    }

    /**
     * @brief Richiede conferma bloccante ed elimina il docente con cancellazione a cascata delle prenotazioni.
     *
     * @details Mostra l'Alert di conferma. In caso di conferma dell'operatore,
     * elimina le prenotazioni associate tramite PrenotazioneService, rimuove il docente tramite
     * DocenteService, aggiorna la tabella principale e chiude la scheda.
     *
     * @param event L'evento di azione generato dal click sul pulsante "Elimina".
     */
    @FXML
    private void handleEliminaDocente(ActionEvent event) {
        if (docenteSelezionato == null || docenteService == null) {
            showErrorAlert("Errore di inizializzazione", "Impossibile eliminare il docente selezionato.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Elimina docente");
        alert.setHeaderText(null);
        alert.setContentText("Attenzione! Questa azione comporterà l’eliminazione del docente e di tutte le prenotazioni ad esso associate (se presenti). Vuoi confermare?");
        if (eliminaButton.getScene() != null) {
            alert.initOwner(eliminaButton.getScene().getWindow());
        }

        ButtonType btnConferma = new ButtonType("Conferma", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnAnnulla = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(btnConferma, btnAnnulla);

        Optional<ButtonType> result = alert.showAndWait();
        if (!result.isPresent() || result.get() != btnConferma) {
            return;
        }

        try {
            String email = docenteSelezionato.getEmail();
            if (prenotazioneService != null) {
                prenotazioneService.removePrenotazioniPerDocente(email);
            }
            docenteService.removeDocente(email);

            if (docentiController != null) {
                docentiController.refreshTable();
            }
            chiudiFinestra();
        } catch (UniHubException e) {
            showErrorAlert("Errore durante l'eliminazione", e.getMessage());
        }
    }

    /*  -------------------- METODI PRIVATI DI SUPPORTO --------------------  */

    /**
     * @brief Ricarica i dati aggiornati del docente dall'archivio dopo la chiusura della finestra di modifica.
     */
    private void aggiornaSchedaDopoModifica() {
        if (docenteService == null || docenteSelezionato == null) {
            return;
        }
        try {
            List<Docente> risultati = docenteService.findDocente(docenteSelezionato.getEmail());
            for (Docente d : risultati) {
                if (d.getEmail().equalsIgnoreCase(docenteSelezionato.getEmail())) {
                    this.docenteSelezionato = d;
                    showInformazioniDocente();
                    break;
                }
            }
        } catch (UniHubException e) {
            showErrorAlert("Errore aggiornamento scheda", e.getMessage());
        }
    }

    /**
     * @brief Carica l'immagine profilo da file system o lascia visibile l'icona SVG segnaposto.
     *
     * @param fotoPath Percorso del file immagine associato al docente.
     */
    private void caricaFotoProfilo(String fotoPath) {
        String pathPulito = safeString(fotoPath);
        if (!pathPulito.isEmpty()) {
            File file = new File(pathPulito);
            if (file.exists() && file.isFile()) {
                Image image = new Image(file.toURI().toString());
                if (!image.isError()) {
                    fotoProfiloImageView.setImage(image);
                    fotoProfiloImageView.setVisible(true);
                    return;
                }
            }
        }
        fotoProfiloImageView.setImage(null);
        fotoProfiloImageView.setVisible(false);
    }

    /**
     * @brief Normalizza una stringa rimuovendo gli spazi esterni e gestendo eventuali valori nulli.
     *
     * @param value La stringa da normalizzare.
     *
     * @return La stringa trimmata, oppure stringa vuota se value è null.
     */
    private String safeString(String value) {
        return (value != null) ? value.trim() : "";
    }

    /**
     * @brief Mostra una finestra di dialogo bloccante in caso di errore applicativo o di caricamento FXML.
     *
     * @param header Intestazione sintetica dell'errore.
     * @param message Descrizione dettagliata dell'errore.
     */
    private void showErrorAlert(String header, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Scheda Docente");
        alert.setHeaderText(header);
        alert.setContentText(message);
        if (modificaButton != null && modificaButton.getScene() != null) {
            alert.initOwner(modificaButton.getScene().getWindow());
        }
        alert.showAndWait();
    }

    /**
     * @brief Chiude la finestra modale corrente recuperando lo Stage dal pulsante di eliminazione.
     */
    private void chiudiFinestra() {
        Stage stage = (Stage) eliminaButton.getScene().getWindow();
        stage.close();
    }
}