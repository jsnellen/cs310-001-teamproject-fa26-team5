package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.Jsonable;
import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.io.IOException;
import java.io.Writer;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;

/**
 * Represents the shift parameters for a single business day
 * and supports their serialization to JSON.
 *
 * @author Ahmad Ogletree
 * @author Arun Kumar Yadav
 */
public class DailySchedule implements Jsonable {

    /** The scheduled starting time of the shift. */
    private LocalTime shiftstart;

    /** The scheduled ending time of the shift. */
    private LocalTime shiftstop;

    /** The scheduled starting time of the lunch break. */
    private LocalTime lunchstart;

    /** The scheduled ending time of the lunch break. */
    private LocalTime lunchstop;

    /** The interval, in minutes, used for punch rounding. */
    private Integer roundinterval;

    /** The allowed grace period, in minutes, at shift boundaries. */
    private Integer graceperiod;

    /** The dock penalty, in minutes, applied outside the grace period. */
    private Integer dockpenalty;

    /** The daily work threshold, in minutes, above which lunch may be deducted. */
    private Integer lunchthreshold;

    /** Formats JSON time values using the 24-hour HH:mm:ss format. */
    private static final DateTimeFormatter JSON_TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    /**
     * Creates a daily schedule from a map of schedule rules.
     *
     * @param ruleSet the map containing shift and lunch times,
     *                rounding interval, grace period, dock penalty,
     *                and lunch threshold
     */
    public DailySchedule(HashMap<String, String> ruleSet) {

        shiftstart = LocalTime.parse(ruleSet.get("shiftstart"));
        shiftstop = LocalTime.parse(ruleSet.get("shiftstop"));
        lunchstart = LocalTime.parse(ruleSet.get("lunchstart"));
        lunchstop = LocalTime.parse(ruleSet.get("lunchstop"));

        roundinterval = Integer.valueOf(ruleSet.get("roundinterval"));
        graceperiod = Integer.valueOf(ruleSet.get("graceperiod"));
        dockpenalty = Integer.valueOf(ruleSet.get("dockpenalty"));
        lunchthreshold = Integer.valueOf(ruleSet.get("lunchthreshold"));
    }

    /**
     * Gets the scheduled starting time of the shift.
     *
     * @return the shift start time
     */
    public LocalTime getShiftStart() {
        return shiftstart;
    }

    /**
     * Gets the scheduled ending time of the shift.
     *
     * @return the shift stop time
     */
    public LocalTime getShiftStop() {
        return shiftstop;
    }

    /**
     * Gets the scheduled starting time of the lunch break.
     *
     * @return the lunch start time
     */
    public LocalTime getLunchStart() {
        return lunchstart;
    }

    /**
     * Gets the scheduled ending time of the lunch break.
     *
     * @return the lunch stop time
     */
    public LocalTime getLunchStop() {
        return lunchstop;
    }

    /**
     * Gets the interval used for punch rounding.
     *
     * @return the rounding interval in minutes
     */
    public Integer getRoundInterval() {
        return roundinterval;
    }

    /**
     * Gets the grace period allowed at the start and end of the shift.
     *
     * @return the grace period in minutes
     */
    public Integer getGracePeriod() {
        return graceperiod;
    }

    /**
     * Gets the penalty used to adjust qualifying late clock-in
     * and early clock-out punches outside the grace period.
     *
     * @return the dock penalty in minutes
     */
    public Integer getDockPenalty() {
        return dockpenalty;
    }

    /**
     * Gets the daily work threshold that must be exceeded
     * before an automatic lunch deduction may apply.
     *
     * @return the lunch threshold in minutes
     */
    public Integer getLunchThreshold() {
        return lunchthreshold;
    }
    
    /**
     * Sets the {@code shiftstart} field to a new value.
     * 
     * @param shiftstart the new value for the start of the shift
     */
    public void setShiftStart(LocalTime shiftstart){
        this.shiftstart = shiftstart;
    }
    
    /**
     * Sets the {@code shiftstop} field to a new value
     * 
     * @param shiftstop the new value for the end of the shift
     */
    public void setShiftStop(LocalTime shiftstop){
        this.shiftstop = shiftstop;
    }
    
    /**
     * Sets the {@code lunchstart} field to a new value
     * 
     * @param lunchstart the new value for the start of lunch
     */
    public void setLunchStart(LocalTime lunchstart){
        this.lunchstart = lunchstart;
    }
    
    /**
     * Sets the {@code lunchstop} field to a new value
     * 
     * @param lunchstop the new value for the end of lunch
     */
    public void setLunchStop(LocalTime lunchstop){
        this.lunchstop = lunchstop;
    }
    
    /**
     * Sets the {@code roundinterval} field to a new value
     * 
     * @param roundinterval the new value for the rounding interval
     */
    public void setRoundInterval(Integer roundinterval){
        this.roundinterval = roundinterval;
    }
    
    /**
     * Sets the {@code graceperiod} field to a new value
     * @param graceperiod the new value for the grace period
     */
    public void setGracePeriod(Integer graceperiod){
        this.graceperiod = graceperiod;
    }
    
    /**
     * Sets the {@code dockpenalty} field to a new value
     * 
     * @param dockpenalty the new value for the dock penalty
     */
    public void setDockPenalty(Integer dockpenalty){
        this.dockpenalty = dockpenalty;
    }
    
    /**
     * Sets the {@code lunchthreshold} field to a new value
     * 
     * @param lunchthreshold the new value for the lunch threshold
     */
    public void setLunchThreshold(Integer lunchthreshold){
        this.lunchthreshold = lunchthreshold;
    }

    /**
     * Builds a JSON object containing this day's schedule rules.
     * Times use HH:mm:ss, and adjustment values remain numeric.
     *
     * @return a new JSON object containing the daily schedule
     */
    public JsonObject toJsonObject() {

        JsonObject json = new JsonObject();

        json.put("shiftstart", shiftstart.format(JSON_TIME_FORMAT));
        json.put("shiftstop", shiftstop.format(JSON_TIME_FORMAT));
        json.put("lunchstart", lunchstart.format(JSON_TIME_FORMAT));
        json.put("lunchstop", lunchstop.format(JSON_TIME_FORMAT));

        json.put("graceperiod", graceperiod);
        json.put("dockpenalty", dockpenalty);
        json.put("roundinterval", roundinterval);
        json.put("lunchthreshold", lunchthreshold);

        return json;
    }

    /**
     * Serializes this day's schedule rules to JSON.
     *
     * @return the daily schedule as a JSON string
     */
    @Override
    public String toJson() {
        return Jsoner.serialize(toJsonObject());
    }

    /**
     * Writes this day's schedule rules as JSON.
     * Supports serialization within other JSON objects.
     * Does not close or flush the supplied writer.
     *
     * @param writable the writer receiving the JSON
     * @throws IOException if writing fails
     */
    @Override
    public void toJson(final Writer writable) throws IOException {
        toJsonObject().toJson(writable);
    }
}