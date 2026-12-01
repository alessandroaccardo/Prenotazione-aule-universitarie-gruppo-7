/**
 * @file Campus.java
 * @brief Definizione della classe Campus per la gestione del livello primario delle strutture dipartimentali.
 * 
 * La classe Campus rappresenta la radice della gerarchia delle strutture dell'ateneo
 * (Campus -> Edificio -> Piano -> Aula). Gestisce la relazione di composizione con gli edifici
 * afferenti, garantendo l'incapsulamento dello stato interno, il controllo dell'unicità
 * delle strutture e la corretta propagazione della cancellazione a cascata.
 * 
 * @see Edificio.java
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.model;

import java.util.ArrayList;
import java.util.List;

public class Campus {
    private final String nome;
    private final List<Edificio> edifici;
    
    /**
     * @brief Costruisce un nuovo Campus con il nome specificato.
     * 
     * Inizializza il nome del campus rimuovendo gli spazi ai margini e
     * alloca una collezione vuota per la gestione dei relativi edifici.
     * 
     * @param[in] nome La denominazione del campus (non deve essere null o vuota).
     * 
     * @throws IllegalArgumentException Se la stringa del nome è null o composta esclusivamente da spazi vuoti.
     */
    public Campus(String nome) {
	if (nome == null || nome.trim().isEmpty()) {
	    throw new IllegalArgumentException("Il nome del campus non può essere vuoto.");
	}
	
	this.nome = nome.trim();
	this.edifici = new ArrayList<>();
    }
    
    /**
     * @brief Restituisce la denominazione del Campus.
     * 
     * @return La stringa contenente la denominazione.
     */
    public String getNome() {
	return nome;
    }
    
    /**
     * @brief Restituisce la lista non modificabile degli edifici appartenenti al campus.
     * 
     * Garantisce l'incapsulamento dello stato interno restituendo una vista in sola lettura
     * della collezione, impedendo modifiche dirette dall'esterno.
     * 
     * @return Lista non modificabile contenente gli edifici associati al campus.
     */
    public List<Edificio> getEdifici() {
	// DA IMPLEMENTARE
    }
    
    /**
     * @brief Aggiunge un nuovo edificio al campus, verificandone l'unicità.
     *  
     * Esegue un controllo di validazione per evitare riferimenti nulli e verifica che
     * non esista già un piano avente lo stesso nome (confronto case-insensitive).
     * 
     * @param[in] edificio L'oggetto Edificio da associare al campus.
     * 
     * @return true se l'inserimento è avvenuto con successo; false se l'oggetto è null
     *		o se esiste già un edificio con lo stesso nome nel campus.
     */
    public boolean aggiungiEdificio(Edificio edificio) {
	// DA IMPLEMENTARE
    }
    
    /**
     * @brief Rimuove un edificio dalla collezione del campus.
     * 
     * @param[in] edificio L'oggetto Edificio da disassociare dal campus.
     * 
     * @return true se l'edificio era presente ed è stato rimosso; false altrimenti.
     */
    public boolean rimuoviEdificio(Edificio edificio) {
	// DA IMPLEMENTARE
    }
    
}
