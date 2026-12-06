/**
 * @file DocenteCsvDao.java
 * @brief Implementazione del DAO per la persistenza su file CSV dell'anagrafica dei docenti.
 *
 * @details Realizza l'interfaccia generica Dao<Docente, String> per il salvataggio e la lettura
 * dei docenti su file locale in formato CSV.
 *
 * @see com.github.alessandroaccardo.unihub.persistence.Dao
 * @see com.github.alessandroaccardo.unihub.model.Docente
 * @see com.github.alessandroaccardo.unihub.exception.PersistenceException
 * 
 * @author Francesco D'Amora
 */
package com.github.alessandroaccardo.unihub.persistence;

import com.github.alessandroaccardo.unihub.exception.DatiNonValidiException;
import com.github.alessandroaccardo.unihub.exception.EntitaGiaEsistenteException;
import com.github.alessandroaccardo.unihub.exception.EntitaNonTrovataException;
import com.github.alessandroaccardo.unihub.exception.PersistenceException;
import com.github.alessandroaccardo.unihub.model.Docente;
import java.util.List;
import java.util.Optional;

/**
 * @class DocenteCsvDao
 * @brief Componente di persistenza su file CSV per l'anagrafica dei docenti dipartimentali.
 */
public class DocenteCsvDao implements Dao<Docente, String> {
    private static final String DEFAULT_PATH = "docenti.csv";
    private final String filePath;
    
    /**
     * @brief Costruttore di default legato al file predefinito "docenti.csv".
     */
    public DocenteCsvDao() {
        this(DEFAULT_PATH);
    }

    /**
     * @brief Costruttore che accetta un percorso personalizzato del file CSV (utilizzato anche nei test JUnit).
     *
     * @param[in] percorsoFile Il percorso relativo o assoluto del file CSV dei docenti.
     * @throws DatiNonValidiException Se il percorso fornito è nullo o vuoto.
     */
    public DocenteCsvDao(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new DatiNonValidiException("Il percorso del file docenti.csv non può essere nullo o vuoto.");
        }
        
        this.filePath = filePath.trim();
        
        createCsv(); // Assicura l'esistenza del file al primo avvio del sistema
    }

    /**
     * @brief Memorizza un nuovo docente nell'archivio CSV previa verifica di unicità dell'e-mail.
     *
     * @param[in] docente L'oggetto Docente da salvare (non null).
     * 
     * @throws PersistenceException In caso di errori I/O durante la scrittura su disco.
     * @throws EntitaGiaEsistenteException Se l'e-mail del docente risulta già registrata.
     */
    @Override
    public void save(Docente docente) throws PersistenceException, EntitaGiaEsistenteException {
        // DA IMPLEMENTARE
    }

    /**
     * @brief Aggiorna le informazioni anagrafiche di un docente esistente mantenendo l'e-mail inalterata.
     *
     * @param[in] docente L'oggetto Docente aggiornato (non null).
     * 
     * @throws PersistenceException In caso di errore I/O durante il salvataggio.
     * @throws EntitaNonTrovataException Se l'e-mail del docente non risulta presente nell'archivio.
     */
    @Override
    public void update(Docente docente) throws PersistenceException, EntitaNonTrovataException {
        // DA IMPLEMENTARE
    }

    /**
     * @brief Rimuove un docente dall'archivio CSV tramite la sua e-mail.
     *
     * @param[in] email L'e-mail del docente da eliminare.
     * 
     * @throws PersistenceException In caso di errori durante la riscrittura del file CSV.
     * @throws EntitaNonTrovataException Se l'e-mail non corrisponde ad alcun docente in archivio.
     */
    @Override
    public void delete(String email) throws PersistenceException, EntitaNonTrovataException {
        // DA IMPLEMENTARE
    }

    /**
     * @brief Cerca un docente specifico nell'archivio CSV tramite la sua e-mail istituzionale.
     *
     * @param[in] email L'e-mail del docente da cercare.
     * 
     * @return Optional contenente il Docente se trovato, oppure Optional.empty() se inesistente.
     * @throws PersistenceException In caso di errore I/O durante la lettura del file.
     */
    @Override
    public Optional<Docente> findById(String email) throws PersistenceException {
        // DA IMPLEMENTARE
        return Optional.empty();
    }

    /**
     * @brief Restituisce l'elenco completo di tutti i docenti registrati nel file CSV.
     *
     * @return Lista contenente tutti i docenti presenti nell'archivio.
     * @throws PersistenceException In caso di errore durante la lettura del file.
     */
    @Override
    public List<Docente> findAll() throws PersistenceException {
        // DA IMPLEMENTARE
    }
    
    /**
     * @brief Verifica l'esistenza del file su disco e lo inizializza con l'intestazione CSV se assente.
     */
    private void createCsv() {
        // DA IMPLEMENTARE
    }

    /**
     * @brief Legge e ricostruisce la lista di oggetti Docente partendo dalle righe del file CSV.
     *
     * @return Lista dei docenti letti dal file.
     * 
     * @throws PersistenceException In caso di errore di lettura o parsing.
     */
    private List<Docente> loadListFromCsv() throws PersistenceException {
        // DA IMPLEMENTARE
    }

    /**
     * @brief Scrive l'intera lista dei docenti sul file CSV sovrascrivendone il contenuto.
     *
     * @param[in] lista Lista dei docenti da serializzare su file.
     * 
     * @throws PersistenceException In caso di errore di scrittura su file.
     */
    private void saveListToCsv(List<Docente> lista) throws PersistenceException {
        // DA IMPLEMENTARE
    }
}
