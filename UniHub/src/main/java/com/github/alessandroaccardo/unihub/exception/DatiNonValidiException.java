/**
 * @file DatiNonValidiException.java
 * 
 * @brief Definizione dell'eccezione base per gli errori di validazione degli input e delle invarianti.
 *
 * @details Viene sollevata quando i dati inseriti dall'operatore o forniti a un metodo del dominio
 * non rispettano i vincoli sintattici, le precondizioni o i formati richiesti (es. campi obbligatori
 * vuoti, stringhe non valide).
 * Funge da superclasse per le eccezioni di validazione più specifiche
 * (CaratteriNonValidiException, FormatoEmailNonValidoException, CapienzaNonValidaException).
 * 
 * @see com.github.alessandroaccardo.unihub.exception.UniHubException
 * @see com.github.alessandroaccardo.unihub.exception.CaratteriNonValidiException
 * @see com.github.alessandroaccardo.unihub.exception.FormatoEmailNonValidoException
 * @see com.github.alessandroaccardo.unihub.exception.CapienzaNonValidaException
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.exception;

/**
 * @class DatiNonValidiException
 * 
 * @brief Eccezione lanciata a fronte di input sintatticamente errati o incompleti.
 */
public class DatiNonValidiException extends UniHubException {
    private static final String MESSAGGIO_DEFAULT = "Dati non validi: i dati forniti non sono validi o non rispettano i vincoli del sistema.";

    /**
    * @brief Costruttore di default privo di parametri.
    *
    * @details Crea un'eccezione senza specificare un messaggio descrittivo o una causa scatenante.
    */
    public DatiNonValidiException() {
	super(MESSAGGIO_DEFAULT);
    }

    /**
    * @brief Costruttore con messaggio descrittivo dell'anomalia.
    *
    * @param[in] msg Stringa contenente la descrizione dell'errore.
    */
    public DatiNonValidiException(String msg) {
	super(msg);
    }
    
    /**
    * @brief Costruttore con causa scatenante.
    *
    * @details Conserva il riferimento all'eccezione sottostante che ha causato il problema.
    *
    * @param[in] causa L'oggetto Throwable rappresentante l'eccezione originaria.
    */
    public DatiNonValidiException(Throwable causa) {
	super(MESSAGGIO_DEFAULT, causa);
    }
    
    /**
    * @brief Costruttore completo con messaggio descrittivo e causa scatenante.
    *
    * @param[in] msg Stringa contenente la descrizione dell'errore.
    * @param[in] causa L'oggetto Throwable rappresentante l'eccezione originaria.
    */
    public DatiNonValidiException(String msg, Throwable causa) {
	super(msg, causa);
    }
}
