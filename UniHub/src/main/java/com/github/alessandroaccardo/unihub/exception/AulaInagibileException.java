/**
 * @file AulaInagibileException.java
 * 
 * @brief Definizione dell'eccezione lanciata in caso di tentata prenotazione di un'aula contrassegnata come inagibile.
 *
 * @details Viene sollevata dallo strato dei servizi applicativi (PrenotazioneService) quando si tenta di registrare
 * o confermare una prenotazione per un'aula il cui stato di agibilità risulta disattivato.
 * Estende UniHubException.
 *
 * @see com.github.alessandroaccardo.unihub.exception.UniHubException
 * @see com.github.alessandroaccardo.unihub.model.Aula
 * @see com.github.alessandroaccardo.unihub.service.PrenotazioneService
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.exception;

/**
 * @class AulaInagibileException
 * 
 * @brief Eccezione lanciata a fronte di tentativi di prenotazione di aule inagibili.
 */
public class AulaInagibileException extends UniHubException {
private static final String MESSAGGIO_DEFAULT = "Aula inagibile: non è possibile effettuare la prenotazione per quest'aula.";
    
    /**
    * @brief Costruttore di default privo di parametri.
    *
    * @details Crea un'eccezione senza specificare un messaggio descrittivo o una causa scatenante.
    */
    public AulaInagibileException() {
	super(MESSAGGIO_DEFAULT);
    }

    /**
    * @brief Costruttore con messaggio descrittivo dell'anomalia.
    *
    * @param msg Stringa contenente la descrizione dell'errore.
    */
    public AulaInagibileException(String msg) {
	super(msg);
    }
    
    /**
    * @brief Costruttore con causa scatenante.
    *
    * @details Conserva il riferimento all'eccezione sottostante che ha causato il problema.
    *
    * @param causa L'oggetto Throwable rappresentante l'eccezione originaria.
    */
    public AulaInagibileException(Throwable causa) {
	super(MESSAGGIO_DEFAULT, causa);
    }
    
    /**
    * @brief Costruttore completo con messaggio descrittivo e causa scatenante.
    *
    * @param msg Stringa contenente la descrizione dell'errore.
    * @param causa L'oggetto Throwable rappresentante l'eccezione originaria.
    */
    public AulaInagibileException(String msg, Throwable causa) {
	super(msg, causa);
    }
}
