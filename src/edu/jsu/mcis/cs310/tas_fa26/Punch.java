package edu.jsu.mcis.cs310.tas_fa26;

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

    @Override
    public String toString() {
        return printOriginal();
    }
}