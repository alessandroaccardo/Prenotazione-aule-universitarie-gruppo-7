/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.github.alessandroaccardo.unihub.service;

import com.github.alessandroaccardo.unihub.model.Campus;
import com.github.alessandroaccardo.unihub.model.Edificio;
import com.github.alessandroaccardo.unihub.model.Piano;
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
public class StrutturaServiceTest {
    
    public StrutturaServiceTest() {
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
     * Test of addCampus method, of class StrutturaService.
     */
    @Test
    public void testAddCampus() {
        System.out.println("addCampus");
        String nomeCampus = "";
        StrutturaService instance = null;
        Campus expResult = null;
        Campus result = instance.addCampus(nomeCampus);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of removeCampus method, of class StrutturaService.
     */
    @Test
    public void testRemoveCampus() {
        System.out.println("removeCampus");
        String nomeCampus = "";
        StrutturaService instance = null;
        instance.removeCampus(nomeCampus);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getTuttiCampus method, of class StrutturaService.
     */
    @Test
    public void testGetTuttiCampus() {
        System.out.println("getTuttiCampus");
        StrutturaService instance = null;
        List<Campus> expResult = null;
        List<Campus> result = instance.getTuttiCampus();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of findCampus method, of class StrutturaService.
     */
    @Test
    public void testFindCampus() {
        System.out.println("findCampus");
        String nomeCampus = "";
        StrutturaService instance = null;
        Optional<Campus> expResult = null;
        Optional<Campus> result = instance.findCampus(nomeCampus);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of addEdificio method, of class StrutturaService.
     */
    @Test
    public void testAddEdificio() {
        System.out.println("addEdificio");
        String nomeCampus = "";
        String nomeEdificio = "";
        StrutturaService instance = null;
        Edificio expResult = null;
        Edificio result = instance.addEdificio(nomeCampus, nomeEdificio);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of removeEdificio method, of class StrutturaService.
     */
    @Test
    public void testRemoveEdificio() {
        System.out.println("removeEdificio");
        String nomeCampus = "";
        String nomeEdificio = "";
        StrutturaService instance = null;
        instance.removeEdificio(nomeCampus, nomeEdificio);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getEdificiPerCampus method, of class StrutturaService.
     */
    @Test
    public void testGetEdificiPerCampus() {
        System.out.println("getEdificiPerCampus");
        String nomeCampus = "";
        StrutturaService instance = null;
        List<Edificio> expResult = null;
        List<Edificio> result = instance.getEdificiPerCampus(nomeCampus);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of addPiano method, of class StrutturaService.
     */
    @Test
    public void testAddPiano() {
        System.out.println("addPiano");
        String nomeCampus = "";
        String nomeEdificio = "";
        String nomePiano = "";
        StrutturaService instance = null;
        Piano expResult = null;
        Piano result = instance.addPiano(nomeCampus, nomeEdificio, nomePiano);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of removePiano method, of class StrutturaService.
     */
    @Test
    public void testRemovePiano() {
        System.out.println("removePiano");
        String nomeCampus = "";
        String nomeEdificio = "";
        String nomePiano = "";
        StrutturaService instance = null;
        instance.removePiano(nomeCampus, nomeEdificio, nomePiano);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getPianiPerEdificio method, of class StrutturaService.
     */
    @Test
    public void testGetPianiPerEdificio() {
        System.out.println("getPianiPerEdificio");
        String nomeCampus = "";
        String nomeEdificio = "";
        StrutturaService instance = null;
        List<Piano> expResult = null;
        List<Piano> result = instance.getPianiPerEdificio(nomeCampus, nomeEdificio);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
