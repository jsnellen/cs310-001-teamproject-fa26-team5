package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.LocalDate;
import java.util.Locale;

public class Punch {

    private Integer id;
    private Integer terminalid;
    private Badge badge;
    private LocalDateTime originaltimestamp;
    private LocalDateTime adjustedtimestamp;
    private EventType punchtype;
    private PunchAdjustmentType adjustmenttype;

    public Punch(int terminalid, Badge badge, EventType punchtype) {
        this.id = null;
        this.terminalid = terminalid;
        this.badge = badge;
        this.originaltimestamp = LocalDateTime.now();
        this.adjustedtimestamp = null;
        this.punchtype = punchtype;
        this.adjustmenttype = null;
    }

    public Punch(int id, int terminalid, Badge badge,
                 LocalDateTime originaltimestamp, EventType punchtype) {
        this.id = id;
        this.terminalid = terminalid;
        this.badge = badge;
        this.originaltimestamp = originaltimestamp;
        this.adjustedtimestamp = null;
        this.punchtype = punchtype;
        this.adjustmenttype = null;
    }
    
    public void adjust(Shift s) {
        
        if(s != null && punchtype != EventType.TIME_OUT){

            LocalTime originalTime = originaltimestamp.toLocalTime();
            LocalTime adjustedTime = null;
            
            switch(punchtype){
                case EventType.CLOCK_IN:
                    
                    if(originaltimestamp.getDayOfWeek().getValue() < 6){
                        
                        //Early Clock In
                        if(originalTime.isBefore(s.getShiftStart()) 
                                && !originalTime.isBefore(s.getShiftStart().minusMinutes(s.getRoundInterval()))){

                            adjustedTime = s.getShiftStart();
                            adjustmenttype = PunchAdjustmentType.SHIFT_START;

                        }

                        //Lunch Clock In
                        else if(!originalTime.isBefore(s.getLunchStart()) 
                                && !originalTime.isAfter(s.getLunchStop())){

                            adjustedTime = s.getLunchStop();
                            adjustmenttype = PunchAdjustmentType.LUNCH_STOP;

                        }

                        //Late Clock In Grace Period
                        else if(originalTime.isAfter(s.getShiftStart())
                                && !originalTime.isAfter(s.getShiftStart().plusMinutes(s.getGracePeriod()))){

                            adjustedTime = s.getShiftStart();
                            adjustmenttype = PunchAdjustmentType.SHIFT_START;
                        }

                        //Late Clock In Dock Penalty
                        else if(originalTime.isAfter(s.getShiftStart())
                                && !originalTime.isAfter(s.getShiftStart().plusMinutes(s.getDockPenalty()))){

                            adjustedTime = s.getShiftStart().plusMinutes(s.getDockPenalty());
                            adjustmenttype = PunchAdjustmentType.SHIFT_DOCK;

                        }

                        //Even Interval
                        else if(originalTime.getMinute() % s.getRoundInterval() == 0){

                            adjustedTime = originaltimestamp.toLocalTime()
                                    .withSecond(0)
                                    .withNano(0);
                            adjustmenttype = PunchAdjustmentType.NONE;

                        }
                    }
                    
                    //Round Interval
                    if(adjustmenttype == null){
                        
                        Integer minutesRounded = null;
                        Integer timeInSeconds = originaltimestamp.getMinute()*60
                                + originaltimestamp.getSecond();
                        
                        
                        if(timeInSeconds % s.getRoundInterval()*60 
                                <= s.getRoundInterval()/2){
                            
                            minutesRounded = -(originaltimestamp.getMinute() % s.getRoundInterval());
                        }
                        else{
                            
                            minutesRounded = s.getRoundInterval() 
                                    - (originaltimestamp.getMinute() % s.getRoundInterval());
                            
                        }
                        
                        adjustedTime = originaltimestamp.toLocalTime()
                                .plusMinutes(minutesRounded)
                                .withSecond(0)
                                .withNano(0);
                        adjustmenttype = PunchAdjustmentType.INTERVAL_ROUND;
                        
                    }
                    break;
                    
                case EventType.CLOCK_OUT:

                    if(originaltimestamp.getDayOfWeek().getValue() < 6){
                        //Late Clock Out
                        if(originalTime.isAfter(s.getShiftStop())
                                && !originalTime.isAfter(s.getShiftStop().plusMinutes(s.getRoundInterval()))){

                            adjustedTime = s.getShiftStop();
                            adjustmenttype = PunchAdjustmentType.SHIFT_STOP;

                        }

                        //Lunch Clock Out
                        else if(!originalTime.isBefore(s.getLunchStart()) 
                                && !originalTime.isAfter(s.getLunchStop())){

                            adjustedTime = s.getLunchStart();
                            adjustmenttype = PunchAdjustmentType.LUNCH_START;

                        }

                        //Early Clock Out
                        else if(originalTime.isBefore(s.getShiftStop())
                                && !originalTime.isBefore(s.getShiftStop().minusMinutes(s.getGracePeriod()))){

                            adjustedTime = s.getShiftStop();
                            adjustmenttype = PunchAdjustmentType.SHIFT_STOP;

                        }

                        //Early Clock Out Dock Penalty
                        else if(originalTime.isBefore(s.getShiftStop())
                                && !originalTime.isBefore(s.getShiftStop().minusMinutes(s.getDockPenalty()))){

                            adjustedTime = s.getShiftStop().minusMinutes(s.getDockPenalty());
                            adjustmenttype = PunchAdjustmentType.SHIFT_DOCK;

                        }

                        //Even Interval
                        else if(originalTime.getMinute()%s.getRoundInterval() == 0){

                            adjustedTime = originaltimestamp.toLocalTime()
                                    .withSecond(0)
                                    .withNano(0);
                            adjustmenttype = PunchAdjustmentType.NONE;

                        }
                    }
                    
                    //Round Interval
                    if(adjustmenttype == null){
                        
                        Integer minutesRounded = null;
                        Integer timeInSeconds = originaltimestamp.getMinute()*60
                                + originaltimestamp.getSecond();
                        
                        
                        if(timeInSeconds % (s.getRoundInterval()*60) 
                                <= (s.getRoundInterval()*60)/2){
                            
                            minutesRounded = -(originaltimestamp.getMinute() % s.getRoundInterval());
                        
                        }
                        else{
                            
                            minutesRounded = s.getRoundInterval() 
                                    - (originaltimestamp.getMinute() % s.getRoundInterval());
                            
                        }
                        
                        adjustedTime = originaltimestamp.toLocalTime()
                                .plusMinutes(minutesRounded)
                                .withSecond(0)
                                .withNano(0);
                        adjustmenttype = PunchAdjustmentType.INTERVAL_ROUND;
                        
                    }

            }
            
            adjustedtimestamp = LocalDateTime.of(
                    originaltimestamp.toLocalDate(),
                    adjustedTime);
            
        }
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

    public String printOriginal() {

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern(
                        "EEE MM/dd/yyyy HH:mm:ss",
                        Locale.US
                );

        return "#" + badge.getId()
                + " " + punchtype
                + ": "
                + originaltimestamp
                    .format(formatter)
                    .toUpperCase(Locale.US);
    }
    
    public String printAdjusted(){

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern(
                        "EEE MM/dd/yyyy HH:mm:ss",
                        Locale.US
                );

        return "#" + badge.getId()
                + " " + punchtype
                + ": "
                + adjustedtimestamp
                    .format(formatter)
                    .toUpperCase(Locale.US)
                + " (" + adjustmenttype + ")";

    }

    @Override
    public String toString() {
        return printOriginal();
    }
}