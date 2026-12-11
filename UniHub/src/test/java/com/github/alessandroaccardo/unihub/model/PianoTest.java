/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.github.alessandroaccardo.unihub.model;

import java.util.Collection;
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
public class PianoTest {
    
    public PianoTest() {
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
     * Test of getAule method, of class Piano.
     */
    @Test
    public void testGetAule() {
        System.out.println("getAule");
        Piano instance = null;
        Collection<Aula> expResult = null;
        Collection<Aula> result = instance.getAule();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getAulaById method, of class Piano.
     */
    @Test
    public void testGetAulaById() {
        System.out.println("getAulaById");
        String id = "";
        Piano instance = null;
        Optional<Aula> expResult = null;
        Optional<Aula> result = instance.getAulaById(id);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of hasAula method, of class Piano.
     */
    @Test
    public void testHasAula() {
        System.out.println("hasAula");
        String id = "";
        Piano instance = null;
        boolean expResult = false;
        boolean result = instance.hasAula(id);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of addAula method, of class Piano.
     */
    @Test
    public void testAddAula() {
        System.out.println("addAula");
        Aula aula = null;
        Piano instance = null;
        boolean expResult = false;
        boolean result = instance.addAula(aula);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of removeAula method, of class Piano.
     */
    @Test
    public void testRemoveAula() {
        System.out.println("removeAula");
        Aula aula = null;
        Piano instance = null;
        boolean expResult = false;
        boolean result = instance.removeAula(aula);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
