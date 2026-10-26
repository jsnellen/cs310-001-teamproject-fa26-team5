package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import edu.jsu.mcis.cs310.tas_fa26.DailySchedule;
import java.sql.*;
import java.util.HashMap;

/**
 * <p>Provides database access for shift information.</p>
 * @author Ahmad Ogletree
 * @author Arun Kumar Yadav
 */
public class ShiftDAO {

    /**
     * SQL query used to retrieve a complete shift record
     * using its database ID.
     */
    private static final String QUERY_FIND =
            "SELECT * FROM shift WHERE id = ?";

    /**
     * SQL query used to retrieve an employee's assigned shift ID
     * using the employee's badge ID.
     */
    private static final String QUERY_FIND_BY_BADGE =
            "SELECT shiftid FROM employee WHERE badgeid = ?";

    /**
     * DAO factory used to obtain the database connection.
     */
    private final DAOFactory daoFactory;

    /**
     * Creates a shift DAO using the specified DAO factory.
     *
     * @param daoFactory the factory providing the database connection
     */
    ShiftDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    /**
     * Retrieves a shift ruleset using its database ID.
     * Copies the retrieved column values into a map used
     * to construct the Shift object.
     *
     * @param id the database ID of the desired shift
     * @return the matching shift, or null if no shift is retrieved
     * @throws DAOException if an SQL error occurs while retrieving
     *         the shift or closing database resources
     */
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

                        for(int i=3; i<columnCount+1; i++){

                            ruleSet.put(rsmd.getColumnName(i), rs.getString(i));

                        }

                        shift = new Shift(
                                Integer.valueOf(rs.getString("id")), 
                                rs.getString("description"), 
                                new DailySchedule(ruleSet)
                        );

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

    /**
     * Retrieves the shift assigned to the employee identified
     * by the supplied badge.
     *
     * Looks up the employee's shift ID, then delegates to
     * {@link #find(int)} to retrieve the complete shift ruleset.
     *
     * @param badge the badge identifying the employee
     * @return the shift retrieved using the employee's assigned shift ID,
     *         or null if that ID does not identify a retrieved shift
     * @throws DAOException if an SQL error occurs while retrieving
     *         data or closing database resources
     * @throws NullPointerException if no shift ID is obtained, including
     *         when the supplied badge is null or no employee is found
     */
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
