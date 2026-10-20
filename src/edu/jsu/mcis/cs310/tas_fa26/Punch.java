package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Punch {

    private Integer id;
    private Integer terminalid;
    private Badge badge;
    private LocalDateTime originaltimestamp;
    private LocalDateTime adjustedtimestamp;
    private EventType punchtype;
    private PunchAdjustmentType adjustmenttype;

    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern(
                    "EEE MM/dd/yyyy HH:mm:ss",
                    Locale.US
            );

    public Punch(int terminalid, Badge badge, EventType punchtype) {
        this.id = null;
        this.terminalid = terminalid;
        this.badge = badge;
        this.originaltimestamp = LocalDateTime.now();
        this.adjustedtimestamp = null;
        this.punchtype = punchtype;
        this.adjustmenttype = null;
    }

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

    public Integer getId() {
        return id;
    }

    public Integer getTerminalid() {
        return terminalid;
    }

    public Badge getBadge() {
        return badge;
    }

    public LocalDateTime getOriginaltimestamp() {
        return originaltimestamp;
    }

    public LocalDateTime getAdjustedtimestamp() {
        return adjustedtimestamp;
    }

    public EventType getPunchtype() {
        return punchtype;
    }

    public PunchAdjustmentType getAdjustmenttype() {
        return adjustmenttype;
    }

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

    public String printOriginal() {

        return "#" + badge.getId()
                + " " + punchtype
                + ": "
                + originaltimestamp
                        .format(TIMESTAMP_FORMAT)
                        .toUpperCase(Locale.US);
    }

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

    @Override
    public String toString() {
        return printOriginal();
    }
}