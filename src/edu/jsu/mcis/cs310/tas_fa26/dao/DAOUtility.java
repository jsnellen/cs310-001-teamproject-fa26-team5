package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.EventType;
import edu.jsu.mcis.cs310.tas_fa26.Punch;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;

/**
 * Common DAO utility methods.
 */
public final class DAOUtility {

    /**
     * 
     * <p>A formatter to format {@code LocalDateTime} instances to be more readable.</p>
     */
    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern(
                    "EEE MM/dd/yyyy HH:mm:ss",
                    Locale.US
            );

    private DAOUtility() {
    }

    /**
     * Calculates the total minutes worked from a list of punches.
     * Matches clock-in and clock-out punches, applies lunch deductions
     * when needed, and calculates the total worked time.
     *
     * @param punchlist the list of employee punches
     * @param shift the employee's assigned shift
     * @return the total number of minutes worked
     * @throws IllegalArgumentException if a punch is not adjusted
     *         or a clock-out occurs before a clock-in
     * @throws ArithmeticException if the total exceeds the int range
     */

    public static int calculateTotalMinutes(
            ArrayList<Punch> punchlist, Shift shift) {

        // Sort a copy without changing the caller's list.
        ArrayList<Punch> ordered = new ArrayList<>(punchlist);

        ordered.sort(
                Comparator.comparing(Punch::getOriginaltimestamp)
        );

        HashMap<LocalDate, Long> dailyMinutes = new HashMap<>();

        HashMap<LocalDate, LocalDateTime> previousClockOut =
                new HashMap<>();

        HashSet<LocalDate> recordedLunchBreaks = new HashSet<>();

        Punch clockIn = null;

        for (Punch punch : ordered) {

            EventType type = punch.getPunchtype();

            if (type == EventType.TIME_OUT) {
                // Discard the open pair without awarding time.
                clockIn = null;
                continue;
            }

            LocalDateTime adjusted = punch.getAdjustedtimestamp();

            if (adjusted == null) {
                throw new IllegalArgumentException(
                        "All punches must be adjusted before totaling"
                );
            }

            if (type == EventType.CLOCK_IN) {

                // Ignore duplicate clock-ins while already clocked in.
                if (clockIn == null) {

                    LocalDate date =
                            punch.getOriginaltimestamp().toLocalDate();

                    LocalDateTime previousOut =
                            previousClockOut.get(date);

                    if (previousOut != null
                            && adjusted.isAfter(previousOut)) {

                        LocalDateTime lunchStart =
                                date.atTime(shift.getLunchStart());

                        LocalDateTime lunchStop =
                                date.atTime(shift.getLunchStop());

                        // A recorded gap overlapping lunch means that
                        // lunch is already excluded from worked time.
                        if (previousOut.isBefore(lunchStop)
                                && adjusted.isAfter(lunchStart)) {

                            recordedLunchBreaks.add(date);
                        }
                    }

                    clockIn = punch;
                }

            } else if (type == EventType.CLOCK_OUT
                    && clockIn != null) {

                LocalDateTime start =
                        clockIn.getAdjustedtimestamp();

                if (adjusted.isBefore(start)) {
                    throw new IllegalArgumentException(
                            "Clock-out precedes clock-in"
                    );
                }

                // Assign overnight work to the clock-in date.
                LocalDate date =
                        clockIn.getOriginaltimestamp().toLocalDate();

                long minutes =
                        Duration.between(start, adjusted).toMinutes();

                dailyMinutes.merge(date, minutes, Long::sum);
                previousClockOut.put(date, adjusted);

                clockIn = null;
            }
        }

        long total = 0;

        for (Map.Entry<LocalDate, Long> entry
                : dailyMinutes.entrySet()) {

            LocalDate date = entry.getKey();
            long minutes = entry.getValue();

            DayOfWeek day = date.getDayOfWeek();

            boolean weekend = day == DayOfWeek.SATURDAY
                    || day == DayOfWeek.SUNDAY;

            // Automatically deduct lunch only on weekdays,
            // above the threshold, when no lunch was recorded.
            if (!weekend
                    && minutes > shift.getLunchThreshold()
                    && !recordedLunchBreaks.contains(date)) {

                minutes -= shift.getLunchDuration();
            }

            total += minutes;
        }

        return Math.toIntExact(total);
    }

    public static BigDecimal calculateAbsenteeism(
            ArrayList<Punch> punchlist, Shift shift) {

        // The assignment currently assumes five scheduled workdays.
        long scheduledMinutes =
                (shift.getShiftDuration().longValue()
                - shift.getLunchDuration().longValue()) * 5;

        if (scheduledMinutes <= 0) {
            throw new IllegalArgumentException(
                    "Scheduled work minutes must be positive"
            );
        }

        int workedMinutes =
                calculateTotalMinutes(punchlist, shift);

        BigDecimal scheduled =
                BigDecimal.valueOf(scheduledMinutes);

        BigDecimal missed =
                scheduled.subtract(BigDecimal.valueOf(workedMinutes));

        return missed
                .multiply(BigDecimal.valueOf(100))
                .divide(scheduled, 2, RoundingMode.HALF_UP);
    }

    /**
     * <p>Returns a serialized JSON String containing the information of a list of punches.</p>
     * @param punchlist the list of punches to be serialized
     * @return the serialized JSON String
     */
    public static String getPunchListAsJSON(
            ArrayList<Punch> punchlist) {

        return Jsoner.serialize(buildPunchData(punchlist));
    }

    public static String getPunchListPlusTotalsAsJSON(
            ArrayList<Punch> punchlist, Shift shift) {

        int totalMinutes =
                calculateTotalMinutes(punchlist, shift);

        String absenteeism =
                calculateAbsenteeism(punchlist, shift)
                        .setScale(2, RoundingMode.HALF_UP)
                        .toPlainString() + "%";

        HashMap<String, Object> json = new HashMap<>();

        json.put("punchlist", buildPunchData(punchlist));
        json.put("totalminutes", totalMinutes);
        json.put("absenteeism", absenteeism);

        return Jsoner.serialize(json);
    }

    /**
     * Builds punch data in the same order as the supplied list.
     * Shared by the daily and pay-period JSON methods.
     */
    private static ArrayList<HashMap<String, String>> buildPunchData(
            ArrayList<Punch> punchlist) {

        ArrayList<HashMap<String, String>> punches =
                new ArrayList<>();

        for (Punch punch : punchlist) {

            HashMap<String, String> data = new HashMap<>();

            data.put("id", punch.getId().toString());
            data.put("terminalid", punch.getTerminalid().toString());
            data.put("badgeid", punch.getBadge().getId());
            data.put("punchtype", punch.getPunchtype().toString());

            data.put(
                    "originaltimestamp",
                    punch.getOriginaltimestamp()
                            .format(TIMESTAMP_FORMAT)
                            .toUpperCase(Locale.US)
            );

            data.put(
                    "adjustedtimestamp",
                    punch.getAdjustedtimestamp()
                            .format(TIMESTAMP_FORMAT)
                            .toUpperCase(Locale.US)
            );

            data.put(
                    "adjustmenttype",
                    punch.getAdjustmenttype().toString()
            );

            punches.add(data);
        }

        return punches;
    }
}