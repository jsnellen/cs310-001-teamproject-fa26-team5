package edu.jsu.mcis.cs310.tas_fa26.dao;

import java.sql.*;

public final class DAOFactory {

    private static final String PROPERTY_URL = "url";
    private static final String PROPERTY_USERNAME = "username";
    private static final String PROPERTY_PASSWORD = "password";

    private final String url, username, password;
    
    private Connection conn = null;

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

    Connection getConnection() {
        return conn;
    }

    public BadgeDAO getBadgeDAO() {
        return new BadgeDAO(this);
    }

    /**
     * Returns a DepartmentDAO for accessing department records.
     *
     * @return a DepartmentDAO instance
     * @author Vehbi Bera Papuccu
     */
    public DepartmentDAO getDepartmentDAO() {
    return new DepartmentDAO(this);
    }
    
    /**
     * Returns an EmployeeDAO for accessing employee records.
     *
     * @return an EmployeeDAO instance
     */
    public EmployeeDAO getEmployeeDAO() {
        return new EmployeeDAO(this);
    }
    
     public ShiftDAO getShiftDAO() {
        return new ShiftDAO(this);
    }
     
     /**
    * <p>Creates and returns a PunchDAO associated with this factory.</p>
    *
    * @return a new PunchDAO
    */
    public PunchDAO getPunchDAO() {
       return new PunchDAO(this);
    }
    
    /**
     * <p>Creates and returns an AbsenteeismDAO associated with this factory.</p>
     *
     * @return a new AbsenteeismDAO
     */
    public AbsenteeismDAO getAbsenteeismDAO() {
       return new AbsenteeismDAO(this);
    }
    
    /**
     * <p>Creates and returns a {@code ReportDAO} associated with this factory.</p>
     * 
     * @return a new {@code ReportDAO}
     */
    public ReportDAO getReportDAO() {
        return new ReportDAO(this);
    }

}
