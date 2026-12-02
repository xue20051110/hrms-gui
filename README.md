# Enterprise HR Management System (GUI)

COMP603/ENSE600 — Program Design & Construction / Software Construction
Assignment 2 (Project 2) — 2026 CJLU — Group P09

| Member | Student ID |
|---|---|
| Yanheng Xue | 26366660 |
| Zhenyu Tang | 26365765 |

This is the Project 2 extension of the Project 1 console application. The same
domain (departments, employees and payroll) is now a Java Swing desktop
application backed by an embedded Apache Derby database, with a DAO layer,
design patterns, 21 JUnit 4 tests and a full Git history.

## Requirements

* JDK 17 or newer (developed and tested with JDK 17 and JDK 25)
* Maven 3.8 or newer
* No database server, no SQL script and no manual setup

## Build and run

```bash
mvn clean package
java -jar target/hrms-gui.jar
```

On Windows you can also double-click `run.bat`. The first start creates the
database under `./db` and inserts three departments, four employees and the
administrator account.

Login: `admin` / `admin123`

Delete the `db` folder to reset the application to its seed data.

## Screens

| Screen | What it does |
|---|---|
| Login | Checks the password against the salted SHA-256 hash in `APP_USER` |
| Dashboard | Employee / department / payroll / average-salary cards, headcount chart, recent activity |
| Departments | Table with headcount per department, add / edit / delete with validation |
| Employees | Search by keyword and department, add / edit / transfer / delete, manager bonus |
| Statistics | Average salary per department, total payroll |
| Activity log | Every change, written by the audit observer |

## Architecture

```
ui (Swing)  ->  service (business rules, events)  ->  dao (interfaces + Derby SQL)  ->  Derby embedded
                     |
                 event.EventBus (Observer)  ->  AuditService, dashboard/table refresh
```

| Package | Responsibility |
|---|---|
| `model` | Person / Employee / Manager / Department / Payable / User / AuditEntry |
| `dao` | DAO interfaces, `AbstractDerbyDao` (Template Method), `EmployeeFactory`, `DaoFactory` |
| `dao.derby` | All SQL, one class per table |
| `db` | `DatabaseManager` (Singleton), `DriverManagerDataSource`, `SchemaInitializer` |
| `service` | Validation, payroll, statistics, authentication, audit (Observer) |
| `event` | `EventBus` and `DataChangedEvent` |
| `ui` | Frames, panels, dialogs; no SQL and no JDBC |

Design patterns used: MVC, DAO, Singleton (`DatabaseManager`, `EventBus`),
Factory (`DaoFactory`, `EmployeeFactory`), Observer (`EventBus` -> audit and
screens), Template Method (`AbstractDerbyDao`), Builder (`EmployeeDraft`).

## Tests

```bash
mvn test
```

21 JUnit 4 tests in four classes:

* `dao.DaoTest` — department and employee round trips, aggregation, search
* `service.EmployeeServiceTest` — ids, manager pay, duplicate e-mail, salary, hire date, department
* `service.DepartmentServiceTest` — duplicate name, delete protection
* `service.StatisticsAuditAuthTest` — payroll with bonus, grouping, audit observer, login

The tests run against a private in-memory Derby database (`jdbc:derby:memory:`),
so `mvn test` never touches the real data files.

## The defect we found and fixed

`DerbyEmployeeDao.search` originally built its SQL by string concatenation.
Searching for a name with an apostrophe (`O'Brien`) produced a Derby syntax
error, and the same code would have accepted SQL injection. Commit
`fix: bind the employee search keyword as a JDBC parameter` replaces the
concatenation with `PreparedStatement` parameters and adds the regression
test `DaoTest.searchFindsNameWithApostrophe`, which fails before the fix and
passes after it.