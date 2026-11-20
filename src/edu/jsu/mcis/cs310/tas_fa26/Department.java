package edu.jsu.mcis.cs310.tas_fa26;
import java.io.IOException;
import java.io.Writer;
import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsonable;
import com.github.cliftonlabs.json_simple.Jsoner;

/**
 * Represents a department in the system.
 * Stores department information, including its ID, description, and terminal ID.
 *
 * @author Vehbi Bera Papuccu
 */
public class Department implements Jsonable {

    /**
     * Description and terminal ID of the department.
     */
    private final String description, terminalid;
    
    /**
     * ID of the department.
     */
    private final int id;
    
    
    /**
     * Creates a Department with the given information.
     *
     * @param id the ID of the department
     * @param description the description of the department
     * @param terminalid the terminal ID associated with the department
     */
    public Department(int id, String description, String terminalid) {
        this.id = id;
        this.description = description;
        this.terminalid = terminalid;
    }

    /**
     * Returns the ID of the department.
     *
     * @return the department ID
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the description of the department.
     *
     * @return the department description
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Returns the terminal ID associated with the department.
     *
     * @return the department's terminal ID
     */
    public String getTerminalid() {
        return terminalid;
    }
    
    /**
     * Returns a string representation of the department.
     * The string includes the department ID, description, and terminal ID.
     *
     * @return a formatted string containing the department information
     */
    @Override
    public String toString() {

        StringBuilder s = new StringBuilder();

        s.append('#').append(id).append(' ');
        s.append('(').append(description).append(')');
        s.append(", Terminal ID: ").append(terminalid);
        
        return s.toString();

    }

    /**
     * Obtains a JSON object from the department data to be serialized.
     * @return the punch formatted to a JSON object
     */
    private JsonObject toJsonObject() {
        JsonObject json = new JsonObject();
        
        json.put("id", this.id);
        json.put("description", this.description);
        json.put("terminalid", Integer.valueOf(this.terminalid));
        return json;
    }
    
    /**
     * Converts the department to a serialized JSON string
     * @return the punch as a serialized JSON string
     */
    @Override
    public String toJson() {
        final JsonObject json = toJsonObject();
        return Jsoner.serialize(json);
    }
    
    /**
     * Writes the department formatted to a JSON object to the specified writer.
     * @param writable the writer receiving the JSON data
     * @throws IOException if the JSON cannot be written
     */
    @Override
    public void toJson(final Writer writable) throws IOException {
        final JsonObject json = toJsonObject();
        json.toJson(writable);
    }
}
