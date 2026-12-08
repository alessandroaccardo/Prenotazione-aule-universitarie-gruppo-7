/**
 * @file AulaService.java
 * @brief Servizio per la gestione dell'anagrafica delle aule didattiche.
 *
 * @details Include le operazioni di inserimento, modifica, eliminazione (anche a cascata),
 * consultazione, filtraggio e verifica della disponibilità delle aule dell'ateneo,
 * gestendo la persistenza tramite Dao<Aula, String>.
 *
 * @see com.github.alessandroaccardo.unihub.model.Aula
 * @see com.github.alessandroaccardo.unihub.model.Strumentazione
 * @see com.github.alessandroaccardo.unihub.persistence.Dao
 *
 * @author Francesco D'Amora
 */
package com.github.alessandroaccardo.unihub.service;

import com.github.alessandroaccardo.unihub.exception.CapienzaNonValidaException;
import com.github.alessandroaccardo.unihub.exception.DatiNonValidiException;
import com.github.alessandroaccardo.unihub.exception.EntitaGiaEsistenteException;
import com.github.alessandroaccardo.unihub.exception.EntitaNonTrovataException;
import com.github.alessandroaccardo.unihub.exception.OperatoreNonAutenticatoException;
import com.github.alessandroaccardo.unihub.model.Aula;
import com.github.alessandroaccardo.unihub.model.Strumentazione;
import com.github.alessandroaccardo.unihub.persistence.Dao;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * @class AulaService
 * 
 * @brief Servizio di dominio per la gestione delle aule e della loro disponibilità.
 *
 * @details Controlla l'unicità del codice identificativo dell'aula, la validità di capienza
 * e collocazione strutturale, i filtri multi-criterio e la persistenza su archivio locale.
 */
public class AulaService {
    private final Dao<Aula, String> aulaDao;

    /**
     * @brief Costruttore del servizio di gestione aule.
     *
     * @param aulaDao DAO per la persistenza delle aule.
     *
     * @throws DatiNonValidiException Se il DAO fornito è nullo.
     */
    public AulaService(Dao<Aula, String> aulaDao) {
        if (aulaDao == null) {
            throw new DatiNonValidiException("Il DAO aule fornito a AulaService non può essere nullo.");
        }
        this.aulaDao = aulaDao;
    }

    /**
     * @brief Verifica se esiste già un'aula registrata con lo stesso codice identificativo.
     *
     * @param id Codice identificativo univoco dell'aula.
     * 
     * @return true se il codice ID è già presente in archivio; false altrimenti.
     */
    public boolean existsId(String id) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }
        String idNormalizzato = id.trim();
        if (aulaDao.findById(idNormalizzato).isPresent()) {
            return true;
        }
        for (Aula a : aulaDao.findAll()) {
            if (a.getId().equalsIgnoreCase(idNormalizzato)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @brief Registra una nuova aula nell'anagrafica e aggiorna la persistenza locale.
     *
     * @param aula Entità Aula da aggiungere.
     * 
     * @return L'aula salvata nell'archivio.
     * 
     * @throws OperatoreNonAutenticatoException Se l'operatore non è autenticato.
     * @throws DatiNonValidiException Se i dati dell'aula non sono validi.
     * @throws EntitaGiaEsistenteException Se esiste già un'aula con lo stesso codice ID.  
     */
    public Aula addAula(Aula aula) {
        OperatoreService.getInstance().verificaAutenticazione();
        validaAula(aula);

        if (existsId(aula.getId())) {
            throw new EntitaGiaEsistenteException("Esiste già un'aula registrata con codice ID: " + aula.getId());
        }

        aulaDao.save(aula);
        return aula;
    }

    /**
     * @brief Aggiorna i dati di un'aula esistente mantenendo immutabile il codice ID.
     *
     * @param aulaModificata Entità Aula contenente i dati aggiornati.
     * 
     * @return L'aula aggiornata.
     * 
     * @throws OperatoreNonAutenticatoException Se l'operatore non è autenticato.
     * @throws DatiNonValidiException Se i campi aggiornati non sono validi.
     * @throws EntitaNonTrovataException Se l'aula da modificare non esiste in archivio.
     */
    public Aula updateAula(Aula aulaModificata) {
        OperatoreService.getInstance().verificaAutenticazione();
        validaAula(aulaModificata);

        if (!existsId(aulaModificata.getId())) {
            throw new EntitaNonTrovataException("Nessuna aula trovata con codice ID: " + aulaModificata.getId());
        }

        aulaDao.update(aulaModificata);
        return aulaModificata;
    }

    /**
     * @brief Rimuove un'aula dall'anagrafica.
     *
     * @param id Codice identificativo univoco dell'aula da eliminare.
     * 
     * @throws OperatoreNonAutenticatoException Se l'operatore non è autenticato.
     * @throws EntitaNonTrovataException Se l'aula non risulta presente in archivio.
     */
    public void removeAula(String id) {
        OperatoreService.getInstance().verificaAutenticazione();

        if (id == null || id.trim().isEmpty()) {
            throw new DatiNonValidiException("Il codice ID dell'aula da eliminare non può essere nullo o vuoto.");
        }

        String idNormalizzato = id.trim();
        Optional<Aula> aulaOpt = aulaDao.findById(idNormalizzato);
        if (!aulaOpt.isPresent()) {
            for (Aula a : aulaDao.findAll()) {
                if (a.getId().equalsIgnoreCase(idNormalizzato)) {
                    aulaOpt = Optional.of(a);
                    break;
                }
            }
        }

        if (!aulaOpt.isPresent()) {
            throw new EntitaNonTrovataException("Nessuna aula trovata con codice ID: " + idNormalizzato);
        }

        aulaDao.delete(aulaOpt.get().getId());
    }

    /**
     * @brief Rimuove a cascata tutte le aule appartenenti a una specifica struttura (Campus, Edificio o Piano).
     *
     * @details Metodo di supporto invocato da StrutturaService in caso di eliminazione di un nodo
     * della gerarchia strutturale (nomeEdificio e nomePiano possono essere null per indicare l'intero livello).
     *
     * @param nomeCampus Denominazione del Campus.
     * @param nomeEdificio Denominazione dell'Edificio (opzionale, null se si rimuove l'intero Campus).
     * @param nomePiano Denominazione del Piano (opzionale, null se si rimuove l'intero Edificio).
     * @throws OperatoreNonAutenticatoException Se l'operatore non è autenticato.
     */
    public void removeAulePerStruttura(String nomeCampus, String nomeEdificio, String nomePiano) {
        OperatoreService.getInstance().verificaAutenticazione();

        if (nomeCampus == null || nomeCampus.trim().isEmpty()) {
            throw new DatiNonValidiException("Il nome del Campus non può essere nullo o vuoto.");
        }

        String campusTarget = nomeCampus.trim();
        String edificioTarget = (nomeEdificio != null && !nomeEdificio.trim().isEmpty()) ? nomeEdificio.trim() : null;
        String pianoTarget = (nomePiano != null && !nomePiano.trim().isEmpty()) ? nomePiano.trim() : null;

        List<Aula> tutteAule = aulaDao.findAll();
        for (Aula a : tutteAule) {
            boolean matchCampus = a.getCampus() != null && a.getCampus().getNome().equalsIgnoreCase(campusTarget);
            boolean matchEdificio = (edificioTarget == null)
                    || (a.getEdificio() != null && a.getEdificio().getNome().equalsIgnoreCase(edificioTarget));
            boolean matchPiano = (pianoTarget == null)
                    || (a.getPiano() != null && a.getPiano().getNome().equalsIgnoreCase(pianoTarget));

            if (matchCampus && matchEdificio && matchPiano) {
                aulaDao.delete(a.getId());
            }
        }
    }

    /**
     * @brief Restituisce l'elenco completo di tutte le aule registrate ordinato per nome/codice.
     *
     * @return Lista di tutte le aule presenti in archivio.
     */
    public List<Aula> getTutteAule() {
        List<Aula> lista = new ArrayList<>(aulaDao.findAll());
        lista.sort(Comparator.comparing(Aula::getNome, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Aula::getId, String.CASE_INSENSITIVE_ORDER));
        return lista;
    }

    /**
     * @brief Ricerca le aule filtrando per codice ID o denominazione.
     *
     * @param id Chiave di ricerca testuale (codice ID o nome aula).
     * 
     * @return Lista delle aule corrispondenti ai criteri di ricerca.
     */
    public List<Aula> findAula(String id) {
        List<Aula> ordinate = getTutteAule();
        if (id == null || id.trim().isEmpty()) {
            return ordinate;
        }

        String filtro = id.trim().toLowerCase();
        List<Aula> risultati = new ArrayList<>();
        for (Aula a : ordinate) {
            boolean matchId = a.getId() != null && a.getId().toLowerCase().contains(filtro);
            boolean matchNome = a.getNome() != null && a.getNome().toLowerCase().contains(filtro);
            if (matchId || matchNome) {
                risultati.add(a);
            }
        }
        return risultati;
    }

    /**
     * @brief Filtra le aule in base a struttura, capienza minima, dotazioni strumentali e agibilità.
     *
     * @param nomeCampus Nome del Campus (opzionale, null per ignorare il filtro).
     * @param nomeEdificio Nome dell'Edificio (opzionale, null per ignorare il filtro).
     * @param nomePiano Nome del Piano (opzionale, null per ignorare il filtro).
     * @param capienzaMinima Capienza minima richiesta (0 o negativo per ignorare il filtro).
     * @param strumentazioniRichieste Insieme delle strumentazioni richieste (opzionale, null o vuoto per ignorare).
     * @param agibile Se true restituisce solo le aule agibili; se false include anche le non agibili.
     * 
     * @return Lista delle aule che soddisfano tutti i filtri impostati.
     */
    public List<Aula> filterAule(String nomeCampus, String nomeEdificio, String nomePiano, int capienzaMinima,
            Set<Strumentazione> strumentazioniRichieste, boolean agibile) {
        List<Aula> risultati = new ArrayList<>();

        String campusFiltro = (nomeCampus != null && !nomeCampus.trim().isEmpty()) ? nomeCampus.trim() : null;
        String edificioFiltro = (nomeEdificio != null && !nomeEdificio.trim().isEmpty()) ? nomeEdificio.trim() : null;
        String pianoFiltro = (nomePiano != null && !nomePiano.trim().isEmpty()) ? nomePiano.trim() : null;

        for (Aula a : getTutteAule()) {
            if (campusFiltro != null && (a.getCampus() == null || !a.getCampus().getNome().equalsIgnoreCase(campusFiltro))) {
                continue;
            }
            if (edificioFiltro != null && (a.getEdificio() == null || !a.getEdificio().getNome().equalsIgnoreCase(edificioFiltro))) {
                continue;
            }
            if (pianoFiltro != null && (a.getPiano() == null || !a.getPiano().getNome().equalsIgnoreCase(pianoFiltro))) {
                continue;
            }
            if (capienzaMinima > 0 && a.getCapienza() < capienzaMinima) {
                continue;
            }
            if (strumentazioniRichieste != null && !strumentazioniRichieste.isEmpty()) {
                if (a.getStrumentazioni() == null || !a.getStrumentazioni().containsAll(strumentazioniRichieste)) {
                    continue;
                }
            }
            if (agibile && !a.isAgibile()) {
                continue;
            }
            risultati.add(a);
        }

        return risultati;
    }

    // METODI PRIVATI

    /**
     * @brief Verifica le precondizioni strutturali e anagrafiche di un oggetto Aula.
     *
     * @param aula L'istanza di Aula da validare.
     *
     * @throws DatiNonValidiException Se l'aula o i suoi campi obbligatori sono nulli o vuoti.
     * @throws CapienzaNonValidaException Se la capienza è minore o uguale a zero.
     */
    private void validaAula(Aula aula) {
        if (aula == null) {
            throw new DatiNonValidiException("L'aula non può essere nulla.");
        }
        if (aula.getCampus() == null || aula.getEdificio() == null || aula.getPiano() == null) {
            throw new DatiNonValidiException("La collocazione strutturale dell'aula (Campus, Edificio, Piano) è obbligatoria.");
        }
        if (aula.getId() == null || aula.getId().trim().isEmpty()) {
            throw new DatiNonValidiException("Il codice ID dell'aula non può essere nullo o vuoto.");
        }
        if (aula.getNome() == null || aula.getNome().trim().isEmpty()) {
            throw new DatiNonValidiException("Il nome dell'aula non può essere nullo o vuoto.");
        }
        if (aula.getCapienza() <= 0) {
            throw new CapienzaNonValidaException("La capienza dell'aula deve essere maggiore di 0.");
        }
    }
    
}