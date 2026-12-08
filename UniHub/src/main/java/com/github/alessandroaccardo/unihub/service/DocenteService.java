/**
 * @file DocenteService.java
 * @brief Definizione del servizio applicativo per la gestione dell'anagrafica docenti.
 *
 * @details Include le operazioni di validazione, inserimento, modifica, ricerca, ordinamento
 * ed eliminazione dei docenti, il controllo di disponibilità e la persistenza tramite DocenteCsvDao.
 * 
 * @see com.github.alessandroaccardo.unihub.model.Docente
 * @see com.github.alessandroaccardo.unihub.model.Prenotazione
 * @see com.github.alessandroaccardo.unihub.persistence.Dao
 * 
 * @author Francesco D'Amora
 */
package com.github.alessandroaccardo.unihub.service;

import com.github.alessandroaccardo.unihub.exception.CaratteriNonValidiException;
import com.github.alessandroaccardo.unihub.exception.DatiNonValidiException;
import com.github.alessandroaccardo.unihub.exception.EntitaGiaEsistenteException;
import com.github.alessandroaccardo.unihub.exception.EntitaNonTrovataException;
import com.github.alessandroaccardo.unihub.exception.FormatoEmailNonValidoException;
import com.github.alessandroaccardo.unihub.model.Docente;
import com.github.alessandroaccardo.unihub.model.Prenotazione;
import com.github.alessandroaccardo.unihub.persistence.Dao;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * @class DocenteService
 * 
 * @brief Servizio di dominio per la gestione dei docenti del dipartimento.
 *
 * @details Controlla l'unicità dell'e-mail, l'ordinamento per cognome e nome, la ricerca testuale
 * e il coordinamento con il modulo prenotazioni e con l'archivio locale CSV.
 */
public class DocenteService {
    private static final String REGEX_NOME_COGNOME = "^[a-zA-ZÀ-ÿ'\\s]+$";
    private static final String REGEX_EMAIL = "^[a-zA-Z0-9._-]+@unisa\\.it$";

    private final Dao<Docente, String> docenteDao;
    private final Dao<Prenotazione, String> prenotazioneDao;

    /**
     * @brief Costruttore completo con iniezione delle dipendenze DAO.
     *
     * @param docenteDao DAO per la gestione della persistenza dei docenti.
     * @param prenotazioneDao DAO per la gestione delle prenotazioni associate ai docenti.
     * 
     * @throws DatiNonValidiException Se il riferimento al DAO docenti è nullo.
     */
    public DocenteService(Dao<Docente, String> docenteDao, Dao<Prenotazione, String> prenotazioneDao) {
        if (docenteDao == null) {
            throw new DatiNonValidiException("Il riferimento al DAO docenti non può essere nullo.");
        }
        
        this.docenteDao = docenteDao;
        this.prenotazioneDao = prenotazioneDao;
    }

    /**
     * @brief Costruttore di convenienza per il solo DAO docente.
     *
     * @param docenteDao DAO per la gestione della persistenza dei docenti.
     * 
     * @throws DatiNonValidiException Se il riferimento al DAO docenti è nullo.
     */
    public DocenteService(Dao<Docente, String> docenteDao) {
        this(docenteDao, null);
    }

    /**
     * @brief Verifica la validità sintattica di una stringa per nome o cognome.
     *
     * @details Controlla che la stringa non sia nulla o vuota e contenga esclusivamente
     * caratteri alfabetici, spazi o apostrofi (escludendo cifre o caratteri speciali).
     *
     * @param valore Stringa da verificare (nome o cognome del docente).
     * 
     * @return true se il valore rispetta i vincoli sintattici; false altrimenti.
     */
    public boolean isNomeCognomeValido(String valore) {
        if (valore == null || valore.trim().isEmpty()) {
            return false;
        }
        return valore.trim().matches(REGEX_NOME_COGNOME);
    }

    /**
     * @brief Verifica la validità sintattica dell'indirizzo e-mail istituzionale.
     *
     * @details Controlla che l'indirizzo e-mail sia conforme al formato previsto e coerente
     * con il dominio di ateneo ("@unisa.it").
     *
     * @param email Indirizzo e-mail istituzionale da validare.
     * 
     * @return true se l'e-mail è sintatticamente valida; false altrimenti.
     */
    public boolean isEmailValida(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return email.trim().toLowerCase().matches(REGEX_EMAIL);
    }

    /**
     * @brief Verifica se esiste già un docente registrato con la stessa e-mail istituzionale.
     *
     * @details L'e-mail istituzionale funge da codice identificativo univoco del docente.
     *
     * @param email E-mail istituzionale da cercare nell'archivio.
     * 
     * @return true se l'e-mail è già presente; false altrimenti.
     */
    public boolean existsEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        String emailNormalizzata = email.trim().toLowerCase();
        if (docenteDao.findById(emailNormalizzata).isPresent()) {
            return true;
        }
        for (Docente d : docenteDao.findAll()) {
            if (d.getEmail().equalsIgnoreCase(emailNormalizzata)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @brief Registra un nuovo docente nell'anagrafica e aggiorna la persistenza locale.
     *
     * @details Richiama isNomeCognomeValido, isEmailValida ed existsEmail per il controllo,
     * poi inserisce il docente e salva l'archivio su file locale.
     *
     * @param docente Entità Docente da aggiungere.
     * 
     * @return Il docente salvato nell'archivio.
     * 
     * @throws DatiNonValidiException Se i dati non sono validi o l'e-mail è già presente.
     */
    public Docente addDocente(Docente docente) {
        OperatoreService.getInstance().verificaAutenticazione();

        if (docente == null) {
            throw new DatiNonValidiException("Il docente da aggiungere non può essere nullo.");
        }
        if (!isNomeCognomeValido(docente.getNome())) {
            throw new CaratteriNonValidiException("Il nome del docente contiene caratteri non validi.");
        }
        if (!isNomeCognomeValido(docente.getCognome())) {
            throw new CaratteriNonValidiException("Il cognome del docente contiene caratteri non validi.");
        }
        if (!isEmailValida(docente.getEmail())) {
            throw new FormatoEmailNonValidoException("L'indirizzo e-mail istituzionale non è valido.");
        }
        if (existsEmail(docente.getEmail())) {
            throw new EntitaGiaEsistenteException("Esiste già un docente registrato con l'e-mail: " + docente.getEmail());
        }

        docenteDao.save(docente);
        return docente;
    }

    /**
     * @brief Aggiorna i dati di un docente esistente e sincronizza le prenotazioni associate.
     *
     * @details Consente la modifica di nome, cognome, dipartimento, descrizione e foto profilo,
     * mantenendo immutabile l'e-mail istituzionale e riallineando i riferimenti al docente nelle
     * prenotazioni già presenti in agenda.
     *
     * @param docenteModificato Entità Docente contenente i dati modificati.
     * 
     * @return Il docente modificato.
     * 
     * @throws DatiNonValidiException Se i campi obbligatori non sono validi o il docente non esiste.
     */
    public Docente updateDocente(Docente docenteModificato) {
        OperatoreService.getInstance().verificaAutenticazione();

        if (docenteModificato == null) {
            throw new DatiNonValidiException("Il docente da modificare non può essere nullo.");
        }
        if (!isNomeCognomeValido(docenteModificato.getNome())) {
            throw new CaratteriNonValidiException("Il nome del docente contiene caratteri non validi.");
        }
        if (!isNomeCognomeValido(docenteModificato.getCognome())) {
            throw new CaratteriNonValidiException("Il cognome del docente contiene caratteri non validi.");
        }
        if (!isEmailValida(docenteModificato.getEmail())) {
            throw new FormatoEmailNonValidoException("L'indirizzo e-mail istituzionale non è valido.");
        }
        if (!existsEmail(docenteModificato.getEmail())) {
            throw new EntitaNonTrovataException("Nessun docente trovato con e-mail: " + docenteModificato.getEmail());
        }

        docenteDao.update(docenteModificato);

        if (prenotazioneDao != null) {
            String emailTarget = docenteModificato.getEmail();
            List<Prenotazione> tuttePrenotazioni = prenotazioneDao.findAll();
            for (Prenotazione p : tuttePrenotazioni) {
                if (p.getDocente() != null && p.getDocente().getEmail().equalsIgnoreCase(emailTarget)) {
                    Prenotazione aggiornata = new Prenotazione(
                            p.getAula(),
                            docenteModificato,
                            p.getTipoAttivita(),
                            p.getNomeAttivita(),
                            p.getId(),
                            p.getData(),
                            p.getOraInizio(),
                            p.getOraFine(),
                            p.isRicorrente(),
                            p.getDataFineRicorrenza()
                    );
                    prenotazioneDao.update(aggiornata);
                }
            }
        }

        return docenteModificato;
    }

    /**
     * @brief Rimuove un docente dall'anagrafica con cancellazione a cascata delle prenotazioni collegate.
     *
     * @details Elimina il docente identificato dall'e-mail istituzionale, cancella a cascata
     * tutte le prenotazioni (singole e serie ricorrenti) a lui intestate e aggiorna i file locali.
     *
     * @param email Identificativo (e-mail istituzionale) del docente da eliminare.
     */
    public void removeDocente(String email) {
        OperatoreService.getInstance().verificaAutenticazione();

        if (email == null || email.trim().isEmpty()) {
            throw new DatiNonValidiException("L'e-mail del docente da eliminare non può essere nulla o vuota.");
        }

        String emailNormalizzata = email.trim().toLowerCase();
        Optional<Docente> docenteOpt = docenteDao.findById(emailNormalizzata);
        if (!docenteOpt.isPresent()) {
            throw new EntitaNonTrovataException("Nessun docente trovato con e-mail: " + emailNormalizzata);
        }

        if (prenotazioneDao != null) {
            List<Prenotazione> tuttePrenotazioni = prenotazioneDao.findAll();
            for (Prenotazione p : tuttePrenotazioni) {
                if (p.getDocente() != null && p.getDocente().getEmail().equalsIgnoreCase(emailNormalizzata)) {
                    prenotazioneDao.delete(p.getId());
                }
            }
        }

        docenteDao.delete(docenteOpt.get().getEmail());
    }

    /**
     * @brief Ricerca i docenti filtrando per cognome o e-mail istituzionale.
     *
     * @details Esegue un confronto parziale e case-insensitive su cognome ed e-mail;
     * se la chiave è nulla o vuota restituisce l'intero elenco ordinato.
     *
     * @param id Chiave di ricerca (cognome o e-mail istituzionale).
     * 
     * @return Lista dei docenti corrispondenti ai criteri di ricerca.
     */
    public List<Docente> findDocente(String id) {
        List<Docente> ordinati = sortDocente();
        if (id == null || id.trim().isEmpty()) {
            return ordinati;
        }

        String filtro = id.trim().toLowerCase();
        List<Docente> risultati = new ArrayList<>();
        for (Docente d : ordinati) {
            boolean matchCognome = d.getCognome() != null && d.getCognome().toLowerCase().contains(filtro);
            boolean matchEmail = d.getEmail() != null && d.getEmail().toLowerCase().contains(filtro);
            if (matchCognome || matchEmail) {
                risultati.add(d);
            }
        }
        return risultati;
    }

    /**
     * @brief Restituisce l'elenco completo dei docenti ordinato alfabeticamente.
     *
     * @details Ordina i docenti in ordine alfabetico crescente per cognome e/o per nome.
     *
     * @return Lista ordinata di tutti i docenti registrati.
     */
    public List<Docente> sortDocente() {
        List<Docente> lista = new ArrayList<>(docenteDao.findAll());
        lista.sort(Comparator.comparing(Docente::getCognome, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Docente::getNome, String.CASE_INSENSITIVE_ORDER));
        return lista;
    }
    
}