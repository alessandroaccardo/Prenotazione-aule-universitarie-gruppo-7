/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.github.alessandroaccardo.unihub.service;

import com.github.alessandroaccardo.unihub.exception.*;
import com.github.alessandroaccardo.unihub.model.Aula;
import com.github.alessandroaccardo.unihub.model.Docente;
import com.github.alessandroaccardo.unihub.model.Prenotazione;
import com.github.alessandroaccardo.unihub.model.Strumentazione;
import com.github.alessandroaccardo.unihub.model.TipoAttivita;
import com.github.alessandroaccardo.unihub.persistence.Dao;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

public class PrenotazioneService {
    private final Dao<Prenotazione, String> prenotazioneDao;
    private final Dao<Aula, String> aulaDao;
    private final Dao<Docente, String> docenteDao;
    
    public PrenotazioneService(Dao<Prenotazione, String> prenotazioneDao, Dao<Aula,String> aulaDao, Dao<Docente, String> docenteDao) {
	if (prenotazioneDao == null || aulaDao == null || docenteDao == null) {
	    throw new DatiNonValidiException("I DAO forniti a PrenotazioneService non possono essere nulli.");
	}
	
	this.prenotazioneDao = prenotazioneDao;
	this.aulaDao = aulaDao;
	this.docenteDao = docenteDao;
    }
    
    public Prenotazione addPrenotazioneSingola(String idAula, String emailDocente, LocalDate data, LocalTime oraInizio,
	    LocalTime oraFine, String tipoAttivita, String denominazione)
	    throws OperatoreNonAutenticatoException, DatiNonValidiException, PrenotazioneScadutaException, EntitaNonTrovataException,
	    AulaInagibileException, SovrapposizioneOrariaException {
	// DA IMPLEMENTARE
    }
    
    public List<Prenotazione> addPrenotazioneRicorrente(String codiceAula, String emailDocente, LocalDate dataInizio,
            LocalDate dataTermine, LocalTime oraInizio, LocalTime oraFine, String tipoAttivita, String denominazione)
            throws OperatoreNonAutenticatoException, DatiNonValidiException, PrenotazioneScadutaException,
            EntitaNonTrovataException,AulaInagibileException {
        // DA IMPLEMENTARE
    }
    
    public void removePrenotazioneSingola(String idPrenotazione) throws OperatoreNonAutenticatoException, EntitaNonTrovataException {
        // DA IMPLEMENTARE
    }
    
    public void removePrenotazioneRicorrente(String idSerieRicorrente) throws OperatoreNonAutenticatoException, EntitaNonTrovataException {
        // DA IMPLEMENTARE
    }
    
    public void removePrenotazioniPerAula(String idAula) {
        // DA IMPLEMENTARE
    }
    
    public void removePrenotazioniPerDocente(String emailDocente) {
        // DA IMPLEMENTARE
    }
    
    public List<Prenotazione> getTuttePrenotazioniOrdinate() {
        // DA IMPLEMENTARE
    }
    
    public List<Prenotazione> findAndFilterPrenotazioni(String idAula, String emailDocente, LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        // DA IMPLEMENTARE
    }
    
    public List<Aula> findAuleLibere(LocalDate data, LocalTime oraInizio, LocalTime oraFine, int capienzaMinima, Set<Strumentazione> strumentazioniRichieste) {
        // DA IMPLEMENTARE
    }
    
    public List<Docente> findDocentiDisponibili(LocalDate data, LocalTime oraInizio, LocalTime oraFine, String testoRicerca) {
        // DA IMPLEMENTARE
    }
    
    // METODI PRIVATI
    
    private void checkParametriInput(String idAula, String emailDocente, LocalDate data, LocalTime oraInizio, LocalTime oraFine, String tipoAttivita, String denominazione)
            throws DatiNonValidiException {
        // DA IMPLEMENTARE
    }
    
    private void checkInizioNonNelPassato(LocalDate data, LocalTime oraInizio) throws PrenotazioneScadutaException {
        // DA IMPLEMENTARE
    }
    
    private Aula findAndCheckAula(String idAula) throws EntitaNonTrovataException, AulaInagibileException {
        // DA IMPLEMENTARE
    }
    
    private Docente findAndCheckDocente(String emailDocente) throws EntitaNonTrovataException {
        // DA IMPLEMENTARE
    }
    
    private void checkAssenzaSovrapposizioni(String codiceAula, String emailDocente, LocalDate data, LocalTime oraInizio, LocalTime oraFine, String idPrenotazioneEsclusa)
            throws SovrapposizioneOrariaException {
        // DA IMPLEMENTARE
    }
    
    private boolean hasSovrapposizione(String codiceAula, String emailDocente, LocalDate data, LocalTime oraInizio, LocalTime oraFine, String idPrenotazioneEsclusa) {
        // DA IMPLEMENTARE
    }
    
    private boolean isFasceSovrapposte(LocalTime inizio1, LocalTime fine1, LocalTime inizio2, LocalTime fine2) {
        // DA IMPLEMENTARE
    }
    
}
