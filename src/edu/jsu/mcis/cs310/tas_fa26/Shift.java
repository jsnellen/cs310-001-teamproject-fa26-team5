package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.Jsonable;
import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.io.IOException;
import java.io.Writer;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;

/**
 * Represents a shift's default schedule and daily schedules,
 * including rules for adjusting punches and deducting lunch.
 * Supports serialization of the shift and its nested schedules.
 *
 * @author Arun Kamar Yadav
 */
public class Shift implements Jsonable {

    /** The unique ID of the shift. */
    private Integer id;

    /** The descriptive name of the shift. */
    private String description;

    /** The default schedule rule set. */
    private DailySchedule defaultschedule;

    /** The default shift duration in minutes, including lunch. */
    private Integer shiftduration;

    /** The default lunch break duration in minutes. */
    private Integer lunchduration;

    /** Daily schedules indexed by numeric day-of-week strings. */
    private final HashMap<String, DailySchedule> dailyschedules;
    
    /** Formats scheduled times using the 24-hour HH:mm format. */
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm");

    /**
     * Creates a shift with a default daily schedule.
     * Initially assigns that schedule to Monday through Friday.
     *
     * @param id the shift ID
     * @param description the shift description
     * @param defaultschedule the default daily schedule
     */
    public Shift(
            Integer id,
            String description,
            DailySchedule defaultschedule) {

        this.id = id;
        this.description = description;
        this.defaultschedule = defaultschedule;

        shiftduration = calculateDuration(
                defaultschedule.getShiftStart(),
                defaultschedule.getShiftStop()
        );

        lunchduration = calculateDuration(
                defaultschedule.getLunchStart(),
                defaultschedule.getLunchStop()
        );

        dailyschedules = new HashMap<>();

        for (int i = DayOfWeek.MONDAY.getValue();
                i <= DayOfWeek.FRIDAY.getValue(); i++) {

            dailyschedules.put(String.valueOf(i), defaultschedule);
        }
    }

    /**
     * Calculates the duration between two times in whole minutes.
     * A stop earlier than the start is treated as occurring
     * on the following day. Equal times produce zero minutes.
     *
     * @param start the starting time
     * @param stop the ending time
     * @return the duration in whole minutes
     */
    private static int calculateDuration(
            LocalTime start, LocalTime stop) {

        Duration duration = Duration.between(start, stop);

        if (duration.isNegative()) {
            duration = duration.plusDays(1);
        }

        return Math.toIntExact(duration.toMinutes());
    }

    /**
     * Gets the shift ID.
     *
     * @return the shift ID
     */
    public Integer getId() {
        return id;
    }

    /**
     * Gets the descriptive name of the shift.
     *
     * @return the shift description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Gets the default scheduled starting time.
     *
     * @return the default shift start time
     */
    public LocalTime getShiftStart() {
        return defaultschedule.getShiftStart();
    }

    /**
     * Gets the default scheduled ending time.
     *
     * @return the default shift stop time
     */
    public LocalTime getShiftStop() {
        return defaultschedule.getShiftStop();
    }

    /**
     * Gets the default starting time of the lunch break.
     *
     * @return the default lunch start time
     */
    public LocalTime getLunchStart() {
        return defaultschedule.getLunchStart();
    }

    /**
     * Gets the default ending time of the lunch break.
     *
     * @return the default lunch stop time
     */
    public LocalTime getLunchStop() {
        return defaultschedule.getLunchStop();
    }

    /**
     * Gets the default interval used for punch rounding.
     *
     * @return the rounding interval in minutes
     */
    public Integer getRoundInterval() {
        return defaultschedule.getRoundInterval();
    }

    /**
     * Gets the default grace period at shift boundaries.
     *
     * @return the grace period in minutes
     */
    public Integer getGracePeriod() {
        return defaultschedule.getGracePeriod();
    }

    /**
     * Gets the default penalty for qualifying late clock-in
     * and early clock-out punches outside the grace period.
     *
     * @return the dock penalty in minutes
     */
    public Integer getDockPenalty() {
        return defaultschedule.getDockPenalty();
    }

    /**
     * Gets the default daily work threshold above which
     * an automatic lunch deduction may apply.
     *
     * @return the lunch threshold in minutes
     */
    public Integer getLunchThreshold() {
        return defaultschedule.getLunchThreshold();
    }

    /**
     * Gets the default shift duration, including lunch.
     *
     * @return the default shift duration in minutes
     */
    public Integer getShiftDuration() {
        return shiftduration;
    }

    /**
     * Gets the default lunch break duration.
     *
     * @return the default lunch duration in minutes
     */
    public Integer getLunchDuration() {
        return lunchduration;
    }

    /**
     * Gets the default daily schedule.
     *
     * @return the default schedule
     */
    public DailySchedule getDefaultSchedule() {
        return defaultschedule;
    }

    /**
     * Gets the schedule assigned to a particular day.
     *
     * @param day the requested day of the week
     * @return the assigned schedule, or null if none is assigned
     */
    public DailySchedule getDailySchedule(DayOfWeek day) {
        return dailyschedules.get(String.valueOf(day.getValue()));
    }
    
    /**
     * Sets the {@code id} field to a new value
     * 
     * @param id the new value for the shift id
     */
    public void setId(Integer id){
        this.id = id;
    }
    
    /**
     * Sets the {@code description} field to a new value
     * 
     * @param description the new value for the shift description
     */
    public void setDescription(String description){
        this.description = description;
    }
    
    /**
     * Sets the {@code defaultschedule} field to a new value
     * 
     * @param defaultschedule the new value for the default schedule rule set
     */
    public void setDefaultSchedule(DailySchedule defaultschedule){
        this.defaultschedule = defaultschedule;
    }
    
    /**
     * Sets the {@code shiftduration} field to a new value
     * 
     * @param shiftduration the new value for the shift duration
     */
    public void setShiftDuration(Integer shiftduration){
        this.shiftduration = shiftduration;
    }
    
    /**
     * Sets the {@code lunchduration} field to a new value
     * 
     * @param lunchduration the new value for the lunch duration
     */
    public void setLunchDuration(Integer lunchduration){
        this.lunchduration = lunchduration;
    }

    /**
     * Assigns a daily schedule to the specified day.
     * Used to apply schedule overrides retrieved by ShiftDAO.
     *
     * @param day the day whose schedule will be replaced
     * @param schedule the replacement daily schedule
     */
    public void setDailySchedule(DayOfWeek day, DailySchedule schedule) {

        dailyschedules.put(String.valueOf(day.getValue()), schedule);
    }

    /**
     * Builds a JSON object containing the shift's identity,
     * default schedule, and schedules indexed by day of the week.
     * DailySchedule objects serialize as nested JSON objects.
     *
     * @return a new JSON object containing the shift information
     */
    private JsonObject toJsonObject() {

        JsonObject schedule = new JsonObject();
        schedule.putAll(dailyschedules);

        JsonObject json = new JsonObject();

        json.put("id", id);
        json.put("description", description);
        json.put("defaultschedule", defaultschedule);
        json.put("schedule", schedule);

        return json;
    }

    /**
     * Serializes the shift and its nested daily schedules to JSON.
     *
     * @return the shift as a JSON string
     */
    @Override
    public String toJson() {
        return Jsoner.serialize(toJsonObject());
    }

    /**
     * Writes the shift and its nested daily schedules as JSON.
     * Does not close or flush the supplied writer.
     *
     * @param writable the writer receiving the JSON
     * @throws IOException if writing fails
     */
    @Override
    public void toJson(final Writer writable) throws IOException {
        toJsonObject().toJson(writable);
    }

    /**
     * Returns the shift description, default work and lunch times,
     * and their durations as a formatted string.
     *
     * @return a formatted summary of the default shift schedule
     */
    @Override
    public String toString() {

        return description + ": "
                + defaultschedule.getShiftStart().format(TIME_FORMAT) + " - "
                + defaultschedule.getShiftStop().format(TIME_FORMAT)
                + " (" + shiftduration + " minutes); Lunch: "
                + defaultschedule.getLunchStart().format(TIME_FORMAT) + " - "
                + defaultschedule.getLunchStop().format(TIME_FORMAT)
                + " (" + lunchduration + " minutes)";
    }
}