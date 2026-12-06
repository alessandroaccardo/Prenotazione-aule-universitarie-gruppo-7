/**
 * @file Prenotazione.java
 * @brief
 * 
 * @author 
 */
package com.github.alessandroaccardo.unihub.model;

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
    
    public Prenotazione(Aula aula, Docente docente, TipoAttivita tipoAttivita, String nomeAttivita, String id, LocalDate data, LocalTime oraInizio, LocalTime oraFine, boolean ricorrenza, LocalDate dataFineRicorrenza) {
	// IMPLEMENTARE CONTROLLI
	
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