/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.github.alessandroaccardo.unihub.persistence;

import com.github.alessandroaccardo.unihub.model.Aula;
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
public class AulaCsvDaoTest {
    
    public AulaCsvDaoTest() {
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
     * Test of save method, of class AulaCsvDao.
     */
    @Test
    public void testSave() {
        System.out.println("save");
        Aula aula = null;
        AulaCsvDao instance = new AulaCsvDao();
        instance.save(aula);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of update method, of class AulaCsvDao.
     */
    @Test
    public void testUpdate() {
        System.out.println("update");
        Aula aula = null;
        AulaCsvDao instance = new AulaCsvDao();
        instance.update(aula);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of delete method, of class AulaCsvDao.
     */
    @Test
    public void testDelete() {
        System.out.println("delete");
        String id = "";
        AulaCsvDao instance = new AulaCsvDao();
        instance.delete(id);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of findById method, of class AulaCsvDao.
     */
    @Test
    public void testFindById() {
        System.out.println("findById");
        String id = "";
        AulaCsvDao instance = new AulaCsvDao();
        Optional<Aula> expResult = null;
        Optional<Aula> result = instance.findById(id);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of findAll method, of class AulaCsvDao.
     */
    @Test
    public void testFindAll() {
        System.out.println("findAll");
        AulaCsvDao instance = new AulaCsvDao();
        List<Aula> expResult = null;
        List<Aula> result = instance.findAll();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
