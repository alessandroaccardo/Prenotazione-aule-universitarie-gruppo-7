/**
 * @file Edificio.java
 * 
 * @brief Definizione della classe che rappresenta un Edificio appartenente a un Campus.
 *
 * @details Un edificio incapsula una collezione ordinata di piani (List<Piano>)
 * ed espone i metodi per la ricerca e la gestione interna dei piani.
 * 
 * @see com.github.alessandroaccardo.unihub.model.Struttura
 * @see com.github.alessandroaccardo.unihub.model.StrutturaContenitore
 * @see com.github.alessandroaccardo.unihub.model.Campus
 * @see com.github.alessandroaccardo.unihub.model.Piano
 * @see com.github.alessandroaccardo.unihub.model.Aula
 *
 * @author Francesco D'Amora
 */
package com.github.alessandroaccardo.unihub.model;

import java.util.List;
import java.util.Optional;

/**
 * @class Edificio
 * 
 * @brief Classe entità che rappresenta un edificio del campus e il contenitore dei suoi piani.
 *
 * @details Specializza StrutturaContenitore per il tipo Piano, fornendo i metodi specifici di dominio
 * per la consultazione, l'inserimento e la rimozione dei piani.
 */
public class Edificio extends StrutturaContenitore<Piano> {
    
    /*  -------------------- COSTRUTTORI --------------------  */
    
    /**
    * @brief Costruttore che inizializza un nuovo Edificio con la denominazione specificata.
    *
    * @details Invoca il costruttore della superclasse Struttura (tramite StrutturaContenitore)
    * per l'esecuzione dei controlli sulle precondizioni del nome e per la creazione
    * della lista interna dei piani.
    *
    * @param nome La denominazione ufficiale dell'edificio.
    *
    * @throws com.github.alessandroaccardo.unihub.exception.DatiNonValidiException Se la stringa del nome è null o composta unicamente da spazi vuoti.
    */
    public Edificio(String nome) {
        super(nome);
    }

    /*  -------------------- GETTER --------------------  */
    
    /**
    * @brief Restituisce la collezione dei piani afferenti all'edificio.
    *
    * @details Metodo che richiama il metodo ereditato getStrutture().
    *
    * @return La List contenente gli oggetti Piano appartenenti all'edificio.
    */
    public List<Piano> getPiani() {
        return getStrutture();
    }
    
    /**
     * @brief Ricerca un piano all'interno dell'edificio in base al nome (case-insensitive).
     *
     * @details Delega la ricerca al metodo ereditato getStruttura(String) di StrutturaContenitore,
     * normalizzando eventuali spazi ai margini e gestendo in sicurezza valori nulli o vuoti.
     *
     * @param nomePiano La denominazione del piano da ricercare.
     *
     * @return Un Optional contenente il Piano trovato, oppure Optional.empty() se non esiste
     * alcun piano corrispondente o se il parametro è nullo o vuoto.
     */
    public Optional<Piano> getPiano(String nomePiano) {
        return getStruttura(nomePiano); // Delega al metodo generico di StrutturaContenitore
    }

    /*  -------------------- METODI PER LA GESTIONE DEI PIANI --------------------  */
    
    /**
    * @brief Aggiunge un nuovo piano alla collezione dell'edificio.
    *
    * @details Metodo delegato che richiama addStruttura(Piano) ereditato dalla superclasse.
    * L'inserimento è soggetto ai controlli di unicità del nome e alla validazione dell'oggetto.
    *
    * @param piano L'istanza di Piano da associare all'Edificio.
    *
    * @return true se l'aggiunta ha avuto successo; false se il piano è null o è già presente
    * un piano con la medesima denominazione nell'edificio.
    */
    public boolean addPiano(Piano piano) {
        return addStruttura(piano);
    }

    /**
    * @brief Rimuove un piano dalla collezione dell'edificio.
    *
    * @details Metodo che richiama removeStruttura(Piano) ereditato dalla superclasse.
    * L'inserimento è soggetto ai controlli di unicità del nome e alla validazione dell'oggetto.
    *
    * @param piano L'istanza di Piano da disassociare dall'edificio.
    *
    * @return true se il piano era presente ed è stato rimosso con successo; false altrimenti.
    */
    public boolean removePiano(Piano piano) {
        return removeStruttura(piano);
    }
    
}