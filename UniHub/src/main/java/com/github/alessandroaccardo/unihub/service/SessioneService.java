/**
 * @file SessioneService.java
 * @brief Servizio applicativo per la gestione dell'autenticazione e dello stato della sessione utente.
 *
 * @details Implementa il pattern Singleton per garantire l'esistenza di un'unica
 * istanza globale di sessione. Gestisce le procedure di Login e Logout,
 * assicurando che l'accesso ai dati dipartimentali avvenga solo previa autenticazione.
 *
 * @see com.github.alessandroaccardo.unihub.exception.CredenzialiNonValideException
 * @see com.github.alessandroaccardo.unihub.exception.DatiNonValidiException
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.service;

import com.github.alessandroaccardo.unihub.exception.CredenzialiNonValideException;
import com.github.alessandroaccardo.unihub.exception.DatiNonValidiException;

/**
 * @class SessioneService
 * @brief Gestore Singleton della sessione dell'operatore della segreteria didattica.
 */
public class SessioneService {
    private String usernameCorrente;
    private boolean autenticato;
    
    /**
    * @brief Costruttore privato per impedire la diretta istanziazione dall'esterno.
    */
    private SessioneService() {
	this.usernameCorrente = null;
	this.autenticato = false;
    }
    
    /**
    * @class SingletonHolder
    * @brief Classe interna statica per l'inizializzazione dell'istanza.
    */
    private static class SingletonHolder {
	private static final SessioneService INSTANCE = new SessioneService();
    }
    
    /**
    * @brief Restituisce l'unica istanza attiva del servizio di sessione.
    *
    * @return L'istanza Singleton di SessioneService.
    */
    public static SessioneService getInstance() {
	return SingletonHolder.INSTANCE;
    }
    
    /**
    * @brief Esegue la procedura di Login dell'operatore della segreteria didattica.
    *
    * @details Valida le precondizioni sui campi di input, confronta lo username e l'hash della password
    * forniti con quelli memorizzati nell'archivio. Se l'autenticazione ha successo, attiva la sessione.
    *
    * @param[in] username Lo username inserito dall'operatore (non null, non vuoto).
    * @param[in] password La password in chiaro inserita dall'operatore (non null, non vuota).
    * @param[in] usernameAtteso Lo username valido registrato nell'archivio locale (ED1).
    * @param[in] passwordHashAtteso L'hash SHA-256 della password registrata nell'archivio locale (NF2).
    *
    * @return true se l'autenticazione è avvenuta con successo.
    *
    * @throws DatiNonValidiException Se username o password inseriti sono nulli o vuoti.
    * @throws CredenzialiNonValideException Se le credenziali non corrispondono a quelle registrate.
    */
    public boolean login(String username, String password, String usernameAtteso, String passwordHashAtteso) {
	if(username == null || username.trim().isEmpty()) {
	    throw new DatiNonValidiException("Lo username non può essere vuoto.");
	}
	if(password == null || password.trim().isEmpty()) {
	    throw new DatiNonValidiException("La password non può essere vuota.");
	}
	
	String usernameInput = username.trim();
	
	String passwordHashInput = Integer.toHexString(password.hashCode());
	
	if (!usernameInput.equalsIgnoreCase(usernameAtteso) || !passwordHashInput.equals(passwordHashAtteso)) {
	    logout();
	    throw new CredenzialiNonValideException("Credenziali errate.");
	}
	
	this.usernameCorrente = usernameInput;
	this.autenticato = true;
	
	return true;
    }
    
    /**
    * @brief Termina la sessione corrente dell'operatore (Logout).
    *
    * @details Invalida lo stato di autenticazione e azzera lo username memorizzato.
    */
    public void logout() {
	this.usernameCorrente = null;
	this.autenticato = false;
    }
    
    /**
    * @brief Verifica se sussiste una sessione utente attiva.
    *
    * @return true se l'operatore è autenticato; false altrimenti.
    */
    public boolean isAutenticato() {
	return autenticato;
    }
    
    /**
    * @brief Restituisce lo username dell'operatore attualmente autenticato.
    * Può essere utile nel caso in cui, in un aggiornamento futuro, si volessero
    * aggiungere più utenti.
    * 
    * @return La stringa dello username se l'utente è autenticato; null altrimenti.
    */
    public String getUsernameCorrente() {
	return usernameCorrente;
    }
}
