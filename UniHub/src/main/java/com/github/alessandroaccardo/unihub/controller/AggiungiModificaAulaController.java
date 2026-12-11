/**
 * @file AggiungiModificaAulaController.java
 *
 * @brief Controller JavaFX per la finestra modale di inserimento o modifica dell'anagrafica aula.
 *
 * @details Gestisce in modalità duale l'inserimento e la modifica di un'aula,
 * occupandosi della selezione a cascata di Campus, Edificio e Piano, dell'estensione e rimozione
 * dinamica delle strutture tramite StrutturaService, della validazione live
 * di ID univoco e capienza, degli avvisi informativi su capienza ridotta e inagibilità
 * e della conferma bloccante in caso di annullamento (pulsante ANNULLA o 'X').
 *
 * @see com.github.alessandroaccardo.unihub.model.Aula
 * @see com.github.alessandroaccardo.unihub.model.Campus
 * @see com.github.alessandroaccardo.unihub.model.Edificio
 * @see com.github.alessandroaccardo.unihub.model.Piano
 * @see com.github.alessandroaccardo.unihub.model.Strumentazione
 * @see com.github.alessandroaccardo.unihub.service.AulaService
 * @see com.github.alessandroaccardo.unihub.service.StrutturaService
 * @see com.github.alessandroaccardo.unihub.service.PrenotazioneService
 * @see com.github.alessandroaccardo.unihub.controller.AulaController
 *
 * @author Alessandro Accardo, Francesca Catena, Francesco D'Amora
 */
package com.github.alessandroaccardo.unihub.controller;

import com.github.alessandroaccardo.unihub.exception.UniHubException;
import com.github.alessandroaccardo.unihub.model.Aula;
import com.github.alessandroaccardo.unihub.model.Campus;
import com.github.alessandroaccardo.unihub.model.Edificio;
import com.github.alessandroaccardo.unihub.model.Piano;
import com.github.alessandroaccardo.unihub.model.Prenotazione;
import com.github.alessandroaccardo.unihub.model.Strumentazione;
import com.github.alessandroaccardo.unihub.service.AulaService;
import com.github.alessandroaccardo.unihub.service.PrenotazioneService;
import com.github.alessandroaccardo.unihub.service.StrutturaService;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * @class AggiungiModificaAulaController
 *
 * @brief Gestore degli eventi del form modale per l'inserimento o la modifica di un'aula.
 */
public class AggiungiModificaAulaController {

    @FXML
    private Label titoloLabel; // Etichetta del titolo finestra ("Aggiungi aula" / "Modifica aula").

    @FXML
    private ComboBox<Campus> campusComboBox; // Menu a tendina per la selezione del Campus.

    @FXML
    private Button addCampusButton; // Pulsante '+' per l'aggiunta di un nuovo Campus.

    @FXML
    private Button removeCampusButton; // Pulsante '-' per la rimozione del Campus selezionato.

    @FXML
    private ComboBox<Edificio> edificioComboBox; // Menu a tendina per la selezione dell'Edificio (dipende dal Campus).

    @FXML
    private Button addEdificioButton; // Pulsante '+' per l'aggiunta di un nuovo Edificio nel Campus selezionato.

    @FXML
    private Button removeEdificioButton; // Pulsante '-' per la rimozione dell'Edificio selezionato.

    @FXML
    private ComboBox<Piano> pianoComboBox; // Menu a tendina per la selezione del Piano (dipende dall'Edificio).

    @FXML
    private Button addPianoButton; // Pulsante '+' per l'aggiunta di un nuovo Piano nell'Edificio selezionato.

    @FXML
    private Button removePianoButton; // Pulsante '-' per la rimozione del Piano selezionato.

    @FXML
    private TextField nomeField; // Campo di testo per la denominazione dell'aula.

    @FXML
    private TextField idField; // Campo di testo per il codice identificativo univoco (ID) dell'aula.

    @FXML
    private Label idErrorLabel; // Etichetta inline di errore per codice aula già esistente.

    @FXML
    private TextField capienzaField; // Campo di testo per la capienza massima dell'aula (> 0).

    @FXML
    private Label capienzaErrorLabel; // Etichetta inline di errore per capienza non valida.

    @FXML
    private CheckBox proiettoreCheckBox; // CheckBox per la dotazione strumentale Proiettore.

    @FXML
    private CheckBox preseElettricheCheckBox; // CheckBox per la dotazione strumentale Prese elettriche.

    @FXML
    private CheckBox impiantoAudioCheckBox; // CheckBox per la dotazione strumentale Impianto audio.

    @FXML
    private CheckBox inagibileCheckBox; // CheckBox per contrassegnare l'aula come inagibile.

    @FXML
    private Button annullaButton; // Pulsante per l'annullamento dell'operazione corrente.

    @FXML
    private Button confermaButton; // Pulsante per la conferma ("CONFERMA" in inserimento, "SALVA" in modifica).

    private AulaService aulaService;                    // Servizio applicativo di dominio per la gestione delle aule.
    private StrutturaService strutturaService;          // Servizio applicativo di dominio per la gerarchia delle strutture.
    private PrenotazioneService prenotazioneService;    // Servizio applicativo per la verifica/rimozione prenotazioni in modifica.
    private Aula aulaDaModificare;                      // Riferimento all'aula esistente in modalità modifica; null in inserimento.
    private AulaController aulaController;              // Controller della vista principale per il refresh della tabella.
    private boolean isEditMode;                         // Flag di stato: true in modalità modifica, false in inserimento.
    private boolean chiusaPerRimozioneStruttura;

    /*  -------------------- INIZIALIZZAZIONE --------------------  */

    /**
     * @brief Inizializza i controlli grafici, lo sblocco a cascata delle ComboBox e i listener di validazione.
     */
    @FXML
    private void initialize() {
        hideError(idErrorLabel);
        hideError(capienzaErrorLabel);

        edificioComboBox.setDisable(true);
        addEdificioButton.setDisable(true);
        removeCampusButton.setDisable(true);
        removeEdificioButton.setDisable(true);

        pianoComboBox.setDisable(true);
        addPianoButton.setDisable(true);
        removePianoButton.setDisable(true);

        // Sblocco a cascata Campus -> Edificio -> Piano
        campusComboBox.valueProperty().addListener((obs, oldCampus, newCampus) -> {
            onCampusChanged(newCampus);
            validateForm();
        });

        edificioComboBox.valueProperty().addListener((obs, oldEdificio, newEdificio) -> {
            onEdificioChanged(newEdificio);
            validateForm();
        });

        pianoComboBox.valueProperty().addListener((obs, oldPiano, newPiano) -> {
            removePianoButton.setDisable(newPiano == null);
            validateForm();
        });

        // Validazione live dei campi testuali obbligatori
        nomeField.textProperty().addListener((obs, oldVal, newVal) -> validateForm());
        idField.textProperty().addListener((obs, oldVal, newVal) -> validateForm());
        capienzaField.textProperty().addListener((obs, oldVal, newVal) -> validateForm());
    }

    /**
     * @brief Overload di compatibilità (4 parametri) per la modalità inserimento o senza PrenotazioneService.
     *
     * @param aulaService Servizio applicativo per le aule.
     * @param strutturaService Servizio applicativo per le strutture.
     * @param aulaDaModificare L'istanza di Aula da modificare, oppure null per un nuovo inserimento.
     * @param aulaController Riferimento al controller principale per il refresh della tabella.
     */
    public void initData(AulaService aulaService, StrutturaService strutturaService, Aula aulaDaModificare, AulaController aulaController) {
        initData(aulaService, strutturaService, null, aulaDaModificare, aulaController);
    }

    /**
     * @brief Inizializza il form impostando i servizi e la modalità operativa (inserimento o modifica).
     *
     * @param aulaService Servizio applicativo per la gestione delle aule.
     * @param strutturaService Servizio applicativo per la gerarchia Campus/Edificio/Piano.
     * @param prenotazioneService Servizio applicativo per verificare ed eliminare prenotazioni associate.
     * @param aulaDaModificare L'istanza di Aula da modificare, oppure null per un nuovo inserimento.
     * @param aulaController Riferimento al controller principale per aggiornare la tabella al termine.
     */
    public void initData(AulaService aulaService, StrutturaService strutturaService, PrenotazioneService prenotazioneService, Aula aulaDaModificare, AulaController aulaController) {
        this.aulaService = aulaService;
        this.strutturaService = strutturaService;
        this.prenotazioneService = prenotazioneService;
        this.aulaDaModificare = aulaDaModificare;
        this.aulaController = aulaController;
        this.isEditMode = (aulaDaModificare != null);
        this.chiusaPerRimozioneStruttura = false;

        caricaCampus(null);

        if (isEditMode) {
            if (titoloLabel != null) {
                titoloLabel.setText("Modifica aula");
            }
            confermaButton.setText("SALVA");
            popolaCampiModifica(aulaDaModificare);
            idField.setDisable(true);
        } else {
            if (titoloLabel != null) {
                titoloLabel.setText("Aggiungi aula");
            }
            confermaButton.setText("CONFERMA");
            idField.setDisable(false);
        }

        validateForm();
    }

    /*  -------------------- HANDLER STRUTTURE (+ / -) --------------------  */

    /**
     * @brief Apre il pop-up bloccante per aggiungere un nuovo Campus all'anagrafica strutture.
     *
     * @param event L'evento generato dal pulsante '+' accanto al Campus.
     */
    @FXML
    private void handleAddCampus(ActionEvent event) {
        if (strutturaService == null) {
            return;
        }
        Optional<String> nuovoNome = mostraDialogAggiungiStruttura(
                "Aggiungi Campus",
                "Inserire il nome del Campus da aggiungere:",
                "Campus già esistente.",
                nome -> strutturaService.findCampus(nome).isPresent()
        );

        if (nuovoNome.isPresent()) {
            try {
                Campus creato = strutturaService.addCampus(nuovoNome.get());
                caricaCampus(creato);
            } catch (UniHubException e) {
                showErrorAlert("Errore aggiunta Campus", e.getMessage());
            }
        }
    }

    /**
     * @brief Richiede conferma ed elimina il Campus selezionato a cascata.
     *
     * @param event L'evento generato dal pulsante '-' accanto al Campus.
     */
    @FXML
    private void handleRemoveCampus(ActionEvent event) {
        Campus selezionato = campusComboBox.getValue();
        if (selezionato == null || strutturaService == null) {
            return;
        }
        if (!confermaRimozioneStruttura("Elimina Campus", "Campus")) {
            return;
        }
        try {
            rimuoviPrenotazioniPerStruttura(selezionato.getNome(), null, null);
            strutturaService.removeCampus(selezionato.getNome());
            if (aulaController != null) {
                aulaController.refreshTable();
            }
            if (isEditMode) {
                this.chiusaPerRimozioneStruttura = true;
                chiudiFinestra();
                return;
            }
            caricaCampus(null);
        } catch (UniHubException e) {
            showErrorAlert("Errore rimozione Campus", e.getMessage());
        }
    }

    /**
     * @brief Apre il pop-up bloccante per aggiungere un nuovo Edificio nel Campus selezionato.
     *
     * @param event L'evento generato dal pulsante '+' accanto all'Edificio.
     */
    @FXML
    private void handleAddEdificio(ActionEvent event) {
        Campus campus = campusComboBox.getValue();
        if (campus == null || strutturaService == null) {
            return;
        }

        Optional<String> nuovoNome = mostraDialogAggiungiStruttura(
                "Aggiungi Edificio",
                "Inserire il nome dell'Edificio da aggiungere:",
                "Edificio già esistente all’interno di questo Campus",
                nome -> esisteEdificioInCampus(campus.getNome(), nome)
        );

        if (nuovoNome.isPresent()) {
            try {
                Edificio creato = strutturaService.addEdificio(campus.getNome(), nuovoNome.get());
                caricaEdifici(campus.getNome(), creato);
            } catch (UniHubException e) {
                showErrorAlert("Errore aggiunta Edificio", e.getMessage());
            }
        }
    }

    /**
     * @brief Richiede conferma ed elimina l'Edificio selezionato a cascata.
     *
     * @param event L'evento generato dal pulsante '-' accanto all'Edificio.
     */
    @FXML
    private void handleRemoveEdificio(ActionEvent event) {
        Campus campus = campusComboBox.getValue();
        Edificio edificio = edificioComboBox.getValue();
        if (campus == null || edificio == null || strutturaService == null) {
            return;
        }
        if (!confermaRimozioneStruttura("Elimina Edificio", "Edificio")) {
            return;
        }
        try {
            rimuoviPrenotazioniPerStruttura(campus.getNome(), edificio.getNome(), null);
            strutturaService.removeEdificio(campus.getNome(), edificio.getNome());
            if (aulaController != null) {
                aulaController.refreshTable();
            }
            if (isEditMode) {
                this.chiusaPerRimozioneStruttura = true;
                chiudiFinestra();
                return;
            }
            caricaEdifici(campus.getNome(), null);
        } catch (UniHubException e) {
            showErrorAlert("Errore rimozione Edificio", e.getMessage());
        }
    }

    /**
     * @brief Apre il pop-up bloccante per aggiungere un nuovo Piano nell'Edificio selezionato.
     *
     * @param event L'evento generato dal pulsante '+' accanto al Piano.
     */
    @FXML
    private void handleAddPiano(ActionEvent event) {
        Campus campus = campusComboBox.getValue();
        Edificio edificio = edificioComboBox.getValue();
        if (campus == null || edificio == null || strutturaService == null) {
            return;
        }

        Optional<String> nuovoNome = mostraDialogAggiungiStruttura(
                "Aggiungi Piano",
                "Inserire il nome del Piano da aggiungere:",
                "Piano già esistente all’interno di questo edificio",
                nome -> esistePianoInEdificio(campus.getNome(), edificio.getNome(), nome)
        );

        if (nuovoNome.isPresent()) {
            try {
                Piano creato = strutturaService.addPiano(campus.getNome(), edificio.getNome(), nuovoNome.get());
                caricaPiani(campus.getNome(), edificio.getNome(), creato);
            } catch (UniHubException e) {
                showErrorAlert("Errore aggiunta Piano", e.getMessage());
            }
        }
    }

    /**
     * @brief Richiede conferma ed elimina il Piano selezionato a cascata.
     *
     * @param event L'evento generato dal pulsante '-' accanto al Piano.
     */
    @FXML
    private void handleRemovePiano(ActionEvent event) {
        Campus campus = campusComboBox.getValue();
        Edificio edificio = edificioComboBox.getValue();
        Piano piano = pianoComboBox.getValue();
        if (campus == null || edificio == null || piano == null || strutturaService == null) {
            return;
        }
        if (!confermaRimozioneStruttura("Elimina Piano", "Piano")) {
            return;
        }
        try {
            rimuoviPrenotazioniPerStruttura(campus.getNome(), edificio.getNome(), piano.getNome());
            strutturaService.removePiano(campus.getNome(), edificio.getNome(), piano.getNome());
            if (aulaController != null) {
                aulaController.refreshTable();
            }
            if (isEditMode) {
                this.chiusaPerRimozioneStruttura = true;
                chiudiFinestra();
                return;
            }
            caricaPiani(campus.getNome(), edificio.getNome(), null);
        } catch (UniHubException e) {
            showErrorAlert("Errore rimozione Piano", e.getMessage());
        }
    }

    /*  -------------------- HANDLER CONFERMA / ANNULLA --------------------  */

    /**
     * @brief Valida i dati inseriti, gestisce gli avvisi di modifica e salva l'aula tramite AulaService.
     *
     * @details In modalità modifica verifica la presenza di prenotazioni associate e mostra eventuali
     * note informative bloccanti per riduzione capienza o attivazione dello stato
     * di inagibilità, eliminando a cascata le prenotazioni se resa inagibile.
     *
     * @param event L'evento generato dal click sul pulsante "CONFERMA" o "SALVA".
     */
    @FXML
    private void handleConferma(ActionEvent event) {
        if (aulaService == null) {
            showErrorAlert("Errore di inizializzazione", "Servizio aule non disponibile.");
            return;
        }

        Campus campus = campusComboBox.getValue();
        Edificio edificio = edificioComboBox.getValue();
        Piano piano = pianoComboBox.getValue();
        String nome = safeTrim(nomeField.getText());
        String id = isEditMode ? aulaDaModificare.getId() : safeTrim(idField.getText());
        Integer capienzaObj = parseCapienzaPositiva(safeTrim(capienzaField.getText()));

        if (campus == null || edificio == null || piano == null || nome.isEmpty() || id.isEmpty() || capienzaObj == null) {
            return;
        }

        int capienza = capienzaObj.intValue();
        Set<Strumentazione> strumentazioni = raccogliStrumentazioniSelezionate();
        boolean agibile = !inagibileCheckBox.isSelected();

        try {
            if (isEditMode) {
                boolean haPrenotazioni = aulaHaPrenotazioni(id);

                if (haPrenotazioni && capienza < aulaDaModificare.getCapienza()) {
                    mostraNotaInformativa(
                            "Nota informativa: capienza",
                            "Attenzione! Sono presenti prenotazioni a carico dell’aula. Salvare una capienza minore rispetto a quella utilizzata in fase di prenotazione potrebbe provocare ai docenti dei seri disagi organizzativi"
                    );
                }

                boolean diventataInagibile = aulaDaModificare.isAgibile() && !agibile;
                if (haPrenotazioni && diventataInagibile) {
                    mostraNotaInformativa(
                            "Nota informativa: inagibilità",
                            "Attenzione! Sono presenti prenotazioni a carico dell’aula. Salvare un’aula come inagibile comporterà l’eliminazione di tutte le prenotazioni associate ad essa"
                    );
                    if (prenotazioneService != null) {
                        prenotazioneService.removePrenotazioniPerAula(id);
                    }
                }

                Aula aulaAggiornata = new Aula(campus, edificio, piano, nome, id, capienza, strumentazioni, agibile);
                aulaService.updateAula(aulaAggiornata);
            } else {
                Aula nuovaAula = new Aula(campus, edificio, piano, nome, id, capienza, strumentazioni, agibile);
                aulaService.addAula(nuovaAula);
            }

            if (aulaController != null) {
                aulaController.refreshTable();
            }
            chiudiFinestra();
        } catch (UniHubException e) {
            showErrorAlert("Errore di salvataggio", e.getMessage());
        }
    }

    /**
     * @brief Gestisce la richiesta di annullamento dal pulsante "ANNULLA".
     *
     * @param event L'evento generato dal click su "ANNULLA".
     */
    @FXML
    private void handleAnnulla(ActionEvent event) {
        richiediChiusuraConConferma();
    }

    /**
     * @brief Mostra il dialogo bloccante di conferma annullamento (usato sia da "ANNULLA" sia dalla 'X' della finestra).
     *
     * @details Implementa i requisiti (inserimento) e (modifica).
     */
    public void richiediChiusuraConConferma() {
        String titolo = isEditMode ? "Annulla modifica aula" : "Annulla inserimento aula";
        String messaggio = isEditMode
                ? "Vuoi annullare la modifica dell’aula? Le modifiche effettuate verranno perse in modo irreversibile"
                : "Vuoi annullare l’inserimento dell’aula? I dati compilati verranno eliminati in modo irreversibile";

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

    /*  -------------------- SUPPORTO GERARCHIA STRUTTURE --------------------  */

    /**
     * @brief Gestisce il cambio di Campus aggiornando l'abilitazione e il contenuto della ComboBox Edificio.
     */
    private void onCampusChanged(Campus nuovoCampus) {
        removeCampusButton.setDisable(nuovoCampus == null);
        edificioComboBox.getItems().clear();
        edificioComboBox.setValue(null);
        pianoComboBox.getItems().clear();
        pianoComboBox.setValue(null);
        pianoComboBox.setDisable(true);
        addPianoButton.setDisable(true);
        removePianoButton.setDisable(true);

        if (nuovoCampus == null) {
            edificioComboBox.setDisable(true);
            addEdificioButton.setDisable(true);
            removeEdificioButton.setDisable(true);
        } else {
            edificioComboBox.setDisable(false);
            addEdificioButton.setDisable(false);
            caricaEdifici(nuovoCampus.getNome(), null);
        }
    }

    /**
     * @brief Gestisce il cambio di Edificio aggiornando l'abilitazione e il contenuto della ComboBox Piano.
     */
    private void onEdificioChanged(Edificio nuovoEdificio) {
        removeEdificioButton.setDisable(nuovoEdificio == null);
        pianoComboBox.getItems().clear();
        pianoComboBox.setValue(null);

        Campus campus = campusComboBox.getValue();
        if (campus == null || nuovoEdificio == null) {
            pianoComboBox.setDisable(true);
            addPianoButton.setDisable(true);
            removePianoButton.setDisable(true);
        } else {
            pianoComboBox.setDisable(false);
            addPianoButton.setDisable(false);
            caricaPiani(campus.getNome(), nuovoEdificio.getNome(), null);
        }
    }

    /**
     * @brief Carica l'elenco dei Campus in campusComboBox e seleziona opzionalmente una voce.
     */
    private void caricaCampus(Campus daSelezionare) {
        if (strutturaService == null) {
            return;
        }
        try {
            List<Campus> lista = strutturaService.getTuttiCampus();
            campusComboBox.setItems(FXCollections.observableArrayList(lista));
            if (daSelezionare != null) {
                for (Campus c : lista) {
                    if (c.equals(daSelezionare)) {
                        campusComboBox.setValue(c);
                        break;
                    }
                }
            } else {
                campusComboBox.setValue(null);
            }
        } catch (UniHubException e) {
            showErrorAlert("Errore caricamento Campus", e.getMessage());
        }
    }

    /**
     * @brief Carica gli Edifici del Campus specificato in edificioComboBox.
     */
    private void caricaEdifici(String nomeCampus, Edificio daSelezionare) {
        if (strutturaService == null) {
            return;
        }
        try {
            List<Edificio> lista = strutturaService.getEdificiPerCampus(nomeCampus);
            edificioComboBox.setItems(FXCollections.observableArrayList(lista));
            if (daSelezionare != null) {
                for (Edificio e : lista) {
                    if (e.equals(daSelezionare)) {
                        edificioComboBox.setValue(e);
                        break;
                    }
                }
            } else {
                edificioComboBox.setValue(null);
            }
        } catch (UniHubException e) {
            showErrorAlert("Errore caricamento Edifici", e.getMessage());
        }
    }

    /**
     * @brief Carica i Piani dell'Edificio specificato in pianoComboBox.
     */
    private void caricaPiani(String nomeCampus, String nomeEdificio, Piano daSelezionare) {
        if (strutturaService == null) {
            return;
        }
        try {
            List<Piano> lista = strutturaService.getPianiPerEdificio(nomeCampus, nomeEdificio);
            pianoComboBox.setItems(FXCollections.observableArrayList(lista));
            if (daSelezionare != null) {
                for (Piano p : lista) {
                    if (p.equals(daSelezionare)) {
                        pianoComboBox.setValue(p);
                        break;
                    }
                }
            } else {
                pianoComboBox.setValue(null);
            }
        } catch (UniHubException e) {
            showErrorAlert("Errore caricamento Piani", e.getMessage());
        }
    }

    /**
     * @brief Verifica se esiste già un Edificio con il nome indicato nel Campus corrente.
     */
    private boolean esisteEdificioInCampus(String nomeCampus, String nomeEdificio) {
        try {
            for (Edificio e : strutturaService.getEdificiPerCampus(nomeCampus)) {
                if (e.getNome().equalsIgnoreCase(nomeEdificio)) {
                    return true;
                }
            }
        } catch (UniHubException ignored) {
            // Nessuna azione: gestito dal chiamante se necessario
        }
        return false;
    }

    /**
     * @brief Verifica se esiste già un Piano con il nome indicato nell'Edificio corrente.
     */
    private boolean esistePianoInEdificio(String nomeCampus, String nomeEdificio, String nomePiano) {
        try {
            for (Piano p : strutturaService.getPianiPerEdificio(nomeCampus, nomeEdificio)) {
                if (p.getNome().equalsIgnoreCase(nomePiano)) {
                    return true;
                }
            }
        } catch (UniHubException ignored) {
            // Nessuna azione: gestito dal chiamante se necessario
        }
        return false;
    }

    /**
     * @brief Elimina le prenotazioni associate alle aule che ricadono nella struttura da rimuovere.
     */
    private void rimuoviPrenotazioniPerStruttura(String nomeCampus, String nomeEdificio, String nomePiano) {
        if (prenotazioneService == null || aulaService == null) {
            return;
        }
        List<Aula> auleCoinvolte = aulaService.filterAule(nomeCampus, nomeEdificio, nomePiano, 0, null, false);
        for (Aula a : auleCoinvolte) {
            prenotazioneService.removePrenotazioniPerAula(a.getId());
        }
    }

    /*  -------------------- POPOLAMENTO E VALIDAZIONE FORM --------------------  */

    /**
     * @brief Popola i campi del form con i dati attuali dell'aula da modificare.
     *
     * @param aula L'entità Aula da modificare.
     */
    private void popolaCampiModifica(Aula aula) {
        if (aula.getCampus() != null) {
            for (Campus c : campusComboBox.getItems()) {
                if (c.equals(aula.getCampus())) {
                    campusComboBox.setValue(c);
                    break;
                }
            }
        }
        if (aula.getEdificio() != null) {
            for (Edificio e : edificioComboBox.getItems()) {
                if (e.equals(aula.getEdificio())) {
                    edificioComboBox.setValue(e);
                    break;
                }
            }
        }
        if (aula.getPiano() != null) {
            for (Piano p : pianoComboBox.getItems()) {
                if (p.equals(aula.getPiano())) {
                    pianoComboBox.setValue(p);
                    break;
                }
            }
        }

        nomeField.setText(aula.getNome() != null ? aula.getNome() : "");
        idField.setText(aula.getId() != null ? aula.getId() : "");
        capienzaField.setText(String.valueOf(aula.getCapienza()));

        proiettoreCheckBox.setSelected(aula.hasStrumentazione(Strumentazione.PROIETTORE));
        preseElettricheCheckBox.setSelected(aula.hasStrumentazione(Strumentazione.PRESE_ELETTRICHE));
        impiantoAudioCheckBox.setSelected(aula.hasStrumentazione(Strumentazione.IMPIANTO_AUDIO));
        inagibileCheckBox.setSelected(!aula.isAgibile());
    }

    /**
     * @brief Valida in tempo reale tutti i campi obbligatori e aggiorna lo stato del pulsante di conferma.
     */
    private void validateForm() {
        if (aulaService == null) {
            confermaButton.setDisable(true);
            return;
        }

        boolean strutturaSelezionata = (campusComboBox.getValue() != null) && (edificioComboBox.getValue() != null) && (pianoComboBox.getValue() != null);

        String nome = safeTrim(nomeField.getText());
        boolean nomeValido = !nome.isEmpty();

        boolean idValido = true;
        if (!isEditMode) {
            String id = safeTrim(idField.getText());
            if (id.isEmpty()) {
                idValido = false;
                hideError(idErrorLabel);
            } else if (aulaService.existsId(id)) {
                idValido = false;
                showError(idErrorLabel, "Codice aula già esistente");
            } else {
                hideError(idErrorLabel);
            }
        } else {
            hideError(idErrorLabel);
        }

        String capienzaStr = safeTrim(capienzaField.getText());
        boolean capienzaValida;
        if (capienzaStr.isEmpty()) {
            capienzaValida = false;
            hideError(capienzaErrorLabel);
        } else if (parseCapienzaPositiva(capienzaStr) == null) {
            capienzaValida = false;
            showError(capienzaErrorLabel, "Capienza non valida");
        } else {
            capienzaValida = true;
            hideError(capienzaErrorLabel);
        }

        confermaButton.setDisable(!(strutturaSelezionata && nomeValido && idValido && capienzaValida));
    }

    /**
     * @brief Raccoglie le strumentazioni selezionate tramite le tre CheckBox del form.
     *
     * @return Set delle strumentazioni spuntate dall'operatore.
     */
    private Set<Strumentazione> raccogliStrumentazioniSelezionate() {
        Set<Strumentazione> selezionate = EnumSet.noneOf(Strumentazione.class);
        if (proiettoreCheckBox.isSelected()) {
            selezionate.add(Strumentazione.PROIETTORE);
        }
        if (preseElettricheCheckBox.isSelected()) {
            selezionate.add(Strumentazione.PRESE_ELETTRICHE);
        }
        if (impiantoAudioCheckBox.isSelected()) {
            selezionate.add(Strumentazione.IMPIANTO_AUDIO);
        }
        return selezionate;
    }

    /**
     * @brief Verifica se l'aula indicata possiede almeno una prenotazione registrata.
     */
    private boolean aulaHaPrenotazioni(String idAula) {
        if (prenotazioneService == null || idAula == null || idAula.trim().isEmpty()) {
            return false;
        }
        List<Prenotazione> prenotazioni = prenotazioneService.findAndFilterPrenotazioni(idAula, null, null, null, null);
        for (Prenotazione p : prenotazioni) {
            if (p.getAula() != null && p.getAula().getId().equalsIgnoreCase(idAula.trim())) {
                return true;
            }
        }
        return false;
    }

    /*  -------------------- POP-UP DI SUPPORTO --------------------  */

    /**
     * @brief Interfaccia funzionale di controllo duplicati per il pop-up di aggiunta struttura.
     */
    @FunctionalInterface
    private interface DuplicatoStrutturaChecker {
        boolean esiste(String nomeNormalizzato);
    }

    /**
     * @brief Mostra la finestra di dialogo bloccante per aggiungere Campus, Edificio o Piano.
     */
    private Optional<String> mostraDialogAggiungiStruttura(String titolo, String promptMessaggio, String messaggioDuplicato,DuplicatoStrutturaChecker checker) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle(titolo);
        dialog.setHeaderText(null);
        if (confermaButton != null && confermaButton.getScene() != null) {
            dialog.initOwner(confermaButton.getScene().getWindow());
        }

        ButtonType btnConferma = new ButtonType("Conferma", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnAnnulla = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().setAll(btnConferma, btnAnnulla);

        Label promptLabel = new Label(promptMessaggio);
        TextField inputField = new TextField();
        inputField.setPrefWidth(320.0);

        Label errorInline = new Label(messaggioDuplicato);
        errorInline.setStyle("-fx-text-fill: #b91c1c; -fx-font-size: 11.5px; -fx-font-weight: bold;");
        errorInline.setVisible(false);
        errorInline.setManaged(false);

        VBox content = new VBox(8.0, promptLabel, inputField, errorInline);
        content.setPadding(new Insets(12.0));
        dialog.getDialogPane().setContent(content);

        Node okButton = dialog.getDialogPane().lookupButton(btnConferma);
        okButton.setDisable(true);

        inputField.textProperty().addListener((obs, oldVal, newVal) -> {
            String testo = safeTrim(newVal);
            if (testo.isEmpty()) {
                hideError(errorInline);
                okButton.setDisable(true);
            } else if (checker.esiste(testo)) {
                showError(errorInline, messaggioDuplicato);
                okButton.setDisable(true);
            } else {
                hideError(errorInline);
                okButton.setDisable(false);
            }
        });

        dialog.setResultConverter(buttonType -> (buttonType == btnConferma) ? safeTrim(inputField.getText()) : null);
        return dialog.showAndWait();
    }

    /**
     * @brief Mostra il pop-up bloccante di conferma rimozione struttura.
     */
    private boolean confermaRimozioneStruttura(String titolo, String tipoStruttura) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText("Vuoi rimuovere questo " + tipoStruttura
                        + "? Questa azione comporterà l’eliminazione della struttura e di tutte quelle che dipendono da essa, incluse le aule e le prenotazioni ad esse associate."
        );
        if (confermaButton != null && confermaButton.getScene() != null) {
            alert.initOwner(confermaButton.getScene().getWindow());
        }

        ButtonType btnConferma = new ButtonType("Conferma", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnAnnulla = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(btnConferma, btnAnnulla);

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == btnConferma;
    }

    /**
     * @brief Mostra una nota informativa bloccante con pulsante "Ok".
     */
    private void mostraNotaInformativa(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        if (confermaButton != null && confermaButton.getScene() != null) {
            alert.initOwner(confermaButton.getScene().getWindow());
        }

        ButtonType btnOk = new ButtonType("Ok", ButtonBar.ButtonData.OK_DONE);
        alert.getButtonTypes().setAll(btnOk);
        alert.showAndWait();
    }

    /*  -------------------- UTILITÀ --------------------  */

    /**
     * @brief Tenta di convertire una stringa in un intero strettamente positivo (> 0).
     */
    private Integer parseCapienzaPositiva(String testo) {
        if (testo == null || testo.isEmpty()) {
            return null;
        }
        try {
            int valore = Integer.parseInt(testo);
            return (valore > 0) ? Integer.valueOf(valore) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * @brief Esegue il trim sicuro di una stringa gestendo eventuali valori nulli.
     */
    private String safeTrim(String value) {
        return (value != null) ? value.trim() : "";
    }

    /**
     * @brief Rende visibile una label di errore inline impostandone il testo e l'ingombro nel layout.
     */
    private void showError(Label label, String messaggio) {
        label.setText(messaggio);
        label.setVisible(true);
        label.setManaged(true);
    }

    /**
     * @brief Nasconde una label di errore inline azzerandone l'ingombro nel layout.
     */
    private void hideError(Label label) {
        label.setVisible(false);
        label.setManaged(false);
    }

    /**
     * @brief Visualizza una finestra di dialogo bloccante di errore per anomalie di dominio o di persistenza.
     */
    private void showErrorAlert(String header, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Gestione Aule");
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
    
    /**
     * @brief Indica se la finestra è stata chiusa automaticamente a seguito dell'eliminazione
     *        di una struttura durante la modalità modifica.
     *
     * @return true se la chiusura è avvenuta per rimozione struttura in modifica; false altrimenti.
     */
    public boolean isChiusaPerRimozioneStruttura() {
        return chiusaPerRimozioneStruttura;
    }
    
}