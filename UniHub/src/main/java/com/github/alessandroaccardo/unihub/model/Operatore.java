/**
 * @file Operatore.java
 *
 * @brief Entità di dominio che rappresenta l'operatore della segreteria didattica.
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
    private final String username;     // Identificativo univoco (immutabile)
    private final String passwordHash; // Password protetta

    /**
     * @brief Costruttore dell'Operatore.
     *
     * @param[in] username Username univoco fornito dall'Ateneo.
     * @param[in] passwordHash Hash della password.
     *
     * @throws DatiNonValidiException Se lo username o la password sono nulli o vuoti.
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
    
    // GETTER

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
    
    // OVERRIDE

    @Override
    public boolean equals(Object o) {
        // DA IMPLEMENTARE
    }

    @Override
    public int hashCode() {
        // DA IMPLEMENTARE
    }

    @Override
    public String toString() {
        // DA IMPLEMENTARE (Nota: non restituire passwordHash per questioni di sicurezza)
    }
}