/**
 * @file SchedaAulaController.java
 *
 * @brief Controller JavaFX per il pop-up di consultazione della scheda dettaglio dell'aula.
 *
 * @details Mostra le informazioni anagrafiche e strutturali dell'aula selezionata. Offre i pulsanti "Elimina"
 * (con avviso bloccante per la cancellazione a cascata) e "Modifica" (per l'apertura del form di aggiornamento).
 *
 * @see com.github.alessandroaccardo.unihub.model.Aula
 * @see com.github.alessandroaccardo.unihub.service.AulaService
 * @see com.github.alessandroaccardo.unihub.service.StrutturaService
 * @see com.github.alessandroaccardo.unihub.service.PrenotazioneService
 * @see com.github.alessandroaccardo.unihub.controller.AggiungiModificaAulaController
 *
 * @author Alessandro Accardo, Francesca Catena, Francesco D'Amora
 */

package com.github.alessandroaccardo.unihub.controller;

import com.github.alessandroaccardo.unihub.model.Aula;
import com.github.alessandroaccardo.unihub.service.AulaService;
import com.github.alessandroaccardo.unihub.service.PrenotazioneService;
import com.github.alessandroaccardo.unihub.service.StrutturaService;

import javafx.event.ActionEvent;

/**
 * @class SchedaAulaController
 *
 * @brief Gestore degli eventi del pop-up di dettaglio della Scheda Aula.
 */
public class SchedaAulaController {
    private Aula aulaSelezionata;
    private AulaService aulaService;
    private StrutturaService strutturaService;
    private PrenotazioneService prenotazioneService;
    private AuleController auleController;

    /*  -------------------- INIZIALIZZAZIONE --------------------  */
    
    /**
     * @brief Inizializza i dati dell'aula da visualizzare e i riferimenti ai servizi applicativi.
     *
     * @param aula L'aula selezionata dalla tabella principale.
     * @param aulaService Servizio applicativo per le aule.
     * @param strutturaService Servizio applicativo per le strutture.
     * @param prenotazioneService Servizio applicativo per le prenotazioni.
     * @param auleController Controller principale per l'aggiornamento della tabella.
     */
    public void initData(Aula aula, AulaService aulaService, StrutturaService strutturaService, PrenotazioneService prenotazioneService, AuleController auleController) {
        // DA IMPLEMENTARE
    }
    
    /*  -------------------- GESTIONE VISUALIZZAZIONE DATI --------------------  */

    /**
     * @brief Popola le etichette della GUI con i dettagli dell'aula.
     */
    private void showInformazioniAula() {
        // DA IMPLEMENTARE
    }

    /*  -------------------- HANDLER --------------------  */
    
    /**
     * @brief Apre la finestra modale di modifica pre-compilata con i dati dell'aula.
     *
     * @param event L'evento di azione generato dal click sul pulsante "Modifica".
     */
    private void handleModificaAula(ActionEvent event) {
        // DA IMPLEMENTARE
    }

    /**
     * @brief Richiede conferma bloccante ed elimina l'aula con cancellazione a cascata delle prenotazioni.
     *
     * @param event L'evento di azione generato dal click sul pulsante "Elimina".
     */
    private void handleEliminaAula(ActionEvent event) {
        // DA IMPLEMENTARE
    }

}