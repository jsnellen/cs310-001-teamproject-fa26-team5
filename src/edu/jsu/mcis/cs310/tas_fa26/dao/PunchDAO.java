package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.EventType;
import edu.jsu.mcis.cs310.tas_fa26.Punch;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class PunchDAO {

    private static final String QUERY_FIND =
            "SELECT * FROM event WHERE id = ?";

    private static final String QUERY_AUTHORIZE =
            "SELECT d.terminalid "
            + "FROM employee e "
            + "JOIN department d ON e.departmentid = d.id "
            + "WHERE e.badgeid = ?";

    private static final String QUERY_CREATE =
            "INSERT INTO event "
            + "(terminalid, badgeid, timestamp, eventtypeid) "
            + "VALUES (?, ?, ?, ?)";

    private final DAOFactory daoFactory;

    PunchDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    public Punch find(int id) {

        Punch punch = null;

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

                        int terminalid = rs.getInt("terminalid");
                        String badgeid = rs.getString("badgeid");

                        LocalDateTime originaltimestamp =
                                rs.getTimestamp("timestamp")
                                  .toLocalDateTime();

                        int eventtypeid = rs.getInt("eventtypeid");

                        Badge badge =
                                daoFactory.getBadgeDAO().find(badgeid);

                        EventType punchtype =
                                EventType.values()[eventtypeid];

                        punch = new Punch(
                                id,
                                terminalid,
                                badge,
                                originaltimestamp,
                                punchtype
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

        return punch;
    }

    public int create(Punch punch) {

        if (punch == null
                || punch.getTerminalid() == null
                || punch.getBadge() == null
                || punch.getBadge().getId() == null
                || punch.getOriginaltimestamp() == null
                || punch.getPunchtype() == null) {
            return 0;
        }

        Connection conn = daoFactory.getConnection();

        if (conn == null) {
            return 0;
        }

        try {

            int terminalid = punch.getTerminalid();

            // Terminal zero represents an administrative entry.
            boolean authorized = terminalid == 0;

            if (!authorized) {

                try (PreparedStatement ps =
                        conn.prepareStatement(QUERY_AUTHORIZE)) {

                    ps.setString(1, punch.getBadge().getId());

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {

                            int departmentTerminal =
                                    rs.getInt("terminalid");

                            authorized = !rs.wasNull()
                                    && terminalid == departmentTerminal;
                        }
                    }
                }
            }

            if (!authorized) {
                return 0;
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    QUERY_CREATE, Statement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, terminalid);
                ps.setString(2, punch.getBadge().getId());

                ps.setTimestamp(
                        3,
                        Timestamp.valueOf(
                                punch.getOriginaltimestamp().withNano(0)
                        )
                );

                // Uses the same enum mapping as find().
                ps.setInt(4, punch.getPunchtype().ordinal());

                if (ps.executeUpdate() == 1) {

                    try (ResultSet keys = ps.getGeneratedKeys()) {

                        if (keys.next()) {
                            return keys.getInt(1);
                        }
                    }
                }
            }

        } catch (SQLException e) {
            return 0;
        }

        return 0;
    }
}