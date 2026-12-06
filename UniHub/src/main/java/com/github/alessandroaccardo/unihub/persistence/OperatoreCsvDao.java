/**
 * @file OperatoreCsvDao.java
 *
 * @brief DAO autonomo per la sola lettura delle credenziali dell'operatore unico da file CSV.
 *
 * @details Implementa l'interfaccia Dao<Operatore, String>.
 * Gestisce esclusivamente la lettura e deserializzazione delle credenziali dal file operatore.csv
 * fornito a corredo del software.
 * Le operazioni di scrittura o modifica sollevano UnsupportedOperationException.
 *
 * @author Francesca Catena
 *
 * @see com.github.alessandroaccardo.unihub.model.Operatore
 * @see com.github.alessandroaccardo.unihub.persistence.Dao
 */

package com.github.alessandroaccardo.unihub.persistence;

import com.github.alessandroaccardo.unihub.exception.PersistenceException;
import com.github.alessandroaccardo.unihub.model.Operatore;
import java.io.File;
import java.util.List;
import java.util.Optional;

/**
 * @class OperatoreCsvDao
 * 
 * @brief DAO dedicato all'I/O in sola lettura dell'operatore unico della segreteria didattica.
 */
public class OperatoreCsvDao implements Dao<Operatore, String> {
    private final String filePath;

    /**
     * @brief Costruttore che accetta il percorso del file operatore.csv allegato al software.
     *
     * @param[in] filePath Il percorso relativo o assoluto del file CSV delle credenziali.
     *
     * @throws IllegalArgumentException Se il percorso fornito è nullo o vuoto.
     */
    public OperatoreCsvDao(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Il percorso del file operatore.csv non può essere nullo o vuoto.");
        }
       
        this.filePath = filePath.trim();
    }
   
    /**
     * @brief Ricerca l'operatore unico confrontando lo username fornito con le credenziali a file.
     *
     * @param[in] username Lo username dell'operatore da verificare.
     *
     * @return Optional contenente l'Operatore se trovato, Optional.empty() altrimenti.
     *
     * @throws PersistenceException Se si verifica un errore durante l'accesso o la lettura del file CSV.
     */
    @Override
    public Optional<Operatore> findById(String username) throws PersistenceException {
        // DA IMPLEMENTARE
    }

    /**
     * @brief Restituisce l'elenco contenente l'operatore letto dal file di persistenza.
     *
     * @return Lista contenente l'oggetto Operatore deserializzato.
     *
     * @throws PersistenceException Se si verifica un errore I/O o il file non viene trovato.
     */
    @Override
    public List<Operatore> findAll() throws PersistenceException {
        return loadListFromCsv();
    }

    /**
     * @brief Operazione disabilitata: il file delle credenziali è fornito a corredo ed è in sola lettura.
     *
     * @throws UnsupportedOperationException Sempre.
     */
    @Override
    public void save(Operatore entity) throws PersistenceException {
        throw new UnsupportedOperationException("OperatoreCsvDao è un repository in sola lettura: il salvataggio non è consentito.");
    }

    /**
     * @brief Operazione disabilitata: il file delle credenziali è fornito a corredo ed è in sola lettura.
     *
     * @throws UnsupportedOperationException Sempre.
     */
    @Override
    public void update(Operatore entity) throws PersistenceException {
        throw new UnsupportedOperationException("OperatoreCsvDao è un repository in sola lettura: la modifica non è consentita.");
    }

    /**
     * @brief Operazione disabilitata: il file delle credenziali è fornito a corredo ed è in sola lettura.
     *
     * @throws UnsupportedOperationException Sempre.
     */
    @Override
    public void delete(String id) throws PersistenceException {
        throw new UnsupportedOperationException("OperatoreCsvDao è un repository in sola lettura: l'eliminazione non è consentita.");
    }

    // METODI PRIVATI

    /**
     * @brief Legge e ricostruisce le credenziali dell'operatore dal file CSV.
     *
     * @return Lista contenente l'operatore deserializzato dal file.
     *
     * @throws PersistenceException Se il file non esiste, è vuoto o si verifica un errore I/O.
     */
    private List<Operatore> loadListFromCsv() throws PersistenceException {
        File file = new File(filePath);
       
        // DA IMPLEMENTARE
    }
   
}