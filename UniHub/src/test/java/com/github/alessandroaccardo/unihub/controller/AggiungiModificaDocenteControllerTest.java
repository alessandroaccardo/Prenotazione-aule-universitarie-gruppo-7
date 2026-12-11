/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.github.alessandroaccardo.unihub.controller;

import com.github.alessandroaccardo.unihub.model.Docente;
import com.github.alessandroaccardo.unihub.service.DocenteService;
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
public class AggiungiModificaDocenteControllerTest {
    
    public AggiungiModificaDocenteControllerTest() {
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
     * Test of initData method, of class AggiungiModificaDocenteController.
     */
    @Test
    public void testInitData() {
        System.out.println("initData");
        DocenteService docenteService = null;
        Docente docenteDaModificare = null;
        DocenteController docenteController = null;
        AggiungiModificaDocenteController instance = new AggiungiModificaDocenteController();
        instance.initData(docenteService, docenteDaModificare, docenteController);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of richiediChiusuraConConferma method, of class AggiungiModificaDocenteController.
     */
    @Test
    public void testRichiediChiusuraConConferma() {
        System.out.println("richiediChiusuraConConferma");
        AggiungiModificaDocenteController instance = new AggiungiModificaDocenteController();
        instance.richiediChiusuraConConferma();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
