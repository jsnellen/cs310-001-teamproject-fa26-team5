package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.EventType;
import edu.jsu.mcis.cs310.tas_fa26.Punch;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import edu.jsu.mcis.cs310.tas_fa26.DailySchedule;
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
 *
 * Provides methods for calculating worked minutes and absenteeism,
 * and encoding punch records and pay-period totals as JSON.
 *
 * @author Arun Kamar Yadav (pay-period JSON encoding contribution)
 * @author Ahmad Ogletree
 */
public final class DAOUtility {
    
/**
 * Returns the daily schedule in effect for the given day of the week,
 * falling back to the shift's default schedule if no entry exists.
 *
 * @author Vehbi Bera Papuccu
 * @param shift the shift containing the daily schedules
 * @param day the day of the week
 * @return the schedule that applies on that day, never null
 */    
    private static DailySchedule scheduleFor(Shift shift, DayOfWeek day) {
            DailySchedule ds = shift.getDailySchedule(day);
            return (ds != null) ? ds : shift.getDefaultSchedule();
        }

    /**
     *
     * <p>A formatter to format {@code LocalDateTime} instances to be more readable.</p>
     */
    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern(
                    "EEE MM/dd/yyyy HH:mm:ss",
                    Locale.US
            );

    /**
     * Prevents instantiation because utility methods are accessed statically.
     */
    private DAOUtility() {
    }

    /**
    * Calculates the total minutes worked from a list of punches.
    * Matches clock-in and clock-out punches, applies lunch deductions
    * when needed, and calculates the total worked time. The lunch
    * threshold and lunch period for each day are taken from that day's
    * schedule in the shift, not from the shift defaults.
    *
    * @author Vehbi Bera Papuçcu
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

                        DailySchedule ds = scheduleFor(shift, date.getDayOfWeek());

                        LocalDateTime lunchStart = date.atTime(ds.getLunchStart());
                        LocalDateTime lunchStop = date.atTime(ds.getLunchStop());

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
            DailySchedule ds = scheduleFor(shift, day);

            if (!weekend
                    && minutes > ds.getLunchThreshold()
                    && !recordedLunchBreaks.contains(date)) {

                minutes -= Duration.between(
                        ds.getLunchStart(), ds.getLunchStop()).toMinutes();
            }

            total += minutes;
        }

        return Math.toIntExact(total);
    }

    /**
     * Calculates the employee's absenteeism percentage for a pay period
     * containing five scheduled workdays.
     *
     * Scheduled minutes exclude each day's lunch duration. Absenteeism
     * is calculated as scheduled minutes minus worked minutes, divided
     * by scheduled minutes and multiplied by 100. Negative values
     * indicate that the employee worked more than the scheduled time.
     * 
     * Vehbi Bera Papuccu also helped with version 2 of the code
     * 
     * @param punchlist the employee's adjusted punches for the pay period
     * @param shift the employee's assigned shift
     * @return the absenteeism percentage rounded to two decimal places
     *         using HALF_UP rounding
     * @throws IllegalArgumentException if scheduled minutes are not positive,
     *         a required adjusted timestamp is missing, or a paired
     *         clock-out precedes its clock-in
     * @throws ArithmeticException if total worked minutes exceed the int range
     * @author Vehbi Bera Papuccu
     */
    public static BigDecimal calculateAbsenteeism(
            ArrayList<Punch> punchlist, Shift shift) {

        long scheduledMinutes = 0;

        for (DayOfWeek d : new DayOfWeek[] {
                DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY }) {

            DailySchedule ds = scheduleFor(shift, d);

            // start == stop means a day off
            if (ds.getShiftStart().equals(ds.getShiftStop())) {
                continue;
            }

            scheduledMinutes +=
                    Duration.between(ds.getShiftStart(), ds.getShiftStop()).toMinutes()
                    - Duration.between(ds.getLunchStart(), ds.getLunchStop()).toMinutes();
        }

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

    /**
     * Encodes an employee's pay-period punches, total worked minutes,
     * and absenteeism percentage as a JSON object.
     *
     * The "punchlist" property contains punch records in their supplied
     * order. The "totalminutes" property is a JSON number, and
     * "absenteeism" is a string with two decimal places followed by "%".
     * Individual punch properties are represented as strings.
     *
     * @param punchlist the employee's punches for the entire pay period,
     *                  already adjusted and containing database IDs
     * @param shift the employee's assigned shift
     * @return the JSON string containing punches, total minutes,
     *         and absenteeism
     * @throws IllegalArgumentException if time calculation encounters
     *         invalid punch data or nonpositive scheduled minutes
     * @throws ArithmeticException if total worked minutes exceed the int range
     */
    public static String getPunchListPlusTotalsAsJSON(
            ArrayList<Punch> punchlist, Shift shift) {

        // Calculate worked minutes using the shared totaling method.
        int totalMinutes =
                calculateTotalMinutes(punchlist, shift);

        // Format absenteeism with two decimal places and a percent sign.
        String absenteeism =
                calculateAbsenteeism(punchlist, shift)
                        .setScale(2, RoundingMode.HALF_UP)
                        .toPlainString() + "%";

        // Combine punch records and totals into one JSON object.
        HashMap<String, Object> json = new HashMap<>();

        json.put("punchlist", buildPunchData(punchlist));
        json.put("totalminutes", totalMinutes);
        json.put("absenteeism", absenteeism);

        return Jsoner.serialize(json);
    }

    /**
     * Builds punch data in the same order as the supplied list.
     * Shared by the daily and pay-period JSON methods.
     *
     * Each map contains the punch ID, terminal ID, badge ID, punch type,
     * original timestamp, adjusted timestamp, and adjustment type.
     * All values are stored as strings, with timestamps formatted
     * using uppercase US day abbreviations.
     *
     * @param punchlist the punches to encode, each containing an ID,
     *                  badge, timestamps, punch type, and adjustment type
     * @return a list of maps containing the punch properties as strings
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