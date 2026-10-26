package edu.jsu.mcis.cs310.tas_fa26;

import edu.jsu.mcis.cs310.tas_fa26.dao.DAOFactory;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOUtility;
import edu.jsu.mcis.cs310.tas_fa26.dao.EmployeeDAO;
import edu.jsu.mcis.cs310.tas_fa26.dao.PunchDAO;

import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsoner;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests JSON encoding of employee punch lists and totals
 * for Sunday-through-Saturday pay periods.
 *
 * Verifies punch properties, adjusted timestamps, total worked
 * minutes, and formatted absenteeism percentages.
 *
 * @author Arun Kamar Yadav (test updates and shared helper methods)
 */
public class JSONTest2 {

    /** Provides access to the DAOs used to retrieve test data. */
    private DAOFactory daoFactory;

    /**
     * Initializes the DAO factory before each test using
     * the project's database configuration.
     */
    @Before
    public void setup() {
        daoFactory = new DAOFactory("tas.jdbc");
    }

    /**
     * Builds the expected pay-period JSON object from compact punch rows.
     *
     * Each row contains four fields separated by vertical bars:
     * ID, original timestamp, adjusted timestamp, and adjustment type.
     * The badge and terminal IDs apply to every row. Punch types
     * alternate between clock in and clock out, starting with clock in.
     *
     * Serializes and deserializes the expected data so its value types
     * match those produced when the actual JSON is deserialized.
     *
     * @param badgeid the badge ID shared by the expected punches
     * @param terminalid the terminal ID shared by the expected punches
     * @param totalminutes the expected total worked minutes
     * @param absenteeism the expected formatted absenteeism percentage
     * @param rows the expected punch records, each containing four fields
     * @return the expected JSON object containing punches and totals
     * @throws Exception if JSON processing fails
     */
    private JsonObject buildExpected(
            String badgeid,
            String terminalid,
            int totalminutes,
            String absenteeism,
            String[] rows) throws Exception {

        ArrayList<HashMap<String, String>> punches =
                new ArrayList<>();

        for (int i = 0; i < rows.length; i++) {

            String[] fields = rows[i].split("\\|", -1);

            assertEquals("Expected row must have four fields",
                    4, fields.length);

            HashMap<String, String> punch = new HashMap<>();

            punch.put("id", fields[0]);
            punch.put("originaltimestamp", fields[1]);
            punch.put("adjustedtimestamp", fields[2]);
            punch.put("adjustmenttype", fields[3]);
            punch.put("badgeid", badgeid);
            punch.put("terminalid", terminalid);

            punch.put(
                    "punchtype",
                    i % 2 == 0 ? "CLOCK IN" : "CLOCK OUT"
            );

            punches.add(punch);
        }

        HashMap<String, Object> expected = new HashMap<>();

        expected.put("punchlist", punches);
        expected.put("totalminutes", totalminutes);
        expected.put("absenteeism", absenteeism);

        // Decode both expected and actual JSON for consistent types.
        return (JsonObject) Jsoner.deserialize(
                Jsoner.serialize(expected)
        );
    }

    /**
     * Retrieves the employee associated with a reference punch,
     * determines the containing pay period, and retrieves its punches.
     * Adjusts each punch using the employee's shift before encoding
     * the punch list and totals as JSON.
     *
     * Compares decoded JSON objects so object key ordering
     * does not affect the result.
     *
     * @param referencePunchId the ID of a punch identifying the employee
     *                         and pay period to test
     * @param expected the expected JSON object containing punches and totals
     * @throws Exception if data retrieval, adjustment, or JSON processing fails
     */
    private void assertPayPeriodJSON(
            int referencePunchId,
            JsonObject expected) throws Exception {

        EmployeeDAO employeeDAO = daoFactory.getEmployeeDAO();
        PunchDAO punchDAO = daoFactory.getPunchDAO();

        // Use the reference punch to identify the employee.
        Punch reference = punchDAO.find(referencePunchId);

        assertNotNull("Reference punch should exist", reference);

        Employee employee =
                employeeDAO.find(reference.getBadge());

        assertNotNull("Employee should exist", employee);

        Shift shift = employee.getShift();
        Badge badge = employee.getBadge();

        assertNotNull("Employee should have a shift", shift);
        assertNotNull("Employee should have a badge", badge);

        LocalDate date =
                reference.getOriginaltimestamp().toLocalDate();

        // Find the Sunday starting the reference punch's pay period.
        LocalDate begin = date.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY)
        );

        // The pay period ends on the following Saturday.
        LocalDate end = begin.with(
                TemporalAdjusters.next(DayOfWeek.SATURDAY)
        );

        ArrayList<Punch> punchlist =
                punchDAO.list(badge, begin, end);

        assertNotNull("Pay-period punch list should exist", punchlist);

        // Apply shift rules before calculating totals and encoding JSON.
        for (Punch punch : punchlist) {
            punch.adjust(shift);
        }

        String actualJSON =
                DAOUtility.getPunchListPlusTotalsAsJSON(
                        punchlist, shift
                );

        JsonObject actual =
                (JsonObject) Jsoner.deserialize(actualJSON);

        assertEquals(expected, actual);
    }

    /**
     * Tests a first-shift pay period identified by a weekday punch.
     * The expected list includes lunch punches and Saturday work,
     * totaling 2340 minutes with 2.50% absenteeism.
     *
     * @throws Exception if test data retrieval or JSON processing fails
     */
    @Test
    public void testJSONShift1Weekday() throws Exception {

        String[] rows = {
            "3279|TUE 09/04/2018 06:48:31|TUE 09/04/2018 07:00:00|Shift Start",
            "3333|TUE 09/04/2018 12:02:42|TUE 09/04/2018 12:00:00|Lunch Start",
            "3395|WED 09/05/2018 06:46:48|WED 09/05/2018 07:00:00|Shift Start",
            "3461|WED 09/05/2018 12:02:26|WED 09/05/2018 12:00:00|Lunch Start",
            "3462|WED 09/05/2018 12:26:35|WED 09/05/2018 12:30:00|Lunch Stop",
            "3498|WED 09/05/2018 17:33:44|WED 09/05/2018 17:30:00|Interval Round",
            "3523|THU 09/06/2018 06:46:06|THU 09/06/2018 07:00:00|Shift Start",
            "3569|THU 09/06/2018 12:03:34|THU 09/06/2018 12:00:00|Lunch Start",
            "3570|THU 09/06/2018 12:27:34|THU 09/06/2018 12:30:00|Lunch Stop",
            "3597|THU 09/06/2018 17:33:21|THU 09/06/2018 17:30:00|Interval Round",
            "3634|FRI 09/07/2018 06:50:35|FRI 09/07/2018 07:00:00|Shift Start",
            "3687|FRI 09/07/2018 12:03:54|FRI 09/07/2018 12:00:00|Lunch Start",
            "3688|FRI 09/07/2018 12:23:41|FRI 09/07/2018 12:30:00|Lunch Stop",
            "3716|FRI 09/07/2018 15:34:13|FRI 09/07/2018 15:30:00|Shift Stop",
            "3756|SAT 09/08/2018 05:55:36|SAT 09/08/2018 06:00:00|Interval Round",
            "3839|SAT 09/08/2018 12:03:37|SAT 09/08/2018 12:00:00|Interval Round"
        };

        JsonObject expected = buildExpected(
                "28DC3FB8",
                "104",
                2340,
                "2.50%",
                rows
        );

        assertPayPeriodJSON(3634, expected);
    }

    /**
     * Tests a first-shift pay period identified by a Saturday punch.
     * Verifies weekday and weekend punches totaling 2880 minutes,
     * with -20.00% absenteeism representing work above scheduled hours.
     *
     * @throws Exception if test data retrieval or JSON processing fails
     */
    @Test
    public void testJSONShift1Weekend() throws Exception {

        String[] rows = {
            "508|MON 08/06/2018 06:54:17|MON 08/06/2018 07:00:00|Shift Start",
            "565|MON 08/06/2018 15:32:18|MON 08/06/2018 15:30:00|Shift Stop",
            "619|TUE 08/07/2018 06:54:42|TUE 08/07/2018 07:00:00|Shift Start",
            "702|TUE 08/07/2018 16:32:47|TUE 08/07/2018 16:30:00|Interval Round",
            "739|WED 08/08/2018 06:54:30|WED 08/08/2018 07:00:00|Shift Start",
            "814|WED 08/08/2018 16:32:41|WED 08/08/2018 16:30:00|Interval Round",
            "851|THU 08/09/2018 06:53:58|THU 08/09/2018 07:00:00|Shift Start",
            "927|THU 08/09/2018 15:33:16|THU 08/09/2018 15:30:00|Shift Stop",
            "975|FRI 08/10/2018 06:54:25|FRI 08/10/2018 07:00:00|Shift Start",
            "1074|FRI 08/10/2018 15:35:35|FRI 08/10/2018 15:30:00|Shift Stop",
            "1087|SAT 08/11/2018 05:54:58|SAT 08/11/2018 06:00:00|Interval Round",
            "1162|SAT 08/11/2018 12:04:02|SAT 08/11/2018 12:00:00|Interval Round"
        };

        JsonObject expected = buildExpected(
                "F1EE0555",
                "105",
                2880,
                "-20.00%",
                rows
        );

        assertPayPeriodJSON(1087, expected);
    }

    /**
     * Tests a second-shift pay period that includes Saturday work.
     * Verifies shift boundary adjustments, a dock penalty, interval
     * rounding, and punches requiring no interval adjustment.
     * Expected totals are 3090 minutes and -28.75% absenteeism.
     *
     * @throws Exception if test data retrieval or JSON processing fails
     */
    @Test
    public void testJSONShift2Weekend() throws Exception {

        String[] rows = {
            "4809|MON 09/17/2018 11:30:37|MON 09/17/2018 11:30:00|None",
            "4880|MON 09/17/2018 20:32:06|MON 09/17/2018 20:30:00|Shift Stop",
            "4943|TUE 09/18/2018 11:59:33|TUE 09/18/2018 12:00:00|Shift Start",
            "5004|TUE 09/18/2018 21:30:27|TUE 09/18/2018 21:30:00|None",
            "5091|WED 09/19/2018 12:07:51|WED 09/19/2018 12:15:00|Shift Dock",
            "5162|WED 09/19/2018 22:31:05|WED 09/19/2018 22:30:00|Interval Round",
            "5228|THU 09/20/2018 11:57:30|THU 09/20/2018 12:00:00|Shift Start",
            "5307|THU 09/20/2018 22:30:31|THU 09/20/2018 22:30:00|None",
            "5383|FRI 09/21/2018 11:52:08|FRI 09/21/2018 12:00:00|Shift Start",
            "5455|FRI 09/21/2018 20:30:51|FRI 09/21/2018 20:30:00|Shift Stop",
            "5463|SAT 09/22/2018 05:49:00|SAT 09/22/2018 05:45:00|Interval Round",
            "5541|SAT 09/22/2018 12:04:15|SAT 09/22/2018 12:00:00|Interval Round"
        };

        JsonObject expected = buildExpected(
                "08D01475",
                "104",
                3090,
                "-28.75%",
                rows
        );

        assertPayPeriodJSON(4943, expected);
    }
}