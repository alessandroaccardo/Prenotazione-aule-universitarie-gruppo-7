/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.github.alessandroaccardo.unihub.model;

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
public class StrumentazioneTest {
    
    public StrumentazioneTest() {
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
     * Test of values method, of class Strumentazione.
     */
    @Test
    public void testValues() {
        System.out.println("values");
        Strumentazione[] expResult = null;
        Strumentazione[] result = Strumentazione.values();
        assertArrayEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of valueOf method, of class Strumentazione.
     */
    @Test
    public void testValueOf() {
        System.out.println("valueOf");
        String string = "";
        Strumentazione expResult = null;
        Strumentazione result = Strumentazione.valueOf(string);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getStrumentazione method, of class Strumentazione.
     */
    @Test
    public void testGetStrumentazione() {
        System.out.println("getStrumentazione");
        Strumentazione instance = null;
        String expResult = "";
        String result = instance.getStrumentazione();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of toString method, of class Strumentazione.
     */
    @Test
    public void testToString() {
        System.out.println("toString");
        Strumentazione instance = null;
        String expResult = "";
        String result = instance.toString();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
