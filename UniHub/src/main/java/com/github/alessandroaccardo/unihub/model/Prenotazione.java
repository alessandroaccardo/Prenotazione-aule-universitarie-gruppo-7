/**
 * @file Prenotazione.java
 * @brief
 * 
 * @author 
 */
package com.github.alessandroaccardo.unihub.model;

import com.github.alessandroaccardo.unihub.exception.DatiNonValidiException;
import java.time.LocalDate;
import java.time.LocalTime;

public class Prenotazione {
    private final Aula aula;
    private final Docente docente;
    private final TipoAttivita tipoAttivita;
    private final String nomeAttivita;
    private final String id;	// Associamo un ID univoco alla prenotazione
    private final LocalDate data;
    private final LocalTime oraInizio;
    private final LocalTime oraFine;
    private final boolean ricorrente;
    private final LocalDate dataFineRicorrenza;
    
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
    
    public Prenotazione(Aula aula, Docente docente, TipoAttivita tipoAttivita, String nomeAttivita, String id, LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        this(aula, docente, tipoAttivita, nomeAttivita, id, data, oraInizio, oraFine, false, null);
    }

    // GETTER
    
    public Aula getAula() {
	return aula;
    }

    public Docente getDocente() {
	return docente;
    }

    public TipoAttivita getTipoAttivita() {
	return tipoAttivita;
    }

    public String getNomeAttivita() {
	return nomeAttivita;
    }

    public String getId() {
	return id;
    }

    public LocalDate getData() {
	return data;
    }

    public LocalTime getOraInizio() {
	return oraInizio;
    }

    public LocalTime getOraFine() {
	return oraFine;
    }

    public boolean isRicorrente() {
	return ricorrente;
    }

    public LocalDate getDataFineRicorrenza() {
	return dataFineRicorrenza;
    }
    
    // OVERRIDE
    
    @Override
    public boolean equals(Object o) {
	// DA IMPLEMENTARE
    }

    @Override
    public int hashCode() {
	// DA IMPLEMENTARE
    }

    @Override
    public String toString() {
	// DA IMPLEMENTARE
    }
    
}