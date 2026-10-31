package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.io.StringWriter;
import java.time.DayOfWeek;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests JSON serialization of shifts and daily schedules.
 * These tests do not require database access.
 *
 * @author Arun Kumar Yadav
 */
public class ShiftSerializationTest {

    /** Expected JSON for the standard daily schedule. */
    private static final String STANDARD_JSON =
            "{\"shiftstart\":\"07:00:00\","
            + "\"shiftstop\":\"15:30:00\","
            + "\"lunchstart\":\"12:00:00\","
            + "\"lunchstop\":\"12:30:00\","
            + "\"graceperiod\":5,"
            + "\"dockpenalty\":15,"
            + "\"roundinterval\":15,"
            + "\"lunchthreshold\":360}";

    /**
     * Creates a daily schedule with the specified work times.
     *
     * @param start the shift starting time
     * @param stop the shift ending time
     * @return the daily schedule
     */
    private DailySchedule createSchedule(String start, String stop) {

        HashMap<String, String> rules = new HashMap<>();

        rules.put("shiftstart", start);
        rules.put("shiftstop", stop);
        rules.put("lunchstart", "12:00:00");
        rules.put("lunchstop", "12:30:00");
        rules.put("graceperiod", "5");
        rules.put("dockpenalty", "15");
        rules.put("roundinterval", "15");
        rules.put("lunchthreshold", "360");

        return new DailySchedule(rules);
    }

    /**
     * Checks daily schedule values and both serialization methods.
     *
     * @throws Exception if JSON conversion or writing fails
     */
    @Test
    public void testDailyScheduleStringAndWriter() throws Exception {

        DailySchedule schedule =
                createSchedule("07:00:00", "15:30:00");

        Object expected = Jsoner.deserialize(STANDARD_JSON);

        assertEquals(expected, Jsoner.deserialize(schedule.toJson()));

        StringWriter writer = new StringWriter();
        schedule.toJson(writer);

        assertEquals(expected, Jsoner.deserialize(writer.toString()));
    }

    /**
     * Checks serialization of a day-off schedule.
     *
     * @throws Exception if JSON conversion fails
     */
    @Test
    public void testDayOffSchedule() throws Exception {

        DailySchedule schedule =
                createSchedule("00:00:00", "00:00:00");

        JsonObject actual =
                (JsonObject) Jsoner.deserialize(schedule.toJson());

        assertEquals("00:00:00", actual.get("shiftstart"));
        assertEquals("00:00:00", actual.get("shiftstop"));
        assertEquals(8, actual.size());
        assertEquals(
                360,
                ((Number) actual.get("lunchthreshold")).intValue()
        );
    }

    /**
     * Checks nested default schedules and the initial workweek.
     *
     * @throws Exception if JSON conversion fails
     */
    @Test
    public void testDefaultShift() throws Exception {

        Shift shift = new Shift(
                1,
                "Shift 1",
                createSchedule("07:00:00", "15:30:00")
        );

        JsonObject actual =
                (JsonObject) Jsoner.deserialize(shift.toJson());

        assertEquals(4, actual.size());
        assertEquals(1, ((Number) actual.get("id")).intValue());
        assertEquals("Shift 1", actual.get("description"));

        Object expectedSchedule = Jsoner.deserialize(STANDARD_JSON);

        assertEquals(expectedSchedule, actual.get("defaultschedule"));

        JsonObject days = (JsonObject) actual.get("schedule");

        assertEquals(5, days.size());

        for (int day = 1; day <= 5; day++) {
            assertEquals(
                    expectedSchedule,
                    days.get(String.valueOf(day))
            );
        }

        assertFalse(days.containsKey("6"));
        assertFalse(days.containsKey("7"));
    }

    /**
     * Checks overridden schedules, escaped descriptions,
     * and serialization of a shift nested in another JSON object.
     *
     * @throws Exception if JSON conversion or writing fails
     */
    @Test
    public void testOverrideWriterAndNestedShift() throws Exception {

        String description = "Early \"Friday\"";

        Shift shift = new Shift(
                2,
                description,
                createSchedule("07:00:00", "15:30:00")
        );

        shift.setDailySchedule(
                DayOfWeek.FRIDAY,
                createSchedule("07:00:00", "14:30:00")
        );

        StringWriter writer = new StringWriter();
        shift.toJson(writer);

        JsonObject actual =
                (JsonObject) Jsoner.deserialize(writer.toString());

        assertEquals(Jsoner.deserialize(shift.toJson()), actual);
        assertEquals(description, actual.get("description"));

        JsonObject days = (JsonObject) actual.get("schedule");
        JsonObject friday = (JsonObject) days.get("5");

        assertEquals("14:30:00", friday.get("shiftstop"));
        assertEquals(
                Jsoner.deserialize(STANDARD_JSON),
                actual.get("defaultschedule")
        );
        assertEquals(
                Jsoner.deserialize(STANDARD_JSON),
                days.get("1")
        );

        JsonObject wrapper = new JsonObject();
        wrapper.put("shift", shift);

        JsonObject nested =
                (JsonObject) Jsoner.deserialize(Jsoner.serialize(wrapper));

        assertEquals(actual, nested.get("shift"));
    }
}