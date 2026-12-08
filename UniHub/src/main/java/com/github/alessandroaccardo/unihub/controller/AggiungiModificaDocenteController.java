/**
 * @file AggiungiModificaDocenteController.java
 *
 * @brief Controller JavaFX per la finestra modale di inserimento o modifica dell'anagrafica docente.
 *
 * @details Gestisce l'acquisizione, la validazione sintattica dei dati (nome, cognome, e-mail) e il salvataggio
 * del docente. In modalità modifica mantiene l'e-mail disabilitata. Contiene i tasti "Salva" e "Annulla".
 *
 * @see com.github.alessandroaccardo.unihub.model.Docente
 * @see com.github.alessandroaccardo.unihub.service.DocenteService
 * @see com.github.alessandroaccardo.unihub.exception.CaratteriNonValidiException
 * @see com.github.alessandroaccardo.unihub.exception.FormatoEmailNonValidoException
 * @see com.github.alessandroaccardo.unihub.exception.EntitaGiaEsistenteException
 *
 * @author Alessandro Accardo, Francesca Catena, Francesco D'Amora
 */

package com.github.alessandroaccardo.unihub.controller;

import com.github.alessandroaccardo.unihub.model.Docente;
import com.github.alessandroaccardo.unihub.service.DocenteService;
import javafx.event.ActionEvent;

/**
 * @class AggiungiModificaDocenteController
 *
 * @brief Gestore degli eventi del form modale per l'inserimento o la modifica di un docente.
 */
public class AggiungiModificaDocenteController {
    private Docente docenteDaModificare;
    private DocenteService docenteService;
    private DocentiController docenteController;
    private boolean isEditMode;

    /*  -------------------- INIZIALIZZAZIONE --------------------  */
    
    /**
     * @brief Inizializza il form impostando la modalità (nuovo inserimento o modifica di docente esistente).
     *
     * @param docenteService Servizio applicativo per la gestione docenti.
     * @param docenteDaModificare L'istanza di Docente da modificare, oppure null per un nuovo inserimento.
     * @param docenteController Riferimento al controller principale per aggiornare la tabella.
     */
    public void initData(DocenteService docenteService, Docente docenteDaModificare, DocentiController docenteController) {
        // DA IMPLEMENTARE
    }
    
    /*  -------------------- HANDLER --------------------  */

    /**
     * @brief Apre il FileChooser di sistema per la selezione della foto profilo del docente.
     *
     * @param event L'evento di azione generato dal click su "Sfoglia...".
     */
    private void handleBrowsePhoto(ActionEvent event) {
        // DA IMPLEMENTARE
    }

    /**
     * @brief Valida i campi obbligatori e salva il docente tramite addDocente() o editDocente().
     *
     * @param event L'evento di azione generato dal click sul pulsante "Salva".
     */
    private void handleSalva(ActionEvent event) {
        // DA IMPLEMENTARE
    }

    /**
     * @brief Gestisce l'interruzione della compilazione mostrando la notifica di conferma annullamento.
     *
     * @param event L'evento di azione generato dal click sul pulsante "Annulla".
     */
    private void handleAnnulla(ActionEvent event) {
        // DA IMPLEMENTARE
    }
    
}
