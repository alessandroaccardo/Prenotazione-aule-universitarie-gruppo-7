/**
 * @file PersistenceException.java
 * 
 * @brief Definizione dell'eccezione per la gestione degli errori di persistenza.
 *
 * @details Viene sollevata dai Data Access Object (DAO) quando si verificano anomalie durante
 * le operazioni di lettura/scrittura su file locale, serializzazione, corruzione dell'archivio
 * o file non trovato.
 * Estende UniHubException.
 *
 * @see com.github.alessandroaccardo.unihub.exception.UniHubException
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.exception;

/**
 * @class PersistenceException
 * 
 * @brief Eccezione lanciata a fronte di fallimenti nelle operazioni di I/O o persistenza dati.
 */
public class PersistenceException extends UniHubException {
    private static final String MESSAGGIO_DEFAULT = "Errore di persistenza: si è verificato un errore durante l'accesso al sistema di persistenza dei dati.";
    
    /**
    * @brief Costruttore di default privo di parametri.
    *
    * @details Crea un'eccezione senza specificare un messaggio descrittivo o una causa scatenante.
    */
    public PersistenceException() {
	super(MESSAGGIO_DEFAULT);
    }

    /**
    * @brief Costruttore con messaggio descrittivo dell'anomalia.
    *
    * @param[in] msg Stringa contenente la descrizione dell'errore.
    */
    public PersistenceException(String msg) {
	super(msg);
    }
    
    /**
    * @brief Costruttore con causa scatenante.
    *
    * @details Conserva il riferimento all'eccezione sottostante che ha causato il problema.
    *
    * @param[in] causa L'oggetto Throwable rappresentante l'eccezione originaria.
    */
    public PersistenceException(Throwable causa) {
	super(MESSAGGIO_DEFAULT, causa);
    }
    
    /**
    * @brief Costruttore completo con messaggio descrittivo e causa scatenante.
    *
    * @param[in] msg Stringa contenente la descrizione dell'errore.
    * @param[in] causa L'oggetto Throwable rappresentante l'eccezione originaria.
    */
    public PersistenceException(String msg, Throwable causa) {
	super(msg, causa);
    }
}