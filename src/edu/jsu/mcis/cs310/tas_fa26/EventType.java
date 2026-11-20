package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.*;

/**
 * An enumeration representing event types.
 * 
 * @author Jay Snellen
 * @author Ahmad Ogletree
 */
public enum EventType implements JsonKey {

    /**
     * Represents clocking out.
     */
    CLOCK_OUT("CLOCK OUT"),
    
    /**
     * Represents clocking in.
     */
    CLOCK_IN("CLOCK IN"),
    
    /**
     * Represents a time out event.
     */
    TIME_OUT("TIME OUT");

    /**
     * The description of the event.
     */
    private final String description;
    
    /**
     * A list of all {@code EventType} values.
     */
    private static final EventType[] VALUES = values();

    /**
     * Creates an event type enumeration with a supplied description.
     * 
     * @param d the description of the event type
     */
    private EventType(String d) {
        description = d;
    }

    /**
     * Returns a {@code String} representation of the event type.
     * 
     * @return the description of the event type
     */
    @Override
    public String toString() {
        return description;
    }
    
    /**
     * Obtains the key name of the event type.
     * @return the employee type key converted to lowercase
     */
    @Override
    public String getKey() {
        return this.name().toLowerCase();
    }
    
    /**
     * Obtains the value of the event type.
     * @return the supplied description of the employee type enum
     */
    @Override
    public Object getValue() {
        return this.description;
    }
    
    /**
     * Converts the {@code EventType} enum to a serialized JSON string
     * @return the event enumeration as a serialized JSON string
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
