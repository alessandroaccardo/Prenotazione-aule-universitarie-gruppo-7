/**
 * @file OperatoreNonAutenticatoException.java
 * 
 * @brief Definizione dell'eccezione per la gestione degli errori di persistenza.
 *
 * @details Viene sollevata dallo strato dei servizi applicativi (Service Layer) quando un metodo di business
 * viene invocato senza che sia stata previamente stabilita una sessione di autenticazione valida
 * per l'operatore della segreteria didattica.
 * Estende UniHubException.
 * 
 * @see com.github.alessandroaccardo.unihub.exception.UniHubException
 * @see com.github.alessandroaccardo.unihub.service.SessioneService
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.exception;

/**
 * @class OperatoreNonAutenticatoException
 * 
 * @brief Eccezione lanciata a fronte di tentativi di esecuzione di operazioni senza sessione attiva.
 */
public class OperatoreNonAutenticatoException extends UniHubException {
    private static final String MESSAGGIO_DEFAULT = "Accesso negato: operatore della segreteria didattica non autenticato o sessione scaduta.";

    /**
    * @brief Costruttore di default privo di parametri.
    *
    * @details Crea un'eccezione senza specificare un messaggio descrittivo o una causa scatenante.
    */
    public OperatoreNonAutenticatoException() {
	super(MESSAGGIO_DEFAULT);
    }

    /**
    * @brief Costruttore con messaggio descrittivo dell'anomalia.
    *
    * @param[in] msg Stringa contenente la descrizione dell'errore.
    */
    public OperatoreNonAutenticatoException(String msg) {
	super(msg);
    }
    
    /**
    * @brief Costruttore con causa scatenante.
    *
    * @details Conserva il riferimento all'eccezione sottostante che ha causato il problema.
    *
    * @param[in] causa L'oggetto Throwable rappresentante l'eccezione originaria.
    */
    public OperatoreNonAutenticatoException(Throwable causa) {
	super(MESSAGGIO_DEFAULT, causa);
    }
    
    /**
    * @brief Costruttore completo con messaggio descrittivo e causa scatenante.
    *
    * @param[in] msg Stringa contenente la descrizione dell'errore.
    * @param[in] causa L'oggetto Throwable rappresentante l'eccezione originaria.
    */
    public OperatoreNonAutenticatoException(String msg, Throwable causa) {
	super(msg, causa);
    }
}
