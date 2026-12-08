/**
 * @file Aula.java
 * 
 * @brief Definizione della classe entità Aula per la gestione degli spazi universitari.
 *
 * @details Rappresenta un'aula universitaria collocata all'interno della gerarchia
 * strutturale dell'Ateneo (Campus, Edificio, Piano) e caratterizzata da un codice
 * identificativo univoco, denominazione, capienza, dotazione strumentale e stato di agibilità.
 *
 * @see com.github.alessandroaccardo.unihub.model.Campus
 * @see com.github.alessandroaccardo.unihub.model.Edificio
 * @see com.github.alessandroaccardo.unihub.model.Piano
 * @see com.github.alessandroaccardo.unihub.model.Strumentazione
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

/**
 * @class Aula
 * 
 * @brief Classe entità che modella un'aula prenotabile all'interno dell'Ateneo.
 *
 * @details Incapsula i riferimenti alla posizione fisica (campus, edificio, piano),
 * i dati identificativi (id univoco immutabile e nome), la capienza massima, l'insieme
 * delle strumentazioni disponibili e lo stato operativo di agibilità.
 */
public class Aula {
    private Campus campus;
    private Edificio edificio;
    private Piano piano;
    private String nome;
    private final String id;
    private int capienza;
    private final Set<Strumentazione> strumentazioni;
    private boolean agibile;
    
    /*  -------------------- COSTRUTTORI --------------------  */
    
    /**
     * @brief Costruttore completo della classe Aula.
     *
     * @details Inizializza una nuova istanza di Aula validando tutte le precondizioni
     * sui riferimenti strutturali, sulle stringhe identificative e sulla capienza.
     * Copia eventuali strumentazioni fornite in un EnumSet interno.
     *
     * @param campus Il campus di appartenenza dell'aula.
     * @param edificio L'edificio in cui si trova l'aula.
     * @param piano Il piano dell'edificio in cui è situata l'aula.
     * @param nome La denominazione dell'aula.
     * @param id Il codice identificativo univoco dell'aula.
     * @param capienza Il numero massimo di posti dell'aula (deve essere > 0).
     * @param strumentazioni L'insieme iniziale delle strumentazioni presenti (può essere null o vuoto).
     * @param agibile True se l'aula è agibile, false altrimenti.
     *
     * @throws DatiNonValidiException Se campus, edificio, piano, nome o id sono nulli o vuoti.
     * @throws CapienzaNonValidaException Se la capienza è minore o uguale a zero.
     */
    public Aula(Campus campus, Edificio edificio, Piano piano, String nome, String id, int capienza, Set<Strumentazione> strumentazioni, boolean agibile) {
        if (campus == null) {
            throw new DatiNonValidiException("Il campus non può essere nullo.");
        }
        if (edificio == null) {
            throw new DatiNonValidiException("L'edificio non può essere nullo.");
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
        this.strumentazioni = EnumSet.noneOf(Strumentazione.class);
        if (strumentazioni != null && !strumentazioni.isEmpty()) {
            this.strumentazioni.addAll(strumentazioni);
        }
        this.agibile = agibile;
    }
    
    /**
     * @brief Costruttore semplificato della classe Aula.
     *
     * @details Richiama il costruttore completo impostando di default
     * l'insieme delle strumentazioni a vuoto (null) e lo stato di agibilità a true.
     *
     * @param campus Il campus di appartenenza dell'aula.
     * @param edificio L'edificio in cui si trova l'aula.
     * @param piano Il piano dell'edificio in cui è situata l'aula.
     * @param nome La denominazione dell'aula.
     * @param id Il codice identificativo univoco dell'aula.
     * @param capienza Il numero massimo di posti dell'aula (deve essere > 0).
     *
     * @throws DatiNonValidiException Se uno dei parametri obbligatori è nullo o vuoto.
     * @throws CapienzaNonValidaException Se la capienza è minore o uguale a zero.
     */
    public Aula(Campus campus, Edificio edificio, Piano piano, String nome, String id, int capienza) {
        this(campus, edificio, piano, nome, id, capienza, null, true);
    }

    /*  -------------------- GETTER --------------------  */

    /**
     * @brief Restituisce il campus in cui si trova l'aula.
     * @return L'oggetto Campus associato all'aula.
     */
    public Campus getCampus() {
        return campus;
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula.
     * @return L'oggetto Edificio associato all'aula.
     */
    public Edificio getEdificio() {
        return edificio;
    }

    /**
     * @brief Restituisce il piano in cui è situata l'aula.
     * @return L'oggetto Piano associato all'aula.
     */
    public Piano getPiano() {
        return piano;
    }
    
    /**
     * @brief Restituisce la denominazione dell'aula.
     * @return Una stringa contenente il nome dell'aula.
     */
    public String getNome() {
        return nome;
    }
    
    /**
     * @brief Restituisce il codice identificativo univoco dell'aula.
     * @return Una stringa rappresentante l'ID dell'aula.
     */
    public String getId() {
        return id;
    }

    /**
     * @brief Restituisce la capienza massima dell'aula.
     * @return Il numero intero di posti disponibili.
     */
    public int getCapienza() {
        return capienza;
    }

    /**
     * @brief Restituisce l'insieme delle strumentazioni presenti nell'aula.
     *
     * @details Restituisce una vista non modificabile (unmodifiableSet) della collezione
     * interna per preservare l'incapsulamento ed evitare modifiche esterne non controllate.
     *
     * @return Un Set non modificabile di oggetti Strumentazione.
     */
    public Set<Strumentazione> getStrumentazioni() {
        return Collections.unmodifiableSet(strumentazioni);
    }

    /**
     * @brief Indica se l'aula è attualmente agibile.
     * @return True se l'aula è agibile, false altrimenti.
     */
    public boolean isAgibile() {
        return agibile;
    }

    /*  -------------------- SETTER --------------------  */

    /**
     * @brief Imposta o aggiorna il campus di appartenenza dell'aula.
     *
     * @param campus Il nuovo oggetto Campus da associare.
     * @throws DatiNonValidiException Se il parametro campus è null.
     */
    public void setCampus(Campus campus) {
        if (campus == null) {
            throw new DatiNonValidiException("Il campus non può essere nullo.");
        }
        
        this.campus = campus;
    }

    /**
     * @brief Imposta o aggiorna l'edificio di appartenenza dell'aula.
     *
     * @param edificio Il nuovo oggetto Edificio da associare.
     * @throws DatiNonValidiException Se il parametro edificio è null.
     */
    public void setEdificio(Edificio edificio) {
        if (edificio == null) {
            throw new DatiNonValidiException("L'edificio non può essere nullo.");
        }
        
        this.edificio = edificio;
    }

    /**
     * @brief Imposta o aggiorna il piano in cui è collocata l'aula.
     *
     * @param piano Il nuovo oggetto Piano da associare.
     * 
     * @throws DatiNonValidiException Se il parametro piano è null.
     */
    public void setPiano(Piano piano) {
        if (piano == null) {
            throw new DatiNonValidiException("Il piano non può essere nullo.");
        }
        
        this.piano = piano;
    } 
    
    /**
     * @brief Imposta o aggiorna la denominazione dell'aula.
     *
     * @param nome Il nuovo nome da assegnare all'aula (viene normalizzato tramite trim).
     * 
     * @throws DatiNonValidiException Se il nome è null o composto da soli spazi vuoti.
     */
    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new DatiNonValidiException("Il nome dell'aula non può essere vuoto."); 
        }
        
        this.nome = nome.trim();
    }

    /**
     * @brief Imposta o aggiorna la capienza massima dell'aula.
     *
     * @param capienza Il nuovo valore della capienza (deve essere > 0).
     * 
     * @throws CapienzaNonValidaException Se la capienza è minore o uguale a zero.
     */
    public void setCapienza(int capienza) {
        if (capienza <= 0) {
            throw new CapienzaNonValidaException("Capienza non valida");
        }
        
        this.capienza = capienza;
    }

    /**
     * @brief Sostituisce l'intera dotazione strumentale dell'aula.
     *
     * @details Svuota la collezione interna corrente e, se il set passato non è nullo né vuoto,
     * vi aggiunge tutti gli elementi forniti.
     *
     * @param strumentazioni Il nuovo insieme di strumentazioni da assegnare all'aula.
     */
    public void setStrumentazioni(Set<Strumentazione> strumentazioni) {
        this.strumentazioni.clear();
        
        if (strumentazioni != null && !strumentazioni.isEmpty()) {
            this.strumentazioni.addAll(strumentazioni);
        }
    }

    /**
     * @brief Aggiorna lo stato di agibilità dell'aula.
     *
     * @param agibile True per impostare l'aula come agibile, false per renderla non agibile.
     */
    public void setAgibile(boolean agibile) {
        this.agibile = agibile;
    }
    
    /*  -------------------- METODI PER LA GESTIONE DELLA STRUMENTAZIONE --------------------  */
    
    /**
     * @brief Aggiunge una singola strumentazione alla dotazione dell'aula.
     *
     * @details Se il parametro passato è null, l'operazione viene ignorata senza errori.
     *
     * @param strumentazione La strumentazione da aggiungere all'aula.
     */
    public void addStrumentazione(Strumentazione strumentazione) {
        if (strumentazione != null) {
            this.strumentazioni.add(strumentazione);
        }
    }

    /**
     * @brief Rimuove una singola strumentazione dalla dotazione dell'aula.
     *
     * @details Se il parametro passato è null o non presente, l'operazione viene ignorata.
     *
     * @param strumentazione La strumentazione da rimuovere dall'aula.
     */
    public void removeStrumentazione(Strumentazione strumentazione) {
        if (strumentazione != null) {
            this.strumentazioni.remove(strumentazione);
        }
    }

    /**
     * @brief Verifica se l'aula dispone di una specifica strumentazione.
     *
     * @param strumentazione La strumentazione di cui verificare la presenza.
     * 
     * @return True se la strumentazione non è null ed è presente nell'aula, false altrimenti.
     */
    public boolean hasStrumentazione(Strumentazione strumentazione) {
        return strumentazione != null && this.strumentazioni.contains(strumentazione);
    }

    /*  -------------------- OVERRIDE --------------------  */
    
    /**
     * @brief Confronta questa aula con un altro oggetto per verificarne l'uguaglianza.
     *
     * @details Due oggetti Aula sono considerati uguali se appartengono alla stessa classe
     * e possiedono lo stesso codice identificativo (confronto case-insensitive).
     *
     * @param o L'oggetto da confrontare con l'istanza corrente.
     * 
     * @return True se i due oggetti rappresentano la stessa aula, false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Aula aula = (Aula) o;
        return id.equalsIgnoreCase(aula.id);
    }

    /**
     * @brief Calcola il codice hash dell'aula.
     *
     * @details Il calcolo si basa sull'identificativo univoco convertito in minuscolo
     * per garantire la coerenza con il contratto del metodo equals.
     *
     * @return Il valore intero del codice hash.
     */
    @Override
    public int hashCode() {
        return Objects.hash(id.toLowerCase());
    }

    /**
     * @brief Restituisce una rappresentazione testuale dell'aula.
     * 
     * @return Una stringa descrittiva dell'oggetto Aula.
     */
    @Override
    public String toString() {
        return nome + " (" + id + ")";
    }
    
}