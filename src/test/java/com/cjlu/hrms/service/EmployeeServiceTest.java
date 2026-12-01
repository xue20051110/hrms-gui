package com.cjlu.hrms.service;

import com.cjlu.hrms.TestDatabase;
import com.cjlu.hrms.exception.ValidationException;
import com.cjlu.hrms.model.Department;
import com.cjlu.hrms.model.Employee;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/** Business rules enforced by EmployeeService, exercised through the real Derby DAOs. */
public class EmployeeServiceTest {

    private TestDatabase db;
    private DepartmentService departments;
    private EmployeeService employees;
    private Department engineering;

    @Before
    public void setUp() {
        db = TestDatabase.create();
        departments = db.departments;
        employees = db.employees;
        engineering = departments.create("Engineering", "HQ 5F", "Product development");
    }

    @After
    public void tearDown() {
        db.close();
    }

    private EmployeeDraft draft(String name, String email, double salary, LocalDate hireDate) {
        return EmployeeDraft.builder()
                .name(name)
                .email(email)
                .phone("13800000000")
                .departmentId(engineering.getId())
                .position("Developer")
                .salary(salary)
                .hireDate(hireDate)
                .build();
    }

    @Test
    public void createAssignsSequentialEmployeeNumbers() {
        Employee first = employees.create(draft("Alice Chen", "alice@example.com", 12000,
                LocalDate.of(2022, 7, 11)));
        Employee second = employees.create(draft("Bob Li", "bob@example.com", 11000,
                LocalDate.of(2023, 1, 9)));

        assertEquals("E001", first.getId());
        assertEquals("EMP001", first.getEmployeeNo());
        assertEquals("E002", second.getId());
        assertEquals("EMP002", second.getEmployeeNo());
        assertEquals(2, employees.findAll().size());
    }

    @Test
    public void managerDraftStoresBonusAndChangesMonthlyPay() {
        Employee manager = employees.create(EmployeeDraft.builder()
                .name("Alice Chen").email("alice@example.com").departmentId(engineering.getId())
                .position("Engineering Manager").salary(18000).hireDate(LocalDate.of(2021, 3, 1))
                .manager(true).bonus(3000).build());

        assertTrue(manager.isManager());
        assertEquals(21000.0, manager.calculateMonthlyPay(), 0.001);
    }

    /** Invalid case: the same e-mail must not be used twice (the database would allow it). */
    @Test
    public void duplicateEmailIsRejected() {
        employees.create(draft("Alice", "alice@example.com", 12000, LocalDate.of(2022, 1, 1)));
        ValidationException error = assertThrows(ValidationException.class,
                () -> employees.create(draft("Another Alice", "ALICE@example.com", 12000,
                        LocalDate.of(2022, 1, 1))));
        assertTrue(error.getMessage().contains("already used"));
    }

    /** Boundary case: zero is allowed, a negative salary is not. */
    @Test
    public void negativeSalaryIsRejected() {
        ValidationException error = assertThrows(ValidationException.class,
                () -> employees.create(draft("Carol", "carol@example.com", -1,
                        LocalDate.of(2022, 1, 1))));
        assertTrue(error.getMessage().contains("negative"));
    }

    @Test
    public void futureHireDateIsRejected() {
        ValidationException error = assertThrows(ValidationException.class,
                () -> employees.create(draft("David", "david@example.com", 9000,
                        LocalDate.now().plusDays(1))));
        assertTrue(error.getMessage().contains("future"));
    }

    @Test
    public void unknownDepartmentIsRejected() {
        ValidationException error = assertThrows(ValidationException.class,
                () -> employees.create(EmployeeDraft.builder()
                        .name("Eve").email("eve@example.com").departmentId("D999")
                        .position("Developer").salary(9000)
                        .hireDate(LocalDate.of(2022, 1, 1)).build()));
        assertTrue(error.getMessage().contains("department"));
    }

    @Test
    public void updateChangesDepartmentAndKeepsIdentity() {
        Employee employee = employees.create(draft("Alice", "alice@example.com", 12000,
                LocalDate.of(2022, 1, 1)));
        Department finance = departments.create("Finance", "HQ 2F", "Budgeting");

        Employee updated = employees.update(employee.getId(), EmployeeDraft.builder()
                .name("Alice Chen").email("alice@example.com").departmentId(finance.getId())
                .position("Accountant").salary(13000).hireDate(LocalDate.of(2022, 1, 1)).build());

        assertEquals("EMP001", updated.getEmployeeNo());
        assertEquals(finance.getId(), updated.getDepartmentId());
        assertEquals(13000.0, updated.getSalary(), 0.001);
    }
}