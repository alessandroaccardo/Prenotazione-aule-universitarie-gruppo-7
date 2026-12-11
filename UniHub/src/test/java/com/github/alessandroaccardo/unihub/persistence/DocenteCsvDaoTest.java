/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.github.alessandroaccardo.unihub.persistence;

import com.github.alessandroaccardo.unihub.model.Docente;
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
public class DocenteCsvDaoTest {
    
    public DocenteCsvDaoTest() {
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
     * Test of save method, of class DocenteCsvDao.
     */
    @Test
    public void testSave() {
        System.out.println("save");
        Docente docente = null;
        DocenteCsvDao instance = new DocenteCsvDao();
        instance.save(docente);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of update method, of class DocenteCsvDao.
     */
    @Test
    public void testUpdate() {
        System.out.println("update");
        Docente docente = null;
        DocenteCsvDao instance = new DocenteCsvDao();
        instance.update(docente);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of delete method, of class DocenteCsvDao.
     */
    @Test
    public void testDelete() {
        System.out.println("delete");
        String id = "";
        DocenteCsvDao instance = new DocenteCsvDao();
        instance.delete(id);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of findById method, of class DocenteCsvDao.
     */
    @Test
    public void testFindById() {
        System.out.println("findById");
        String id = "";
        DocenteCsvDao instance = new DocenteCsvDao();
        Optional<Docente> expResult = null;
        Optional<Docente> result = instance.findById(id);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of findAll method, of class DocenteCsvDao.
     */
    @Test
    public void testFindAll() {
        System.out.println("findAll");
        DocenteCsvDao instance = new DocenteCsvDao();
        List<Docente> expResult = null;
        List<Docente> result = instance.findAll();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
