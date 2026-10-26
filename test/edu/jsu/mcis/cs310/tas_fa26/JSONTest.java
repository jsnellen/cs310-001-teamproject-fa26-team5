package edu.jsu.mcis.cs310.tas_fa26;

import edu.jsu.mcis.cs310.tas_fa26.dao.BadgeDAO;
import edu.jsu.mcis.cs310.tas_fa26.dao.PunchDAO;
import edu.jsu.mcis.cs310.tas_fa26.dao.ShiftDAO;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOFactory;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOUtility;
import edu.jsu.mcis.cs310.tas_fa26.dao.PunchDAO;
import edu.jsu.mcis.cs310.tas_fa26.dao.ShiftDAO;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.util.ArrayList;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the JSON encoding of adjusted daily punch lists.
 * Covers first-shift weekday and weekend punches and
 * second-shift weekday punches.
 *
 * Compares decoded JSON objects so the order of object keys
 * does not affect the test results.
 *
 * @author Arun Kamar Yadav
 */
public class JSONTest {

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
     * Tests JSON encoding of first-shift weekday punches,
     * including shift start, lunch start, lunch stop,
     * and shift stop adjustments.
     *
     * @throws Exception if test data retrieval or JSON processing fails
     */
    @Test
    public void testJSONShift1Weekday() throws Exception {

        // Expected punch data after applying the first-shift rules.
        String expectedJSON =
                "["
                + "{\"originaltimestamp\":\"FRI 09/07/2018 06:50:35\","
                + "\"badgeid\":\"28DC3FB8\","
                + "\"adjustedtimestamp\":\"FRI 09/07/2018 07:00:00\","
                + "\"adjustmenttype\":\"Shift Start\","
                + "\"terminalid\":\"104\","
                + "\"id\":\"3634\","
                + "\"punchtype\":\"CLOCK IN\"},"

                + "{\"originaltimestamp\":\"FRI 09/07/2018 12:03:54\","
                + "\"badgeid\":\"28DC3FB8\","
                + "\"adjustedtimestamp\":\"FRI 09/07/2018 12:00:00\","
                + "\"adjustmenttype\":\"Lunch Start\","
                + "\"terminalid\":\"104\","
                + "\"id\":\"3687\","
                + "\"punchtype\":\"CLOCK OUT\"},"

                + "{\"originaltimestamp\":\"FRI 09/07/2018 12:23:41\","
                + "\"badgeid\":\"28DC3FB8\","
                + "\"adjustedtimestamp\":\"FRI 09/07/2018 12:30:00\","
                + "\"adjustmenttype\":\"Lunch Stop\","
                + "\"terminalid\":\"104\","
                + "\"id\":\"3688\","
                + "\"punchtype\":\"CLOCK IN\"},"

                + "{\"originaltimestamp\":\"FRI 09/07/2018 15:34:13\","
                + "\"badgeid\":\"28DC3FB8\","
                + "\"adjustedtimestamp\":\"FRI 09/07/2018 15:30:00\","
                + "\"adjustmenttype\":\"Shift Stop\","
                + "\"terminalid\":\"104\","
                + "\"id\":\"3716\","
                + "\"punchtype\":\"CLOCK OUT\"}"
                + "]";

        assertDailyJSON(3634, expectedJSON);
    }

    /**
     * Tests JSON encoding of first-shift weekend punches,
     * which use interval rounding instead of weekday shift rules.
     *
     * @throws Exception if test data retrieval or JSON processing fails
     */
    @Test
    public void testJSONShift1Weekend() throws Exception {

        // Expected weekend punch data after interval rounding.
        String expectedJSON =
                "["
                + "{\"originaltimestamp\":\"SAT 08/11/2018 05:54:58\","
                + "\"badgeid\":\"F1EE0555\","
                + "\"adjustedtimestamp\":\"SAT 08/11/2018 06:00:00\","
                + "\"adjustmenttype\":\"Interval Round\","
                + "\"terminalid\":\"105\","
                + "\"id\":\"1087\","
                + "\"punchtype\":\"CLOCK IN\"},"

                + "{\"originaltimestamp\":\"SAT 08/11/2018 12:04:02\","
                + "\"badgeid\":\"F1EE0555\","
                + "\"adjustedtimestamp\":\"SAT 08/11/2018 12:00:00\","
                + "\"adjustmenttype\":\"Interval Round\","
                + "\"terminalid\":\"105\","
                + "\"id\":\"1162\","
                + "\"punchtype\":\"CLOCK OUT\"}"
                + "]";

        assertDailyJSON(1087, expectedJSON);
    }

    /**
     * Tests JSON encoding of second-shift weekday punches,
     * including a shift start adjustment and a clock-out punch
     * that only requires seconds to be cleared.
     *
     * @throws Exception if test data retrieval or JSON processing fails
     */
    @Test
    public void testJSONShift2Weekday() throws Exception {

        // Expected punch data after applying the second-shift rules.
        String expectedJSON =
                "["
                + "{\"originaltimestamp\":\"TUE 09/18/2018 11:59:33\","
                + "\"badgeid\":\"08D01475\","
                + "\"adjustedtimestamp\":\"TUE 09/18/2018 12:00:00\","
                + "\"adjustmenttype\":\"Shift Start\","
                + "\"terminalid\":\"104\","
                + "\"id\":\"4943\","
                + "\"punchtype\":\"CLOCK IN\"},"

                + "{\"originaltimestamp\":\"TUE 09/18/2018 21:30:27\","
                + "\"badgeid\":\"08D01475\","
                + "\"adjustedtimestamp\":\"TUE 09/18/2018 21:30:00\","
                + "\"adjustmenttype\":\"None\","
                + "\"terminalid\":\"104\","
                + "\"id\":\"5004\","
                + "\"punchtype\":\"CLOCK OUT\"}"
                + "]";

        assertDailyJSON(4943, expectedJSON);
    }

    /**
     * Retrieves and adjusts the daily punch list associated with
     * a reference punch, converts it to JSON, and compares it
     * with the expected data.
     *
     * Shares the retrieval, validation, adjustment, and comparison
     * steps across all daily JSON tests.
     *
     * @param referencePunchId the ID of a punch identifying the badge
     *                         and date to test
     * @param expectedJSON the expected JSON representation of the list
     * @throws Exception if test data retrieval or JSON processing fails
     */
    private void assertDailyJSON(
            int referencePunchId,
            String expectedJSON) throws Exception {

        // Obtain the DAOs needed to retrieve the test data.
        BadgeDAO badgeDAO = daoFactory.getBadgeDAO();
        PunchDAO punchDAO = daoFactory.getPunchDAO();
        ShiftDAO shiftDAO = daoFactory.getShiftDAO();

        // Verify the reference punch and its badge exist.
        Punch referencePunch = punchDAO.find(referencePunchId);

        assertNotNull("Reference punch must exist", referencePunch);
        assertNotNull("Reference badge must exist",
                referencePunch.getBadge());

        // Retrieve and validate the employee's badge and shift.
        Badge badge =
                badgeDAO.find(referencePunch.getBadge().getId());

        assertNotNull("Badge must exist", badge);

        Shift shift = shiftDAO.find(badge);

        assertNotNull("Shift must exist", shift);

        // Retrieve punches for the reference punch's badge and date.
        ArrayList<Punch> dailyPunchList =
                punchDAO.list(
                        badge,
                        referencePunch.getOriginaltimestamp()
                                .toLocalDate()
                );

        assertNotNull("Punch list must exist", dailyPunchList);

        // Apply the shift rules before encoding the punch list.
        for (Punch punch : dailyPunchList) {
            punch.adjust(shift);
        }

        // Convert the adjusted punch list to JSON.
        String actualJSON =
                DAOUtility.getPunchListAsJSON(dailyPunchList);

        // Compare decoded objects to allow different JSON key ordering.
        Object expected = Jsoner.deserialize(expectedJSON);
        Object actual = Jsoner.deserialize(actualJSON);

        assertEquals(expected, actual);
    }
}