/**
 * @file Piano.java
 * 
 * @brief Definizione della classe entità Piano per la gerarchia delle strutture dell'ateneo.
 * 
 * @see com.github.alessandroaccardo.unihub.model.Struttura
 * @see com.github.alessandroaccardo.unihub.model.Edificio
 * @see com.github.alessandroaccardo.unihub.model.Aula
 * 
 * @author Francesca Catena
 */
package com.github.alessandroaccardo.unihub.model;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class Piano extends Struttura {
    private final Map<String, Aula> aule;

    public Piano(String nome) {
        super(nome);
        
        this.aule = new HashMap<>();
    }
    
    // GETTER
    
    public Collection<Aula> getAule() {
        return Collections.unmodifiableCollection(aule.values());
    }
    
    public Optional<Aula> getAulaById(String id) {
	// DA IMPLEMENTARE
    }

    public boolean addAula(Aula aula) {
        // DA  IMPLEMENTARE
    }
    
    public boolean removeAula(Aula aula) {
        // DA IMPLEMENTARE
    }
    
    public boolean hasAula(String id) {
        // DA IMPLEMENTARE
    }
    
}
