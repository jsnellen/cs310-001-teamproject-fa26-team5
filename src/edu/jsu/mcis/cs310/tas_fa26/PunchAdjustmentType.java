package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.*;

/**
 * An enumeration representing punch adjustment types.
 * @author aogle
 */
public enum PunchAdjustmentType implements JsonKey {

    /**
     * Represents no significant adjustment.
     */
    NONE("None"),
    
    /**
     * Represents an adjustment to the start of a shift.
     */
    SHIFT_START("Shift Start"),
    
    /**
     * Represents an adjustment to the end of a shift.
     */
    SHIFT_STOP("Shift Stop"),
    
    /**
     * Represents a shift dock.
     */
    SHIFT_DOCK("Shift Dock"),
    
    /**
     * Represents an adjustment to the start of lunch.
     */
    LUNCH_START("Lunch Start"),
    
    /**
     * Represents an adjustment to the end of lunch.
     */
    LUNCH_STOP("Lunch Stop"),
    
    /**
     * Represents an adjustment to the rounding interval.
     */
    INTERVAL_ROUND("Interval Round");

    /**
     * The description of the adjustment.
     */
    private final String description;
    
    /**
     * A list of all {@code PunchAdjustmentType} values.
     */
    private static final PunchAdjustmentType[] VALUES = values();

    /**
     * Creates a punch adjustment type enumeration with a supplied description.
     * 
     * @param d the description of the punch adjustment type
     */
    private PunchAdjustmentType(String d) {
        description = d;
    }

    /**
     * Returns a {@code String} representation of the punch adjustment type.
     * 
     * @return the description of the punch adjustment type.
     */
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
