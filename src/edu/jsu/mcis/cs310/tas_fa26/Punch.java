package edu.jsu.mcis.cs310.tas_fa26;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * <p>Represents a punch event entered by an employee.</p>
 *
 * @author Resh Vallukattil
 */
public class Punch {

    /**
     * The unique database ID of the punch.
     */
    private Integer id;

    /**
     * The ID of the terminal where the punch was entered.
     */
    private Integer terminalid;

    /**
     * The badge associated with the employee who entered the punch.
     */
    private Badge badge;

    /**
     * The original timestamp of the punch.
     */
    private LocalDateTime originaltimestamp;

    /**
     * The adjusted timestamp of the punch.
     */
    private LocalDateTime adjustedtimestamp;

    /**
     * The type of punch event.
     */
    private EventType punchtype;

    /**
     * The type of adjustment applied to the punch.
     */
    private PunchAdjustmentType adjustmenttype;

    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern(
                    "EEE MM/dd/yyyy HH:mm:ss",
                    Locale.US
            );

    /**
     * <p>Creates a new punch that has not yet been stored in the database.</p>
     *
     * @param terminalid the terminal ID where the punch was entered
     * @param badge the employee badge associated with the punch
     * @param punchtype the type of punch
     */
    public Punch(int terminalid, Badge badge, EventType punchtype) {
        this.id = null;
        this.terminalid = terminalid;
        this.badge = badge;
        this.originaltimestamp = LocalDateTime.now();
        this.adjustedtimestamp = null;
        this.punchtype = punchtype;
        this.adjustmenttype = null;
    }

    /**
     * <p>Creates a punch representing an existing database record.</p>
     *
     * @param id the database ID of the punch
     * @param terminalid the terminal ID where the punch was entered
     * @param badge the employee badge associated with the punch
     * @param originaltimestamp the original timestamp of the punch
     * @param punchtype the type of punch
     */
    public Punch(
            int id,
            int terminalid,
            Badge badge,
            LocalDateTime originaltimestamp,
            EventType punchtype) {

        this.id = id;
        this.terminalid = terminalid;
        this.badge = badge;
        this.originaltimestamp = originaltimestamp;
        this.adjustedtimestamp = null;
        this.punchtype = punchtype;
        this.adjustmenttype = null;
    }

    /**
     * <p>Returns the database ID of this punch.</p>
     *
     * @return the punch ID
     */
    public Integer getId() {
        return id;
    }

    /**
     * <p>Returns the terminal ID associated with this punch.</p>
     *
     * @return the terminal ID
     */
    public Integer getTerminalid() {
        return terminalid;
    }

    /**
     * <p>Returns the employee badge associated with this punch.</p>
     *
     * @return the employee badge
     */
    public Badge getBadge() {
        return badge;
    }

    /**
     * <p>Returns the original timestamp of this punch.</p>
     *
     * @return the original timestamp
     */
    public LocalDateTime getOriginaltimestamp() {
        return originaltimestamp;
    }

    /**
     * <p>Returns the adjusted timestamp of this punch.</p>
     *
     * @return the adjusted timestamp
     */
    public LocalDateTime getAdjustedtimestamp() {
        return adjustedtimestamp;
    }

    /**
     * <p>Returns the type of this punch.</p>
     *
     * @return the punch event type
     */
    public EventType getPunchtype() {
        return punchtype;
    }

    /**
     * <p>Returns the adjustment type applied to this punch.</p>
     *
     * @return the punch adjustment type
     */
    public PunchAdjustmentType getAdjustmenttype() {
        return adjustmenttype;
    }

    /**
     * <p>Adjusts the timestamp of the punch according to the rule set of the provided shift.</p>
     * @param shift the shift whose rule set the punch needs to be adjusted to
     */
    public void adjust(Shift shift) {

        if (shift == null) {
            throw new IllegalArgumentException(
                    "Shift must not be null"
            );
        }

        int interval = shift.getRoundInterval();

        if (interval <= 0) {
            throw new IllegalArgumentException(
                    "Round interval must be positive"
            );
        }

        adjustmenttype = PunchAdjustmentType.NONE;
        adjustedtimestamp = originaltimestamp;

        // Time-out punches are not adjusted.
        if (punchtype == EventType.TIME_OUT) {
            return;
        }

        LocalDateTime timestamp =
                originaltimestamp.withSecond(0).withNano(0);

        adjustedtimestamp = timestamp;

        DayOfWeek day = timestamp.getDayOfWeek();

        boolean weekend = day == DayOfWeek.SATURDAY
                || day == DayOfWeek.SUNDAY;

        if (!weekend) {

            LocalDateTime start =
                    timestamp.toLocalDate()
                            .atTime(shift.getShiftStart());

            LocalDateTime stop =
                    timestamp.toLocalDate()
                            .atTime(shift.getShiftStop());

            LocalDateTime lunchStart =
                    timestamp.toLocalDate()
                            .atTime(shift.getLunchStart());

            LocalDateTime lunchStop =
                    timestamp.toLocalDate()
                            .atTime(shift.getLunchStop());

            int grace = shift.getGracePeriod();
            int dock = shift.getDockPenalty();

            // Exactly on-time punches require no adjustment.
            // Compare the original timestamp to preserve seconds.
            if ((punchtype == EventType.CLOCK_IN
                    && originaltimestamp.equals(start))
                    || (punchtype == EventType.CLOCK_OUT
                    && originaltimestamp.equals(stop))) {

                adjustedtimestamp = originaltimestamp;
                adjustmenttype = PunchAdjustmentType.NONE;
                return;
            }

            if (punchtype == EventType.CLOCK_IN) {

                // Early clock-in within the round interval.
                if (within(
                        timestamp,
                        start.minusMinutes(interval),
                        start)) {

                    adjustedtimestamp = start;
                    adjustmenttype = PunchAdjustmentType.SHIFT_START;
                    return;
                }

                // Late clock-in within the grace period.
                if (timestamp.isAfter(start)
                        && !timestamp.isAfter(
                                start.plusMinutes(grace))) {

                    adjustedtimestamp = start;
                    adjustmenttype = PunchAdjustmentType.SHIFT_START;
                    return;
                }

                // Late clock-in outside grace but within dock.
                if (timestamp.isAfter(start.plusMinutes(grace))
                        && !timestamp.isAfter(
                                start.plusMinutes(dock))) {

                    adjustedtimestamp = start.plusMinutes(dock);
                    adjustmenttype = PunchAdjustmentType.SHIFT_DOCK;
                    return;
                }

                // Clock-in during lunch.
                if (within(timestamp, lunchStart, lunchStop)) {

                    adjustedtimestamp = lunchStop;
                    adjustmenttype = PunchAdjustmentType.LUNCH_STOP;
                    return;
                }

            } else if (punchtype == EventType.CLOCK_OUT) {

                // Late clock-out within the round interval.
                if (within(
                        timestamp,
                        stop,
                        stop.plusMinutes(interval))) {

                    adjustedtimestamp = stop;
                    adjustmenttype = PunchAdjustmentType.SHIFT_STOP;
                    return;
                }

                // Early clock-out within the grace period.
                if (timestamp.isBefore(stop)
                        && !timestamp.isBefore(
                                stop.minusMinutes(grace))) {

                    adjustedtimestamp = stop;
                    adjustmenttype = PunchAdjustmentType.SHIFT_STOP;
                    return;
                }

                // Early clock-out outside grace but within dock.
                if (timestamp.isBefore(stop.minusMinutes(grace))
                        && !timestamp.isBefore(
                                stop.minusMinutes(dock))) {

                    adjustedtimestamp = stop.minusMinutes(dock);
                    adjustmenttype = PunchAdjustmentType.SHIFT_DOCK;
                    return;
                }

                // Clock-out during lunch.
                if (within(timestamp, lunchStart, lunchStop)) {

                    adjustedtimestamp = lunchStart;
                    adjustmenttype = PunchAdjustmentType.LUNCH_START;
                    return;
                }
            }
        }

        // Universal interval rounding, including weekends.
        int minutes =
                timestamp.getHour() * 60 + timestamp.getMinute();

        int remainder = minutes % interval;

        if (remainder != 0) {

            // Include seconds and nanoseconds when rounding.
            double elapsedMinutes =
                    remainder
                    + originaltimestamp.getSecond() / 60.0
                    + originaltimestamp.getNano() / 60_000_000_000.0;

            int adjustment = elapsedMinutes >= interval / 2.0
                    ? interval - remainder
                    : -remainder;

            adjustedtimestamp = timestamp.plusMinutes(adjustment);
            adjustmenttype = PunchAdjustmentType.INTERVAL_ROUND;
        }
    }

    private static boolean within(
            LocalDateTime timestamp,
            LocalDateTime start,
            LocalDateTime stop) {

        return !timestamp.isBefore(start)
                && !timestamp.isAfter(stop);
    }

    /**
     * <p>Returns a formatted representation of the original punch.</p>
     *
     * @return the formatted original punch
     */
    public String printOriginal() {

        return "#" + badge.getId()
                + " " + punchtype
                + ": "
                + originaltimestamp
                        .format(TIMESTAMP_FORMAT)
                        .toUpperCase(Locale.US);
    }

    /**
     * <p>Returns a formatted representation of the adjusted punch.</p>
     * @return a message containing the information of the punch adjusted by the {@link #adjust(Shift) adjust()} method
     */
    public String printAdjusted() {

        if (adjustedtimestamp == null || adjustmenttype == null) {
            throw new IllegalStateException(
                    "Punch must be adjusted before printing"
            );
        }

        return "#" + badge.getId()
                + " " + punchtype
                + ": "
                + adjustedtimestamp
                        .format(TIMESTAMP_FORMAT)
                        .toUpperCase(Locale.US)
                + " (" + adjustmenttype + ")";
    }

    /**
     * <p>Returns the original formatted representation of this punch.</p>
     *
     * @return the formatted punch
     */
    @Override
    public String toString() {
        return printOriginal();
    }
}