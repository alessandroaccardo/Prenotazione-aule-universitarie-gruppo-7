/**
 * @file Aula.java
 * @brief
 * 
 * @author 
 */
package com.github.alessandroaccardo.unihub.model;

import java.io.Serializable;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

public class Aula implements Serializable {
    private final String id; //id univoco aula settato su final perchè non deve cambiare
    private String nome;
    private Campus campus;
    private Edificio edificio;
    private Piano piano;
    private int capienza;
    private final Set<Strumentazione> strumentazioni; //final giustamente riferito a set, così possiamo svuotare le checkbox senza sostituire la collezione
    private boolean agibile;
    
    // Costruttore
    
    public Aula(
            String id,
            String nome,
            Campus campus,
            Edificio edificio,
            Piano piano,
            int capienza,
            Set<Strumentazione> strumentazioni,
            boolean agibile
    ) {
	//questo if controlla che id non sia null o vuoto e lo salva pulito in trim()
        if (id == null || id.trim().isEmpty()) { 
            throw new IllegalArgumentException("Il codice identificativo dell'aula non può essere vuoto.");
        }
        this.id = id.trim();
        setNome(nome);
        setCampus(campus);
        setEdificio(edificio);
        setPiano(piano);
        setCapienza(capienza);
        this.strumentazioni = EnumSet.noneOf(Strumentazione.class); // Inizializza l'EnumSet vuoto per Strumentazione
        if (strumentazioni != null) {
            this.strumentazioni.addAll(strumentazioni);
        } // Questo if copia le strumentazioni passate nel costruttore
        this.agibile = agibile; //per impostare lo stato iniziale di agibilità
    }
    
    // Getter

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public Campus getCampus() {
        return campus;
    }

    public Edificio getEdificio() {
        return edificio;
    }

    public Piano getPiano() {
        return piano;
    }

    public int getCapienza() {
        return capienza;
    }

    public Set<Strumentazione> getStrumentazioni() {
        return Collections.unmodifiableSet(strumentazioni); // Restituisce le strumentazioni tramite questo comando così che non possano essere modificate direttamente
    }

    public boolean isAgibile() {
        return agibile;
    }

    // Setter

    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) { // Controlla se il nome è vuoto o null prima di poterlo salvare con trim
            throw new IllegalArgumentException("Il nome dell'aula non può essere vuoto."); 
        } 
        this.nome = nome.trim();
    }

    public void setCampus(Campus campus) { // Controlla se e null
        if (campus == null) {
            throw new IllegalArgumentException("Il campus non può essere nullo.");
        }
        this.campus = campus;
    }

    public void setEdificio(Edificio edificio) { //Controlla se è null
        if (edificio == null) {
            throw new IllegalArgumentException("L'edificio non può essere nullo.");
        }
        this.edificio = edificio;
    }

    public void setPiano(Piano piano) { // Controlla se è null
        if (piano == null) {
            throw new IllegalArgumentException("Il piano non può essere nullo.");
        }
        this.piano = piano;
    }

    public void setCapienza(int capienza) {
        if (capienza <= 0) { // Controlla se la capienza è minore o uguale a 0
            throw new IllegalArgumentException("Capienza non valida");
        }
        this.capienza = capienza;
    }

    public void setStrumentazioni(Set<Strumentazione> strumentazioni) {
        this.strumentazioni.clear();
        if (strumentazioni != null) {
            this.strumentazioni.addAll(strumentazioni);
        }
    }

    public void setAgibile(boolean agibile) {
        this.agibile = agibile;
    }

    @Override
    // Per controllare due oggetti aula, se sono lo stesso riferimento dà true. Se o è null o di un'altra classe da false altrimenti confronta gli id
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Aula aula = (Aula) o;
        return id.equalsIgnoreCase(aula.id); //si ignorano minuscole e maiuscole
    }

    @Override
    // Genera l'hash a partire da id.toLowerCase()
    public int hashCode() {
        return Objects.hash(id.toLowerCase());
    }

    @Override
    public String toString() {
        return nome + " (" + id + ")";
    }
}