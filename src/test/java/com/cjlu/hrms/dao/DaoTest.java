package com.cjlu.hrms.dao;

import com.cjlu.hrms.TestDatabase;
import com.cjlu.hrms.model.Department;
import com.cjlu.hrms.model.Employee;
import com.cjlu.hrms.model.Manager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Database operations of the department and employee DAOs, run against an in-memory Derby. */
public class DaoTest {

    private TestDatabase db;
    private DepartmentDao departmentDao;
    private EmployeeDao employeeDao;

    @Before
    public void setUp() {
        db = TestDatabase.create();
        departmentDao = db.daos.departments();
        employeeDao = db.daos.employees();
        departmentDao.insert(new Department("D001", "Engineering", "HQ 5F", "Builds the product"));
        departmentDao.insert(new Department("D002", "Finance", "HQ 2F", "Money"));
    }

    @After
    public void tearDown() {
        db.close();
    }

    @Test
    public void departmentRoundTrip() {
        Optional<Department> found = departmentDao.findById("D001");
        assertTrue(found.isPresent());
        assertEquals("Engineering", found.get().getName());

        Department department = found.get();
        department.setLocation("HQ 6F");
        departmentDao.update(department);

        assertEquals("HQ 6F", departmentDao.findById("D001").orElseThrow().getLocation());
        assertEquals(2, departmentDao.count());
    }

    @Test
    public void departmentNameLookupIsCaseInsensitive() {
        assertTrue(departmentDao.findByName("engineering").isPresent());
        assertTrue(departmentDao.existsByName("ENGINEERING", "D002"));
        assertFalse(departmentDao.existsByName("ENGINEERING", "D001"));
    }

    @Test
    public void employeeAndManagerRoundTripKeepsTypeAndBonus() {
        employeeDao.insert(new Employee("E001", "Alice Chen", "alice@example.com", "1380",
                "EMP001", "D001", "Developer", 12000, LocalDate.of(2022, 7, 11)));
        employeeDao.insert(new Manager("E002", "Bob Li", "bob@example.com", "1381",
                "EMP002", "D001", "Manager", 18000, LocalDate.of(2021, 3, 1), 3000));

        Employee developer = employeeDao.findById("E001").orElseThrow();
        Employee manager = employeeDao.findById("E002").orElseThrow();

        assertFalse(developer.isManager());
        assertTrue(manager.isManager());
        assertEquals(3000.0, manager.getBonus(), 0.001);
        assertEquals(21000.0, manager.calculateMonthlyPay(), 0.001);
        assertEquals(1, employeeDao.countManagers());
    }

    @Test
    public void searchFiltersByKeywordAndDepartment() {
        employeeDao.insert(new Employee("E001", "Alice Chen", "alice@example.com", "1380",
                "EMP001", "D001", "Developer", 12000, LocalDate.of(2022, 7, 11)));
        employeeDao.insert(new Employee("E002", "Bob Li", "bob@example.com", "1381",
                "EMP002", "D002", "Accountant", 10000, LocalDate.of(2020, 9, 14)));

        assertEquals(1, employeeDao.search("alice", null).size());
        assertEquals(1, employeeDao.search("accountant", null).size());
        assertEquals(1, employeeDao.search(null, "D002").size());
        assertEquals(2, employeeDao.search("", "").size());
        assertEquals(0, employeeDao.search("alice", "D002").size());
    }

    /** Regression test for the defect fixed in commit 9: a name with an apostrophe broke the search. */
    @Test
    public void searchFindsNameWithApostrophe() {
        employeeDao.insert(new Employee("E003", "Sean O'Brien", "sean@example.com", "1382",
                "EMP003", "D001", "Developer", 11000, LocalDate.of(2023, 2, 1)));

        assertEquals(1, employeeDao.search("o'brien", null).size());
        assertEquals(1, employeeDao.search("O'B", null).size());
    }

    @Test
    public void headcountIsAggregatedByTheDatabase() {
        employeeDao.insert(new Employee("E001", "Alice", "a@example.com", "", "EMP001", "D001",
                "Developer", 10000, LocalDate.of(2022, 1, 1)));
        employeeDao.insert(new Employee("E002", "Bob", "b@example.com", "", "EMP002", "D001",
                "Developer", 10000, LocalDate.of(2022, 1, 1)));
        employeeDao.insert(new Employee("E003", "Carol", "c@example.com", "", "EMP003", "D002",
                "Accountant", 9000, LocalDate.of(2022, 1, 1)));

        Map<String, Integer> headcount = departmentDao.headcountByDepartment();
        assertEquals(2, headcount.get("D001").intValue());
        assertEquals(1, headcount.get("D002").intValue());
    }
}