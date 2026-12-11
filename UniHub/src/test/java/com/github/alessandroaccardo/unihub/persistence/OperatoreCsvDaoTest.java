/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.github.alessandroaccardo.unihub.persistence;

import com.github.alessandroaccardo.unihub.model.Operatore;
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
public class OperatoreCsvDaoTest {
    
    public OperatoreCsvDaoTest() {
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
     * Test of findById method, of class OperatoreCsvDao.
     */
    @Test
    public void testFindById() {
        System.out.println("findById");
        String username = "";
        OperatoreCsvDao instance = new OperatoreCsvDao();
        Optional<Operatore> expResult = null;
        Optional<Operatore> result = instance.findById(username);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of findAll method, of class OperatoreCsvDao.
     */
    @Test
    public void testFindAll() {
        System.out.println("findAll");
        OperatoreCsvDao instance = new OperatoreCsvDao();
        List<Operatore> expResult = null;
        List<Operatore> result = instance.findAll();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of save method, of class OperatoreCsvDao.
     */
    @Test
    public void testSave() {
        System.out.println("save");
        Operatore x = null;
        OperatoreCsvDao instance = new OperatoreCsvDao();
        instance.save(x);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of update method, of class OperatoreCsvDao.
     */
    @Test
    public void testUpdate() {
        System.out.println("update");
        Operatore x = null;
        OperatoreCsvDao instance = new OperatoreCsvDao();
        instance.update(x);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of delete method, of class OperatoreCsvDao.
     */
    @Test
    public void testDelete() {
        System.out.println("delete");
        String x = "";
        OperatoreCsvDao instance = new OperatoreCsvDao();
        instance.delete(x);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
