/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.github.alessandroaccardo.unihub.persistence;

import com.github.alessandroaccardo.unihub.exception.EntitaGiaEsistenteException;
import com.github.alessandroaccardo.unihub.exception.EntitaNonTrovataException;
import com.github.alessandroaccardo.unihub.exception.PersistenceException;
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
public class DaoTest {
    
    public DaoTest() {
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
     * Test of save method, of class Dao.
     */
    @Test
    public void testSave() {
        System.out.println("save");
        Object entita = null;
        Dao instance = new DaoImpl();
        instance.save(entita);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of update method, of class Dao.
     */
    @Test
    public void testUpdate() {
        System.out.println("update");
        Object entita = null;
        Dao instance = new DaoImpl();
        instance.update(entita);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of delete method, of class Dao.
     */
    @Test
    public void testDelete() {
        System.out.println("delete");
        Object id = null;
        Dao instance = new DaoImpl();
        instance.delete(id);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of findById method, of class Dao.
     */
    @Test
    public void testFindById() {
        System.out.println("findById");
        Object id = null;
        Dao instance = new DaoImpl();
        Optional expResult = null;
        Optional result = instance.findById(id);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of findAll method, of class Dao.
     */
    @Test
    public void testFindAll() {
        System.out.println("findAll");
        Dao instance = new DaoImpl();
        List expResult = null;
        List result = instance.findAll();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    public class DaoImpl implements Dao {

        public void save(T entita) throws PersistenceException, EntitaGiaEsistenteException {
        }

        public void update(T entita) throws PersistenceException, EntitaNonTrovataException {
        }

        public void delete(K id) throws PersistenceException, EntitaNonTrovataException {
        }

        public Optional<T> findById(K id) throws PersistenceException {
            return null;
        }

        public List<T> findAll() throws PersistenceException {
            return null;
        }
    }
    
}
