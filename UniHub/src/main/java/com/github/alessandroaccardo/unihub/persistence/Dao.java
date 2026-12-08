/**
 * @file Dao.java
 * 
 * @brief Interfaccia generica d'accesso ai dati (Data Access Object Pattern) per il sistema UniHub.
 *
 * @details Definisce il contratto astratto per le operazioni CRUD (Create, Read, Update, Delete) di base
 * che ciascuna classe concreta di persistenza (es. DocenteCsvDao, AulaCsvDao) deve garantire verso lo strato dei servizi.
 *
 * @see com.github.alessandroaccardo.unihub.exception.PersistenceException
 * @see com.github.alessandroaccardo.unihub.exception.EntitaNonTrovataException
 * @see com.github.alessandroaccardo.unihub.exception.EntitaGiaEsistenteException
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.persistence;

import com.github.alessandroaccardo.unihub.exception.EntitaGiaEsistenteException;
import com.github.alessandroaccardo.unihub.exception.EntitaNonTrovataException;
import com.github.alessandroaccardo.unihub.exception.PersistenceException;
import java.util.List;
import java.util.Optional;

/**
 * @interface Dao
 * 
 * @tparam T Tipo dell'entità di dominio (es. Docente, Aula, Prenotazione).
 * @tparam K Tipo della chiave primaria/identificativo dell'entità (es. String per email o codice).
 * 
 * @brief Interfaccia generica per la gestione della persistenza delle entità del sistema.
 */
public interface Dao<T, K> {
    
    /*  -------------------- METODI CRUD --------------------  */
    
    /**
    * @brief Memorizza una nuova entità nell'archivio di persistenza.
    *
    * @param entita L'oggetto di dominio da salvare (non null).
    * 
    * @throws PersistenceException Se si verifica un errore durante l'operazione di I/O su file.
    * @throws EntitaGiaEsistenteException Se esiste già un'entità nell'archivio con la medesima chiave primaria.
    */
    void save(T entita) throws PersistenceException, EntitaGiaEsistenteException;
    
    /**
    * @brief Aggiorna lo stato di un'entità già esistente nell'archivio di persistenza.
    *
    * @param entita L'oggetto di dominio aggiornato contenente la chiave primaria (non null).
    * 
    * @throws PersistenceException Se si verifica un errore durante l'operazione di I/O su file.
    * @throws EntitaNonTrovataException Se l'entità da aggiornare non viene trovata nell'archivio.
    */
    void update(T entita) throws PersistenceException, EntitaNonTrovataException;
    
    /**
    * @brief Rimuove un'entità dall'archivio di persistenza tramite il suo identificativo univoco.
    *
    * @param id La chiave primaria dell'entità da eliminare (non null).
    * 
    * @throws PersistenceException Se si verifica un errore durante l'operazione di I/O su file.
    * @throws EntitaNonTrovataException Se la chiave fornita non corrisponde ad alcuna entità in archivio.
    */
    void delete(K id) throws PersistenceException, EntitaNonTrovataException;
    
    /**
    * @brief Ricerca un'entità specifica nell'archivio tramite la sua chiave primaria.
    *
    * @param id La chiave primaria da cercare.
    * 
    * @return Optional contenente l'entità T se trovata, oppure Optional.empty() se inesistente.
    * 
    * @throws PersistenceException Se si verifica un errore durante la lettura dall'archivio.
    */
    Optional<T> findById(K id) throws PersistenceException;
    
    /**
    * @brief Restituisce la lista completa di tutte le entità memorizzate nell'archivio.
    *
    * @return Una Lista contenente tutte le entità di tipo T (vuota se l'archivio è privo di elementi).
    * 
    * @throws PersistenceException Se si verifica un errore durante la lettura del file di archivio.
    */
    List<T> findAll() throws PersistenceException;
}