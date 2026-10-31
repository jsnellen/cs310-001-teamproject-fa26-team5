package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.Jsonable;
import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.io.IOException;
import java.io.Writer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents an employee with personal information, badge,
 * department, shift, and employee type.
 *
 * @author Omer Avci
 */
public class Employee implements Jsonable {

    /** The unique ID of the employee. */
    private final int id;

    /** The employee's first name. */
    private final String firstname;

    /** The employee's middle name. */
    private final String middlename;

    /** The employee's last name. */
    private final String lastname;

    /** The date and time the employee became active. */
    private final LocalDateTime active;

    /** The badge assigned to the employee. */
    private final Badge badge;

    /** The department the employee belongs to. */
    private final Department department;

    /** The shift assigned to the employee. */
    private final Shift shift;

    /** The employee's type. */
    private final EmployeeType type;

    /**
     * Creates an employee with the given information.
     *
     * @param id the employee ID
     * @param firstname the employee's first name
     * @param middlename the employee's middle name
     * @param lastname the employee's last name
     * @param active the employee's active date and time
     * @param badge the employee's badge
     * @param department the employee's department
     * @param shift the employee's shift
     * @param type the employee's type
     */
    public Employee(int id, String firstname, String middlename, String lastname,
            LocalDateTime active, Badge badge, Department department,
            Shift shift, EmployeeType type) {

        this.id = id;
        this.firstname = firstname;
        this.middlename = middlename;
        this.lastname = lastname;
        this.active = active;
        this.badge = badge;
        this.department = department;
        this.shift = shift;
        this.type = type;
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
        json.put("inactive", null);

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