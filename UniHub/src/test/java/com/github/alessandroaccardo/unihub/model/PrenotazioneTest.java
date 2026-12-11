/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.github.alessandroaccardo.unihub.model;

import java.time.LocalDate;
import java.time.LocalTime;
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
public class PrenotazioneTest {
    
    public PrenotazioneTest() {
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
     * Test of getAula method, of class Prenotazione.
     */
    @Test
    public void testGetAula() {
        System.out.println("getAula");
        Prenotazione instance = null;
        Aula expResult = null;
        Aula result = instance.getAula();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getDocente method, of class Prenotazione.
     */
    @Test
    public void testGetDocente() {
        System.out.println("getDocente");
        Prenotazione instance = null;
        Docente expResult = null;
        Docente result = instance.getDocente();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getTipoAttivita method, of class Prenotazione.
     */
    @Test
    public void testGetTipoAttivita() {
        System.out.println("getTipoAttivita");
        Prenotazione instance = null;
        TipoAttivita expResult = null;
        TipoAttivita result = instance.getTipoAttivita();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getNomeAttivita method, of class Prenotazione.
     */
    @Test
    public void testGetNomeAttivita() {
        System.out.println("getNomeAttivita");
        Prenotazione instance = null;
        String expResult = "";
        String result = instance.getNomeAttivita();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getId method, of class Prenotazione.
     */
    @Test
    public void testGetId() {
        System.out.println("getId");
        Prenotazione instance = null;
        String expResult = "";
        String result = instance.getId();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getData method, of class Prenotazione.
     */
    @Test
    public void testGetData() {
        System.out.println("getData");
        Prenotazione instance = null;
        LocalDate expResult = null;
        LocalDate result = instance.getData();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getOraInizio method, of class Prenotazione.
     */
    @Test
    public void testGetOraInizio() {
        System.out.println("getOraInizio");
        Prenotazione instance = null;
        LocalTime expResult = null;
        LocalTime result = instance.getOraInizio();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getOraFine method, of class Prenotazione.
     */
    @Test
    public void testGetOraFine() {
        System.out.println("getOraFine");
        Prenotazione instance = null;
        LocalTime expResult = null;
        LocalTime result = instance.getOraFine();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isRicorrente method, of class Prenotazione.
     */
    @Test
    public void testIsRicorrente() {
        System.out.println("isRicorrente");
        Prenotazione instance = null;
        boolean expResult = false;
        boolean result = instance.isRicorrente();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getDataFineRicorrenza method, of class Prenotazione.
     */
    @Test
    public void testGetDataFineRicorrenza() {
        System.out.println("getDataFineRicorrenza");
        Prenotazione instance = null;
        LocalDate expResult = null;
        LocalDate result = instance.getDataFineRicorrenza();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of equals method, of class Prenotazione.
     */
    @Test
    public void testEquals() {
        System.out.println("equals");
        Object o = null;
        Prenotazione instance = null;
        boolean expResult = false;
        boolean result = instance.equals(o);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of hashCode method, of class Prenotazione.
     */
    @Test
    public void testHashCode() {
        System.out.println("hashCode");
        Prenotazione instance = null;
        int expResult = 0;
        int result = instance.hashCode();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of toString method, of class Prenotazione.
     */
    @Test
    public void testToString() {
        System.out.println("toString");
        Prenotazione instance = null;
        String expResult = "";
        String result = instance.toString();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
