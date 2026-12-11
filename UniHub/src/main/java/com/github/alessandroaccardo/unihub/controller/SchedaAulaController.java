/**
 * @file SchedaAulaController.java
 *
 * @brief Controller JavaFX per il pop-up di consultazione della scheda dettaglio dell'aula.
 *
 * @details Mostra tutte le informazioni anagrafiche, strutturali e strumentali dell'aula
 * selezionata dalla tabella principale. Offre i pulsanti "ELIMINA" (con verifica
 * preventiva delle prenotazioni associate, avviso bloccante e cancellazione a cascata)
 * e "MODIFICA" (apertura in modalità esclusiva del form AggiungiModificaAulaController).
 *
 * @see com.github.alessandroaccardo.unihub.model.Aula
 * @see com.github.alessandroaccardo.unihub.model.Strumentazione
 * @see com.github.alessandroaccardo.unihub.service.AulaService
 * @see com.github.alessandroaccardo.unihub.service.StrutturaService
 * @see com.github.alessandroaccardo.unihub.service.PrenotazioneService
 * @see com.github.alessandroaccardo.unihub.controller.AggiungiModificaAulaController
 * @see com.github.alessandroaccardo.unihub.controller.AulaController
 *
 * @author Alessandro Accardo, Francesca Catena, Francesco D'Amora
 */
package com.github.alessandroaccardo.unihub.controller;

import com.github.alessandroaccardo.unihub.exception.UniHubException;
import com.github.alessandroaccardo.unihub.model.Aula;
import com.github.alessandroaccardo.unihub.model.Prenotazione;
import com.github.alessandroaccardo.unihub.model.Strumentazione;
import com.github.alessandroaccardo.unihub.service.AulaService;
import com.github.alessandroaccardo.unihub.service.PrenotazioneService;
import com.github.alessandroaccardo.unihub.service.StrutturaService;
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
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * @class SchedaAulaController
 *
 * @brief Gestore degli eventi del pop-up di dettaglio della Scheda Aula.
 */
public class SchedaAulaController {

    private static final String AGGIUNGI_MODIFICA_AULA_FXML = "/com/github/alessandroaccardo/unihub/view/AggiungiModificaAula.fxml"; // Percorso FXML della finestra di modifica aula.

    @FXML
    private TextField campusField; // Campo di sola lettura per il Campus dell'aula.

    @FXML
    private TextField edificioField; // Campo di sola lettura per l'Edificio dell'aula.

    @FXML
    private TextField pianoField; // Campo di sola lettura per il Piano dell'aula.

    @FXML
    private TextField nomeField; // Campo di sola lettura per la denominazione dell'aula.

    @FXML
    private TextField idField; // Campo di sola lettura per il codice identificativo univoco (ID).

    @FXML
    private TextField capienzaField; // Campo di sola lettura per la capienza massima dell'aula.

    @FXML
    private CheckBox proiettoreCheckBox; // CheckBox disabilitata indicante la presenza del proiettore.

    @FXML
    private CheckBox preseElettricheCheckBox; // CheckBox disabilitata indicante la presenza delle prese elettriche.

    @FXML
    private CheckBox impiantoAudioCheckBox; // CheckBox disabilitata indicante la presenza dell'impianto audio.

    @FXML
    private CheckBox inagibileCheckBox; // CheckBox disabilitata indicante lo stato di inagibilità dell'aula.

    @FXML
    private Button eliminaButton; // Pulsante per avviare la procedura di eliminazione dell'aula.

    @FXML
    private Button modificaButton; // Pulsante per aprire il form di modifica dell'aula.

    private Aula aulaSelezionata;                       // Riferimento all'aula attualmente visualizzata nella scheda.
    private AulaService aulaService;                    // Servizio applicativo per la gestione delle aule.
    private StrutturaService strutturaService;          // Servizio applicativo per la gerarchia delle strutture.
    private PrenotazioneService prenotazioneService;    // Servizio applicativo per la gestione delle prenotazioni.
    private AulaController aulaController;              // Controller della vista principale per l'aggiornamento della tabella.

    /*  -------------------- INIZIALIZZAZIONE --------------------  */

    /**
     * @brief Inizializza i dati dell'aula da visualizzare e i riferimenti ai servizi applicativi.
     *
     * @param aula L'aula selezionata dalla tabella principale.
     * @param aulaService Servizio applicativo per le aule.
     * @param strutturaService Servizio applicativo per le strutture.
     * @param prenotazioneService Servizio applicativo per le prenotazioni.
     * @param aulaController Controller principale per l'aggiornamento della tabella.
     */
    public void initData(Aula aula, AulaService aulaService, StrutturaService strutturaService, PrenotazioneService prenotazioneService, AulaController aulaController) {
        this.aulaSelezionata = aula;
        this.aulaService = aulaService;
        this.strutturaService = strutturaService;
        this.prenotazioneService = prenotazioneService;
        this.aulaController = aulaController;

        showInformazioniAula();
    }

    /*  -------------------- GESTIONE VISUALIZZAZIONE DATI --------------------  */

    /**
     * @brief Popola i campi testuali e le checkbox della GUI con i dettagli completi dell'aula.
     */
    private void showInformazioniAula() {
        if (aulaSelezionata == null) {
            return;
        }

        String nomeCampus = (aulaSelezionata.getCampus() != null)
                ? safeString(aulaSelezionata.getCampus().getNome())
                : "";
        String nomeEdificio = (aulaSelezionata.getEdificio() != null)
                ? safeString(aulaSelezionata.getEdificio().getNome())
                : "";
        String nomePiano = (aulaSelezionata.getPiano() != null)
                ? safeString(aulaSelezionata.getPiano().getNome())
                : "";

        campusField.setText(nomeCampus.isEmpty() ? "-" : nomeCampus);
        edificioField.setText(nomeEdificio.isEmpty() ? "-" : nomeEdificio);
        pianoField.setText(nomePiano.isEmpty() ? "-" : nomePiano);
        nomeField.setText(safeString(aulaSelezionata.getNome()));
        idField.setText(safeString(aulaSelezionata.getId()));
        capienzaField.setText(String.valueOf(aulaSelezionata.getCapienza()));

        proiettoreCheckBox.setSelected(aulaSelezionata.hasStrumentazione(Strumentazione.PROIETTORE));
        preseElettricheCheckBox.setSelected(aulaSelezionata.hasStrumentazione(Strumentazione.PRESE_ELETTRICHE));
        impiantoAudioCheckBox.setSelected(aulaSelezionata.hasStrumentazione(Strumentazione.IMPIANTO_AUDIO));
        inagibileCheckBox.setSelected(!aulaSelezionata.isAgibile());
    }

    /*  -------------------- HANDLER --------------------  */

    /**
     * @brief Apre la finestra modale di modifica pre-compilata con i dati dell'aula.
     *
     * @details Carica AggiungiModificaAula.fxml in modalità WINDOW_MODAL rispetto alla scheda corrente,
     * iniettando anche PrenotazioneService per gestire gli avvisi su capienza e inagibilità,
     * e intercetta la chiusura tramite 'X' per mostrare il pop-up di conferma annullamento.
     * Al termine riallinea sia la scheda dettaglio sia la tabella principale.
     *
     * @param event L'evento di azione generato dal click sul pulsante "MODIFICA".
     */
    @FXML
    private void handleModifica(ActionEvent event) {
        if (aulaSelezionata == null || aulaService == null || strutturaService == null) {
            showErrorAlert("Errore di inizializzazione", "Impossibile avviare la modifica dell'aula.");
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
            controller.initData(aulaService, strutturaService, prenotazioneService, aulaSelezionata, aulaController);

            Stage modalStage = new Stage();
            modalStage.setTitle("Modifica aula");
            modalStage.initModality(Modality.WINDOW_MODAL);
            modalStage.initOwner(modificaButton.getScene().getWindow());
            modalStage.setScene(new Scene(root));
            modalStage.setResizable(false);
            modalStage.setOnCloseRequest(e -> {
                e.consume();
                controller.richiediChiusuraConConferma();
            });
            modalStage.showAndWait();
            
            if (controller.isChiusaPerRimozioneStruttura()) {
                if (aulaController != null) {
                    aulaController.refreshTable();
                }
                chiudiFinestra();
                return;
            }

            aggiornaSchedaDopoModifica();
            if (aulaController != null) {
                aulaController.refreshTable();
            }
        } catch (IOException e) {
            showErrorAlert("Errore apertura finestra", "Impossibile aprire la finestra di modifica aula:\n" + e.getMessage());
        }
    }

    /**
     * @brief Richiede conferma bloccante ed elimina l'aula con cancellazione a cascata delle prenotazioni.
     *
     * @details Verifica preventivamente tramite PrenotazioneService l'eventuale presenza di prenotazioni
     * associate all'aula, mostra l'Alert di conferma e, in caso di conferma,
     * rimuove eventuali prenotazioni collegate, elimina l'aula, aggiorna la tabella e chiude la scheda.
     *
     * @param event L'evento di azione generato dal click sul pulsante "ELIMINA".
     */
    @FXML
    private void handleElimina(ActionEvent event) {
        if (aulaSelezionata == null || aulaService == null) {
            showErrorAlert("Errore di inizializzazione", "Impossibile eliminare l'aula selezionata.");
            return;
        }

        String idAula = aulaSelezionata.getId();
        boolean haPrenotazioni = verificaPresenzaPrenotazioni(idAula);

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Elimina aula");
        alert.setHeaderText(null);
        alert.setContentText(
                "Attenzione! Questa azione comporterà l’eliminazione dell’aula e di tutte le prenotazioni ad essa associate (se presenti). Vuoi confermare?"
        );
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
            if (haPrenotazioni && prenotazioneService != null) {
                prenotazioneService.removePrenotazioniPerAula(idAula);
            }
            aulaService.removeAula(idAula);

            if (aulaController != null) {
                aulaController.refreshTable();
            }
            chiudiFinestra();
        } catch (UniHubException e) {
            showErrorAlert("Errore durante l'eliminazione", e.getMessage());
        }
    }

    /*  -------------------- METODI PRIVATI DI SUPPORTO --------------------  */

    /**
     * @brief Verifica tramite PrenotazioneService se esistono prenotazioni collegate all'aula indicata.
     *
     * @param idAula Codice identificativo univoco dell'aula.
     *
     * @return true se esiste almeno una prenotazione associata all'aula; false altrimenti.
     */
    private boolean verificaPresenzaPrenotazioni(String idAula) {
        if (prenotazioneService == null || idAula == null || idAula.trim().isEmpty()) {
            return false;
        }
        try {
            List<Prenotazione> prenotazioni = prenotazioneService.findAndFilterPrenotazioni(idAula, null, null, null, null);
            for (Prenotazione p : prenotazioni) {
                if (p.getAula() != null && p.getAula().getId().equalsIgnoreCase(idAula.trim())) {
                    return true;
                }
            }
        } catch (UniHubException ignored) {
            // In caso di indisponibilità temporanea si procede comunque al controllo di conferma standard
        }
        return false;
    }

    /**
     * @brief Ricarica i dati aggiornati dell'aula dall'archivio dopo la chiusura della finestra di modifica.
     */
    private void aggiornaSchedaDopoModifica() {
        if (aulaService == null || aulaSelezionata == null) {
            return;
        }
        try {
            List<Aula> risultati = aulaService.findAula(aulaSelezionata.getId());
            for (Aula a : risultati) {
                if (a.getId().equalsIgnoreCase(aulaSelezionata.getId())) {
                    this.aulaSelezionata = a;
                    showInformazioniAula();
                    break;
                }
            }
        } catch (UniHubException e) {
            showErrorAlert("Errore aggiornamento scheda", e.getMessage());
        }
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
        alert.setTitle("Scheda Aula");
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