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

import com.github.alessandroaccardo.unihub.exception.DatiNonValidiException;
import com.github.alessandroaccardo.unihub.exception.PersistenceException;
import com.github.alessandroaccardo.unihub.model.Operatore;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @class OperatoreCsvDao
 * 
 * @brief DAO dedicato all'I/O in sola lettura dell'operatore unico della segreteria didattica.
 */
public class OperatoreCsvDao implements Dao<Operatore, String> {
    private static final String DEFAULT_PATH = "operatore.csv";
    
    private static final String CSV_HEADER = "username;passwordHash";
    private static final char SEPARATORE = ';';
    
    /*  -------------------- COSTRUTTORI --------------------  */
    
    /**
     * @brief Costruttore di default che vincola il DAO all'utilizzo esclusivo del file "operatore.csv".
     */
    public OperatoreCsvDao() {

    }
   
    /*  -------------------- METODI CRUD --------------------  */
    
    /**
     * @brief Ricerca l'operatore unico confrontando lo username fornito con le credenziali a file.
     *
     * @param username Lo username dell'operatore da verificare.
     *
     * @return Optional contenente l'Operatore se trovato, Optional.empty() altrimenti.
     *
     * @throws PersistenceException Se si verifica un errore durante l'accesso o la lettura del file CSV.
     */
    @Override
    public Optional<Operatore> findById(String username) {
        if (username == null || username.trim().isEmpty()) {
            return Optional.empty();
        }
        String usernamePulito = username.trim();
        for (Operatore op : loadListFromCsv()) {
            if (op.getUsername().equals(usernamePulito)) {
                return Optional.of(op);
            }
        }
        return Optional.empty();
    }

    /**
     * @brief Restituisce l'elenco contenente l'operatore letto dal file di persistenza.
     *
     * @return Lista contenente l'oggetto Operatore deserializzato.
     *
     * @throws PersistenceException Se si verifica un errore I/O o il file non viene trovato.
     */
    @Override
    public List<Operatore> findAll() {
        return loadListFromCsv();
    }
    
    /*  -------------------- METODI CRUD DISABILITATI PER L'OPERATORE --------------------  */

    /**
     * @brief Operazione disabilitata: il file delle credenziali è fornito a corredo ed è in sola lettura.
     *
     * @param x L'operatore da salvare (ignorato).
     *
     * @throws UnsupportedOperationException Sempre.
     */
    @Override
    public void save(Operatore x) {
        throw new UnsupportedOperationException("OperatoreCsvDao è un repository in sola lettura: il salvataggio non è consentito.");
    }

    /**
     * @brief Operazione disabilitata: il file delle credenziali è fornito a corredo ed è in sola lettura.
     *
     * @param x L'operatore da aggiornare (ignorato).
     *
     * @throws UnsupportedOperationException Sempre.
     */
    @Override
    public void update(Operatore x) {
        throw new UnsupportedOperationException("OperatoreCsvDao è un repository in sola lettura: la modifica non è consentita.");
    }

    /**
     * @brief Operazione disabilitata: il file delle credenziali è fornito a corredo ed è in sola lettura.
     *
     * @param x Lo username dell'operatore da eliminare (ignorato).
     *
     * @throws UnsupportedOperationException Sempre.
     */
    @Override
    public void delete(String x) {
        throw new UnsupportedOperationException("OperatoreCsvDao è un repository in sola lettura: l'eliminazione non è consentita.");
    }

    /*  -------------------- METODI PER LA GESTIONE DEL CSV --------------------  */

    /**
     * @brief Legge e ricostruisce le credenziali dell'operatore dal file CSV.
     *
     * @return Lista contenente l'operatore deserializzato dal file.
     *
     * @throws PersistenceException Se il file non esiste, è vuoto o si verifica un errore I/O.
     */
    private List<Operatore> loadListFromCsv() {
        Path path = Paths.get(DEFAULT_PATH);
        if (!Files.exists(path)) {
            throw new PersistenceException("File delle credenziali non trovato: " + DEFAULT_PATH);
        }

        List<Operatore> operatori = new ArrayList<>();
        try {
            List<String> righe = Files.readAllLines(path, StandardCharsets.UTF_8);

            for (int i = 0; i < righe.size(); i++) {
                String riga = righe.get(i).trim();

                // Salta l'intestazione alla prima riga o eventuali righe vuote
                if (riga.isEmpty() || (i == 0 && riga.equalsIgnoreCase(CSV_HEADER))) {
                    continue;
                }

                String[] parti = riga.split(";", -1);
                if (parti.length != 2) {
                    throw new PersistenceException("Formato non valido alla riga " + (i + 1) + " in " + DEFAULT_PATH);
                }

                operatori.add(new Operatore(parti[0].trim(), parti[1].trim()));
            }
        } catch (IOException e) {
            throw new PersistenceException("Errore di lettura del file operatore: " + DEFAULT_PATH, e);
        } catch (DatiNonValidiException e) {
            throw new PersistenceException("Dati operatore corrotti: " + e.getMessage(), e);
        }

        if (operatori.isEmpty()) {
            throw new PersistenceException("Il file " + DEFAULT_PATH + " è vuoto o non contiene credenziali valide.");
        }

        return operatori;
    
    }
   
}