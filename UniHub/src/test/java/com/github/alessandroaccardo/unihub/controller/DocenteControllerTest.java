/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.github.alessandroaccardo.unihub.controller;

import com.github.alessandroaccardo.unihub.service.DocenteService;
import com.github.alessandroaccardo.unihub.service.PrenotazioneService;
import java.net.URL;
import java.util.ResourceBundle;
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
public class DocenteControllerTest {
    
    public DocenteControllerTest() {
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
     * Test of setServices method, of class DocenteController.
     */
    @Test
    public void testSetServices() {
        System.out.println("setServices");
        DocenteService docenteService = null;
        PrenotazioneService prenotazioneService = null;
        DocenteController instance = new DocenteController();
        instance.setServices(docenteService, prenotazioneService);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of initialize method, of class DocenteController.
     */
    @Test
    public void testInitialize() {
        System.out.println("initialize");
        URL location = null;
        ResourceBundle resources = null;
        DocenteController instance = new DocenteController();
        instance.initialize(location, resources);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of refreshTable method, of class DocenteController.
     */
    @Test
    public void testRefreshTable() {
        System.out.println("refreshTable");
        DocenteController instance = new DocenteController();
        instance.refreshTable();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
