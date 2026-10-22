package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Absenteeism;
import edu.jsu.mcis.cs310.tas_fa26.Employee;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

/**
 * <p>Provides database access for employee absenteeism records.</p>
 *
 * @author Resh Vallukattil
 */
public class AbsenteeismDAO {

    /**
     * SQL query used to retrieve an absenteeism record.
     */
    private static final String QUERY_FIND =
            "SELECT * FROM absenteeism "
            + "WHERE employeeid = ? AND payperiod = ?";

    /**
     * SQL statement used to create or replace an absenteeism record.
     */
    private static final String QUERY_CREATE =
            "REPLACE INTO absenteeism "
            + "(employeeid, payperiod, percentage) "
            + "VALUES (?, ?, ?)";

    /**
     * DAO factory used to obtain the database connection.
     */
    private final DAOFactory daoFactory;

    /**
     * <p>Creates an AbsenteeismDAO using the specified DAO factory.</p>
     *
     * @param daoFactory the DAO factory providing the database connection
     */
    AbsenteeismDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    /**
     * <p>Finds an absenteeism record for the specified employee and
     * pay period.</p>
     *
     * @param employee the employee associated with the record
     * @param date a date within the desired pay period
     * @return the absenteeism record, or null if no matching record exists
     */
    public Absenteeism find(Employee employee, LocalDate date) {

        Absenteeism absenteeism = null;

        LocalDate payperiod = date.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY)
        );

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = conn.prepareStatement(QUERY_FIND);

                ps.setInt(1, employee.getId());
                ps.setDate(2, Date.valueOf(payperiod));

                rs = ps.executeQuery();

                if (rs.next()) {

                    BigDecimal percentage =
                            rs.getBigDecimal("percentage");

                    absenteeism = new Absenteeism(
                            employee,
                            payperiod,
                            percentage
                    );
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

        return absenteeism;
    }

    /**
     * <p>Creates or replaces an absenteeism record in the database.</p>
     *
     * @param absenteeism the absenteeism record to store
     * @return true if the record was successfully created or replaced;
     * false otherwise
     */
    public boolean create(Absenteeism absenteeism) {

        PreparedStatement ps = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = conn.prepareStatement(QUERY_CREATE);

                ps.setInt(
                        1,
                        absenteeism.getEmployee().getId()
                );

                ps.setDate(
                        2,
                        Date.valueOf(absenteeism.getPayperiod())
                );

                ps.setBigDecimal(
                        3,
                        absenteeism.getPercentage()
                );

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {

            throw new DAOException(e.getMessage());

        } finally {

            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    throw new DAOException(e.getMessage());
                }
            }
        }

        return false;
    }
}