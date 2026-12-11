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
public class TipoAttivitaTest {
    
    public TipoAttivitaTest() {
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
     * Test of values method, of class TipoAttivita.
     */
    @Test
    public void testValues() {
        System.out.println("values");
        TipoAttivita[] expResult = null;
        TipoAttivita[] result = TipoAttivita.values();
        assertArrayEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of valueOf method, of class TipoAttivita.
     */
    @Test
    public void testValueOf() {
        System.out.println("valueOf");
        String string = "";
        TipoAttivita expResult = null;
        TipoAttivita result = TipoAttivita.valueOf(string);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getAttivita method, of class TipoAttivita.
     */
    @Test
    public void testGetAttivita() {
        System.out.println("getAttivita");
        TipoAttivita instance = null;
        String expResult = "";
        String result = instance.getAttivita();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of toString method, of class TipoAttivita.
     */
    @Test
    public void testToString() {
        System.out.println("toString");
        TipoAttivita instance = null;
        String expResult = "";
        String result = instance.toString();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
