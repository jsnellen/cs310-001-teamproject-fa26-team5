package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.*;

public enum EventType implements JsonKey {

    CLOCK_OUT("CLOCK OUT"),
    CLOCK_IN("CLOCK IN"),
    TIME_OUT("TIME OUT");

    private final String description;
    
    private static final EventType[] VALUES = values();

    private EventType(String d) {
        description = d;
    }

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
