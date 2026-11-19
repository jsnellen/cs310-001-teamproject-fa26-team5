package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.Jsonable;
import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.io.IOException;
import java.io.Writer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;

/**
 * Represents an employee with personal information, badge,
 * department, shift, and employee type.
 *
 * @author Omer Avci
 */
public class Employee implements Jsonable {

    /** The unique ID of the employee. */
    private int id;

    /** The employee's first name. */
    private String firstname;

    /** The employee's middle name. */
    private String middlename;

    /** The employee's last name. */
    private String lastname;

    /** The date and time the employee became active. */
    private LocalDateTime active;
    
    private LocalDateTime inactive;

    /** The badge assigned to the employee. */
    private Badge badge;

    /** The department the employee belongs to. */
    private Department department;

    /** The shift assigned to the employee. */
    private Shift shift;

    /** The employee's type. */
    private EmployeeType type;

    /**
     * Creates an employee with the given information.
     *
     * @param parameters a {@code HashMap} containing employee information
     */ 
    public Employee(HashMap<String, Object> parameters){
        
        this.firstname = (String) parameters.get("firstname");
        this.middlename = (String) parameters.get("middlename");
        this.lastname = (String) parameters.get("lastname");
        this.active = (LocalDateTime) parameters.get("active");
        this.inactive = (LocalDateTime) parameters.get("inactive");
        this.badge = (Badge) parameters.get("badge");
        this.department = (Department) parameters.get("department");
        this.shift = (Shift) parameters.get("shift");
        this.type = (EmployeeType) parameters.get("employeetype");
        
    }

    /**
     * Gets the employee ID.
     *
     * @return the employee ID
     */
    public int getId() {
        return id;
    }

    /**
     * Gets the employee's first name.
     *
     * @return the first name
     */
    public String getFirstname() {
        return firstname;
    }

    /**
     * Gets the employee's middle name.
     *
     * @return the middle name
     */
    public String getMiddlename() {
        return middlename;
    }

    /**
     * Gets the employee's last name.
     *
     * @return the last name
     */
    public String getLastname() {
        return lastname;
    }

    /**
     * Gets the employee's active date and time.
     *
     * @return the active date and time
     */
    public LocalDateTime getActive() {
        return active;
    }

    /**
     * Gets the employee's badge.
     *
     * @return the employee's badge
     */
    public Badge getBadge() {
        return badge;
    }

    /**
     * Gets the employee's department.
     *
     * @return the employee's department
     */
    public Department getDepartment() {
        return department;
    }

    /**
     * Gets the employee's shift.
     *
     * @return the employee's shift
     */
    public Shift getShift() {
        return shift;
    }

    /**
     * Gets the employee's type.
     *
     * @return the employee's type
     */
    public EmployeeType getType() {
        return type;
    }
    
    public LocalDateTime getInactive(){
        return inactive;
    }
    
    public void setId(int id){
        this.id = id;
    }
    
    public void setFirstname(String firstname){
        this.firstname = firstname;
    }
    
    public void setMiddlename(String middlename){
        this.middlename = middlename;
    }
    
    public void setLastname(String lastname){
        this.lastname = lastname;
    }
    
    public void setActive(LocalDateTime active){
        this.active = active;
    }
    
    public void setInactive(LocalDateTime inactive){
        this.inactive = inactive;
    }
    
    public void setBadge(Badge badge){
        this.badge = badge;
    }
    
    public void setDepartment(Department department){
        this.department = department;
    }
    
    public void setShift(Shift shift){
        this.shift = shift;
    }
    
    public void setEmployeetype(EmployeeType type){
        this.type = type;
    }

    /**
     * Converts this employee to JSON format.
     *
     * @return the employee represented as a JSON string
     */
    @Override
    public String toJson() {

        JsonObject json = toJsonObject();

        return Jsoner.serialize(json);
    }

    /**
     * Writes this employee in JSON format to the specified writer.
     *
     * @param writable the writer receiving the JSON data
     * @throws IOException if the JSON cannot be written
     */
    @Override
    public void toJson(final Writer writable) throws IOException {

        JsonObject json = toJsonObject();

        json.toJson(writable);
    }

    /**
     * Creates the JSON object used to serialize this employee.
     *
     * @return a JSON object containing the employee information
     */
    private JsonObject toJsonObject() {

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("MM/dd/yyyy");

        JsonObject json = new JsonObject();

        json.put("id", id);
        json.put("firstname", firstname);
        json.put("middlename", middlename);
        json.put("lastname", lastname);
        json.put("employeetype", type.toString());
        json.put("active", active.format(formatter));
        
        json.put("inactive", (inactive != null ? inactive.format(formatter) : inactive));

        json.put("badge", badge);
        json.put("department", department);
        json.put("shift", shift);

        return json;
    }

    /**
     * Returns the employee information as a formatted string.
     *
     * @return a string containing the employee's information
     */
    @Override
    public String toString() {

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("MM/dd/yyyy");

        return "ID #" + id
                + ": " + lastname + ", " + firstname + " " + middlename
                + " (#" + badge.getId() + "), Type: " + type
                + ", Department: " + department.getDescription()
                + ", Active: " + active.format(formatter);
    }
}