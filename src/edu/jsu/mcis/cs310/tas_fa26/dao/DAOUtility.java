package edu.jsu.mcis.cs310.tas_fa26.dao;

import java.time.*;
import java.util.*;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import com.github.cliftonlabs.json_simple.*;
import edu.jsu.mcis.cs310.tas_fa26.Punch;

/**
 * 
 * Utility class for DAOs.  This is a final, non-constructable class containing
 * common DAO logic and other repeated and/or standardized code, refactored into
 * individual static methods.
 * 
 */
public final class DAOUtility {
    
    public static String getPunchListAsJSON(ArrayList<Punch> dailypunchlist){
        
        String result = "";
        
        if(dailypunchlist != null){
            
            DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern(
                        "EEE MM/dd/yyyy HH:mm:ss",
                        Locale.US
                );
            
            JsonArray jsonData = new JsonArray();
            
            for(Punch punch: dailypunchlist){
                
                JsonObject punchData = new JsonObject();
                
                punchData.put("id", String.valueOf(punch.getId()));
                punchData.put("badgeid", String.valueOf(punch.getBadge().getId()));
                punchData.put("terminalid", String.valueOf(punch.getTerminalid()));
                punchData.put("punchtype", String.valueOf(punch.getPunchtype()));
                punchData.put("adjustmenttype", String.valueOf(punch.getAdjustmenttype()));
                punchData.put("originaltimestamp", String.valueOf(punch.getOriginaltimestamp()
                        .format(formatter).toUpperCase(Locale.US)));
                punchData.put("adjustedtimestamp", String.valueOf(punch.getAdjustedtimestamp()
                        .format(formatter).toUpperCase(Locale.US)));
                
                jsonData.add(punchData);
                
            }
            
            result = Jsoner.serialize(jsonData);
            
        }
        
        return result;
        
    }

}