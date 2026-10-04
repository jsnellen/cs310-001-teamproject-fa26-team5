package edu.jsu.mcis.cs310.tas_fa26;

import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class Shift {

    private final Integer id;
    private final String description;

    private final LocalTime shiftstart;
    private final LocalTime shiftstop;
    private final LocalTime lunchstart;
    private final LocalTime lunchstop;

    private final Integer roundinterval;
    private final Integer graceperiod;
    private final Integer dockpenalty;
    private final Integer lunchthreshold;

    private final Integer shiftduration;
    private final Integer lunchduration;

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm");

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

    private static int calculateDuration(LocalTime start, LocalTime stop) {

        Duration duration = Duration.between(start, stop);

        if (duration.isNegative()) {
            duration = duration.plusDays(1);
        }

        return Math.toIntExact(duration.toMinutes());
    }

    public Integer getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public LocalTime getShiftStart() {
        return shiftstart;
    }

    public LocalTime getShiftStop() {
        return shiftstop;
    }

    public LocalTime getLunchStart() {
        return lunchstart;
    }

    public LocalTime getLunchStop() {
        return lunchstop;
    }

    public Integer getRoundInterval() {
        return roundinterval;
    }

    public Integer getGracePeriod() {
        return graceperiod;
    }

    public Integer getDockPenalty() {
        return dockpenalty;
    }

    public Integer getLunchThreshold() {
        return lunchthreshold;
    }

    public Integer getShiftDuration() {
        return shiftduration;
    }

    public Integer getLunchDuration() {
        return lunchduration;
    }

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