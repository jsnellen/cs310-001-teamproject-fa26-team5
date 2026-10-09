package edu.jsu.mcis.cs310.tas_fa26;

import edu.jsu.mcis.cs310.tas_fa26.dao.BadgeDAO;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOFactory;
import edu.jsu.mcis.cs310.tas_fa26.dao.PunchDAO;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class PunchCreateTest {

    private DAOFactory daoFactory;
    private PunchDAO punchDAO;
    private BadgeDAO badgeDAO;

    @Before
    public void setup() {
        daoFactory = new DAOFactory("tas.jdbc");
        punchDAO = daoFactory.getPunchDAO();
        badgeDAO = daoFactory.getBadgeDAO();
    }

    /*
     * Insert an authorized punch, retrieve it, and check
     * that all stored properties match.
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

    @Test
    public void testCreatePunch1() {
        // Assembly employees use terminal 103.
        assertSuccessfulCreate(
                103, "021890C0", EventType.CLOCK_IN
        );
    }

    @Test
    public void testAuthorizedCleaningPunch() {
        // Cleaning employees use terminal 107.
        assertSuccessfulCreate(
                107, "2A5620A0", EventType.CLOCK_OUT
        );
    }

    @Test
    public void testAuthorizedWarehousePunch() {
        // Warehouse employees use terminal 106.
        assertSuccessfulCreate(
                106, "C1E4758D", EventType.CLOCK_IN
        );
    }

    @Test
    public void testUnauthorizedAssemblyPunch() {
        // Cleaning's terminal is not authorized for Assembly.
        assertRejectedCreate(
                107, "021890C0", EventType.CLOCK_IN
        );
    }

    @Test
    public void testUnauthorizedCleaningPunch() {
        // Assembly's terminal is not authorized for Cleaning.
        assertRejectedCreate(
                103, "2A5620A0", EventType.CLOCK_OUT
        );
    }

    @Test
    public void testUnauthorizedWarehousePunch() {
        // Cleaning's terminal is not authorized for Warehouse.
        assertRejectedCreate(
                107, "C1E4758D", EventType.CLOCK_IN
        );
    }

    @Test
    public void testAdministrativeAssemblyPunch() {
        // Terminal zero bypasses department authorization.
        assertSuccessfulCreate(
                0, "021890C0", EventType.CLOCK_OUT
        );
    }

    @Test
    public void testAdministrativeCleaningPunch() {
        assertSuccessfulCreate(
                0, "2A5620A0", EventType.CLOCK_IN
        );
    }

    @Test
    public void testNullPunchRejected() {
        assertEquals(0, punchDAO.create(null));
    }
}