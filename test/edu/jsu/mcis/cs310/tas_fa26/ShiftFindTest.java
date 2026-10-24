package edu.jsu.mcis.cs310.tas_fa26;

import edu.jsu.mcis.cs310.tas_fa26.dao.BadgeDAO;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOFactory;
import edu.jsu.mcis.cs310.tas_fa26.dao.ShiftDAO;
import java.time.LocalTime;
import org.junit.*;
import static org.junit.Assert.*;

/**
 * Tests shift retrieval by shift ID and employee badge.
 * Verifies formatted descriptions, scheduled times, durations,
 * and the early lunch shift assignment.
 *
 * @author Arun Kamar Yadav
 */
public class ShiftFindTest {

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
     * Verifies that shifts one, two, and three can be retrieved by ID
     * and that their formatted descriptions contain the expected
     * work hours, lunch times, and durations.
     */
    @Test
    public void testFindShiftByID1() {

        ShiftDAO shiftDAO = daoFactory.getShiftDAO();

        // Retrieve the three shift rulesets by their database IDs.
        Shift s1 = shiftDAO.find(1);
        Shift s2 = shiftDAO.find(2);
        Shift s3 = shiftDAO.find(3);

        assertNotNull(s1);
        assertNotNull(s2);
        assertNotNull(s3);

        // Compare each shift's formatted summary with the expected value.
        assertEquals(
                "Shift 1: 07:00 - 15:30 (510 minutes); Lunch: 12:00 - 12:30 (30 minutes)",
                s1.toString()
        );

        assertEquals(
                "Shift 2: 12:00 - 20:30 (510 minutes); Lunch: 16:30 - 17:00 (30 minutes)",
                s2.toString()
        );

        assertEquals(
                "Shift 1 Early Lunch: 07:00 - 15:30 (510 minutes); Lunch: 11:30 - 12:00 (30 minutes)",
                s3.toString()
        );
    }

    /**
     * Verifies that employee badges retrieve the correct assigned
     * shifts and that the resulting shift summaries match
     * the expected values.
     */
    @Test
    public void testFindShiftByBadge1() {

        ShiftDAO shiftDAO = daoFactory.getShiftDAO();
        BadgeDAO badgeDAO = daoFactory.getBadgeDAO();

        // Retrieve badges belonging to employees assigned different shifts.
        Badge b1 = badgeDAO.find("B6902696");
        Badge b2 = badgeDAO.find("76E920D9");
        Badge b3 = badgeDAO.find("4382D92D");

        assertNotNull(b1);
        assertNotNull(b2);
        assertNotNull(b3);

        // Find the shift assigned to each badge's employee.
        Shift s1 = shiftDAO.find(b1);
        Shift s2 = shiftDAO.find(b2);
        Shift s3 = shiftDAO.find(b3);

        assertNotNull(s1);
        assertNotNull(s2);
        assertNotNull(s3);

        assertEquals(
                "Shift 1: 07:00 - 15:30 (510 minutes); Lunch: 12:00 - 12:30 (30 minutes)",
                s1.toString()
        );

        assertEquals(
                "Shift 2: 12:00 - 20:30 (510 minutes); Lunch: 16:30 - 17:00 (30 minutes)",
                s2.toString()
        );

        assertEquals(
                "Shift 1 Early Lunch: 07:00 - 15:30 (510 minutes); Lunch: 11:30 - 12:00 (30 minutes)",
                s3.toString()
        );
    }

    /**
     * Verifies that the first shift's time getters return
     * the expected work and lunch start and stop times.
     */
    @Test
    public void testShiftTimes() {

        Shift shift = daoFactory.getShiftDAO().find(1);

        assertNotNull(shift);

        assertEquals(LocalTime.of(7, 0), shift.getShiftStart());
        assertEquals(LocalTime.of(15, 30), shift.getShiftStop());
        assertEquals(LocalTime.of(12, 0), shift.getLunchStart());
        assertEquals(LocalTime.of(12, 30), shift.getLunchStop());
    }

    /**
     * Verifies that the second shift lasts 510 minutes, including
     * its scheduled 30-minute lunch break.
     */
    @Test
    public void testShiftDurations() {

        Shift shift = daoFactory.getShiftDAO().find(2);

        assertNotNull(shift);

        assertEquals(Integer.valueOf(510), shift.getShiftDuration());
        assertEquals(Integer.valueOf(30), shift.getLunchDuration());
    }

    /**
     * Verifies that badge 4382D92D retrieves the early lunch shift,
     * with the expected ID, description, and lunch times.
     */
    @Test
    public void testEarlyLunchShiftByBadge() {

        Badge badge = daoFactory.getBadgeDAO().find("4382D92D");

        assertNotNull(badge);

        Shift shift = daoFactory.getShiftDAO().find(badge);

        assertNotNull(shift);

        assertEquals(Integer.valueOf(3), shift.getId());
        assertEquals("Shift 1 Early Lunch", shift.getDescription());
        assertEquals(LocalTime.of(11, 30), shift.getLunchStart());
        assertEquals(LocalTime.of(12, 0), shift.getLunchStop());
    }

}