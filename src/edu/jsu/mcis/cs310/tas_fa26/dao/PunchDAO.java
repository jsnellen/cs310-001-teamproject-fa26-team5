package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.EventType;
import edu.jsu.mcis.cs310.tas_fa26.Punch;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class PunchDAO {

    private static final String QUERY_FIND =
            "SELECT * FROM event WHERE id = ?";

    private static final String QUERY_LIST =
            "SELECT * FROM event " +
            "WHERE badgeid = ? " +
            "AND timestamp >= ? " +
            "AND timestamp < ? " +
            "ORDER BY timestamp";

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

                        int terminalid =
                                rs.getInt("terminalid");

                        String badgeid =
                                rs.getString("badgeid");

                        LocalDateTime originaltimestamp =
                                rs.getTimestamp("timestamp")
                                  .toLocalDateTime();

                        int eventtypeid =
                                rs.getInt("eventtypeid");

                        Badge badge =
                                daoFactory
                                        .getBadgeDAO()
                                        .find(badgeid);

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

    public ArrayList<Punch> list(Badge badge, LocalDate date) {

        ArrayList<Punch> punches = new ArrayList<>();

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                LocalDateTime start =
                        date.atStartOfDay();

                LocalDateTime end =
                        date.plusDays(1).atStartOfDay();

                ps = conn.prepareStatement(QUERY_LIST);

                ps.setString(
                        1,
                        badge.getId()
                );

                ps.setTimestamp(
                        2,
                        Timestamp.valueOf(start)
                );

                ps.setTimestamp(
                        3,
                        Timestamp.valueOf(end)
                );

                rs = ps.executeQuery();

                while (rs.next()) {

                    int id =
                            rs.getInt("id");

                    int terminalid =
                            rs.getInt("terminalid");

                    LocalDateTime originaltimestamp =
                            rs.getTimestamp("timestamp")
                              .toLocalDateTime();

                    int eventtypeid =
                            rs.getInt("eventtypeid");

                    EventType punchtype =
                            EventType.values()[eventtypeid];

                    Punch punch =
                            new Punch(
                                    id,
                                    terminalid,
                                    badge,
                                    originaltimestamp,
                                    punchtype
                            );

                    punches.add(punch);
                }

                if (rs != null) {
                    rs.close();
                    rs = null;
                }

                if (ps != null) {
                    ps.close();
                    ps = null;
                }

                LocalDateTime nextDayStart =
                        date.plusDays(1).atStartOfDay();

                LocalDateTime nextDayEnd =
                        date.plusDays(2).atStartOfDay();

                ps = conn.prepareStatement(QUERY_LIST);

                ps.setString(
                        1,
                        badge.getId()
                );

                ps.setTimestamp(
                        2,
                        Timestamp.valueOf(nextDayStart)
                );

                ps.setTimestamp(
                        3,
                        Timestamp.valueOf(nextDayEnd)
                );

                rs = ps.executeQuery();

                if (rs.next()) {

                    int id =
                            rs.getInt("id");

                    int terminalid =
                            rs.getInt("terminalid");

                    LocalDateTime originaltimestamp =
                            rs.getTimestamp("timestamp")
                              .toLocalDateTime();

                    int eventtypeid =
                            rs.getInt("eventtypeid");

                    EventType punchtype =
                            EventType.values()[eventtypeid];

                    if (punchtype == EventType.CLOCK_OUT
                            || punchtype == EventType.TIME_OUT) {

                        Punch punch =
                                new Punch(
                                        id,
                                        terminalid,
                                        badge,
                                        originaltimestamp,
                                        punchtype
                                );

                        punches.add(punch);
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

        return punches;
    }
}