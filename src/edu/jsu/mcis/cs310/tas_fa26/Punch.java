package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.io.*;
import com.github.cliftonlabs.json_simple.*;

/**
 * Represents a punch event entered by an employee.
 *
 * @author Resh Vallukattil
 * @author Ahmad Ogletree
 */
public class Punch implements Jsonable {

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
     * Creates a new punch that has not yet been stored in the database.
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
     * Creates a punch representing an existing database record.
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
     * Returns the database ID of this punch.
     *
     * @return the punch ID
     */
    public Integer getId() {
        return id;
    }

    /**
     * Returns the terminal ID associated with this punch.
     *
     * @return the terminal ID
     */
    public Integer getTerminalid() {
        return terminalid;
    }

    /**
     * Returns the employee badge associated with this punch.
     *
     * @return the employee badge
     */
    public Badge getBadge() {
        return badge;
    }

    /**
     * Returns the original timestamp of this punch.
     *
     * @return the original timestamp
     */
    public LocalDateTime getOriginaltimestamp() {
        return originaltimestamp;
    }

    /**
     * Returns the adjusted timestamp of this punch.
     *
     * @return the adjusted timestamp
     */
    public LocalDateTime getAdjustedtimestamp() {
        return adjustedtimestamp;
    }

    /**
     * Returns the type of this punch.
     *
     * @return the punch event type
     */
    public EventType getPunchtype() {
        return punchtype;
    }

    /**
     * Returns the adjustment type applied to this punch.
     *
     * @return the punch adjustment type
     */
    public PunchAdjustmentType getAdjustmenttype() {
        return adjustmenttype;
    }
    
    /**
     * Sets the {@code id} field to a new value
     * 
     * @param id the new value for the punch id
     */
    public void setId(Integer id){
        this.id = id;
    }
    
    /**
     * Sets the {@code terminalid} field to a new value
     * 
     * @param terminalid the new value for the terminal id
     */
    public void setTerminalid(Integer terminalid){
        this.terminalid = terminalid;
    }
    
    /**
     * Sets the {@code badge} field to a new value
     * 
     * @param badge the new value for the badge
     */
    public void setBadge(Badge badge){
        this.badge = badge;
    }
    
    /**
     * Sets the {@code originaltimestamp} field to a new value
     * @param originaltimestamp the new value for the original timestamp
     */
    public void setOriginalTimestamp(LocalDateTime originaltimestamp){
        this.originaltimestamp = originaltimestamp;
    }
    
    /**
     * Sets the {@code adjustedtimestamp} field to a new value
     * 
     * @param adjustedtimestamp the new value for the adjusted timestamp
     */
    public void setAdjustedTimestamp(LocalDateTime adjustedtimestamp){
        this.adjustedtimestamp = adjustedtimestamp;
    }
    
    /**
     * Sets the {@code punchtype} field to a new value
     * 
     * @param punchtype the new value for the punch type
     */
    public void setPunchType(EventType punchtype){
        this.punchtype = punchtype;
    }
    
    /**
     * Sets the {@code punchadjustmenttype} field to a new value
     * 
     * @param adjustmenttype the new value for the punch adjustment type
     */
    public void setPunchAdjustmentType(PunchAdjustmentType adjustmenttype){
        this.adjustmenttype = adjustmenttype;
    }

    /**
     * Adjusts the timestamp of the punch according to the rule set of the provided shift.
     * @param s the shift whose rule set the punch needs to be adjusted to
     */
    public void adjust(Shift s) {

        if (s == null) {
            throw new IllegalArgumentException(
                "Shift must not be null."
            );
        }

        DailySchedule schedule = s.getDailySchedule(
                originaltimestamp.getDayOfWeek());

        if (schedule == null) {
            schedule = s.getDefaultSchedule();
        }

        if (schedule.getRoundInterval() <= 0) {
            throw new IllegalArgumentException(
                "Round interval must be positive."
            );
        }

        if (punchtype != EventType.TIME_OUT) {

            adjustmenttype = PunchAdjustmentType.NONE;

            LocalTime originalTime = originaltimestamp.toLocalTime();
            LocalTime adjustedTime =
                    originaltimestamp.toLocalTime().withSecond(0).withNano(0);

            boolean dayOff = schedule.getShiftStart()
                    .equals(schedule.getShiftStop());

            if (originaltimestamp.getDayOfWeek().getValue() < 6
                    && !dayOff) {

                switch (punchtype) {
                    case EventType.CLOCK_IN:

                        if ((originalTime.isBefore(schedule.getShiftStart())
                                && !originalTime
                                        .isBefore(schedule.getShiftStart()
                                                .minusMinutes(schedule.getRoundInterval())))
                            || (originalTime.isAfter(schedule.getShiftStart())
                                && !originalTime
                                        .isAfter(schedule.getShiftStart()
                                                .plusMinutes(schedule.getGracePeriod())))) {

                            adjustedTime = schedule.getShiftStart();
                            adjustmenttype = PunchAdjustmentType.SHIFT_START;

                        }

                        else if (!originalTime.isBefore(schedule.getLunchStart())
                                && !originalTime.isAfter(schedule.getLunchStop())) {

                            adjustedTime = schedule.getLunchStop();
                            adjustmenttype = PunchAdjustmentType.LUNCH_STOP;

                        }

                        else if (originalTime.isAfter(schedule.getShiftStart())
                                && !originalTime
                                        .isAfter(schedule.getShiftStart()
                                                .plusMinutes(schedule.getDockPenalty()))) {

                            adjustedTime = schedule.getShiftStart()
                                    .plusMinutes(schedule.getDockPenalty());
                            adjustmenttype = PunchAdjustmentType.SHIFT_DOCK;

                        }

                        break;

                    case EventType.CLOCK_OUT:

                        if ((originalTime.isAfter(schedule.getShiftStop())
                                && !originalTime
                                        .isAfter(schedule.getShiftStop()
                                                .plusMinutes(schedule.getRoundInterval())))
                            || (originalTime.isBefore(schedule.getShiftStop())
                                && !originalTime.isBefore(schedule.getShiftStop()
                                        .minusMinutes(schedule.getGracePeriod())))) {

                            adjustedTime = schedule.getShiftStop();
                            adjustmenttype = PunchAdjustmentType.SHIFT_STOP;

                        }

                        else if (!originalTime.isBefore(schedule.getLunchStart())
                                && !originalTime.isAfter(schedule.getLunchStop())) {

                            adjustedTime = schedule.getLunchStart();
                            adjustmenttype = PunchAdjustmentType.LUNCH_START;

                        }

                        else if (originalTime.isBefore(schedule.getShiftStop())
                                && !originalTime
                                        .isBefore(schedule.getShiftStop()
                                                .minusMinutes(schedule.getDockPenalty()))) {

                            adjustedTime = schedule.getShiftStop()
                                    .minusMinutes(schedule.getDockPenalty());
                            adjustmenttype = PunchAdjustmentType.SHIFT_DOCK;

                        }

                        break;
                }
                
            }

            if (originalTime.getMinute() % schedule.getRoundInterval() != 0
                    && adjustmenttype == PunchAdjustmentType.NONE) {

                Integer minutesRounded = null;
                Integer timeInSeconds = originaltimestamp.getMinute() * 60
                        + originaltimestamp.getSecond();

                if (timeInSeconds % (schedule.getRoundInterval() * 60)
                        < (schedule.getRoundInterval() * 60) / 2) {

                    minutesRounded = -(originaltimestamp.getMinute()
                            % schedule.getRoundInterval());

                }

                else {

                    minutesRounded = schedule.getRoundInterval()
                            - (originaltimestamp.getMinute()
                                    % schedule.getRoundInterval());

                }

                adjustedTime = adjustedTime.plusMinutes(minutesRounded);
                adjustmenttype = PunchAdjustmentType.INTERVAL_ROUND;

            }

            adjustedtimestamp = LocalDateTime.of(
                    originaltimestamp.toLocalDate(),
                    adjustedTime);

        }

    }


    /**
     * Returns a formatted representation of the original punch.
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
     * Returns a formatted representation of the adjusted punch.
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
     * Returns the original formatted representation of this punch.
     *
     * @return the formatted punch
     */
    @Override
    public String toString() {
        return printOriginal();
    }
    
    /**
     * Converts the punch to a serialized JSON string
     * @return the punch as a serialized JSON string
     */
    @Override
    public String toJson() {
        final JsonObject json = toJsonObject();
        return Jsoner.serialize(json);
        
    }
    
    /**
     * Writes the punch formatted to a JSON object to the specified writer.
     * @param writable the writer receiving the JSON data
     * @throws IOException if the JSON cannot be written
     */
    @Override
    public void toJson(final Writer writable) throws IOException{
        final JsonObject json = toJsonObject();
        json.toJson(writable);
    }
    
    /**
     * Obtains a JSON object from the punch data to be serialized.
     * @return the punch formatted to a JSON object
     */
    private JsonObject toJsonObject() {

        JsonObject json = new JsonObject();

        json.put("id", id);
        json.put("terminalid", terminalid);
        json.put("badge", badge);
        json.put("originaltimestamp"
                , originaltimestamp
                        .format(TIMESTAMP_FORMAT));
        json.put("adjustedtimestamp"
                , adjustedtimestamp
                        .format(TIMESTAMP_FORMAT));
        json.put("eventtype", punchtype.getValue());
        json.put("adjustmenttype", adjustmenttype.getValue());
        
        return json;
        
    }
    
}
