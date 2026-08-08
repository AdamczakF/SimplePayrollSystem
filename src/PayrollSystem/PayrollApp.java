package PayrollSystem;

import java.util.NoSuchElementException;
import java.util.Scanner;

public class PayrollApp {

    public static final String COULD_NOT_RUN_FUNCTION_ERROR = Visuals.RED + "Could not complete this action due to an error. Error details:\n" + Visuals.RESET;
    public static final String EMPLOYEE_FOUND_MESSAGE = Visuals.GREEN + "Found employee record!" + Visuals.RESET;
    public static final String EMPLOYEE_NOT_FOUND_MESSAGE = Visuals.YELLOW + "Employee record not found" + Visuals.RESET;
    public static final String INVALID_INPUT_ERROR = Visuals.RED + "Invalid Input: %s" + Visuals.RESET;
    public static final String CONFIRM_EMPLOYEE_UPDATE = "Confirm details correct? (" +Visuals.GREEN + "yes" + Visuals.RESET + "/" + Visuals.RED + "no" + Visuals.RESET + ")";
    public static final String ACTION_CANCELLED = Visuals.YELLOW + "Action cancelled." + Visuals.ITALIC + Visuals.BOLD + " %s" + Visuals.RESET;
    public static boolean isAdminAuthenticated = false;

    //Normal Operation Helper Methods
    private static void handleLoadEmployees(Scanner userInput, EmployeeReader employeeReader)
    {
        System.out.println("Enter the path of the file containing the employee records");
        String filePath = userInput.next();
        employeeReader.loadEmployees(filePath);
    }

    private static void handleEmployeeSearch(Scanner userInput, EmployeeReader employeeReader) throws InterruptedException
    {
        System.out.println("Enter the ID number of the employee to find");
        if(userInput.hasNextInt())
        {
            int searchId = userInput.nextInt();
            System.out.println("Retrieving employee details...");
            Employee queriedEmployee = employeeReader.searchEmployees(searchId);
            if (queriedEmployee != null) {
                System.out.println(EMPLOYEE_FOUND_MESSAGE);
                Thread.sleep(750);
                System.out.println(queriedEmployee);
                Thread.sleep(2000);
            } else {
                System.out.println(EMPLOYEE_NOT_FOUND_MESSAGE);
            }
        }
        else
        {
            System.out.printf(INVALID_INPUT_ERROR, "Please enter a number corresponding to an employee's ID number. Exiting function...");
            userInput.next();
        }
    }

    private static void handlePayEmployee(Scanner userInput, EmployeeReader employeeReader) throws InterruptedException
    {
        System.out.println("Enter the ID number of the employee to pay");
        if (userInput.hasNextInt()) {
            int searchId = userInput.nextInt();
            System.out.println("Retrieving employee details...");
            Employee employee = employeeReader.searchEmployees(searchId);
            if (employee != null) {
                System.out.println(EMPLOYEE_FOUND_MESSAGE);
                Thread.sleep(750);
                double amountToPay = 0;
                System.out.println(employee);
                System.out.println("\nType of employee to pay: " + Visuals.BOLD + employee.getClass().getSimpleName() + Visuals.RESET);
                System.out.println("Enter the number of hours worked or their commission. ");
                System.out.print("€/Hours:");
                if(userInput.hasNextDouble())
                {
                    amountToPay = employee.calculateEarnings(userInput.nextDouble());
                    System.out.printf("\nAmount to pay employee: €%.2f", amountToPay);
                    System.out.println("\n" + CONFIRM_EMPLOYEE_UPDATE);
                    String confirmation = userInput.next();
                    if (confirmation.equals("y") || confirmation.equals("yes"))
                    {
                        employee.setBalance(employee.getAccountBalance() + amountToPay);
                        Analytics.addCompanyPayments(amountToPay);
                        System.out.println(Visuals.GREEN + "Employee paid successfully" + Visuals.RESET);
                        System.out.println(employee);
                        System.out.println(Visuals.BOLD + Visuals.ITALIC + "\nMake sure you save changes before exiting the program" + Visuals.RESET);
                    }
                    else {
                        System.out.printf(ACTION_CANCELLED, "Employee has not been paid\n");
                    }
                    Thread.sleep(2000);
                }
                else
                {
                    userInput.next();
                    throw new InterruptedException(String.format(INVALID_INPUT_ERROR, "Please enter a valid number."));
                }

            }
            else
            {
                System.out.println(EMPLOYEE_NOT_FOUND_MESSAGE);
            }
        }
        else
        {
            userInput.next();
            throw new IllegalArgumentException(String.format(INVALID_INPUT_ERROR, "Please enter a valid number corresponding to an employee's ID number."));
        }
    }

    //Admin Mode Helper Methods
    private static void handleAlterEmployee(Scanner userInput, EmployeeReader employeeReader, EmployeeWriter employeeWriter) throws InterruptedException
    {
        System.out.println("Enter the ID number of the employee to alter");
        if(userInput.hasNextInt())
        {
            int searchId = userInput.nextInt();
            Employee employee = employeeReader.searchEmployees(searchId);
            if (employee != null)
            {
                System.out.println(EMPLOYEE_FOUND_MESSAGE);
                Thread.sleep(750);
                System.out.println(employee);
                System.out.println("\nChoose the details to modify:"
                        + "\n1: First Name"
                        + "\n2: Last Name"
                        + "\n3: Age"
                        + "\n4: ID number"
                        + "\n5: Employee Type");
                if(employee.getClass() == BasePayEmployee.class)
                {
                    System.out.println("6: Hourly Pay");
                }
                if(userInput.hasNextInt())
                {
                    int choice = userInput.nextInt();
                    switch(choice)
                    {
                        case 1:
                        {
                            handleAlterEmployeeName(userInput, employee, true);
                        }
                        break;
                        case 2:
                        {
                            handleAlterEmployeeName(userInput, employee, false);
                        }
                        break;
                        case 3:
                        {
                            handleAlterEmployeeNumerical(userInput, employee, employeeReader, true);
                        }
                        break;
                        case 4:
                        {
                            handleAlterEmployeeNumerical(userInput, employee, employeeReader, false);
                        }
                        break;
                        case 5:
                        {
                            handleAlterEmployeeType(userInput, employee, employeeReader, employeeWriter);
                        }
                        break;
                        case 6:
                        {
                            handleAlterEmployeeHourlyRate(userInput, employee, employeeReader);
                        }
                        break;
                        default: throw new IllegalArgumentException("Please enter a number corresponding to an employee detail. Exiting function...");
                    }
                }
                else
                {
                    userInput.next();
                    throw new IllegalArgumentException(String.format(INVALID_INPUT_ERROR, "Please enter a number corresponding to an employee detail."));
                }
            }
            else
            {
                System.out.println(EMPLOYEE_NOT_FOUND_MESSAGE);
            }
        }
        else
        {
            userInput.next();
            throw new IllegalArgumentException(String.format(INVALID_INPUT_ERROR, "Please enter a number corresponding to an employee's ID number."));
        }
    }

    private static void handleAlterEmployeeName(Scanner userInput, Employee employee, boolean isFirstName) throws InterruptedException
    {
        System.out.println("Enter new " + (isFirstName ? "First" : "Last") + " Name");
        String newName = userInput.next();
        System.out.println("Proposed change: " + (isFirstName ? employee.getFirstName() : employee.getLastName()) + " -> " + newName);
        System.out.println("\n" + CONFIRM_EMPLOYEE_UPDATE);
        String confirmation = userInput.next();
        if(confirmation.equals("yes") || confirmation.equals("y"))
        {
            if (isFirstName) employee.setFirstName(newName);
            else employee.setLastName(newName);

            System.out.println(Employee.SUCCESSFUL_EMPLOYEE_UPDATE_MESSAGE);
            System.out.println(employee);
            Thread.sleep(2000);
        }
        else
        {
            System.out.printf(ACTION_CANCELLED, "Employee has not been updated");
        }
    }

    private static void handleAlterEmployeeNumerical(Scanner userInput, Employee employee, EmployeeReader employeeReader, boolean isAge) throws InterruptedException
    {
        System.out.println("Enter new " + (isAge ? "age" : ("ID number" + Visuals.BOLD + Visuals.ITALIC + " (Must be unique)" + Visuals.RESET)));
        int newVal = userInput.nextInt();
        System.out.println("Proposed change: " + (isAge ? employee.getAge() : employee.getIdNumber()) + " -> " + newVal);
        System.out.println("\n" + CONFIRM_EMPLOYEE_UPDATE);
        String confirmation = userInput.next();
        if(confirmation.equals("yes") || confirmation.equals("y"))
        {
            if(isAge) employee.setAge(newVal);
            else employee.setId(newVal, employeeReader);
            System.out.println(Employee.SUCCESSFUL_EMPLOYEE_UPDATE_MESSAGE);
            System.out.println(employee);
            Thread.sleep(2000);
        }
        else
        {
            System.out.printf(ACTION_CANCELLED, "Employee has not been updated");
        }
    }

    private static void handleAlterEmployeeType(Scanner userInput, Employee employee, EmployeeReader employeeReader, EmployeeWriter employeeWriter) throws InterruptedException
    {
        System.out.println("Choose new employee type"
                + "\n1: BasePayEmployee"
                + "\n2: CommissionPayEmployee");
        int newType = userInput.nextInt();
        System.out.println("Proposed change: " + employee.getClass().getSimpleName() + " -> " + (newType == 1 ? "BasePayEmployee" : "CommissionPayEmployee"));
        System.out.println("\n" + CONFIRM_EMPLOYEE_UPDATE);
        String confirmation = userInput.next();
        if(confirmation.equals("yes") || confirmation.equals("y"))
        {
            if(newType == 1)
            {
                System.out.println("Enter new hourly rate");
                double newRate = userInput.nextDouble();
                employee = employeeWriter.changeEmployeeType(employee, "BasePayEmployee", employeeReader, newRate);
            }
            else
            {
                employee = employeeWriter.changeEmployeeType(employee, "CommissionPayEmployee", employeeReader);
            }

            System.out.println(Employee.SUCCESSFUL_EMPLOYEE_UPDATE_MESSAGE);
            System.out.println(employee);
            Thread.sleep(2000);
        }
        else
        {
            System.out.printf(ACTION_CANCELLED, "Employee has not been updated");
        }
    }

    private static void handleAlterEmployeeHourlyRate(Scanner userInput, Employee employee, EmployeeReader reader) throws InterruptedException
    {
        if(employee.getClass() == BasePayEmployee.class)
        {
            BasePayEmployee basePayEmployee = (BasePayEmployee) employee;
            System.out.println("Enter new hourly rate");
            double newRate = userInput.nextDouble();
            System.out.println("Proposed change: " + basePayEmployee.getHourlyRate() + " -> " + newRate);
            System.out.println("\n" + CONFIRM_EMPLOYEE_UPDATE);
            String confirmation = userInput.next();
            if(confirmation.equals("yes") || confirmation.equals("y"))
            {
                if(Analytics.getHighestWageEmployee(reader) instanceof BasePayEmployee highestPaidEmployee)
                {
                    if(newRate > highestPaidEmployee.getHourlyRate())
                    {
                        Analytics.setHighestWageEmployee(employee);
                    }
                }
                if(Analytics.getLowestWageEmployee(reader) instanceof BasePayEmployee lowestPaidEmployee)
                {
                    if(lowestPaidEmployee.getHourlyRate() > newRate)
                    {
                        Analytics.setLowestWageEmployee(employee);
                    }
                }

                basePayEmployee.setHourlyRate(newRate);
                System.out.println(Employee.SUCCESSFUL_EMPLOYEE_UPDATE_MESSAGE);
                System.out.println(employee);
                Thread.sleep(2000);
            }
            else
            {
                System.out.printf(ACTION_CANCELLED, "Employee has not been updated");
            }
        }
        else
        {
            throw new IllegalArgumentException("Please enter a number corresponding to an employee detail. Exiting function...");
        }
    }

    private static void handleCreateEmployee(Scanner userInput, EmployeeReader employeeReader) throws InterruptedException
    {
        if(employeeReader.getEmployees().isEmpty())
        {
            throw new NoSuchElementException(EmployeeReader.EMPLOYEES_LIST_EMPTY);
        }
        System.out.println("Provide details for the new employee:");
        System.out.print("First Name: ");
        String firstName = userInput.next();
        System.out.print("Last Name: ");
        String lastName = userInput.next();
        System.out.print("Age: ");
        int age = userInput.nextInt();
        System.out.print("ID number " + Visuals.BOLD + Visuals.ITALIC + "Must be unique: " + Visuals.RESET);
        int id = userInput.nextInt();
        System.out.println("Choose new employee type"
                + "\n1: BasePayEmployee"
                + "\n2: CommissionPayEmployee");
        int employeeType = userInput.nextInt();
        double hourlyRate = 0;
        switch (employeeType)
        {
            case 1:
                System.out.print("Hourly Rate: ");
                hourlyRate = userInput.nextDouble();
                break;
            case 2:
                break;
            default:
                throw new IllegalArgumentException("Please enter a number corresponding to an employee type. Exiting function...");
        }
        System.out.println("\n" + CONFIRM_EMPLOYEE_UPDATE);
        String confirmation = userInput.next();
        if(confirmation.equals("yes") || confirmation.equals("y"))
        {
            Employee employee = switch (employeeType) {
                case 1 -> new BasePayEmployee(firstName, lastName, age, id, 0, hourlyRate, employeeReader);
                case 2 -> new CommissionPayEmployee(firstName, lastName, age, id, 0, employeeReader);
                default -> throw new IllegalArgumentException("Please enter a number corresponding to an employee type. Exiting function...");
            };
            employeeReader.getEmployees().put(employee.getIdNumber(), employee);
            Analytics.addEmployee(employee);
            System.out.println(Visuals.GREEN + "Successfully created employee!" + Visuals.RESET);
            Thread.sleep(750);
            System.out.println(employee);
            Thread.sleep(2000);
        }
        else
        {
            System.out.printf(ACTION_CANCELLED, "Employee has not been created");
        }
    }

    public static void handleDeleteEmployee(Scanner userInput, EmployeeReader employeeReader, EmployeeWriter employeeWriter) throws InterruptedException
    {
        System.out.println("Enter the ID number of the employee to find");
        if(userInput.hasNextInt())
        {
            int employeeID = userInput.nextInt();
            Employee employee = employeeReader.searchEmployees(employeeID);
            if(employee != null)
            {
                System.out.println(EMPLOYEE_FOUND_MESSAGE);
                Thread.sleep(750);
                System.out.println(employee);
                System.out.println(Visuals.YELLOW + "\nTHIS EMPLOYEE RECORD WILL BE PERMANENTLY DELETED\n" + Visuals.RESET);
                System.out.println(CONFIRM_EMPLOYEE_UPDATE);
                String confirmation = userInput.next().trim();
                if(confirmation.equals("yes") || confirmation.equals("y"))
                {
                    employeeWriter.deleteEmployee(employee, employeeReader);
                    Analytics.removeEmployee(employee.getClass(), employeeReader);
                    System.out.println(Employee.SUCCESSFUL_EMPLOYEE_UPDATE_MESSAGE);
                }
                else
                {
                    System.out.println(Visuals.YELLOW + "Employee details have not been altered" + Visuals.RESET);
                }
                Thread.sleep(2000);
            }
            else
            {
                System.out.println(EMPLOYEE_NOT_FOUND_MESSAGE);
            }
        }
        else
        {
            throw new IllegalArgumentException(String.format(INVALID_INPUT_ERROR, "Please enter a number corresponding to an employee's ID number."));
        }
    }

    //Analytics Helper Methods
    public static void handleLoadAnalytics(Scanner userInput)
    {
        System.out.println("Enter the path of the file containing the employee records");
        String filePath = userInput.next();
        Analytics.loadAnalytics(filePath);
        System.out.println(Visuals.GREEN + "Employee records loaded without errors." + Visuals.RESET);
    }

    public static void handleEmployeeAnalytics(EmployeeReader reader) throws InterruptedException
    {
        System.out.println("Computing employee analytics...");

        int countOfEmployees = Analytics.getEmployeeCount();
        int countOfBasePayEmployees = Analytics.getEmployeeCount(BasePayEmployee.class);
        int countOfCommissionPayEmployees = Analytics.getEmployeeCount(CommissionPayEmployee.class);
        BasePayEmployee lowestPaidEmployee = (BasePayEmployee) Analytics.getLowestWageEmployee(reader);
        BasePayEmployee highestPaidEmployee = (BasePayEmployee) Analytics.getHighestWageEmployee(reader);
        Thread.sleep(1000);
        System.out.println("------------------------------------");
        System.out.printf("Total count of employees: %d\n", countOfEmployees);
        System.out.printf("Total count of Base Pay Employees: %d (%.2f%%)\n", countOfBasePayEmployees, ((double) countOfBasePayEmployees / (double) countOfEmployees)*100);
        System.out.printf("Total count of Commission Pay Employees: %d (%.2f%%)\n", countOfCommissionPayEmployees, ((double) countOfCommissionPayEmployees / (double) countOfEmployees)*100);
        System.out.printf("Lowest hourly wage Paid: %s\n", (lowestPaidEmployee != null ? String.format("€%.2f", lowestPaidEmployee.getHourlyRate()) : Visuals.YELLOW + "Not found" + Visuals.RESET));
        System.out.printf("Highest hourly wage Paid: %s\n", (highestPaidEmployee != null ? String.format("€%.2f", highestPaidEmployee.getHourlyRate()) : Visuals.YELLOW + "Not found" + Visuals.RESET));
        System.out.println("\n------------------------------------");
        Thread.sleep(2000);
    }

    public static void handleRecordCompanyIncome(Scanner userInput) throws InterruptedException
    {
        System.out.printf("Current company income: €%.2f%n", Analytics.getCompanyIncome());
        System.out.println("Enter the amount to record as income (without commas):");
        System.out.print("€");
        if(userInput.hasNextDouble())
        {
            double income = userInput.nextDouble();
            System.out.println("Proposed change: " + Analytics.getCompanyIncome() + " -> " + (Analytics.getCompanyIncome() + income));
            System.out.println("\n" + CONFIRM_EMPLOYEE_UPDATE);
            String confirmation = userInput.next();
            if(confirmation.equals("yes") || confirmation.equals("y"))
            {
                Analytics.addCompanyIncome(income);
                System.out.println(Visuals.GREEN + "\nSuccessfully updated company income" + Visuals.RESET);
                System.out.printf("Current company income: €%.2f%n", Analytics.getCompanyIncome());
                Thread.sleep(2000);
            }
            else
            {
                System.out.printf(ACTION_CANCELLED, "Income has not been updated");
            }
        }
        else
        {
            System.out.printf(INVALID_INPUT_ERROR, "Action cancelled.");
        }
    }


    //  main method
    public static void main(String[] args) throws InterruptedException {
        //System setup
        Scanner userInput = new Scanner(System.in);
        boolean exit = false;
        EmployeeReader employeeReader = new EmployeeReader();
        EmployeeWriter employeeWriter = new EmployeeWriter();

        //Try loading employees and analytics manually
        employeeReader.loadEmployees();
        if(employeeReader.getEmployees().isEmpty())
        {
            System.out.println(Visuals.RED + "Error: Could not automatically load employees\n" + Visuals.ITALIC + "\nYou can still try loading employees manually by pressing '1' in the Normal Operation menu." + Visuals.RESET);
        }
        Analytics.loadAnalytics();
        if(Analytics.getData().isEmpty())
        {
            System.out.println(Visuals.RED + "Error: Could not automatically load analytics records\n" + Visuals.ITALIC + "\nYou can still try loading analytics records manually by pressing '1' in the Analytics menu." + Visuals.RESET);
        }

        //Start of user interaction with system
        System.out.println(Visuals.GREEN + "\nWelcome to the Payroll System!" + Visuals.RESET);

        while(!exit)
        {
            exit = mainMenu(userInput, employeeReader, employeeWriter);

            if(exit)
            {
                try
                {
                    System.out.println("Save changes? (" + Visuals.GREEN + "yes" + Visuals.RESET + "/" + Visuals.RED + "no" + Visuals.RESET + "/" + Visuals.YELLOW + "cancel" + Visuals.RESET + ")");
                    String choice = userInput.next();
                    if (choice.equals("yes") || choice.equals("y")) {
                        employeeWriter.writeEmployees(employeeReader);
                    } else if (!choice.equals("no") && !choice.equals("n"))
                    {
                        exit = false;
                    }
                }
                catch(Exception e)
                {
                    System.out.println(Visuals.RED + "Error: " + COULD_NOT_RUN_FUNCTION_ERROR + Visuals.ITALIC + e.getMessage() + Visuals.RESET);
                }
            }
        }
    }

    // Main menu method. Acts as the default landing page for the user and allows them to traverse through different menus
    public static boolean mainMenu(Scanner userInput, EmployeeReader employeeReader, EmployeeWriter employeeWriter)
    {
        System.out.println("""
                    
                    Choose an action:
                    1: Normal Operation
                    2: Analytics
                    3: Admin Mode
                    4: Developer Mode
                    
                    Type "exit" to exit the program""");
        String userChoice = userInput.next().trim();
        switch(userChoice) {
            case "1" : normalOperation(userInput, employeeReader, employeeWriter);
            break;
            case "2" : analyticsMenu(userInput, employeeReader);
            break;
            case "3" : adminMode(userInput, employeeReader, employeeWriter);
            break;
            case "exit" : return true;
            default: System.out.printf(INVALID_INPUT_ERROR, "Please enter a number corresponding to an action or type 'exit' to exit.");
        }
        return false;
    }

    // Normal Operations Menu. Provides basic standard user functionality for day-to-day operations.
    public static void normalOperation(Scanner userInput, EmployeeReader employeeReader, EmployeeWriter employeeWriter)
    {
        boolean prevMenu = false;

        while(!prevMenu) {
            System.out.println("""
                    
                    Choose an action:
                    1: Manually load employees from file
                    2: Search for an employee by ID
                    3: Pay an employee
                    4: Save changes
                    0: Return to previous menu""");
            String userChoice = userInput.next().trim();
            switch (userChoice) {
                case "1": {
                    try {
                        handleLoadEmployees(userInput, employeeReader);
                        Thread.sleep(2000);
                    } catch (Exception e) {
                        System.out.println(Visuals.RED + "Error: " + COULD_NOT_RUN_FUNCTION_ERROR + Visuals.ITALIC + e.getMessage() + Visuals.RESET);
                    }
                }
                break;
                case "2": {
                    try {
                        handleEmployeeSearch(userInput, employeeReader);
                    } catch (Exception e) {
                        System.out.println(Visuals.RED + "Error: " + COULD_NOT_RUN_FUNCTION_ERROR + Visuals.ITALIC + e.getMessage() + Visuals.RESET);
                    }
                }
                break;
                case "3": {
                    try {
                        handlePayEmployee(userInput, employeeReader);
                    } catch (Exception e) {
                        System.out.println(Visuals.RED + "Error: " + COULD_NOT_RUN_FUNCTION_ERROR + Visuals.ITALIC + e.getMessage() + Visuals.RESET);
                        System.out.println(Visuals.ITALIC + Visuals.BOLD + "Employee has not been paid" + Visuals.RESET);
                    }
                }
                break;
                case "4": {
                    try {
                        employeeWriter.writeEmployees(employeeReader);
                        System.out.println(Visuals.GREEN + "Employee records saved without errors." + Visuals.RESET);
                    } catch (Exception e) {
                        System.out.println(Visuals.RED + "Error: " + COULD_NOT_RUN_FUNCTION_ERROR + Visuals.ITALIC + e.getMessage() + Visuals.RESET);
                    }
                }
                break;
                case "0": {
                    prevMenu = true;
                }
                break;
                default: {
                    System.out.printf(INVALID_INPUT_ERROR, "Action not recognised. Please select an action from the list");
                }
            }

        }
    }

    //Analytics Menu
    public static void analyticsMenu(Scanner userInput, EmployeeReader employeeReader)
    {
        boolean prevMenu = false;
        while (!prevMenu)
        {
            System.out.println("""
                            
                            Choose an action:
                            1: Manually load analytics from file
                            2: View company cash flow details
                            3: View cumulative employee details
                            4: Record company income
                            5: Manually recalculate analytics
                            6: Save analytics data
                            0: Return to previous menu""");

            String userChoice = userInput.next().trim();
            try {
                switch (userChoice)
                {
                    case "1":
                    {
                        handleLoadAnalytics(userInput);
                    }
                    break;
                    case "3":
                    {
                        handleEmployeeAnalytics(employeeReader);
                    }
                    break;
                    case "4":
                    {
                        handleRecordCompanyIncome(userInput);
                    }
                    break;
                    case "5":
                    {
                        Analytics.recalculateAnalytics(employeeReader);
                        System.out.println(Visuals.GREEN + "Analytics data recalculated without errors" + Visuals.RESET);
                    }
                    break;
                    case "6":
                    {
                        try {
                            Analytics.writeAnalyticsData();
                            System.out.println(Visuals.GREEN + "Employee records saved without errors." + Visuals.RESET);
                        } catch (Exception e) {
                            System.out.println(Visuals.RED + "Error: " + COULD_NOT_RUN_FUNCTION_ERROR + Visuals.ITALIC + e.getMessage() + Visuals.RESET);
                        }
                    }
                    case "0":
                    {
                        prevMenu = true;
                    }
                    break;
                    default: {
                        System.out.printf(INVALID_INPUT_ERROR, "Action not recognised. Please select an action from the list");
                    }
                }
            }
            catch (Exception e)
            {
                System.out.println(Visuals.RED + "Error: " + COULD_NOT_RUN_FUNCTION_ERROR + Visuals.ITALIC + e.getMessage() + Visuals.RESET);
            }
        }
    }

    // Admin Menu. Provides functions for more restricted user actions.
    public static void adminMode(Scanner userInput, EmployeeReader employeeReader, EmployeeWriter employeeWriter) {
        if (!isAdminAuthenticated) {
            System.out.println("Enter admin password");
            String adminPassword = userInput.next().trim();
            if (adminPassword.equals("admin123")) {
                System.out.println(Visuals.GREEN + "Admin access granted." + Visuals.RESET);
                isAdminAuthenticated = true;
            }
        }
            if (isAdminAuthenticated) {
                boolean prevMenu = false;
                while (!prevMenu)
                {
                    System.out.println("""
                            
                            Choose an action:
                            1: Change an employee's details
                            2: Create a new employee
                            3: Delete an employee
                            4: Save changes
                            0: Return to previous menu""");

                    String userChoice = userInput.next().trim();
                    try {
                        switch (userChoice) {
                            case "1":
                            {
                                handleAlterEmployee(userInput, employeeReader, employeeWriter);
                            }
                            break;
                            case "2":
                            {
                                handleCreateEmployee(userInput, employeeReader);
                            }
                            break;
                            case "3":
                            {
                                handleDeleteEmployee(userInput, employeeReader, employeeWriter);
                            }
                            break;
                            case "4":
                            {
                                employeeWriter.writeEmployees(employeeReader);
                            }
                            break;
                            case "0":
                            {
                                prevMenu = true;
                            }
                            break;
                            default: {
                                System.out.printf(INVALID_INPUT_ERROR, "Action not recognised. Please select an action from the list");
                            }
                        }
                    }
                    catch (Exception e)
                    {
                        System.out.println(Visuals.RED + "Error: " + COULD_NOT_RUN_FUNCTION_ERROR + Visuals.ITALIC + e.getMessage() + Visuals.RESET);
                    }
                }
            } else
            {
                System.out.println(Visuals.RED + "Credentials incorrect. Exiting..." + Visuals.RESET);
            }
    }
}