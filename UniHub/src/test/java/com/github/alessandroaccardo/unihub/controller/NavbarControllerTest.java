/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.github.alessandroaccardo.unihub.controller;

import com.github.alessandroaccardo.unihub.UniHubApp;
import com.github.alessandroaccardo.unihub.service.AulaService;
import com.github.alessandroaccardo.unihub.service.DocenteService;
import com.github.alessandroaccardo.unihub.service.OperatoreService;
import com.github.alessandroaccardo.unihub.service.PrenotazioneService;
import com.github.alessandroaccardo.unihub.service.StrutturaService;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.scene.Parent;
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
public class NavbarControllerTest {
    
    public NavbarControllerTest() {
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
     * Test of setMainApp method, of class NavbarController.
     */
    @Test
    public void testSetMainApp() {
        System.out.println("setMainApp");
        UniHubApp mainApp = null;
        NavbarController instance = new NavbarController();
        instance.setMainApp(mainApp);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of initServices method, of class NavbarController.
     */
    @Test
    public void testInitServices() {
        System.out.println("initServices");
        OperatoreService operatoreService = null;
        DocenteService docenteService = null;
        AulaService aulaService = null;
        PrenotazioneService prenotazioneService = null;
        StrutturaService strutturaService = null;
        NavbarController instance = new NavbarController();
        instance.initServices(operatoreService, docenteService, aulaService, prenotazioneService, strutturaService);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getStrutturaService method, of class NavbarController.
     */
    @Test
    public void testGetStrutturaService() {
        System.out.println("getStrutturaService");
        NavbarController instance = new NavbarController();
        StrutturaService expResult = null;
        StrutturaService result = instance.getStrutturaService();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of initialize method, of class NavbarController.
     */
    @Test
    public void testInitialize() {
        System.out.println("initialize");
        URL location = null;
        ResourceBundle resources = null;
        NavbarController instance = new NavbarController();
        instance.initialize(location, resources);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of loadView method, of class NavbarController.
     */
    @Test
    public void testLoadView() {
        System.out.println("loadView");
        String fxmlPath = "";
        NavbarController instance = new NavbarController();
        instance.loadView(fxmlPath);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setView method, of class NavbarController.
     */
    @Test
    public void testSetView() {
        System.out.println("setView");
        Parent view = null;
        NavbarController instance = new NavbarController();
        instance.setView(view);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
