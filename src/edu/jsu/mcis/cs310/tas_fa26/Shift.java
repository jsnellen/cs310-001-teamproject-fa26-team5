package edu.jsu.mcis.cs310.tas_fa26;

import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.DayOfWeek;
import java.util.HashMap;

/**
 * Represents a shift's scheduled work hours, lunch break,
 * and rules for adjusting punches and deducting lunch.
 *
 * @author Arun Kamar Yadav
 */
public class Shift {

    /** The unique ID of the shift. */
    private final Integer id;

    /** The descriptive name of the shift. */
    private final String description;

    /** The default schedule ruleset. */
    private final DailySchedule defaultschedule;

    /** The total shift duration in minutes, including the lunch break. */
    private final Integer shiftduration;

    /** The scheduled lunch break duration in minutes. */
    private final Integer lunchduration;

    /** Formats scheduled times using the 24-hour HH:mm format. */
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm");

    /** A list of shift schedules corresponding to each business day of the week. */
    private HashMap<String, DailySchedule> dailyschedules;

    /**
     * Creates a shift from a map of database column names and values.
     * Parses the scheduled times and adjustment rules, then calculates
     * the shift and lunch durations.
     *
     * @param id The primary key field
     * @param description A description of the shift
     * @param defaultschedule The default schedule of the shift
     */
    public Shift(Integer id, String description, DailySchedule defaultschedule) {

        this.id = id;
        this.description = description;
        this.defaultschedule = defaultschedule;

        shiftduration = calculateDuration(defaultschedule.getShiftStart()
                , defaultschedule.getShiftStop());
        lunchduration = calculateDuration(defaultschedule.getLunchStart()
                , defaultschedule.getLunchStop());

        this.dailyschedules = new HashMap();

        for(int i=DayOfWeek.MONDAY.getValue(); i<=DayOfWeek.FRIDAY.getValue(); i++){

            dailyschedules.put(String.valueOf(i), defaultschedule);

        }

    }

    /**
     * Calculates the duration between two times in whole minutes.
     * If the stop time is earlier than the start time, it is treated
     * as occurring on the following day. Equal times produce zero minutes.
     *
     * @param start the starting time
     * @param stop the ending time
     * @return the duration in whole minutes
     */
    private static int calculateDuration(LocalTime start, LocalTime stop) {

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
     * Gets the scheduled starting time of the shift.
     *
     * @return the shift start time
     */
    public LocalTime getShiftStart() {
        return defaultschedule.getShiftStart();
    }

    /**
     * Gets the scheduled ending time of the shift.
     *
     * @return the shift stop time
     */
    public LocalTime getShiftStop() {
        return defaultschedule.getShiftStop();
    }

    /**
     * Gets the scheduled starting time of the lunch break.
     *
     * @return the lunch start time
     */
    public LocalTime getLunchStart() {
        return defaultschedule.getLunchStart();
    }

    /**
     * Gets the scheduled ending time of the lunch break.
     *
     * @return the lunch stop time
     */
    public LocalTime getLunchStop() {
        return defaultschedule.getLunchStop();
    }

    /**
     * Gets the interval used for punch rounding.
     *
     * @return the rounding interval in minutes
     */
    public Integer getRoundInterval() {
        return defaultschedule.getRoundInterval();
    }

    /**
     * Gets the grace period allowed at the start and end of the shift.
     *
     * @return the grace period in minutes
     */
    public Integer getGracePeriod() {
        return defaultschedule.getGracePeriod();
    }

    /**
     * Gets the penalty used to adjust qualifying late clock-in
     * and early clock-out punches outside the grace period.
     *
     * @return the dock penalty in minutes
     */
    public Integer getDockPenalty() {
        return defaultschedule.getDockPenalty();
    }

    /**
     * Gets the daily work threshold that must be exceeded
     * before an automatic lunch deduction may apply.
     *
     * @return the lunch threshold in minutes
     */
    public Integer getLunchThreshold() {
        return defaultschedule.getLunchThreshold();
    }

    /**
     * Gets the duration from the scheduled shift start to its stop,
     * including the lunch break.
     *
     * @return the shift duration in minutes
     */
    public Integer getShiftDuration() {
        return shiftduration;
    }

    /**
     * Gets the scheduled lunch break duration.
     *
     * @return the lunch duration in minutes
     */
    public Integer getLunchDuration() {
        return lunchduration;
    }

    /**
     * Gets the default schedule containing the default ruleset of the shift.
     *
     * @return the default schedule
     */
    public DailySchedule getDefaultSchedule(){
        return defaultschedule;
    }

    /**
     * Get the daily schedule of the corresponding day of the week.
     * @param day the business day of the schedule
     * @return the schedule corresponding to the given day
     */
    public DailySchedule getDailySchedule(DayOfWeek day){
        return dailyschedules.get(String.valueOf(day.getValue()));
    }

    /**
     * Assigns a daily schedule to the specified day.
     * Used to apply schedule overrides retrieved by ShiftDAO.
     *
     * @param day the day whose schedule will be replaced
     * @param schedule the replacement daily schedule
     */
    public void setDailySchedule(
            DayOfWeek day, DailySchedule schedule) {

        dailyschedules.put(String.valueOf(day.getValue()), schedule);
    }

    /**
     * Returns the shift description, scheduled work and lunch times,
     * and their durations as a formatted string.
     *
     * @return a formatted summary of the shift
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