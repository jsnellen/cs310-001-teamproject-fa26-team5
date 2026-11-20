package edu.jsu.mcis.cs310.tas_fa26;
import java.io.IOException;
import java.io.Writer;
import java.util.zip.CRC32;
import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsonable;
import com.github.cliftonlabs.json_simple.Jsoner;

/**
 * Represents an employee's badge containing the badge's id and the name of the badge owner.
 * 
 * @author Jay Snellen
 */
public class Badge implements Jsonable {

    /**
     * The unique id of the badge.
     */
    private String id;
    
    /**
     * The full name of the badge owner.
     */
    private String description;
    
    /**
     * Creates a badge using the employee's full name to generate a unique hexadecimal id.
     * 
     * @param description the full name of the employee
     */
    public Badge(String description) {

        CRC32 crc = new CRC32();
        crc.update(description.getBytes());
        
        this.id = String.format("%8S", Long.toHexString(crc.getValue()))
                .replace(' ', '0');
        this.description = description;
        
    }

    /**
     * Creates a badge using an already-provided hexadecimal id and full name.
     * 
     * @param id the unique id of the badge
     * @param description the full name of the employee
     */
    public Badge(String id, String description) {
        this.id = id;
        this.description = description;
    }

    /**
     * Returns the id of the badge.
     * 
     * @return the badge's id
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the full name of the badge owner.
     * 
     * @return the employee's full name
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Sets the {@code id} field to a new value
     * 
     * @param id the new value for the badge id
     */
    public void setId(String id) {
        this.id = id;
    }
    
    /**
     * Sets the {@code description} field to a new value
     * 
     * @param description the new value for the badge description
     */
    public void setDescription(String description){
        this.description = description;
    }

    /**
     * Returns a {@code String} representation of the badge.
     */
    @Override
    public String toString() {

        StringBuilder s = new StringBuilder();

        s.append('#').append(id).append(' ');
        s.append('(').append(description).append(')');

        return s.toString();

    }
    
    /**
     * Obtains a JSON object from the badge data to be serialized.
     * @return the punch formatted to a JSON object
     */
    private JsonObject toJsonObject() {
        JsonObject json = new JsonObject();
        
        json.put("id", this.id);
        json.put("description", this.description);
        
        return json;
    }
    
    /**
     * Converts the badge to a serialized JSON string
     * @return the punch as a serialized JSON string
     */
    @Override
    public String toJson() {
        final JsonObject json = toJsonObject();
        return Jsoner.serialize(json);
    }
    
    /**
     * Writes the badge formatted to a JSON object to the specified writer.
     * @param writable the writer receiving the JSON data
     * @throws IOException if the JSON cannot be written
     */
    @Override
    public void toJson(final Writer writable) throws IOException {
        final JsonObject json = toJsonObject();
        json.toJson(writable);
    }
}
