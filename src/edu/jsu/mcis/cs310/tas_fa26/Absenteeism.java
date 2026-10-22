package edu.jsu.mcis.cs310.tas_fa26;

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
public class Absenteeism {

    /**
     * The employee associated with this absenteeism record.
     */
    private final Employee employee;

    /**
     * The Sunday representing the beginning of the pay period.
     */
    private final LocalDate payperiod;

    /**
     * The employee's absenteeism percentage for the pay period.
     */
    private final BigDecimal percentage;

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