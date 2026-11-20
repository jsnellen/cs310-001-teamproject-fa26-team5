package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.Jsonable;
import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.io.IOException;
import java.io.Writer;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;

/**
 * <p>Represents an employee's absenteeism record for a single pay period.</p>
 *
 * @author Resh Vallukattil
 */
public class Absenteeism implements Jsonable {

    /**
     * The employee associated with this absenteeism record.
     */
    private Employee employee;

    /**
     * The Sunday representing the beginning of the pay period.
     */
    private LocalDate payperiod;

    /**
     * The employee's absenteeism percentage for the pay period.
     */
    private BigDecimal percentage;

    /**
     * <p>Creates an absenteeism record for the specified employee and
     * pay period.</p>
     *
     * @param employee the employee associated with the record
     * @param payperiod a date within the pay period
     * @param percentage the absenteeism percentage
     */
    public Absenteeism(Employee employee, LocalDate payperiod,
                       BigDecimal percentage) {

        this.employee = employee;

        this.payperiod = payperiod.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY)
        );

        this.percentage = percentage;
    }

    /**
     * <p>Returns the employee associated with this absenteeism record.</p>
     *
     * @return the employee associated with the record
     */
    public Employee getEmployee() {
        return employee;
    }

    /**
     * <p>Returns the first day of the pay period.</p>
     *
     * @return the Sunday beginning the pay period
     */
    public LocalDate getPayperiod() {
        return payperiod;
    }

    /**
     * <p>Returns the absenteeism percentage for the pay period.</p>
     *
     * @return the absenteeism percentage
     */
    public BigDecimal getPercentage() {
        return percentage;
    }
    
    /**
     * Set's the {@code employee} field to a new value
     * 
     * @param employee the new value for the employee
     */
    public void setEmployee(Employee employee){
        this.employee = employee;
    }
    
    /**
     * Set's the {@code payperiod} field to a new value
     * 
     * @param payperiod the new value for the pay period
     */
    public void setPayPeriod(LocalDate payperiod){
        this.payperiod = payperiod;
    }
    
    /**
     * Set's the {@code percentage} field to a new value
     * 
     * @param percentage the new value for the percentage
     */
    public void setPercentage(BigDecimal percentage){
        this.percentage = percentage;
    }

    /**
     * <p>Converts this absenteeism record to JSON format.</p>
     *
     * @return the absenteeism record represented as a JSON string
     */
    @Override
    public String toJson() {

        JsonObject json = toJsonObject();

        return Jsoner.serialize(json);
    }

    /**
     * <p>Writes this absenteeism record in JSON format to the specified
     * writer.</p>
     *
     * @param writable the writer receiving the JSON data
     * @throws IOException if the JSON cannot be written
     */
    @Override
    public void toJson(final Writer writable) throws IOException {

        JsonObject json = toJsonObject();

        json.toJson(writable);
    }

    /**
     * <p>Creates the JSON object used to serialize this absenteeism
     * record.</p>
     *
     * @return a JSON object containing the absenteeism information
     */
    private JsonObject toJsonObject() {

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("MM/dd/yyyy");

        JsonObject json = new JsonObject();

        json.put("payperiod", payperiod.format(formatter));
        json.put("percentage", percentage.setScale(
                4, RoundingMode.HALF_UP));
        json.put("employee", employee);

        return json;
    }

    /**
     * <p>Returns a formatted string containing the employee badge,
     * pay period starting date, and absenteeism percentage.</p>
     *
     * @return the formatted absenteeism record
     */
    @Override
    public String toString() {

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("MM-dd-yyyy");

        BigDecimal displayPercentage =
                percentage.setScale(2, RoundingMode.HALF_UP);

        return "#" + employee.getBadge().getId()
                + " (Pay Period Starting "
                + payperiod.format(formatter)
                + "): "
                + displayPercentage
                + "%";
    }
}