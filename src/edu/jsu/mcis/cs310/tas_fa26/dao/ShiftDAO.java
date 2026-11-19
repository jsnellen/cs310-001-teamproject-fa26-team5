package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.DailySchedule;
import edu.jsu.mcis.cs310.tas_fa26.Shift;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;

/**
 * Provides database access for default shifts and pay-period
 * schedule overrides.
 *
 * @author Ahmad Ogletree
 * @author Arun Kumar Yadav
 */
public class ShiftDAO {

    /** Retrieves a shift and its default daily schedule. */
    private static final String QUERY_FIND =
            "SELECT s.id AS shiftid, s.description, "
            + "d.shiftstart, d.shiftstop, d.lunchstart, d.lunchstop, "
            + "d.roundinterval, d.graceperiod, d.dockpenalty, "
            + "d.lunchthreshold "
            + "FROM shift s "
            + "JOIN dailyschedule d ON s.dailyscheduleid = d.id "
            + "WHERE s.id = ?";

    /** Retrieves the shift ID assigned to an employee's badge. */
    private static final String QUERY_FIND_BY_BADGE =
            "SELECT shiftid FROM employee WHERE badgeid = ?";

    /**
     * Retrieves overrides for a particular calendar date.
     * Lower-priority overrides are returned first so that
     * higher-priority overrides replace them.
     */
    private static final String QUERY_OVERRIDES =
            "SELECT d.shiftstart, d.shiftstop, "
            + "d.lunchstart, d.lunchstop, "
            + "d.roundinterval, d.graceperiod, d.dockpenalty, "
            + "d.lunchthreshold "
            + "FROM scheduleoverride o "
            + "JOIN dailyschedule d ON o.dailyscheduleid = d.id "
            + "WHERE o.day = ? "
            + "AND (o.badgeid IS NULL OR o.badgeid = ?) "
            + "AND DATE(o.`start`) <= ? "
            + "AND (o.`end` IS NULL OR DATE(o.`end`) >= ?) "
            + "ORDER BY "
            + "CASE "
            + "WHEN o.`end` IS NULL AND o.badgeid IS NULL THEN 1 "
            + "WHEN o.`end` IS NULL THEN 2 "
            + "WHEN o.badgeid IS NULL THEN 3 "
            + "ELSE 4 END, "
            + "o.`start`, o.id";
    
    private static final String QUERY_GET_OVERRIDES = "SELECT * from scheduleoverride";
    
    

    /** Factory used to obtain the shared database connection. */
    private final DAOFactory daoFactory;

    /**
     * Creates a shift DAO using the specified factory.
     *
     * @param daoFactory the factory providing database access
     */
    ShiftDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    /**
     * Retrieves a shift and its default daily schedule.
     *
     * @param id the database ID of the desired shift
     * @return the matching shift, or null if no match exists
     * @throws DAOException if database access fails
     */
    public Shift find(int id) {

        Connection conn = daoFactory.getConnection();

        try (PreparedStatement ps =
                conn.prepareStatement(QUERY_FIND)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Shift(
                            rs.getInt("shiftid"),
                            rs.getString("description"),
                            readDailySchedule(rs)
                    );
                }
            }

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return null;
    }

    /**
     * Retrieves the default shift assigned to an employee.
     *
     * @param badge the employee's badge
     * @return the assigned shift, or null if the badge is null,
     *         no employee is found, or no matching shift exists
     * @throws DAOException if database access fails
     */
    public Shift find(Badge badge) {

        if (badge == null) {
            return null;
        }

        Integer shiftId = null;
        Connection conn = daoFactory.getConnection();

        try (PreparedStatement ps =
                conn.prepareStatement(QUERY_FIND_BY_BADGE)) {

            ps.setString(1, badge.getId());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    int value = rs.getInt("shiftid");

                    if (!rs.wasNull()) {
                        shiftId = value;
                    }
                }
            }

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return shiftId == null ? null : find(shiftId);
    }

    /**
     * Retrieves an employee's shift with schedule overrides
     * applied for the Sunday-through-Saturday pay period
     * containing the supplied date.
     *
     * Overrides are applied in this order:
     * recurring for all employees, recurring for this employee,
     * temporary for all employees, and temporary for this employee.
     * Start and end dates are treated as inclusive calendar dates.
     * Within the same priority, later start dates and then higher
     * override IDs take precedence.
     *
     * @param badge the employee's badge
     * @param date a date within the requested pay period
     * @return the shift with applicable overrides, or null
     *         if no assigned shift is found
     * @throws IllegalArgumentException if date is null
     * @throws DAOException if database access fails
     */
    public Shift find(Badge badge, LocalDate date) {

        /*if (date == null) {
            throw new IllegalArgumentException(
                    "Date must not be null"
            );
        }

        Shift shift = find(badge);

        if (shift == null) {
            return null;
        }

        LocalDate begin = date.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY)
        );

        Connection conn = daoFactory.getConnection();

        try (PreparedStatement ps =
                conn.prepareStatement(QUERY_OVERRIDES)) {

            for (int offset = 0; offset < 7; offset++) {

                LocalDate currentDate = begin.plusDays(offset);
                DayOfWeek day = currentDate.getDayOfWeek();

                ps.setInt(1, day.getValue());
                ps.setString(2, badge.getId());
                ps.setDate(
                        3,
                        Date.valueOf(currentDate)
                );
                ps.setDate(
                        4,
                        Date.valueOf(currentDate)
                );

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        shift.setDailySchedule(
                                day,
                                readDailySchedule(rs)
                        );
                    }
                }
            }

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return shift;
        */
        
        if (date == null) {
            throw new IllegalArgumentException(
                    "Date must not be null"
            );
        }
        
        Shift shift = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        if(find(badge) != null){
            
            shift = find(badge);
            
            try{
            
                Connection conn = daoFactory.getConnection();

                if(conn.isValid(0)){

                    ps = conn.prepareStatement(QUERY_GET_OVERRIDES);
                    
                    boolean hasResults = ps.execute();
                    
                    if(hasResults){
                        
                        rs = ps.getResultSet();
                        
                        
                        
                    }

                }
            
            } catch(SQLException e){
                
                e.printStackTrace();
                
            } finally{
                
                if(ps != null){
                    try{
                        ps.close();
                    }catch(SQLException e){
                        e.printStackTrace();
                    }
                }
                
                if(rs != null){
                    try{
                        rs.close();
                    }catch(SQLException e){
                        e.printStackTrace();
                    }
                }
                
            }
            
        }
        
        return shift;
        
    }

    /**
     * Creates a daily schedule from the current result row.
     *
     * @param rs the result set positioned on a daily schedule row
     * @return the daily schedule represented by the row
     * @throws SQLException if a column cannot be read
     */
    private DailySchedule readDailySchedule(ResultSet rs)
            throws SQLException {

        HashMap<String, String> rules = new HashMap<>();

        rules.put("shiftstart", rs.getString("shiftstart"));
        rules.put("shiftstop", rs.getString("shiftstop"));
        rules.put("lunchstart", rs.getString("lunchstart"));
        rules.put("lunchstop", rs.getString("lunchstop"));

        rules.put("roundinterval", rs.getString("roundinterval"));
        rules.put("graceperiod", rs.getString("graceperiod"));
        rules.put("dockpenalty", rs.getString("dockpenalty"));
        rules.put("lunchthreshold", rs.getString("lunchthreshold"));

        return new DailySchedule(rules);
    }
}