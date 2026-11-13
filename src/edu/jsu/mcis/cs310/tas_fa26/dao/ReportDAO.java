package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.EmployeeType;
import edu.jsu.mcis.cs310.tas_fa26.Employee;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import edu.jsu.mcis.cs310.tas_fa26.EventType;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import com.github.cliftonlabs.json_simple.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 *<p>Provides database access to generate reports.</p>
 * @author Ahmad Ogletree, Omer Avci 
 */
public class ReportDAO {
    
    /**
     * <p>A query to retrieve a summary of employee information ordered by name.</p>
     */
    private static final String QUERY_SUMMARIZE = "SELECT b.description AS name, "
            + "e.badgeid, d.description AS department, t.description AS employeetype "
            + "FROM employee e JOIN department d ON e.departmentid = d.id "
            + "JOIN employeetype t ON e.employeetypeid = t.id JOIN badge b ON e.badgeid = b.id "
            + "ORDER BY name";
    
    /**
     * <p>A query to retrieve all employee IDs.</p>
     */
    private static final String QUERY_EMPLOYEES =
            "SELECT id FROM employee";
    
    /**
     * <p>A query to retrieve employee IDs for a specific department.</p>
     */

    private static final String QUERY_EMPLOYEES_BY_DEPARTMENT =
            "SELECT id FROM employee WHERE departmentid = ?";
    
    /**
     * <p>A query to retrieve the latest event for an employee's badge
     * at or before a specified timestamp.</p>
     */
    private static final String QUERY_LATEST_EVENT =
            "SELECT eventtypeid, timestamp FROM event "
            + "WHERE badgeid = ? AND timestamp <= ? "
            + "ORDER BY timestamp DESC, id DESC LIMIT 1";
    
    /**
     * <p>A date and time formatter used for the Who's In / Who's Out report.</p>
     */

    private static final DateTimeFormatter REPORT_FORMAT =
            DateTimeFormatter.ofPattern("EEE MM/dd/yyyy HH:mm:ss", Locale.US);
    
    /**
     * <p>A query to retrieve a summary of employee information from a given department ordered by name.</p>
     */
    private static final String QUERY_SUMMARIZE_BY_DEPARTMENT = "SELECT b.description AS name, "
            + "e.badgeid, d.description AS department, t.description AS employeetype "
            + "FROM employee e JOIN department d ON e.departmentid = d.id "
            + "JOIN employeetype t ON e.employeetypeid = t.id JOIN badge b ON e.badgeid = b.id "
            + "WHERE departmentid = ? "
            + "ORDER BY name";
    
    /**
     * A query to retrieve employee information for all departments.
     */
    private static final String QUERY_EMPLOYEE_SUMMARY =
            "SELECT e.firstname, e.middlename, e.lastname, "
            + "e.badgeid, e.active, "
            + "d.description AS department, "
            + "t.description AS employeetype, "
            + "s.description AS shift "
            + "FROM employee e "
            + "JOIN department d ON e.departmentid = d.id "
            + "JOIN employeetype t ON e.employeetypeid = t.id "
            + "JOIN shift s ON e.shiftid = s.id "
            + "ORDER BY department, firstname, lastname, middlename";

    /**
     * A query to retrieve employee information for a specific department.
     */
    private static final String QUERY_EMPLOYEE_SUMMARY_BY_DEPARTMENT =
            "SELECT e.firstname, e.middlename, e.lastname, "
            + "e.badgeid, e.active, "
            + "d.description AS department, "
            + "t.description AS employeetype, "
            + "s.description AS shift "
            + "FROM employee e "
            + "JOIN department d ON e.departmentid = d.id "
            + "JOIN employeetype t ON e.employeetypeid = t.id "
            + "JOIN shift s ON e.shiftid = s.id "
            + "WHERE e.departmentid = ? "
            + "ORDER BY department, firstname, lastname, middlename";
    
    /** Factory used to obtain the shared database connection. */
    private final DAOFactory daoFactory;
    
    ReportDAO(DAOFactory daoFactory){
        
        this.daoFactory = daoFactory;
        
    }
    
    /**
     * Obtains a serialized JSON containing the summary of either all employees or employees from a specific department.
     * @param departmentID the department of employees to be summarized
     * @return the summary of employees in a department if {@code departmentID} is not null, 
     * otherwise returns the summary of all employees
     */
    public String getBadgeSummary(Integer departmentID){
        
        String results = "[]";
        
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try{
            
            Connection conn = daoFactory.getConnection();
            
            if(conn.isValid(0)){
                
                ps = departmentID == null 
                        ? conn.prepareStatement(QUERY_SUMMARIZE) : 
                        conn.prepareStatement(QUERY_SUMMARIZE_BY_DEPARTMENT);
                
                if(departmentID != null){
                    ps.setInt(1, departmentID);
                }
                
                boolean hasResults = ps.execute();
                
                if(hasResults){
                    
                    JsonArray summary = new JsonArray();
                    
                    rs = ps.getResultSet();
                    
                    while(rs.next()){
                        
                        JsonObject record = new JsonObject();
                        
                        record.put("name", rs.getString("name"));
                        record.put("badgeid", rs.getString("badgeid"));
                        record.put("department", rs.getString("department"));
                        record.put("type", rs.getString("employeetype"));
                        
                        summary.add(record);
                        
                    }
                    
                    results = Jsoner.serialize(summary);
                    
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
        
        return results;
        
    }
    
    /**
    * Generates a summary of employee information.
    *
    * @param departmentID the department to include, or null for all departments
    * @return a JSON array containing employee summary information
    */
    public String getEmployeeSummary(Integer departmentID) {

        String results = "[]";

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = departmentID == null
                        ? conn.prepareStatement(QUERY_EMPLOYEE_SUMMARY)
                        : conn.prepareStatement(QUERY_EMPLOYEE_SUMMARY_BY_DEPARTMENT);

                if (departmentID != null) {
                    ps.setInt(1, departmentID);
                }

                boolean hasResults = ps.execute();

                if (hasResults) {

                    JsonArray summary = new JsonArray();

                    rs = ps.getResultSet();

                    DateTimeFormatter dateFormat =
                            DateTimeFormatter.ofPattern("MM/dd/yyyy");

                    while (rs.next()) {

                        JsonObject record = new JsonObject();

                        record.put("firstname", rs.getString("firstname"));
                        record.put("middlename", rs.getString("middlename"));
                        record.put("lastname", rs.getString("lastname"));
                        record.put("badgeid", rs.getString("badgeid"));

                        LocalDate activeDate = rs.getTimestamp("active")
                                .toLocalDateTime().toLocalDate();

                        record.put("active", activeDate.format(dateFormat));

                        record.put("department", rs.getString("department"));
                        record.put("employeetype", rs.getString("employeetype"));
                        record.put("shift", rs.getString("shift"));

                        summary.add(record);

                    }

                    results = Jsoner.serialize(summary);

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

            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }

        }

        return results;

    }
    
    /**
     * Generates a report showing which employees are in or out at the specified time.
     *
     * @param timestamp the date and time of the report
     * @param departmentID the department to include, or null for all departments
     * @return a JSON array containing the employee status report
     */
    public String getWhosInWhosOut(LocalDateTime timestamp, Integer departmentID) {

        JsonArray report = new JsonArray();

        if (timestamp == null) {
            return Jsoner.serialize(report);
        }

        List<ReportEntry> entries = new ArrayList<>();

        Connection conn = daoFactory.getConnection();

        try {

            if (conn == null || !conn.isValid(0)) {
                return Jsoner.serialize(report);
            }

            List<Integer> employeeIDs = new ArrayList<>();

            String employeeQuery = departmentID == null
                    ? QUERY_EMPLOYEES : QUERY_EMPLOYEES_BY_DEPARTMENT;

            try (PreparedStatement ps = conn.prepareStatement(employeeQuery)) {

                if (departmentID != null) {
                    ps.setInt(1, departmentID);
                }

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        employeeIDs.add(rs.getInt("id"));
                    }

                }
            }

            for (Integer employeeID : employeeIDs) {

                Employee employee = daoFactory.getEmployeeDAO().find(employeeID);

                if (employee == null) {
                    continue;
                }

                String status = "Out";
                LocalDateTime arrived = null;

                try (PreparedStatement ps = conn.prepareStatement(QUERY_LATEST_EVENT)) {

                    ps.setString(1, employee.getBadge().getId());
                    ps.setTimestamp(2, Timestamp.valueOf(timestamp));

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {

                            int eventTypeID = rs.getInt("eventtypeid");

                            if (eventTypeID == EventType.CLOCK_IN.ordinal()) {
                                status = "In";
                                arrived = rs.getTimestamp("timestamp").toLocalDateTime();
                            }

                        }
                    }
                }

                Shift shift = daoFactory.getShiftDAO().find(
                        employee.getBadge(), timestamp.toLocalDate());

                String shiftDescription = shift == null
                        ? "" : shift.getDescription();

                entries.add(new ReportEntry(
                        employee,
                        status,
                        arrived,
                        shiftDescription
                ));

            }

            entries.sort(
                    Comparator
                            .comparingInt((ReportEntry entry) ->
                                    entry.status.equals("In") ? 0 : 1)
                            .thenComparingInt(entry ->
                                    entry.employee.getType() == EmployeeType.FULL_TIME ? 0 : 1)
                            .thenComparing(entry ->
                                    entry.employee.getLastname(),
                                    String.CASE_INSENSITIVE_ORDER)
                            .thenComparing(entry ->
                                    entry.employee.getFirstname(),
                                    String.CASE_INSENSITIVE_ORDER)
            );

            for (ReportEntry entry : entries) {

                Employee employee = entry.employee;

                JsonObject record = new JsonObject();

                if (entry.arrived != null) {
                    record.put("arrived", entry.arrived.format(REPORT_FORMAT)
                            .toUpperCase(Locale.US));
                }

                record.put("employeetype",
                        employee.getType() == EmployeeType.FULL_TIME
                                ? "Full-Time Employee" : "Temporary Employee");

                record.put("firstname", employee.getFirstname());
                record.put("badgeid", employee.getBadge().getId());
                record.put("shift", entry.shift);
                record.put("lastname", employee.getLastname());
                record.put("status", entry.status);

                report.add(record);

            }

        } catch (SQLException e) {

            throw new DAOException(e.getMessage());

        }

        return Jsoner.serialize(report);

    }

    private static class ReportEntry {

        private final Employee employee;
        private final String status;
        private final LocalDateTime arrived;
        private final String shift;

        private ReportEntry(Employee employee, String status,
                LocalDateTime arrived, String shift) {

            this.employee = employee;
            this.status = status;
            this.arrived = arrived;
            this.shift = shift;

        }

    }
}
