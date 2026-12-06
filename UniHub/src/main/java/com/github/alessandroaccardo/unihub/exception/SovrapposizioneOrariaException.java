/**
 * @file SovrapposizioneOrariaException.java
 * 
 * @brief Definizione dell'eccezione per la gestione dei conflitti di sovrapposizione oraria d'aula o di docente..
 *
 * @details Viene sollevata dallo strato dei servizi applicativi (PrenotazioneService) durante l'inserimento
 * o la modifica di una prenotazione, qualora l'aula o il docente selezionati risultino già impegnati
 * nella medesima data e fascia oraria.
 * Estende UniHubException.
 *
 * @see com.github.alessandroaccardo.unihub.exception.UniHubException
 * @see com.github.alessandroaccardo.unihub.model.Prenotazione
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.exception;

/**
 * @class SovrapposizioneOrariaException
 * 
 * @brief Eccezione lanciata a fronte di conflitti di orario nell'agenda dipartimentale per aula o docente.
 */
public class SovrapposizioneOrariaException extends UniHubException {
    private static final String MESSAGGIO_DEFAULT = "Impossibile completare la prenotazione: rilevata una sovrapposizione oraria nell'agenda.";
    
    /**
    * @brief Costruttore di default privo di parametri.
    *
    * @details Crea un'eccezione senza specificare un messaggio descrittivo o una causa scatenante.
    */
    public SovrapposizioneOrariaException() {
	super(MESSAGGIO_DEFAULT);
    }

    /**
    * @brief Costruttore con messaggio descrittivo dell'anomalia.
    *
    * @param[in] msg Stringa contenente la descrizione dell'errore.
    */
    public SovrapposizioneOrariaException(String msg) {
	super(msg);
    }
    
    /**
    * @brief Costruttore con causa scatenante.
    *
    * @details Conserva il riferimento all'eccezione sottostante che ha causato il problema.
    *
    * @param[in] causa L'oggetto Throwable rappresentante l'eccezione originaria.
    */
    public SovrapposizioneOrariaException(Throwable causa) {
	super(MESSAGGIO_DEFAULT, causa);
    }
    
    /**
    * @brief Costruttore completo con messaggio descrittivo e causa scatenante.
    *
    * @param[in] msg Stringa contenente la descrizione dell'errore.
    * @param[in] causa L'oggetto Throwable rappresentante l'eccezione originaria.
    */
    public SovrapposizioneOrariaException(String msg, Throwable causa) {
	super(msg, causa);
    }
}
