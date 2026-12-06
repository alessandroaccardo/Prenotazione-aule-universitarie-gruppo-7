/**
 * @file CapienzaNonValidaException.java
 * 
 * @brief Definizione dell'eccezione per errori sul valore numerico della capienza di un'aula.
 *
 * @details Viene sollevata quando l'operatore inserisce una capienza minore o uguale a 0
 * oppure una stringa non convertibile in un numero intero valido.
 * Estende DatiNonValidiException per consentire la gestione polimorfica delle eccezioni di validazione.
 *
 * @see com.github.alessandroaccardo.unihub.exception.DatiNonValidiException
 * @see com.github.alessandroaccardo.unihub.model.Aula
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.exception;

/**
 * @class CapienzaNonValidaException
 * 
 * @brief Eccezione lanciata in caso di capienza aula minore o uguale a 0 o formato numerico errato.
 */
public class CapienzaNonValidaException extends DatiNonValidiException {
    private static final String MESSAGGIO_DEFAULT = "Capienza non valida: la capienza dell'aula deve essere un numero intero strettamente positivo (> 0).";
    
    /**
    * @brief Costruttore di default privo di parametri.
    *
    * @details Crea un'eccezione senza specificare un messaggio descrittivo o una causa scatenante.
    */
    public CapienzaNonValidaException() {
	super(MESSAGGIO_DEFAULT);
    }

    /**
    * @brief Costruttore con messaggio descrittivo dell'anomalia.
    *
    * @param[in] msg Stringa contenente la descrizione dell'errore.
    */
    public CapienzaNonValidaException(String msg) {
	super(msg);
    }
    
    /**
    * @brief Costruttore con causa scatenante.
    *
    * @details Conserva il riferimento all'eccezione sottostante che ha causato il problema.
    *
    * @param[in] causa L'oggetto Throwable rappresentante l'eccezione originaria.
    */
    public CapienzaNonValidaException(Throwable causa) {
	super(MESSAGGIO_DEFAULT, causa);
    }
    
    /**
    * @brief Costruttore completo con messaggio descrittivo e causa scatenante.
    *
    * @param[in] msg Stringa contenente la descrizione dell'errore.
    * @param[in] causa L'oggetto Throwable rappresentante l'eccezione originaria.
    */
    public CapienzaNonValidaException(String msg, Throwable causa) {
	super(msg, causa);
    }
}
