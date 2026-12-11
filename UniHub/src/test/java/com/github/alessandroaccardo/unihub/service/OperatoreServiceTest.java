/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.github.alessandroaccardo.unihub.service;

import com.github.alessandroaccardo.unihub.model.Operatore;
import com.github.alessandroaccardo.unihub.persistence.Dao;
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
public class OperatoreServiceTest {
    
    public OperatoreServiceTest() {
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
     * Test of getInstance method, of class OperatoreService.
     */
    @Test
    public void testGetInstance() {
        System.out.println("getInstance");
        OperatoreService expResult = null;
        OperatoreService result = OperatoreService.getInstance();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of init method, of class OperatoreService.
     */
    @Test
    public void testInit() {
        System.out.println("init");
        Dao<Operatore, String> operatoreDao = null;
        OperatoreService instance = null;
        instance.init(operatoreDao);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of login method, of class OperatoreService.
     */
    @Test
    public void testLogin() {
        System.out.println("login");
        String username = "";
        String passwordInserita = "";
        OperatoreService instance = null;
        Operatore expResult = null;
        Operatore result = instance.login(username, passwordInserita);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of logout method, of class OperatoreService.
     */
    @Test
    public void testLogout() {
        System.out.println("logout");
        OperatoreService instance = null;
        instance.logout();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isAutenticato method, of class OperatoreService.
     */
    @Test
    public void testIsAutenticato() {
        System.out.println("isAutenticato");
        OperatoreService instance = null;
        boolean expResult = false;
        boolean result = instance.isAutenticato();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getOperatoreAutenticato method, of class OperatoreService.
     */
    @Test
    public void testGetOperatoreAutenticato() {
        System.out.println("getOperatoreAutenticato");
        OperatoreService instance = null;
        Operatore expResult = null;
        Operatore result = instance.getOperatoreAutenticato();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of verificaAutenticazione method, of class OperatoreService.
     */
    @Test
    public void testVerificaAutenticazione() {
        System.out.println("verificaAutenticazione");
        OperatoreService instance = null;
        instance.verificaAutenticazione();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of hashPassword method, of class OperatoreService.
     */
    @Test
    public void testHashPassword() {
        System.out.println("hashPassword");
        String password = "";
        OperatoreService instance = null;
        String expResult = "";
        String result = instance.hashPassword(password);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
