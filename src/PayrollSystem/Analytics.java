package PayrollSystem;

import java.io.*;
import java.util.HashMap;
import java.util.NoSuchElementException;

public class Analytics
{
    private static final HashMap<String, Double> data = new HashMap<>();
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
                    data.put(FILE_HEADERS[index], Double.parseDouble(values[index]));
                }
            }
            else
            {
                throw new Exception(Visuals.RED + "Values-Headers mismatch in " + filePath +" file. Cannot load analytics data." + Visuals.RESET);
            }
        }
        catch (Exception e) {System.out.println(Visuals.RED + "Error: " + e.getMessage() + Visuals.RESET);}
    }

    //Recalculates all analytics based on in-session employee data
    public static void recalculateAnalytics(EmployeeReader reader)
    {
        data.replace("CompanyPayments", countTotalPayments(reader));
        data.replace("EmployeeCount", (double) countEmployees(reader));
        data.replace("BasePayEmployeeCount", (double) countEmployees(reader, BasePayEmployee.class));
        data.replace("CommissionEmployeeCount", (double) countEmployees(reader, CommissionPayEmployee.class));
        data.replace("HighestWageEmployeeID", (double) calculateHighestWageEmployee(reader).getIdNumber());
        data.replace("LowestWageEmployeeID", (double) calculateLowestWageEmployee(reader).getIdNumber());
    }

    //Public setter methods
    public static void addCompanyIncome(double income)
    {
        ensureAnalyticsLoaded();
        data.replace("CompanyIncome", (data.getOrDefault("CompanyIncome", 0.0) + income));
    }
    public static void addCompanyPayments(double payments)
    {
        ensureAnalyticsLoaded();
        data.replace("CompanyPayments", (data.getOrDefault("CompanyPayments", 0.0) + payments));
    }
    public static void addEmployee(Employee employee)
    {
        ensureAnalyticsLoaded();
        data.replace("EmployeeCount", (data.getOrDefault("EmployeeCount", 0.0) + 1));
        if(employee.getClass().equals(BasePayEmployee.class))
        {
            data.replace("BasePayEmployee", (data.getOrDefault("BasePayEmployee", 0.0) + 1));
        }
        else if(employee.getClass().equals(CommissionPayEmployee.class))
        {
            data.replace("CommissionEmployee", (data.getOrDefault("CommissionEmployee", 0.0) + 1));
        }
        if(employee instanceof BasePayEmployee basePayEmployee)
        {
            if(basePayEmployee.getHourlyRate() > data.getOrDefault("HighestWageEmployeeID", 0.0))
            {
                data.replace("HighestWageEmployeeID", basePayEmployee.getHourlyRate());
            }
            else if(basePayEmployee.getHourlyRate() < data.getOrDefault("LowestWageEmployeeID", 0.0))
            {
                data.replace("LowestWageEmployeeID", basePayEmployee.getHourlyRate());
            }
        }

    }
    public static void removeEmployee(Class<? extends Employee> employeeType, EmployeeReader reader)
    {
        ensureAnalyticsLoaded();
        data.replace("EmployeeCount", (data.getOrDefault("EmployeeCount", 0.0) -1));
        if(employeeType.equals(BasePayEmployee.class))
        {
            data.replace("BasePayEmployee", (data.getOrDefault("BasePayEmployee", 0.0) -1));
        }
        else if(employeeType.equals(CommissionPayEmployee.class))
        {
            data.replace("CommissionEmployee", (data.getOrDefault("CommissionEmployee", 0.0) -1));
        }
        data.replace("HighestWageEmployeeID", (double) calculateHighestWageEmployee(reader).getIdNumber());
        data.replace("LowestWageEmployeeID", (double) calculateLowestWageEmployee(reader).getIdNumber());
        calculateLowestWageEmployee(reader);
    }
    public static void setHighestWageEmployee(Employee employee)
    {
        ensureAnalyticsLoaded();
        if(employee instanceof BasePayEmployee basePayEmployee)
        {
            data.replace("HighestWageEmployeeID", basePayEmployee.getHourlyRate());
        }
    }
    public static void setLowestWageEmployee(Employee employee)
    {
        ensureAnalyticsLoaded();
        if(employee instanceof BasePayEmployee basePayEmployee)
        {
            data.replace("LowestWageEmployeeID", basePayEmployee.getHourlyRate());
        }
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
                double value = data.get(FILE_HEADERS[index]);
                bWriter.write(value + (index != FILE_HEADERS.length - 1 ? "," : ""));
                bWriter.flush();
            }

            bWriter.close();
            fWriter.close();
        }
        catch (Exception e) {System.out.println(Visuals.RED + "Error: " + e.getMessage() + Visuals.RESET);}
    }

    //Public getter methods
    public static HashMap<String, Double> getData()
    {
        return data;
    }
    public static double getCompanyIncome()
    {
        ensureAnalyticsLoaded();
        return data.get("CompanyIncome");
    }
    public static double getCompanyPayments()
    {
        ensureAnalyticsLoaded();
        return data.getOrDefault("CompanyPayments", 0.0);
    }
    public static int getEmployeeCount()
    {
        ensureAnalyticsLoaded();
        return data.getOrDefault("EmployeeCount", 0.0).intValue();
    }
    public static int getEmployeeCount(Class<? extends Employee> employeeType)
    {
        ensureAnalyticsLoaded();
        if(employeeType == BasePayEmployee.class)
        {
            return data.getOrDefault("BasePayEmployeeCount", 0.0).intValue();
        }
        else if(employeeType == CommissionPayEmployee.class)
        {
            return data.getOrDefault("CommissionEmployeeCount", 0.0).intValue();
        }
        else
        {
            throw new IllegalArgumentException("Unsupported employee type: " + employeeType.getName());
        }
    }
    public static Employee getHighestWageEmployee(EmployeeReader reader)
    {
        ensureAnalyticsLoaded();
        return reader.searchEmployees(data.getOrDefault("HighestWageEmployeeID", 0.0).intValue());
    }
    public static Employee getLowestWageEmployee(EmployeeReader reader)
    {
        ensureAnalyticsLoaded();
        return reader.searchEmployees(data.getOrDefault("LowestWageEmployeeID", 0.0).intValue());
    }
    public static String getFileReference()
    {
        return fileReference;
    }

    //Private helper functions
    private static double countTotalPayments(EmployeeReader reader)
    {
        double totalPayment = 0;

        for(Employee employee : reader.getEmployees().values())
        {
            totalPayment += employee.getAccountBalance();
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
        lowestPaidEmployee.setHourlyRate(Double.MAX_VALUE);
        for(Employee employee : reader.getEmployees().values())
        {
            if(employee instanceof BasePayEmployee basePayEmployee)
            {
                if(basePayEmployee.getHourlyRate() < lowestPaidEmployee.getHourlyRate())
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
        for(Employee employee : reader.getEmployees().values())
        {
            if(employee instanceof BasePayEmployee basePayEmployee)
            {
                if(basePayEmployee.getHourlyRate() > highestPaidEmployee.getHourlyRate())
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
            throw new NoSuchElementException(ANALYTICS_EMPTY);
        }
    }


}
