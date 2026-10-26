package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalTime;
import java.util.HashMap;

/**
 * <p>Represents the shift parameters for a single business day.</p>
 * @author Ahmad Ogletree
 */
public class DailySchedule {
    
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
    
    public DailySchedule(HashMap<String, String> ruleSet){
        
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
}
