
package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Department;
import java.sql.*;

/**
 * Provides database access for department information.
 * Allows departments to be found by their ID.
 *
 * @author Omer Avci
 */
public class DepartmentDAO {

    /**
     * SQL query used to find a department by its ID.
     */
    private static final String QUERY_FIND = "SELECT * FROM department WHERE id = ?";

    /**
     * DAO factory used to get a database connection.
     */
    private final DAOFactory daoFactory;

    /**
     * Creates a DepartmentDAO using the given DAO factory.
     *
     * @param daoFactory the DAO factory used for database connections
     */
    DepartmentDAO(DAOFactory daoFactory) {

        this.daoFactory = daoFactory;

    }

    /**
     * Finds a department in the database using its ID.
     *
     * @param id the ID of the department to find
     * @return the department if found, or null if not found
     * @throws DAOException if a database error occurs
     */
    public Department find(int id) {

        Department department = null;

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

                    while (rs.next()) {

                        String description = rs.getString("description");
                        String terminalid = rs.getString("terminalid");
                        department = new Department(id,description, terminalid);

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

        return department;

    }

}
