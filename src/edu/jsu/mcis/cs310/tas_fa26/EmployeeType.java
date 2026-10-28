package edu.jsu.mcis.cs310.tas_fa26;

import java.io.Writer;
import java.io.IOException;
import com.github.cliftonlabs.json_simple.*;

public enum EmployeeType implements JsonKey {

    PART_TIME("Temporary / Part-Time"),
    FULL_TIME("Full-Time");
    private final String description;
    
    private static final EmployeeType[] VALUES = values();

    private EmployeeType(String d) {
        description = d;
    }

    @Override
    public String toString() {
        return description;
    }
    
    @Override
    public String getKey() {
        return this.name().toLowerCase();
    }
    
    @Override
    public Object getValue() {
        return this.description;
    }
    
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
