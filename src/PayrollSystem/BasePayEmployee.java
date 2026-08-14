package PayrollSystem;

import java.math.BigDecimal;

public class BasePayEmployee extends Employee{

    private BigDecimal hourlyRate;

    public BasePayEmployee()
    {

    }

    public BasePayEmployee(String firstName, String lastName, int age, int idNumber, BigDecimal accountBalance, BigDecimal hourlyRate, EmployeeReader reader)
    {
        super(firstName, lastName, age, idNumber, accountBalance, reader);
        this.hourlyRate = hourlyRate;
    }

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(BigDecimal rate)
    {
        if(rate.compareTo(BigDecimal.ZERO) >= 0)
        {
            this.hourlyRate = rate;
        }
        else
        {
            throw new IllegalArgumentException(String.format(FAILED_EMPLOYEE_UPDATE_MESSAGE, "hourly rate", getFirstName(), getLastName(), "Hourly rate too small/large"));
        }
    }

    @Override
    public BigDecimal calculateEarnings(BigDecimal hours) {
        return hours.multiply(getHourlyRate());
    }

    @Override
    public String toString()
    {
        return super.toString() + "\nHourly Rate: €" + Visuals.currencyFormat(getHourlyRate());
    }

    @Override
    public String outputFileFormat()
    {
        return String.format("\"%s\", \"%s\", \"%s\", %s, %s, %s, %s", getClass().getSimpleName(), getFirstName(), getLastName(), getAge(), getIdNumber(), getHourlyRate(), getAccountBalance());
    }
}
