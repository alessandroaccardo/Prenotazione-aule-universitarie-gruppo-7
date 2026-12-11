/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.github.alessandroaccardo.unihub.service;

import com.github.alessandroaccardo.unihub.model.Docente;
import java.util.List;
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
public class DocenteServiceTest {
    
    public DocenteServiceTest() {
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
     * Test of isNomeCognomeValido method, of class DocenteService.
     */
    @Test
    public void testIsNomeCognomeValido() {
        System.out.println("isNomeCognomeValido");
        String valore = "";
        DocenteService instance = null;
        boolean expResult = false;
        boolean result = instance.isNomeCognomeValido(valore);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isEmailValida method, of class DocenteService.
     */
    @Test
    public void testIsEmailValida() {
        System.out.println("isEmailValida");
        String email = "";
        DocenteService instance = null;
        boolean expResult = false;
        boolean result = instance.isEmailValida(email);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of existsEmail method, of class DocenteService.
     */
    @Test
    public void testExistsEmail() {
        System.out.println("existsEmail");
        String email = "";
        DocenteService instance = null;
        boolean expResult = false;
        boolean result = instance.existsEmail(email);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of addDocente method, of class DocenteService.
     */
    @Test
    public void testAddDocente() {
        System.out.println("addDocente");
        Docente docente = null;
        DocenteService instance = null;
        Docente expResult = null;
        Docente result = instance.addDocente(docente);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of updateDocente method, of class DocenteService.
     */
    @Test
    public void testUpdateDocente() {
        System.out.println("updateDocente");
        Docente docenteModificato = null;
        DocenteService instance = null;
        Docente expResult = null;
        Docente result = instance.updateDocente(docenteModificato);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of removeDocente method, of class DocenteService.
     */
    @Test
    public void testRemoveDocente() {
        System.out.println("removeDocente");
        String email = "";
        DocenteService instance = null;
        instance.removeDocente(email);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of findDocente method, of class DocenteService.
     */
    @Test
    public void testFindDocente() {
        System.out.println("findDocente");
        String id = "";
        DocenteService instance = null;
        List<Docente> expResult = null;
        List<Docente> result = instance.findDocente(id);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of sortDocente method, of class DocenteService.
     */
    @Test
    public void testSortDocente() {
        System.out.println("sortDocente");
        DocenteService instance = null;
        List<Docente> expResult = null;
        List<Docente> result = instance.sortDocente();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
