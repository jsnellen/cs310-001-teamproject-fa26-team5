package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * <p>Represents a punch event entered by an employee.</p>
 *
 * @author Resh Vallukattil
 * @author Ahmad Ogletree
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
     * @param s the shift whose rule set the punch needs to be adjusted to
     */
    public void adjust(Shift s) {
        
        if (s == null){
            throw new IllegalArgumentException(
                "Shift must not be null."
            );
        }
        
        else if (s.getRoundInterval() < 0){
            throw new IllegalArgumentException(
                "Round interval must not be negative."
            );
        }

        if (punchtype != EventType.TIME_OUT) {

            adjustmenttype = PunchAdjustmentType.NONE;
            
            LocalTime originalTime = originaltimestamp.toLocalTime();
            LocalTime adjustedTime =
                    originaltimestamp.toLocalTime().withSecond(0).withNano(0);

            if (originaltimestamp.getDayOfWeek().getValue() < 6) {
                
                switch(punchtype){
                    case EventType.CLOCK_IN:
                        
                        if((originalTime.isBefore(s.getShiftStart())
                                && !originalTime
                                        .isBefore(s.getShiftStart()
                                                .minusMinutes(s.getRoundInterval())))
                            || (originalTime.isAfter(s.getShiftStart())
                                && !originalTime
                                        .isAfter(s.getShiftStart()
                                                .plusMinutes(s.getGracePeriod())))){
                            
                            adjustedTime = s.getShiftStart();
                            adjustmenttype = PunchAdjustmentType.SHIFT_START;
                            
                        }
                        
                        else if(!originalTime.isBefore(s.getLunchStart())
                                && !originalTime.isAfter(s.getLunchStop())){
                            
                            adjustedTime = s.getLunchStop();
                            adjustmenttype = PunchAdjustmentType.LUNCH_STOP;
                            
                        }
                        
                        else if(originalTime.isAfter(s.getShiftStart())
                                && !originalTime
                                        .isAfter(s.getShiftStart()
                                                .plusMinutes(s.getDockPenalty()))){
                            
                            adjustedTime = s.getShiftStart()
                                    .plusMinutes(s.getDockPenalty());
                            adjustmenttype = PunchAdjustmentType.SHIFT_DOCK;
                            
                        }
                        
                        break;
                        
                    case EventType.CLOCK_OUT:
                        
                        if((originalTime.isAfter(s.getShiftStop())
                                && !originalTime
                                        .isAfter(s.getShiftStop()
                                                .plusMinutes(s.getRoundInterval())))
                            || (originalTime.isBefore(s.getShiftStop())
                                && !originalTime.isBefore(s.getShiftStop()
                                        .minusMinutes(s.getGracePeriod())))){
                            
                            adjustedTime = s.getShiftStop();
                            adjustmenttype = PunchAdjustmentType.SHIFT_STOP;
                            
                        }
                        
                        else if(!originalTime.isBefore(s.getLunchStart())
                                && !originalTime.isAfter(s.getLunchStop())){
                            
                            adjustedTime = s.getLunchStart();
                            adjustmenttype = PunchAdjustmentType.LUNCH_START;
                            
                        }
                        
                        else if(originalTime.isBefore(s.getShiftStop())
                                && !originalTime
                                        .isBefore(s.getShiftStop()
                                                .minusMinutes(s.getDockPenalty()))){
                            
                            adjustedTime = s.getShiftStop().minusMinutes(s.getDockPenalty());
                            adjustmenttype = PunchAdjustmentType.SHIFT_DOCK;
                            
                        }
                        
                }
                
            }
            
            if(originalTime.getMinute() % s.getRoundInterval() != 0
                    && adjustmenttype == PunchAdjustmentType.NONE){
                 
                Integer minutesRounded = null;
                Integer timeInSeconds = originaltimestamp.getMinute()*60
                        + originaltimestamp.getSecond();
                
                if(timeInSeconds % (s.getRoundInterval()*60)
                        <= (s.getRoundInterval()*60)/2){
                    
                    minutesRounded = - (originaltimestamp.getMinute() % s.getRoundInterval());
                    
                }
                
                else{
                    
                    minutesRounded = s.getRoundInterval() 
                            - (originaltimestamp.getMinute() % s.getRoundInterval());
                    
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
