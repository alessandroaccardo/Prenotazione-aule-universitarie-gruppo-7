/**
 * @file EntitaGiaEsistenteException.java
 * 
 * @brief Definizione dell'eccezione lanciata in caso di tentata duplicazione di una chiave primaria.
 *
 * @details Viene sollevata dallo strato dei servizi applicativi (Service Layer) quando si tenta
 * di inserire o registrare un'entità di dominio (Docente, Aula, Campus, Edificio, Piano)
 * il cui identificatore univoco (e-mail, codice aula, nome) risulta già registrato in archivio.
 * Estende UniHubException.
 * 
 * @see com.github.alessandroaccardo.unihub.exception.UniHubException
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.exception;

/**
 * @class EntitaGiaEsistenteException
 * 
 * @brief Eccezione lanciata per violazione dei vincoli di unicità delle entità di dominio.
 */
public class EntitaGiaEsistenteException extends UniHubException {
    private static final String MESSAGGIO_DEFAULT = "Entità già esistente: l'entità risulta già presente all'interno dell'archivio di sistema.";

    /**
    * @brief Costruttore di default privo di parametri.
    *
    * @details Crea un'eccezione senza specificare un messaggio descrittivo o una causa scatenante.
    */
    public EntitaGiaEsistenteException() {
	super(MESSAGGIO_DEFAULT);
    }

    /**
    * @brief Costruttore con messaggio descrittivo dell'anomalia.
    *
    * @param[in] msg Stringa contenente la descrizione dell'errore.
    */
    public EntitaGiaEsistenteException(String msg) {
	super(msg);
    }
    
    /**
    * @brief Costruttore con causa scatenante.
    *
    * @details Conserva il riferimento all'eccezione sottostante che ha causato il problema.
    *
    * @param[in] causa L'oggetto Throwable rappresentante l'eccezione originaria.
    */
    public EntitaGiaEsistenteException(Throwable causa) {
	super(MESSAGGIO_DEFAULT, causa);
    }
    
    /**
    * @brief Costruttore completo con messaggio descrittivo e causa scatenante.
    *
    * @param[in] msg Stringa contenente la descrizione dell'errore.
    * @param[in] causa L'oggetto Throwable rappresentante l'eccezione originaria.
    */
    public EntitaGiaEsistenteException(String msg, Throwable causa) {
	super(msg, causa);
    }
}
