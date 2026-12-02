
package com.github.alessandroaccardo.unihub.model;

import java.util.ArrayList;
import java.util.List;

public abstract class StrutturaContenitore<T extends Struttura> extends Struttura {
    protected final List<T> strutture;

    public StrutturaContenitore(String nome) {
	super(nome);
	
	this.strutture = new ArrayList<>();
    }
    
    public List<T> getStrutture() {
	// DA IMPLEMENTARE
    }
    
    public boolean addStruttura(T struttura) {
	// DA IMPLEMENTARE
    }
    
    public boolean removeStruttura(T struttura) {
	// DA IMPLEMENTARE
    }
}
