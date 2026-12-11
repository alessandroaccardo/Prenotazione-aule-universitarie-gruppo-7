/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.github.alessandroaccardo.unihub.controller;

import com.github.alessandroaccardo.unihub.model.Aula;
import com.github.alessandroaccardo.unihub.service.AulaService;
import com.github.alessandroaccardo.unihub.service.PrenotazioneService;
import com.github.alessandroaccardo.unihub.service.StrutturaService;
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
public class AggiungiModificaAulaControllerTest {
    
    public AggiungiModificaAulaControllerTest() {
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
     * Test of initData method, of class AggiungiModificaAulaController.
     */
    @Test
    public void testInitData_4args() {
        System.out.println("initData");
        AulaService aulaService = null;
        StrutturaService strutturaService = null;
        Aula aulaDaModificare = null;
        AulaController aulaController = null;
        AggiungiModificaAulaController instance = new AggiungiModificaAulaController();
        instance.initData(aulaService, strutturaService, aulaDaModificare, aulaController);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of initData method, of class AggiungiModificaAulaController.
     */
    @Test
    public void testInitData_5args() {
        System.out.println("initData");
        AulaService aulaService = null;
        StrutturaService strutturaService = null;
        PrenotazioneService prenotazioneService = null;
        Aula aulaDaModificare = null;
        AulaController aulaController = null;
        AggiungiModificaAulaController instance = new AggiungiModificaAulaController();
        instance.initData(aulaService, strutturaService, prenotazioneService, aulaDaModificare, aulaController);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of richiediChiusuraConConferma method, of class AggiungiModificaAulaController.
     */
    @Test
    public void testRichiediChiusuraConConferma() {
        System.out.println("richiediChiusuraConConferma");
        AggiungiModificaAulaController instance = new AggiungiModificaAulaController();
        instance.richiediChiusuraConConferma();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isChiusaPerRimozioneStruttura method, of class AggiungiModificaAulaController.
     */
    @Test
    public void testIsChiusaPerRimozioneStruttura() {
        System.out.println("isChiusaPerRimozioneStruttura");
        AggiungiModificaAulaController instance = new AggiungiModificaAulaController();
        boolean expResult = false;
        boolean result = instance.isChiusaPerRimozioneStruttura();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
