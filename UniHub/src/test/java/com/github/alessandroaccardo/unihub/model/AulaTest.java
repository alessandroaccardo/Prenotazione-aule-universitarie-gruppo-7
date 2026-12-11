/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.github.alessandroaccardo.unihub.model;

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
public class AulaTest {
    
    public AulaTest() {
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
     * Test of getCampus method, of class Aula.
     */
    @Test
    public void testGetCampus() {
        System.out.println("getCampus");
        Aula instance = null;
        Campus expResult = null;
        Campus result = instance.getCampus();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getEdificio method, of class Aula.
     */
    @Test
    public void testGetEdificio() {
        System.out.println("getEdificio");
        Aula instance = null;
        Edificio expResult = null;
        Edificio result = instance.getEdificio();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getPiano method, of class Aula.
     */
    @Test
    public void testGetPiano() {
        System.out.println("getPiano");
        Aula instance = null;
        Piano expResult = null;
        Piano result = instance.getPiano();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getNome method, of class Aula.
     */
    @Test
    public void testGetNome() {
        System.out.println("getNome");
        Aula instance = null;
        String expResult = "";
        String result = instance.getNome();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getId method, of class Aula.
     */
    @Test
    public void testGetId() {
        System.out.println("getId");
        Aula instance = null;
        String expResult = "";
        String result = instance.getId();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getCapienza method, of class Aula.
     */
    @Test
    public void testGetCapienza() {
        System.out.println("getCapienza");
        Aula instance = null;
        int expResult = 0;
        int result = instance.getCapienza();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getStrumentazioni method, of class Aula.
     */
    @Test
    public void testGetStrumentazioni() {
        System.out.println("getStrumentazioni");
        Aula instance = null;
        Set<Strumentazione> expResult = null;
        Set<Strumentazione> result = instance.getStrumentazioni();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isAgibile method, of class Aula.
     */
    @Test
    public void testIsAgibile() {
        System.out.println("isAgibile");
        Aula instance = null;
        boolean expResult = false;
        boolean result = instance.isAgibile();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setCampus method, of class Aula.
     */
    @Test
    public void testSetCampus() {
        System.out.println("setCampus");
        Campus campus = null;
        Aula instance = null;
        instance.setCampus(campus);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setEdificio method, of class Aula.
     */
    @Test
    public void testSetEdificio() {
        System.out.println("setEdificio");
        Edificio edificio = null;
        Aula instance = null;
        instance.setEdificio(edificio);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setPiano method, of class Aula.
     */
    @Test
    public void testSetPiano() {
        System.out.println("setPiano");
        Piano piano = null;
        Aula instance = null;
        instance.setPiano(piano);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setNome method, of class Aula.
     */
    @Test
    public void testSetNome() {
        System.out.println("setNome");
        String nome = "";
        Aula instance = null;
        instance.setNome(nome);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setCapienza method, of class Aula.
     */
    @Test
    public void testSetCapienza() {
        System.out.println("setCapienza");
        int capienza = 0;
        Aula instance = null;
        instance.setCapienza(capienza);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setStrumentazioni method, of class Aula.
     */
    @Test
    public void testSetStrumentazioni() {
        System.out.println("setStrumentazioni");
        Set<Strumentazione> strumentazioni = null;
        Aula instance = null;
        instance.setStrumentazioni(strumentazioni);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setAgibile method, of class Aula.
     */
    @Test
    public void testSetAgibile() {
        System.out.println("setAgibile");
        boolean agibile = false;
        Aula instance = null;
        instance.setAgibile(agibile);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of addStrumentazione method, of class Aula.
     */
    @Test
    public void testAddStrumentazione() {
        System.out.println("addStrumentazione");
        Strumentazione strumentazione = null;
        Aula instance = null;
        instance.addStrumentazione(strumentazione);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of removeStrumentazione method, of class Aula.
     */
    @Test
    public void testRemoveStrumentazione() {
        System.out.println("removeStrumentazione");
        Strumentazione strumentazione = null;
        Aula instance = null;
        instance.removeStrumentazione(strumentazione);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of hasStrumentazione method, of class Aula.
     */
    @Test
    public void testHasStrumentazione() {
        System.out.println("hasStrumentazione");
        Strumentazione strumentazione = null;
        Aula instance = null;
        boolean expResult = false;
        boolean result = instance.hasStrumentazione(strumentazione);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of equals method, of class Aula.
     */
    @Test
    public void testEquals() {
        System.out.println("equals");
        Object o = null;
        Aula instance = null;
        boolean expResult = false;
        boolean result = instance.equals(o);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of hashCode method, of class Aula.
     */
    @Test
    public void testHashCode() {
        System.out.println("hashCode");
        Aula instance = null;
        int expResult = 0;
        int result = instance.hashCode();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of toString method, of class Aula.
     */
    @Test
    public void testToString() {
        System.out.println("toString");
        Aula instance = null;
        String expResult = "";
        String result = instance.toString();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
