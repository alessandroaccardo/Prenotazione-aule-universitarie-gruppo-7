
package com.github.alessandroaccardo.unihub.model;

import java.util.List;

/**
 *
 * @author alessandro
 */
public class Campus extends StrutturaContenitore<Edificio> {
    public Campus(String nome) {
	super(nome);
    }
    
    public List<Edificio> getEdifici() {
	return getStrutture();
    }
    
    public boolean addEdificio(Edificio edificio) {
	return addStruttura(edificio);
    }
    
    public boolean removeEdificio(Edificio edificio) {
	return removeStruttura(edificio);
    }
}
