package PayrollSystem;

import java.io.FileReader;
import java.io.BufferedReader;
import java.io.FileWriter;
import java.io.BufferedWriter;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.NoSuchElementException;

public class Analytics
{
    private static final HashMap<String, Number> data = new HashMap<>();
    private static final String[] FILE_HEADERS = {"CompanyIncome","CompanyPayments","EmployeeCount","BasePayEmployeeCount","CommissionEmployeeCount","HighestWageEmployeeID","LowestWageEmployeeID"};
    public static final String ANALYTICS_FILE_NAME = "Analytics.csv";
    public static final String ANALYTICS_EMPTY = Visuals.RED + "Cannot perform action because no analytics records are loaded. Please load analytics records and try again" + Visuals.RESET;
    private static String fileReference;


    public static void loadAnalytics()
    {
        loadAnalytics(ANALYTICS_FILE_NAME);
    }

    //Loads analytics from specified file
    public static void loadAnalytics(String filePath)
    {
        HashMap<String, Number> loadedData = new HashMap<>();
        fileReference = filePath;
        try
        {
            FileReader fReader = new FileReader(filePath);
            BufferedReader buffReader = new BufferedReader(fReader);
            buffReader.readLine();
            String line = buffReader.readLine();
            String[] values = line.split(",");

            if(FILE_HEADERS.length == values.length)
            {
                for(int index = 0; index < FILE_HEADERS.length; index++)
                {
                    String currentHeader = FILE_HEADERS[index];
                    if(currentHeader.equals("CompanyIncome") || currentHeader.equals("CompanyPayments"))
                    {
                        loadedData.put(currentHeader, new BigDecimal(values[index]));
                    }
                    else
                    {
                        loadedData.put(currentHeader, Integer.parseInt(values[index]));
                    }
                }
                data.clear();
                data.putAll(loadedData);
            }
            else
            {
                throw new Exception(Visuals.RED + "Values-Headers mismatch in " + filePath +" file. Cannot load analytics data." + Visuals.RESET);
            }
            fReader.close();
            buffReader.close();
        }
        catch (Exception e) {
            System.out.println(Visuals.RED + "Error: " + e.getMessage() + Visuals.RESET);}
    }

    //Recalculates all analytics based on in-session employee data
    public static void recalculateAnalytics(EmployeeReader reader)
    {
        data.put("CompanyPayments", countTotalPayments(reader));
        data.put("EmployeeCount", countEmployees(reader));
        data.put("BasePayEmployeeCount", countEmployees(reader, BasePayEmployee.class));
        data.put("CommissionEmployeeCount", countEmployees(reader, CommissionPayEmployee.class));
        data.put("HighestWageEmployeeID", calculateHighestWageEmployee(reader).getIdNumber());
        data.put("LowestWageEmployeeID", calculateLowestWageEmployee(reader).getIdNumber());
    }

    //Public setter methods
    public static void addCompanyIncome(BigDecimal income)
    {
        ensureAnalyticsLoaded();
        BigDecimal newVal = (BigDecimal) (data.getOrDefault("CompanyIncome", 0));
        data.put("CompanyIncome", newVal.add(income));
    }
    public static void addCompanyPayments(BigDecimal payments)
    {
        ensureAnalyticsLoaded();
        BigDecimal newVal = (BigDecimal) (data.getOrDefault("CompanyPayments", 0));
        data.put("CompanyPayments", newVal.add(payments));
    }
    public static void addEmployee(Employee employee, EmployeeReader reader)
    {
        ensureAnalyticsLoaded();
        data.put("EmployeeCount", countEmployees(reader));
        if(employee instanceof BasePayEmployee)
        {
            data.put("BasePayEmployeeCount", countEmployees(reader, BasePayEmployee.class));
        }
        else if(employee instanceof CommissionPayEmployee)
        {
            data.put("CommissionEmployeeCount", countEmployees(reader, CommissionPayEmployee.class));
        }
        if(employee instanceof BasePayEmployee basePayEmployee)
        {
            data.put("HighestWageEmployeeID", calculateHighestWageEmployee(reader).getIdNumber());
            data.put("LowestWageEmployeeID", calculateLowestWageEmployee(reader).getIdNumber());
        }

    }
    public static void removeEmployee(Class<? extends Employee> employeeType, EmployeeReader reader)
    {
        ensureAnalyticsLoaded();
        data.put("EmployeeCount", countEmployees(reader));
        if(employeeType.equals(BasePayEmployee.class))
        {
            data.put("BasePayEmployeeCount", countEmployees(reader, BasePayEmployee.class));
        }
        else if(employeeType.equals(CommissionPayEmployee.class))
        {
            data.put("CommissionEmployeeCount", countEmployees(reader, CommissionPayEmployee.class));
        }
        data.put("HighestWageEmployeeID", calculateHighestWageEmployee(reader).getIdNumber());
        data.put("LowestWageEmployeeID", calculateLowestWageEmployee(reader).getIdNumber());
    }
    public static void setHighestWageEmployee(EmployeeReader reader)
    {
        ensureAnalyticsLoaded();
        data.put("HighestWageEmployeeID", calculateHighestWageEmployee(reader).getIdNumber());
    }
    public static void setLowestWageEmployee(EmployeeReader reader)
    {
        ensureAnalyticsLoaded();
        data.put("LowestWageEmployeeID", calculateLowestWageEmployee(reader).getIdNumber());
    }
    public static void writeAnalyticsData()
    {
        ensureAnalyticsLoaded();
        String fileName = fileReference;
        try
        {
            FileWriter fWriter = new FileWriter(fileName);
            BufferedWriter bWriter = new BufferedWriter(fWriter);

            for(int index = 0; index < FILE_HEADERS.length; index++)
            {
                String header = FILE_HEADERS[index];
                bWriter.write(header + (index != FILE_HEADERS.length - 1 ? "," : ""));
                bWriter.flush();
            }
            bWriter.newLine();
            for(int index =0; index < FILE_HEADERS.length; index++)
            {
                Number value = data.get(FILE_HEADERS[index]);
                bWriter.write(value + (index != FILE_HEADERS.length - 1 ? "," : ""));
                bWriter.flush();
            }

            bWriter.close();
            fWriter.close();
        }
        catch (Exception e) {System.out.println(Visuals.RED + "Error: " + e.getMessage() + Visuals.RESET);}
    }

    //Public getter methods
    public static BigDecimal getCompanyIncome()
    {
        ensureAnalyticsLoaded();
        return (BigDecimal) data.getOrDefault("CompanyIncome", BigDecimal.ZERO);
    }
    public static BigDecimal getCompanyPayments()
    {
        ensureAnalyticsLoaded();
        return (BigDecimal) data.getOrDefault("CompanyPayments", BigDecimal.ZERO);
    }
    public static int getEmployeeCount()
    {
        ensureAnalyticsLoaded();
        return data.getOrDefault("EmployeeCount", 0).intValue();
    }
    public static int getEmployeeCount(Class<? extends Employee> employeeType)
    {
        ensureAnalyticsLoaded();
        if(employeeType == BasePayEmployee.class)
        {
            return data.getOrDefault("BasePayEmployeeCount", 0).intValue();
        }
        else if(employeeType == CommissionPayEmployee.class)
        {
            return data.getOrDefault("CommissionEmployeeCount", 0).intValue();
        }
        else
        {
            throw new IllegalArgumentException("Unsupported employee type: " + employeeType.getName());
        }
    }
    public static Employee getHighestWageEmployee(EmployeeReader reader)
    {
        ensureAnalyticsLoaded();
        return reader.searchEmployees(data.getOrDefault("HighestWageEmployeeID", 0).intValue());
    }
    public static Employee getLowestWageEmployee(EmployeeReader reader)
    {
        ensureAnalyticsLoaded();
        return reader.searchEmployees(data.getOrDefault("LowestWageEmployeeID", 0).intValue());
    }
    public static boolean isDataEmpty()
    {
        return data.isEmpty();
    }

    //Private helper functions
    private static BigDecimal countTotalPayments(EmployeeReader reader)
    {
        BigDecimal totalPayment =BigDecimal.ZERO;

        for(Employee employee : reader.getEmployees().values())
        {
            totalPayment = totalPayment.add(employee.getAccountBalance());
        }
        return  totalPayment;
    }
    private static int countEmployees(EmployeeReader reader)
    {
        return reader.getEmployees().size();
    }
    private static int countEmployees(EmployeeReader reader, Class<? extends Employee> employeeType)
    {
        int count = 0;
        for(Employee employee : reader.getEmployees().values())
        {
            if(employeeType.isInstance(employee))
            {
                count++;
            }
        }
        return count;
    }
    private static Employee calculateLowestWageEmployee(EmployeeReader reader)
    {
        BasePayEmployee lowestPaidEmployee = new BasePayEmployee();
        lowestPaidEmployee.setHourlyRate(new BigDecimal(Double.toString(Double.MAX_VALUE)));
        for(Employee employee : reader.getEmployees().values())
        {
            if(employee instanceof BasePayEmployee basePayEmployee)
            {
                if(basePayEmployee.getHourlyRate().compareTo(lowestPaidEmployee.getHourlyRate()) < 0)
                {
                    lowestPaidEmployee = basePayEmployee;
                }
            }
        }
        return lowestPaidEmployee;
    }
    private static Employee calculateHighestWageEmployee(EmployeeReader reader)
    {
        BasePayEmployee highestPaidEmployee = new BasePayEmployee();
        highestPaidEmployee.setHourlyRate(BigDecimal.ZERO);
        for(Employee employee : reader.getEmployees().values())
        {
            if(employee instanceof BasePayEmployee basePayEmployee)
            {
                if(basePayEmployee.getHourlyRate().compareTo(highestPaidEmployee.getHourlyRate()) > 0)
                {
                    highestPaidEmployee = basePayEmployee;
                }
            }
        }
        return highestPaidEmployee;
    }
    //Ensures that analytics records are loaded. An empty dataset results in an exception being thrown.
    private static void ensureAnalyticsLoaded()
    {
        if(data.isEmpty())
        {
            throw new IllegalStateException(ANALYTICS_EMPTY);
        }
    }


}
