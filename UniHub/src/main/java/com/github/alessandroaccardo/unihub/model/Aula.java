/**
 * @file Aula.java
 * @brief
 * 
 * @author Francesco D'Amora
 */
package com.github.alessandroaccardo.unihub.model;

import com.github.alessandroaccardo.unihub.exception.CapienzaNonValidaException;
import com.github.alessandroaccardo.unihub.exception.DatiNonValidiException;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

public class Aula {
    private Campus campus;
    private Edificio edificio;
    private Piano piano;
    private String nome;
    private final String id; //id univoco aula settato su final perchè non deve cambiare
    private int capienza;
    private final Set<Strumentazione> strumentazioni; //final giustamente riferito a set, così possiamo svuotare le checkbox senza sostituire la collezione
    private boolean agibile;
    
    public Aula(Campus campus, Edificio edificio, Piano piano, String nome, String id, int capienza, Set<Strumentazione> strumentazioni, boolean agibile) {
        if (campus == null) {
            throw new DatiNonValidiException("Il campus non può essere nullo.");
        }
        if (edificio == null) {
            throw new DatiNonValidiException("L'edficio non può essere nullo.");
        }
        if (piano == null) {
            throw new DatiNonValidiException("Il piano non può essere nullo.");
        }
        if (nome == null || nome.trim().isEmpty()) {
            throw new DatiNonValidiException("Il nome dell'aula non può essere nullo o vuoto.");
        }
        if (id == null || id.trim().isEmpty()) {
            throw new DatiNonValidiException("Il codice univoco dell'aula non può essere nullo o vuoto.");
        }
        if (capienza <= 0) {
            throw new CapienzaNonValidaException("Capienza non valida: il valore deve essere un numero intero strettamente maggiore di 0.");
        }
        
        this.campus = campus;
        this.edificio = edificio;
        this.piano = piano;
        this.nome = nome.trim();
        this.id = id.trim();
        this.capienza = capienza;
        this.strumentazioni = EnumSet.noneOf(Strumentazione.class); // Inizializza l'EnumSet vuoto per Strumentazione
        if (strumentazioni != null && !strumentazioni.isEmpty()) {
            this.strumentazioni.addAll(strumentazioni);
        }
        this.agibile = agibile;
    }
    
    public Aula(Campus campus, Edificio edificio, Piano piano, String nome, String id, int capienza) {
        this(campus, edificio, piano, nome, id, capienza, null, true);
    }
    
    // GETTER

    public Campus getCampus() {
        return campus;
    }

    public Edificio getEdificio() {
        return edificio;
    }

    public Piano getPiano() {
        return piano;
    }
    
    public String getNome() {
        return nome;
    }
    
    public String getId() {
        return id;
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

    // SETTER

    public void setCampus(Campus campus) { // Controlla se e null
        if (campus == null) {
            throw new DatiNonValidiException("Il campus non può essere nullo.");
        }
        
        this.campus = campus;
    }

    public void setEdificio(Edificio edificio) { // Controlla se è null
        if (edificio == null) {
            throw new DatiNonValidiException("L'edificio non può essere nullo.");
        }
        
        this.edificio = edificio;
    }

    public void setPiano(Piano piano) { // Controlla se è null
        if (piano == null) {
            throw new DatiNonValidiException("Il piano non può essere nullo.");
        }
        
        this.piano = piano;
    } 
    
    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) { // Controlla se il nome è vuoto o null prima di poterlo salvare con trim
            throw new DatiNonValidiException("Il nome dell'aula non può essere vuoto."); 
        }
        
        this.nome = nome.trim();
    }

    public void setCapienza(int capienza) {
        if (capienza <= 0) { // Controlla se la capienza è minore o uguale a 0
            throw new CapienzaNonValidaException("Capienza non valida");
        }
        
        this.capienza = capienza;
    }

    public void setStrumentazioni(Set<Strumentazione> strumentazioni) {
        this.strumentazioni.clear();
        
        if (strumentazioni != null && !strumentazioni.isEmpty()) {
            this.strumentazioni.addAll(strumentazioni);
        }
    }

    public void setAgibile(boolean agibile) {
        this.agibile = agibile;
    }
    
    // METODI PER LA GESTIONE DELLE STRUMENTAZIONI
    
    public void addStrumentazione(Strumentazione strumentazione) {
        if (strumentazione != null) {
            this.strumentazioni.add(strumentazione);
        }
    }

    public void removeStrumentazione(Strumentazione strumentazione) {
        if (strumentazione != null) {
            this.strumentazioni.remove(strumentazione);
        }
    }

    public boolean hasStrumentazione(Strumentazione strumentazione) {
        return strumentazione != null && this.strumentazioni.contains(strumentazione);
    }

    // OVERRIDE
    
    @Override   // Per controllare due oggetti aula, se sono lo stesso riferimento dà true. Se o è null o di un'altra classe da false altrimenti confronta gli id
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

    @Override   // Genera l'hash a partire da id.toLowerCase()
    public int hashCode() {
        return Objects.hash(id.toLowerCase());
    }

    @Override
    public String toString() {
        // DA IMPLEMENTARE
    }
    
}
