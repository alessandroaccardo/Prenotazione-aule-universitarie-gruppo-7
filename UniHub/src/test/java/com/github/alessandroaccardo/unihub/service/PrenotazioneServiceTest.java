/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.github.alessandroaccardo.unihub.service;

import com.github.alessandroaccardo.unihub.model.Aula;
import com.github.alessandroaccardo.unihub.model.Docente;
import com.github.alessandroaccardo.unihub.model.Prenotazione;
import com.github.alessandroaccardo.unihub.model.Strumentazione;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author alessandro
 */
public class PrenotazioneServiceTest {
    
    public PrenotazioneServiceTest() {
    }
    
    @BeforeAll
    public static void setUpClass() {
    }
    
    @AfterAll
    public static void tearDownClass() {
    }
    
    @BeforeEach
    public void setUp() {
    }
    
    @AfterEach
    public void tearDown() {
    }

    /**
     * Test of addPrenotazioneSingola method, of class PrenotazioneService.
     */
    @Test
    public void testAddPrenotazioneSingola() {
        System.out.println("addPrenotazioneSingola");
        String idAula = "";
        String emailDocente = "";
        LocalDate data = null;
        LocalTime oraInizio = null;
        LocalTime oraFine = null;
        String tipoAttivita = "";
        String denominazione = "";
        PrenotazioneService instance = null;
        Prenotazione expResult = null;
        Prenotazione result = instance.addPrenotazioneSingola(idAula, emailDocente, data, oraInizio, oraFine, tipoAttivita, denominazione);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of addPrenotazioneRicorrente method, of class PrenotazioneService.
     */
    @Test
    public void testAddPrenotazioneRicorrente() {
        System.out.println("addPrenotazioneRicorrente");
        String codiceAula = "";
        String emailDocente = "";
        LocalDate dataInizio = null;
        LocalDate dataTermine = null;
        LocalTime oraInizio = null;
        LocalTime oraFine = null;
        String tipoAttivita = "";
        String denominazione = "";
        PrenotazioneService instance = null;
        List<Prenotazione> expResult = null;
        List<Prenotazione> result = instance.addPrenotazioneRicorrente(codiceAula, emailDocente, dataInizio, dataTermine, oraInizio, oraFine, tipoAttivita, denominazione);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of removePrenotazioneSingola method, of class PrenotazioneService.
     */
    @Test
    public void testRemovePrenotazioneSingola() {
        System.out.println("removePrenotazioneSingola");
        String idPrenotazione = "";
        PrenotazioneService instance = null;
        instance.removePrenotazioneSingola(idPrenotazione);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of removePrenotazioneRicorrente method, of class PrenotazioneService.
     */
    @Test
    public void testRemovePrenotazioneRicorrente() {
        System.out.println("removePrenotazioneRicorrente");
        String idSerieRicorrente = "";
        PrenotazioneService instance = null;
        instance.removePrenotazioneRicorrente(idSerieRicorrente);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of removePrenotazioniPerAula method, of class PrenotazioneService.
     */
    @Test
    public void testRemovePrenotazioniPerAula() {
        System.out.println("removePrenotazioniPerAula");
        String idAula = "";
        PrenotazioneService instance = null;
        instance.removePrenotazioniPerAula(idAula);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of removePrenotazioniPerDocente method, of class PrenotazioneService.
     */
    @Test
    public void testRemovePrenotazioniPerDocente() {
        System.out.println("removePrenotazioniPerDocente");
        String emailDocente = "";
        PrenotazioneService instance = null;
        instance.removePrenotazioniPerDocente(emailDocente);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getTuttePrenotazioniOrdinate method, of class PrenotazioneService.
     */
    @Test
    public void testGetTuttePrenotazioniOrdinate() {
        System.out.println("getTuttePrenotazioniOrdinate");
        PrenotazioneService instance = null;
        List<Prenotazione> expResult = null;
        List<Prenotazione> result = instance.getTuttePrenotazioniOrdinate();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of findAndFilterPrenotazioni method, of class PrenotazioneService.
     */
    @Test
    public void testFindAndFilterPrenotazioni() {
        System.out.println("findAndFilterPrenotazioni");
        String idAula = "";
        String emailDocente = "";
        LocalDate data = null;
        LocalTime oraInizio = null;
        LocalTime oraFine = null;
        PrenotazioneService instance = null;
        List<Prenotazione> expResult = null;
        List<Prenotazione> result = instance.findAndFilterPrenotazioni(idAula, emailDocente, data, oraInizio, oraFine);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of findAuleLibere method, of class PrenotazioneService.
     */
    @Test
    public void testFindAuleLibere() {
        System.out.println("findAuleLibere");
        LocalDate data = null;
        LocalTime oraInizio = null;
        LocalTime oraFine = null;
        int capienzaMinima = 0;
        Set<Strumentazione> strumentazioniRichieste = null;
        PrenotazioneService instance = null;
        List<Aula> expResult = null;
        List<Aula> result = instance.findAuleLibere(data, oraInizio, oraFine, capienzaMinima, strumentazioniRichieste);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of findDocentiDisponibili method, of class PrenotazioneService.
     */
    @Test
    public void testFindDocentiDisponibili() {
        System.out.println("findDocentiDisponibili");
        LocalDate data = null;
        LocalTime oraInizio = null;
        LocalTime oraFine = null;
        String testoRicerca = "";
        PrenotazioneService instance = null;
        List<Docente> expResult = null;
        List<Docente> result = instance.findDocentiDisponibili(data, oraInizio, oraFine, testoRicerca);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isGiornoFestivo method, of class PrenotazioneService.
     */
    @Test
    public void testIsGiornoFestivo() {
        System.out.println("isGiornoFestivo");
        LocalDate day = null;
        PrenotazioneService instance = null;
        boolean expResult = false;
        boolean result = instance.isGiornoFestivo(day);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
