package edu.jsu.mcis.cs310.tas_fa26;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;

public class Absenteeism {

    private final Employee employee;
    private final LocalDate payperiod;
    private final BigDecimal percentage;

    public Absenteeism(Employee employee, LocalDate payperiod,
                       BigDecimal percentage) {

        this.employee = employee;

        this.payperiod = payperiod.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY)
        );

        this.percentage = percentage;
    }

    public Employee getEmployee() {
        return employee;
    }

    public LocalDate getPayperiod() {
        return payperiod;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }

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