/**
 * @file StrutturaService.java
 * @brief Servizio applicativo per la gestione della gerarchia strutturale dell'ateneo (Campus, Edifici e Piani).
 *
 * @details Coordina le operazioni di creazione, modifica, consultazione ed eliminazione a cascata
 * dei nodi della gerarchia strutturale (Campus, Edificio, Piano), garantendo l'integrità referenziale
 * con l'anagrafica delle aule tramite AulaService e la persistenza tramite Dao<Campus, String>.
 *
 * @see com.github.alessandroaccardo.unihub.model.Campus
 * @see com.github.alessandroaccardo.unihub.model.Edificio
 * @see com.github.alessandroaccardo.unihub.model.Piano
 * @see com.github.alessandroaccardo.unihub.persistence.Dao
 * @see com.github.alessandroaccardo.unihub.service.AulaService
 *
 * @author Alessandro Accardo, Francesco D'Amora
 */
package com.github.alessandroaccardo.unihub.service;

import com.github.alessandroaccardo.unihub.exception.DatiNonValidiException;
import com.github.alessandroaccardo.unihub.exception.EntitaGiaEsistenteException;
import com.github.alessandroaccardo.unihub.exception.EntitaNonTrovataException;
import com.github.alessandroaccardo.unihub.exception.OperatoreNonAutenticatoException;
import com.github.alessandroaccardo.unihub.exception.PersistenceException;
import com.github.alessandroaccardo.unihub.model.Campus;
import com.github.alessandroaccardo.unihub.model.Edificio;
import com.github.alessandroaccardo.unihub.model.Piano;
import com.github.alessandroaccardo.unihub.persistence.Dao;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * @class StrutturaService
 * @brief Servizio di dominio per la gestione dell'anagrafica delle strutture dipartimentali.
 */
public class StrutturaService {
    private final Dao<Campus, String> strutturaDao;
    private final AulaService aulaService;

    /**
     * @brief Costruttore che sfrutta le dipendenze DAO e servizio aule.
     *
     * @param strutturaDao DAO per la persistenza della gerarchia dei Campus.
     * @param aulaService Servizio applicativo delle aule per la gestione delle eliminazioni a cascata.
     *
     * @throws DatiNonValidiException Se il riferimento al DAO strutture risulta nullo.
     */
    public StrutturaService(Dao<Campus, String> strutturaDao, AulaService aulaService) {
        if (strutturaDao == null) {
            throw new DatiNonValidiException("Il DAO strutture fornito a StrutturaService non può essere nullo.");
        }
        this.strutturaDao = strutturaDao;
        this.aulaService = aulaService;
    }

    /**
     * @brief Costruttore di convenienza che inizializza il servizio con il solo DAO strutture.
     *
     * @param strutturaDao DAO per la persistenza della gerarchia dei Campus.
     *
     * @throws DatiNonValidiException Se il riferimento al DAO strutture risulta nullo.
     */
    public StrutturaService(Dao<Campus, String> strutturaDao) {
        this(strutturaDao, null);
    }

    // GESTIONE CAMPUS

    /**
     * @brief Registra un nuovo Campus nell'archivio delle strutture.
     *
     * @param nomeCampus Denominazione univoca del Campus da creare.
     *
     * @return L'oggetto Campus creato e salvato.
     *
     * @throws OperatoreNonAutenticatoException Se l'operatore non è autenticato.
     * @throws DatiNonValidiException Se il nome del Campus è nullo o vuoto.
     * @throws EntitaGiaEsistenteException Se esiste già un Campus con lo stesso nome.
     * @throws PersistenceException In caso di errore durante il salvataggio su file.
     */
    public Campus addCampus(String nomeCampus) {
        OperatoreService.getInstance().verificaAutenticazione();
        validaNome(nomeCampus, "Il nome del Campus non può essere nullo o vuoto.");

        if (findCampus(nomeCampus).isPresent()) {
            throw new EntitaGiaEsistenteException("Esiste già un Campus registrato con nome: " + nomeCampus.trim());
        }

        Campus nuovoCampus = new Campus(nomeCampus.trim());
        strutturaDao.save(nuovoCampus);
        return nuovoCampus;
    }

    /**
     * @brief Rimuove un Campus e l'intera sua gerarchia (Edifici, Piani e Aule collegate a cascata).
     *
     * @param nomeCampus Denominazione del Campus da eliminare.
     *
     * @throws OperatoreNonAutenticatoException Se l'operatore non è autenticato.
     * @throws DatiNonValidiException Se il nome del Campus è nullo o vuoto.
     * @throws EntitaNonTrovataException Se il Campus specificato non esiste in archivio.
     * @throws PersistenceException In caso di errore durante l'aggiornamento del file.
     */
    public void removeCampus(String nomeCampus) {
        OperatoreService.getInstance().verificaAutenticazione();
        validaNome(nomeCampus, "Il nome del Campus da eliminare non può essere nullo o vuoto.");

        Campus campus = getCampusOrThrow(nomeCampus);

        if (aulaService != null) {
            aulaService.removeAulePerStruttura(campus.getNome(), null, null);
        }

        strutturaDao.delete(campus.getNome());
    }

    /**
     * @brief Restituisce l'elenco completo di tutti i Campus registrati.
     *
     * @return Lista di tutti i Campus presenti in archivio.
     *
     * @throws PersistenceException In caso di errore durante la lettura dall'archivio.
     */
    public List<Campus> getTuttiCampus() {
        List<Campus> lista = new ArrayList<>(strutturaDao.findAll());
        lista.sort(Comparator.comparing(Campus::getNome, String.CASE_INSENSITIVE_ORDER));
        return lista;
    }

    /**
     * @brief Ricerca un Campus specifico tramite la sua denominazione univoca.
     *
     * @param nomeCampus Denominazione del Campus da cercare.
     *
     * @return Optional contenente il Campus se trovato, oppure Optional.empty() se inesistente.
     *
     * @throws PersistenceException In caso di errore durante la lettura dall'archivio.
     */
    public Optional<Campus> findCampus(String nomeCampus) {
        if (nomeCampus == null || nomeCampus.trim().isEmpty()) {
            return Optional.empty();
        }
        String nomeTarget = nomeCampus.trim();
        Optional<Campus> diretto = strutturaDao.findById(nomeTarget);
        if (diretto.isPresent()) {
            return diretto;
        }
        for (Campus c : strutturaDao.findAll()) {
            if (c.getNome().equalsIgnoreCase(nomeTarget)) {
                return Optional.of(c);
            }
        }
        return Optional.empty();
    }

    // GESTIONE EDIFICI

    /**
     * @brief Aggiunge un nuovo Edificio all'interno di un Campus esistente.
     *
     * @param nomeCampus Denominazione del Campus di appartenenza.
     * @param nomeEdificio Denominazione univoca dell'Edificio all'interno del Campus.
     *
     * @return L'oggetto Edificio creato e associato al Campus.
     *
     * @throws OperatoreNonAutenticatoException Se l'operatore non è autenticato.
     * @throws DatiNonValidiException Se i nomi forniti sono nulli o vuoti.
     * @throws EntitaNonTrovataException Se il Campus di riferimento non esiste.
     * @throws EntitaGiaEsistenteException Se nel Campus esiste già un Edificio con lo stesso nome.
     * @throws PersistenceException In caso di errore durante il salvataggio.
     */
    public Edificio addEdificio(String nomeCampus, String nomeEdificio) {
        OperatoreService.getInstance().verificaAutenticazione();
        validaNome(nomeCampus, "Il nome del Campus non può essere nullo o vuoto.");
        validaNome(nomeEdificio, "Il nome dell'Edificio non può essere nullo o vuoto.");

        Campus campus = getCampusOrThrow(nomeCampus);

        if (findEdificioInCampus(campus, nomeEdificio).isPresent()) {
            throw new EntitaGiaEsistenteException(
                    "Nel Campus '" + campus.getNome() + "' esiste già un Edificio con nome: " + nomeEdificio.trim());
        }

        Edificio nuovoEdificio = new Edificio(nomeEdificio.trim());
        campus.addEdificio(nuovoEdificio);
        strutturaDao.update(campus);
        return nuovoEdificio;
    }

    /**
     * @brief Rimuove un Edificio da un Campus eliminando a cascata i suoi Piani e le relative Aule.
     *
     * @param nomeCampus Denominazione del Campus di appartenenza.
     * @param nomeEdificio Denominazione dell'Edificio da eliminare.
     *
     * @throws OperatoreNonAutenticatoException Se l'operatore non è autenticato.
     * @throws DatiNonValidiException Se i nomi forniti sono nulli o vuoti.
     * @throws EntitaNonTrovataException Se il Campus o l'Edificio non esistono.
     * @throws PersistenceException In caso di errore durante il salvataggio.
     */
    public void removeEdificio(String nomeCampus, String nomeEdificio) {
        OperatoreService.getInstance().verificaAutenticazione();
        validaNome(nomeCampus, "Il nome del Campus non può essere nullo o vuoto.");
        validaNome(nomeEdificio, "Il nome dell'Edificio da eliminare non può essere nullo o vuoto.");

        Campus campus = getCampusOrThrow(nomeCampus);
        Edificio edificio = getEdificioOrThrow(campus, nomeEdificio);

        if (aulaService != null) {
            aulaService.removeAulePerStruttura(campus.getNome(), edificio.getNome(), null);
        }

        campus.removeEdificio(edificio);
        strutturaDao.update(campus);
    }

    /**
     * @brief Restituisce l'elenco degli Edifici appartenenti a uno specifico Campus.
     *
     * @param nomeCampus Denominazione del Campus.
     *
     * @return Lista degli Edifici contenuti nel Campus.
     *
     * @throws EntitaNonTrovataException Se il Campus non esiste in archivio.
     * @throws PersistenceException In caso di errore durante la lettura.
     */
    public List<Edificio> getEdificiPerCampus(String nomeCampus) {
        validaNome(nomeCampus, "Il nome del Campus non può essere nullo o vuoto.");
        Campus campus = getCampusOrThrow(nomeCampus);
        List<Edificio> lista = new ArrayList<>(campus.getEdifici());
        lista.sort(Comparator.comparing(Edificio::getNome, String.CASE_INSENSITIVE_ORDER));
        return lista;
    }

    // GESTIONE PIANI

    /**
     * @brief Aggiunge un nuovo Piano all'interno di un Edificio esistente.
     *
     * @param nomeCampus Denominazione del Campus di appartenenza.
     * @param nomeEdificio Denominazione dell'Edificio di appartenenza.
     * @param nomePiano Denominazione o numero identificativo del Piano da creare.
     *
     * @return L'oggetto Piano creato e associato all'Edificio.
     *
     * @throws OperatoreNonAutenticatoException Se l'operatore non è autenticato.
     * @throws DatiNonValidiException Se i nomi forniti sono nulli o vuoti.
     * @throws EntitaNonTrovataException Se il Campus o l'Edificio di riferimento non esistono.
     * @throws EntitaGiaEsistenteException Se nell'Edificio esiste già un Piano con la stessa denominazione.
     * @throws PersistenceException In caso di errore durante il salvataggio.
     */
    public Piano addPiano(String nomeCampus, String nomeEdificio, String nomePiano) {
        OperatoreService.getInstance().verificaAutenticazione();
        validaNome(nomeCampus, "Il nome del Campus non può essere nullo o vuoto.");
        validaNome(nomeEdificio, "Il nome dell'Edificio non può essere nullo o vuoto.");
        validaNome(nomePiano, "Il nome del Piano non può essere nullo o vuoto.");

        Campus campus = getCampusOrThrow(nomeCampus);
        Edificio edificio = getEdificioOrThrow(campus, nomeEdificio);

        if (findPianoInEdificio(edificio, nomePiano).isPresent()) {
            throw new EntitaGiaEsistenteException(
                    "Nell'Edificio '" + edificio.getNome() + "' esiste già un Piano con nome: " + nomePiano.trim());
        }

        Piano nuovoPiano = new Piano(nomePiano.trim());
        edificio.addPiano(nuovoPiano);
        strutturaDao.update(campus);
        return nuovoPiano;
    }

    /**
     * @brief Rimuove un Piano da un Edificio eliminando a cascata tutte le Aule collocate su quel Piano.
     *
     * @param nomeCampus Denominazione del Campus di appartenenza.
     * @param nomeEdificio Denominazione dell'Edificio di appartenenza.
     * @param nomePiano Denominazione del Piano da eliminare.
     *
     * @throws OperatoreNonAutenticatoException Se l'operatore non è autenticato.
     * @throws DatiNonValidiException Se i nomi forniti sono nulli o vuoti.
     * @throws EntitaNonTrovataException Se il Campus, l'Edificio o il Piano non esistono.
     * @throws PersistenceException In caso di errore durante il salvataggio.
     */
    public void removePiano(String nomeCampus, String nomeEdificio, String nomePiano) {
        OperatoreService.getInstance().verificaAutenticazione();
        validaNome(nomeCampus, "Il nome del Campus non può essere nullo o vuoto.");
        validaNome(nomeEdificio, "Il nome dell'Edificio non può essere nullo o vuoto.");
        validaNome(nomePiano, "Il nome del Piano da eliminare non può essere nullo o vuoto.");

        Campus campus = getCampusOrThrow(nomeCampus);
        Edificio edificio = getEdificioOrThrow(campus, nomeEdificio);
        Piano piano = getPianoOrThrow(edificio, nomePiano);

        if (aulaService != null) {
            aulaService.removeAulePerStruttura(campus.getNome(), edificio.getNome(), piano.getNome());
        }

        edificio.removePiano(piano);
        strutturaDao.update(campus);
    }

    /**
     * @brief Restituisce l'elenco dei Piani appartenenti a uno specifico Edificio.
     *
     * @param nomeCampus Denominazione del Campus di appartenenza.
     * @param nomeEdificio Denominazione dell'Edificio.
     *
     * @return Lista dei Piani contenuti nell'Edificio.
     *
     * @throws EntitaNonTrovataException Se il Campus o l'Edificio non esistono.
     * @throws PersistenceException In caso di errore durante la lettura.
     */
    public List<Piano> getPianiPerEdificio(String nomeCampus, String nomeEdificio) {
        validaNome(nomeCampus, "Il nome del Campus non può essere nullo o vuoto.");
        validaNome(nomeEdificio, "Il nome dell'Edificio non può essere nullo o vuoto.");

        Campus campus = getCampusOrThrow(nomeCampus);
        Edificio edificio = getEdificioOrThrow(campus, nomeEdificio);
        List<Piano> lista = new ArrayList<>(edificio.getPiani());
        lista.sort(Comparator.comparing(Piano::getNome, String.CASE_INSENSITIVE_ORDER));
        return lista;
    }

    // METODI PRIVATI DI SUPPORTO

    private void validaNome(String valore, String messaggioErrore) {
        if (valore == null || valore.trim().isEmpty()) {
            throw new DatiNonValidiException(messaggioErrore);
        }
    }

    private Campus getCampusOrThrow(String nomeCampus) {
        Optional<Campus> campusOpt = findCampus(nomeCampus);
        if (!campusOpt.isPresent()) {
            throw new EntitaNonTrovataException("Nessun Campus trovato con nome: " + nomeCampus.trim());
        }
        return campusOpt.get();
    }

    private Optional<Edificio> findEdificioInCampus(Campus campus, String nomeEdificio) {
        String target = nomeEdificio.trim();
        for (Edificio e : campus.getEdifici()) {
            if (e.getNome().equalsIgnoreCase(target)) {
                return Optional.of(e);
            }
        }
        return Optional.empty();
    }

    private Edificio getEdificioOrThrow(Campus campus, String nomeEdificio) {
        Optional<Edificio> edificioOpt = findEdificioInCampus(campus, nomeEdificio);
        if (!edificioOpt.isPresent()) {
            throw new EntitaNonTrovataException(
                    "Nessun Edificio trovato con nome '" + nomeEdificio.trim() + "' nel Campus '" + campus.getNome() + "'.");
        }
        return edificioOpt.get();
    }

    private Optional<Piano> findPianoInEdificio(Edificio edificio, String nomePiano) {
        String target = nomePiano.trim();
        for (Piano p : edificio.getPiani()) {
            if (p.getNome().equalsIgnoreCase(target)) {
                return Optional.of(p);
            }
        }
        return Optional.empty();
    }

    private Piano getPianoOrThrow(Edificio edificio, String nomePiano) {
        Optional<Piano> pianoOpt = findPianoInEdificio(edificio, nomePiano);
        if (!pianoOpt.isPresent()) {
            throw new EntitaNonTrovataException(
                    "Nessun Piano trovato con nome '" + nomePiano.trim() + "' nell'Edificio '" + edificio.getNome() + "'.");
        }
        return pianoOpt.get();
    }
}