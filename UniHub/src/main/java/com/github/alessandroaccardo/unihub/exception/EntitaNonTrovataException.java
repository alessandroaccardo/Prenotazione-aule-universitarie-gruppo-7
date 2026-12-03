/**
 * @file EntitaNonTrovataException.java
 * @brief Definizione dell'eccezione lanciata quando un'entità richiesta non è presente in archivio.
 *
 * @details Viene sollevata dallo strato dei servizi applicativi (Service Layer) quando un'operazione
 * di consultazione, aggiornamento o cancellazione fa riferimento a una chiave primaria o a un identificatore
 * (e-mail docente, codice aula, ID prenotazione) non corrispondente ad alcuna entità registrata.
 * 
 * @see com.github.alessandroaccardo.unihub.exception.UniHubException
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.exception;

/**
 * @class EntitaNonTrovataException
 * @brief Eccezione lanciata a fronte di fallimenti nelle operazioni di I/O o persistenza dati.
 */
public class EntitaNonTrovataException extends UniHubException  {

    /**
    * @brief Costruttore di default privo di parametri.
    *
    * Crea un'eccezione senza specificare un messaggio descrittivo o una causa scatenante.
    */
    public EntitaNonTrovataException() {
	super("L'entità richiesta non è stata trovata all'interno dell'archivio di sistema.");
    }

    /**
    * @brief Costruttore con messaggio descrittivo dell'anomalia.
    *
    * @param[in] msg Stringa contenente la descrizione dell'errore.
    */
    public EntitaNonTrovataException(String msg) {
	super(msg);
    }
    
    /**
    * @brief Costruttore con causa scatenante.
    *
    * Conserva il riferimento all'eccezione sottostante che ha causato il problema.
    *
    * @param[in] causa L'oggetto Throwable rappresentante l'eccezione originaria.
    */
    public EntitaNonTrovataException(Throwable causa) {
	super("Impossibile recuperare l'entità richiesta.", causa);
    }
    
    /**
    * @brief Costruttore completo con messaggio descrittivo e causa scatenante.
    *
    * @param[in] msg Stringa contenente la descrizione dell'errore.
    * @param[in] causa L'oggetto Throwable rappresentante l'eccezione originaria.
    */
    public EntitaNonTrovataException(String msg, Throwable causa) {
	super(msg, causa);
    }
}
