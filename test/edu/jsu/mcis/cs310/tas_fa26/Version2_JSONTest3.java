package edu.jsu.mcis.cs310.tas_fa26;

import edu.jsu.mcis.cs310.tas_fa26.dao.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import com.github.cliftonlabs.json_simple.*;
import java.math.BigDecimal;
import java.io.*;

import org.junit.*;
import static org.junit.Assert.*;

public class Version2_JSONTest3 {
    
    private DAOFactory daoFactory;

    @Before
    public void setup() {

        daoFactory = new DAOFactory("tas.jdbc");

    }
    
    @Test
    public void testBadge1() {
        
        try {
        
            BadgeDAO badgeDao = daoFactory.getBadgeDAO();

            /* Expected JSON Data */

            String expectedJSON = "{\"id\":\"DF19620C\",\"description\":\"Forte, Genoveva G\"}";
            JsonObject expected = (JsonObject)(Jsoner.deserialize(expectedJSON));

            /* Get Badge */

            Badge b = badgeDao.find("DF19620C");

            /* JSON Conversion */

            String actualJSON = b.toJson();
            JsonObject actual = (JsonObject)(Jsoner.deserialize(actualJSON));

            /* Compare to Expected JSON */

            assertEquals(expected, actual);
            
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        
    }
    
    @Test
    public void testBadge2() throws Exception  {

        /* Expected JSON Data */

        String expectedJSON = "{\"id\":\"SC324\",\"description\":\"Security\"}";
        JsonObject expected = (JsonObject)(Jsoner.deserialize(expectedJSON));

        /* Create Badge */

        Badge badge = new Badge("SC324", "Security");

        /* JSON Conversion */

        String actualJSON = badge.toJson();
        JsonObject actual = (JsonObject)(Jsoner.deserialize(actualJSON));

        /* Compare to Expected JSON */

        assertEquals(expected, actual);

    }

    @Test
    public void testBadge3() throws Exception  {

        /* Expected JSON Data */

        String expectedJSON = "{\"id\":\"M627\",\"description\":\"Manager\"}";
        JsonObject expected = (JsonObject)(Jsoner.deserialize(expectedJSON));

        /* Create Badge */

        Badge badge = new Badge("M627", "Manager");

        /* JSON Conversion */

        StringWriter writable = new StringWriter();
        badge.toJson(writable);
        JsonObject actual = (JsonObject)(Jsoner.deserialize(writable.toString()));

        /* Compare to Expected JSON */

        assertEquals(expected, actual);

    }
    
    @Test
    public void testDepartment1() {
        
        JsonObject expected = Jsoner.deserialize("{\"id\": \"expected\"}", new JsonObject());
        JsonObject actual = Jsoner.deserialize("{\"id\": \"actual\"}", new JsonObject());
        
        try {
        
            DepartmentDAO departmentDao = daoFactory.getDepartmentDAO();

            /* Expected JSON Data */

            String expectedJSON = "{\"id\":3,\"description\":\"Warehouse\",\"terminalid\":106}";
            expected = (JsonObject)(Jsoner.deserialize(expectedJSON));

            /* Get Department */

            Department d = departmentDao.find(3);

            /* JSON Conversion */

            String actualJSON = d.toJson();
            actual = (JsonObject)(Jsoner.deserialize(actualJSON));
            
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        
        /* Compare to Expected JSON */

        assertEquals(expected, actual);
        
    }
    
    @Test
    public void testDepartment2() {

        Department department = new Department(7, "Security", "912");

        JsonObject json = Jsoner.deserialize(department.toJson(), new JsonObject());

        assertEquals(7, ((Number) json.get("id")).intValue());
        assertEquals("Security", json.get("description"));
        assertEquals(912, ((Number) json.get("terminalid")).intValue());

    }
    
    @Test
    public void testDepartment3() {

        Department department = new Department(12, "Human Resources", "0142");

        JsonObject json = Jsoner.deserialize(department.toJson(), new JsonObject());

        assertEquals(12, ((Number) json.get("id")).intValue());
        assertEquals("Human Resources", json.get("description"));
        assertEquals(142, ((Number) json.get("terminalid")).intValue());

    }
    
    @Test
    public void testShift1() {
        
        JsonObject expected = Jsoner.deserialize("{\"id\": \"expected\"}", new JsonObject());
        JsonObject actual = Jsoner.deserialize("{\"id\": \"actual\"}", new JsonObject());
        
        try {
        
            ShiftDAO shiftDao = daoFactory.getShiftDAO();

            /* Expected JSON Data */

            String expectedJSON = "{\"id\":1,\"description\":\"Shift 1\",\"defaultschedule\":{\"shiftstart\":\"07:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstart\":\"12:00:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"dockpenalty\":15,\"roundinterval\":15,\"lunchthreshold\":360},\"schedule\":{\"1\":{\"shiftstart\":\"07:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstart\":\"12:00:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"dockpenalty\":15,\"roundinterval\":15,\"lunchthreshold\":360},\"2\":{\"shiftstart\":\"07:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstart\":\"12:00:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"dockpenalty\":15,\"roundinterval\":15,\"lunchthreshold\":360},\"3\":{\"shiftstart\":\"07:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstart\":\"12:00:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"dockpenalty\":15,\"roundinterval\":15,\"lunchthreshold\":360},\"4\":{\"shiftstart\":\"07:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstart\":\"12:00:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"dockpenalty\":15,\"roundinterval\":15,\"lunchthreshold\":360},\"5\":{\"shiftstart\":\"07:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstart\":\"12:00:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"dockpenalty\":15,\"roundinterval\":15,\"lunchthreshold\":360}}}";
            expected = (JsonObject)(Jsoner.deserialize(expectedJSON));

            /* Get Shift */

            Shift s = shiftDao.find(1);

            /* JSON Conversion */

            String actualJSON = s.toJson();
            actual = (JsonObject)(Jsoner.deserialize(actualJSON));
            
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        
        /* Compare to Expected JSON */

        assertEquals(expected, actual);
        
    }
    
    @Test
    public void testEmployee1() {
        
        JsonObject expected = Jsoner.deserialize("{\"id\": \"expected\"}", new JsonObject());
        JsonObject actual = Jsoner.deserialize("{\"id\": \"actual\"}", new JsonObject());
        
        try {
        
            EmployeeDAO employeeDao = daoFactory.getEmployeeDAO();

            /* Expected JSON Data */

            String expectedJSON = "{\"id\":94,\"firstname\":\"Rose\",\"middlename\":\"R\",\"lastname\":\"Hill\",\"employeetype\":\"Temporary / Part-Time\",\"active\":\"01/08/2016\",\"inactive\":null,\"badge\":{\"description\":\"Hill, Rose R\",\"id\":\"C278A564\"},\"department\":{\"description\":\"Assembly\",\"id\":1,\"terminalid\":103},\"shift\":{\"schedule\":{\"1\":{\"lunchthreshold\":360,\"dockpenalty\":15,\"lunchstart\":\"12:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"roundinterval\":15,\"shiftstart\":\"07:00:00\"},\"2\":{\"lunchthreshold\":360,\"dockpenalty\":15,\"lunchstart\":\"12:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"roundinterval\":15,\"shiftstart\":\"07:00:00\"},\"3\":{\"lunchthreshold\":360,\"dockpenalty\":15,\"lunchstart\":\"12:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"roundinterval\":15,\"shiftstart\":\"07:00:00\"},\"4\":{\"lunchthreshold\":360,\"dockpenalty\":15,\"lunchstart\":\"12:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"roundinterval\":15,\"shiftstart\":\"07:00:00\"},\"5\":{\"lunchthreshold\":360,\"dockpenalty\":15,\"lunchstart\":\"12:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"roundinterval\":15,\"shiftstart\":\"07:00:00\"}},\"description\":\"Shift 1\",\"id\":1,\"defaultschedule\":{\"lunchthreshold\":360,\"dockpenalty\":15,\"lunchstart\":\"12:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"roundinterval\":15,\"shiftstart\":\"07:00:00\"}}}";
            expected = (JsonObject)(Jsoner.deserialize(expectedJSON));

            /* Get Employee */

            Employee e = employeeDao.find(94);

            /* JSON Conversion */

            String actualJSON = e.toJson();
            actual = (JsonObject)(Jsoner.deserialize(actualJSON));
            
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        
        /* Compare to Expected JSON */
        
        assertEquals(expected, actual);
        
    }
    
    @Test
    public void testAbsenteeism1() {
        
        JsonObject expected = Jsoner.deserialize("{\"id\": \"expected\"}", new JsonObject());
        JsonObject actual = Jsoner.deserialize("{\"id\": \"actual\"}", new JsonObject());
        
        try {
        
            EmployeeDAO employeeDAO = daoFactory.getEmployeeDAO();
            PunchDAO punchDAO = daoFactory.getPunchDAO();

            /* Expected JSON Data */

            String expectedJSON = "{\"payperiod\":\"09/02/2018\",\"percentage\":2.5000,\"employee\":{\"id\":16,\"firstname\":\"Matthew\",\"middlename\":\"S\",\"lastname\":\"Woods\",\"employeetype\":\"Full-Time\",\"active\":\"07/28/2015\",\"inactive\":null,\"badge\":{\"id\":\"28DC3FB8\",\"description\":\"Woods, Matthew S\"},\"department\":{\"id\":4,\"description\":\"Grinding\",\"terminalid\":104},\"shift\":{\"id\":1,\"description\":\"Shift 1\",\"defaultschedule\":{\"shiftstart\":\"07:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstart\":\"12:00:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"dockpenalty\":15,\"roundinterval\":15,\"lunchthreshold\":360},\"schedule\":{\"1\":{\"shiftstart\":\"07:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstart\":\"12:00:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"dockpenalty\":15,\"roundinterval\":15,\"lunchthreshold\":360},\"2\":{\"shiftstart\":\"07:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstart\":\"12:00:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"dockpenalty\":15,\"roundinterval\":15,\"lunchthreshold\":360},\"3\":{\"shiftstart\":\"07:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstart\":\"12:00:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"dockpenalty\":15,\"roundinterval\":15,\"lunchthreshold\":360},\"4\":{\"shiftstart\":\"07:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstart\":\"12:00:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"dockpenalty\":15,\"roundinterval\":15,\"lunchthreshold\":360},\"5\":{\"shiftstart\":\"07:00:00\",\"shiftstop\":\"15:30:00\",\"lunchstart\":\"12:00:00\",\"lunchstop\":\"12:30:00\",\"graceperiod\":5,\"dockpenalty\":15,\"roundinterval\":15,\"lunchthreshold\":360}}}}}";
            expected = (JsonObject)(Jsoner.deserialize(expectedJSON));

            /* Get Punch/Employee Objects */

            Punch p = punchDAO.find(3634);
            Employee e = employeeDAO.find(p.getBadge());
            Shift s = e.getShift();
            Badge b = e.getBadge();

            /* Get Pay Period Punch List */

            LocalDate ts = p.getOriginaltimestamp().toLocalDate();
            LocalDate begin = ts.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
            LocalDate end = begin.with(TemporalAdjusters.next(DayOfWeek.SATURDAY));

            ArrayList<Punch> punchlist = punchDAO.list(b, begin, end);

            /* Adjust Punch List */

            for (Punch punch : punchlist) {
                punch.adjust(s);
            }

            /* Compute Total Absenteeism for Pay Period */

            BigDecimal percentage = DAOUtility.calculateAbsenteeism(punchlist, s);

            /* Create/Serialize Absenteeism Object */

            Absenteeism a = new Absenteeism(e, ts, percentage);

            String actualJSON = a.toJson();
            actual = (JsonObject)(Jsoner.deserialize(actualJSON));
        
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        
        /* Compare to Expected JSON */

        assertEquals(expected, actual);
        
    }
    
    @Test
    public void testPunch1() {
        
        JsonArray expected = new JsonArray();
        JsonObject j1 = null, j2 = null, j3 = null, j4 = null;
        
        try {

            PunchDAO punchDAO = daoFactory.getPunchDAO();
            ShiftDAO shiftDAO = daoFactory.getShiftDAO();
            
            /* Expected JSON Data */

            String expectedJSON = "[{\"id\":3634,\"terminalid\":104,\"eventtype\":\"CLOCK IN\",\"badge\":{\"description\":\"Woods, Matthew S\",\"id\":\"28DC3FB8\"},\"originaltimestamp\":\"Fri 09/07/2018 06:50:35\",\"adjustedtimestamp\":\"Fri 09/07/2018 07:00:00\",\"adjustmenttype\":\"Shift Start\"},{\"id\":3687,\"terminalid\":104,\"eventtype\":\"CLOCK OUT\",\"badge\":{\"description\":\"Woods, Matthew S\",\"id\":\"28DC3FB8\"},\"originaltimestamp\":\"Fri 09/07/2018 12:03:54\",\"adjustedtimestamp\":\"Fri 09/07/2018 12:00:00\",\"adjustmenttype\":\"Lunch Start\"},{\"id\":3688,\"terminalid\":104,\"eventtype\":\"CLOCK IN\",\"badge\":{\"description\":\"Woods, Matthew S\",\"id\":\"28DC3FB8\"},\"originaltimestamp\":\"Fri 09/07/2018 12:23:41\",\"adjustedtimestamp\":\"Fri 09/07/2018 12:30:00\",\"adjustmenttype\":\"Lunch Stop\"},{\"id\":3716,\"terminalid\":104,\"eventtype\":\"CLOCK OUT\",\"badge\":{\"description\":\"Woods, Matthew S\",\"id\":\"28DC3FB8\"},\"originaltimestamp\":\"Fri 09/07/2018 15:34:13\",\"adjustedtimestamp\":\"Fri 09/07/2018 15:30:00\",\"adjustmenttype\":\"Shift Stop\"}]";
            expected = (JsonArray)(Jsoner.deserialize(expectedJSON));
            
            /* Get Shoft/Punch Objects */

            Shift s1 = shiftDAO.find(1);

            Punch p1 = punchDAO.find(3634);
            Punch p2 = punchDAO.find(3687);
            Punch p3 = punchDAO.find(3688);
            Punch p4 = punchDAO.find(3716);

            /* Adjust Punches According to Shift Ruleset */

            p1.adjust(s1);
            p2.adjust(s1);
            p3.adjust(s1);
            p4.adjust(s1);

            /* Serialize Punches */
            
            j1 = Jsoner.deserialize(p1.toJson(), new JsonObject());
            j2 = Jsoner.deserialize(p2.toJson(), new JsonObject());
            j3 = Jsoner.deserialize(p3.toJson(), new JsonObject());
            j4 = Jsoner.deserialize(p4.toJson(), new JsonObject());
            
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        
        assertEquals(expected.get(0), j1);
        assertEquals(expected.get(1), j2);
        assertEquals(expected.get(2), j3);
        assertEquals(expected.get(3), j4);

    }
    
    @Test
    public void testEmployeeType(){
        
        String expectedJSON = "[{\"name\":\"PART_TIME\",\"description\":\"Temporary / Part-Time\",\"ordinal\":0},{\"name\":\"FULL_TIME\",\"description\":\"Full-Time\",\"ordinal\":1}]";
        JsonArray expected = Jsoner.deserialize(expectedJSON, new JsonArray());
        
        assertEquals(expectedJSON, EmployeeType.toJson());
        assertEquals(expected, Jsoner.deserialize(EmployeeType.toJson(), new JsonArray()));
        
    }
    
    @Test
    public void testEventType(){
        
        String expectedJSON = "[{\"name\":\"CLOCK_OUT\",\"description\":\"CLOCK OUT\",\"ordinal\":0},{\"name\":\"CLOCK_IN\",\"description\":\"CLOCK IN\",\"ordinal\":1},{\"name\":\"TIME_OUT\",\"description\":\"TIME OUT\",\"ordinal\":2}]";
        JsonArray expected = Jsoner.deserialize(expectedJSON, new JsonArray());
        
        assertEquals(expectedJSON, EventType.toJson());
        assertEquals(expected, Jsoner.deserialize(EventType.toJson(), new JsonArray()));
        
    }
    
    @Test
    public void testPunchAdjustmentType(){
        
        String expectedJSON = "[{\"name\":\"NONE\",\"description\":\"None\",\"ordinal\":0},{\"name\":\"SHIFT_START\",\"description\":\"Shift Start\",\"ordinal\":1},{\"name\":\"SHIFT_STOP\",\"description\":\"Shift Stop\",\"ordinal\":2},{\"name\":\"SHIFT_DOCK\",\"description\":\"Shift Dock\",\"ordinal\":3},{\"name\":\"LUNCH_START\",\"description\":\"Lunch Start\",\"ordinal\":4},{\"name\":\"LUNCH_STOP\",\"description\":\"Lunch Stop\",\"ordinal\":5},{\"name\":\"INTERVAL_ROUND\",\"description\":\"Interval Round\",\"ordinal\":6}]";
        JsonArray expected = Jsoner.deserialize(expectedJSON, new JsonArray());
        
        assertEquals(expectedJSON, PunchAdjustmentType.toJson());
        assertEquals(expected, Jsoner.deserialize(PunchAdjustmentType.toJson(), new JsonArray()));
        
    }
    
}