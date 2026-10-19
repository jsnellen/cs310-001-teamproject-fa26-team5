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

public class AbsenteeismDAO {

    private static final String QUERY_FIND =
            "SELECT * FROM absenteeism "
            + "WHERE employeeid = ? AND payperiod = ?";

    private static final String QUERY_CREATE =
            "REPLACE INTO absenteeism "
            + "(employeeid, payperiod, percentage) "
            + "VALUES (?, ?, ?)";

    private final DAOFactory daoFactory;

    AbsenteeismDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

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