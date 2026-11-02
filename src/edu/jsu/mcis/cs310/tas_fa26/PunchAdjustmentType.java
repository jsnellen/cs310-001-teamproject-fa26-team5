package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.*;

public enum PunchAdjustmentType implements JsonKey {

    NONE("None"),
    SHIFT_START("Shift Start"),
    SHIFT_STOP("Shift Stop"),
    SHIFT_DOCK("Shift Dock"),
    LUNCH_START("Lunch Start"),
    LUNCH_STOP("Lunch Stop"),
    INTERVAL_ROUND("Interval Round");

    private final String description;
    
    private static final PunchAdjustmentType[] VALUES = values();

    private PunchAdjustmentType(String d) {
        description = d;
    }

    @Override
    public String toString() {
        return description;
    }
    
    /**
     * Obtains the key name of the punch adjustment type.
     * @return the punch adjustment type key converted to lowercase
     */
    @Override
    public String getKey() {
        return this.name().toLowerCase();
    }
    
    /**
     * Obtains the value of the punch adjustment type.
     * @return the supplied description of the punch adjustment type enum
     */
    @Override
    public Object getValue() {
        return this.description;
    }
    
    /**
     * Converts the {@code PunchAdjustmentType} enum to a serialized JSON string
     * @return the punch adjustment enumeration as a serialized JSON string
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
