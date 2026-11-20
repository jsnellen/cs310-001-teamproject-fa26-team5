package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.*;

/**
 * An enumeration representing employee types.
 * 
 * @author Jay Snellen
 * @author Ahmad Ogletree
 */
public enum EmployeeType implements JsonKey {

    /**
     * Represents a Temporary or Part-Time employee
     */
    PART_TIME("Temporary / Part-Time"),
    
    /**
     * Represents a Full-Time employee
     */
    FULL_TIME("Full-Time");
    
    /**
     * The description of the employee type
     */
    private final String description;
    
    /**
     * A list of all {@code EmployeeType} values
     */
    private static final EmployeeType[] VALUES = values();

    /**
     * Creates an employee type enumeration with a supplied description.
     * 
     * @param d the description of the employee type
     */
    private EmployeeType(String d) {
        description = d;
    }

    /**
     * Returns a {@code String} representation of the employee type.
     * 
     * @return the description of the employee type
     */
    @Override
    public String toString() {
        return description;
    }
    
    /**
     * Obtains the key name of the employee type.
     * @return the employee type key converted to lowercase
     */
    @Override
    public String getKey() {
        return this.name().toLowerCase();
    }
    
    /**
     * Obtains the value of the employee type.
     * @return the supplied description of the employee type enum
     */
    @Override
    public Object getValue() {
        return this.description;
    }
    
    /**
     * Converts the {@code EmployeeType} enum to a serialized JSON string
     * @return the employee enumeration as a serialized JSON string
     */
    public static String toJson(){
        
        JsonArray json = new JsonArray();
        
        for(int i=0; i<VALUES.length; i++){
            JsonObject value = new JsonObject();
            value.put("ordinal", VALUES[i].ordinal());
            value.put("name", VALUES[i].name());
            value.put("description", VALUES[i].description);
            json.add(value);
        }
        
        return Jsoner.serialize(json);
        
    }
    
}
