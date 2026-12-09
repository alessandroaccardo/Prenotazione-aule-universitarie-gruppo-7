/**
 * @file OperatoreService.java
 * 
 * @brief Servizio applicativo Singleton per l'autenticazione dell'operatore, gestione della sessione e controllo accessi.
 *
 * @details Incapsula lo stato della sessione dell'operatore della segreteria didattica, la logica di login/logout e
 * la verifica delle credenziali tramite hashing SHA-256.
 *
 * @see com.github.alessandroaccardo.unihub.model.Operatore
 * @see com.github.alessandroaccardo.unihub.persistence.Dao
 * @see com.github.alessandroaccardo.unihub.exception.CredenzialiNonValideException
 * @see com.github.alessandroaccardo.unihub.exception.OperatoreNonAutenticatoException
 * 
 * @author Alessandro Accardo, Francesco D'Amora
 */

package com.github.alessandroaccardo.unihub.service;

import com.github.alessandroaccardo.unihub.exception.CredenzialiNonValideException;
import com.github.alessandroaccardo.unihub.exception.DatiNonValidiException;
import com.github.alessandroaccardo.unihub.exception.OperatoreNonAutenticatoException;
import com.github.alessandroaccardo.unihub.exception.PersistenceException;
import com.github.alessandroaccardo.unihub.model.Operatore;
import com.github.alessandroaccardo.unihub.persistence.Dao;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;

/**
 * @class OperatoreService
 * @brief Gestore Singleton dell'autenticazione e della sessione dell'operatore della segreteria didattica.
 */
public class OperatoreService {
    private static final OperatoreService instance = new OperatoreService(); // Istanza unica del servizio creata all'avvio al caricamento della classe
    private Dao<Operatore, String> operatoreDao;
    private Operatore operatore;

    /**
     * @brief Costruttore privato per impedire l'istanziazione diretta dall'esterno (Singleton Pattern).
     */
    private OperatoreService() {
        this.operatore = null;
    }

    /**
     * @brief Restituisce l'istanza globale di OperatoreService.
     * 
     * @return L'istanza Singleton di OperatoreService.
     */
    public static OperatoreService getInstance() {
        return instance;
    }

    /**
     * @brief Inizializza il servizio fornendo il DAO per la persistenza dell'operatore.
     *
     * @param operatoreDao Il DAO per l'accesso ai dati dell'operatore.
     * 
     * @throws DatiNonValidiException Se il DAO fornito è nullo.
     */
    public void init(Dao<Operatore, String> operatoreDao) {
        if (operatoreDao == null) {
            throw new DatiNonValidiException("Il DAO fornito a OperatoreService non può essere nullo.");
        }
        
        this.operatoreDao = operatoreDao;
    }

    /**
     * @brief Esegue l'autenticazione dell'operatore della segreteria didattica.
     *
     * @details Calcola il digest SHA-256 della password inserita e lo confronta con l'hash salvato nel file di persistenza.
     * Se la corrispondenza ha esito positivo, attiva la sessione dell'operatore in memoria.
     *
     * @param username Lo username fornito dall'ateneo.
     * @param passwordInserita La password digitata a schermo dall'operatore.
     * 
     * @return L'oggetto Operatore autenticato.
     * 
     * @throws CredenzialiNonValideException Se i campi sono incompleti o le credenziali errate.
     * @throws PersistenceException Se si verifica un errore durante l'accesso al file di persistenza.
     */
    public Operatore login(String username, String passwordInserita) {
        if (operatoreDao == null) {
            throw new PersistenceException("OperatoreService non inizializzato: DAO operatore mancante.");
        }
        if (username == null || username.trim().isEmpty() || passwordInserita == null || passwordInserita.isEmpty()) {
            throw new CredenzialiNonValideException("Username e password sono obbligatori.");
        }

        Optional<Operatore> optOperatore = operatoreDao.findById(username.trim());
        if (!optOperatore.isPresent()) {
            throw new CredenzialiNonValideException("Credenziali errate: username non trovato.");
        }

        Operatore candidato = optOperatore.get();
        String hashCalcolato = hashPassword(passwordInserita);

        if (!hashCalcolato.equalsIgnoreCase(candidato.getPasswordHash())) {
            throw new CredenzialiNonValideException("Credenziali errate: password non valida.");
        }

        this.operatore = candidato;
        return this.operatore;
    }

    /**
     * @brief Termina la sessione di lavoro dell'operatore.
     *
     * @details Azzera il riferimento all'operatore autenticato, ripristinando lo stato non autenticato.
     */
    public void logout() {
        this.operatore = null;
    }

    /**
     * @brief Verifica se vi è una sessione attiva nel sistema.
     * 
     * @return true se l'operatore è autenticato; false altrimenti.
     */
    public boolean isAutenticato() {
        return this.operatore != null;
    }

    /**
     * @brief Restituisce l'istanza dell'operatore attualmente loggato.
     * 
     * @return L'oggetto Operatore della sessione corrente, oppure null se nessun utente è autenticato.
     */
    public Operatore getOperatoreAutenticato() {
        return this.operatore;
    }

    /**
     * @brief Controlla che l'operatore sia autenticato.
     *
     * @details Metodo invocato in ingresso da tutti i servizi applicativi prima di eseguire operazioni riservate.
     *
     * @throws OperatoreNonAutenticatoException Se non vi è alcuna sessione attiva.
     */
    public void verificaAutenticazione() {
        if (!isAutenticato()) {
            throw new OperatoreNonAutenticatoException("Accesso negato: operatore della segreteria didattica non autenticato o sessione scaduta.");
        }
    }

    /**
     * @brief Calcola l'hash SHA-256 di una stringa di testo.
     *
     * @param password La stringa in chiaro da sottoporre ad hashing.
     * 
     * @return Stringa esadecimale a 64 caratteri rappresentante il digest SHA-256.
     * 
     * @throws DatiNonValidiException Se la password fornita è nulla.
     */
    public String hashPassword(String password) {
        if (password == null) {
            throw new DatiNonValidiException("La password non può essere vuota");
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Errore critico del sistema: algoritmo SHA-256 non supportato nell'ambiente Java.", e);
        }
    }
    
}