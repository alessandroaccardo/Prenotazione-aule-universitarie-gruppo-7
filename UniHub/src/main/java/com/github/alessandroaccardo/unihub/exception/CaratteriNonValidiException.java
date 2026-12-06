/**
 * @file CaratteriNonValidiException.java
 * 
 * @brief Definizione dell'eccezione per errori di presenza di caratteri non ammessi negli input testuali.
 *
 * @details Viene sollevata quando una stringa destinata ad anagrafiche (es. nome o cognome di un docente)
 * contiene cifre numeriche, simboli o caratteri non alfabetici in violazione delle regole sintattiche del dominio.
 * Estende DatiNonValidiException per consentire la gestione polimorfica delle eccezioni di validazione.
 *
 * @see com.github.alessandroaccardo.unihub.exception.DatiNonValidiException
 * @see com.github.alessandroaccardo.unihub.model.Docente
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.exception;

/**
 * @class CaratteriNonValidiException
 * 
 * @brief Eccezione lanciata a fronte dell'inserimento di caratteri alfabetici non ammessi.
 */
public class CaratteriNonValidiException extends DatiNonValidiException {
    private static final String MESSAGGIO_DEFAULT = "Caratteri non validi: il testo contiene numeri o simboli non ammessi.";

    /**
    * @brief Costruttore di default privo di parametri.
    *
    * @details Crea un'eccezione senza specificare un messaggio descrittivo o una causa scatenante.
    */
    public CaratteriNonValidiException() {
	super(MESSAGGIO_DEFAULT);
    }

    /**
    * @brief Costruttore con messaggio descrittivo dell'anomalia.
    *
    * @param[in] msg Stringa contenente la descrizione dell'errore.
    */
    public CaratteriNonValidiException(String msg) {
	super(msg);
    }
    
    /**
    * @brief Costruttore con causa scatenante.
    *
    * @details Conserva il riferimento all'eccezione sottostante che ha causato il problema.
    *
    * @param[in] causa L'oggetto Throwable rappresentante l'eccezione originaria.
    */
    public CaratteriNonValidiException(Throwable causa) {
	super(MESSAGGIO_DEFAULT, causa);
    }
    
    /**
    * @brief Costruttore completo con messaggio descrittivo e causa scatenante.
    *
    * @param[in] msg Stringa contenente la descrizione dell'errore.
    * @param[in] causa L'oggetto Throwable rappresentante l'eccezione originaria.
    */
    public CaratteriNonValidiException(String msg, Throwable causa) {
	super(msg, causa);
    }
}
