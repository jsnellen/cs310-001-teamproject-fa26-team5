package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Shift;
import edu.jsu.mcis.cs310.tas_fa26.Badge;
import java.util.HashMap;
import java.sql.*;

public class ShiftDAO {
    
    private static final String QUERY_FIND = "SELECT * FROM shift WHERE id = ?";
    private final DAOFactory daoFactory;
    
    ShiftDAO(DAOFactory daoFactory){
        this.daoFactory = daoFactory;
    }
    
    public Shift find(String id){
        
        Shift shift = null;
        
        PreparedStatement ps = null;
        ResultSet rs = null;
        ResultSetMetaData rsmd = null;
        
        try{
            
            Connection conn = daoFactory.getConnection();
            
            if(conn.isValid(0)){
                
                ps = conn.prepareStatement(QUERY_FIND);
                ps.setString(1, id);
                
                boolean hasResults = ps.execute();
                
                if(hasResults){
                    
                    rs = ps.getResultSet();
                    rsmd = rs.getMetaData();
                    int numColumns = rsmd.getColumnCount();
                    
                    while(rs.next()){
                        
                        HashMap<String, String> ruleSet = new HashMap();
                        
                        for(int i=1; i<numColumns+1; i++){
                            
                            ruleSet.put(rsmd.getColumnName(i), rs.getString(i));
                            
                        }
                        
                        shift = new Shift(ruleSet);
                        
                    }
                    
                }
                
            }
            
        } catch (SQLException e) {
            
            throw new DAOException(e.getMessage());
            
        } finally {
            
            if(rs != null){
                try{
                    rs.close();
                }catch(SQLException e){
                    throw new DAOException(e.getMessage());
                }
            }
            if(ps != null){
                try{
                    ps.close();
                }catch(SQLException e){
                    throw new DAOException(e.getMessage());
                }
            }
            
        }
        
        return shift;
        
    }
    
    public Shift find(Badge badge){
        
        Shift shift = null;
        
        PreparedStatement ps = null;
        ResultSet rs = null;
        ResultSetMetaData rsmd = null;
        
        try{
            
            Connection conn = daoFactory.getConnection();
            
            if(conn.isValid(0)){
                
                ps = conn.prepareStatement(QUERY_FIND);
                ps.setString(1, badge.getId());
                
                boolean hasResults = ps.execute();
                
                if(hasResults){
                    
                    rs = ps.getResultSet();
                    rsmd = rs.getMetaData();
                    int numColumns = rsmd.getColumnCount();
                    
                    while(rs.next()){
                        
                        HashMap<String, String> ruleSet = new HashMap();
                        
                        for(int i=1; i<numColumns+1; i++){
                            
                            ruleSet.put(rsmd.getColumnName(i), rs.getString(i));
                            
                        }
                        
                        shift = new Shift(ruleSet);
                        
                    }
                    
                }
                
            }
            
        }catch(SQLException e){
            throw new DAOException(e.getMessage());
        }finally{
            if(rs != null){
                try{
                    rs.close();
                }catch(SQLException e){
                    throw new DAOException(e.getMessage());
                }
            }
            if(ps != null){
                try{
                    rs.close();
                }catch(SQLException e){
                    throw new DAOException(e.getMessage());
                }
            }
        }
        
        return shift;
        
    }
    
}
