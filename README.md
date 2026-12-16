# Simple Payroll System

A command-line payroll app written in Java. It keeps a record of employees, pays them by hours worked or by commission, and tracks the company's income, payments and headcount as you go.

Employee records live in a plain-text file and company figures live in a CSV file, so the app needs no database and no libraries outside the JDK.

> **Note:** This project is finished. It was a learning project I did over summer in 1st year and is no longer maintained.

## Features

- **Two kinds of employee.** Base-pay employees earn an hourly rate times the hours worked. Commission employees are paid the commission amount you enter.
- **Pay employees.** Look someone up by ID, enter hours or commission, review the amount and confirm. Negative amounts are blocked, and anything over €10,000 is flagged before you confirm.
- **Search** any employee by ID.
- **Analytics.** Cash in, cash out, the company balance (surplus or deficit), headcount by employee type, and the highest and lowest hourly wages. They update as records change, so nothing has to be recalculated from scratch.
- **Admin mode** (password protected). Change an employee's details, switch their type, create new employees and delete records.
- **Saving.** Changes are kept in memory until you save from a menu or answer "yes" when you exit.
- Coloured terminal output, `BigDecimal` for money, and input checks that let you type `exit` to back out of most actions.

## Requirements

- JDK 15 or newer (in theory). I've tested it with JDK 21 onwards.
- A terminal that shows ANSI colours.

## Build and run

From the root of the repository:

```bash
# Compile
javac -d out src/PayrollSystem/*.java

# Run from the folder that holds the data files
cd src/PayrollSystem
java -cp ../../out PayrollSystem.PayrollApp
```

At startup the app looks for `employees.txt` and `Analytics.csv` in the **current working directory**. Run it from `src/PayrollSystem` to use the sample data, or load other files by path from the menus.

You can also open the project in an IDE and run `PayrollApp`. Set the run configuration's working directory to `src/PayrollSystem`.

## Using the app

The main menu leads to three areas:

```
1: Normal Operation
2: Analytics
3: Admin Mode
```

| Menu | Options |
|---|---|
| **Normal Operation** | Load employees from a file, search by ID, pay an employee, record company income, save |
| **Analytics** | Load analytics from a file, view cash flow, view employee summary, recalculate analytics, save |
| **Admin Mode** | Change an employee's details, create an employee, delete an employee, save |

Admin mode asks for a password. In this demo it is `admin123`. It's hard-coded in `PayrollApp.java`.

Type `exit` at the main menu to quit. You will be asked whether to save your changes.

### Example: cash flow report

```
Computing cash flow analytics...
------------------------------------
Total cash in: €10,000,000.00
Total cash out: €7,893,770.84
Company cash balance: €2,106,229.16

Current financial status: SURPLUS
------------------------------------
```

## Data files

**`employees.txt`** holds one employee per record:

```
"BasePayEmployee", "Ava", "Walsh", 52, 2, 23.602, 1270.57
"CommissionPayEmployee", "Mia", "Ryan", 59, 4, 12.774
```

The fields are type, first name, last name, age, ID, hourly rate (base-pay employees only) and account balance. The sample file holds about 10,000 generated employees. Any rows that fail to load are listed by row number at startup.

**`Analytics.csv`** holds the company totals: income, payments, employee counts by type, and the IDs of the highest- and lowest-paid hourly employees.

## Project structure

```
src/PayrollSystem/
├── PayrollApp.java             Menus and user input
├── Employee.java               Abstract base class for all employees
├── BasePayEmployee.java        Paid hourly rate × hours
├── CommissionPayEmployee.java  Paid by commission
├── EmployeeReader.java         Loads and parses employee records; lookup by ID
├── EmployeeWriter.java         Saves records, changes employee type, deletes
├── Analytics.java              Company totals and employee statistics
├── Visuals.java                Terminal colours and currency formatting
├── employees.txt               Sample employee data
└── Analytics.csv               Sample analytics data
```

Employees are kept in a `HashMap` and keyed by ID.

## Limitations

This was a learning project and is not meant as production payroll software:

- The admin password is hard-coded in plain text.
- There is no tax, PRSI or USC calculation. Pay is gross only.
- Data is stored in local files, with no concurrency or backups.
- "Developer Mode" is listed on the main menu but was actually never built. 😬
