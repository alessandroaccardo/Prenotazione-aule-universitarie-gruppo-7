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
public class StrutturaContenitoreTest {
    
    public StrutturaContenitoreTest() {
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
     * Test of getStrutture method, of class StrutturaContenitore.
     */
    @Test
    public void testGetStrutture() {
        System.out.println("getStrutture");
        StrutturaContenitore instance = null;
        List expResult = null;
        List result = instance.getStrutture();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getStruttura method, of class StrutturaContenitore.
     */
    @Test
    public void testGetStruttura() {
        System.out.println("getStruttura");
        String nomeStruttura = "";
        StrutturaContenitore instance = null;
        Optional expResult = null;
        Optional result = instance.getStruttura(nomeStruttura);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of addStruttura method, of class StrutturaContenitore.
     */
    @Test
    public void testAddStruttura() {
        System.out.println("addStruttura");
        Struttura struttura = null;
        StrutturaContenitore instance = null;
        boolean expResult = false;
        boolean result = instance.addStruttura(struttura);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of removeStruttura method, of class StrutturaContenitore.
     */
    @Test
    public void testRemoveStruttura() {
        System.out.println("removeStruttura");
        Struttura struttura = null;
        StrutturaContenitore instance = null;
        boolean expResult = false;
        boolean result = instance.removeStruttura(struttura);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    public class StrutturaContenitoreImpl extends StrutturaContenitore {

        public StrutturaContenitoreImpl() {
            super("");
        }
    }
    
}
