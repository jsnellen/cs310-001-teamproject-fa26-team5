package edu.jsu.mcis.cs310.tas_fa26.dao;

import com.github.cliftonlabs.json_simple.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 *<p>Provides database access to generate reports.</p>
 * @author Ahmad Ogletree
 */
public class ReportDAO {
    
    /**
     * <p>A query to retrieve a summary of employee information ordered by name.</p>
     */
    private static final String QUERY_SUMMARIZE = "SELECT b.description AS name, "
            + "e.badgeid, d.description AS department, t.description AS employeetype "
            + "FROM employee e JOIN department d ON e.departmentid = d.id "
            + "JOIN employeetype t ON e.employeetypeid = t.id JOIN badge b ON e.badgeid = b.id "
            + "ORDER BY name";
    
    /**
     * <p>A query to retrieve a summary of employee information from a given department ordered by name.</p>
     */
    private static final String QUERY_SUMMARIZE_BY_DEPARTMENT = "SELECT b.description AS name, "
            + "e.badgeid, d.description AS department, t.description AS employeetype "
            + "FROM employee e JOIN department d ON e.departmentid = d.id "
            + "JOIN employeetype t ON e.employeetypeid = t.id JOIN badge b ON e.badgeid = b.id "
            + "WHERE departmentid = ? "
            + "ORDER BY name";
    
    /** Factory used to obtain the shared database connection. */
    private final DAOFactory daoFactory;
    
    ReportDAO(DAOFactory daoFactory){
        
        this.daoFactory = daoFactory;
        
    }
    
    /**
     * Obtains a serialized JSON containing the summary of either all employees or employees from a specific department.
     * @param departmentID the department of employees to be summarized
     * @return the summary of employees in a department if {@code departmentID} is not null, 
     * otherwise returns the summary of all employees
     */
    public String getBadgeSummary(Integer departmentID){
        
        String results = "[]";
        
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try{
            
            Connection conn = daoFactory.getConnection();
            
            if(conn.isValid(0)){
                
                ps = departmentID == null 
                        ? conn.prepareStatement(QUERY_SUMMARIZE) : 
                        conn.prepareStatement(QUERY_SUMMARIZE_BY_DEPARTMENT);
                
                if(departmentID != null){
                    ps.setInt(1, departmentID);
                }
                
                boolean hasResults = ps.execute();
                
                if(hasResults){
                    
                    JsonArray summary = new JsonArray();
                    
                    rs = ps.getResultSet();
                    
                    while(rs.next()){
                        
                        JsonObject record = new JsonObject();
                        
                        record.put("name", rs.getString("name"));
                        record.put("badgeid", rs.getString("badgeid"));
                        record.put("department", rs.getString("department"));
                        record.put("type", rs.getString("employeetype"));
                        
                        summary.add(record);
                        
                    }
                    
                    results = Jsoner.serialize(summary);
                    
                }
                
                
            }
            
        } catch(SQLException e){
            
            e.printStackTrace();
            
        } finally{
            
            if(ps != null){
                try{
                    ps.close();
                }catch(SQLException e){
                    e.printStackTrace();
                }
            }
            if(rs != null){
                try{
                    rs.close();
                }catch(SQLException e){
                    e.printStackTrace();
                }
            }
            
        }
        
        return results;
        
    }
    
}
