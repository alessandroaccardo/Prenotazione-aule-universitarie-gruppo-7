/**
 * @file FormatoEmailNonValidoException.java
 * 
 * @brief Definizione dell'eccezione per errori di formato sintattico dell'indirizzo e-mail.
 *
 * @details Viene sollevata quando una stringa fornita come indirizzo e-mail istituzionale (es. per l'entità Docente)
 * non rispetta l'espressione regolare di validazione sintattica standard.
 * Estende UniHubException.
 *
 * @see com.github.alessandroaccardo.unihub.exception.DatiNonValidiException
 * @see com.github.alessandroaccardo.unihub.model.Docente
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.exception;

/**
 * @class FormatoEmailNonValidoException
 * 
 * @brief Eccezione lanciata a fronte dell'inserimento di caratteri alfabetici non ammessi.
 */
public class FormatoEmailNonValidoException extends DatiNonValidiException {
    private static final String MESSAGGIO_DEFAULT = "Formato e-mail non valido: l'indirizzo inserito non rispetta la sintassi richiesta.";

    /**
    * @brief Costruttore di default privo di parametri.
    *
    * @details Crea un'eccezione senza specificare un messaggio descrittivo o una causa scatenante.
    */
    public FormatoEmailNonValidoException() {
	super(MESSAGGIO_DEFAULT);
    }

    /**
    * @brief Costruttore con messaggio descrittivo dell'anomalia.
    *
    * @param[in] msg Stringa contenente la descrizione dell'errore.
    */
    public FormatoEmailNonValidoException(String msg) {
	super(msg);
    }
    
    /**
    * @brief Costruttore con causa scatenante.
    *
    * @details Conserva il riferimento all'eccezione sottostante che ha causato il problema.
    *
    * @param[in] causa L'oggetto Throwable rappresentante l'eccezione originaria.
    */
    public FormatoEmailNonValidoException(Throwable causa) {
	super(MESSAGGIO_DEFAULT, causa);
    }
    
    /**
    * @brief Costruttore completo con messaggio descrittivo e causa scatenante.
    *
    * @param[in] msg Stringa contenente la descrizione dell'errore.
    * @param[in] causa L'oggetto Throwable rappresentante l'eccezione originaria.
    */
    public FormatoEmailNonValidoException(String msg, Throwable causa) {
	super(msg, causa);
    }
}
