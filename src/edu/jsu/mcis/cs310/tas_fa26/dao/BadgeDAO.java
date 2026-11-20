package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import java.sql.*;

/**
 * Provides database access for badge records.
 * 
 * @author Jay Snellen
 * @author Ahmad Ogletree
 * @author Vehbi Bera Papuccu
 */
public class BadgeDAO {

    /**
     * A query to find a badge matching a given id from the badge database table.
     */
    private static final String QUERY_FIND = "SELECT * FROM badge WHERE id = ?";
    
    /**
     * A query to insert a badge into the badge database table.
     */
    private static final String QUERY_CREATE = "INSERT INTO badge (id, description) VALUES (?, ?)";
    
    /**
     * A query to remove a badge matching a given id from the badge database table.
     */
    private static final String QUERY_DELETE = "DELETE FROM badge WHERE id = ?";
    
    /**
     * A query to update the values of a badge in the badge database table.
     */
    private static final String QUERY_UPDATE = "UPDATE badge SET description = ? WHERE id = ?";
    
    /**
     * Factory used to obtain the shared database connection.
     */
    private final DAOFactory daoFactory;

    /**
     * Creates a BadgeDAO using the specified DAO factory.
     *
     * @param daoFactory the DAO factory providing the database connection
     */
    BadgeDAO(DAOFactory daoFactory) {

        this.daoFactory = daoFactory;

    }

    /**
     * Retrieves a badge matching the supplied id from the database.
     * @param id the id of the badge to be retrieved
     * @return the badge matching the given id
     */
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
    
    /**
     * Inserts a new badge into the database.
     * @param b the badge to be inserted
     * @return a {@code boolean} indicating if the insertion was successful
     */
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
    
    /**
     * Removes a badge matching the supplied id from the database.
     * @param id the id of the badge to be removed
     * @return a {@code boolean} indicating if the removal was successful
     */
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
    
    /**
     * Updates the owner of a given badge.
     * @param b the badge to be updated
     * @return a {@code boolean} indicating if the update was successful
     */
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
