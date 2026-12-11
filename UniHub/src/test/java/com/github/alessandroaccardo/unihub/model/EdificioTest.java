/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.github.alessandroaccardo.unihub.model;

import java.util.List;
import java.util.Optional;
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
public class EdificioTest {
    
    public EdificioTest() {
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
     * Test of getPiani method, of class Edificio.
     */
    @Test
    public void testGetPiani() {
        System.out.println("getPiani");
        Edificio instance = null;
        List<Piano> expResult = null;
        List<Piano> result = instance.getPiani();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getPiano method, of class Edificio.
     */
    @Test
    public void testGetPiano() {
        System.out.println("getPiano");
        String nomePiano = "";
        Edificio instance = null;
        Optional<Piano> expResult = null;
        Optional<Piano> result = instance.getPiano(nomePiano);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of addPiano method, of class Edificio.
     */
    @Test
    public void testAddPiano() {
        System.out.println("addPiano");
        Piano piano = null;
        Edificio instance = null;
        boolean expResult = false;
        boolean result = instance.addPiano(piano);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of removePiano method, of class Edificio.
     */
    @Test
    public void testRemovePiano() {
        System.out.println("removePiano");
        Piano piano = null;
        Edificio instance = null;
        boolean expResult = false;
        boolean result = instance.removePiano(piano);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
