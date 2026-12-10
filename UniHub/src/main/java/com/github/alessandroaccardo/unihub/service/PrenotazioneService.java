/**
 * @file PrenotazioneService.java
 * @brief Servizio applicativo per la gestione delle prenotazioni delle aule didattiche.
 *
 * @details Include l'inserimento (singolo e ricorrente), la cancellazione (singola, per serie o a cascata),
 * la consultazione, il filtraggio delle prenotazioni e la verifica della disponibilità di aule e docenti,
 * garantendo l'assenza di sovrapposizioni temporali e l'agibilità delle strutture.
 *
 * @see com.github.alessandroaccardo.unihub.model.Prenotazione
 * @see com.github.alessandroaccardo.unihub.model.Aula
 * @see com.github.alessandroaccardo.unihub.model.Docente
 * @see com.github.alessandroaccardo.unihub.persistence.Dao
 *
 * @author Francesca Catena, Francesco D'Amora
 */
package com.github.alessandroaccardo.unihub.service;

import com.github.alessandroaccardo.unihub.exception.*;
import com.github.alessandroaccardo.unihub.model.Aula;
import com.github.alessandroaccardo.unihub.model.Docente;
import com.github.alessandroaccardo.unihub.model.Prenotazione;
import com.github.alessandroaccardo.unihub.model.Strumentazione;
import com.github.alessandroaccardo.unihub.model.TipoAttivita;
import com.github.alessandroaccardo.unihub.persistence.Dao;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * @class PrenotazioneService
 * 
 * @brief Servizio di dominio per la gestione dell'agenda delle prenotazioni dipartimentali.
 */
public class PrenotazioneService {
    private static final String PREFIX_SERIE = "SERIE_";

    private final Dao<Prenotazione, String> prenotazioneDao;
    private final Dao<Aula, String> aulaDao;
    private final Dao<Docente, String> docenteDao;
    
    /**
     * @brief Costruttore con iniezione delle dipendenze DAO.
     *
     * @param prenotazioneDao DAO per la persistenza delle prenotazioni.
     * @param aulaDao DAO per la consultazione dell'anagrafica aule.
     * @param docenteDao DAO per la consultazione dell'anagrafica docenti.
     *
     * @throws DatiNonValidiException Se uno dei DAO forniti risulta nullo.
     */
    public PrenotazioneService(Dao<Prenotazione, String> prenotazioneDao, Dao<Aula, String> aulaDao, Dao<Docente, String> docenteDao) {
        if (prenotazioneDao == null || aulaDao == null || docenteDao == null) {
            throw new DatiNonValidiException("I DAO forniti a PrenotazioneService non possono essere nulli.");
        }
        
        this.prenotazioneDao = prenotazioneDao;
        this.aulaDao = aulaDao;
        this.docenteDao = docenteDao;
    }
    
    /**
     * @brief Registra una nuova prenotazione singola previa verifica di validità, agibilità e assenza di conflitti.
     *
     * @param idAula Codice identificativo univoco dell'aula da prenotare.
     * @param emailDocente Indirizzo e-mail istituzionale del docente richiedente.
     * @param data Data della prenotazione.
     * @param oraInizio Orario di inizio dell'attività.
     * @param oraFine Orario di termine dell'attività.
     * @param tipoAttivita Tipologia dell'attività didattica o istituzionale.
     * @param denominazione Titolo o descrizione dell'attività.
     *
     * @return L'oggetto Prenotazione creato e salvato in archivio.
     *
     * @throws OperatoreNonAutenticatoException Se l'operatore non è autenticato.
     * @throws DatiNonValidiException Se uno o più parametri risultano nulli, vuoti o incoerenti.
     * @throws PrenotazioneScadutaException Se la data e l'ora di inizio si collocano nel passato.
     * @throws EntitaNonTrovataException Se l'aula o il docente specificati non esistono in archivio.
     * @throws AulaInagibileException Se l'aula selezionata risulta non agibile.
     * @throws SovrapposizioneOrariaException Se l'aula o il docente sono già impegnati nella fascia oraria indicata.
     */
    public Prenotazione addPrenotazioneSingola(String idAula, String emailDocente, LocalDate data, LocalTime oraInizio,
            LocalTime oraFine, String tipoAttivita, String denominazione) {
        OperatoreService.getInstance().verificaAutenticazione();
        checkParametriInput(idAula, emailDocente, data, oraInizio, oraFine, tipoAttivita, denominazione);
        checkInizioNonNelPassato(data, oraInizio);

        if (data.getDayOfWeek() == DayOfWeek.SUNDAY || isGiornoFestivo(data)) {
            throw new DatiNonValidiException("Non è possibile effettuare prenotazioni di domenica o nei giorni festivi.");
        }

        TipoAttivita tipo = parseTipoAttivita(tipoAttivita);
        Aula aula = findAndCheckAula(idAula);
        Docente docente = findAndCheckDocente(emailDocente);

        checkAssenzaSovrapposizioni(aula.getId(), docente.getEmail(), data, oraInizio, oraFine, null);

        String idGenerato = "PREN_" + UUID.randomUUID().toString();
        Prenotazione nuova = new Prenotazione(
                aula,
                docente,
                tipo,
                denominazione.trim(),
                idGenerato,
                data,
                oraInizio,
                oraFine
        );

        prenotazioneDao.save(nuova);
        return nuova;
    }
    
    /**
     * @brief Registra una serie di prenotazioni ricorrenti settimanali in un intervallo di date.
     *
     * @param codiceAula Codice identificativo univoco dell'aula da prenotare.
     * @param emailDocente Indirizzo e-mail istituzionale del docente richiedente.
     * @param dataInizio Data della prima occorrenza della serie.
     * @param dataTermine Data limite entro cui generare le occorrenze settimanali.
     * @param oraInizio Orario di inizio di ciascuna occorrenza.
     * @param oraFine Orario di termine di ciascuna occorrenza.
     * @param tipoAttivita Tipologia dell'attività didattica o istituzionale.
     * @param denominazione Titolo o descrizione dell'attività ricorrente.
     *
     * @return Lista delle prenotazioni generate e salvate per la serie ricorrente.
     *
     * @throws OperatoreNonAutenticatoException Se l'operatore non è autenticato.
     * @throws DatiNonValidiException Se i parametri o l'intervallo temporale non sono validi.
     * @throws PrenotazioneScadutaException Se la data e l'ora di inizio si collocano nel passato.
     * @throws EntitaNonTrovataException Se l'aula o il docente non esistono in archivio.
     * @throws AulaInagibileException Se l'aula selezionata risulta non agibile.
     */
    public List<Prenotazione> addPrenotazioneRicorrente(String codiceAula, String emailDocente, LocalDate dataInizio,
            LocalDate dataTermine, LocalTime oraInizio, LocalTime oraFine, String tipoAttivita, String denominazione) {
        OperatoreService.getInstance().verificaAutenticazione();
        checkParametriInput(codiceAula, emailDocente, dataInizio, oraInizio, oraFine, tipoAttivita, denominazione);

        if (dataTermine == null) {
            throw new DatiNonValidiException("La data di termine della ricorrenza non può essere nulla.");
        }
        if (dataTermine.isBefore(dataInizio)) {
            throw new DatiNonValidiException("La data di termine ricorrenza non può essere precedente alla data di inizio.");
        }

        checkInizioNonNelPassato(dataInizio, oraInizio);

        TipoAttivita tipo = parseTipoAttivita(tipoAttivita);
        Aula aula = findAndCheckAula(codiceAula);
        Docente docente = findAndCheckDocente(emailDocente);

        String serieToken = UUID.randomUUID().toString();
        List<Prenotazione> create = new ArrayList<>();
        LocalDate dataCorrente = dataInizio;
        int indice = 1;

        while (!dataCorrente.isAfter(dataTermine)) {
            boolean giornoNonValido = dataCorrente.getDayOfWeek() == DayOfWeek.SUNDAY
                    || isGiornoFestivo(dataCorrente);

            if (!giornoNonValido && !hasSovrapposizione(aula.getId(), docente.getEmail(), dataCorrente, oraInizio, oraFine, null)) {
                String idOccorrenza = PREFIX_SERIE + serieToken + "_" + indice;
                Prenotazione occorrenza = new Prenotazione(
                        aula,
                        docente,
                        tipo,
                        denominazione.trim(),
                        idOccorrenza,
                        dataCorrente,
                        oraInizio,
                        oraFine,
                        true,
                        dataTermine
                );
                prenotazioneDao.save(occorrenza);
                create.add(occorrenza);
                indice++;
            }
            dataCorrente = dataCorrente.plusWeeks(1);
        }

        if (create.isEmpty()) {
            throw new SovrapposizioneOrariaException("Impossibile creare la serie ricorrente: tutte le date nell'intervallo risultano già occupate o festive.");
        }

        return create;
    }
    
    /**
     * @brief Rimuove una singola prenotazione dall'archivio tramite il suo identificativo univoco.
     *
     * @param idPrenotazione Identificativo univoco della prenotazione da eliminare.
     *
     * @throws OperatoreNonAutenticatoException Se l'operatore non è autenticato.
     * @throws EntitaNonTrovataException Se la prenotazione non risulta presente in archivio.
     */
    public void removePrenotazioneSingola(String idPrenotazione) {
        OperatoreService.getInstance().verificaAutenticazione();

        if (idPrenotazione == null || idPrenotazione.trim().isEmpty()) {
            throw new DatiNonValidiException("L'ID della prenotazione da eliminare non può essere nullo o vuoto.");
        }

        String idTarget = idPrenotazione.trim();
        Optional<Prenotazione> trovata = prenotazioneDao.findById(idTarget);
        if (!trovata.isPresent()) {
            throw new EntitaNonTrovataException("Nessuna prenotazione trovata con ID: " + idTarget);
        }

        prenotazioneDao.delete(trovata.get().getId());
    }
    
    /**
     * @brief Rimuove tutte le prenotazioni appartenenti a una specifica serie ricorrente.
     *
     * @param idSerieRicorrente Identificativo univoco della serie ricorrente da eliminare.
     *
     * @throws OperatoreNonAutenticatoException Se l'operatore non è autenticato.
     * @throws EntitaNonTrovataException Se non esiste alcuna prenotazione associata alla serie indicata.
     */
    public void removePrenotazioneRicorrente(String idSerieRicorrente) {
        OperatoreService.getInstance().verificaAutenticazione();

        if (idSerieRicorrente == null || idSerieRicorrente.trim().isEmpty()) {
            throw new DatiNonValidiException("L'identificativo della serie ricorrente non può essere nullo o vuoto.");
        }

        String chiaveSerie = estraiChiaveSerie(idSerieRicorrente.trim());
        List<Prenotazione> tutte = prenotazioneDao.findAll();
        List<Prenotazione> daEliminare = new ArrayList<>();

        for (Prenotazione p : tutte) {
            if (!p.isRicorrente()) {
                continue;
            }
            if (p.getId().equalsIgnoreCase(chiaveSerie)
                    || p.getId().startsWith(chiaveSerie + "_")
                    || p.getId().contains(chiaveSerie)) {
                daEliminare.add(p);
            }
        }

        if (daEliminare.isEmpty()) {
            throw new EntitaNonTrovataException("Nessuna serie ricorrente trovata per l'identificativo: " + idSerieRicorrente);
        }

        for (Prenotazione p : daEliminare) {
            prenotazioneDao.delete(p.getId());
        }
    }
    
    /**
     * @brief Elimina a cascata tutte le prenotazioni associate a una determinata aula.
     *
     * @param idAula Codice identificativo univoco dell'aula.
     */
    public void removePrenotazioniPerAula(String idAula) {
        if (idAula == null || idAula.trim().isEmpty()) {
            return;
        }
        String target = idAula.trim();
        for (Prenotazione p : prenotazioneDao.findAll()) {
            if (p.getAula() != null && p.getAula().getId().equalsIgnoreCase(target)) {
                prenotazioneDao.delete(p.getId());
            }
        }
    }
    
    /**
     * @brief Elimina a cascata tutte le prenotazioni intestate a un determinato docente.
     *
     * @param emailDocente Indirizzo e-mail istituzionale del docente.
     */
    public void removePrenotazioniPerDocente(String emailDocente) {
        if (emailDocente == null || emailDocente.trim().isEmpty()) {
            return;
        }
        String target = emailDocente.trim();
        for (Prenotazione p : prenotazioneDao.findAll()) {
            if (p.getDocente() != null && p.getDocente().getEmail().equalsIgnoreCase(target)) {
                prenotazioneDao.delete(p.getId());
            }
        }
    }
    
    /**
     * @brief Restituisce l'elenco completo delle prenotazioni ordinato cronologicamente.
     *
     * @return Lista ordinata di tutte le prenotazioni registrate.
     */
    public List<Prenotazione> getTuttePrenotazioniOrdinate() {
        List<Prenotazione> lista = new ArrayList<>(prenotazioneDao.findAll());
        lista.sort(Comparator.comparing(Prenotazione::getData)
                .thenComparing(Prenotazione::getOraInizio)
                .thenComparing(Prenotazione::getOraFine));
        return lista;
    }
    
    /**
     * @brief Ricerca e filtra le prenotazioni in base ad aula, docente, data e fascia oraria.
     *
     * @param idAula Codice dell'aula (opzionale, null per ignorare il filtro).
     * @param emailDocente E-mail del docente (opzionale, null per ignorare il filtro).
     * @param data Data specifica (opzionale, null per ignorare il filtro).
     * @param oraInizio Orario di inizio della fascia da filtrare (opzionale, null per ignorare).
     * @param oraFine Orario di fine della fascia da filtrare (opzionale, null per ignorare).
     *
     * @return Lista delle prenotazioni che soddisfano i criteri impostati.
     */
    public List<Prenotazione> findAndFilterPrenotazioni(String idAula, String emailDocente, LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        List<Prenotazione> risultati = new ArrayList<>();

        String aulaFiltro = (idAula != null && !idAula.trim().isEmpty()) ? idAula.trim().toLowerCase() : null;
        String docenteFiltro = (emailDocente != null && !emailDocente.trim().isEmpty()) ? emailDocente.trim().toLowerCase() : null;

        for (Prenotazione p : getTuttePrenotazioniOrdinate()) {
            if (aulaFiltro != null) {
                boolean matchId = p.getAula() != null && p.getAula().getId().toLowerCase().contains(aulaFiltro);
                boolean matchNome = p.getAula() != null && p.getAula().getNome().toLowerCase().contains(aulaFiltro);
                if (!matchId && !matchNome) {
                    continue;
                }
            }
            if (docenteFiltro != null) {
                boolean matchEmail = p.getDocente() != null && p.getDocente().getEmail().toLowerCase().contains(docenteFiltro);
                boolean matchCognome = p.getDocente() != null && p.getDocente().getCognome().toLowerCase().contains(docenteFiltro);
                if (!matchEmail && !matchCognome) {
                    continue;
                }
            }
            if (data != null && !p.getData().equals(data)) {
                continue;
            }
            if (oraInizio != null && oraFine != null) {
                if (!isFasceSovrapposte(p.getOraInizio(), p.getOraFine(), oraInizio, oraFine)) {
                    continue;
                }
            } else if (oraInizio != null) {
                if (!p.getOraFine().isAfter(oraInizio)) {
                    continue;
                }
            } else if (oraFine != null) {
                if (!p.getOraInizio().isBefore(oraFine)) {
                    continue;
                }
            }
            risultati.add(p);
        }

        return risultati;
    }
    
    /**
     * @brief Individua le aule agibili, libere nella fascia oraria indicata e conformi ai requisiti strutturali.
     *
     * @param data Data della richiesta.
     * @param oraInizio Orario di inizio richiesto.
     * @param oraFine Orario di termine richiesto.
     * @param capienzaMinima Capienza minima necessaria (0 o negativo per ignorare).
     * @param strumentazioniRichieste Insieme delle dotazioni strumentali richieste (opzionale, null o vuoto per ignorare).
     *
     * @return Lista delle aule disponibili che soddisfano tutti i requisiti.
     */
    public List<Aula> findAuleLibere(LocalDate data, LocalTime oraInizio, LocalTime oraFine, int capienzaMinima, Set<Strumentazione> strumentazioniRichieste) {
        if (data == null || oraInizio == null || oraFine == null || !oraFine.isAfter(oraInizio)) {
            throw new DatiNonValidiException("Data e fascia oraria valide sono obbligatorie per verificare la disponibilità delle aule.");
        }

        List<Aula> auleLibere = new ArrayList<>();
        List<Prenotazione> tuttePrenotazioni = prenotazioneDao.findAll();

        for (Aula a : aulaDao.findAll()) {
            if (!a.isAgibile()) {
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

            boolean occupata = false;
            for (Prenotazione p : tuttePrenotazioni) {
                if (p.getData().equals(data)
                        && p.getAula() != null
                        && p.getAula().getId().equalsIgnoreCase(a.getId())
                        && isFasceSovrapposte(p.getOraInizio(), p.getOraFine(), oraInizio, oraFine)) {
                    occupata = true;
                    break;
                }
            }

            if (!occupata) {
                auleLibere.add(a);
            }
        }

        auleLibere.sort(Comparator.comparing(Aula::getNome, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Aula::getId, String.CASE_INSENSITIVE_ORDER));
        return auleLibere;
    }
    
    /**
     * @brief Individua i docenti liberi nella fascia oraria indicata, filtrando opzionalmente per testo.
     *
     * @param data Data della richiesta.
     * @param oraInizio Orario di inizio richiesto.
     * @param oraFine Orario di termine richiesto.
     * @param testoRicerca Filtro testuale su nome, cognome o e-mail (opzionale, null o vuoto per ignorare).
     *
     * @return Lista dei docenti disponibili nella fascia oraria specificata.
     */
    public List<Docente> findDocentiDisponibili(LocalDate data, LocalTime oraInizio, LocalTime oraFine, String testoRicerca) {
        if (data == null || oraInizio == null || oraFine == null || !oraFine.isAfter(oraInizio)) {
            throw new DatiNonValidiException("Data e fascia oraria valide sono obbligatorie per verificare la disponibilità dei docenti.");
        }

        String filtro = (testoRicerca != null && !testoRicerca.trim().isEmpty()) ? testoRicerca.trim().toLowerCase() : null;
        List<Docente> disponibili = new ArrayList<>();
        List<Prenotazione> tuttePrenotazioni = prenotazioneDao.findAll();

        for (Docente d : docenteDao.findAll()) {
            if (filtro != null) {
                boolean matchNome = d.getNome() != null && d.getNome().toLowerCase().contains(filtro);
                boolean matchCognome = d.getCognome() != null && d.getCognome().toLowerCase().contains(filtro);
                boolean matchEmail = d.getEmail() != null && d.getEmail().toLowerCase().contains(filtro);
                if (!matchNome && !matchCognome && !matchEmail) {
                    continue;
                }
            }

            boolean impegnato = false;
            for (Prenotazione p : tuttePrenotazioni) {
                if (p.getData().equals(data)
                        && p.getDocente() != null
                        && p.getDocente().getEmail().equalsIgnoreCase(d.getEmail())
                        && isFasceSovrapposte(p.getOraInizio(), p.getOraFine(), oraInizio, oraFine)) {
                    impegnato = true;
                    break;
                }
            }

            if (!impegnato) {
                disponibili.add(d);
            }
        }

        disponibili.sort(Comparator.comparing(Docente::getCognome, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Docente::getNome, String.CASE_INSENSITIVE_ORDER));
        return disponibili;
    }

    /**
     * @brief Verifica se la data indicata corrisponde a una festività nazionale fissa o mobile (Pasqua e Pasquetta).
     *
     * @param day Data da verificare.
     * @return true se la data è un giorno festivo; false altrimenti.
     */
    public boolean isGiornoFestivo(LocalDate day) {
        if (day == null) {
            return false;
        }
        int m = day.getMonthValue();
        int d = day.getDayOfMonth();
        boolean fisso = (m == 1 && d == 1) || (m == 1 && d == 6)
                || (m == 4 && d == 25) || (m == 5 && d == 1)
                || (m == 6 && d == 2) || (m == 8 && d == 15)
                || (m == 11 && d == 1) || (m == 12 && d == 8)
                || (m == 12 && d == 25) || (m == 12 && d == 26);
        if (fisso) {
            return true;
        }
        LocalDate pasqua = calcolaPasqua(day.getYear());
        return day.equals(pasqua) || day.equals(pasqua.plusDays(1));
    }
    
    // METODI PRIVATI
    
    /**
     * @brief Verifica la validità formale e la coerenza logica dei parametri di una prenotazione.
     */
    private void checkParametriInput(String idAula, String emailDocente, LocalDate data, LocalTime oraInizio, LocalTime oraFine, String tipoAttivita, String denominazione)
            throws DatiNonValidiException {
        if (idAula == null || idAula.trim().isEmpty()) {
            throw new DatiNonValidiException("Il codice dell'aula non può essere nullo o vuoto.");
        }
        if (emailDocente == null || emailDocente.trim().isEmpty()) {
            throw new DatiNonValidiException("L'e-mail del docente non può essere nulla o vuota.");
        }
        if (data == null) {
            throw new DatiNonValidiException("La data della prenotazione non può essere nulla.");
        }
        if (oraInizio == null || oraFine == null) {
            throw new DatiNonValidiException("Gli orari di inizio e fine prenotazione non possono essere nulli.");
        }
        if (!oraFine.isAfter(oraInizio)) {
            throw new DatiNonValidiException("L'orario di fine deve essere strettamente successivo all'orario di inizio.");
        }
        if (tipoAttivita == null || tipoAttivita.trim().isEmpty()) {
            throw new DatiNonValidiException("La tipologia di attività non può essere nulla o vuota.");
        }
        if (denominazione == null || denominazione.trim().isEmpty()) {
            throw new DatiNonValidiException("La denominazione dell'attività non può essere nulla o vuota.");
        }
    }
    
    /**
     * @brief Verifica che la data e l'orario di inizio della prenotazione non siano nel passato.
     *
     * @param data Data della prenotazione.
     * @param oraInizio Orario di inizio della prenotazione.
     *
     * @throws PrenotazioneScadutaException Se l'istante di inizio è precedente al momento attuale.
     */
    private void checkInizioNonNelPassato(LocalDate data, LocalTime oraInizio) throws PrenotazioneScadutaException {
        LocalDateTime inizioPrenotazione = LocalDateTime.of(data, oraInizio);
        if (inizioPrenotazione.isBefore(LocalDateTime.now())) {
            throw new PrenotazioneScadutaException("Non è possibile prenotare una data o una fascia oraria già trascorsa.");
        }
    }
    
    /**
     * @brief Recupera l'aula dall'archivio verificandone l'esistenza e l'agibilità.
     *
     * @param idAula Codice identificativo dell'aula.
     *
     * @return L'oggetto Aula corrispondente.
     *
     * @throws EntitaNonTrovataException Se l'aula non esiste in archivio.
     * @throws AulaInagibileException Se l'aula risulta non agibile.
     */
    private Aula findAndCheckAula(String idAula) throws EntitaNonTrovataException, AulaInagibileException {
        String idTarget = idAula.trim();
        Optional<Aula> aulaOpt = aulaDao.findById(idTarget);
        if (!aulaOpt.isPresent()) {
            for (Aula a : aulaDao.findAll()) {
                if (a.getId().equalsIgnoreCase(idTarget)) {
                    aulaOpt = Optional.of(a);
                    break;
                }
            }
        }
        if (!aulaOpt.isPresent()) {
            throw new EntitaNonTrovataException("Nessuna aula trovata con codice: " + idTarget);
        }

        Aula aula = aulaOpt.get();
        if (!aula.isAgibile()) {
            throw new AulaInagibileException("L'aula '" + aula.getNome() + "' (" + aula.getId() + ") risulta attualmente non agibile.");
        }
        return aula;
    }
    
    /**
     * @brief Recupera il docente dall'archivio verificandone l'esistenza.
     *
     * @param emailDocente Indirizzo e-mail istituzionale del docente.
     *
     * @return L'oggetto Docente corrispondente.
     *
     * @throws EntitaNonTrovataException Se il docente non esiste in archivio.
     */
    private Docente findAndCheckDocente(String emailDocente) throws EntitaNonTrovataException {
        String emailTarget = emailDocente.trim().toLowerCase();
        Optional<Docente> docenteOpt = docenteDao.findById(emailTarget);
        if (!docenteOpt.isPresent()) {
            for (Docente d : docenteDao.findAll()) {
                if (d.getEmail().equalsIgnoreCase(emailTarget)) {
                    docenteOpt = Optional.of(d);
                    break;
                }
            }
        }
        if (!docenteOpt.isPresent()) {
            throw new EntitaNonTrovataException("Nessun docente trovato con e-mail: " + emailTarget);
        }
        return docenteOpt.get();
    }
    
    /**
     * @brief Verifica che non vi siano sovrapposizioni orarie né per l'aula né per il docente.
     *
     * @param codiceAula Codice dell'aula da verificare.
     * @param emailDocente E-mail del docente da verificare.
     * @param data Data della prenotazione.
     * @param oraInizio Orario di inizio.
     * @param oraFine Orario di fine.
     * @param idPrenotazioneEsclusa Eventuale ID prenotazione da escludere dal controllo (null se nuova inserzione).
     *
     * @throws SovrapposizioneOrariaException Se viene rilevato un conflitto orario per aula o docente.
     */
    private void checkAssenzaSovrapposizioni(String codiceAula, String emailDocente, LocalDate data, LocalTime oraInizio, LocalTime oraFine, String idPrenotazioneEsclusa)
            throws SovrapposizioneOrariaException {
        if (hasSovrapposizione(codiceAula, emailDocente, data, oraInizio, oraFine, idPrenotazioneEsclusa)) {
            throw new SovrapposizioneOrariaException("Sovrapposizione oraria rilevata in data " + data + " (" + oraInizio + " - " + oraFine + ") per aula o docente.");
        }
    }
    
    /**
     * @brief Controlla se esiste almeno una prenotazione in conflitto per aula o docente nella fascia specificata.
     *
     * @param codiceAula Codice dell'aula.
     * @param emailDocente E-mail del docente.
     * @param data Data da verificare.
     * @param oraInizio Orario di inizio.
     * @param oraFine Orario di fine.
     * @param idPrenotazioneEsclusa Eventuale ID prenotazione da escludere dal controllo.
     *
     * @return true se esiste una sovrapposizione; false altrimenti.
     */
    private boolean hasSovrapposizione(String codiceAula, String emailDocente, LocalDate data, LocalTime oraInizio, LocalTime oraFine, String idPrenotazioneEsclusa) {
        for (Prenotazione p : prenotazioneDao.findAll()) {
            if (idPrenotazioneEsclusa != null && p.getId().equalsIgnoreCase(idPrenotazioneEsclusa)) {
                continue;
            }
            if (!p.getData().equals(data)) {
                continue;
            }
            if (!isFasceSovrapposte(p.getOraInizio(), p.getOraFine(), oraInizio, oraFine)) {
                continue;
            }

            boolean stessaAula = p.getAula() != null && p.getAula().getId().equalsIgnoreCase(codiceAula);
            boolean stessoDocente = p.getDocente() != null && p.getDocente().getEmail().equalsIgnoreCase(emailDocente);

            if (stessaAula || stessoDocente) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * @brief Determina se due intervalli orari si sovrappongono.
     *
     * @param inizio1 Orario di inizio del primo intervallo.
     * @param fine1 Orario di fine del primo intervallo.
     * @param inizio2 Orario di inizio del secondo intervallo.
     * @param fine2 Orario di fine del secondo intervallo.
     *
     * @return true se gli intervalli hanno almeno un istante in comune; false altrimenti.
     */
    private boolean isFasceSovrapposte(LocalTime inizio1, LocalTime fine1, LocalTime inizio2, LocalTime fine2) {
        return inizio1.isBefore(fine2) && fine1.isAfter(inizio2);
    }

    /**
     * @brief Converte la stringa della tipologia attività nella corrispondente costante TipoAttivita.
     */
    private TipoAttivita parseTipoAttivita(String tipoAttivita) {
        String valore = tipoAttivita.trim();
        for (TipoAttivita t : TipoAttivita.values()) {
            if (t.name().equalsIgnoreCase(valore) || t.getAttivita().equalsIgnoreCase(valore)) {
                return t;
            }
        }
        throw new DatiNonValidiException("Tipologia di attività non valida: " + tipoAttivita);
    }

    /**
     * @brief Normalizza l'identificativo comune della serie ricorrente a partire dall'ID della serie o di una sua occorrenza.
     */
    private String estraiChiaveSerie(String idInput) {
        if (idInput.startsWith(PREFIX_SERIE)) {
            int ultimoUnderscore = idInput.lastIndexOf('_');
            if (ultimoUnderscore > PREFIX_SERIE.length()) {
                return idInput.substring(0, ultimoUnderscore);
            }
        }
        return idInput;
    }

    /**
     * @brief Calcola la data della domenica di Pasqua per l'anno specificato (algoritmo gregoriano).
     */
    private LocalDate calcolaPasqua(int anno) {
        int a = anno % 19;
        int b = anno / 100;
        int c = anno % 100;
        int d = b / 4;
        int e = b % 4;
        int f = (b + 8) / 25;
        int n = (b - f + 1) / 3;
        int h = (19 * a + b - d - n + 15) % 30;
        int i = c / 4;
        int k = c % 4;
        int l = (32 + 2 * e + 2 * i - h - k) % 7;
        int m = (a + 11 * h + 22 * l) / 451;
        int giorno = ((h + l - 7 * m + 114) % 31) + 1;
        int mese = (h + l - 7 * m + 114) / 31;
        return LocalDate.of(anno, mese, giorno);
    }
    
}