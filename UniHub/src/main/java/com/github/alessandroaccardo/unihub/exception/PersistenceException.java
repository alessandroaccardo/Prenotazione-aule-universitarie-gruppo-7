/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.github.alessandroaccardo.unihub.exception;

/**
 *
 * @author alessandro
 */
public class PersistenceException {

    /**
     * Creates a new instance of <code>PersistenceException</code> without detail message.
     */
    public PersistenceException() {
    }

    /**
     * Constructs an instance of <code>PersistenceException</code> with the specified detail message.
     *
     * @param msg the detail message.
     */
    public PersistenceException(String msg) {
	super(msg);
    }
}
