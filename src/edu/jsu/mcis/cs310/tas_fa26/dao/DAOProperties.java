package edu.jsu.mcis.cs310.tas_fa26.dao;

import java.io.*;
import java.util.Properties;

/**
 * A class providing access to the dao.properties file.
 * 
 * @author Jay Snellen
 */
public class DAOProperties {

    /**
     * The properties file.
     */
    private static final String PROPERTIES_FILE = "dao.properties";
    
    /**
     * A {@code Properties} instance to load the properties file.
     */
    private static final Properties PROPERTIES = new Properties();

    /**
     * The prefix for dao.properties.
     */
    private final String prefix;

    static {

        try {

            InputStream file = DAOProperties.class.getResourceAsStream(PROPERTIES_FILE);
            PROPERTIES.load(file);

        } catch (IOException e) {
            throw new DAOException(e.getMessage());
        }

    }

    /**
     * Constructs a {@code DAOProperties} instance with a provided prefix.
     * 
     * @param prefix the prefix for dao.properties
     */
    public DAOProperties(String prefix) {

        this.prefix = prefix;

    }

    /**
     * Returns a property from the dao.properties file using a provided key.
     * 
     * @param key the key of the property to be retrieved
     * @return a {@code String} representation of the retrieved property
     */
    public String getProperty(String key) {

        String fullKey = prefix + "." + key;
        String property = PROPERTIES.getProperty(fullKey);

        if (property == null || property.trim().length() == 0) {
            property = null;
        }

        return property;

    }

}
