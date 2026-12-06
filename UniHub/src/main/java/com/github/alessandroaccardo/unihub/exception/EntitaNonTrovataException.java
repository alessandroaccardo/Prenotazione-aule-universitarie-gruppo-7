/**
 * @file EntitaNonTrovataException.java
 * 
 * @brief Definizione dell'eccezione lanciata quando un'entità richiesta non è presente in archivio.
 *
 * @details Viene sollevata dallo strato dei servizi applicativi (Service Layer) quando un'operazione
 * di consultazione, aggiornamento o cancellazione fa riferimento a una chiave primaria o a un identificatore
 * (e-mail docente, codice aula, ID prenotazione) non corrispondente ad alcuna entità registrata.
 * Estende UniHubException.
 * 
 * @see com.github.alessandroaccardo.unihub.exception.UniHubException
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.exception;

/**
 * @class EntitaNonTrovataException
 * 
 * @brief Eccezione lanciata a fronte di fallimenti nelle operazioni di I/O o persistenza dati.
 */
public class EntitaNonTrovataException extends UniHubException  {
    private static final String MESSAGGIO_DEFAULT = "Entità non trovata: l'entità richiesta non è stata trovata all'interno dell'archivio di sistema.";
    
    /**
    * @brief Costruttore di default privo di parametri.
    *
    * @details Crea un'eccezione senza specificare un messaggio descrittivo o una causa scatenante.
    */
    public EntitaNonTrovataException() {
	super(MESSAGGIO_DEFAULT);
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
    * @details Conserva il riferimento all'eccezione sottostante che ha causato il problema.
    *
    * @param[in] causa L'oggetto Throwable rappresentante l'eccezione originaria.
    */
    public EntitaNonTrovataException(Throwable causa) {
	super(MESSAGGIO_DEFAULT, causa);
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
