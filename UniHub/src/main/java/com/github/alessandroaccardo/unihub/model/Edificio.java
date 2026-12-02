/**
 * @file Edificio.java
 * @brief
 * 
 * @author 
 */
package com.github.alessandroaccardo.unihub.model;

import java.util.List;

public class Edificio extends StrutturaContenitore<Piano> {
    public Edificio(String nome) {
        super(nome);
    }

    public List<Piano> getPiani() {
        return getStrutture();
    }

    public boolean addPiano(Piano piano) {
        return addStruttura(piano);
    }

    public boolean removePiano(Piano piano) {
        return removeStruttura(piano);
    }
}
