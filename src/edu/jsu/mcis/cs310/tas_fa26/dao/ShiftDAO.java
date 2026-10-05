package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import java.sql.*;
import java.util.HashMap;

public class ShiftDAO {

    private static final String QUERY_FIND =
            "SELECT * FROM shift WHERE id = ?";

    private static final String QUERY_FIND_BY_BADGE =
            "SELECT shiftid FROM employee WHERE badgeid = ?";

    private final DAOFactory daoFactory;

    ShiftDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    public Shift find(int id) {

        Shift shift = null;
        
        PreparedStatement ps = null;
        ResultSet rs = null;
        ResultSetMetaData rsmd = null;
        
        try{
            
            Connection conn = daoFactory.getConnection();
            
            if(conn.isValid(0)){
                
                ps = conn.prepareStatement(QUERY_FIND);
                ps.setInt(1, id);
                
                boolean hasResults = ps.execute();
                
                if(hasResults){
                    
                    rs = ps.getResultSet();
                    rsmd = rs.getMetaData();
                    int columnCount = rsmd.getColumnCount();
                    
                    while(rs.next()){
                        
                        HashMap<String, String> ruleSet = new HashMap<>();
                        
                        for(int i=1; i<columnCount+1; i++){
                            
                            ruleSet.put(rsmd.getColumnName(i), rs.getString(i));
                            
                        }
                        
                        shift = new Shift(ruleSet);
                        
                    }
                    
                }
                
            }
            
        } catch(SQLException e){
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
        return shift;
    }

    public Shift find(Badge badge) {

        Integer shiftId = null;
        
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        if (badge != null) {
            try{
                
                Connection conn = daoFactory.getConnection();
                
                if(conn.isValid(0)){
                    
                    ps = conn.prepareStatement(QUERY_FIND_BY_BADGE);
                    ps.setString(1, badge.getId());
                    
                    boolean hasResults = ps.execute();
                    
                    if(hasResults){
                        
                        rs = ps.getResultSet();
                        
                        while(rs.next()){
                            shiftId = rs.getInt("shiftid");
                        }
                        
                    }
                    
                }
                
            } catch(SQLException e){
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

        }
        return find(shiftId);
    }

}