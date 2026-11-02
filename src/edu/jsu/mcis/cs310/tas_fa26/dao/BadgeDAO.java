package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import java.sql.*;

public class BadgeDAO {

    private static final String QUERY_FIND = "SELECT * FROM badge WHERE id = ?";
    private static final String QUERY_CREATE = "INSERT INTO badge (id, description) VALUES (?, ?)";
    private static final String QUERY_DELETE = "DELETE FROM badge WHERE id = ?";
    private static final String QUERY_UPDATE = "UPDATE badge SET description = ? WHERE id = ?";

    private final DAOFactory daoFactory;

    BadgeDAO(DAOFactory daoFactory) {

        this.daoFactory = daoFactory;

    }

    public Badge find(String id) {

        Badge badge = null;

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = conn.prepareStatement(QUERY_FIND);
                ps.setString(1, id);

                boolean hasresults = ps.execute();

                if (hasresults) {

                    rs = ps.getResultSet();

                    while (rs.next()) {

                        String description = rs.getString("description");
                        badge = new Badge(id, description);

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

        return badge;

    }
    
    public boolean create(Badge b) {
        
        boolean result = false;
        
        PreparedStatement ps = null;
        
        try{
            
            Connection conn = daoFactory.getConnection();
            
            if(conn.isValid(0)){
                
                ps = conn.prepareStatement(QUERY_CREATE, Statement.NO_GENERATED_KEYS);
                ps.setString(1, b.getId());
                ps.setString(2, b.getDescription());
                
                int updateCount = ps.executeUpdate();
                
                if(updateCount > 0){
                    
                    result = true;
                    
                }
                
            }
            
        } catch (SQLException e){
            e.printStackTrace();
        } finally {
            if(ps != null){
                try{
                    ps.close();
                } catch (SQLException e){
                    e.printStackTrace();
                }
            }
        }
        
        return result;
        
    }
    
    public boolean delete(String id){
        
        boolean result = false;
        
        PreparedStatement ps = null;
        
        try{
            
            Connection conn = daoFactory.getConnection();
            
            if(conn.isValid(0)){
                
                ps = conn.prepareStatement(QUERY_DELETE);
                ps.setString(1, id);
                
                int updateCount = ps.executeUpdate();
                
                if(updateCount > 0){
                    
                    result = true;
                    
                }
                
            }
            
        } catch (SQLException e){
            e.printStackTrace();
        } finally {
            if(ps != null){
                try{
                    ps.close();
                } catch (SQLException e){
                    e.printStackTrace();
                }
            }
        }
        
        return result;
        
    }
    
    public boolean update(Badge b) {

    boolean result = false;

    PreparedStatement ps = null;

    try {

        Connection conn = daoFactory.getConnection();

        if (conn.isValid(0)) {

            ps = conn.prepareStatement(QUERY_UPDATE);
            ps.setString(1, b.getDescription());
            ps.setString(2, b.getId());

            int updateCount = ps.executeUpdate();

            if (updateCount == 1) {

                result = true;

            }

        }

    } catch (SQLException e) {
        e.printStackTrace();
    } finally {

        if (ps != null) {
            try {
                ps.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

    }

    return result;

}

}
