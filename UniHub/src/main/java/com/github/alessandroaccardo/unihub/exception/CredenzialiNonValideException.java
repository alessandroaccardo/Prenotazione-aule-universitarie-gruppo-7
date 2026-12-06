/**
 * @file CredenzialiNonValideException.java
 * 
 * @brief Definizione dell'eccezione per errori di presenza di caratteri non ammessi negli input testuali.
 *
 * @details Viene sollevata dallo strato di autenticazione/servizio (SessioneService) quando le credenziali
 * fornite dall'operatore della segreteria didattica (username o password) non corrispondono a quelle
 * memorizzate in modo sicuro nell'archivio di sistema.
 * Estende DatiNonValidiException per consentire la gestione polimorfica delle eccezioni di validazione.
 *
 * @see com.github.alessandroaccardo.unihub.exception.UniHubException
 * @see com.github.alessandroaccardo.unihub.service.SessioneService
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.exception;

/**
 * @class CaratteriNonValidiException
 * 
 * @brief Eccezione lanciata per tentativi di autenticazione con credenziali errate.
 */
public class CredenzialiNonValideException extends DatiNonValidiException {
    private static final String MESSAGGIO_DEFAULT = "Credenziali errate: impossibile verificare l'autenticazione dell'operatore.";

    /**
    * @brief Costruttore di default privo di parametri.
    *
    * @details Crea un'eccezione senza specificare un messaggio descrittivo o una causa scatenante.
    */
    public CredenzialiNonValideException() {
	super(MESSAGGIO_DEFAULT);
    }

    /**
    * @brief Costruttore con messaggio descrittivo dell'anomalia.
    *
    * @param[in] msg Stringa contenente la descrizione dell'errore.
    */
    public CredenzialiNonValideException(String msg) {
	super(msg);
    }
    
    /**
    * @brief Costruttore con causa scatenante.
    *
    * @details Conserva il riferimento all'eccezione sottostante che ha causato il problema.
    *
    * @param[in] causa L'oggetto Throwable rappresentante l'eccezione originaria.
    */
    public CredenzialiNonValideException(Throwable causa) {
	super(MESSAGGIO_DEFAULT, causa);
    }
    
    /**
    * @brief Costruttore completo con messaggio descrittivo e causa scatenante.
    *
    * @param[in] msg Stringa contenente la descrizione dell'errore.
    * @param[in] causa L'oggetto Throwable rappresentante l'eccezione originaria.
    */
    public CredenzialiNonValideException(String msg, Throwable causa) {
	super(msg, causa);
    }
}
