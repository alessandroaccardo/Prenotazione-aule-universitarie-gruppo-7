/**
 * @file PrenotazioneScadutaException.java
 * 
 * @brief Definizione dell'eccezione per tentativi di salvataggio di prenotazioni con orario d'inizio ormai trascorso.
 *
 * @details Viene sollevata dallo strato dei servizi applicativi (PrenotazioneService) quando, al momento della
 * conferma finale di inserimento, la data e l'ora di inizio della prenotazione risultano collocate nel passato
 * a causa del prolungarsi della sessione di compilazione dell'operatore.
 * Estende UniHubException.
 *
 * @see com.github.alessandroaccardo.unihub.exception.UniHubException
 * @see com.github.alessandroaccardo.unihub.service.PrenotazioneService
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.exception;

/**
 * @class PrenotazioneScadutaException
 * 
 * @brief Eccezione lanciata per prenotazioni la cui fascia oraria d'inizio è già trascorsa.
 */
public class PrenotazioneScadutaException extends UniHubException {
    private static final String MESSAGGIO_DEFAULT = "Prenotazione scaduta: orario/giorno superato.";
    
    /**
    * @brief Costruttore di default privo di parametri.
    *
    * @details Crea un'eccezione senza specificare un messaggio descrittivo o una causa scatenante.
    */
    public PrenotazioneScadutaException() {
	super(MESSAGGIO_DEFAULT);
    }

    /**
    * @brief Costruttore con messaggio descrittivo dell'anomalia.
    *
    * @param[in] msg Stringa contenente la descrizione dell'errore.
    */
    public PrenotazioneScadutaException(String msg) {
	super(msg);
    }
    
    /**
    * @brief Costruttore con causa scatenante.
    *
    * @details Conserva il riferimento all'eccezione sottostante che ha causato il problema.
    *
    * @param[in] causa L'oggetto Throwable rappresentante l'eccezione originaria.
    */
    public PrenotazioneScadutaException(Throwable causa) {
	super(MESSAGGIO_DEFAULT, causa);
    }
    
    /**
    * @brief Costruttore completo con messaggio descrittivo e causa scatenante.
    *
    * @param[in] msg Stringa contenente la descrizione dell'errore.
    * @param[in] causa L'oggetto Throwable rappresentante l'eccezione originaria.
    */
    public PrenotazioneScadutaException(String msg, Throwable causa) {
	super(msg, causa);
    }
}
