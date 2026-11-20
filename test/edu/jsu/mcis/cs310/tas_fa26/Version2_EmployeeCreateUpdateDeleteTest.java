package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.*;
import edu.jsu.mcis.cs310.tas_fa26.dao.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import org.junit.*;
import static org.junit.Assert.*;

public class Version2_EmployeeCreateUpdateDeleteTest {

    private DAOFactory daoFactory;
    
    private Employee testEmployee1;

    @Before
    public void setup() {

        daoFactory = new DAOFactory("tas.jdbc");
        
        DepartmentDAO departmentDao = daoFactory.getDepartmentDAO();
        ShiftDAO shiftDao = daoFactory.getShiftDAO();
        
        /* Construct New Test Employee Object */

        LocalDateTime active = LocalDateTime.of(2017, 3, 27, 9, 30, 0, 0);
        EmployeeType type = EmployeeType.FULL_TIME;
        
        String firstname = "Nicole", middlename = "Marie", lastname = "Martino";
        Badge badge = new Badge(lastname + ", " + firstname + " " + middlename);
        
        HashMap<String, Object> params = new HashMap<>();
        
        params.put("department", departmentDao.find(5));
        params.put("shift", shiftDao.find(1));
        
        params.put("firstname", firstname);
        params.put("middlename", middlename);
        params.put("lastname", lastname);
        
        params.put("employeetype", type);
        params.put("active", active);
        
        params.put("badge", badge);
        
        testEmployee1 = new Employee(params);

    }

    @Test
    public void testCreateEmployee1() {
        
        int employeeid = 0;
        
        /* Acquire DAOs */
        
        EmployeeDAO employeeDao = daoFactory.getEmployeeDAO();
        BadgeDAO badgeDao = daoFactory.getBadgeDAO();
        
        /* Delete Existing Test Employee and Badge (if any) */
        
        Badge badge = testEmployee1.getBadge();
        
        Employee victim = employeeDao.find(badge);
        
        if (null != victim) {
            employeeDao.delete(victim.getId());
        }
        
        badgeDao.delete(badge.getId());
        
        /* Add Test Employee and Badge to Database */
        
        if (badgeDao.create(badge)) {
            
            employeeid = employeeDao.create(testEmployee1);
                    
        }
        
        /* Export Test Employee to JsonObject */
        
        JsonObject json1 = (Jsoner.deserialize(testEmployee1.toJson(), new JsonObject()));
        
        /* Get Test Employee from Database; Export to JsonObject */
        
        Employee employee = employeeDao.find(employeeid);
        
        JsonObject json2 = (Jsoner.deserialize((null != employee ? employee.toJson() : "{}"), new JsonObject()));
        
        /* Delete IDs from JsonObjects */
        
        json1.remove("id");
        json2.remove("id");
        
        /* Compare Test Employee JsonObjects */
        
        assertEquals(json1, json2);

    }
    
    @Test
    public void testUpdateEmployee1() {
        
        int employeeid = 0;
        JsonObject expected = Jsoner.deserialize("{\"badge\":{\"description\":\"Torres, Marie Nicole\",\"id\":\"3FE8BE36\"},\"firstname\":\"Nicole\",\"employeetype\":\"Temporary / Part-Time\",\"inactive\":\"09/29/2023\",\"shift\":{\"schedule\":{\"1\":{\"lunchthreshold\":360,\"dockpenalty\":15,\"lunchstart\":\"11:30:00\",\"lunchstop\":\"12:00:00\",\"shiftstop\":\"15:30:00\",\"graceperiod\":5,\"roundinterval\":15,\"shiftstart\":\"07:00:00\"},\"2\":{\"lunchthreshold\":360,\"dockpenalty\":15,\"lunchstart\":\"11:30:00\",\"lunchstop\":\"12:00:00\",\"shiftstop\":\"15:30:00\",\"graceperiod\":5,\"roundinterval\":15,\"shiftstart\":\"07:00:00\"},\"3\":{\"lunchthreshold\":360,\"dockpenalty\":15,\"lunchstart\":\"11:30:00\",\"lunchstop\":\"12:00:00\",\"shiftstop\":\"15:30:00\",\"graceperiod\":5,\"roundinterval\":15,\"shiftstart\":\"07:00:00\"},\"4\":{\"lunchthreshold\":360,\"dockpenalty\":15,\"lunchstart\":\"11:30:00\",\"lunchstop\":\"12:00:00\",\"shiftstop\":\"15:30:00\",\"graceperiod\":5,\"roundinterval\":15,\"shiftstart\":\"07:00:00\"},\"5\":{\"lunchthreshold\":360,\"dockpenalty\":15,\"lunchstart\":\"11:30:00\",\"lunchstop\":\"12:00:00\",\"shiftstop\":\"15:30:00\",\"graceperiod\":5,\"roundinterval\":15,\"shiftstart\":\"07:00:00\"}},\"description\":\"Shift 1 Early Lunch\",\"id\":3,\"defaultschedule\":{\"lunchthreshold\":360,\"dockpenalty\":15,\"lunchstart\":\"11:30:00\",\"lunchstop\":\"12:00:00\",\"shiftstop\":\"15:30:00\",\"graceperiod\":5,\"roundinterval\":15,\"shiftstart\":\"07:00:00\"}},\"middlename\":\"Marie\",\"active\":\"11/06/2018\",\"department\":{\"description\":\"Grinding\",\"id\":4,\"terminalid\":104},\"lastname\":\"Torres\"}", new JsonObject());
        JsonObject actual = Jsoner.deserialize("{\"id\": \"actual\"}", new JsonObject());
        
        /* Acquire DAOs */
        
        EmployeeDAO employeeDao = daoFactory.getEmployeeDAO();
        BadgeDAO badgeDao = daoFactory.getBadgeDAO();
        DepartmentDAO departmentDao = daoFactory.getDepartmentDAO();
        ShiftDAO shiftDao = daoFactory.getShiftDAO();
        
        /* Delete Existing Test Employee #1 and Badge (if any) */
        
        Badge badge = testEmployee1.getBadge();
        
        Employee victim = employeeDao.find(badge);
        
        if (null != victim) {
            employeeDao.delete(victim.getId());
        }
        
        badgeDao.delete(badge.getId());
        
        /* Add Test Employee and Badge to Database */
        
        if (badgeDao.create(badge)) {
            
            employeeid = employeeDao.create(testEmployee1);
                    
        }
        
        /* Get Test Employee from Database */
        
        Employee testEmployee2 = employeeDao.find(employeeid);
        
        /* Update Test Employee #2 */
        
        LocalDateTime active = LocalDateTime.of(2018, 11, 6, 8, 00, 0, 0);
        LocalDateTime inactive = LocalDateTime.of(2023, 9, 29, 8, 14, 30, 0);
        
        String firstname = "Marie", middlename = "Nicole", lastname = "Torres";
        testEmployee2.getBadge().setDescription(lastname + ", " + firstname + " " + middlename);
        
        testEmployee2.setLastname(lastname);
        testEmployee2.setDepartment(departmentDao.find(4));
        testEmployee2.setShift(shiftDao.find(3));
        
        testEmployee2.setEmployeetype(EmployeeType.PART_TIME);
        testEmployee2.setActive(active);
        testEmployee2.setInactive(inactive);
        
        /* Add Test Employee and Badge to Database */
        
        if (badgeDao.update(testEmployee2.getBadge())) {
            
            if (employeeDao.update(testEmployee2)) {
                
                Employee employee = employeeDao.find(employeeid);
                
                actual = (Jsoner.deserialize((null != employee ? employee.toJson() : "{}"), new JsonObject()));
                actual.remove("id");
                
            }
                    
        }
        
        /* Compare Test Employee JsonObjects */
        
        assertEquals(expected, actual);

    }
    
    @Test
    public void testDeleteEmployee1() {
        
        int employeeid = 0;
        Employee employee = testEmployee1;
        
        /* Acquire DAOs */
        
        EmployeeDAO employeeDao = daoFactory.getEmployeeDAO();
        BadgeDAO badgeDao = daoFactory.getBadgeDAO();
        
        /* Delete Existing Test Employee and Badge (if any) */
        
        Badge badge = testEmployee1.getBadge();
        
        Employee victim = employeeDao.find(badge);
        
        if (null != victim) {
            employeeDao.delete(victim.getId());
        }
        
        badgeDao.delete(badge.getId());
        
        /* Add Test Employee and Badge to Database */
        
        if (badgeDao.create(badge)) {
            
            employeeid = employeeDao.create(testEmployee1);
                    
        }
        
        /* Delete Test Employee from Database */
        
        if (employeeDao.delete(employeeid)) {
        
            employee = employeeDao.find(employeeid);
            
        }
        
        assertNull(employee);

    }
    
}