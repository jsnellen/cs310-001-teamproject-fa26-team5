package edu.jsu.mcis.cs310.tas_fa26.dao;

import java.sql.*;

/**
 * Represents a central hub for DAO classes.
 * 
 * @author Jay Snellen
 * @author Arun Kumar Yadav
 * @author Vehbi Bera Papuccu
 * @author Resh Vallukattil
 * @author Ahmad Ogletree
 * @author Omer Avci
 */
public final class DAOFactory {

    /**
     * The suffix for accessing the URL in dao.properties.
     */
    private static final String PROPERTY_URL = "url";
    
    /**
     * The suffix for accessing the username in dao.properties.
     */
    private static final String PROPERTY_USERNAME = "username";
    
    /**
     * The suffix for accessing the password in dao.properties.
     */
    private static final String PROPERTY_PASSWORD = "password";

    /**
     * The URL of the database.
     */
    private final String url;
    
    /**
     * The username of the database.
     */
    private final String username;
    
    /**
     * The password of the database.
     */
    private final String password;
    
    /**
     * The database connection.
     */
    private Connection conn = null;

    /**
     * Creates a DAOFactory with a provided prefix for accessing properties.
     * 
     * @param prefix the prefix for dao.properties
     */
    public DAOFactory(String prefix) {

        DAOProperties properties = new DAOProperties(prefix);

        this.url = properties.getProperty(PROPERTY_URL);
        this.username = properties.getProperty(PROPERTY_USERNAME);
        this.password = properties.getProperty(PROPERTY_PASSWORD);

        try {
            conn = DriverManager.getConnection(url, username, password);
        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

    }

    /**
     * Returns the {@code DAOFactory} connection.
     * 
     * @return the DAOFactory connection
     */
    Connection getConnection() {
        return conn;
    }

    /**
     * Returns a {@code BadgeDAO} for accessing badge records.
     * 
     * @return an instance of BadgeDAO
     */
    public BadgeDAO getBadgeDAO() {
        return new BadgeDAO(this);
    }

    /**
     * Returns a {@code DepartmentDAO} for accessing department records.
     *
     * @return a DepartmentDAO instance
     * @author Vehbi Bera Papuccu
     */
    public DepartmentDAO getDepartmentDAO() {
    return new DepartmentDAO(this);
    }
    
    /**
     * Returns an {@code EmployeeDAO} for accessing employee records.
     *
     * @return an EmployeeDAO instance
     */
    public EmployeeDAO getEmployeeDAO() {
        return new EmployeeDAO(this);
    }
    
    /**
     * Returns a {@code ShiftDAO} for accessing shifts and pay periods.
     * 
     * @return a ShiftDAO instance
     */
    public ShiftDAO getShiftDAO() {
        return new ShiftDAO(this);
    }
     
    /**
    * Creates and returns a {@code PunchDAO} associated with this factory.
    *
    * @return a new PunchDAO
    */
    public PunchDAO getPunchDAO() {
       return new PunchDAO(this);
    }
    
    /**
     * Creates and returns an {@code AbsenteeismDAO} associated with this factory.
     *
     * @return a new AbsenteeismDAO
     */
    public AbsenteeismDAO getAbsenteeismDAO() {
       return new AbsenteeismDAO(this);
    }
    
    /**
     * Creates and returns a {@code ReportDAO} associated with this factory.
     * 
     * @return a new {@code ReportDAO}
     */
    public ReportDAO getReportDAO() {
        return new ReportDAO(this);
    }

}
