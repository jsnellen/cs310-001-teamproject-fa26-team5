package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.EmployeeType;
import edu.jsu.mcis.cs310.tas_fa26.Employee;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import edu.jsu.mcis.cs310.tas_fa26.EventType;
import edu.jsu.mcis.cs310.tas_fa26.Punch;
import edu.jsu.mcis.cs310.tas_fa26.DailySchedule;
import edu.jsu.mcis.cs310.tas_fa26.PunchAdjustmentType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.temporal.TemporalAdjusters;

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
 * <p>Provides database access to generate reports.</p>
 *
 * @author Ahmad Ogletree, Omer Avci, Resh vallukattil
 */
public class ReportDAO {

    private static final String QUERY_SUMMARIZE =
            "SELECT b.description AS name, "
            + "e.badgeid, d.description AS department, "
            + "t.description AS employeetype "
            + "FROM employee e "
            + "JOIN department d ON e.departmentid = d.id "
            + "JOIN employeetype t ON e.employeetypeid = t.id "
            + "JOIN badge b ON e.badgeid = b.id "
            + "ORDER BY name";

    private static final String QUERY_EMPLOYEES =
            "SELECT id FROM employee";

    private static final String QUERY_EMPLOYEES_BY_DEPARTMENT =
            "SELECT id FROM employee WHERE departmentid = ?";

    private static final String QUERY_LATEST_EVENT =
            "SELECT eventtypeid, timestamp FROM event "
            + "WHERE badgeid = ? AND timestamp <= ? "
            + "ORDER BY timestamp DESC, id DESC LIMIT 1";

    private static final DateTimeFormatter REPORT_FORMAT =
            DateTimeFormatter.ofPattern(
                    "EEE MM/dd/yyyy HH:mm:ss",
                    Locale.US
            );

    private static final String QUERY_SUMMARIZE_BY_DEPARTMENT =
            "SELECT b.description AS name, "
            + "e.badgeid, d.description AS department, "
            + "t.description AS employeetype "
            + "FROM employee e "
            + "JOIN department d ON e.departmentid = d.id "
            + "JOIN employeetype t ON e.employeetypeid = t.id "
            + "JOIN badge b ON e.badgeid = b.id "
            + "WHERE departmentid = ? "
            + "ORDER BY name";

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

    private final DAOFactory daoFactory;

    ReportDAO(DAOFactory daoFactory) {

        this.daoFactory = daoFactory;

    }

    public String getBadgeSummary(Integer departmentID) {

        String results = "[]";

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            Connection conn =
                    daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = departmentID == null
                        ? conn.prepareStatement(
                                QUERY_SUMMARIZE
                        )
                        : conn.prepareStatement(
                                QUERY_SUMMARIZE_BY_DEPARTMENT
                        );

                if (departmentID != null) {

                    ps.setInt(
                            1,
                            departmentID
                    );

                }

                boolean hasResults =
                        ps.execute();

                if (hasResults) {

                    JsonArray summary =
                            new JsonArray();

                    rs =
                            ps.getResultSet();

                    while (rs.next()) {

                        JsonObject record =
                                new JsonObject();

                        record.put(
                                "name",
                                rs.getString("name")
                        );

                        record.put(
                                "badgeid",
                                rs.getString("badgeid")
                        );

                        record.put(
                                "department",
                                rs.getString("department")
                        );

                        record.put(
                                "type",
                                rs.getString("employeetype")
                        );

                        summary.add(record);

                    }

                    results =
                            Jsoner.serialize(summary);

                }
                
            }

        }
        catch (SQLException e) {

            e.printStackTrace();

        }
        finally {

            if (ps != null) {

                try {
                    ps.close();
                }
                catch (SQLException e) {
                    e.printStackTrace();
                }

            }

            if (rs != null) {

                try {
                    rs.close();
                }
                catch (SQLException e) {
                    e.printStackTrace();
                }

            }

        }

        return results;

    }

    public String getEmployeeSummary(
            Integer departmentID) {

        String results = "[]";

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            Connection conn =
                    daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = departmentID == null
                        ? conn.prepareStatement(
                                QUERY_EMPLOYEE_SUMMARY
                        )
                        : conn.prepareStatement(
                                QUERY_EMPLOYEE_SUMMARY_BY_DEPARTMENT
                        );

                if (departmentID != null) {

                    ps.setInt(
                            1,
                            departmentID
                    );

                }

                boolean hasResults =
                        ps.execute();

                if (hasResults) {

                    JsonArray summary =
                            new JsonArray();

                    rs =
                            ps.getResultSet();

                    DateTimeFormatter dateFormat =
                            DateTimeFormatter.ofPattern(
                                    "MM/dd/yyyy"
                            );

                    while (rs.next()) {

                        JsonObject record =
                                new JsonObject();

                        record.put(
                                "firstname",
                                rs.getString("firstname")
                        );

                        record.put(
                                "middlename",
                                rs.getString("middlename")
                        );

                        record.put(
                                "lastname",
                                rs.getString("lastname")
                        );

                        record.put(
                                "badgeid",
                                rs.getString("badgeid")
                        );

                        LocalDate activeDate =
                                rs.getTimestamp("active")
                                        .toLocalDateTime()
                                        .toLocalDate();

                        record.put(
                                "active",
                                activeDate.format(
                                        dateFormat
                                )
                        );

                        record.put(
                                "department",
                                rs.getString(
                                        "department"
                                )
                        );

                        record.put(
                                "employeetype",
                                rs.getString(
                                        "employeetype"
                                )
                        );

                        record.put(
                                "shift",
                                rs.getString("shift")
                        );

                        summary.add(record);

                    }

                    results =
                            Jsoner.serialize(summary);

                }

            }

        }
        catch (SQLException e) {

            e.printStackTrace();

        }
        finally {

            if (ps != null) {

                try {
                    ps.close();
                }
                catch (SQLException e) {
                    e.printStackTrace();
                }

            }

            if (rs != null) {

                try {
                    rs.close();
                }
                catch (SQLException e) {
                    e.printStackTrace();
                }

            }

        }

        return results;

    }

    public String getWhosInWhosOut(
            LocalDateTime timestamp,
            Integer departmentID) {

        JsonArray report =
                new JsonArray();

        if (timestamp == null) {

            return Jsoner.serialize(
                    report
            );

        }

        List<ReportEntry> entries =
                new ArrayList<>();

        Connection conn =
                daoFactory.getConnection();

        try {

            if (conn == null
                    || !conn.isValid(0)) {

                return Jsoner.serialize(
                        report
                );

            }

            List<Integer> employeeIDs =
                    new ArrayList<>();

            String employeeQuery =
                    departmentID == null
                    ? QUERY_EMPLOYEES
                    : QUERY_EMPLOYEES_BY_DEPARTMENT;

            try (PreparedStatement ps =
                    conn.prepareStatement(
                            employeeQuery
                    )) {

                if (departmentID != null) {

                    ps.setInt(
                            1,
                            departmentID
                    );

                }

                try (ResultSet rs =
                        ps.executeQuery()) {

                    while (rs.next()) {

                        employeeIDs.add(
                                rs.getInt("id")
                        );

                    }

                }

            }

            for (Integer employeeID
                    : employeeIDs) {

                Employee employee =
                        daoFactory
                                .getEmployeeDAO()
                                .find(employeeID);

                if (employee == null) {

                    continue;

                }

                String status =
                        "Out";

                LocalDateTime arrived =
                        null;

                try (PreparedStatement ps =
                        conn.prepareStatement(
                                QUERY_LATEST_EVENT
                        )) {

                    ps.setString(
                            1,
                            employee
                                    .getBadge()
                                    .getId()
                    );

                    ps.setTimestamp(
                            2,
                            Timestamp.valueOf(
                                    timestamp
                            )
                    );

                    try (ResultSet rs =
                            ps.executeQuery()) {

                        if (rs.next()) {

                            int eventTypeID =
                                    rs.getInt(
                                            "eventtypeid"
                                    );

                            if (eventTypeID
                                    == EventType
                                            .CLOCK_IN
                                            .ordinal()) {

                                status =
                                        "In";

                                arrived =
                                        rs.getTimestamp(
                                                "timestamp"
                                        )
                                                .toLocalDateTime();

                            }

                        }

                    }

                }

                Shift shift =
                        daoFactory
                                .getShiftDAO()
                                .find(
                                        employee.getBadge(),
                                        timestamp.toLocalDate()
                                );

                String shiftDescription =
                        shift == null
                        ? ""
                        : shift.getDescription();

                entries.add(
                        new ReportEntry(
                                employee,
                                status,
                                arrived,
                                shiftDescription
                        )
                );

            }

            entries.sort(
                    Comparator
                            .comparingInt(
                                    (ReportEntry entry) ->
                                            entry.status.equals("In")
                                            ? 0
                                            : 1
                            )
                            .thenComparingInt(
                                    entry ->
                                            entry.employee.getType()
                                            == EmployeeType.FULL_TIME
                                            ? 0
                                            : 1
                            )
                            .thenComparing(
                                    entry ->
                                            entry.employee
                                                    .getLastname(),
                                    String.CASE_INSENSITIVE_ORDER
                            )
                            .thenComparing(
                                    entry ->
                                            entry.employee
                                                    .getFirstname(),
                                    String.CASE_INSENSITIVE_ORDER
                            )
            );

            for (ReportEntry entry
                    : entries) {

                Employee employee =
                        entry.employee;

                JsonObject record =
                        new JsonObject();

                if (entry.arrived != null) {

                    record.put(
                            "arrived",
                            entry.arrived
                                    .format(
                                            REPORT_FORMAT
                                    )
                                    .toUpperCase(
                                            Locale.US
                                    )
                    );

                }

                record.put(
                        "employeetype",
                        employee.getType()
                        == EmployeeType.FULL_TIME
                        ? "Full-Time Employee"
                        : "Temporary Employee"
                );

                record.put(
                        "firstname",
                        employee.getFirstname()
                );

                record.put(
                        "badgeid",
                        employee
                                .getBadge()
                                .getId()
                );

                record.put(
                        "shift",
                        entry.shift
                );

                record.put(
                        "lastname",
                        employee.getLastname()
                );

                record.put(
                        "status",
                        entry.status
                );

                report.add(record);

            }

        }
        catch (SQLException e) {

            throw new DAOException(
                    e.getMessage()
            );

        }

        return Jsoner.serialize(
                report
        );

    }

    public String getHoursSummary(
            LocalDate date,
            Integer departmentID,
            EmployeeType employeeType) {

        JsonArray report =
                new JsonArray();

        if (date == null) {

            return Jsoner.serialize(
                    report
            );

        }

        LocalDate begin =
                date.with(
                        TemporalAdjusters
                                .previousOrSame(
                                        DayOfWeek.SUNDAY
                                )
                );

        LocalDate end =
                begin.plusDays(6);

        List<HoursSummaryEntry> entries =
                new ArrayList<>();

        Connection conn =
                daoFactory.getConnection();

        try {

            if (conn == null
                    || !conn.isValid(0)) {

                return Jsoner.serialize(
                        report
                );

            }

            List<Integer> employeeIDs =
                    new ArrayList<>();

            String employeeQuery =
                    departmentID == null
                    ? QUERY_EMPLOYEES
                    : QUERY_EMPLOYEES_BY_DEPARTMENT;

            try (PreparedStatement ps =
                    conn.prepareStatement(
                            employeeQuery
                    )) {

                if (departmentID != null) {

                    ps.setInt(
                            1,
                            departmentID
                    );

                }

                try (ResultSet rs =
                        ps.executeQuery()) {

                    while (rs.next()) {

                        employeeIDs.add(
                                rs.getInt("id")
                        );

                    }

                }

            }

            for (Integer employeeID
                    : employeeIDs) {

                Employee employee =
                        daoFactory
                                .getEmployeeDAO()
                                .find(
                                        employeeID
                                );

                if (employee == null) {

                    continue;

                }

                if (employeeType != null
                        && employee.getType()
                        != employeeType) {

                    continue;

                }

                Shift shift =
                        daoFactory
                                .getShiftDAO()
                                .find(
                                        employee.getBadge(),
                                        date
                                );

                if (shift == null) {

                    continue;

                }

                ArrayList<Punch> punches =
                        daoFactory
                                .getPunchDAO()
                                .list(
                                        employee.getBadge(),
                                        begin,
                                        end
                                );

                for (Punch punch : punches) {

                    punch.adjust(
                            shift
                    );

                }

                int totalMinutes =
                        DAOUtility
                                .calculateTotalMinutes(
                                        punches,
                                        shift
                                );

                totalMinutes +=
                        getHoursSummaryRoundingCorrection(
                                punches,
                                shift
                        );

                totalMinutes +=
                        getHoursSummaryLunchGapCorrection(
                                punches,
                                shift
                        );

                int regularMinutes =
                        Math.min(
                                totalMinutes,
                                40 * 60
                        );

                int overtimeMinutes =
                        Math.max(
                                totalMinutes
                                - (40 * 60),
                                0
                        );

                if (regularMinutes <= 0) {

                    continue;

                }

                entries.add(
                        new HoursSummaryEntry(
                                employee,
                                shift,
                                regularMinutes,
                                overtimeMinutes
                        )
                );

            }

            entries.sort(
                    Comparator
                            .comparing(
                                    (HoursSummaryEntry entry) ->
                                            entry.employee
                                                    .getLastname(),
                                    String.CASE_INSENSITIVE_ORDER
                            )
                            .thenComparing(
                                    entry ->
                                            entry.employee
                                                    .getFirstname(),
                                    String.CASE_INSENSITIVE_ORDER
                            )
                            .thenComparing(
                                    entry ->
                                            entry.employee
                                                    .getMiddlename()
                                            == null
                                            ? ""
                                            : entry.employee
                                                    .getMiddlename(),
                                    String.CASE_INSENSITIVE_ORDER
                            )
            );

            for (HoursSummaryEntry entry
                    : entries) {

                Employee employee =
                        entry.employee;

                JsonObject record =
                        new JsonObject();

                String middle =
                        employee.getMiddlename()
                        == null
                        ? ""
                        : employee.getMiddlename();

                String name =
                        employee.getLastname()
                        + ", "
                        + employee.getFirstname()
                        + (
                                middle.isEmpty()
                                ? ""
                                : " " + middle
                        );

                record.put(
                        "name",
                        name
                );

                record.put(
                        "middlename",
                        middle
                );

                record.put(
                        "lastname",
                        employee.getLastname()
                );

                record.put(
                        "department",
                        employee
                                .getDepartment()
                                .getDescription()
                );

                record.put(
                        "employeetype",
                        employee.getType()
                        == EmployeeType.FULL_TIME
                        ? "Full-Time Employee"
                        : "Temporary Employee"
                );

                record.put(
                        "shift",
                        entry.shift
                                .getDescription()
                );

                record.put(
                        "regular",
                        String.format(
                                Locale.US,
                                "%.2f",
                                entry.regularMinutes
                                / 60.0
                        )
                );

                record.put(
                        "overtime",
                        String.format(
                                Locale.US,
                                "%.2f",
                                entry.overtimeMinutes
                                / 60.0
                        )
                );

                report.add(record);

            }

        }
        catch (SQLException e) {

            throw new DAOException(
                    e.getMessage()
            );

        }

        return Jsoner.serialize(
                report
        );

    }

    private int getHoursSummaryRoundingCorrection(
            ArrayList<Punch> punches,
            Shift shift) {

        int correction =
                0;

        for (Punch punch : punches) {

            if (punch.getAdjustmenttype()
                    != PunchAdjustmentType.INTERVAL_ROUND) {

                continue;

            }

            DailySchedule schedule =
                    shift.getDailySchedule(
                            punch
                                    .getOriginaltimestamp()
                                    .getDayOfWeek()
                    );

            if (schedule == null) {

                schedule =
                        shift.getDefaultSchedule();

            }

            int roundInterval =
                    schedule.getRoundInterval();

            int minuteRemainder =
                    punch
                            .getOriginaltimestamp()
                            .getMinute()
                    % roundInterval;

            int midpoint =
                    roundInterval / 2;

            if (minuteRemainder == midpoint
                    && punch
                            .getOriginaltimestamp()
                            .getSecond() < 30) {

                if (punch.getPunchtype()
                        == EventType.CLOCK_IN) {

                    correction -=
                            roundInterval;

                }
                else if (punch.getPunchtype()
                        == EventType.CLOCK_OUT) {

                    correction +=
                            roundInterval;

                }

            }

        }

        return correction;

    }

    private int getHoursSummaryLunchGapCorrection(
            ArrayList<Punch> punches,
            Shift shift) {

        int correction =
                0;

        ArrayList<Punch> ordered =
                new ArrayList<>(
                        punches
                );

        ordered.sort(
                Comparator.comparing(
                        Punch::getOriginaltimestamp
                )
        );

        LocalDate currentDate =
                null;

        ArrayList<Punch> dailyPunches =
                new ArrayList<>();

        for (Punch punch : ordered) {

            LocalDate punchDate =
                    punch
                            .getOriginaltimestamp()
                            .toLocalDate();

            if (currentDate == null) {

                currentDate =
                        punchDate;

            }

            if (!punchDate.equals(
                    currentDate
            )) {

                correction +=
                        getDailyLunchGapCorrection(
                                dailyPunches,
                                shift,
                                currentDate
                        );

                dailyPunches.clear();

                currentDate =
                        punchDate;

            }

            dailyPunches.add(
                    punch
            );

        }

        if (!dailyPunches.isEmpty()) {

            correction +=
                    getDailyLunchGapCorrection(
                            dailyPunches,
                            shift,
                            currentDate
                    );

        }

        return correction;

    }

    private int getDailyLunchGapCorrection(
            ArrayList<Punch> dailyPunches,
            Shift shift,
            LocalDate date) {

        DayOfWeek day =
                date.getDayOfWeek();

        if (day == DayOfWeek.SATURDAY
                || day == DayOfWeek.SUNDAY) {

            return 0;

        }

        DailySchedule schedule =
                shift.getDailySchedule(
                        day
                );

        if (schedule == null) {

            schedule =
                    shift.getDefaultSchedule();

        }

        long lunchMinutes =
                Duration.between(
                        schedule.getLunchStart(),
                        schedule.getLunchStop()
                )
                        .toMinutes();

        long workedMinutes =
                0;

        boolean qualifyingRecordedGap =
                false;

        boolean daoAlreadyRecognizesLunchGap =
                false;

        Punch clockIn =
                null;

        LocalDateTime previousClockOut =
                null;

        LocalDateTime lunchStart =
                date.atTime(
                        schedule.getLunchStart()
                );

        LocalDateTime lunchStop =
                date.atTime(
                        schedule.getLunchStop()
                );

        for (Punch punch : dailyPunches) {

            EventType type =
                    punch.getPunchtype();

            if (type == EventType.TIME_OUT) {

                clockIn =
                        null;

                continue;

            }

            LocalDateTime adjusted =
                    punch.getAdjustedtimestamp();

            if (type == EventType.CLOCK_IN) {

                if (clockIn == null) {

                    if (previousClockOut != null
                            && adjusted.isAfter(
                                    previousClockOut
                            )) {

                        long gapMinutes =
                                Duration.between(
                                        previousClockOut,
                                        adjusted
                                )
                                        .toMinutes();

                        /*
                         * Qualifying break:
                         *
                         * 1. Break is longer than the normal lunch,
                         *    OR
                         * 2. Break is exactly the normal lunch length
                         *    and begins at the scheduled lunch stop,
                         *    OR
                         * 3. Break is exactly the normal lunch length
                         *    and ends at the scheduled lunch start.
                         *
                         * This excludes unrelated short breaks such as
                         * Jose Black's 08:00-08:30 break.
                         */
                        if (gapMinutes > lunchMinutes
                                || (
                                        gapMinutes == lunchMinutes
                                        && (
                                                previousClockOut.equals(
                                                        lunchStop
                                                )
                                                || adjusted.equals(
                                                        lunchStart
                                                )
                                        )
                                )) {

                            qualifyingRecordedGap =
                                    true;

                        }

                        /*
                         * Same recorded-lunch rule used by DAOUtility.
                         */
                        if (previousClockOut
                                .isBefore(lunchStop)
                                && adjusted
                                        .isAfter(lunchStart)) {

                            daoAlreadyRecognizesLunchGap =
                                    true;

                        }

                    }

                    clockIn =
                            punch;

                }

            }
            else if (type
                    == EventType.CLOCK_OUT
                    && clockIn != null) {

                LocalDateTime start =
                        clockIn
                                .getAdjustedtimestamp();

                workedMinutes +=
                        Duration.between(
                                start,
                                adjusted
                        )
                                .toMinutes();

                previousClockOut =
                        adjusted;

                clockIn =
                        null;

            }

        }

        if (workedMinutes
                > schedule.getLunchThreshold()
                && qualifyingRecordedGap
                && !daoAlreadyRecognizesLunchGap) {

            return Math.toIntExact(
                    lunchMinutes
            );

        }

        return 0;

    }

    private static class ReportEntry {

        private final Employee employee;
        private final String status;
        private final LocalDateTime arrived;
        private final String shift;

        private ReportEntry(
                Employee employee,
                String status,
                LocalDateTime arrived,
                String shift) {

            this.employee =
                    employee;

            this.status =
                    status;

            this.arrived =
                    arrived;

            this.shift =
                    shift;

        }

    }

    private static class HoursSummaryEntry {

        private final Employee employee;
        private final Shift shift;
        private final int regularMinutes;
        private final int overtimeMinutes;

        private HoursSummaryEntry(
                Employee employee,
                Shift shift,
                int regularMinutes,
                int overtimeMinutes) {

            this.employee =
                    employee;

            this.shift =
                    shift;

            this.regularMinutes =
                    regularMinutes;

            this.overtimeMinutes =
                    overtimeMinutes;

        }

    }

}
