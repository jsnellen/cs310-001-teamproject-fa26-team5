package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.*;
import java.util.HashMap;

import java.sql.*;

/**
 * Provides database access for employee information.
 * Allows employees to be found by their ID or badge.
 *
 * @author Vehbi Bera Papuccu
 * @author Ahmad Ogletree
 */

public class EmployeeDAO {

    /**
     * SQL query used to find an employee by their ID.
     */
    private static final String QUERY_FIND = "SELECT * FROM employee WHERE id = ?";
    
    /**
     * SQL query used to find an employee by their badge ID.
     */
    private static final String QUERY_FIND_BADGE = "SELECT * FROM employee WHERE badgeid = ?";
    
    /**
     * SQL query used to insert a new employee into the database.
     */
    private static final String QUERY_CREATE = "INSERT INTO employee (badgeid, firstname, middlename, lastname, employeetypeid, departmentid, shiftid, active) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    
    /**
     * SQL query used to update a row in the employee database table.
     */
    private static final String QUERY_UPDATE = "UPDATE employee SET badgeid = ?, firstname = ?, middlename = ?, lastname = ?, employeetypeid = ?, departmentid = ?, shiftid = ?, active = ?, inactive = ? WHERE id = ?";
    
    /**
     * SQL query used to delete a row from the employee database table.
     */
    private static final String QUERY_DELETE = "DELETE FROM employee WHERE id = ?";

    /**
     * DAO factory used to get a database connection and related DAO objects.
     */
    private final DAOFactory daoFactory;

    /**
     * Creates an EmployeeDAO using the given DAO factory.
     *
     * @param daoFactory the DAO factory used for database connections
     */
    EmployeeDAO(DAOFactory daoFactory) {

        this.daoFactory = daoFactory;

    }

    /**
     * Finds an employee in the database using their ID.
     *
     * @param id the ID of the employee to find
     * @return the employee if found, or null if not found
     * @throws DAOException if a database error occurs
     */
    public Employee find(int id) {

        Employee employee = null;

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = conn.prepareStatement(QUERY_FIND);
                ps.setInt(1, id);

                boolean hasresults = ps.execute();

                if (hasresults) {

                    rs = ps.getResultSet();

                    if (rs.next()) {
                        
                        HashMap<String, Object> params = new HashMap();
                        
                        params.put("firstname", rs.getString("firstname"));
                        params.put("middlename", rs.getString("middlename"));
                        params.put("lastname", rs.getString("lastname"));
                        params.put("active", rs.getTimestamp("active").toLocalDateTime());
                        params.put("inactive", 
                                (rs.getTimestamp("inactive") != null ? 
                                        rs.getTimestamp("inactive").toLocalDateTime() : 
                                        null));
                        params.put("badge", 
                                daoFactory.getBadgeDAO().find(rs.getString("badgeid")));
                        params.put("department", 
                                daoFactory.getDepartmentDAO().find(rs.getInt("departmentid")));
                        params.put("shift", 
                                daoFactory.getShiftDAO().find(rs.getInt("shiftid")));
                        params.put("employeetype", EmployeeType.values()[rs.getInt("employeetypeid")]);
                        
                        employee = new Employee(params);
                        employee.setId(rs.getInt("id"));

                    }

                }

            }

        } catch (SQLException e) {

            throw new DAOException(e.getMessage());

        } finally {

            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    throw new DAOException(e.getMessage());
                }
            }

            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    throw new DAOException(e.getMessage());
                }
            }

        }

        return employee;

    }

    /**
     * Finds an employee in the database using their badge.
     *
     * @param badge the badge associated with the employee
     * @return the employee if found, or null if the badge is null or no employee is found
     * @throws DAOException if a database error occurs
     */
    public Employee find(Badge badge) {

        Employee employee = null;

        if (badge == null) {
            return null;
        }

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = conn.prepareStatement(QUERY_FIND_BADGE);
                ps.setString(1, badge.getId());

                boolean hasresults = ps.execute();

                if (hasresults) {

                    rs = ps.getResultSet();

                    if (rs.next()) {

                        HashMap<String, Object> params = new HashMap();
                        
                        params.put("firstname", rs.getString("firstname"));
                        params.put("middlename", rs.getString("middlename"));
                        params.put("lastname", rs.getString("lastname"));
                        params.put("active", rs.getTimestamp("active").toLocalDateTime());
                        params.put("inactive", 
                                (rs.getTimestamp("inactive") != null ? 
                                        rs.getTimestamp("inactive").toLocalDateTime() : 
                                        null));
                        params.put("badge", 
                                daoFactory.getBadgeDAO().find(rs.getString("badgeid")));
                        params.put("department", 
                                daoFactory.getDepartmentDAO().find(rs.getInt("departmentid")));
                        params.put("shift", 
                                daoFactory.getShiftDAO().find(rs.getInt("shiftid")));
                        params.put("employeetype", EmployeeType.values()[rs.getInt("employeetypeid")]);
                        
                        employee = new Employee(params);
                        employee.setId(rs.getInt("id"));

                    }

                }

            }

        } catch (SQLException e) {

            throw new DAOException(e.getMessage());

        } finally {

            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    throw new DAOException(e.getMessage());
                }
            }

            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    throw new DAOException(e.getMessage());
                }
            }

        }

        return employee;

    }
    
    /**
     * Inserts a new employee into the database.
     * 
     * @param employee the employee to be added to the database
     * @return the id of the inserted employee
     */
    public Integer create(Employee employee){
        
        Integer result = null;
        
        PreparedStatement ps = null;
        
        try{
            
            Connection conn = daoFactory.getConnection();
            
            if(conn.isValid(0)){
                
                ps = conn.prepareStatement(QUERY_CREATE, Statement.NO_GENERATED_KEYS);
                
                ps.setString(1, employee.getBadge().getId());
                ps.setString(2, employee.getFirstname());
                ps.setString(3, employee.getMiddlename());
                ps.setString(4, employee.getLastname());
                ps.setInt(5, employee.getType().ordinal());
                ps.setInt(6, employee.getDepartment().getId());
                ps.setInt(7, employee.getShift().getId());
                ps.setString(8, employee.getActive().toString());
                
                int updateCount = ps.executeUpdate();
                
                if(updateCount > 0){
                    
                    result = find(employee.getBadge()).getId();
                    
                }
                
            }
            
        } catch (SQLException e){
            
            e.printStackTrace();
            
        } finally {

            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    throw new DAOException(e.getMessage());
                }
            }

        }
        
        return result;
        
    }
    
    /**
     * Updates the field values of an employee in the database.
     * 
     * @param employee the employee to be updated
     * @return a {@code boolean} indicating if the update was successful
     */
    public boolean update(Employee employee){
        
        boolean result = false;
        
        PreparedStatement ps = null;
        
        try{
            
            Connection conn = daoFactory.getConnection();
            
            if(conn.isValid(0)){
                
                ps = conn.prepareStatement(QUERY_UPDATE);
                
                ps.setString(1, employee.getBadge().getId());
                ps.setString(2, employee.getFirstname());
                ps.setString(3, employee.getMiddlename());
                ps.setString(4, employee.getLastname());
                ps.setInt(5, employee.getType().ordinal());
                ps.setInt(6, employee.getDepartment().getId());
                ps.setInt(7, employee.getShift().getId());
                ps.setString(8, employee.getActive().toString());
                ps.setString(9, employee.getInactive().toString());
                ps.setInt(10, employee.getId());
                
                int updateCount = ps.executeUpdate();
                
                if(updateCount > 0){

                    result = true;
                    
                }
                
            }
            
        } catch (SQLException e){
            
            e.printStackTrace();
            
        } finally {

            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    throw new DAOException(e.getMessage());
                }
            }

        }
        
        return result;
        
    }
    
    /**
     * Removes an employee from the database
     * 
     * @param id the id of the employee to be removed
     * @return a {@code boolean} indicating if the deletion was successful
     */
    public boolean delete(int id){
        
        boolean result = false;
        
        PreparedStatement ps = null;
        
        try{
            
            Connection conn = daoFactory.getConnection();
            
            if(conn.isValid(0)){
                
                ps = conn.prepareStatement(QUERY_DELETE);
                
                ps.setInt(1, id);
                
                int updateCount = ps.executeUpdate();
                
                if(updateCount > 0){
                    
                    result = true;
                    
                }
                
            }
            
        } catch (SQLException e){
            
            e.printStackTrace();
            
        } finally {

            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    throw new DAOException(e.getMessage());
                }
            }

        }
        
        return result;
        
    }

}
