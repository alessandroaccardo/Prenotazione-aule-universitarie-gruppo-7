/**
 * @file Operatore.java
 *
 * @brief Entità di dominio che rappresenta l'operatore della segreteria didattica.
 *
 * @author Francesco D'Amora
 */

package com.github.alessandroaccardo.unihub.model;

import java.util.Objects;

/**
 * @class Operatore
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
     * @throws IllegalArgumentException Se lo username è nullo o vuoto.
     */
    public Operatore(String username, String passwordHash) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Lo username dell'operatore non può essere nullo o vuoto.");
        }
        this.username = username.trim();
        this.passwordHash = (passwordHash != null) ? passwordHash.trim() : "";
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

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
        // DA IMPLEMENTARE
    }
}