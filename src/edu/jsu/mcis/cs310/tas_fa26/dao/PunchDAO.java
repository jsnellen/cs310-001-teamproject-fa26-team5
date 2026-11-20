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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * <p>Provides database access for employee punch records.</p>
 *
 * @author Resh Vallukattil
 */
public class PunchDAO {

    /**
     * SQL query used to retrieve a punch by its database ID.
     */
    private static final String QUERY_FIND =
            "SELECT * FROM event WHERE id = ?";

    /**
     * SQL query used to retrieve punches for an employee within a
     * specified timestamp range.
     */
    private static final String QUERY_LIST =
            "SELECT * FROM event "
            + "WHERE badgeid = ? "
            + "AND timestamp >= ? "
            + "AND timestamp < ? "
            + "ORDER BY timestamp";

    private static final String QUERY_AUTHORIZE =
            "SELECT d.terminalid "
            + "FROM employee e "
            + "JOIN department d ON e.departmentid = d.id "
            + "WHERE e.badgeid = ?";

    private static final String QUERY_CREATE =
            "INSERT INTO event "
            + "(terminalid, badgeid, timestamp, eventtypeid) "
            + "VALUES (?, ?, ?, ?)";

    /**
     * DAO factory used to obtain the database connection and other DAOs.
     */
    private final DAOFactory daoFactory;

    /**
     * <p>Creates a PunchDAO using the specified DAO factory.</p>
     *
     * @param daoFactory the DAO factory used for database access
     */
    PunchDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    /**
     * <p>Finds a punch with the specified database ID.</p>
     *
     * @param id the database ID of the punch
     * @return the matching punch, or null if no matching punch exists
     */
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

    /**
     * <p>Returns the punches entered by an employee on the specified
     * date. If appropriate, the first clock-out or time-out punch from
     * the following day is also included.</p>
     *
     * @param badge the employee badge
     * @param date the date for which punches are retrieved
     * @return a list of punches in chronological order
     */
    public ArrayList<Punch> list(Badge badge, LocalDate date) {

        ArrayList<Punch> punches = new ArrayList<>();

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                LocalDateTime start = date.atStartOfDay();
                LocalDateTime end = date.plusDays(1).atStartOfDay();

                ps = conn.prepareStatement(QUERY_LIST);
                ps.setString(1, badge.getId());
                ps.setTimestamp(2, Timestamp.valueOf(start));
                ps.setTimestamp(3, Timestamp.valueOf(end));

                rs = ps.executeQuery();

                while (rs.next()) {

                    int id = rs.getInt("id");
                    int terminalid = rs.getInt("terminalid");

                    LocalDateTime originaltimestamp =
                            rs.getTimestamp("timestamp")
                              .toLocalDateTime();

                    int eventtypeid = rs.getInt("eventtypeid");

                    EventType punchtype =
                            EventType.values()[eventtypeid];

                    Punch punch = new Punch(
                            id,
                            terminalid,
                            badge,
                            originaltimestamp,
                            punchtype
                    );

                    punches.add(punch);
                }

                rs.close();
                rs = null;

                ps.close();
                ps = null;

                LocalDateTime nextDayStart =
                        date.plusDays(1).atStartOfDay();

                LocalDateTime nextDayEnd =
                        date.plusDays(2).atStartOfDay();

                ps = conn.prepareStatement(QUERY_LIST);
                ps.setString(1, badge.getId());
                ps.setTimestamp(2, Timestamp.valueOf(nextDayStart));
                ps.setTimestamp(3, Timestamp.valueOf(nextDayEnd));

                rs = ps.executeQuery();

                // Check only the first punch of the following day.
                if (rs.next()) {

                    int id = rs.getInt("id");
                    int terminalid = rs.getInt("terminalid");

                    LocalDateTime originaltimestamp =
                            rs.getTimestamp("timestamp")
                              .toLocalDateTime();

                    int eventtypeid = rs.getInt("eventtypeid");

                    EventType punchtype =
                            EventType.values()[eventtypeid];

                    if (punchtype == EventType.CLOCK_OUT
                            || punchtype == EventType.TIME_OUT) {

                        Punch punch = new Punch(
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

    /**
     * Retrieves punches from begin through end, including both dates.
     * Also includes the first punch on the following day if it is
     * a clock-out or time-out punch.
     * 
     * @param badge the badge of interest
     * @param begin the beginning date
     * @param end the ending date
     * @return a list of punches within the interval of dates
     */
    public ArrayList<Punch> list(Badge badge, LocalDate begin, LocalDate end) {

        if (badge == null || begin == null || end == null) {
            throw new IllegalArgumentException(
                    "Badge and dates must not be null"
            );
        }

        if (end.isBefore(begin)) {
            throw new IllegalArgumentException(
                    "End date must not precede begin date"
            );
        }

        ArrayList<Punch> punches = new ArrayList<>();

        Connection conn = daoFactory.getConnection();

        LocalDateTime start = begin.atStartOfDay();
        LocalDateTime stop = end.plusDays(1).atStartOfDay();

        try {

            try (PreparedStatement ps =
                    conn.prepareStatement(QUERY_LIST)) {

                ps.setString(1, badge.getId());
                ps.setTimestamp(2, Timestamp.valueOf(start));
                ps.setTimestamp(3, Timestamp.valueOf(stop));

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        punches.add(new Punch(
                                rs.getInt("id"),
                                rs.getInt("terminalid"),
                                badge,
                                rs.getTimestamp("timestamp")
                                  .toLocalDateTime(),
                                EventType.values()[
                                    rs.getInt("eventtypeid")
                                ]
                        ));
                    }
                }
            }

            // Check only the first punch after the final day.
            try (PreparedStatement ps =
                    conn.prepareStatement(QUERY_LIST)) {

                ps.setString(1, badge.getId());
                ps.setTimestamp(2, Timestamp.valueOf(stop));
                ps.setTimestamp(
                        3,
                        Timestamp.valueOf(stop.plusDays(1))
                );

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        EventType punchtype =
                                EventType.values()[
                                    rs.getInt("eventtypeid")
                                ];

                        if (punchtype == EventType.CLOCK_OUT
                                || punchtype == EventType.TIME_OUT) {

                            punches.add(new Punch(
                                    rs.getInt("id"),
                                    rs.getInt("terminalid"),
                                    badge,
                                    rs.getTimestamp("timestamp")
                                      .toLocalDateTime(),
                                    punchtype
                            ));
                        }
                    }
                }
            }

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return punches;
    }

    /**
     * Inserts a new punch into the database.
     * 
     * @param punch the punch to be inserted
     * @return the id of the inserted punch
     */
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