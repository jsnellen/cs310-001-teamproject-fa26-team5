package edu.jsu.mcis.cs310.tas_fa26.dao;

/**
 * Represents a DAO exception.
 * 
 * @author Jay Snellen
 */
public class DAOException extends RuntimeException {

    /**
     * Constructor with a supplied error message.
     * 
     * @param message the error message
     */
    public DAOException(String message) {
        super(message);
    }

}
