/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.github.alessandroaccardo.unihub.persistence;

import com.github.alessandroaccardo.unihub.model.Prenotazione;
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
public class PrenotazioneCsvDaoTest {
    
    public PrenotazioneCsvDaoTest() {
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
     * Test of save method, of class PrenotazioneCsvDao.
     */
    @Test
    public void testSave() {
        System.out.println("save");
        Prenotazione prenotazione = null;
        PrenotazioneCsvDao instance = new PrenotazioneCsvDao();
        instance.save(prenotazione);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of update method, of class PrenotazioneCsvDao.
     */
    @Test
    public void testUpdate() {
        System.out.println("update");
        Prenotazione prenotazione = null;
        PrenotazioneCsvDao instance = new PrenotazioneCsvDao();
        instance.update(prenotazione);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of delete method, of class PrenotazioneCsvDao.
     */
    @Test
    public void testDelete() {
        System.out.println("delete");
        String id = "";
        PrenotazioneCsvDao instance = new PrenotazioneCsvDao();
        instance.delete(id);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of findById method, of class PrenotazioneCsvDao.
     */
    @Test
    public void testFindById() {
        System.out.println("findById");
        String id = "";
        PrenotazioneCsvDao instance = new PrenotazioneCsvDao();
        Optional<Prenotazione> expResult = null;
        Optional<Prenotazione> result = instance.findById(id);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of findAll method, of class PrenotazioneCsvDao.
     */
    @Test
    public void testFindAll() {
        System.out.println("findAll");
        PrenotazioneCsvDao instance = new PrenotazioneCsvDao();
        List<Prenotazione> expResult = null;
        List<Prenotazione> result = instance.findAll();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
