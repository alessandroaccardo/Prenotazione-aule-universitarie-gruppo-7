/**
 * @file SchedaDocenteController.java
 *
 * @brief Controller JavaFX per il pop-up di consultazione della scheda dettaglio del docente.
 *
 * @details Mostra le informazioni anagrafiche complete del docente selezionato. Offre i pulsanti "Elimina"
 * (per l'eliminazione) e "Modifica" (per l'apertura del form di aggiornamento dati).
 *
 * @see com.github.alessandroaccardo.unihub.model.Docente
 * @see com.github.alessandroaccardo.unihub.service.DocenteService
 * @see com.github.alessandroaccardo.unihub.service.PrenotazioneService
 * @see com.github.alessandroaccardo.unihub.controller.AggiungiModificaDocenteController
 *
 * @author Alessandro Accardo, Francesca Catena, Francesco D'Amora
 */

package com.github.alessandroaccardo.unihub.controller;

import com.github.alessandroaccardo.unihub.model.Docente;
import com.github.alessandroaccardo.unihub.service.DocenteService;
import com.github.alessandroaccardo.unihub.service.PrenotazioneService;
import javafx.event.ActionEvent;

/**
 * @class SchedaDocenteController
 *
 * @brief Gestore degli eventi del pop-up di dettaglio della Scheda Docente.
 */
public class SchedaDocenteController {
    private Docente docenteSelezionato;
    private DocenteService docenteService;
    private PrenotazioneService prenotazioneService;
    private DocentiController docentiController;

    /*  -------------------- INIZIALIZZAZIONE --------------------  */
    
    /**
     * @brief Inizializza i dati del docente da visualizzare e i riferimenti ai servizi applicativi.
     *
     * @param docente Il docente selezionato dalla tabella principale.
     * @param docenteService Servizio applicativo per la gestione docenti.
     * @param prenotazioneService Servizio applicativo per la gestione delle prenotazioni.
     * @param docentiController Riferimento al controller della vista principale per l'aggiornamento della tabella.
     */
    public void initData(Docente docente, DocenteService docenteService, PrenotazioneService prenotazioneService, DocentiController docentiController) {
        // DA IMPLEMENTARE
    }
    
    /*  -------------------- GESTIONE VISUALIZZAZIONE DATI --------------------  */

    /**
     * @brief Popola le etichette della GUI e imposta l'immagine del profilo del docente.
     */
    private void showInformazioniDocente() {
        // DA IMPLEMENTARE
    }
    
    /*  -------------------- HANDLER --------------------  */

    /**
     * @brief Apre la finestra modale di modifica dati pre-compilata con l'anagrafica del docente.
     *
     * @param event L'evento di azione generato dal click sul pulsante "Modifica".
     */
    private void handleModificaDocente(ActionEvent event) {
        // DA IMPLEMENTARE
    }

    /**
     * @brief Richiede conferma bloccante ed elimina il docente con cancellazione a cascata delle prenotazioni.
     *
     * @param event L'evento di azione generato dal click sul pulsante "Elimina".
     */
    private void handleEliminaDocente(ActionEvent event) {
        // DA IMPLEMENTARE
    }

}
