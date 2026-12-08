/**
 * @file Prenotazione.java
 *
 * @brief Entità del modello di dominio rappresentante una prenotazione d'aula (BF4, UC10-UC12).
 *
 * @details Classe immutabile che modella la prenotazione di un'aula universitaria da parte di un docente per una specifica
 * attività didattica o istituzionale. Contiene le informazioni su aula, docente referente, tipologia di attività,
 * denominazione, intervallo temporale (data, ora inizio e ora fine) ed eventuale ricorsività periodica.
 * Garantisce l'invarianza dei dati attraverso controlli di validità nel costruttore e l'immutabilità dei campi.
 *
 * @see com.github.alessandroaccardo.unihub.model.Aula
 * @see com.github.alessandroaccardo.unihub.model.Docente
 * @see com.github.alessandroaccardo.unihub.model.TipoAttivita
 * @see com.github.alessandroaccardo.unihub.exception.DatiNonValidiException
 *
 * @author Alessandro Accardo, Francesca Catena, Francesco D'Amora
 */
package com.github.alessandroaccardo.unihub.model;

import com.github.alessandroaccardo.unihub.exception.DatiNonValidiException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

/**
 * @class Prenotazione
 * 
 * @brief Rappresenta una prenotazione di un'aula universitaria o scolastica.
 * 
 * @details La classe è immutabile e gestisce i dettagli di una singola prenotazione,
 * inclusi l'aula assegnata, il docente responsabile, il tipo e il nome dell'attività,
 * i riferimenti temporali e l'eventuale ricorrenza periodica.
 */
public class Prenotazione {
    private final Aula aula;
    private final Docente docente;
    private final TipoAttivita tipoAttivita;
    private final String nomeAttivita;
    private final String id;
    private final LocalDate data;
    private final LocalTime oraInizio;
    private final LocalTime oraFine;
    private final boolean ricorrente;
    private final LocalDate dataFineRicorrenza;
    
    /*  -------------------- COSTRUTTORI --------------------  */
    
    /**
     * @brief Costruttore completo della classe Prenotazione.
     * 
     * Inizializza una nuova istanza verificando la validità e la coerenza logica 
     * e temporale di tutti i parametri forniti.
     * 
     * @param aula L'aula da prenotare.
     * @param docente Il docente responsabile.
     * @param tipoAttivita La tipologia di attività.
     * @param nomeAttivita La denominazione dell'attività.
     * @param id L'identificativo univoco della prenotazione.
     * @param data La data della prenotazione (o data di inizio se ricorrente).
     * @param oraInizio L'orario di inizio.
     * @param oraFine L'orario di fine.
     * @param ricorrente True se la prenotazione è ricorrente, false altrimenti.
     * @param dataFineRicorrenza La data di fine ricorrenza (obbligatoria se ricorrente è true).
     * 
     * @throws DatiNonValidiException Se uno dei parametri obbligatori è nullo/vuoto, se oraFine non è successiva a oraInizio, o se i dati della ricorrenza sono incoerenti.
     */
    public Prenotazione(Aula aula, Docente docente, TipoAttivita tipoAttivita, String nomeAttivita, String id, LocalDate data, LocalTime oraInizio, LocalTime oraFine,
            boolean ricorrente, LocalDate dataFineRicorrenza) {
	
        if (aula == null) {
            throw new DatiNonValidiException("L'aula associata alla prenotazione non può essere nulla.");
        }
        if (docente == null) {
            throw new DatiNonValidiException("Il docente responsabile non può essere nullo.");
        }
        if (tipoAttivita == null) {
            throw new DatiNonValidiException("Il tipo di attività svolta non può essere nullo.");
        }
        if (nomeAttivita == null || nomeAttivita.trim().isEmpty()) {
            throw new DatiNonValidiException("La denominazione dell'attività non può essere vuota.");
        }
        if (id == null || id.trim().isEmpty()) {
            throw new DatiNonValidiException("L'ID univoco della prenotazione non può essere vuoto.");
        }
        if (data == null) {
            throw new DatiNonValidiException("La data della prenotazione non può essere nulla.");
        }
        if (oraInizio == null || oraFine == null) {
            throw new DatiNonValidiException("Gli orari di inizio e fine prenotazione non possono essere nulli.");
        }

        // Coerenza temporale oraria (oraFine > oraInizio)
        if (!oraFine.isAfter(oraInizio)) {
            throw new DatiNonValidiException("Orario non valido: l'ora di fine (" + oraFine + ") deve essere successiva all'ora di inizio (" + oraInizio + ").");
        }

        // Coerenza per le prenotazioni ricorrenti
        if (ricorrente) {
            if (dataFineRicorrenza == null) {
                throw new DatiNonValidiException("Per le prenotazioni ricorrenti è obbligatorio specificare la data di fine ricorsività.");
            }
            if (dataFineRicorrenza.isBefore(data)) {
                throw new DatiNonValidiException("La data di fine ricorsività (" + dataFineRicorrenza + ") non può essere precedente alla data di inizio (" + data + ").");
            }
        }
        
	this.aula = aula;
	this.docente = docente;
	this.tipoAttivita = tipoAttivita;
	this.nomeAttivita = nomeAttivita.trim();
	this.id = id.trim();
	this.data = data;
	this.oraInizio = oraInizio;
	this.oraFine = oraFine;
	this.ricorrente = ricorrente;
	this.dataFineRicorrenza = dataFineRicorrenza;
    }
    
    /**
     * @brief Costruttore per una prenotazione singola (non ricorrente).
     * 
     * @details Richiama il costruttore principale impostando automaticamente il flag 
     * di ricorrenza a false e la data di fine ricorrenza a null.
     * 
     * @param aula L'aula da prenotare.
     * @param docente Il docente responsabile.
     * @param tipoAttivita La tipologia di attività.
     * @param nomeAttivita La denominazione dell'attività.
     * @param id L'identificativo univoco della prenotazione.
     * @param data La data della prenotazione.
     * @param oraInizio L'orario di inizio.
     * @param oraFine L'orario di fine.
     * 
     * @throws DatiNonValidiException Se i parametri forniti non rispettano i vincoli di validità.
     */
    public Prenotazione(Aula aula, Docente docente, TipoAttivita tipoAttivita, String nomeAttivita, String id, LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        this(aula, docente, tipoAttivita, nomeAttivita, id, data, oraInizio, oraFine, false, null);
    }

    /*  -------------------- GETTER --------------------  */
    
    /**
     * @brief Restituisce l'aula associata alla prenotazione.
     * 
     * @return L'oggetto Aula prenotato.
     */
    public Aula getAula() {
	return aula;
    }

    /**
     * @brief Restituisce il docente responsabile della prenotazione.
     * 
     * @return L'oggetto Docente associato.
     */
    public Docente getDocente() {
	return docente;
    }

    /**
     * @brief Restituisce la tipologia dell'attività prenotata.
     * 
     * @return Il valore dell'enumerazione TipoAttivita.
     */
    public TipoAttivita getTipoAttivita() {
	return tipoAttivita;
    }

    /**
     * @brief Restituisce la denominazione dell'attività.
     * 
     * @return Una stringa contenente il nome dell'attività.
     */
    public String getNomeAttivita() {
	return nomeAttivita;
    }

    /**
     * @brief Restituisce l'identificativo univoco della prenotazione.
     * 
     * @return Una stringa rappresentante l'ID.
     */
    public String getId() {
	return id;
    }

    /**
     * @brief Restituisce la data della prenotazione.
     * 
     * @return L'oggetto LocalDate relativo alla data (o inizio ricorrenza).
     */
    public LocalDate getData() {
	return data;
    }

    /**
     * @brief Restituisce l'orario di inizio della prenotazione.
     * 
     * @return L'oggetto LocalTime di inizio.
     */
    public LocalTime getOraInizio() {
	return oraInizio;
    }

    /**
     * @brief Restituisce l'orario di fine della prenotazione.
     * 
     * @return L'oggetto LocalTime di fine.
     */
    public LocalTime getOraFine() {
	return oraFine;
    }

    /**
     * @brief Indica se la prenotazione è ricorrente.
     * 
     * @return True se la prenotazione è ricorrente, false altrimenti.
     */
    public boolean isRicorrente() {
	return ricorrente;
    }

    /**
     * @brief Restituisce la data di fine della ricorrenza.
     * 
     * @return L'oggetto LocalDate di fine ricorrenza, oppure null se non ricorrente.
     */
    public LocalDate getDataFineRicorrenza() {
	return dataFineRicorrenza;
    }
    
    /*  -------------------- OVERRIDE --------------------  */
    
    /**
     * @brief Verifica l'uguaglianza tra questa prenotazione e un altro oggetto.
     * 
     * @param o L'oggetto da confrontare con l'istanza corrente.
     * 
     * @return True se gli oggetti sono considerati uguali, false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {    // Se è l'oggetto stesso, restituisce true
            return true;
        }
        if (o == null || getClass() != o.getClass()) {  // Se è null o di classe diversa, restituisce false
            return false;
        }
        
        Prenotazione prenotazione = (Prenotazione) o;
        return id.equals(prenotazione.id);
    }

    /**
     * @brief Calcola il codice hash per la prenotazione.
     * 
     * @return Il valore intero del codice hash.
     */
    @Override
    public int hashCode() {
        return Objects.hashCode(id);    // Calcolo case-sensitive dell'hashCode
    }

    /**
     * @brief Restituisce una rappresentazione testuale della prenotazione.
     * 
     * @return Una stringa descrittiva dell'oggetto Prenotazione.
     */
    @Override
    public String toString() {
	StringBuilder sb = new StringBuilder();
        sb.append("[").append(id).append("] ")
          .append(data).append(" ").append(oraInizio).append("-").append(oraFine).append("\n")
          .append("Aula: ").append(aula.getNome()).append(" (").append(aula.getId()).append(")\n")
          .append("Docente: ").append(docente.getCognome()).append(" ").append(docente.getNome()).append("\n")
          .append(tipoAttivita).append(": ").append(nomeAttivita);

        if (ricorrente) {
            sb.append("\n[Ricorrente fino al ").append(dataFineRicorrenza).append("]");
        }
        
        return sb.toString();
    }

}
