/**
 * @file StrutturaContenitore.java
 * 
 * @brief Definizione della classe astratta generica per la gestione delle strutture contenitore nell'ateneo.
 *
 * @details Estende la superclasse Struttura introducendo la gestione di una collezione dinamica di elementi figli di tipo T.
 * Sfrutta i Generics vincolati per garantire la sicurezza dei tipi a tempo di compilazione, fattorizzando la logica
 * di composizione (aggiunta, rimozione e consultazione degli elementi figli) comune a Campus ed Edificio.
 *
 * @see com.github.alessandroaccardo.unihub.model.Struttura
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * @class StrutturaContenitore
 * 
 * @brief Astrazione generica per i nodi contenitori intermedi della gerarchia delle strutture.
 *
 * @details Classe astratta che gestisce una lista di strutture figlie di tipo T,
 * garantendo il riuso del codice e la sicurezza dei tipi per le classi concrete
 * derivate, quali Campus ed Edificio.
 *
 * @param <T> Il tipo concreto della struttura figlia contenuta (deve estendere Struttura).
 */
public abstract class StrutturaContenitore<T extends Struttura> extends Struttura {
    private final List<T> strutture;

    /*  -------------------- COSTRUTTORI --------------------  */
    
    /**
     * @brief Costruttore che inizializza una nuova struttura contenitore con la denominazione specificata.
     *
     * @details Invoca il costruttore della superclasse Struttura per la validazione e l'impostazione
     * del nome immutabile e alloca una nuova ArrayList vuota per la gestione degli elementi figli.
     *
     * @param nome La denominazione ufficiale della struttura contenitore (non null, non vuota).
     *
     * @throws DatiNonValidiException Se la stringa del nome è null o composta unicamente da spazi vuoti.
     */
    public StrutturaContenitore(String nome) {
	super(nome);
	
	this.strutture = new ArrayList<>();
    }
    
    /*  -------------------- GETTER --------------------  */
    
    /**
     * @brief Restituisce la collezione delle strutture figlie contenute.
     *
     * @details Fornisce l'accesso alla lista degli elementi di tipo T afferenti a questo contenitore.
     *
     * @return La List contenente le strutture figlie associate.
     */
    public List<T> getStrutture() {
	return Collections.unmodifiableList(strutture);
        /* Restituisce una lista di strutture (Edifici o Piani) non modificabile dall'esterno.
           L'unico modo per modificarla è richiamare i metodi addStruttura e removeStruttura*/

    }
    
    /**
     * @brief Ricerca una sotto-struttura per denominazione (case-insensitive).
     *
     * @param nomeStruttura Il nome della sotto-struttura da cercare.
     * 
     * @return Optional contenente l'oggetto trovato, o Optional.empty() se assente o parametro non valido.
     */
    public Optional<T> getStruttura(String nomeStruttura) {
        if(nomeStruttura == null || nomeStruttura.trim().isEmpty()) {   // Se il nome della struttura è null o vuoto, restituisce Optional.empty
            return Optional.empty();
        }
        
        String struttura = nomeStruttura.trim();   // Elimina gli spazi ai lati del nome
        return strutture.stream().filter(s -> s.getNome().equalsIgnoreCase(struttura)).findFirst();
        /*
            stream() fa passare uno per volta gli elementi della lista nella pipeline di operazioni
            filter() accetta una condizione booleana
            s rappresenta ogni elemento di tipo T della lista mentre scorrono nello stream
            -> è l'operatore lambda, che permette di scrivere in modo compatto un blocco di funzione
            s.getNome().equalsIgnoreCase(struttura)) restituisce true se il nome di s è uguale a struttura (in maiuscolo):
                                                     se true, continua l'operazione, altrimenti s viene scartato
            findFirst() si ferma appena trova il primo elemento che supera filter(), restituendolo in Optional.of(s),
                        altrimenti, se nessun elemento della lista corrisponde, restituisce Optional.empty()
        */
    }
    
    /*  -------------------- METODI PER LA GESTIONE DELLE STRUTTURE --------------------  */
    
    /**
     * @brief Aggiunge una nuova struttura figlia al contenitore.
     *
     * @details Inserisce l'elemento di tipo T specificato nella collezione interna,
     * previa verifica delle precondizioni e dei vincoli di unicità tra elementi fratelli.
     *
     * @param struttura L'oggetto di tipo T da inserire nel contenitore.
     *
     * @return true se l'inserimento ha avuto successo; false altrimenti.
     */
    public boolean addStruttura(T struttura) {
	if(struttura == null || strutture.contains(struttura)) {    // Verifica se la struttura è null o già presente
            return false;
        }
        
        return strutture.add(struttura);
    }
    
    /**
     * @brief Rimuove una struttura figlia dal contenitore.
     *
     * @details Elimina l'elemento di tipo T specificato dalla collezione interna.
     *
     * @param struttura L'oggetto di tipo T da disassociare dal contenitore.
     *
     * @return true se la struttura era presente ed è stata rimossa con successo; false altrimenti.
     */
    public boolean removeStruttura(T struttura) {
	if(struttura == null) { // Verifica se la struttura è null
            return false;
        }
        
        return strutture.remove(struttura);
    }
    
}
