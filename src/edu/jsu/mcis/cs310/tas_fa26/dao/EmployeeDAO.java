package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.*;

import java.sql.*;

public class EmployeeDAO {

    private static final String QUERY_FIND = "SELECT * FROM employee WHERE id = ?";
    private static final String QUERY_FIND_BADGE = "SELECT * FROM employee WHERE badgeid = ?";

    private final DAOFactory daoFactory;

    EmployeeDAO(DAOFactory daoFactory) {

        this.daoFactory = daoFactory;

    }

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

                        int employeeId = rs.getInt("id");
                        String firstname = rs.getString("firstname");
                        String middlename = rs.getString("middlename");
                        String lastname = rs.getString("lastname");
                        Timestamp activeTimestamp = rs.getTimestamp("active");

                        Badge badge = daoFactory.getBadgeDAO().find(
                                rs.getString("badgeid"));

                        Department department = daoFactory.getDepartmentDAO().find(
                                rs.getInt("departmentid"));

                        Shift shift = daoFactory.getShiftDAO().find(
                                rs.getInt("shiftid"));

                        EmployeeType type;

                        if (rs.getInt("employeetypeid") == 1) {
                            type = EmployeeType.FULL_TIME;
                        } else {
                            type = EmployeeType.PART_TIME;
                        }

                        employee = new Employee(
                                employeeId,
                                firstname,
                                middlename,
                                lastname,
                                activeTimestamp.toLocalDateTime(),
                                badge,
                                department,
                                shift,
                                type
                        );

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

                        int employeeId = rs.getInt("id");
                        String firstname = rs.getString("firstname");
                        String middlename = rs.getString("middlename");
                        String lastname = rs.getString("lastname");
                        Timestamp activeTimestamp = rs.getTimestamp("active");

                        Badge employeeBadge = daoFactory.getBadgeDAO().find(
                                rs.getString("badgeid"));

                        Department department = daoFactory.getDepartmentDAO().find(
                                rs.getInt("departmentid"));

                        Shift shift = daoFactory.getShiftDAO().find(
                                rs.getInt("shiftid"));

                        EmployeeType type;

                        if (rs.getInt("employeetypeid") == 1) {
                            type = EmployeeType.FULL_TIME;
                        } else {
                            type = EmployeeType.PART_TIME;
                        }

                        employee = new Employee(
                                employeeId,
                                firstname,
                                middlename,
                                lastname,
                                activeTimestamp.toLocalDateTime(),
                                employeeBadge,
                                department,
                                shift,
                                type
                        );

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

}
