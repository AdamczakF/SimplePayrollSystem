package PayrollSystem;

import java.math.BigDecimal;

public class CommissionPayEmployee extends Employee{

    public CommissionPayEmployee()
    {
    }

    public CommissionPayEmployee(String firstName, String lastName, int age, int idNumber, BigDecimal accountBalance, EmployeeReader reader)
    {
        super(firstName, lastName, age, idNumber, accountBalance, reader);
    }

    @Override
    public BigDecimal calculateEarnings(BigDecimal commission)
    {
        return commission;
    }

    @Override
    public String outputFileFormat()
    {
        return String.format("\"%s\", \"%s\", \"%s\", %s, %s, %s", getClass().getSimpleName(), getFirstName(), getLastName(), getAge(), getIdNumber(), getAccountBalance());
    }
}