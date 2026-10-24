package edu.jsu.mcis.cs310.tas_fa26;

import edu.jsu.mcis.cs310.tas_fa26.dao.BadgeDAO;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOFactory;
import edu.jsu.mcis.cs310.tas_fa26.dao.PunchDAO;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests punch creation and department terminal authorization.
 * Covers authorized punches, unauthorized punches, administrative
 * entries from terminal zero, and null input.
 *
 * @author Arun Kamar Yadav
 */
public class PunchCreateTest {

    /** Provides access to the database and DAOs used by the tests. */
    private DAOFactory daoFactory;

    /** Creates and retrieves punch records for verification. */
    private PunchDAO punchDAO;

    /** Retrieves the employee badges used in the tests. */
    private BadgeDAO badgeDAO;

    /**
     * Initializes the DAO factory, punch DAO, and badge DAO
     * before each test.
     */
    @Before
    public void setup() {
        daoFactory = new DAOFactory("tas.jdbc");
        punchDAO = daoFactory.getPunchDAO();
        badgeDAO = daoFactory.getBadgeDAO();
    }

    /**
     * Inserts an authorized punch, retrieves the inserted record,
     * and verifies its generated ID and stored properties.
     *
     * @param terminalid the terminal from which the punch originated
     * @param badgeid the ID of an existing employee badge
     * @param punchtype the event type of the new punch
     */
    private void assertSuccessfulCreate(
            int terminalid, String badgeid, EventType punchtype) {

        Badge badge = badgeDAO.find(badgeid);
        assertNotNull("Test badge should exist: " + badgeid, badge);

        Punch original = new Punch(terminalid, badge, punchtype);

        assertNull("New punch should have no ID", original.getId());

        int punchid = punchDAO.create(original);

        assertTrue(
                "Authorized punch should return a positive ID",
                punchid > 0
        );

        Punch retrieved = punchDAO.find(punchid);

        assertNotNull("Inserted punch should be retrievable", retrieved);
        assertNotNull("Retrieved punch should contain a badge",
                retrieved.getBadge());

        assertEquals(Integer.valueOf(punchid), retrieved.getId());
        assertEquals(badgeid, retrieved.getBadge().getId());
        assertEquals(Integer.valueOf(terminalid),
                retrieved.getTerminalid());
        assertEquals(punchtype, retrieved.getPunchtype());

        // Database timestamps are stored with whole-second precision.
        assertEquals(
                original.getOriginaltimestamp().withNano(0),
                retrieved.getOriginaltimestamp()
        );
    }

    /**
     * Attempts to create a punch from an unauthorized terminal
     * and verifies that the method returns zero.
     *
     * @param terminalid a terminal not authorized for the employee
     * @param badgeid the ID of an existing employee badge
     * @param punchtype the event type of the attempted punch
     */
    private void assertRejectedCreate(
            int terminalid, String badgeid, EventType punchtype) {

        Badge badge = badgeDAO.find(badgeid);
        assertNotNull("Test badge should exist: " + badgeid, badge);

        Punch punch = new Punch(terminalid, badge, punchtype);

        assertEquals(
                "Unauthorized punch should return zero",
                0,
                punchDAO.create(punch)
        );
    }

    /**
     * Verifies that an Assembly employee can clock in
     * using the department's authorized terminal.
     */
    @Test
    public void testCreatePunch1() {
        // Assembly employees use terminal 103.
        assertSuccessfulCreate(
                103, "021890C0", EventType.CLOCK_IN
        );
    }

    /**
     * Verifies that a Cleaning employee can clock out
     * using the department's authorized terminal.
     */
    @Test
    public void testAuthorizedCleaningPunch() {
        // Cleaning employees use terminal 107.
        assertSuccessfulCreate(
                107, "2A5620A0", EventType.CLOCK_OUT
        );
    }

    /**
     * Verifies that a Warehouse employee can clock in
     * using the department's authorized terminal.
     */
    @Test
    public void testAuthorizedWarehousePunch() {
        // Warehouse employees use terminal 106.
        assertSuccessfulCreate(
                106, "C1E4758D", EventType.CLOCK_IN
        );
    }

    /**
     * Verifies that an Assembly employee's clock-in punch
     * is rejected when entered at the Cleaning terminal.
     */
    @Test
    public void testUnauthorizedAssemblyPunch() {
        // Cleaning's terminal is not authorized for Assembly.
        assertRejectedCreate(
                107, "021890C0", EventType.CLOCK_IN
        );
    }

    /**
     * Verifies that a Cleaning employee's clock-out punch
     * is rejected when entered at the Assembly terminal.
     */
    @Test
    public void testUnauthorizedCleaningPunch() {
        // Assembly's terminal is not authorized for Cleaning.
        assertRejectedCreate(
                103, "2A5620A0", EventType.CLOCK_OUT
        );
    }

    /**
     * Verifies that a Warehouse employee's clock-in punch
     * is rejected when entered at the Cleaning terminal.
     */
    @Test
    public void testUnauthorizedWarehousePunch() {
        // Cleaning's terminal is not authorized for Warehouse.
        assertRejectedCreate(
                107, "C1E4758D", EventType.CLOCK_IN
        );
    }

    /**
     * Verifies that an administrative clock-out punch for
     * an Assembly employee is accepted from terminal zero.
     */
    @Test
    public void testAdministrativeAssemblyPunch() {
        // Terminal zero bypasses department authorization.
        assertSuccessfulCreate(
                0, "021890C0", EventType.CLOCK_OUT
        );
    }

    /**
     * Verifies that an administrative clock-in punch for
     * a Cleaning employee is accepted from terminal zero.
     */
    @Test
    public void testAdministrativeCleaningPunch() {
        assertSuccessfulCreate(
                0, "2A5620A0", EventType.CLOCK_IN
        );
    }

    /**
     * Verifies that passing a null punch to create()
     * returns zero.
     */
    @Test
    public void testNullPunchRejected() {
        assertEquals(0, punchDAO.create(null));
    }
}