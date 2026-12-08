/**
 * @file DocentiController.java
 *
 * @brief Controller JavaFX per la vista principale della gestione docenti.
 *
 * @details Mantiene un'interfaccia contenente esclusivamente la tabella dei docenti ordinata alfabeticamente,
 * la barra di ricerca per cognome/e-mail e il pulsante per l'aggiunta di un nuovo docente. La selezione di una riga
 * scatena l'apertura della finestra modale di dettaglio SchedaDocenteController.
 *
 * @see com.github.alessandroaccardo.unihub.service.DocenteService
 * @see com.github.alessandroaccardo.unihub.service.PrenotazioneService
 * @see com.github.alessandroaccardo.unihub.model.Docente
 * @see com.github.alessandroaccardo.unihub.controller.SchedaDocenteController
 * @see com.github.alessandroaccardo.unihub.controller.AggiungiModificaDocenteController
 *
 * @author Alessandro Accardo, Francesca Catena, Francesco D'Amora
 */
package com.github.alessandroaccardo.unihub.controller;

import com.github.alessandroaccardo.unihub.model.Docente;
import com.github.alessandroaccardo.unihub.service.DocenteService;
import com.github.alessandroaccardo.unihub.service.PrenotazioneService;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.Initializable;

/**
 * @class DocentiController
 *
 * @brief Controller della vista principale dell'anagrafica Docenti.
 */
public class DocentiController implements Initializable {
    private DocenteService docenteService;
    private PrenotazioneService prenotazioneService;
    
    /*  -------------------- INIZIALIZZAZIONE --------------------  */
    
    /**
     * @brief Inietta le istanze dei servizi applicativi condivisi e carica la tabella dei docenti.
     *
     * @param docenteService Servizio applicativo per la gestione dei docenti.
     * @param prenotazioneService Servizio applicativo per la gestione delle prenotazioni.
     */
    public void setServices(DocenteService docenteService, PrenotazioneService prenotazioneService) {
        // DA IMPLEMENTARE
    }
    
    /**
     * @brief Inizializza la TableView, la barra di ricerca in tempo reale e il listener sulla selezione della riga.
     *
     * @param location Percorso relativo delle risorse FXML.
     * @param resources Bundle di risorse localizzate.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // DA IMPLEMENTARE
    }
    
    /**
     * @brief Ricarica la tabella dei docenti mantenendo l'ordinamento alfabetico per cognome e nome.
     */
    public void refreshTable() {
        // DA IMPLEMENTARE
    }
    
    /*  -------------------- HANDLER --------------------  */
    
    /**
     * @brief Filtra reattivamente la tabella dei docenti per cognome o e-mail.
     */
    private void handleSearch() {
        // DA IMPLEMENTARE
    }
    
    /**
     * @brief Apre il pop-up modale AggiungiModificaDocenteController per la creazione di un nuovo docente.
     *
     * @param event L'evento di azione generato dalla pressione del bottone "Aggiungi".
     */
    private void handleAddDocente(ActionEvent event) {
        // DA IMPLEMENTARE
    }

    /**
     * @brief Apre il pop-up modale SchedaDocenteController alla selezione di un docente dalla tabella.
     *
     * @param docente Il docente selezionato dalla riga della TableView.
     */
    private void openPopUpDettaglioDocente(Docente docente) {
        // DA IMPLEMENTARE
    }
    
}
