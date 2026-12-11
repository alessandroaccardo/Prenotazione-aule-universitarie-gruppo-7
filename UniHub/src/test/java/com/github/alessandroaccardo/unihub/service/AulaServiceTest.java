/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.github.alessandroaccardo.unihub.service;

import com.github.alessandroaccardo.unihub.model.Aula;
import com.github.alessandroaccardo.unihub.model.Strumentazione;
import java.util.List;
import java.util.Set;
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
public class AulaServiceTest {
    
    public AulaServiceTest() {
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
     * Test of existsId method, of class AulaService.
     */
    @Test
    public void testExistsId() {
        System.out.println("existsId");
        String id = "";
        AulaService instance = null;
        boolean expResult = false;
        boolean result = instance.existsId(id);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of addAula method, of class AulaService.
     */
    @Test
    public void testAddAula() {
        System.out.println("addAula");
        Aula aula = null;
        AulaService instance = null;
        Aula expResult = null;
        Aula result = instance.addAula(aula);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of updateAula method, of class AulaService.
     */
    @Test
    public void testUpdateAula() {
        System.out.println("updateAula");
        Aula aulaModificata = null;
        AulaService instance = null;
        Aula expResult = null;
        Aula result = instance.updateAula(aulaModificata);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of removeAula method, of class AulaService.
     */
    @Test
    public void testRemoveAula() {
        System.out.println("removeAula");
        String id = "";
        AulaService instance = null;
        instance.removeAula(id);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of removeAulePerStruttura method, of class AulaService.
     */
    @Test
    public void testRemoveAulePerStruttura() {
        System.out.println("removeAulePerStruttura");
        String nomeCampus = "";
        String nomeEdificio = "";
        String nomePiano = "";
        AulaService instance = null;
        instance.removeAulePerStruttura(nomeCampus, nomeEdificio, nomePiano);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getTutteAule method, of class AulaService.
     */
    @Test
    public void testGetTutteAule() {
        System.out.println("getTutteAule");
        AulaService instance = null;
        List<Aula> expResult = null;
        List<Aula> result = instance.getTutteAule();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of findAula method, of class AulaService.
     */
    @Test
    public void testFindAula() {
        System.out.println("findAula");
        String id = "";
        AulaService instance = null;
        List<Aula> expResult = null;
        List<Aula> result = instance.findAula(id);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of filterAule method, of class AulaService.
     */
    @Test
    public void testFilterAule() {
        System.out.println("filterAule");
        String nomeCampus = "";
        String nomeEdificio = "";
        String nomePiano = "";
        int capienzaMinima = 0;
        Set<Strumentazione> strumentazioniRichieste = null;
        boolean agibile = false;
        AulaService instance = null;
        List<Aula> expResult = null;
        List<Aula> result = instance.filterAule(nomeCampus, nomeEdificio, nomePiano, capienzaMinima, strumentazioniRichieste, agibile);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
