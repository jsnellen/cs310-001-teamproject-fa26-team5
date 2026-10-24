package edu.jsu.mcis.cs310.tas_fa26;

import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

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

    /** The scheduled starting time of the shift. */
    private final LocalTime shiftstart;

    /** The scheduled ending time of the shift. */
    private final LocalTime shiftstop;

    /** The scheduled starting time of the lunch break. */
    private final LocalTime lunchstart;

    /** The scheduled ending time of the lunch break. */
    private final LocalTime lunchstop;

    /** The interval, in minutes, used for punch rounding. */
    private final Integer roundinterval;

    /** The allowed grace period, in minutes, at shift boundaries. */
    private final Integer graceperiod;

    /** The dock penalty, in minutes, applied outside the grace period. */
    private final Integer dockpenalty;

    /** The daily work threshold, in minutes, above which lunch may be deducted. */
    private final Integer lunchthreshold;

    /** The total shift duration in minutes, including the lunch break. */
    private final Integer shiftduration;

    /** The scheduled lunch break duration in minutes. */
    private final Integer lunchduration;

    /** Formats scheduled times using the 24-hour HH:mm format. */
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm");

    /**
     * Creates a shift from a map of database column names and values.
     * Parses the scheduled times and adjustment rules, then calculates
     * the shift and lunch durations.
     *
     * @param values the shift data, keyed by id, description, shiftstart,
     *               shiftstop, lunchstart, lunchstop, roundinterval,
     *               graceperiod, dockpenalty, and lunchthreshold
     */
    public Shift(Map<String, String> values) {

        id = Integer.valueOf(values.get("id"));
        description = values.get("description");

        shiftstart = LocalTime.parse(values.get("shiftstart"));
        shiftstop = LocalTime.parse(values.get("shiftstop"));
        lunchstart = LocalTime.parse(values.get("lunchstart"));
        lunchstop = LocalTime.parse(values.get("lunchstop"));

        roundinterval = Integer.valueOf(values.get("roundinterval"));
        graceperiod = Integer.valueOf(values.get("graceperiod"));
        dockpenalty = Integer.valueOf(values.get("dockpenalty"));
        lunchthreshold = Integer.valueOf(values.get("lunchthreshold"));

        shiftduration = calculateDuration(shiftstart, shiftstop);
        lunchduration = calculateDuration(lunchstart, lunchstop);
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
     * Returns the shift description, scheduled work and lunch times,
     * and their durations as a formatted string.
     *
     * @return a formatted summary of the shift
     */
    @Override
    public String toString() {

        return description + ": "
                + shiftstart.format(TIME_FORMAT) + " - "
                + shiftstop.format(TIME_FORMAT)
                + " (" + shiftduration + " minutes); Lunch: "
                + lunchstart.format(TIME_FORMAT) + " - "
                + lunchstop.format(TIME_FORMAT)
                + " (" + lunchduration + " minutes)";
    }
}