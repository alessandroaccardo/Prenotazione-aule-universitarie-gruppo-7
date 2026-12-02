/**
 * @file Piano.java
 * @brief Definizione della classe entità Piano per la gerarchia delle strutture dell'ateneo.
 * 
 * Rappresenta il terzo livello della gerarchia strutturale dell'ateneo
 * (Campus -> Edificio -> Piano) e aggrega le aule collocate su di esso tramite
 * una collezione hash (Set<Aula>) che ne garantisce l'unicità per codice ID.
 * 
 * @see com.github.alessandroaccardo.unihub.model.Struttura
 * @see com.github.alessandroaccardo.unihub.model.Edificio
 * @see com.github.alessandroaccardo.unihub.model.Aula
 * 
 * @author Francesca Catena
 */
package com.github.alessandroaccardo.unihub.model;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * @class Piano
 * @brief Entità concreta che rappresenta un piano all'interno di un edificio universitario.
 * 
 * @details Estende Struttura per la gestione immutabile della denominazione e mantiene
 * un insieme hash (HashSet) delle aule situate al proprio interno, supportando le operazioni
 * di consultazione, inserimento, rimozione e cancellazione a cascata (requisito FI3.11).
 */
public class Piano extends Struttura {
    
    private final Set<Aula> aule;

    /**
     * @brief Costruttore che inizializza un nuovo Piano con la denominazione specificata.
     * 
     * @details Delega alla superclasse Struttura la validazione difensiva del nome
     * e inizializza l'insieme hash vuoto delle aule appartenenti al piano.
     * 
     * @param[in] nome La denominazione del piano (es. "Piano Terra", "Primo Piano", "Piano -1").
     * 
     * @throws IllegalArgumentException Se il nome fornito è null o composto unicamente da spazi vuoti.
     */
    public Piano(String nome) {
        super(nome);
        this.aule = new HashSet<>();
    }

    /**
     * @brief Restituisce l'insieme non modificabile delle aule presenti su questo piano.
     * 
     * @details Protegge l'incapsulamento restituendo una vista unmodifiableSet per evitare
     * modifiche esterne che bypassino i controlli di validazione.
     * 
     * @return Un Set non modificabile di oggetti Aula.
     */
    public Set<Aula> getAule() {
        return Collections.unmodifiableSet(aule);
    }

    /**
     * @brief Aggiunge un'aula all'insieme delle aule di questo piano.
     * 
     * @details Sfrutta l'HashSet e il contratto equals()/hashCode() di Aula (basato sull'ID)
     * per impedire duplicati all'interno dello stesso piano.
     * 
     * @param[in] aula L'oggetto Aula da aggiungere al piano (non null).
     * @return true se l'aula è stata aggiunta con successo; false se era già presente.
     * @throws IllegalArgumentException Se aula è null.
     */
    public boolean addAula(Aula aula) {
        if (aula == null) {
            throw new IllegalArgumentException("Impossibile aggiungere un'aula null al piano.");
        }
        return aule.add(aula);
    }

    /**
     * @brief Rimuove un'aula dall'insieme delle aule di questo piano.
     * 
     * @param[in] aula L'oggetto Aula da rimuovere.
     * @return true se l'aula era presente ed è stata rimossa; false altrimenti.
     */
    public boolean removeAula(Aula aula) {
        if (aula == null) {
            return false;
        }
        return aule.remove(aula);
    }
}


    

