/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.github.alessandroaccardo.unihub.controller;

import com.github.alessandroaccardo.unihub.model.Prenotazione;
import com.github.alessandroaccardo.unihub.service.PrenotazioneService;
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
public class SchedaPrenotazioneControllerTest {
    
    public SchedaPrenotazioneControllerTest() {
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
     * Test of initData method, of class SchedaPrenotazioneController.
     */
    @Test
    public void testInitData() {
        System.out.println("initData");
        Prenotazione prenotazione = null;
        PrenotazioneService prenotazioneService = null;
        NavbarController navbarController = null;
        SchedaPrenotazioneController instance = new SchedaPrenotazioneController();
        instance.initData(prenotazione, prenotazioneService, navbarController);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
