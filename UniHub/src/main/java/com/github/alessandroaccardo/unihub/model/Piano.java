/**
 * @file Piano.java
 * 
 * @brief Definizione della classe entità Piano per la gerarchia delle strutture dell'ateneo (BF3, ED3).
 *
 * @details Rappresenta un piano all'interno di un edificio universitario. Funge da contenitore finale
 * per le aule didattiche, gestendo la mappa delle aule collegate indicizzate per ID univoco.
 *
 * @see com.github.alessandroaccardo.unihub.model.Struttura
 * @see com.github.alessandroaccardo.unihub.model.Edificio
 * @see com.github.alessandroaccardo.unihub.model.Aula
 *
 * @author Francesca Catena
 */

package com.github.alessandroaccardo.unihub.model;

import com.github.alessandroaccardo.unihub.exception.DatiNonValidiException;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * @class Piano
 * 
 * @brief Classe entità che rappresenta un piano di un edificio e il contenitore delle aule didattiche.
 *
 * @details Estende la classe astratta Struttura e gestisce le relazioni di composizione con l'entità Aula.
 */
public class Piano extends Struttura {
    private final Map<String, Aula> aule;

    /*  -------------------- COSTRUTTORI --------------------  */
    
    /**
     * @brief Costruttore della classe Piano.
     *
     * @param nome Il nome o numero del piano (es. "Primo Piano", "Piano Terra", "Piano -1").
     * 
     * @throws DatiNonValidiException Se il nome è nullo o vuoto (verificato dalla superclasse Struttura).
     */
    public Piano(String nome) {
        super(nome);
        
        this.aule = new HashMap<>();
    }
    
    /*  -------------------- GETTER --------------------  */

    /**
     * @brief Restituisce una vista non modificabile della collezione delle aule afferenti a questo piano.
     *
     * @return Una Collection unmodifiable contenente gli oggetti Aula registrati nel piano.
     */
    public Collection<Aula> getAule() {
        return Collections.unmodifiableCollection(aule.values());
    }

    /**
     * @brief Ricerca un'aula all'interno del piano in base al suo identificativo univoco (case-insensitive).
     *
     * @param id L'identificativo univoco dell'aula da cercare.
     * 
     * @return Optional contenente l'Aula se presente, oppure Optional.empty() se l'ID è nullo, vuoto o non trovato.
     */
    public Optional<Aula> getAulaById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return Optional.empty();
        }
       String chiave = id.trim().toLowerCase(Locale.ROOT); //trasforma tutti i caratteri in minuscolo in modo standard e neutro, evitando comportamenti anomali legati alla lingua del sistema operativo. 
        Aula aulaTrovata = aule.get(chiave);

        if (aulaTrovata == null) {
            return Optional.empty();
        }

        return Optional.of(aulaTrovata);
    }

    /**
     * @brief Verifica se un'aula con l'ID specificato è già presente in questo piano.
     *
     * @param id L'identificativo univoco dell'aula da verificare.
     * 
     * @return true se l'aula è presente nel piano, false altrimenti.
     */
    public boolean hasAula(String id) {
           
        return getAulaById(id).isPresent();
    

    }
    
    /*  -------------------- METODI PER LA GESTIONE DELLE AULE --------------------  */

    /**
     * @brief Aggiunge un'aula al piano garantendo l'unicità dell'ID.
     *
     * @details Se l'aula fornita è nulla o l'ID è già registrato all'interno del piano,
     * l'inserimento viene ignorato restituendo false.
     *
     * @param aula L'oggetto Aula da registrare nel piano.
     * 
     * @return true se l'aula è stata aggiunta con successo, false se l'aula è nulla o già esistente.
     */
    public boolean addAula(Aula aula) {
        if (aula == null) {
            return false;
        }

        String chiave = aula.getId().toLowerCase(Locale.ROOT);
        return aule.putIfAbsent(chiave, aula) == null; //se null la classe è stata inserita
    }

    /**
     * @brief Rimuove un'aula dal piano in base al suo riferimento o ID univoco.
     *
     * @param aula L'oggetto Aula da rimuovere.
     * 
     * @return true se l'aula era presente ed è stata rimossa, false se l'aula era nulla o non trovata.
     */
    public boolean removeAula(Aula aula) {
        if (aula == null) {
            return false;
        }
        String key = aula.getId().toLowerCase(Locale.ROOT);
        return aule.remove(key) != null; // se null non ha trovato l'aula da rimuovere
    }
}
