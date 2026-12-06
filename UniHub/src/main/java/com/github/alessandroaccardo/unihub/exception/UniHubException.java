/**
 * @file UniHubException.java
 * 
 * @brief Definizione della superclasse radice per la gerarchia delle eccezioni del sistema UniHub.
 *
 * @details Rappresenta l'astrazione di livello più alto per tutte le eccezioni personalizzate di dominio.
 * Estende RuntimeException consentendo la propagazione automatica delle anomalie dal modello
 * e dallo strato di servizio verso i controller della GUI.
 *
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.exception;

/**
 * @class UniHubException
 * 
 * @brief Superclasse base ed eccezione di dominio non controllata per l'intero sistema.
 *
 * @details Fornisce i costruttori per la gestione dei messaggi descrittivi e del concatenamento
 * delle eccezioni.
 */
public class UniHubException extends RuntimeException {

    /**
    * @brief Costruttore di default privo di parametri.
    *
    * @details Crea un'eccezione senza specificare un messaggio descrittivo o una causa scatenante.
    */
    public UniHubException() {
    }

    /**
    * @brief Costruttore con messaggio descrittivo dell'anomalia.
    *
    * @param[in] msg Stringa contenente la descrizione dell'errore.
    */
    public UniHubException(String msg) {
	super(msg);
    }
    
    /**
    * @brief Costruttore con causa scatenante.
    *
    * @details Conserva il riferimento all'eccezione sottostante che ha causato il problema.
    *
    * @param[in] causa L'oggetto Throwable rappresentante l'eccezione originaria.
    */
    public UniHubException(Throwable causa) {
	super(causa);
    }
    
    /**
    * @brief Costruttore completo con messaggio descrittivo e causa scatenante.
    *
    * @param[in] msg Stringa contenente la descrizione dell'errore.
    * @param[in] causa L'oggetto Throwable rappresentante l'eccezione originaria.
    */
    public UniHubException(String msg, Throwable causa) {
	super(msg, causa);
    }
}
