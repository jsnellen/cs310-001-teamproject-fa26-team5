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

public class JSONTest {

    private DAOFactory daoFactory;

    @Before
    public void setup() {
        daoFactory = new DAOFactory("tas.jdbc");
    }

    @Test
    public void testJSONShift1Weekday() throws Exception {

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

    @Test
    public void testJSONShift1Weekend() throws Exception {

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

    @Test
    public void testJSONShift2Weekday() throws Exception {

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

    private void assertDailyJSON(
            int referencePunchId,
            String expectedJSON) throws Exception {

        BadgeDAO badgeDAO = daoFactory.getBadgeDAO();
        PunchDAO punchDAO = daoFactory.getPunchDAO();
        ShiftDAO shiftDAO = daoFactory.getShiftDAO();

        Punch referencePunch = punchDAO.find(referencePunchId);

        assertNotNull("Reference punch must exist", referencePunch);
        assertNotNull("Reference badge must exist",
                referencePunch.getBadge());

        Badge badge =
                badgeDAO.find(referencePunch.getBadge().getId());

        assertNotNull("Badge must exist", badge);

        Shift shift = shiftDAO.find(badge);

        assertNotNull("Shift must exist", shift);

        ArrayList<Punch> dailyPunchList =
                punchDAO.list(
                        badge,
                        referencePunch.getOriginaltimestamp()
                                .toLocalDate()
                );

        assertNotNull("Punch list must exist", dailyPunchList);

        for (Punch punch : dailyPunchList) {
            punch.adjust(shift);
        }

        String actualJSON =
                DAOUtility.getPunchListAsJSON(dailyPunchList);

        Object expected = Jsoner.deserialize(expectedJSON);
        Object actual = Jsoner.deserialize(actualJSON);

        assertEquals(expected, actual);
    }
}