/**
 * @file Campus.java
 * 
 * @brief Definizione della classe concreta Campus per la gestione del livello primario dell'ateneo.
 *
 * @details Rappresenta la radice della gerarchia delle strutture dell'ateneo (Campus -> Edificio -> Piano -> Aula).
 * Eredita da StrutturaContenitore fissando il parametro generico T alla classe Edificio, garantendo la
 * sicurezza rispetto ai tipi a tempo di compilazione ed esponendo metodi con nomenclatura specifica di dominio.
 *
 * @see com.github.alessandroaccardo.unihub.model.StrutturaContenitore
 * @see com.github.alessandroaccardo.unihub.model.Edificio
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.model;

import java.util.List;
import java.util.Optional;

/**
 * @class Campus
 * 
 * @brief Classe entità che rappresenta un campus dell'ateneo e il contenitore dei suoi edifici.
 *
 * @details Specializza StrutturaContenitore per il tipo Edificio, fornendo i metodi specifici di dominio
 * per la consultazione, l'inserimento e la rimozione degli edifici.
 */
public class Campus extends StrutturaContenitore<Edificio> {
    
    /*  -------------------- COSTRUTTORI --------------------  */
    
    /**
     * @brief Costruttore che inizializza un nuovo Campus con la denominazione specificata.
     *
     * @details Invoca il costruttore della superclasse Struttura (tramite StrutturaContenitore)
     * per l'esecuzione dei controlli sulle precondizioni del nome e per la creazione
     * della lista interna degli edifici.
     *
     * @param nome La denominazione ufficiale del campus.
     *
     * @throws DatiNonValidiException Se la stringa del nome è null o composta unicamente da spazi vuoti.
     *
     */
    public Campus(String nome) {
	super(nome);
    }
    
    /*  -------------------- GETTER --------------------  */
    
    /**
     * @brief Restituisce la collezione degli edifici afferenti al campus.
     *
     * @details Metodo che richiama il metodo ereditato getStrutture(), esponendo
     * una vista non modificabile della lista interna per preservare l'incapsulamento.
     *
     * @return La List contenente gli oggetti Edificio appartenenti al campus.
     */
    public List<Edificio> getEdifici() {
	return getStrutture();
    }
    
    /**
     * @brief Ricerca un edificio all'interno del campus in base al nome (case-insensitive).
     * 
     * @details Delega la ricerca al metodo ereditato getStruttura(String) di StrutturaContenitore,
     * normalizzando eventuali spazi ai margini e gestendo in sicurezza valori nulli o vuoti.
     * 
     * @param nomeEdificio La denominazione dell'edificio da ricercare.
     * 
     * @return Un Optional contenente l'Edificio trovato, oppure Optional.empty() se
     * non esiste alcun edificio corrispondente o se il parametro è nullo o vuoto.
     */
    public Optional<Edificio> getEdificio(String nomeEdificio) {
        return getStruttura(nomeEdificio); // Delega al metodo generico di StrutturaContenitore
    }
    
    /*  -------------------- METODI PER LA GESTIONE DEGLI EDIFICI --------------------  */
    
    /**
     * @brief Aggiunge un nuovo edificio alla collezione del campus.
     *
     * @details Metodo delegato che richiama addStruttura(Edificio) ereditato dalla superclasse.
     * L'inserimento è soggetto ai controlli di unicità del nome e alla validazione dell'oggetto.
     *
     * @param edificio L'istanza di Edificio da associare al campus.
     *
     * @return true se l'aggiunta ha avuto successo; false se l'edificio è null o è già presente
     * un edificio con la medesima denominazione nel campus.
     */
    public boolean addEdificio(Edificio edificio) {
	return addStruttura(edificio);
    }
    
    /**
     * @brief Rimuove un edificio dalla collezione del campus.
     *
     * @details Metodo che richiama removeStruttura(Edificio) ereditato dalla superclasse.
     * L'inserimento è soggetto ai controlli di unicità del nome e alla validazione dell'oggetto.
     *
     * @param edificio L'istanza di Edificio da disassociare dal campus.
     *
     * @return true se l'edificio era presente ed è stato rimosso con successo; false altrimenti.
     */
    public boolean removeEdificio(Edificio edificio) {
	return removeStruttura(edificio);
    }
    
}
