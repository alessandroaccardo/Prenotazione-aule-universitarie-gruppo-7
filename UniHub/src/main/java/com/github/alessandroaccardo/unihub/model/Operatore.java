/**
 * @file Operatore.java
 * 
 * @brief Entità di dominio che rappresenta l'operatore unico della segreteria didattica.
 *
 * @details Incapsula le credenziali di accesso al sistema UniHub (username e password hashata).
 * L'identificativo univoco dell'operatore (username) è immutabile e costituisce la chiave primaria
 * di identità dell'entità nel Domain Model.
 *
 * @see com.github.alessandroaccardo.unihub.exception.DatiNonValidiException
 *
 * @author Francesco D'Amora
 */

package com.github.alessandroaccardo.unihub.model;

import com.github.alessandroaccardo.unihub.exception.DatiNonValidiException;
import java.util.Objects;

/**
 * @class Operatore
 * 
 * @brief Rappresenta l'utente della segreteria didattica autorizzato ad accedere al sistema UniHub.
 */
public class Operatore {
    private final String username;
    private final String passwordHash;

    /*  -------------------- COSTRUTTORI --------------------  */
    
    /**
     * @brief Costruttore dell'Operatore.
     *
     * @details Valida e inizializza i campi obbligatori garantendo che username e password hashata
     * non siano nulli o vuoti (Guard Clauses).
     *
     * @param username Username univoco fornito dall'Ateneo.
     * @param passwordHash Hash della password (SHA-256).
     *
     * @throws DatiNonValidiException Se lo username o la password sono nulli o privi di caratteri visibili.
     */
    public Operatore(String username, String passwordHash) {
        if (username == null || username.trim().isEmpty()) {
            throw new DatiNonValidiException("Lo username dell'operatore non può essere nullo o vuoto.");
        }
        if (passwordHash == null || passwordHash.trim().isEmpty()) {
            throw new DatiNonValidiException("L'hash della password non può essere nullo o vuoto.");
        }

        this.username = username.trim();
        this.passwordHash = passwordHash.trim();
    }

    /*  -------------------- GETTER --------------------  */
    
    /**
     * @brief Restituisce lo username identificativo dell'operatore.
     *
     * @return La stringa contenente lo username dell'operatore.
     */
    public String getUsername() {
        return username;
    }

    /**
     * @brief Restituisce l'hash protetto della password dell'operatore.
     *
     * @details Utilizzato dal servizio di autenticazione per la verifica delle credenziali in fase di login.
     *
     * @return La stringa contenente l'hash SHA-256 della password.
     */
    public String getPasswordHash() {
        return passwordHash;
    }

    /*  -------------------- OVERRIDE --------------------  */

    /**
     * @brief Confronta due oggetti Operatore per verificare l'uguaglianza di identità.
     *
     * @details L'uguaglianza si basa sull'uguaglianza dello username univoco dell'operatore.
     *
     * @param o L'oggetto da confrontare con l'istanza corrente.
     * @return true se gli oggetti rappresentano lo stesso operatore, false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Operatore operatore = (Operatore) o;
        return username.equals(operatore.username);
    }

    /**
     * @brief Calcola il codice hash dell'oggetto Operatore per l'inserimento in strutture dati Hash.
     *
     * @details Il codice hash viene generato a partire dallo username in modo coerente con equals().
     *
     * @return Il valore intero dell'hash code dell'operatore.
     */
    @Override
    public int hashCode() {
        return Objects.hash(username);
    }

    /**
     * @brief Restituisce la rappresentazione testuale dell'oggetto Operatore.
     *
     * @details Per ragioni di sicurezza e riservatezza, l'hash della password NON deve essere mai
     * incluso nella stringa restituita dal metodo toString().
     *
     * @return La stringa formattata contenente solo le informazioni non sensibili dell'operatore.
     */
    @Override
    public String toString() {
        return "Operatore{username='" + username + "'}";
    }
}
