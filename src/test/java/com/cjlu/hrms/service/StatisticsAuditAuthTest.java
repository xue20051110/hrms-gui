package com.cjlu.hrms.service;

import com.cjlu.hrms.TestDatabase;
import com.cjlu.hrms.model.AuditEntry;
import com.cjlu.hrms.model.Department;
import com.cjlu.hrms.model.User;
import com.cjlu.hrms.util.Passwords;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Statistics, the audit observer and the login check. */
public class StatisticsAuditAuthTest {

    private TestDatabase db;

    @Before
    public void setUp() {
        db = TestDatabase.create();
    }

    @After
    public void tearDown() {
        db.close();
    }

    private void seedTwoDepartments() {
        Department engineering = db.departments.create("Engineering", "HQ 5F", "");
        Department finance = db.departments.create("Finance", "HQ 2F", "");
        db.employees.create(EmployeeDraft.builder().name("Alice").email("alice@example.com")
                .departmentId(engineering.getId()).position("Manager").salary(18000)
                .manager(true).bonus(2000).hireDate(java.time.LocalDate.of(2020, 1, 1)).build());
        db.employees.create(EmployeeDraft.builder().name("Bob").email("bob@example.com")
                .departmentId(engineering.getId()).position("Developer").salary(12000)
                .hireDate(java.time.LocalDate.of(2021, 1, 1)).build());
        db.employees.create(EmployeeDraft.builder().name("Carol").email("carol@example.com")
                .departmentId(finance.getId()).position("Accountant").salary(10000)
                .hireDate(java.time.LocalDate.of(2022, 1, 1)).build());
    }

    /** The payroll total must use polymorphism (manager bonus included), not the base salary sum. */
    @Test
    public void payrollIncludesManagerBonus() {
        seedTwoDepartments();
        assertEquals(42000.0, db.statistics.totalMonthlyPayroll(), 0.001);
        assertEquals(3, db.statistics.employeeCount());
        assertEquals(1, db.statistics.managerCount());
        assertEquals(2, db.statistics.departmentCount());
    }

    @Test
    public void headcountAndAverageAreGroupedByDepartment() {
        seedTwoDepartments();
        Map<String, Integer> headcount = db.statistics.headcountByDepartmentName();
        Map<String, Double> averages = db.statistics.averageSalaryByDepartmentName();

        assertEquals(2, headcount.get("Engineering").intValue());
        assertEquals(1, headcount.get("Finance").intValue());
        assertEquals(15000.0, averages.get("Engineering"), 0.001);
        assertEquals(10000.0, averages.get("Finance"), 0.001);
    }

    /** Observer: saving through the service must write an AUDIT_LOG row without the service knowing. */
    @Test
    public void everyChangeIsWrittenToTheAuditLog() {
        Department department = db.departments.create("Engineering", "HQ 5F", "");
        db.employees.create(EmployeeDraft.builder().name("Alice").email("alice@example.com")
                .departmentId(department.getId()).position("Developer").salary(12000)
                .hireDate(java.time.LocalDate.of(2022, 1, 1)).build());

        List<AuditEntry> entries = db.audit.recent(10);
        assertEquals(2, entries.size());
        assertEquals("EMPLOYEE", entries.get(0).getEntity());
        assertEquals("CREATE", entries.get(0).getAction());
        assertTrue(entries.get(0).getDetail().contains("EMP001"));
    }

    @Test
    public void loginAcceptsTheStoredPasswordAndRejectsAWrongOne() {
        String salt = Passwords.newSalt();
        db.daos.users().insert(new User("admin", "Administrator", "ADMIN",
                salt, Passwords.hash("admin123", salt)));

        Optional<User> user = db.auth.authenticate("admin", "admin123");
        assertTrue(user.isPresent());
        assertEquals("Administrator", user.get().getDisplayName());

        assertFalse(db.auth.authenticate("admin", "wrong").isPresent());
        assertFalse(db.auth.authenticate("nobody", "admin123").isPresent());
        assertFalse(db.auth.authenticate("", "").isPresent());
    }
}