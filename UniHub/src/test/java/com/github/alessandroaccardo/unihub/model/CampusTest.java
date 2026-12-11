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
public class CampusTest {
    
    public CampusTest() {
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
     * Test of getEdifici method, of class Campus.
     */
    @Test
    public void testGetEdifici() {
        System.out.println("getEdifici");
        Campus instance = null;
        List<Edificio> expResult = null;
        List<Edificio> result = instance.getEdifici();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getEdificio method, of class Campus.
     */
    @Test
    public void testGetEdificio() {
        System.out.println("getEdificio");
        String nomeEdificio = "";
        Campus instance = null;
        Optional<Edificio> expResult = null;
        Optional<Edificio> result = instance.getEdificio(nomeEdificio);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of addEdificio method, of class Campus.
     */
    @Test
    public void testAddEdificio() {
        System.out.println("addEdificio");
        Edificio edificio = null;
        Campus instance = null;
        boolean expResult = false;
        boolean result = instance.addEdificio(edificio);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of removeEdificio method, of class Campus.
     */
    @Test
    public void testRemoveEdificio() {
        System.out.println("removeEdificio");
        Edificio edificio = null;
        Campus instance = null;
        boolean expResult = false;
        boolean result = instance.removeEdificio(edificio);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
