/**
 * @file Struttura.java
 * 
 * @brief Definizione della superclasse astratta base per gli elementi della gerarchia delle strutture dell'ateneo.
 * 
 * @details Rappresenta l'astrazione di livello più alto per le strutture dell'ateneo (Campus, Edificio, Piano).
 * Fattorizza l'attributo comune della denominazione (nome), ne garantisce l'immutabilità e l'incapsulamento
 * e definisce i contratti per la validazione delle precondizioni e l'uguaglianza concettuale.
 * 
 * @see com.github.alessandroaccardo.unihub.model.StrutturaContenitore
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.model;

import com.github.alessandroaccardo.unihub.exception.DatiNonValidiException;
import java.util.Locale;
import java.util.Objects;

/**
 * @class Struttura
 * 
 * @brief Superclasse astratta ed entità base per la gerarchia delle strutture dell'ateneo.
 *
 * @details Garantisce che ogni struttura possieda una denominazione valida,
 * non nulla e non vuota, mantenendola immutabile durante l'intero ciclo di vita dell'oggetto.
 */
public abstract class Struttura {
    private final String nome;
    
    /*  -------------------- COSTRUTTORI --------------------  */
    
    /**
     * @brief Costruttore che inizializza una nuova struttura con la denominazione specificata.
     *
     * @details Esegue la validazione sulla precondizione del nome: verifica che la stringa
     * non sia null o vuota e rimuove gli eventuali spazi bianchi ai margini tramite trim().
     *
     * @param nome La denominazione della struttura (non null, non vuota).
     *
     * @throws DatiNonValidiException Se la stringa fornita è null o composta unicamente da spazi vuoti.
     */
    public Struttura(String nome) {
	if (nome == null || nome.trim().isEmpty()) {
	    throw new DatiNonValidiException("Il nome della struttura non può essere vuoto.");
	}
	
	this.nome = nome.trim();
    }
    
    /*  -------------------- GETTER --------------------  */
    
    /**
     * @brief Restituisce la denominazione della struttura.
     *
     * @return La stringa contenente il nome della struttura.
     */
    public String getNome() {
	return nome;
    }  
    
    /*  -------------------- OVERRIDE --------------------  */
    
    /**
     * @brief Confronta questa struttura con un altro oggetto per verificarne l'uguaglianza logica.
     *
     * @details Due strutture sono considerate uguali se appartengono alla medesima classe
     * e possiedono la stessa denominazione (confronto case-insensitive).
     *
     * @param o L'oggetto da confrontare con l'istanza corrente.
     *
     * @return true se gli oggetti sono logicamente equivalenti; false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
	if (this == o) {    // Se è l'oggetto stesso, restituisce true
            return true;
        }
        if (o == null || getClass() != o.getClass()) {  // Se è null o di classe diversa, restituisce false
            return false;
        }
        
        Struttura struttura = (Struttura) o;
        return nome.equalsIgnoreCase(struttura.nome);   // Confronta ignorando le maiuscole
    }
    
    /**
     * @brief Calcola il codice hash associato alla struttura.
     *
     * @details Mantiene il contratto con equals(): calcola il valore di hash basandosi sulla
     * denominazione convertita in minuscolo per garantire la coerenza nelle collezioni hash.
     *
     * @return L'intero rappresentante il codice hash.
     */
    @Override
    public int hashCode() {
	return Objects.hash(nome.toLowerCase(Locale.ROOT));
        // Usiamo Locale.ROOT per garantire una normalizzazione uniforme del nome, indipendente dalle impostazioni regionali della macchina
    }
    
    /**
     * @brief Restituisce la rappresentazione testuale della struttura.
     *
     * @details Invocato dai componenti grafici per visualizzare
     * il nome della struttura nelle maschere dell'interfaccia.
     *
     * @return La denominazione della struttura.
     */
    @Override
    public String toString() {
	return nome;
    }
    
}
