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
public class SchedaAulaControllerTest {
    
    public SchedaAulaControllerTest() {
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
     * Test of initData method, of class SchedaAulaController.
     */
    @Test
    public void testInitData() {
        System.out.println("initData");
        Aula aula = null;
        AulaService aulaService = null;
        StrutturaService strutturaService = null;
        PrenotazioneService prenotazioneService = null;
        AulaController aulaController = null;
        SchedaAulaController instance = new SchedaAulaController();
        instance.initData(aula, aulaService, strutturaService, prenotazioneService, aulaController);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
